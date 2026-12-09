package com.devaxo.templeoftheaxolotl.client.model;
import com.devaxo.templeoftheaxolotl.underworld.CharonEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
public final class CharonModel extends GeoModel<CharonEntity> {
 @Override public ResourceLocation getModelResource(CharonEntity e){return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","geo/charon.geo.json");}
 @Override public ResourceLocation getTextureResource(CharonEntity e){return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","textures/entity/charon.png");}
 @Override public ResourceLocation getAnimationResource(CharonEntity e){return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","animations/charon.animation.json");}
}
