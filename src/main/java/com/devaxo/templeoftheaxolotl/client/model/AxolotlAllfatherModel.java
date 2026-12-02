package com.devaxo.templeoftheaxolotl.client.model;
import com.devaxo.templeoftheaxolotl.entity.AxolotlAllfatherEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
public final class AxolotlAllfatherModel extends GeoModel<AxolotlAllfatherEntity>{
    private static final String N="temple_of_the_axolotl";
    @Override public ResourceLocation getModelResource(AxolotlAllfatherEntity entity){return ResourceLocation.fromNamespaceAndPath(N,"geo/axolotl_allfather.geo.json");}
    @Override public ResourceLocation getTextureResource(AxolotlAllfatherEntity entity){return ResourceLocation.fromNamespaceAndPath(N,"textures/entity/axolotl_allfather.png");}
    @Override public ResourceLocation getAnimationResource(AxolotlAllfatherEntity entity){return ResourceLocation.fromNamespaceAndPath(N,"animations/axolotl_allfather.animation.json");}
}
