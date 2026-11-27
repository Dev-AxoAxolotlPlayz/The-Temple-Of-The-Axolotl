package com.devaxo.templeoftheaxolotl.client.model;
import com.devaxo.templeoftheaxolotl.entity.EldritchSeaMineEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
public final class EldritchSeaMineModel extends GeoModel<EldritchSeaMineEntity> {
    private ResourceLocation at(String file){return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",file);}
    @Override public ResourceLocation getModelResource(EldritchSeaMineEntity e){return at("geo/eldritch_sea_mine.geo.json");}
    @Override public ResourceLocation getTextureResource(EldritchSeaMineEntity e){return at("textures/entity/eldritch_sea_mine.png");}
    @Override public ResourceLocation getAnimationResource(EldritchSeaMineEntity e){return at("animations/eldritch_sea_mine.animation.json");}
}
