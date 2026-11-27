package com.devaxo.templeoftheaxolotl.client.model;
import com.devaxo.templeoftheaxolotl.entity.AtlanteanMerolotlEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
public class AtlanteanMerolotlModel extends GeoModel<AtlanteanMerolotlEntity> {
    private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",path); }
    @Override public ResourceLocation getModelResource(AtlanteanMerolotlEntity e) { return id("geo/merolotl.geo.json"); }
    @Override public ResourceLocation getTextureResource(AtlanteanMerolotlEntity e) { return id("textures/entity/merolotl.png"); }
    @Override public ResourceLocation getAnimationResource(AtlanteanMerolotlEntity e) { return id("animations/merolotl.animation.json"); }
    @Override public void setCustomAnimations(AtlanteanMerolotlEntity entity,long id,software.bernie.geckolib.animation.AnimationState<AtlanteanMerolotlEntity> state) {
        super.setCustomAnimations(entity,id,state);
        var root=getAnimationProcessor().getBone("root");
        if(root!=null) root.setRotX((float)Math.toRadians(net.minecraft.util.Mth.lerp(state.getPartialTick(),entity.xRotO,entity.getXRot())));
    }
}
