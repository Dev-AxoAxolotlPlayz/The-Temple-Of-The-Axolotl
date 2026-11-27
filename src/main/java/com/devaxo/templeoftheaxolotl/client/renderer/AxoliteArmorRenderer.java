package com.devaxo.templeoftheaxolotl.client.renderer;

import com.devaxo.templeoftheaxolotl.client.model.AxoliteArmorModel;
import com.devaxo.templeoftheaxolotl.item.AxoliteArmorItem;
import net.minecraft.world.entity.EquipmentSlot;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/** Bind each R6 piece to the native humanoid parts for walking, swimming, and poses. */
public final class AxoliteArmorRenderer extends GeoArmorRenderer<AxoliteArmorItem> {
    public AxoliteArmorRenderer() {
        super(new AxoliteArmorModel());
        addRenderLayer(new software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer<>(this));
    }

    @Override
    public GeoBone getHeadBone(GeoModel<AxoliteArmorItem> model) {
        return model.getBone("bipedHead").orElse(null);
    }

    @Override
    public GeoBone getBodyBone(GeoModel<AxoliteArmorItem> model) {
        return model.getBone("bipedBody").orElse(null);
    }

    @Override
    public GeoBone getRightArmBone(GeoModel<AxoliteArmorItem> model) {
        return model.getBone("bipedRightArm").orElse(null);
    }

    @Override
    public GeoBone getLeftArmBone(GeoModel<AxoliteArmorItem> model) {
        return model.getBone("bipedLeftArm").orElse(null);
    }

    @Override
    public GeoBone getRightLegBone(GeoModel<AxoliteArmorItem> model) {
        return model.getBone("bipedRightLeg").orElse(null);
    }

    @Override
    public GeoBone getLeftLegBone(GeoModel<AxoliteArmorItem> model) {
        return model.getBone("bipedLeftLeg").orElse(null);
    }

    @Override
    public GeoBone getRightBootBone(GeoModel<AxoliteArmorItem> model) {
        return model.getBone("bipedRightLeg").orElse(null);
    }

    @Override
    public GeoBone getLeftBootBone(GeoModel<AxoliteArmorItem> model) {
        return model.getBone("bipedLeftLeg").orElse(null);
    }

    // Leggings include a body-mounted waistband, in addition to both moving legs.
    @Override
    protected void applyBoneVisibilityBySlot(EquipmentSlot currentSlot) {
        super.applyBoneVisibilityBySlot(currentSlot);
        if (currentSlot == EquipmentSlot.LEGS) {
            setBoneVisible(this.body, true);
        }
    }
}
