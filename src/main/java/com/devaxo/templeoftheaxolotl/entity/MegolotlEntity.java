package com.devaxo.templeoftheaxolotl.entity;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MegolotlEntity extends PathfinderMob implements GeoEntity {
 private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
 public MegolotlEntity(EntityType<? extends PathfinderMob> type, Level level) {
  super(type,level);
  this.moveControl = new net.minecraft.world.entity.ai.control.MoveControl(this) {
   @Override public void tick() {
    if (!ThermoclineSwimming.inSwimmingFluid(MegolotlEntity.this)) {super.tick();return;}
    if (operation != Operation.MOVE_TO) {MegolotlEntity.this.setSpeed(0);return;}
    Vec3 delta = new Vec3(wantedX-getX(),wantedY-getY(),wantedZ-getZ());
    if (delta.lengthSqr()<0.16) {MegolotlEntity.this.setSpeed(0);return;}
    Vec3 dir=delta.normalize();
    setDeltaMovement(getDeltaMovement().lerp(dir.scale(Math.max(0.04,speedModifier*0.41)),0.24));
    setYRot((float)(net.minecraft.util.Mth.atan2(dir.z,dir.x)*180/Math.PI)-90);
    yBodyRot=getYRot();
    float pitch=(float)(-net.minecraft.util.Mth.atan2(dir.y,Math.sqrt(dir.x*dir.x+dir.z*dir.z))*180/Math.PI);
    setXRot(net.minecraft.util.Mth.rotLerp(0.12F,getXRot(),net.minecraft.util.Mth.clamp(pitch,-50F,50F)));
    setSpeed(0);
   }
  };
 }
 @Override protected PathNavigation createNavigation(Level level) {return new WaterBoundPathNavigation(this,level);}
 @Override protected void registerGoals() {
        goalSelector.addGoal(0, new EldritchSwimGoal(this)); goalSelector.addGoal(1,new MegolotlHuntGoal());goalSelector.addGoal(2,new OceanDepthSwimGoal(this,0.85,false)); goalSelector.addGoal(3,new RandomLookAroundGoal(this));}
 private class MegolotlHuntGoal extends Goal {
  private Entity prey;
  private long nextScan;
  private int attackCooldown;
  MegolotlHuntGoal() {setFlags(java.util.EnumSet.of(Flag.MOVE,Flag.LOOK));}
  private boolean eligible() {
   return ThermoclineSwimming.inSwimmingFluid(MegolotlEntity.this) && !EldritchSwimGoal.active(MegolotlEntity.this)
       && level().dimension() == com.devaxo.templeoftheaxolotl.abyss.AbyssTrialEvents.ABYSS;
  }
  private boolean refresh() {
   if (!eligible()) {prey=null;return false;}
   if (level().getGameTime()>=nextScan) {
    nextScan=level().getGameTime()+10;
    prey=OceanPredatorTargeting.acquire(MegolotlEntity.this,prey);
   }
   return prey!=null && prey.isAlive() && distanceToSqr(prey)<=128*128;
  }
  @Override public boolean canUse(){return refresh();}
  @Override public boolean canContinueToUse(){return refresh();}
  @Override public boolean requiresUpdateEveryTick(){return true;}
  @Override public void start(){getNavigation().stop();}
  @Override public void stop(){prey=null;setTarget(null);getNavigation().stop();getMoveControl().setWantedPosition(getX(),getY(),getZ(),0);}
  @Override public void tick(){
   if(prey==null)return;
   setTarget(prey instanceof LivingEntity living ? living : null);
   Vec3 aim=prey.getBoundingBox().getCenter();
   getMoveControl().setWantedPosition(aim.x,aim.y,aim.z,1.40);
   if(attackCooldown>0)attackCooldown--;
   if(attackCooldown==0 && (distanceToSqr(prey)<36 || getBoundingBox().inflate(1).intersects(prey.getBoundingBox()))) {
    attackCooldown=40;
    if(prey instanceof Shorkolotl100Entity sub)sub.leviathanHullHit();
    else if(prey instanceof LivingEntity living)living.hurt(damageSources().mobAttack(MegolotlEntity.this),(float)getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE));
   }
  }
 }
 @Override public void travel(Vec3 input) {
  if (ThermoclineSwimming.inSwimmingFluid(this)) {moveRelative(0.02F,input);move(MoverType.SELF,getDeltaMovement());setDeltaMovement(getDeltaMovement().scale(0.90));}
  else super.travel(input);
 }
 @Override public void tick() {
  super.tick();
  if (!level().isClientSide) {
   Vec3 velocity=getDeltaMovement();
   if (velocity.lengthSqr()>0.0005D) {
    float pitch=(float)-Math.toDegrees(Math.atan2(velocity.y,Math.hypot(velocity.x,velocity.z)));
    setXRot(net.minecraft.util.Mth.rotLerp(0.16F,getXRot(),net.minecraft.util.Mth.clamp(pitch,-55F,55F)));
   }
  }
 }
 @Override protected int decreaseAirSupply(int air) {return air;}
 @Override protected int increaseAirSupply(int air) {return getMaxAirSupply();}
 @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
  controllers.add(new AnimationController<>(this,"movement",5,state -> {
   boolean swimming=getDeltaMovement().lengthSqr()>0.0025;
   state.setAnimation(RawAnimation.begin().thenLoop("animation.megolotl."+(swimming?"swim":"idle")));
   return PlayState.CONTINUE;
  }));
 }
 @Override public AnimatableInstanceCache getAnimatableInstanceCache() {return cache;}
}
