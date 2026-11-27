package com.devaxo.templeoftheaxolotl.client.renderer;

import com.devaxo.templeoftheaxolotl.client.model.StructureItemModel;
import com.devaxo.templeoftheaxolotl.item.StructureGeoBlockItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.renderer.GeoItemRenderer;

/** Scales large multi-block geo meshes into the inventory item viewport. */
public final class StructureItemRenderer extends GeoItemRenderer<StructureGeoBlockItem> {
    public StructureItemRenderer() {
        super(new StructureItemModel());
        addRenderLayer(new software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer<>(this));
    }
    @Override public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                                       MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        boolean crane = stack.getItem() instanceof StructureGeoBlockItem item && "shipyard_crane".equals(item.assetName());
        boolean reef = stack.getItem() instanceof StructureGeoBlockItem i && "coral_reef_cute".equals(i.assetName());
        boolean crystal = stack.getItem() instanceof StructureGeoBlockItem i && "divine_cluster_cute".equals(i.assetName());
        boolean workstation = stack.getItem() instanceof StructureGeoBlockItem i && (
                "celestial_grindstone".equals(i.assetName()) || "celestial_table".equals(i.assetName())
                || "starry_pedestal".equals(i.assetName()) || "cosmic_brewing_stand".equals(i.assetName()));
        float scale = workstation ? .45f : crane ? 0.12f : reef ? 0.70f : crystal ? 1.0f : 0.22f;
        float guiScale = workstation ? .80f : crane ? 0.096f : reef ? 0.68f : crystal ? 0.96f : 0.209f;
        if (context == ItemDisplayContext.GUI) {
            pose.translate(0.5, 0.22, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(145));
            pose.mulPose(Axis.XP.rotationDegrees(workstation ? -28 : 20));
            pose.scale(guiScale, guiScale, guiScale);
            pose.translate(-0.5, -0.5, -0.5);
        } else {
            pose.translate(0.5, 0.5, 0.5);
            if (workstation) pose.mulPose(Axis.XP.rotationDegrees(90));
            pose.scale(scale * (workstation ? 1.0f : 1.5f),
                    scale * (workstation ? 1.0f : 1.5f),
                    scale * (workstation ? 1.0f : 1.5f));
            pose.translate(-0.5, -0.5, -0.5);
        }
        super.renderByItem(stack, context, pose, buffers, light, overlay);
        pose.popPose();
    }
}
