package com.devaxo.templeoftheaxolotl.underworld;
import net.minecraft.world.entity.*;
import com.devaxo.templeoftheaxolotl.entity.AbyssalAxolotlEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.syncher.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;
public final class CharonFerryEntity extends Entity implements GeoEntity {
 private final AnimatableInstanceCache cache=GeckoLibUtil.createInstanceCache(this);
 private static final EntityDataAccessor<Boolean> MOVING=SynchedEntityData.defineId(CharonFerryEntity.class,EntityDataSerializers.BOOLEAN);
 public CharonFerryEntity(EntityType<? extends CharonFerryEntity> t,Level l){super(t,l);setNoGravity(true);setInvulnerable(true);}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){b.define(MOVING,false);}
 @Override protected void readAdditionalSaveData(CompoundTag t){}
 @Override protected void addAdditionalSaveData(CompoundTag t){}
 private int interpolationSteps;private double targetX,targetY,targetZ;private float targetYaw,targetPitch;
 @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps){if(!level().isClientSide){super.lerpTo(x,y,z,yaw,pitch,steps);return;}targetX=x;targetY=y;targetZ=z;targetYaw=yaw;targetPitch=pitch;interpolationSteps=Math.max(1,steps);}
 @Override public void tick(){super.tick();if(level().isClientSide&&interpolationSteps>0){double f=1.0/interpolationSteps;setPos(getX()+(targetX-getX())*f,getY()+(targetY-getY())*f,getZ()+(targetZ-getZ())*f);setYRot(getYRot()+net.minecraft.util.Mth.wrapDegrees(targetYaw-getYRot())*(float)f);setXRot(getXRot()+(targetPitch-getXRot())*(float)f);interpolationSteps--;}}
 public boolean moving(){return entityData.get(MOVING);}
 public void setMoving(boolean v){entityData.set(MOVING,v);}
 @Override public boolean hurt(DamageSource s,float a){return false;}
 @Override public boolean isPickable(){return false;}
 @Override public boolean isPushable(){return false;}
 @Override public InteractionResult interact(Player p,InteractionHand h){return InteractionResult.PASS;}
 @Override protected boolean canAddPassenger(Entity e){return e instanceof CharonEntity?getPassengers().stream().noneMatch(x->x instanceof CharonEntity):e instanceof Player?getPassengers().stream().noneMatch(x->x instanceof Player):e instanceof AbyssalAxolotlEntity a&&a.isSpectral()&&a.getPersistentData().getBoolean("tota_damned_companion")&&getPassengers().stream().noneMatch(x->x instanceof AbyssalAxolotlEntity);}
 @Override public LivingEntity getControllingPassenger(){return null;}
 @Override protected void positionRider(Entity e,Entity.MoveFunction move){if(!hasPassenger(e))return;double yaw=Math.toRadians(getYRot());
 // Model front seat spans local Z=-6..2 pixels, top Y=7 pixels. The seated player hip is above its entity origin.
 double offset=e instanceof CharonEntity?-2.15:e instanceof AbyssalAxolotlEntity?1.05:2.0/16.0;
 double height=e instanceof CharonEntity?.38:e instanceof AbyssalAxolotlEntity?.12:-.25;
 move.accept(e,getX()-Math.sin(yaw)*offset,getY()+height,getZ()+Math.cos(yaw)*offset);if(e instanceof CharonEntity c){c.setYRot(getYRot());c.setYBodyRot(getYRot());c.setYHeadRot(getYRot());}else if(e instanceof AbyssalAxolotlEntity a){a.setYRot(getYRot());a.setYBodyRot(getYRot());a.setYHeadRot(getYRot());}}
 @Override public void registerControllers(AnimatableManager.ControllerRegistrar c){c.add(new AnimationController<>(this,"ferry",6,state->state.setAndContinue(RawAnimation.begin().thenLoop(moving()?"sail":"idle"))));}
 @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
}
