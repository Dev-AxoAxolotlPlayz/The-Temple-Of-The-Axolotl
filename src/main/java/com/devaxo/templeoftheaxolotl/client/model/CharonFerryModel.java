package com.devaxo.templeoftheaxolotl.client.model;
import com.devaxo.templeoftheaxolotl.underworld.CharonFerryEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
public final class CharonFerryModel extends GeoModel<CharonFerryEntity> {
 @Override public ResourceLocation getModelResource(CharonFerryEntity e){return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","geo/charon_ferry.geo.json");}
 @Override public ResourceLocation getTextureResource(CharonFerryEntity e){return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","textures/entity/charon_ferry.png");}
 @Override public ResourceLocation getAnimationResource(CharonFerryEntity e){return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","animations/charon_ferry.animation.json");}
}
