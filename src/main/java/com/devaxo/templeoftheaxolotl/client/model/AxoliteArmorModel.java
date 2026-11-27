package com.devaxo.templeoftheaxolotl.client.model;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.item.AxoliteArmorItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/** The four standalone, custom textured Axolite Reefborn R6 armor models. */
public final class AxoliteArmorModel extends GeoModel<AxoliteArmorItem> {
    private static ResourceLocation resource(String path) {
        return ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, path);
    }

    @Override
    public ResourceLocation getModelResource(AxoliteArmorItem item) {
        return switch (item.getType()) {
            case HELMET -> resource("geo/axolite_helmet_r6.geo.json");
            case CHESTPLATE -> resource("geo/axolite_chestplate_r6.geo.json");
            case LEGGINGS -> resource("geo/axolite_leggings_r6.geo.json");
            case BOOTS -> resource("geo/axolite_boots_r6.geo.json");
            default -> resource("geo/axolite_helmet_r6.geo.json");
        };
    }

    @Override
    public ResourceLocation getTextureResource(AxoliteArmorItem item) {
        return switch (item.getType()) {
            case HELMET -> resource("textures/armor/axolite_reefborn_helmet_r6.png");
            case CHESTPLATE -> resource("textures/armor/axolite_reefborn_chestplate_r6.png");
            case LEGGINGS -> resource("textures/armor/axolite_reefborn_leggings_r6.png");
            case BOOTS -> resource("textures/armor/axolite_reefborn_boots_r6.png");
            default -> resource("textures/armor/axolite_reefborn_helmet_r6.png");
        };
    }

    @Override
    public ResourceLocation getAnimationResource(AxoliteArmorItem item) {
        return resource("animations/axolite_armor_r6.animation.json");
    }
}
