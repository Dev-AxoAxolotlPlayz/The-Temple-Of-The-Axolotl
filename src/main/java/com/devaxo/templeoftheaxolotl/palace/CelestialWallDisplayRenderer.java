package com.devaxo.templeoftheaxolotl.palace;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;

public final class CelestialWallDisplayRenderer implements BlockEntityRenderer<CelestialWallDisplayEntity>{
 public CelestialWallDisplayRenderer(BlockEntityRendererProvider.Context ctx){}
 @Override public void render(CelestialWallDisplayEntity be,float partial,PoseStack pose,MultiBufferSource buffer,int light,int overlay){
  if(be.item().isEmpty()||be.getLevel()==null)return;
  var s=be.getBlockState();var f=s.getValue(CelestialWallDisplayBlock.FACING);
  pose.pushPose();pose.translate(.5-f.getStepX()*.20,.5-f.getStepY()*.20,.5-f.getStepZ()*.20);
  switch(f){case NORTH->pose.mulPose(Axis.YP.rotationDegrees(180));case SOUTH->{}case EAST->pose.mulPose(Axis.YP.rotationDegrees(90));case WEST->pose.mulPose(Axis.YP.rotationDegrees(-90));case UP->pose.mulPose(Axis.XP.rotationDegrees(-90));case DOWN->pose.mulPose(Axis.XP.rotationDegrees(90));}
  pose.mulPose(Axis.ZP.rotationDegrees(-45f*be.rotation()));pose.scale(.48f,.48f,.48f);
  Minecraft.getInstance().getItemRenderer().renderStatic(be.item(),ItemDisplayContext.FIXED,s.getValue(CelestialWallDisplayBlock.GLOW)?LightTexture.FULL_BRIGHT:light,overlay,pose,buffer,be.getLevel(),0);pose.popPose();
 }
}
