package com.devaxo.templeoftheaxolotl.client;
import com.devaxo.templeoftheaxolotl.promise.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import com.google.gson.*;
import java.util.*;
import java.io.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.model.PlayerModel;
@EventBusSubscriber(modid="temple_of_the_axolotl",value=Dist.CLIENT)
public final class PromiseWearableRender {
 private static boolean renderingBody;
 private static boolean beamOnly;
 private static final List<Vec3> beamPoints=new ArrayList<>();
 private static Vec3 bodyOffset=Vec3.ZERO;
 public static boolean isFirstPersonBody(net.minecraft.world.entity.LivingEntity entity){
   return renderingBody && entity==Minecraft.getInstance().player;
 }
 // Body offset technique adapted from First-Person Model, MIT, copyright 2019 tr7zw.
 private static Vec3 immersiveOffset(AbstractClientPlayer player,float partial){
   float yaw=net.minecraft.util.Mth.rotLerp(partial,player.yBodyRotO,player.yBodyRot);
   float pitch=net.minecraft.util.Mth.lerp(partial,player.xRotO,player.getXRot());
   double distance=player.isVisuallySwimming()?(pitch>0?.60:.50):player.isCrouching()?.27:player.isPassenger()?.20:.25;
   double angle=Math.toRadians(yaw);
   double vertical=player.isVisuallySwimming()&&pitch>0&&player.isUnderWater()?.6*Math.sin(Math.toRadians(pitch)):0;
   return new Vec3(distance*Math.sin(angle),vertical,-distance*Math.cos(angle));
 }
 private static boolean usingCommandWhistle(net.minecraft.world.entity.LivingEntity player){return player!=null&&player.isUsingItem()&&player.getUseItem().getItem() instanceof com.devaxo.templeoftheaxolotl.item.SeashellCommandWhistleItem;}
 @SubscribeEvent public static void hands(net.neoforged.neoforge.client.event.RenderHandEvent e){
   var mc=Minecraft.getInstance();if(FirstPersonModelMode.enabled()&&mc.player!=null&&mc.options.getCameraType().isFirstPerson()&&PromiseVisualState.get(mc.player.getUUID()).equipped()&&!mc.player.isInvisible()&&!usingCommandWhistle(mc.player))e.setCanceled(true);
 }
 static ResourceLocation id(String p){return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",p);}
 static final ResourceLocation TEX=id("textures/entity/axoluthus_promise.png");
 // Full Promise emissiveness comes from MAX_LIGHT supplied to every vertex.
 // The authored glowmask and base texture are pixel-identical, with binary
 // alpha (0 or 255), so a translucent blending pass is unnecessary.
 // entityTranslucentEmissive uses a late translucent draw bucket and can be
 // incorrectly obscured/sorted against distant portals or other translucent
 // world geometry. The cutout entity pass writes depth reliably while still
 // rendering the entire wearable mesh at full brightness, including in the
 // chestplate layer and first-person body replay.
 private static final RenderType PROMISE_FULLBRIGHT=RenderType.entityCutoutNoCull(TEX);
 // Swimming uses a separate root pitch from regular IK/mining/locomotion.
 // The tentacle chains grow along local +Z; positive local X rotates them
 // toward model -Y, i.e. down the torso toward the player's feet.
 private static final float SWIM_ROOT_DOWN_DEGREES=55f;
 private static final float SWIM_ROOT_FEET_BONUS_DEGREES=35f;
 static final Map<UUID, Map<String,float[]>> POSES=new WeakHashMap<>();
 static Map<String,float[]> currentPose;
 static float blend;
 static final Map<UUID,Long> TIMES=new WeakHashMap<>();
 static final Map<String,List<JsonObject>> CHILDREN=new HashMap<>();
 static JsonArray bones; static JsonObject animations; static boolean failed; static Vec3 tip; static Vec3 tangent; static Vec3 target; static Vec3 renderTarget; static PromiseRig.Chain chain; static boolean swimmingStroke; static double strokeTime;
 // Keep the stroke phase continuous when Space boost toggles. Multiplying the
 // absolute world tick by 1.5 would jump the tentacles to a different pose.
 private static final class SwimClock { double lastTick = Double.NaN; double phase; }
 private static final Map<UUID, SwimClock> SWIM_CLOCKS = new HashMap<>();
 private static Object swimClockWorld;
 private static double swimClock(AbstractClientPlayer player,float partial){
   Object world=Minecraft.getInstance().level;
   if(swimClockWorld!=world){SWIM_CLOCKS.clear();swimClockWorld=world;}
   var clock=SWIM_CLOCKS.computeIfAbsent(player.getUUID(),k->new SwimClock());
   double now=player.tickCount+partial;
   if(!Double.isFinite(clock.lastTick)||now<clock.lastTick||now-clock.lastTick>40){clock.phase=now;clock.lastTick=now;}
   else{clock.phase+=(now-clock.lastTick)*(com.devaxo.templeoftheaxolotl.event.PromiseOxygenSwimBoost.isVisuallyBoosting(player)?1.5:1.0);clock.lastTick=now;}
   return clock.phase;
 }

 static JsonObject load(String path)throws IOException{try(var r=Minecraft.getInstance().getResourceManager().getResourceOrThrow(id(path)).openAsReader()){return JsonParser.parseReader(r).getAsJsonObject();}}
 static float[] vec(JsonObject o,String k){if(!o.has(k))return new float[3];var a=o.getAsJsonArray(k);return new float[]{a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.size()>2?a.get(2).getAsFloat():0};}
 @SubscribeEvent public static void firstPerson(RenderLevelStageEvent e){
 var mc=Minecraft.getInstance();if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES||mc.player==null||mc.screen!=null||mc.getCameraEntity()!=mc.player||!mc.options.getCameraType().isFirstPerson())return;
 // Riptide rotates the player model; never replay the first-person body during spin.
 if(mc.player.isAutoSpinAttack())return;
 var snap=PromiseVisualState.get(mc.player.getUUID());if(!snap.equipped()||mc.player.isInvisible())return;
 float partial=e.getPartialTick().getGameTimeDeltaPartialTick(false);
 var pose=e.getPoseStack();var offset=mc.player.getPosition(partial).subtract(e.getCamera().getPosition());
 var buffers=mc.renderBuffers().bufferSource();var dispatcher=mc.getEntityRenderDispatcher();int light=dispatcher.getPackedLightCoords(mc.player,partial);
 var renderer=dispatcher.getRenderer(mc.player);
 boolean immersive=FirstPersonModelMode.enabled()&&!usingCommandWhistle(mc.player);
 bodyOffset=immersive?immersiveOffset(mc.player,partial):Vec3.ZERO;
 pose.pushPose();
 try{
   pose.translate(offset.x+bodyOffset.x,offset.y+bodyOffset.y,offset.z+bodyOffset.z);
   if(renderer instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer pr){
     var model=pr.getModel(); boolean head=model.head.visible,hat=model.hat.visible;
     pose.pushPose();
     try{if(immersive){renderingBody=true;pr.render(mc.player,mc.player.getYRot(),partial,pose,buffers,light);}
         else{beamOnly=true;prepareBeamPose(pr,mc.player,pose,partial);renderChestplate(mc.player,model,pose,buffers,light,partial);}}
     finally{pose.popPose();renderingBody=false;beamOnly=false;model.head.visible=head;model.hat.visible=hat;}
   }
   // The registered chestplate layer renders during PlayerRenderer.render,
   // with the exact animated torso ModelPart already prepared by vanilla.
 }finally{bodyOffset=Vec3.ZERO;renderingBody=false;pose.popPose();}
 buffers.endBatch();
 }
 private static void prepareBeamPose(net.minecraft.client.renderer.entity.player.PlayerRenderer renderer,AbstractClientPlayer player,PoseStack pose,float partial){
   var access=(com.devaxo.templeoftheaxolotl.mixin.PromisePlayerPoseInvoker)renderer;var model=renderer.getModel();
   access.tota$prepare(player);model.attackTime=player.getAttackAnim(partial);model.riding=player.isPassenger()&&player.getVehicle()!=null&&player.getVehicle().shouldRiderSit();model.young=player.isBaby();
   float body=net.minecraft.util.Mth.rotLerp(partial,player.yBodyRotO,player.yBodyRot),head=net.minecraft.util.Mth.rotLerp(partial,player.yHeadRotO,player.yHeadRot),yaw=head-body;
   if(model.riding&&player.getVehicle() instanceof net.minecraft.world.entity.LivingEntity mount){body=net.minecraft.util.Mth.rotLerp(partial,mount.yBodyRotO,mount.yBodyRot);yaw=net.minecraft.util.Mth.wrapDegrees(head-body);float clamped=net.minecraft.util.Mth.clamp(yaw,-85,85);body=head-clamped;if(clamped*clamped>2500)body+=clamped*.2F;yaw=head-body;}
   float pitch=net.minecraft.util.Mth.lerp(partial,player.xRotO,player.getXRot()),age=player.tickCount+partial;
   float scale=player.getScale();pose.scale(scale,scale,scale);access.tota$rotations(player,pose,age,body,partial,scale);pose.scale(-1,-1,1);access.tota$scale(player,pose,partial);pose.translate(0,-1.501,0);
   float amount=model.riding?0:Math.min(1,player.walkAnimation.speed(partial)),limb=model.riding?0:player.walkAnimation.position(partial);
   model.prepareMobModel(player,limb,amount,partial);model.setupAnim(player,limb,amount,age,yaw,pitch);
 }
 static void renderChestplate(AbstractClientPlayer player,PlayerModel<AbstractClientPlayer> model,PoseStack pose,MultiBufferSource buffers,int light,float partial){
 if(!beamOnly&&!FirstPersonModelMode.enabled()&&Minecraft.getInstance().player==player&&Minecraft.getInstance().options.getCameraType().isFirstPerson()&&Minecraft.getInstance().screen==null)return;
 var snap=PromiseVisualState.get(player.getUUID());if(!snap.equipped()||player.isInvisible()||failed)return;
 if(bones==null)try{bones=load("geo/axoluthus_promise.geo.json").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");animations=load("animations/axoluthus_promise.animation.json").getAsJsonObject("animations");CHILDREN.clear();for(var el:bones){var bone=el.getAsJsonObject();if(bone.has("parent"))CHILDREN.computeIfAbsent(bone.get("parent").getAsString(),k->new ArrayList<>()).add(bone);}}catch(Exception ex){failed=true;return;}
 // GUI inventory preview is rendered in a different coordinate frame from the world.
 // Never interpolate its bones against world-space IK or update world pose caches.
 boolean inventoryPreview = Minecraft.getInstance().screen != null
         && player == Minecraft.getInstance().player;
 if (inventoryPreview) {
     blend = 1.0F;
     currentPose = new HashMap<>();
 } else {
     long now=System.nanoTime(); Long previous=TIMES.put(player.getUUID(),now);
     blend=previous==null?1:(float)(1-Math.exp(-14*Math.min(.1,Math.max(0,(now-previous)*1e-9))));
     currentPose=POSES.computeIfAbsent(player.getUUID(),k->new HashMap<>());
 }
 // Layer rendering supplies the same transformed coordinate frame as ordinary
 // chest armor. Capture the player's feet in that frame BEFORE moving into the
 // torso model part, so absolute server contacts still meet their world blocks.
 var base=pose.last().pose().transformPosition(new org.joml.Vector3f(0,1.501f,0));
 Vec3 renderOrigin=new Vec3(base.x,base.y,base.z);
 beamWorldOffset=inventoryPreview?null:player.getPosition(partial).subtract(renderOrigin);WATER_CACHE.clear();
 pose.pushPose();
 // Crucial: this is the actual animated body ModelPart, not a hand-authored
 // crouch/swim/Elytra rotation. It inherits all upstream renderer transforms.
 model.body.translateAndRotate(pose);
 // Blockbench exports these bones in model coordinates (Y up, 24px player).
 // Reconcile that with vanilla's body-part coordinates (Y down from shoulder).
 pose.scale(-1,-1,1);
 pose.translate(0,-24.0/16.0,0);
 var vc=buffers.getBuffer(PROMISE_FULLBRIGHT);
 // Even when the world is dark, the entire Promise mesh retains its own light.
 light=0x00F000F0;

 strokeTime=swimClock(player,partial);
 float scale=1+.03f*snap.upgrade();
 var spineV=pose.last().pose().transformPosition(new org.joml.Vector3f(0,1.15f,0));Vec3 spine=new Vec3(spineV.x,spineV.y,spineV.z);
 for(var el:bones){var b=el.getAsJsonObject();String name=b.get("name").getAsString();if(!name.contains("_Root_"))continue;pose.pushPose();float[] pivot=vec(b,"pivot");pose.translate(pivot[0]/16,pivot[1]/16,pivot[2]/16);pose.scale(scale,scale,scale);tip=null;chain=PromiseRig.CHAINS.stream().filter(c->c.root().equals(name)).findFirst().orElse(null);int slot=PromiseRig.CHAINS.indexOf(chain);if(slot<0){pose.popPose();continue;}swimmingStroke=!inventoryPreview&&snap.locomotionArm(slot)&&player.isInWater()&&player.isSwimming();recallBlend=snap.recallBlend(slot,partial);recallDormant=animations.getAsJsonObject("dormant_tentacle_idle").getAsJsonObject("bones");var anim=animations.getAsJsonObject((recallBlend>=0||snap.enabled(slot))?"active_tentacle_idle":"dormant_tentacle_idle").getAsJsonObject("bones");Vec3 contact=!inventoryPreview&&snap.enabled(slot)&&(!snap.locomotionArm(slot)||player.getSwimAmount(partial)<0.001f)&&!swimmingStroke?snap.target(slot):null;
 // The tentacle IK and its glowing contact geometry both work in the current
 // render coordinate frame; do not rotate contacts with the wearer's torso.
 renderTarget=contact==null?null:renderOrigin.add(contact.subtract(player.getPosition(partial)).subtract(bodyOffset));
 target=renderTarget;
 if(beamOnly){beamPoints.clear();if(contact==null){pose.popPose();continue;}beamPoints.add(spine);}
drawBone(b,anim,pose,vc,light, !beamOnly && !(player==Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson() && !snap.enabled(slot)));pose.popPose(); if(tip!=null && contact!=null){if(beamOnly){beamPoints.add(tip);renderSpinalBeam(buffers,beamPoints);}Vec3 endpoint=renderTarget;int face=snap.face(slot);
 if(snap.locomotionArm(slot)&&face>=0&&face<6){var f=net.minecraft.core.Direction.from3DDataValue(face);Vec3 normal=new Vec3(f.getStepX(),f.getStepY(),f.getStepZ());Vec3 neck=endpoint.add(normal.scale(.18));curve(buffers,tip,neck,tangent,true);cup(buffers,endpoint,normal,player.tickCount+partial);}
 else curve(buffers,tip,endpoint,tangent,snap.locomotionArm(slot)); vc=buffers.getBuffer(PROMISE_FULLBRIGHT);}}
 pose.popPose();beamWorldOffset=null;WATER_CACHE.clear();}
 static float recallBlend=-1; static JsonObject recallDormant;
 static void drawBone(JsonObject b,JsonObject anim,PoseStack pose,VertexConsumer vc,int light,boolean physical){
 String name=b.get("name").getAsString();float[] p=vec(b,"pivot"),r=vec(b,"rotation");if(anim.has(name)){var a=anim.getAsJsonObject(name);if(a.has("rotation")&&a.get("rotation").isJsonObject()){var rr=vec(a.getAsJsonObject("rotation"),"vector");for(int i=0;i<3;i++)r[i]+=rr[i]*(recallBlend>=0?1-recallBlend:1);}}
 if(recallBlend>=0&&recallDormant.has(name)){var a=recallDormant.getAsJsonObject(name);if(a.has("rotation")&&a.get("rotation").isJsonObject()){var rr=vec(a.getAsJsonObject("rotation"),"vector");for(int i=0;i<3;i++)r[i]+=rr[i]*recallBlend;}}
 // Root fan uses the reversed Z convention exactly once.
 if(chain!=null && name.equals(chain.root())) r[2]=(float)PromiseRig.clampZ(chain,0,-r[2]);
 // Constrained local aiming, starting at the authored pose. No physics writes.
 if(target!=null && chain!=null){
   int index=chain.bones().indexOf(name);
   if(index>=0){
     var local=new org.joml.Matrix4f(pose.last().pose()).rotateZ((float)Math.toRadians(r[2])).invert().transformPosition(new org.joml.Vector3f((float)renderTarget.x,(float)renderTarget.y,(float)renderTarget.z));
     double yaw=Math.toDegrees(Math.atan2(local.x,local.z));
     double pitch=-Math.toDegrees(Math.atan2(local.y,Math.hypot(local.x,local.z)));
     r[1]=(float)PromiseRig.clampY(chain,r[1]*.65+yaw*.35);
     r[0]=(float)PromiseRig.clampX(r[0]*.65+pitch*.35);
   }
 }

 if(swimmingStroke && chain!=null){
   int i=chain.bones().indexOf(name);
   if(i>=0){
     double phase=(strokeTime%24)/24.0;
     double wave=Math.cos(phase*2*Math.PI-i*.32);
     if(i==0){
       // All six locomotion roots aim down the actual animated torso to the
       // feet during swimming: 55 degrees downward + 35 degrees extra tilt.
       // Root pitch intentionally bypasses clampX(+/-7.5), which is for the
       // smaller joint corrections in normal locomotion and swimming strokes.
       r[0]=SWIM_ROOT_DOWN_DEGREES+SWIM_ROOT_FEET_BONUS_DEGREES;
       // Keep the authored per-row fan-out instead of bunching all roots
       // together. A small mirrored sway makes the propulsion look natural.
       r[1]=(float)PromiseRig.clampY(chain,r[1]+(chain.left()?1:-1)*3*wave);
       r[2]=(float)PromiseRig.clampZ(chain,0,r[2]+(chain.left()?1:-1)*3*wave);
     }else{
       // Distal segments retain the existing 24-tick traveling swim stroke.
       r[0]=(float)PromiseRig.clampX(5*wave);
       r[1]=(float)PromiseRig.clampY(chain,(chain.left()?1:-1)*(5+5*wave));
       r[2]=(float)PromiseRig.clampZ(chain,i,(chain.left()?1:-1)*(12+10*Math.cos(phase*2*Math.PI)));
     }
   }
 }
 float[] old=currentPose.get(name);
 if(old!=null)for(int i=0;i<3;i++)r[i]=old[i]+net.minecraft.util.Mth.wrapDegrees(r[i]-old[i])*blend;
 currentPose.put(name,r.clone());
 pose.mulPose(Axis.ZP.rotationDegrees(r[2]));pose.mulPose(Axis.YP.rotationDegrees(r[1]));pose.mulPose(Axis.XP.rotationDegrees(r[0]));
 if(beamOnly&&chain!=null&&chain.bones().contains(name)){var center=pose.last().pose().transformPosition(new org.joml.Vector3f());beamPoints.add(new Vec3(center.x,center.y,center.z));}
 if(physical&&b.has("cubes"))for(var el:b.getAsJsonArray("cubes")){var c=el.getAsJsonObject();float[] o=vec(c,"origin"),s=vec(c,"size");float x=(o[0]-p[0])/16,y=(o[1]-p[1])/16,z=(o[2]-p[2])/16,X=x+s[0]/16,Y=y+s[1]/16,Z=z+s[2]/16;
 float[][] v={{x,y,z},{X,y,z},{X,Y,z},{x,Y,z},{x,y,Z},{X,y,Z},{X,Y,Z},{x,Y,Z}};
 int[][] faces={{1,0,3,2},{5,1,2,6},{4,5,6,7},{0,4,7,3},{3,7,6,2},{0,1,5,4}};String[] names={"north","east","south","west","up","down"};float[][] normals={{0,0,-1},{1,0,0},{0,0,1},{-1,0,0},{0,1,0},{0,-1,0}};
 var uv=c.getAsJsonObject("uv");for(int f=0;f<6;f++){if(!uv.has(names[f]))continue;var face=uv.getAsJsonObject(names[f]);float[] t=vec(face,"uv"),sz=vec(face,"uv_size");for(int j=0;j<4;j++){float[] q=v[faces[f][j]],n=normals[f];vc.addVertex(pose.last().pose(),q[0],q[1],q[2]).setColor(255,255,255,255).setUv((t[0]+(j==1||j==2?sz[0]:0))/128,(t[1]+(j<2?sz[1]:0))/128).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose.last(),n[0],n[1],n[2]);}}}
 if(name.contains("_Tip_") && Integer.parseInt(name.substring(name.lastIndexOf('_')+1))%3==0 && b.has("cubes")){var c=b.getAsJsonArray("cubes").get(0).getAsJsonObject();float[] o=vec(c,"origin"),sz=vec(c,"size");var q=pose.last().pose().transformPosition(new org.joml.Vector3f((o[0]+sz[0]/2-p[0])/16,(o[1]+sz[1]/2-p[1])/16,(o[2]+sz[2]-p[2])/16));tip=new Vec3(q.x,q.y,q.z);var d=pose.last().pose().transformDirection(new org.joml.Vector3f(0,0,1));tangent=new Vec3(d.x,d.y,d.z).normalize();}
 for(var child:CHILDREN.getOrDefault(name,List.of())){float[] q=vec(child,"pivot");pose.pushPose();pose.translate((q[0]-p[0])/16,(q[1]-p[1])/16,(q[2]-p[2])/16);drawBone(child,anim,pose,vc,light,physical);pose.popPose();}}
 private static RenderType depthBeam(){return RenderType.entityTranslucent(id("textures/entity/promise_beam_white.png"));}
 private static Vec3 beamWorldOffset;
 private static final java.util.Map<net.minecraft.core.BlockPos,Boolean> WATER_CACHE=new java.util.HashMap<>();
 private static void beamVertex(VertexConsumer out,Vec3 v,int r,int g,int b,int a){
   var mc=Minecraft.getInstance();if(beamWorldOffset!=null&&mc.level!=null){var pos=net.minecraft.core.BlockPos.containing(v.add(beamWorldOffset));if(WATER_CACHE.computeIfAbsent(pos,k->mc.level.getFluidState(k).is(net.minecraft.tags.FluidTags.WATER))&&mc.gameRenderer.getMainCamera().getFluidInCamera()!=net.minecraft.world.level.material.FogType.WATER){r=(int)(r*.52);g=(int)(g*.61);b=(int)(b*.74);a=(int)(a*.35);}}
   out.addVertex((float)v.x,(float)v.y,(float)v.z).setColor(r,g,b,a).setUv(.5f,.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xf000f0).setNormal(0,1,0);}
 private static void renderSpinalBeam(MultiBufferSource buffers,List<Vec3> raw){
   var points=new ArrayList<Vec3>();for(Vec3 p:raw)if(points.isEmpty()||points.getLast().distanceToSqr(p)>1e-7)points.add(p);if(points.size()<2)return;
   var samples=new ArrayList<Vec3>();samples.add(points.getFirst());for(int i=0;i+1<points.size();i++){
    Vec3 p0=points.get(Math.max(0,i-1)),p1=points.get(i),p2=points.get(i+1),p3=points.get(Math.min(points.size()-1,i+2));
    for(int step=1;step<=3;step++){double t=step/3.0,t2=t*t,t3=t2*t;
     samples.add(p1.scale(2).add(p2.subtract(p0).scale(t)).add(p0.scale(2).subtract(p1.scale(5)).add(p2.scale(4)).subtract(p3).scale(t2)).add(p0.scale(-1).add(p1.scale(3)).subtract(p2.scale(3)).add(p3).scale(t3)).scale(.5));}
   }
   var out=buffers.getBuffer(depthBeam());Vec3 normal=null;Vec3[][] previous=null;
   for(int i=0;i<samples.size();i++){Vec3 center=samples.get(i),dir=samples.get(Math.min(samples.size()-1,i+1)).subtract(samples.get(Math.max(0,i-1))).normalize();if(dir.lengthSqr()<1e-6)dir=new Vec3(0,0,1);
    if(normal!=null)normal=normal.subtract(dir.scale(normal.dot(dir))).normalize();if(normal==null||normal.lengthSqr()<.01)normal=dir.cross(Math.abs(dir.y)<.9?new Vec3(0,1,0):new Vec3(1,0,0)).normalize();Vec3 binormal=dir.cross(normal).normalize();
    Vec3[][] ring=new Vec3[2][6];for(int layer=0;layer<2;layer++)for(int k=0;k<6;k++){double a=k*Math.PI/3,rad=layer==0?.10:.032;ring[layer][k]=center.add(normal.scale(Math.cos(a)*rad)).add(binormal.scale(Math.sin(a)*rad));}
    if(previous!=null)for(int layer=0;layer<2;layer++)for(int k=0;k<6;k++){int next=(k+1)%6;for(Vec3 v:List.of(previous[layer][k],previous[layer][next],ring[layer][next],ring[layer][k]))beamVertex(out,v,85,230,255,layer==0?30:220);}previous=ring;
   }
 }
 static void curve(MultiBufferSource buffers,Vec3 a,Vec3 b,Vec3 tangent,boolean curved){
   coloredBeam(buffers,a,b,tangent,curved,1.0,85,230,255);
 }
 public static void coloredBeam(MultiBufferSource buffers,Vec3 a,Vec3 b,Vec3 tangent,boolean curved,double thickness,int red,int green,int blue){
   beamGeometry(buffers,a,b,tangent,curved,thickness,red,green,blue,false);
 }
 public static void noodleBeam(MultiBufferSource buffers,Vec3 a,Vec3 b){
   beamGeometry(buffers,a,b,b.subtract(a).normalize(),false,2.0,22,52,190,true);
 }
 private static void beamGeometry(MultiBufferSource buffers,Vec3 a,Vec3 b,Vec3 tangent,boolean curved,double thickness,int red,int green,int blue,boolean bold){
   double length=a.distanceTo(b);if(length<.001)return;
   Vec3 chord=b.subtract(a).normalize();
   Vec3 lateral=tangent.subtract(chord.scale(tangent.dot(chord)));
   Vec3 c=curved?a.add(chord.scale(length/3)).add(lateral.scale(Math.min(.55,length*.18))):a.lerp(b,1.0/3);
   Vec3 d=b.subtract(chord.scale(length/3));
   int count=32;
   Vec3[][][] rings=new Vec3[2][count+1][8];
   Vec3 normal=null;
   for(int i=0;i<=count;i++){
     double t=(double)i/count,u=1-t;
     Vec3 q=a.scale(u*u*u).add(c.scale(3*u*u*t)).add(d.scale(3*u*t*t)).add(b.scale(t*t*t));
     Vec3 dir=c.subtract(a).scale(3*u*u).add(d.subtract(c).scale(6*u*t)).add(b.subtract(d).scale(3*t*t)).normalize();
     if(dir.lengthSqr()<.0001)dir=chord;
     if(normal!=null)normal=normal.subtract(dir.scale(normal.dot(dir))).normalize();
     if(normal==null||normal.lengthSqr()<.01)normal=dir.cross(Math.abs(dir.y)<.9?new Vec3(0,1,0):new Vec3(1,0,0)).normalize();
     Vec3 binormal=dir.cross(normal).normalize();
     for(int layer=0;layer<2;layer++)for(int k=0;k<8;k++){
       double angle=k*Math.PI/4, radius=(layer==0?.135:.042)*thickness;
       rings[layer][i][k]=q.add(normal.scale(radius*Math.cos(angle))).add(binormal.scale(radius*Math.sin(angle)));
     }
   }
   boolean aboveWater=Minecraft.getInstance().gameRenderer.getMainCamera().getFluidInCamera()!=net.minecraft.world.level.material.FogType.WATER;
   for(int pass=0;pass<2;pass++){
     int layer=bold?1-pass:pass;
     var layerOut=bold ? buffers.getBuffer(layer==1?RenderType.debugQuads():RenderType.lightning()) : buffers.getBuffer(layer==1&&!aboveWater?RenderType.entityCutoutNoCull(id("textures/entity/promise_beam_white.png")):depthBeam());
     int r=bold && layer==0?80:red, g=bold && layer==0?233:green, bl=bold && layer==0?239:blue;
     int alpha=bold?(layer==0?55:255):(layer==0?35:220);
     for(int i=0;i<count;i++)for(int k=0;k<8;k++){
       int n=(k+1)%8;
       for(Vec3 point:List.of(rings[layer][i][k],rings[layer][i][n],rings[layer][i+1][n],rings[layer][i+1][k]))
         {if(bold)layerOut.addVertex((float)point.x,(float)point.y,(float)point.z).setColor(r,g,bl,alpha);else beamVertex(layerOut,point,r,g,bl,alpha);}
     }
   }
 }
 static void cup(MultiBufferSource buffers,Vec3 center,Vec3 normal,float time){
   // Surface-aligned bell with a closed contact rim. Offset prevents coplanar flicker.
   Vec3 u=normal.cross(Math.abs(normal.y)<.9?new Vec3(0,1,0):new Vec3(1,0,0)).normalize();
   Vec3 v=normal.cross(u).normalize();
   double[] heights={.18,.13,.065,.018,.010,.018,.045};
   double[] radii={.042,.075,.15,.235,.25,.265,.235};
   int sides=24;
   Vec3[][] rings=new Vec3[heights.length][sides];
   for(int j=0;j<heights.length;j++)for(int i=0;i<sides;i++){
     double a=i*2*Math.PI/sides;
     rings[j][i]=center.add(normal.scale(heights[j])).add(u.scale(Math.cos(a)*radii[j])).add(v.scale(Math.sin(a)*radii[j]));
   }
   var out=buffers.getBuffer(depthBeam());
   int glow=(int)(190+25*Math.sin(time*.08));
   for(int j=0;j<heights.length-1;j++)for(int i=0;i<sides;i++){
     int next=(i+1)%sides;
     for(Vec3 p:List.of(rings[j][i],rings[j][next],rings[j+1][next],rings[j+1][i]))
       beamVertex(out,p,85,230,255,j>=3?glow:100);
   }
 }
}
