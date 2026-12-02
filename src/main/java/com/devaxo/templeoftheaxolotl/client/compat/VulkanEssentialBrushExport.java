package com.devaxo.templeoftheaxolotl.client.compat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Independent CPU replacement for Essential's pen-layer GPU READBACK only.
 * Essential owns the original image, crop, edited-file save, clipboard and
 * sharing. No Essential code is copied or modified; public runtime methods
 * are accessed reflectively because Essential is an optional dependency.
 *
 * The pen list is stored in normalized (0..1) screenshot coordinates. We
 * render that list to a transparent Java2D image and adapt its pixels to the
 * Essential Bitmap interface via its existing IntArrayBitmap constructor.
 * readPixelColors is bottom-up (OpenGL convention), with packed RGBA bytes.
 */
public final class VulkanEssentialBrushExport {
    private static final Logger LOG = LoggerFactory.getLogger("Temple/VulkanEssentialBrushExport");
    private static final String PEN_STROKE_CLASS =
            "gg.essential.gui.screenshot.editor.tools.PenTool$PenVectorStroke";
    private static final String INT_BITMAP_CLASS =
            "gg.essential.util.image.bitmap.impl.IntArrayBitmap";
    private static final AtomicBoolean FIRST_SUCCESS = new AtomicBoolean();
    private static final AtomicBoolean FIRST_FALLBACK = new AtomicBoolean();
    private static final AtomicBoolean FIRST_ERROR = new AtomicBoolean();

    private VulkanEssentialBrushExport() {}

    public static Object readStrokeLayer(Object canvas, Object gpuTexture,
                                         int x, int y, int width, int height) {
        // Do not interfere with Essential's original implementation on OpenGL.
        if (!VulkanEssentialSafety.shouldBlockUnsafeUploads()) {
            return originalReadback(gpuTexture, x, y, width, height);
        }

        final Iterable<?> changes;
        try {
            Object history = call(canvas, "getEditHistory");
            Object state = call(history, "getHistory");
            Object value = call(state, "getUntracked");
            if (!(value instanceof Iterable<?> iterable)) {
                return originalReadback(gpuTexture, x, y, width, height);
            }
            changes = iterable;
        } catch (ReflectiveOperationException err) {
            // The backend is known to return corrupted pixels under Vulkan,
            // but do not disrupt an unrecognized future Essential version.
            LOG.warn("COMPAT-03: Essential history layout changed; keeping original readback", err);
            return originalReadback(gpuTexture, x, y, width, height);
        }

        boolean hasPenStrokes = false;
        for (Object change : changes) {
            if (change != null && PEN_STROKE_CLASS.equals(change.getClass().getName())) {
                try {
                    Object list = call(change, "getList");
                    if (list instanceof List<?> points && points.size() >= 2) {
                        hasPenStrokes = true;
                        break;
                    }
                } catch (ReflectiveOperationException err) {
                    LOG.warn("COMPAT-03: Cannot inspect Essential pen strokes", err);
                    return originalReadback(gpuTexture, x, y, width, height);
                }
            }
        }

        // Existing cropping-only exports already work: leave them untouched.
        if (!hasPenStrokes) {
            if (FIRST_FALLBACK.compareAndSet(false, true)) {
                LOG.info("COMPAT-03: No brush strokes; retaining Essential's original crop/readback path");
            }
            return originalReadback(gpuTexture, x, y, width, height);
        }

        try {
            Object bitmap = cpuStrokeLayer(canvas, changes, gpuTexture.getClass().getClassLoader(), width, height);
            if (FIRST_SUCCESS.compareAndSet(false, true)) {
                LOG.info("COMPAT-03: Using CPU pen-layer readback for Essential screenshot save; {}x{}; Vulkan active", width, height);
            }
            return bitmap;
        } catch (Exception err) {
            // Do not silently write the noisy GPU output as a saved screenshot.
            // Return an empty overlay instead: original screenshot and cropping
            // are preserved and the log clearly reports the missing brush ink.
            if (FIRST_ERROR.compareAndSet(false, true)) {
                LOG.error("COMPAT-03: CPU brush export failed; preserving base screenshot without brush ink", err);
            }
            try {
                return blankLayer(gpuTexture.getClass().getClassLoader(), width, height);
            } catch (ReflectiveOperationException ctorError) {
                LOG.error("COMPAT-03: Cannot construct Essential Bitmap; reverting to original readback", ctorError);
                return originalReadback(gpuTexture, x, y, width, height);
            }
        }
    }

    private static Object cpuStrokeLayer(Object canvas, Iterable<?> changes,
                                         ClassLoader loader, int width, int height)
            throws ReflectiveOperationException {
        if (width <= 0 || height <= 0 || ((long) width * height) > 25_000_000L) {
            throw new IllegalArgumentException("Unsupported screenshot layer dimensions: " + width + "x" + height);
        }

        Object display = call(canvas, "getScreenshotDisplay");
        double displayWidth = ((Number) call(display, "getWidth")).doubleValue();
        Class<?> resolution = Class.forName("gg.essential.universal.UResolution", false, loader);
        double guiScale = ((Number) resolution.getMethod("getScaleFactor").invoke(null)).doubleValue();
        // Mirrors Essential's export-space multiplier; favor finite fallback.
        double multiplier = displayWidth > 0 && guiScale > 0
                ? width / (displayWidth * guiScale) : 1.0;
        if (!Double.isFinite(multiplier) || multiplier <= 0) multiplier = 1.0;

        BufferedImage layer = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = layer.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            for (Object change : changes) {
                if (change == null || !PEN_STROKE_CLASS.equals(change.getClass().getName())) continue;
                Object listObject = call(change, "getList");
                if (!(listObject instanceof List<?> points) || points.size() < 2) continue;

                Color color = (Color) call(change, "getColorObj");
                float rawThickness = ((Number) call(change, "getStrokeWidth")).floatValue();
                float thickness = (float) Math.max(0.5, Math.min(512.0, rawThickness * multiplier));
                if (color == null || color.getAlpha() == 0) continue;
                Path2D.Float path = new Path2D.Float();
                boolean begun = false;
                for (Object point : points) {
                    if (point == null) continue;
                    double px = ((Number) call(point, "getFirst")).doubleValue();
                    double py = ((Number) call(point, "getSecond")).doubleValue();
                    if (!Double.isFinite(px) || !Double.isFinite(py)) continue;
                    double dstX = px * width;
                    double dstY = py * height;
                    if (!begun) {
                        path.moveTo(dstX, dstY);
                        begun = true;
                    } else {
                        path.lineTo(dstX, dstY);
                    }
                }
                if (!begun) continue;
                graphics.setColor(color);
                graphics.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                graphics.draw(path);
            }
        } finally {
            graphics.dispose();
        }

        // Essential's export lambda vertically flips Bitmap rows and converts
        // internal packed RGBA to ARGB. Populate the same format/order.
        int[] pixels = new int[width * height];
        int[] row = new int[width];
        for (int screenY = 0; screenY < height; screenY++) {
            layer.getRGB(0, screenY, width, 1, row, 0, width);
            int bitmapRowOffset = (height - 1 - screenY) * width;
            for (int col = 0; col < width; col++) {
                int argb = row[col];
                pixels[bitmapRowOffset + col] = ((argb & 0x00FFFFFF) << 8) | ((argb >>> 24) & 0xFF);
            }
        }
        return makeBitmap(loader, width, height, pixels);
    }

    private static Object blankLayer(ClassLoader loader, int width, int height)
            throws ReflectiveOperationException {
        return makeBitmap(loader, width, height, new int[width * height]);
    }

    private static Object makeBitmap(ClassLoader loader, int width, int height, int[] pixels)
            throws ReflectiveOperationException {
        Class<?> type = Class.forName(INT_BITMAP_CLASS, false, loader);
        Constructor<?> ctor = type.getConstructor(int.class, int.class, int[].class);
        return ctor.newInstance(width, height, pixels);
    }

    private static Object originalReadback(Object texture, int x, int y, int width, int height) {
        try {
            // Invoke through the public interface rather than a possibly
            // package-private Kotlin implementation class.
            Class<?> api = Class.forName("gg.essential.util.image.GpuTexture", false,
                    texture.getClass().getClassLoader());
            Method read = api.getMethod("readPixelColors",
                    int.class, int.class, int.class, int.class);
            return read.invoke(texture, x, y, width, height);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtime) throw runtime;
            throw new IllegalStateException("Essential screenshot readback failed", cause);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Essential GPU readback method is unavailable", exception);
        }
    }

    private static Object call(Object object, String method) throws ReflectiveOperationException {
        Method found = object.getClass().getMethod(method);
        // Kotlin often implements public State interfaces through private or
        // package-private implementation classes. Reflect on the interface.
        if (!Modifier.isPublic(found.getDeclaringClass().getModifiers())) {
            Method accessible = findPublicMethod(object.getClass(), method);
            if (accessible != null) found = accessible;
        }
        return found.invoke(object);
    }

    private static Method findPublicMethod(Class<?> cls, String name) {
        for (Class<?> iface : cls.getInterfaces()) {
            if (Modifier.isPublic(iface.getModifiers())) {
                try { return iface.getMethod(name); }
                catch (NoSuchMethodException ignored) { /* next interface */ }
            }
            Method nested = findPublicMethod(iface, name);
            if (nested != null) return nested;
        }
        Class<?> parent = cls.getSuperclass();
        if (parent == null) return null;
        if (Modifier.isPublic(parent.getModifiers())) {
            try { return parent.getMethod(name); }
            catch (NoSuchMethodException ignored) { /* parent interface */ }
        }
        return findPublicMethod(parent, name);
    }
}
