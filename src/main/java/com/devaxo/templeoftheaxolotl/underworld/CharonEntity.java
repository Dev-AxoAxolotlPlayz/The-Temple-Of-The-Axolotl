package com.devaxo.templeoftheaxolotl.underworld;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.damagesource.DamageSource;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;
/** Charon's logical singleton is owned by UnderworldJourney; this is its visible ferryman. */
public final class CharonEntity extends PathfinderMob implements GeoEntity {
 private final AnimatableInstanceCache cache=GeckoLibUtil.createInstanceCache(this);
 public CharonEntity(EntityType<? extends CharonEntity> t,Level l){super(t,l);setNoAi(true);setNoGravity(true);setInvulnerable(true);setPersistenceRequired();}
 public static AttributeSupplier.Builder attributes(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,100).add(Attributes.MOVEMENT_SPEED,0).add(Attributes.KNOCKBACK_RESISTANCE,1);}
 @Override protected void registerGoals(){}
 @Override public boolean removeWhenFarAway(double d){return false;}
 @Override public boolean isPushable(){return false;}
 @Override public boolean canDrownInFluidType(net.neoforged.neoforge.fluids.FluidType t){return false;}
 @Override public boolean hurt(DamageSource s,float f){return false;}
 @Override public void tick(){super.tick();if(getVehicle() instanceof CharonFerryEntity f){setYRot(f.getYRot());setYBodyRot(f.getYRot());setYHeadRot(f.getYRot());setDeltaMovement(Vec3.ZERO);}}
 @Override public void travel(Vec3 v){setDeltaMovement(Vec3.ZERO);}
 @Override public InteractionResult interactAt(Player p,Vec3 hit,InteractionHand h){if(h!=InteractionHand.MAIN_HAND)return InteractionResult.PASS;if(p instanceof ServerPlayer s)UnderworldJourney.openFromCharon(s,this);return InteractionResult.sidedSuccess(level().isClientSide);}
 @Override protected InteractionResult mobInteract(Player p,InteractionHand h){if(h==InteractionHand.MAIN_HAND&&p instanceof ServerPlayer s)UnderworldJourney.openFromCharon(s,this);return InteractionResult.sidedSuccess(level().isClientSide);}
 @Override public void registerControllers(AnimatableManager.ControllerRegistrar c){c.add(new AnimationController<>(this,"ferryman",5,state->state.setAndContinue(RawAnimation.begin().thenLoop(getVehicle() instanceof CharonFerryEntity f&&f.moving()?"row":"idle"))));}
 @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
}
