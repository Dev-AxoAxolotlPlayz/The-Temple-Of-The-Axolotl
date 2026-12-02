package com.devaxo.templeoftheaxolotl.mixin;

import com.devaxo.templeoftheaxolotl.client.compat.VulkanEssentialSafety;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * COMPAT-02: Select Essential's own NotAsyncUploadBackend under Vulkan.
 *
 * Byte-for-byte verified against Essential 1.5.1 and 1.5.2's private static makeUploadBackend() in
 * MinecraftWindowedTextureProviderKt. That method reads the system property
 * essential.async_texture_loading; returning "false" makes Essential itself
 * instantiate NotAsyncUploadBackend instead of spawning OpenGL workers.
 *
 * Both versions still require in-game Vulkan integration testing. On an
 * failed redirect, COMPAT-01's AsyncUploadBackend.submit() safety guard remains.
 */
@Pseudo
@Mixin(targets = "gg.essential.gui.screenshot.providers.MinecraftWindowedTextureProviderKt", remap = false)
public abstract class VulkanEssentialScreenshotFallbackMixin {
    @Redirect(
            method = "makeUploadBackend",
            at = @At(value = "INVOKE", target = "Ljava/lang/System;getProperty(Ljava/lang/String;)Ljava/lang/String;", remap = false),
            remap = false,
            require = 0
    )
    private static String tota$forceEssentialSyncTextureBackendOnVulkan(String property) {
        return VulkanEssentialSafety.screenshotAsyncTextureProperty(property);
    }

    /** Read-only post-selection check: no GPU calls, uploads, or backend replacement. */
    @Inject(method = "makeUploadBackend", at = @At("RETURN"), remap = false, require = 0)
    private static void tota$verifyUploaderSelection(CallbackInfoReturnable<Object> cir) {
        VulkanEssentialSafety.reportSelectedUploadBackend(cir.getReturnValue());
    }
}
