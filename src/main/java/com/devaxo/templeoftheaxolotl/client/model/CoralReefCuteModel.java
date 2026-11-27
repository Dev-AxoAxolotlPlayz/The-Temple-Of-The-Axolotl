package com.devaxo.templeoftheaxolotl.client.model;
import com.devaxo.templeoftheaxolotl.reef.CoralReefBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
public final class CoralReefCuteModel extends GeoModel<CoralReefBlockEntity> {
 private static ResourceLocation id(String p){return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",p);}
 @Override public ResourceLocation getModelResource(CoralReefBlockEntity e){return id("geo/coral_reef_cute.geo.json");}
 @Override public ResourceLocation getTextureResource(CoralReefBlockEntity e){return id("textures/block/coral_reef_cute.png");}
 @Override public ResourceLocation getAnimationResource(CoralReefBlockEntity e){return id("animations/coral_reef_cute.animation.json");}
}
