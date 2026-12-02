package com.devaxo.templeoftheaxolotl.client.model;
import com.devaxo.templeoftheaxolotl.block.CoralFaunaBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
public final class CoralFaunaModel extends GeoModel<CoralFaunaBlockEntity> {
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",path);}
    @Override public ResourceLocation getModelResource(CoralFaunaBlockEntity block){return id("geo/coral_fauna_"+block.size()+".geo.json");}
    @Override public ResourceLocation getTextureResource(CoralFaunaBlockEntity block){return id(block.lunar()?"textures/block/lunar_coral.png":"textures/block/coral_fauna_flat.png");}
    @Override public ResourceLocation getAnimationResource(CoralFaunaBlockEntity block){return id("animations/coral_fauna.animation.json");}
}
