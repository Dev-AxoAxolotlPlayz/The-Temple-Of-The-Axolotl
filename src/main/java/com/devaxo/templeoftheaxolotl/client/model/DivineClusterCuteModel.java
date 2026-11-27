package com.devaxo.templeoftheaxolotl.client.model;
import com.devaxo.templeoftheaxolotl.reef.DivineClusterBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
public final class DivineClusterCuteModel extends GeoModel<DivineClusterBlockEntity> {
 private static ResourceLocation id(String p){return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",p);}
 @Override public ResourceLocation getModelResource(DivineClusterBlockEntity e){return id("geo/divine_cluster_cute.geo.json");}
 @Override public ResourceLocation getTextureResource(DivineClusterBlockEntity e){return id("textures/block/divine_cluster_cute.png");}
 @Override public ResourceLocation getAnimationResource(DivineClusterBlockEntity e){return id("animations/divine_cluster_cute.animation.json");}
}
