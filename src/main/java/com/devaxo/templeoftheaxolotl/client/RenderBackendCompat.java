package com.devaxo.templeoftheaxolotl.client;
/** Optional replacement-renderer detection. Do not send vanilla GL shader uniforms to an alternate pipeline. */
public final class RenderBackendCompat {
 private static final boolean ALTERNATE=detect();
 private RenderBackendCompat(){}
 private static boolean detect(){var mods=net.neoforged.fml.ModList.get();return mods.isLoaded("vulkanmod")||mods.isLoaded("vulkanmodreforged")||mods.isLoaded("vulkanmod_reforged")||mods.isLoaded("volcanic")||mods.isLoaded("volcanic_core");}
 public static boolean alternate(){return ALTERNATE;}
}
