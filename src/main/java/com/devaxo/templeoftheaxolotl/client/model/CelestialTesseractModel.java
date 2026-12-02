package com.devaxo.templeoftheaxolotl.client.model;
import com.devaxo.templeoftheaxolotl.item.CelestialTesseractItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
public final class CelestialTesseractModel extends GeoModel<CelestialTesseractItem> {
    private static final String N="temple_of_the_axolotl";
    @Override public ResourceLocation getModelResource(CelestialTesseractItem item){return ResourceLocation.fromNamespaceAndPath(N,"geo/celestial_tesseract.geo.json");}
    @Override public ResourceLocation getTextureResource(CelestialTesseractItem item){return ResourceLocation.fromNamespaceAndPath(N,"textures/item/celestial_tesseract.png");}
    @Override public ResourceLocation getAnimationResource(CelestialTesseractItem item){return ResourceLocation.fromNamespaceAndPath(N,"animations/celestial_tesseract.animation.json");}
}
