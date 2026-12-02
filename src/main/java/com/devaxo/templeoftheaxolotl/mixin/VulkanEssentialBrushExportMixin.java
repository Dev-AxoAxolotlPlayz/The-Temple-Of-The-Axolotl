package com.devaxo.templeoftheaxolotl.mixin;

import com.devaxo.templeoftheaxolotl.client.compat.VulkanEssentialBrushExport;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * COMPAT-03: Essential 1.5.1/1.5.2 screenshot brush export under Vulkan.
 *
 * Essential renders pen strokes to an offscreen GpuTexture, then reads back a
 * Bitmap used to compose/save the edited PNG. The Vulkan readback can produce
 * corrupt pixels. Replace only this readback with a CPU stroke layer, leaving
 * Essential's file, crop, clipboard, sharing and metadata handling intact.
 *
 * This is optional at runtime: target and method names are string based,
 * and @Coerce avoids linking our class to Essential's optional API types.
 */
@Pseudo
@Mixin(targets = "gg.essential.gui.screenshot.editor.ScreenshotCanvas", remap = false)
public abstract class VulkanEssentialBrushExportMixin {
    @Coerce
    @Redirect(
            method = "exportImage",
            at = @At(
                    value = "INVOKE",
                    target = "Lgg/essential/util/image/GpuTexture;readPixelColors(IIII)Lgg/essential/util/image/bitmap/Bitmap;",
                    remap = false
            ),
            remap = false,
            require = 0
    )
    private Object tota$fixBrushReadback(@Coerce Object texture, int x, int y, int width, int height) {
        return VulkanEssentialBrushExport.readStrokeLayer(this, texture, x, y, width, height);
    }
}
