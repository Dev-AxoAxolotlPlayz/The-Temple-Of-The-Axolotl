package com.devaxo.templeoftheaxolotl.client.renderer;
import com.devaxo.templeoftheaxolotl.block.CoralFaunaBlockEntity;
import com.devaxo.templeoftheaxolotl.client.model.CoralFaunaModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
/** Fullbright actual geometry, no duplicate glow overlays or z-fighting. */
public final class CoralFaunaRenderer extends GeoBlockRenderer<CoralFaunaBlockEntity> {
    public CoralFaunaRenderer(BlockEntityRendererProvider.Context context){super(new CoralFaunaModel());}
    @Override public void render(CoralFaunaBlockEntity e,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        pose.pushPose();
        // Large fan occupies a positive-X/Z two-by-two footprint; rotate about its footprint center.
        if(!e.lunar()&&e.size()==3){pose.translate(1,0,1);pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90));pose.translate(-1,0,-1);}
        else if(!e.lunar()) {pose.translate(.5,0,.5);pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90));pose.translate(-.5,0,-.5);}
        super.render(e,partial,pose,buffers,e.lunar()?light:0x00F000F0,overlay);pose.popPose();
    }
    @Override public boolean shouldRenderOffScreen(CoralFaunaBlockEntity e){return false;}
    @Override public AABB getRenderBoundingBox(CoralFaunaBlockEntity e){
        return new AABB(e.getBlockPos()).inflate(e.size()==3?1.5:.9,0,e.size()==3?1.5:.9).expandTowards(0,4,0);
    }
}
