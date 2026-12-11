package com.devaxo.templeoftheaxolotl.client.renderer;
import com.devaxo.templeoftheaxolotl.reef.*;
import com.devaxo.templeoftheaxolotl.entity.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.world.phys.AABB;
public final class ConduitNoodleRenderer implements BlockEntityRenderer<OowooConduitBlockEntity>{
 private final java.util.Map<OowooConduitBlockEntity,AbyssalAxolotlEntity> visuals=new java.util.WeakHashMap<>();
 public ConduitNoodleRenderer(BlockEntityRendererProvider.Context c){}
 @Override public void render(OowooConduitBlockEntity be,float partial,PoseStack pose,MultiBufferSource b,int light,int overlay){var snapshot=be.visualSnapshot();var l=be.getLevel();if(l==null||snapshot.isEmpty()||!be.getBlockState().getValue(OowooConduitBlock.TANK)){visuals.remove(be);return;}boolean spectral=snapshot.getBoolean("Spectral");var a=visuals.get(be);if(a==null||a.isSpectral()!=spectral){a=(spectral?ModEntities.SPECTROLOTL:ModEntities.ABYSSAL_AXOLOTL).get().create(l);if(a==null)return;a.setSpectral(spectral);a.setNoAi(true);a.setNoGravity(true);visuals.put(be,a);}
 double time=l.getGameTime()+partial+Math.floorMod(be.getBlockPos().asLong(),420);double cycle=time%420;boolean swim=cycle>280;double t=(cycle-280)/140.0;double radius=swim?.25*Math.sin(Math.PI*t):0;double x=1+radius*Math.cos(t*Math.PI*2),z=1+radius*Math.sin(t*Math.PI*2),y=.22+(swim?1.05*Math.sin(Math.PI*t):0);float yaw=swim?(float)(-t*360):180;
 a.tickCount=(int)time;a.setOrderedToSit(!swim);a.setInSittingPose(!swim);a.setYRot(yaw);a.yRotO=yaw;a.yBodyRot=yaw;a.yBodyRotO=yaw;a.yHeadRot=yaw;a.yHeadRotO=yaw;a.setDeltaMovement(swim?.03:0,0,0);a.visualDockSwim=swim;
 pose.pushPose();pose.translate(x,y,z);Minecraft.getInstance().getEntityRenderDispatcher().render(a,0,0,0,yaw,partial,pose,b,light);pose.popPose();}
 @Override public AABB getRenderBoundingBox(OowooConduitBlockEntity be){return new AABB(be.getBlockPos()).expandTowards(1,2,1);}
}