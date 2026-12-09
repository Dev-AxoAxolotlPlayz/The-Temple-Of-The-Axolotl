package com.devaxo.templeoftheaxolotl.client.model;
import com.devaxo.templeoftheaxolotl.entity.AbyssalAxolotlEntity;import net.minecraft.resources.ResourceLocation;
public final class SpectrolotlModel extends AbyssalAxolotlModel {
 private static ResourceLocation asset(String p){return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",p);}
 @Override public ResourceLocation getModelResource(AbyssalAxolotlEntity e){return asset("geo/spectrolotl.geo.json");}
 @Override public ResourceLocation getTextureResource(AbyssalAxolotlEntity e){return asset("textures/entity/spectrolotl_dedicated.png");}
 @Override public ResourceLocation getAnimationResource(AbyssalAxolotlEntity e){return asset("animations/spectrolotl.animation.json");}
}
