package com.devaxo.templeoftheaxolotl.mixin;

import com.devaxo.templeoftheaxolotl.client.compat.VulkanEssentialSafety;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Optional interop guard for Essential's asynchronous screenshot uploader.
 *
 * Essential 1.5.1/1.5.2 attempts to use GLFW's OpenGL-only context API
 * from screenshot worker threads. VulkanMod Reforged deliberately creates
 * a contextless Vulkan window. Without a guard, this can reach native LWJGL
 * calls and terminate the JVM.  This mixin does NOT implement screenshot
 * uploading via Vulkan; it prevents this ONE unsafe async job path.
 *
 * Targeted by string name to avoid a compile-time dependency on Essential.
 * @Pseudo allows the mod to run when Essential is not installed.
 * require=0 deliberately avoids a fatal startup on unrecognized Essential
 * versions; the README explains how to verify that interception occurred.
 */
@Pseudo
@Mixin(targets = "gg.essential.gui.screenshot.providers.AsyncUploadBackend", remap = false)
public abstract class VulkanEssentialScreenshotSafetyMixin {
    @Inject(method = "submit", at = @At("HEAD"), cancellable = true,
            remap = false, require = 0)
    private void tota$suppressUnsafeAsyncScreenshotSubmission(CallbackInfo ci) {
        if (VulkanEssentialSafety.shouldBlockUnsafeUploads()) {
            VulkanEssentialSafety.reportSuppressionOnce();
            ci.cancel();
        }
    }
}
