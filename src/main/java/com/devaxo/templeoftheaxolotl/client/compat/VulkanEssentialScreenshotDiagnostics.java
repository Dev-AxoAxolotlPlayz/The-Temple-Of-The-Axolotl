package com.devaxo.templeoftheaxolotl.client.compat;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenshotEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * COMPAT-04: Non-invasive screenshot/focus breadcrumbs for Vulkan + Essential.
 *
 * A Vulkan VK_ERROR_DEVICE_LOST at frame submit cannot identify the earlier
 * failing operation. Record vanilla screenshot capture and nearby focus/UI
 * changes so a later crash report can be correlated with latest.log.
 *
 * Never reads GPU pixels, allocates render targets, blocks rendering, changes
 * screenshots, or calls OpenGL/Vulkan. It runs only when BOTH mods are loaded.
 * The screenshot event occurs BEFORE writing to disk; it is not a save-success
 * confirmation. Some Essential-specific captures may bypass this event.
 */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID, value = Dist.CLIENT)
public final class VulkanEssentialScreenshotDiagnostics {
    private static final Logger LOG = LoggerFactory.getLogger("Temple/VulkanEssentialCompat");
    private static final long TRACE_WINDOW_NANOS = 60_000_000_000L;

    private static volatile long lastCaptureNanos;
    private static boolean previousFocus;
    private static String previousScreen = "<unknown>";
    private static boolean initialized;
    private static boolean announced;
    private static String transition="";

    private VulkanEssentialScreenshotDiagnostics() {}

    @SubscribeEvent
    public static void onScreenshot(ScreenshotEvent event) {
        if (!VulkanEssentialSafety.isCompatPairLoaded()) return;
        lastCaptureNanos = System.nanoTime();
        Minecraft mc = Minecraft.getInstance();
        String filename = event.getScreenshotFile() == null ? "<unknown>"
                : event.getScreenshotFile().getName();
        previousFocus = mc.isWindowActive();
        previousScreen = screenName(mc);
        initialized = true;
        LOG.info("COMPAT-04: screenshot captured (before file write), file={}, size={}x{}, "
                        + "hudHidden={}, focused={}, screen={}",
                filename,
                event.getImage().getWidth(), event.getImage().getHeight(),
                mc.options.hideGui, mc.isWindowActive(), screenName(mc));
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if(!net.neoforged.fml.ModList.get().isLoaded("vulkanmod"))return;
        Minecraft current=Minecraft.getInstance();String now=screenName(current)+" focus="+current.isWindowActive()+" paused="+current.isPaused()+" window="+current.getWindow().getWidth()+"x"+current.getWindow().getHeight();
        if(!now.equals(transition)){LOG.info("COMPAT-05: render transition {} -> {}",transition,now);transition=now;}
        if (!VulkanEssentialSafety.isCompatPairLoaded()) return;
        if (!announced) {
            LOG.info("COMPAT-04: Vulkan + Essential screenshot/focus diagnostics active; "
                    + "waiting for the next NeoForge screenshot event");
            announced = true;
        }
        long last = lastCaptureNanos;
        if (last == 0L) return;
        long age = System.nanoTime() - last;
        if (age < 0 || age > TRACE_WINDOW_NANOS) return;

        Minecraft mc = Minecraft.getInstance();
        boolean focus = mc.isWindowActive();
        String screen = screenName(mc);
        if (!initialized) {
            previousFocus = focus;
            previousScreen = screen;
            initialized = true;
        } else {
            if (previousFocus != focus) {
                LOG.info("COMPAT-04: focus {} at {}ms after screenshot",
                        focus ? "gained" : "lost", age / 1_000_000L);
                previousFocus = focus;
            }
            if (!screen.equals(previousScreen)) {
                LOG.info("COMPAT-04: screen {} -> {} at {}ms after screenshot",
                        previousScreen, screen, age / 1_000_000L);
                previousScreen = screen;
            }
        }
    }

    private static String screenName(Minecraft mc) {
        return mc.screen == null ? "<world>" : mc.screen.getClass().getName();
    }
}
