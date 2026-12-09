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
 private static long lastPingCycle=Long.MIN_VALUE;
 private static int pingCount;
 private static Vec3 fragmentFrom,fragmentTo;private static long fragmentAt;
 private static Vec3 fragmentPosition(){if(fragmentTo==null)return null;double t=Math.max(0,Math.min(1,(System.nanoTime()-fragmentAt)/500_000_000.0));return fragmentFrom.lerp(fragmentTo,t);}
 private static final int[] FRAGMENT_COLORS={0xbcc6d5,0x9fdda3,0xbd91ed,0xf06b49,0xf4d67d};
 private static boolean limboTracking(Minecraft mc){return mc.level!=null&&mc.player!=null&&mc.level.dimension().location().toString().equals("temple_of_the_axolotl:limbo")&&state.dimension().equals("temple_of_the_axolotl:limbo")&&!state.locations().isEmpty();}
 private static void resetPings(){lastPingCycle=Long.MIN_VALUE;pingCount=0;}
 @SubscribeEvent public static void countPings(net.neoforged.neoforge.client.event.ClientTickEvent.Post e){
  var mc=Minecraft.getInstance();if(!limboTracking(mc)){resetPings();return;}if(mc.isPaused())return;
  long cycle=mc.level.getGameTime()/20;
  if(cycle!=lastPingCycle){lastPingCycle=cycle;pingCount=pingCount%20+1;}
 }
 private GraveBeamRenderer(String n,VertexFormat f,VertexFormat.Mode m,int size,boolean crumbling,boolean sort,Runnable setup,Runnable clear){super(n,f,m,size,crumbling,sort,setup,clear);}
 private static final RenderType BEAM=RenderType.create("tota_grave_beam",DefaultVertexFormat.POSITION_COLOR,VertexFormat.Mode.QUADS,4096,false,true,RenderType.CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setDepthTestState(NO_DEPTH_TEST).setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL).createCompositeState(false));
 private static final RenderType GROUND=RenderType.create("tota_ground_effects",DefaultVertexFormat.POSITION_COLOR,VertexFormat.Mode.QUADS,32768,false,true,RenderType.CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL).createCompositeState(false));
 private static void surfaceQuad(VertexConsumer v,org.joml.Matrix4f m,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int rgb,int alpha){for(Vec3 pt:List.of(a,b,c,d))v.addVertex(m,(float)pt.x,(float)pt.y,(float)pt.z).setColor(rgb>>16&255,rgb>>8&255,rgb&255,alpha);}
 private static void stroke(VertexConsumer v,org.joml.Matrix4f m,Vec3 o,double ax,double az,double bx,double bz,double width,int alpha){Vec3 a=o.add(ax,0,az),b=o.add(bx,0,bz),d=b.subtract(a);if(d.horizontalDistanceSqr()<1e-8)return;Vec3 side=new Vec3(-d.z,0,d.x).normalize().scale(width);surfaceQuad(v,m,a.add(side),b.add(side),b.subtract(side),a.subtract(side),0x64F6FF,alpha);}
 private static void sigil(VertexConsumer v,org.joml.Matrix4f m,Vec3 o,int elapsed){int alpha=Math.min(245,120+(elapsed-54)*6);for(double radius:new double[]{1.5,1.37})for(int i=0;i<80;i++){double a=i*Math.PI/40,b=(i+1)*Math.PI/40;stroke(v,m,o,Math.cos(a)*radius,Math.sin(a)*radius,Math.cos(b)*radius,Math.sin(b)*radius,.026,alpha);}stroke(v,m,o,-.64,-.39,.64,-.39,.036,alpha);stroke(v,m,o,-.64,.39,.64,.39,.036,alpha);for(int side:new int[]{-1,1}){stroke(v,m,o,side*.64,-.39,side*.64,.39,.036,alpha);for(int k=-1;k<=1;k++)stroke(v,m,o,side*.64,k*.23,side*1.04,k*.36,.036,alpha);stroke(v,m,o,side*.27-.045,-.10,side*.27+.045,-.10,.065,alpha);}stroke(v,m,o,-.15,.16,.15,.16,.03,alpha);}
 private static double mistDensity(double x,double z,Vec3 cam){
  if(!com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.inside(x,z)||z>=1600)return 0;
  double shore=Math.abs(x-com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.center(z))-com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.bank(z);
  double edge=smooth(shore/5.0),fade=smooth((40-Math.hypot(x-cam.x,z-cam.z))/14.0);
  double density=1;for(int border:com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.BORDERS)density-=.25*smooth((z-border+18)/36.0);
  double noise=.82+.18*Math.sin(x*.16+Math.sin(z*.12))*Math.cos(z*.14);
  return Math.max(0,density)*edge*fade*noise*smooth((1600-z)/18.0);
 }
 private static double smooth(double x){double t=Math.max(0,Math.min(1,x));return t*t*(3-2*t);}
 private static void mistVertex(VertexConsumer v,org.joml.Matrix4f m,Vec3 cam,int x,int z,double y,double density,int layer){
  int alpha=(int)Math.round(density*(24-layer*4));
  v.addVertex(m,(float)(x-cam.x),(float)(y+.12+layer*.28-cam.y),(float)(z-cam.z)).setColor(187,198,212,Math.max(0,alpha));
 }
 private static void mist(Minecraft mc,VertexConsumer v,org.joml.Matrix4f m,Vec3 cam){
  var l=mc.level;int step=4,n=23,x0=(int)Math.floor(cam.x/step)*step-44,z0=(int)Math.floor(cam.z/step)*step-44;
  double[][] y=new double[n][n],density=new double[n][n];boolean[][] loaded=new boolean[n][n];
  for(int i=0;i<n;i++)for(int j=0;j<n;j++){
   int x=x0+i*step,z=z0+j*step;loaded[i][j]=l.hasChunk(x>>4,z>>4);if(!loaded[i][j])continue;
   density[i][j]=mistDensity(x,z,cam);
   y[i][j]=Math.max(com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.WATER+1,com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.surface(x,z)+1);
  }
  for(int layer=0;layer<4;layer++)for(int i=0;i<n-1;i++)for(int j=0;j<n-1;j++){
   if(!loaded[i][j]||!loaded[i+1][j]||!loaded[i+1][j+1]||!loaded[i][j+1])continue;
   if(density[i][j]+density[i+1][j]+density[i+1][j+1]+density[i][j+1]<.015)continue;
   int x=x0+i*step,z=z0+j*step;
   mistVertex(v,m,cam,x,z,y[i][j],density[i][j],layer);
   mistVertex(v,m,cam,x+step,z,y[i+1][j],density[i+1][j],layer);
   mistVertex(v,m,cam,x+step,z+step,y[i+1][j+1],density[i+1][j+1],layer);
   mistVertex(v,m,cam,x,z+step,y[i][j+1],density[i][j+1],layer);
  }
 }
 public static void receive(GraveLocatorPayload p){Vec3 next=p.locations().size()>1&&p.dimension().equals("temple_of_the_axolotl:limbo")?Vec3.atCenterOf(p.locations().get(1)):null;Vec3 previous=fragmentPosition();if(next==null){fragmentFrom=fragmentTo=null;}else if(!next.equals(fragmentTo)){fragmentFrom=previous==null||!p.dimension().equals(state.dimension())||previous.distanceToSqr(next)>64?next:previous;fragmentTo=next;fragmentAt=System.nanoTime();}state=p;}
 @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){receive(new GraveLocatorPayload("",List.of()));resetPings();}
 @SubscribeEvent public static void render(RenderLevelStageEvent e){
  var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
  if(e.getStage()==RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS){
   if(mc.level.dimension().location().toString().equals("temple_of_the_axolotl:limbo")){var fogBuffers=mc.renderBuffers().bufferSource();mist(mc,fogBuffers.getBuffer(GROUND),e.getModelViewMatrix(),e.getCamera().getPosition());fogBuffers.endBatch(GROUND);}return;
  }
  if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL)return;
  var cam=e.getCamera().getPosition();var buffers=mc.renderBuffers().bufferSource();var consumer=buffers.getBuffer(BEAM);var matrix=e.getModelViewMatrix();
  boolean limbo=mc.level.dimension().location().toString().equals("temple_of_the_axolotl:limbo");
  if(limboTracking(mc)){
   float partial=e.getPartialTick().getGameTimeDeltaPartialTick(false);
   var eye=mc.player.getEyePosition(partial);
   if(mc.player.getVehicle() instanceof com.devaxo.templeoftheaxolotl.underworld.CharonFerryEntity ferry){double yaw=Math.toRadians(net.minecraft.util.Mth.rotLerp(partial,ferry.yRotO,ferry.getYRot()));eye=ferry.getPosition(partial).add(-Math.sin(yaw)*.125,mc.player.getEyeY()-mc.player.getY()-.25,Math.cos(yaw)*.125);}
   double phase=(mc.level.getGameTime()%20+partial)/20.0;
   directional(consumer,matrix,eye,cam,Vec3.atCenterOf(state.locations().get(0)),phase,-.16,0xffffff);
   if(pingCount==20&&lastPingCycle==mc.level.getGameTime()/20&&state.locations().size()>1){
    BlockPos fragment=state.locations().get(1);
    int region=com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.region(fragment.getX(),fragment.getZ());
    directional(consumer,matrix,eye,cam,fragmentPosition()==null?Vec3.atCenterOf(fragment):fragmentPosition(),phase,-.34,FRAGMENT_COLORS[Math.max(0,Math.min(FRAGMENT_COLORS.length-1,region))]);
   }
  }
  for(BlockPos pos:!limbo&&mc.level.dimension().location().toString().equals(state.dimension())?state.locations():java.util.List.<BlockPos>of()){Vec3 center=Vec3.atCenterOf(pos);if(center.subtract(cam).horizontalDistanceSqr()>512*512)continue;
   float x=(float)(center.x-cam.x),z=(float)(center.z-cam.z),y=(float)(pos.getY()+.35-cam.y);float top=Math.max(y+64,mc.level.getMaxBuildHeight()+32-(float)cam.y);
   column(consumer,matrix,x,y,z,top,.23f,190,155,255,65);column(consumer,matrix,x,y,z,top,.085f,230,255,250,205);
  }
  for(var key:java.util.List.of(mc.player.getMainHandItem(),mc.player.getOffhandItem())){
   if(!key.is(com.devaxo.templeoftheaxolotl.item.ModItems.GRAVE_KEY.get()))continue;
   var tag=key.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
   if(!tag.contains("grave_pos")||!mc.level.dimension().location().toString().equals(tag.getString("grave_dimension")))continue;
   var eye=mc.player.getEyePosition();var target=Vec3.atCenterOf(BlockPos.of(tag.getLong("grave_pos")));
   var dir=new Vec3(target.x-eye.x,0,target.z-eye.z);double distance=dir.length();if(distance<.1)continue;dir=dir.normalize();
   double phase=(mc.level.getGameTime()%20)/20.0;double start=Math.min(distance,.45+phase*4);double end=Math.min(distance,start+1.8);
   if(end<=start)continue;Vec3 a=eye.add(0,-.16,0).add(dir.scale(start)).subtract(cam),b=eye.add(0,-.16,0).add(dir.scale(end)).subtract(cam);
   Vec3 side=new Vec3(-dir.z,0,dir.x).scale(.045);
   quad(consumer,matrix,a.add(side),b.add(side),b.subtract(side),a.subtract(side));
   Vec3 up=new Vec3(0,.045,0);quad(consumer,matrix,a.add(up),b.add(up),b.subtract(up),a.subtract(up));
   break;
  }
  buffers.endBatch(BEAM);if(RecallClient.elapsed>=54&&RecallClient.elapsed<80){var ground=buffers.getBuffer(GROUND);sigil(ground,matrix,mc.player.position().add(0,.08,0).subtract(cam),RecallClient.elapsed);buffers.endBatch(GROUND);}
 }
 private static void directional(VertexConsumer c,org.joml.Matrix4f m,Vec3 eye,Vec3 cam,Vec3 target,double phase,double height,int rgb){
  Vec3 dir=new Vec3(target.x-eye.x,0,target.z-eye.z);double distance=dir.length();if(distance<.1)return;dir=dir.normalize();
  double start=Math.min(distance,.45+phase*4),end=Math.min(distance,2.25+phase*4);if(end<=start)return;
  Vec3 a=eye.add(0,height,0).add(dir.scale(start)).subtract(cam),b=eye.add(0,height,0).add(dir.scale(end)).subtract(cam);
  Vec3 side=new Vec3(-dir.z,0,dir.x).scale(.045),up=new Vec3(0,.045,0);
  int alpha=(int)Math.round(230*smooth(phase/.15)*smooth((1-phase)/.2));surfaceQuad(c,m,a.add(side),b.add(side),b.subtract(side),a.subtract(side),rgb,alpha);surfaceQuad(c,m,a.add(up),b.add(up),b.subtract(up),a.subtract(up),rgb,alpha);
 }
 private static void quad(VertexConsumer c,org.joml.Matrix4f m,Vec3 a,Vec3 b,Vec3 d,Vec3 e){quad(c,m,a,b,d,e,0xffffff);}
 private static void quad(VertexConsumer c,org.joml.Matrix4f m,Vec3 a,Vec3 b,Vec3 d,Vec3 e,int rgb){for(Vec3 p:java.util.List.of(a,b,d,e))c.addVertex(m,(float)p.x,(float)p.y,(float)p.z).setColor((rgb>>16)&255,(rgb>>8)&255,rgb&255,230);}
 private static void column(VertexConsumer c,org.joml.Matrix4f matrix,float x,float y,float z,float top,float rad,int r,int g,int b,int a){float[][] corners={{x-rad,z-rad},{x+rad,z-rad},{x+rad,z+rad},{x-rad,z+rad}};for(int i=0;i<4;i++){var p=corners[i];var q=corners[(i+1)%4];c.addVertex(matrix,p[0],y,p[1]).setColor(r,g,b,a);c.addVertex(matrix,q[0],y,q[1]).setColor(r,g,b,a);c.addVertex(matrix,q[0],top,q[1]).setColor(r,g,b,a);c.addVertex(matrix,p[0],top,p[1]).setColor(r,g,b,a);}}
}
