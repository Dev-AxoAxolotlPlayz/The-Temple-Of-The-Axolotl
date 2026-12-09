package com.devaxo.templeoftheaxolotl.client.renderer;
import java.io.*;
import java.util.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import com.devaxo.templeoftheaxolotl.underworld.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.resources.ResourceLocation;
public final class ElysianGateRenderer implements BlockEntityRenderer<ElysianGateEntity> {
 private record Quad(int group,int material,int axis,int sign,int[][] positions){}
 private final Map<String,List<Quad>> meshes=new HashMap<>();
 private static final String[] TEXTURES={"","elysian_iron_block","elysian_pillar","elysian_wall_panel","elysian_wall_topper"};
 public ElysianGateRenderer(BlockEntityRendererProvider.Context ctx){}
 private List<Quad> load(String name){
  var id=ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","gate_mesh/"+name+".bin");
  try(var in=new DataInputStream(Minecraft.getInstance().getResourceManager().getResourceOrThrow(id).open())){int size=in.readInt();var out=new ArrayList<Quad>(size);for(int n=0;n<size;n++){int g=in.readUnsignedByte(),m=in.readUnsignedByte(),a=in.readUnsignedByte(),s=in.readByte();int[][] p=new int[4][3];for(int i=0;i<4;i++)for(int j=0;j<3;j++)p[i][j]=in.readUnsignedByte();out.add(new Quad(g,m,a,s,p));}return out;}catch(IOException ex){throw new IllegalStateException("Missing Elysian door mesh "+name,ex);}
 }
 @Override public boolean shouldRenderOffScreen(ElysianGateEntity e){return true;}
 @Override public void render(ElysianGateEntity be,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
  var state=be.getBlockState();if(!(state.getBlock() instanceof ElysianGateBlock gate)||state.getValue(ElysianGateBlock.PART)!=gate.width()/2)return;
  int w=gate.width();String name=w==7?"gates_of_elysium":"elysian_doors";var mesh=meshes.computeIfAbsent(name,this::load);
  float angle=be.previousAngle+(be.angle-be.previousAngle)*partial;
  pose.pushPose();pose.translate(.5,0,.5);pose.mulPose(Axis.YP.rotationDegrees(180-state.getValue(ElysianGateBlock.FACING).toYRot()));
  for(int group=0;group<3;group++){pose.pushPose();if(group!=0){float hinge=(w==7?2.5F:1.5F)*(group==1?-1:1);pose.translate(hinge,0,0);pose.mulPose(Axis.YP.rotationDegrees(group==1?-angle:angle));pose.translate(-hinge,0,0);}
   for(int material=1;material<=4;material++){String prefix=w==7&&be.getLevel()!=null&&com.devaxo.templeoftheaxolotl.grave.LimboRecovery.isLimbo(be.getLevel())&&UnderworldGeography.canonicalGate(be.getBlockPos())?(be.getBlockPos().getZ()==240?"asphodel":be.getBlockPos().getZ()==640?"mourning":be.getBlockPos().getZ()==1040?"tartarus":"elysian"):"elysian";var tex=ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","textures/block/"+TEXTURES[material].replace("elysian",prefix)+".png");var vc=buffers.getBuffer(RenderType.entityCutoutNoCull(tex));for(var q:mesh){if(q.group()!=group||q.material()!=material)continue;int axis=q.axis(),a=axis==0?1:0,b=axis==2?1:2;int[][] ps=q.positions();int minA=127,maxA=0,minB=127,maxB=0;for(var p:ps){minA=Math.min(minA,p[a]);maxA=Math.max(maxA,p[a]);minB=Math.min(minB,p[b]);maxB=Math.max(maxB,p[b]);}
    for(var p:ps){float u=(p[a]-minA)/16F,v=(maxB-p[b])/16F;vc.addVertex(pose.last().pose(),p[0]/16F-w/2F,p[1]/16F,p[2]/16F-.5F).setColor(255,255,255,255).setUv(u,v).setOverlay(overlay).setLight(light).setNormal(pose.last(),axis==0?q.sign():0,axis==1?q.sign():0,axis==2?q.sign():0);}
   }}pose.popPose();}
  pose.popPose();
 }
}
