package com.devaxo.templeoftheaxolotl.client;
import java.util.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import com.devaxo.templeoftheaxolotl.grave.GraveLocatorPayload;
/** Two translucent square columns, no particles or chunk tickets, owner-only sync. */
@EventBusSubscriber(modid="temple_of_the_axolotl",value=Dist.CLIENT)
public final class GraveBeamRenderer extends RenderType {
 private static GraveLocatorPayload state=new GraveLocatorPayload("",List.of());
 private GraveBeamRenderer(String n,VertexFormat f,VertexFormat.Mode m,int size,boolean crumbling,boolean sort,Runnable setup,Runnable clear){super(n,f,m,size,crumbling,sort,setup,clear);}
 private static final RenderType BEAM=RenderType.create("tota_grave_beam",DefaultVertexFormat.POSITION_COLOR,VertexFormat.Mode.QUADS,4096,false,true,RenderType.CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setDepthTestState(NO_DEPTH_TEST).setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL).createCompositeState(false));
 public static void receive(GraveLocatorPayload p){state=p;}
 @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){state=new GraveLocatorPayload("",List.of());}
 @SubscribeEvent public static void render(RenderLevelStageEvent e){
  var mc=Minecraft.getInstance();if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL||mc.level==null||mc.player==null||!mc.level.dimension().location().toString().equals(state.dimension())||state.locations().isEmpty())return;
  var cam=e.getCamera().getPosition();var buffers=mc.renderBuffers().bufferSource();var consumer=buffers.getBuffer(BEAM);var matrix=e.getPoseStack().last().pose();
  for(BlockPos pos:state.locations()){Vec3 center=Vec3.atCenterOf(pos);if(center.subtract(cam).horizontalDistanceSqr()>512*512)continue;
   float x=(float)(center.x-cam.x),z=(float)(center.z-cam.z),y=(float)(pos.getY()+.35-cam.y);float top=Math.max(y+64,mc.level.getMaxBuildHeight()+32-(float)cam.y);
   column(consumer,matrix,x,y,z,top,.23f,190,155,255,65);column(consumer,matrix,x,y,z,top,.085f,230,255,250,205);
  }buffers.endBatch(BEAM);
 }
 private static void column(VertexConsumer c,org.joml.Matrix4f matrix,float x,float y,float z,float top,float rad,int r,int g,int b,int a){float[][] corners={{x-rad,z-rad},{x+rad,z-rad},{x+rad,z+rad},{x-rad,z+rad}};for(int i=0;i<4;i++){var p=corners[i];var q=corners[(i+1)%4];c.addVertex(matrix,p[0],y,p[1]).setColor(r,g,b,a);c.addVertex(matrix,q[0],y,q[1]).setColor(r,g,b,a);c.addVertex(matrix,q[0],top,q[1]).setColor(r,g,b,a);c.addVertex(matrix,p[0],top,p[1]).setColor(r,g,b,a);}}
}
