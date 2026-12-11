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
        float guiScale = workstation ? .69f : crane ? .057f : reef ? .46f : crystal ? .76f : .15f;
        if (context == ItemDisplayContext.GUI) {
            String name=((StructureGeoBlockItem)stack.getItem()).assetName();
            switch(name){
                case "celestial_table" -> fit(pose,0.5398193f,-0.1186802f,0.4739383f,0.1732197f);
                case "starry_pedestal" -> fit(pose,0.5341763f,-0.1421827f,0.4880640f,0.1993311f);
                case "cosmic_brewing_stand" -> fit(pose,0.5640913f,-0.0904167f,0.4378397f,0.1482975f);
                case "shipyard_crane" -> fit(pose,0.0602018f,-3.1328930f,4.8380619f,-1.2495424f);
                case "coral_reef_cute" -> fit(pose,0.4355520f,-0.0864509f,0.7727066f,0.1620327f);
                case "divine_cluster_cute" -> fit(pose,0.7136421f,-0.0225974f,0.3864783f,0.0528474f);
                case "abyssal_watergate" -> fit(pose,0.1585703f,-0.5318402f,2.0531473f,0.7867812f);
                default -> {pose.translate(.5,.47,.5);pose.mulPose(Axis.YP.rotationDegrees(145));pose.mulPose(Axis.XP.rotationDegrees(-28));pose.scale(guiScale,guiScale,guiScale);pose.translate(-.5,-.5,-.5);}
            }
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
    private static void fit(PoseStack pose,float scale,float x,float y,float z){
        pose.translate(.5-scale*x,.5-scale*y,.5-scale*z);
        pose.mulPose(Axis.YP.rotationDegrees(145));pose.mulPose(Axis.XP.rotationDegrees(-28));
        pose.scale(scale,scale,scale);pose.translate(-.5,-.51,-.5);
    }
}
