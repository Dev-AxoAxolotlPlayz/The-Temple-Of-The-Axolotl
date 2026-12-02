package com.devaxo.templeoftheaxolotl.client.compat;

import net.neoforged.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicBoolean;

/** Optional and dependency-free NeoForge bridge for Essential + VulkanMod. */
public final class VulkanEssentialSafety {
    private static final Logger LOGGER = LoggerFactory.getLogger("Temple/VulkanEssentialCompat");
    private static final AtomicBoolean FALLBACK_NOTICE = new AtomicBoolean(false);
    private static final AtomicBoolean BLOCK_NOTICE = new AtomicBoolean(false);
    private static final AtomicBoolean BACKEND_NOTICE = new AtomicBoolean(false);

    private VulkanEssentialSafety() {}

    private static boolean isVulkanLoaded() {
        try {
            final ModList mods = ModList.get();
            return mods != null && mods.isLoaded("vulkanmod");
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    /** True only for the Vulkan + Essential pair, without hard-linking either optional mod. */
    public static boolean isCompatPairLoaded() {
        try {
            final ModList mods = ModList.get();
            return mods != null && mods.isLoaded("vulkanmod") && mods.isLoaded("essential");
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    /**
     * Check the REAL returned backend, not just the property redirect.
     * This does not change or reinitialize Essential's uploader.
     */
    public static void reportSelectedUploadBackend(Object backend) {
        if (!isCompatPairLoaded() || !BACKEND_NOTICE.compareAndSet(false, true)) return;
        final String className = backend == null ? "<null>" : backend.getClass().getName();
        if (className.contains("NotAsyncUploadBackend")) {
            LOGGER.info("COMPAT-04: Essential selected synchronous screenshot uploader ({})", className);
        } else if (className.contains("AsyncUploadBackend")) {
            LOGGER.warn("COMPAT-04: Essential selected ASYNC screenshot uploader ({}) with Vulkan. "
                    + "COMPAT-01 will suppress unsafe uploads; please attach latest.log.", className);
        } else {
            LOGGER.warn("COMPAT-04: Essential selected unrecognized screenshot uploader ({}). "
                    + "Upload behavior is not verified; please attach latest.log if screenshots fail.", className);
        }
    }

    /**
     * Force Essential's supported synchronous uploader, not a stubbed/no-op
     * upload. All actual texture uploads remain Essential's own implementation.
     */
    public static String screenshotAsyncTextureProperty(String property) {
        if ("essential.async_texture_loading".equals(property) && isVulkanLoaded()) {
            if (FALLBACK_NOTICE.compareAndSet(false, true)) {
                LOGGER.info("COMPAT-02: VulkanMod detected; choosing Essential's "
                        + "NotAsyncUploadBackend. Screenshot texture uploads will run "
                        + "without Essential's OpenGL worker threads; COMPAT-04 verifies backend selection.");
            }
            return "false";
        }
        return System.getProperty(property);
    }

    /** Safety net if a later Essential version fails to select the sync backend. */
    public static boolean shouldBlockUnsafeUploads() {
        return isVulkanLoaded();
    }

    public static void reportSuppressionOnce() {
        if (BLOCK_NOTICE.compareAndSet(false, true)) {
            LOGGER.error("COMPAT-01 safety fallback: an unsafe Essential async OpenGL "
                    + "upload was blocked under Vulkan. COMPAT-02 sync backend may not "
                    + "have been selected; screenshot features may be incomplete.");
        }
    }
}
