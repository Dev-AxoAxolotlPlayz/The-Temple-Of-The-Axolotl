package com.devaxo.templeoftheaxolotl.client.renderer;
import com.devaxo.templeoftheaxolotl.underworld.CharonFerryEntity;
import com.devaxo.templeoftheaxolotl.client.model.CharonFerryModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
public final class CharonFerryRenderer extends GeoEntityRenderer<CharonFerryEntity> {
 public CharonFerryRenderer(EntityRendererProvider.Context c){super(c,new CharonFerryModel());addRenderLayer(new software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer<>(this));}
 // GeckoLib defaults non-living body yaw to zero. Supply the actual ferry heading explicitly.
 private static float heading(CharonFerryEntity entity,float partial){return net.minecraft.util.Mth.rotLerp(partial,entity.yRotO,entity.getYRot());}
 @Override protected void applyRotations(CharonFerryEntity entity,com.mojang.blaze3d.vertex.PoseStack pose,float age,float ignoredYaw,float partial,float nativeScale){
  pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180F-heading(entity,partial)));
 }
 @Override public void render(CharonFerryEntity entity,float yaw,float partial,com.mojang.blaze3d.vertex.PoseStack pose,net.minecraft.client.renderer.MultiBufferSource buffers,int light){
  super.render(entity,yaw,partial,pose,buffers,light);
  // Depth-only hull interior mask, before the translucent fluid pass. Follow the ferry yaw.
  pose.pushPose();pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180F-heading(entity,partial)));var vc=buffers.getBuffer(net.minecraft.client.renderer.RenderType.waterMask());
  float[] z={-3.5F,-2.875F,-1.94F,-.875F,.125F,1.19F,2.125F,2.75F,3.5F};float[] w={.28F,.57F,.78F,.81F,.81F,.78F,.57F,.28F,.28F};
  for(int i=0;i<z.length-1;i++){float a=w[i],b=w[i+1],y=.08F;var mat=pose.last().pose();vc.addVertex(mat,-a,y,z[i]);vc.addVertex(mat,-b,y,z[i+1]);vc.addVertex(mat,b,y,z[i+1]);vc.addVertex(mat,a,y,z[i]);}pose.popPose();
 }
}
