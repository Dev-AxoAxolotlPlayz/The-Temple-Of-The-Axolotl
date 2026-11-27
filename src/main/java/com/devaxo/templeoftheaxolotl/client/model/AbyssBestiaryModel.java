package com.devaxo.templeoftheaxolotl.client.model;

import com.devaxo.templeoftheaxolotl.entity.AbyssBestiaryEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class AbyssBestiaryModel extends GeoModel<AbyssBestiaryEntity> {
    private ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", path);
    }
    @Override public ResourceLocation getModelResource(AbyssBestiaryEntity entity) {
        return id("geo/" + entity.species().id + ".geo.json");
    }
    @Override public ResourceLocation getTextureResource(AbyssBestiaryEntity entity) {
        return id("textures/entity/" + entity.species().id + ".png");
    }
    @Override public ResourceLocation getAnimationResource(AbyssBestiaryEntity entity) {
        return id("animations/" + entity.species().id + ".animation.json");
    }
}
