package com.devaxo.templeoftheaxolotl.entity;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import com.devaxo.templeoftheaxolotl.effect.ModEffects;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

public class AbyssalJellyfishEntity extends PathfinderMob implements GeoEntity {
    // Naturally roaming wildlife must release its spawn slot after players leave.
    // Vanilla's persistence checks still protect renamed and explicitly persistent mobs.
    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return super.removeWhenFarAway(distanceToClosestPlayer);
    }

 private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
 // Individual sting cooldowns: one player touching a jelly doesn't immunize the others.
 private final Map<UUID, Integer> nextStingTick = new HashMap<>();
 @Override public void tick() {
  super.tick();
  if (level().isClientSide || tickCount % 10 != 0) return;
  if (tickCount % 200 == 0) nextStingTick.entrySet().removeIf(e -> e.getValue() + 400 < tickCount);
  for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(0.65D),
          p -> p.isAlive() && !p.isSpectator() && !p.isCreative())) {
   if (tickCount < nextStingTick.getOrDefault(player.getUUID(), 0)) continue;
   // Do not stack on top of another Shellshocked application.
   if (!player.hasEffect(ModEffects.SHELL_SHOCKED))
    player.addEffect(new MobEffectInstance(ModEffects.SHELL_SHOCKED, 100, 0, false, true, true));
   nextStingTick.put(player.getUUID(), tickCount + 140); // 7s per jelly per swimmer
  }
 }
 public AbyssalJellyfishEntity(EntityType<? extends PathfinderMob> type, Level level) {
  super(type,level);
  this.moveControl = new net.minecraft.world.entity.ai.control.MoveControl(this) {
   @Override public void tick() {
    if (!ThermoclineSwimming.inSwimmingFluid(AbyssalJellyfishEntity.this)) {super.tick();return;}
    if (operation != Operation.MOVE_TO) {AbyssalJellyfishEntity.this.setSpeed(0);return;}
    Vec3 delta = new Vec3(wantedX-getX(),wantedY-getY(),wantedZ-getZ());
    if (delta.lengthSqr()<0.16) {AbyssalJellyfishEntity.this.setSpeed(0);return;}
    Vec3 dir=delta.normalize();
    setDeltaMovement(getDeltaMovement().lerp(dir.scale(Math.max(0.04,speedModifier*0.17)),0.13));
    setYRot((float)(net.minecraft.util.Mth.atan2(dir.z,dir.x)*180/Math.PI)-90);
    yBodyRot=getYRot();
    float pitch=(float)(-net.minecraft.util.Mth.atan2(dir.y,Math.sqrt(dir.x*dir.x+dir.z*dir.z))*180/Math.PI);
    setXRot(net.minecraft.util.Mth.rotLerp(0.12F,getXRot(),net.minecraft.util.Mth.clamp(pitch,-50F,50F)));
    setSpeed(0);
   }
  };
 }
 @Override protected PathNavigation createNavigation(Level level) {return new WaterBoundPathNavigation(this,level);}
 @Override protected void registerGoals() {goalSelector.addGoal(1,new JellyfishGroupGoal(this)); goalSelector.addGoal(2,new OceanDepthSwimGoal(this,0.45,true));}
 @Override public void travel(Vec3 input) {
  if (ThermoclineSwimming.inSwimmingFluid(this)) {moveRelative(0.02F,input);move(MoverType.SELF,getDeltaMovement());setDeltaMovement(getDeltaMovement().scale(0.90));}
  else super.travel(input);
 }
 @Override protected int decreaseAirSupply(int air) {return air;}
 @Override protected int increaseAirSupply(int air) {return getMaxAirSupply();}
 @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
  controllers.add(new AnimationController<>(this,"movement",5,state -> {
   boolean swimming=getDeltaMovement().lengthSqr()>0.0025;
   state.setAnimation(RawAnimation.begin().thenLoop("animation.abyssal_jellyfish."+(swimming?"swim":"idle")));
   return PlayState.CONTINUE;
  }));
 }
 @Override public AnimatableInstanceCache getAnimatableInstanceCache() {return cache;}
}
