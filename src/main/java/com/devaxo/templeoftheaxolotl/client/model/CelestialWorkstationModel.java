package com.devaxo.templeoftheaxolotl.client.model;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.model.GeoModel;
/** Directly presents the user's Blockbench-exported geometry and texture atlas. */
public final class CelestialWorkstationModel<T extends BlockEntity & GeoBlockEntity> extends GeoModel<T> {
    private final String name;
    public CelestialWorkstationModel(String name) { this.name = name; }
    private ResourceLocation res(String folder, String ext) {
        return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", folder+"/"+name+ext);
    }
    @Override public ResourceLocation getModelResource(T model) { return res("geo", ".geo.json"); }
    @Override public ResourceLocation getTextureResource(T model) { return res("textures/block", ".png"); }
    @Override public ResourceLocation getAnimationResource(T model) { return res("animations", ".animation.json"); }
}
