
package com.devaxo.templeoftheaxolotl.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;

public class AxolotlAllfatherEntity extends TamableAnimal
        implements GeoEntity, net.minecraft.world.entity.PlayerRideableJumping {

    private final AnimatableInstanceCache cache =
            GeckoLibUtil.createInstanceCache(this);

    // Flight states
    private static final int GROUNDED = 0;
    private static final int TAKING_OFF = 1;
    private static final int FLYING = 2;
    private static final int LANDING = 3;

    private static final EntityDataAccessor<Boolean> RIDER_FLYING =
            SynchedEntityData.defineId(AxolotlAllfatherEntity.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Integer> FLIGHT_STATE =
            SynchedEntityData.defineId(
                    AxolotlAllfatherEntity.class,
                    EntityDataSerializers.INT
            );

    /** Global visual/physical scale for the Allfather model. */
    public static final float MODEL_SCALE = 0.80F;
    /** Skull top (excluding gills, horns, wings and orbiting crown), from Blockbench geo. */
    private static final float UNSCALED_SKULL_TOP_PIXELS = 19.52449F;
    public static final float HEAD_HITBOX_HEIGHT = UNSCALED_SKULL_TOP_PIXELS / 16.0F * MODEL_SCALE;
    public static final float BODY_HITBOX_WIDTH = 2.2F * MODEL_SCALE;

    private static final int TAKEOFF_TICKS = 45;
    private static final int LANDING_TICKS = 50;

    // Animation root translation uses 16 authored model units per block. It is
    // a rider/visual alignment value only until collision synchronization is
    // explicitly validated against the live Geo renderer.
    private static double interpolateRootY(double ticks, double... points) {
        if (ticks <= points[0]) return points[1];
        for (int i=2;i<points.length;i+=2) {
            if (ticks <= points[i]) {
                double range=points[i]-points[i-2];
                double ratio=range<=0.0D?1.0D:(ticks-points[i-2])/range;
                return points[i-1]+(points[i+1]-points[i-1])*ratio;
            }
        }
        return points[points.length-1];
    }
    private double flightRootLift() {
        return switch (getFlightState()) {
            case TAKING_OFF -> interpolateRootY(flightTicks,
                    0,0,10,0,20,-3,27.5,-3,30,13,45,13)/16.0D;
            case FLYING -> 13.0D/16.0D;
            case LANDING -> interpolateRootY(flightTicks,
                    0,13,25,6,40,0,50,0)/16.0D;
            default -> 0D;
        };
    }
    private int clientPrevFlightState = GROUNDED;


    // Passive animations
    private static final RawAnimation CROWN_ORBIT =
            RawAnimation.begin().thenLoop(
                    "orbital_crown"
            );

    private static final RawAnimation PASSIVE_GILLS =
            RawAnimation.begin().thenLoop(
                    "passive_gills"
            );

    private static final RawAnimation RESTING_WINGS =
            RawAnimation.begin().thenPlayAndHold(
                    "idle_resting_wings"
            );

    private static final RawAnimation WALKING =
            RawAnimation.begin().thenLoop("walking");
    private static final RawAnimation BEGIN_WALK =
            RawAnimation.begin().thenPlay("idle_to_walking").thenLoop("walking");
    private static final RawAnimation END_WALK =
            RawAnimation.begin().thenPlay("walking_to_idle").thenPlayAndHold("idle_resting_wings");

    private static final RawAnimation STANDING_TO_SITTING =
            RawAnimation.begin().thenPlayAndHold(
                    "Standing_to_sitting"
            );

    private static final RawAnimation SITTING_TO_STANDING =
            RawAnimation.begin().thenPlay(
                    "sitting_to_standing"
            );

// Flight animations
    private static final RawAnimation TAKEOFF =
            RawAnimation.begin().thenPlay(
                    "Takeoff"
            );

    private static final RawAnimation FLYING_ANIMATION =
            RawAnimation.begin().thenLoop(
                    "flying"
            );

    private static final RawAnimation LANDING_ANIMATION =
            RawAnimation.begin().thenPlay(
                    "Landing"
            );

    // Existing sitting state machine
    private boolean wasSitting = false;
    private boolean standingUp = false;
    private boolean standingAnimationStarted = false;

    // Flight control
    private int flightTicks = 0;
    private BlockPos flightDestination = null;
    private int flightCooldown = 0;
    private int airborneTicks = 0;
    private boolean escortFlight = false;
    private int lastAnimatedFlightState = GROUNDED;

    // Client-side visual movement detection, independent of navigation velocity.
    private double lastAnimationX;
    private double lastAnimationZ;
    private boolean animationPositionInitialized = false;
    private int walkingAnimationGraceTicks = 0;
    private boolean wasWalkingAnimation = false;
    private boolean walkTransitionJustChanged = false;
    private boolean hasEverWalked = false;

    private static final double ESCORT_TAKEOFF_DISTANCE_SQR = 100.0;
    private static final double ESCORT_WALK_STOP_DISTANCE_SQR = 6.25;
    private static final double ESCORT_WALK_START_DISTANCE_SQR = 12.25;
    private static final double ESCORT_LAND_DISTANCE_SQR = 16.0;

    public AxolotlAllfatherEntity(
            EntityType<? extends TamableAnimal> type,
            Level level
    ) {
        super(type, level);
        this.setInvulnerable(true);
    }

    @Override
    protected void defineSynchedData(
            SynchedEntityData.Builder builder
    ) {
        super.defineSynchedData(builder);
        builder.define(FLIGHT_STATE, GROUNDED);
        builder.define(RIDER_FLYING, false);
        builder.define(LASER_TARGET, -1);
        builder.define(LASER_UNTIL, 0);
    }

    private int getFlightState() {
        return this.entityData.get(FLIGHT_STATE);
    }

    private void setFlightState(int state) {
        this.entityData.set(FLIGHT_STATE, state);
        this.flightTicks = 0;
    }

    // Set Axo's viewpoint near his blue eyes, below the floating crown.
    // Preserve the existing physical dimensions and collision box.
    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return super.getDefaultDimensions(pose).withEyeHeight(0.8F * MODEL_SCALE);
    }

    /** Preserve the Allfather's max-health baseline through vanilla taming. */
    @Override public void setTame(boolean tame, boolean applyTamingSideEffects) {
        var healthAttribute = getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        double originalBase = healthAttribute == null ? 0.0 : healthAttribute.getBaseValue();
        float originalHealth = getHealth();
        super.setTame(tame, applyTamingSideEffects);
        if (healthAttribute != null && originalBase > 0.0) {
            healthAttribute.setBaseValue(originalBase);
            innateStatsDirty = true;
            if (!level().isClientSide) applyAcademyStats();
            setHealth(Math.min(originalHealth, getMaxHealth()));
        }
    }
    @Override public boolean fireImmune() {
        return hasInnate("devilish") || hasInnate("impervious") || super.fireImmune();
    }
    @Override
    public boolean isFood(ItemStack stack) { return false; }

    public static final int ACADEMY_CAPACITY = 10;
    private final java.util.List<String> innateTraits = new java.util.ArrayList<>();
    private final java.util.List<String> innateMedalGroups = new java.util.ArrayList<>();
    private int innateSlotsUsed;
    private boolean innateStatsDirty = true;
    private long nextLaserTick;
    private static final int LASER_INTERVAL = 25;
    private static final double LASER_RANGE_SQR = 16.0D*16.0D;
    private static final net.minecraft.resources.ResourceLocation INNATE_MAX_HP =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "allfather_innate_health");
    private static final net.minecraft.resources.ResourceLocation INNATE_ARMOR =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "allfather_innate_armor");
    private static final net.minecraft.resources.ResourceLocation INNATE_DAMAGE =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "allfather_innate_damage");
    private static final net.minecraft.resources.ResourceLocation INNATE_SPEED =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "allfather_innate_speed");
    private static final net.minecraft.resources.ResourceLocation INNATE_TOUGHNESS =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "allfather_innate_toughness");
    private static final EntityDataAccessor<Integer> LASER_TARGET =
            SynchedEntityData.defineId(AxolotlAllfatherEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LASER_UNTIL =
            SynchedEntityData.defineId(AxolotlAllfatherEntity.class, EntityDataSerializers.INT);

    public LivingEntity activeLaserTarget() {
        if (this.tickCount > this.entityData.get(LASER_UNTIL)) return null;
        var entity = this.level().getEntity(this.entityData.get(LASER_TARGET));
        return entity instanceof LivingEntity living && living.isAlive() ? living : null;
    }
    private boolean hasInnate(String trait) { return innateTraits.contains(trait); }
    public int academySlotsUsed() { return innateSlotsUsed; }

    private void applyAcademyStats() {
        if (this.level().isClientSide) return;
        var hp = getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        var armor = getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        var toughness = getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS);
        if (hp != null) {
            hp.removeModifier(INNATE_MAX_HP);
            double delta = (hasInnate("tank") ? hp.getBaseValue() : 0.0)
                    - (hasInnate("berserker") ? hp.getBaseValue()*0.2 : 0.0);
            if (delta != 0) hp.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                    INNATE_MAX_HP, delta, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        }
        if (armor != null) {
            armor.removeModifier(INNATE_ARMOR);
            if (hasInnate("tank")) armor.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                    INNATE_ARMOR, 30, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        }
        if (toughness != null) {
            toughness.removeModifier(INNATE_TOUGHNESS);
            if (hasInnate("tank")) toughness.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                    INNATE_TOUGHNESS, 20, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        }
        var damage=getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if (damage!=null) {
            damage.removeModifier(INNATE_DAMAGE);
            double multiplier=(hasInnate("berserker")?1.0:0.0)
                    +(hasInnate("tank")?0.5:0.0)+(hasInnate("devilish")?0.5:0.0);
            if(multiplier!=0.0) damage.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                    INNATE_DAMAGE,damage.getBaseValue()*multiplier,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        }
        var speed=getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if(speed!=null){
            speed.removeModifier(INNATE_SPEED);
            if(hasInnate("tank"))speed.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                    INNATE_SPEED,-speed.getBaseValue()*0.1,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        }
        if (getHealth() > getMaxHealth()) setHealth(getMaxHealth());
        innateStatsDirty = false;
    }
    @Override public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        NoodleInnates.writeTraits(tag, innateTraits);
        tag.putInt("NoodleInnateSlots", innateSlotsUsed);
        var groups = new net.minecraft.nbt.ListTag();
        for (String g : innateMedalGroups) groups.add(net.minecraft.nbt.StringTag.valueOf(g));
        tag.put("NoodleMedalGroups", groups);
    }
    @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        innateTraits.clear(); innateTraits.addAll(NoodleInnates.readTraits(tag));
        innateSlotsUsed = tag.contains("NoodleInnateSlots") ?
                Math.min(ACADEMY_CAPACITY, Math.max(0, tag.getInt("NoodleInnateSlots"))) : innateTraits.size();
        innateMedalGroups.clear();
        var groups=tag.getList("NoodleMedalGroups", net.minecraft.nbt.Tag.TAG_STRING);
        for (int i=0;i<groups.size();i++) innateMedalGroups.add(groups.getString(i));
        innateStatsDirty = true;
    }
    private void tryFireHornVolley(LivingEntity enemy) {
        if (level().isClientSide || enemy == null || !enemy.isAlive() || !this.isTame()
                || this.isOrderedToSit() || this.isVehicle() || hasInnate("ghost")
                || !canAttack(enemy) || !hasLineOfSight(enemy)
                || distanceToSqr(enemy)>LASER_RANGE_SQR || level().getGameTime()<nextLaserTick) return;
        nextLaserTick=level().getGameTime()+Math.max(5, (int)(LASER_INTERVAL /
                Math.max(0.5,1+(hasInnate("berserker")?1.0:0.0)-(hasInnate("tank")?0.1:0.0)+(hasInnate("devilish")?0.25:0.0))));
        entityData.set(LASER_TARGET,enemy.getId());
        entityData.set(LASER_UNTIL,this.tickCount+8);
        // Independent strikes: reset the victim's standard hurt invulnerability between rays.
        // They are four real hits, not one hit and three cosmetic beams.
        for(int beam=0;beam<4 && enemy.isAlive();beam++) {
            enemy.invulnerableTime=0;
            // doHurtTarget uses standard equipment / enchantment damage hooks.
            boolean landed;
            if(hasInnate("creeper_sense") && enemy instanceof net.minecraft.world.entity.monster.Creeper) {
                landed=enemy.hurt(this.damageSources().mobAttack(this),Math.max((float)getAttributeValue(
                        net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE),enemy.getHealth()+1));
            } else landed=super.doHurtTarget(enemy);
            if (landed && enemy.isAlive()) {
                // Above All's disorienting boop and Wrath's fiery blinding strike.
                enemy.igniteForSeconds(3.0F);
                enemy.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,60,1));
                enemy.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.BLINDNESS,60,0));
                if(enemy instanceof net.minecraft.world.entity.Mob mob)mob.setTarget(null);
            }
        }
    }



    @Override
    protected void registerGoals() {
        super.registerGoals();

        // Shared Abyssal Axolotl hostility whitelist (hostile mobs, hunt tags,
        // angry neutral mobs, and Eldritch wave adds). Never target the boss
        // during its trident-only shields or Crimson Awakening cinematic.
        this.targetSelector.addGoal(0, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(
                this, LivingEntity.class, 10, true, false,
                candidate -> CompanionTargetWhitelist.royalAuto(this, candidate)));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        // Flight takes priority over wandering.
        this.goalSelector.addGoal(2, new RoyalEscortGoal());

        this.goalSelector.addGoal(2, new ObstacleFlightGoal());

        this.goalSelector.addGoal(
                3,
                new RandomStrollGoal(this, 0.8) {

                    @Override
                    public boolean canUse() {
                        return getFlightState() == GROUNDED
                                && !AxolotlAllfatherEntity.this.isTame()
                                && !AxolotlAllfatherEntity.this.isOrderedToSit()
                                && super.canUse();
                    }

                    @Override
                    public boolean canContinueToUse() {
                        return getFlightState() == GROUNDED
                                && !AxolotlAllfatherEntity.this.isTame()
                                && !AxolotlAllfatherEntity.this.isOrderedToSit()
                                && super.canContinueToUse();
                    }
                }
        );
    }

    // Prevent player-attributed damage, including projectiles fired by players.
    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION)) return true;
        if (source.getDirectEntity() instanceof Projectile) return true;
        if (source.getEntity() instanceof Player) return true;
        return super.isInvulnerableTo(source);
    }

    // Fire Aspect can ignite a mob independently of the rejected damage.
    // Cancel the fire left by a player-attributed hit without changing
    // environmental fire or ordinary non-player damage rules.
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof Player) {
            this.clearFire();
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack item=player.getItemInHand(hand);
        if (!this.isTame() && item.is(com.devaxo.templeoftheaxolotl.cosmic.CosmicFloraBlocks.PEARLESCENT_HIBISCUS.get().asItem())) {
            if (!level().isClientSide) {
                if (!player.getAbilities().instabuild) item.shrink(1);
                this.tame(player);
                this.setOrderedToSit(true);
                this.setInSittingPose(true);
                this.getNavigation().stop();
                this.level().broadcastEntityEvent(this,(byte)7);
                // The homecoming line is a localizable hook; no Curiosity animation exists.
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                        "dialogue.temple_of_the_axolotl.allfather.homecoming"));
                if (player instanceof net.minecraft.server.level.ServerPlayer owner)
                    AbyssalCompanionRegistry.sync(owner);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!this.isTame() || !this.isOwnedBy(player)) return super.mobInteract(player,hand);
        if (NoodleInnates.isMedal(item) && !NoodleInnates.traits(item).isEmpty()) {
            if (!level().isClientSide && player instanceof net.minecraft.server.level.ServerPlayer owner) {
                var incoming=NoodleInnates.traits(item);
                boolean allowed=NoodleInnates.canApply(innateTraits,item)
                        && innateSlotsUsed+NoodleInnates.cost(item)<=ACADEMY_CAPACITY;
                if (allowed) {
                    innateTraits.addAll(incoming);
                    String kind=NoodleInnates.kind(item);
                    if (("quasi".equals(kind) && incoming.size()==4)
                            || (NoodleInnates.fused(item) && incoming.size()==2))
                        innateMedalGroups.add(("quasi".equals(kind)?"quasi:":"demi:")+String.join(":",incoming));
                    innateSlotsUsed+=NoodleInnates.cost(item);
                    innateStatsDirty=true;
                    if (!owner.getAbilities().instabuild) item.shrink(1);
                    owner.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                            "Allfather learned an Innate. Academy slots: "+innateSlotsUsed+"/"+ACADEMY_CAPACITY));
                    AbyssalCompanionRegistry.sync(owner);
                } else owner.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "That medal is incompatible, duplicate, or exceeds the Allfather's ten slots."));
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (item.is(Items.NETHERITE_AXE) || item.is(Items.NETHERITE_SWORD)
                || item.is(com.devaxo.templeoftheaxolotl.item.ModItems.RING_OF_THE_ONE.get())) {
            if(!level().isClientSide) {
                var previous=this.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND).copy();
                this.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,item.copyWithCount(1));
                if(!player.getAbilities().instabuild)item.shrink(1);
                if(!previous.isEmpty())player.getInventory().placeItemBackInInventory(previous);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if(item.isEmpty()) {
            if(!level().isClientSide) {
                if(player.isShiftKeyDown()) {
                    boolean sit=!this.isOrderedToSit();
                    this.setOrderedToSit(sit); this.setInSittingPose(sit);
                    if(sit)this.getNavigation().stop();
                } else {
                    this.setOrderedToSit(false); this.setInSittingPose(false);
                    player.startRiding(this);
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player,hand);
    }

    @Override
    public TamableAnimal getBreedOffspring(
            ServerLevel level,
            AgeableMob partner
    ) {
        return null;
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.getFirstPassenger() instanceof Player rider && this.isOwnedBy(rider)) {
            // Keep Allfather's normal 1-block step clearance while ridden.
            // The grounded travel path below uses vanilla collision/stepping.
            var stepHeight = this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT);
            if (stepHeight != null && stepHeight.getBaseValue() != 1.0D) {
                stepHeight.setBaseValue(1.0D);
            }
            this.getNavigation().stop();
            this.setYRot(net.minecraft.util.Mth.rotLerp(.35f,this.getYRot(),rider.getYRot()));
            this.setYBodyRot(this.getYRot());
            this.setYHeadRot(this.getYRot());
            this.setXRot(rider.getXRot() * 0.5F);
            float forward = rider.zza;
            float sideways = rider.xxa;
            float yaw = rider.getYRot() * ((float)Math.PI / 180F);
            double dx = (-Math.sin(yaw) * forward + Math.cos(yaw) * sideways) * 0.65;
            double dz = (Math.cos(yaw) * forward + Math.sin(yaw) * sideways) * 0.65;
            double vertical = 0;
            if (this.entityData.get(RIDER_FLYING)) {
                // Pitch-driven flight: forward + look up/down, neutral = hover.
                vertical = -Math.sin(Math.toRadians(rider.getXRot())) * forward * 0.65;
                // A charging jump must leave the floor even when the rider is
                // not pressing forward; takeoff clip supplies the initial lift.
                if (getFlightState()==TAKING_OFF) vertical=Math.max(.14D,vertical);
                this.setNoGravity(true);
                this.fallDistance = 0;
            }
            this.setDeltaMovement(dx, this.entityData.get(RIDER_FLYING)
                    ? vertical : this.getDeltaMovement().y, dz);
            if (this.entityData.get(RIDER_FLYING)) {
                this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
                this.fallDistance = 0;
            } else {
                super.travel(Vec3.ZERO);
            }
            return;
        }
        super.travel(travelVector);
    }

    // Prevent companion-on-companion attacks, including same-owner tameables.
    private boolean isProtectedCompanion(net.minecraft.world.entity.Entity entity) {
        if (entity == this || entity == getOwner()) return true;
        if (entity instanceof TamableAnimal tameable && this.isTame()) {
            return tameable.isTame() && this.getOwnerUUID() != null
                    && this.getOwnerUUID().equals(tameable.getOwnerUUID());
        }
        return false;
    }

    @Override
    public boolean canAttack(LivingEntity victim) {
        return !isProtectedCompanion(victim)
                && !CompanionTargetWhitelist.protectedTarget(victim)
                && super.canAttack(victim);
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        // Do not silently switch to melee; four beams are the Allfather's attack.
        return false;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(net.minecraft.world.entity.Entity passenger,
                                               EntityDimensions dimensions, float partialTick) {
        // Allfather-specific Blockbench rider_anchor [1.1, 19.81224, -19.20696].
        // Seat follows the Skull's authored reference anchor. It uses the
        // same local-to-world vehicle transform as Above All, never a chased
        // global bone point (which makes the rider slide when looking around).
        double t=flightTicks+partialTick;
        double headAngle=switch(getFlightState()){
            case TAKING_OFF -> interpolateRootY(t,0,0,5,0,10,-25,27.5,-25,30,10,32.5,0,45,0);
            case FLYING -> interpolateRootY(t%35,0,0,8.334,-2.5,19.166,2.5,35,0);
            case LANDING -> interpolateRootY(t,0,0,5,20,20,5,40,0,50,0);
            default -> 0D;
        };
        double rootAngle=getFlightState()==LANDING?interpolateRootY(t,0,0,20,17.5,30,0,50,0):0D;
        // Authored Head and root pivots from axolotl_allfather.geo.json; root translation is applied once below.
        Vec3 seat=rotateSeatX(new Vec3(1.1,19.81224,-19.20696),new Vec3(.8,10.7754,-10.50696),headAngle);
        seat=rotateSeatX(seat,new Vec3(.8825,15.5807,-8.0438),rootAngle);
        double localX = seat.x / 16.0D * MODEL_SCALE;
        double localZ = seat.z / 16.0D * MODEL_SCALE;
        double yaw = Math.toRadians(this.getYRot());
        double x = Math.cos(yaw) * localX - Math.sin(yaw) * localZ;
        double z = Math.sin(yaw) * localX + Math.cos(yaw) * localZ;
        // The model's root is raised 13 model pixels in the flying clip;
        // match the rider rather than leaving them buried inside the torso.
        double visualLift = flightRootLift() * MODEL_SCALE;
        return new Vec3(x, (seat.y / 16.0D + 0.32D) * MODEL_SCALE + visualLift, z);
    }

    private static Vec3 rotateSeatX(Vec3 point,Vec3 pivot,double degrees){double a=Math.toRadians(degrees),y=point.y-pivot.y,z=point.z-pivot.z;return new Vec3(point.x,pivot.y+y*Math.cos(a)-z*Math.sin(a),pivot.z+y*Math.sin(a)+z*Math.cos(a));}

    private int riderLaunchPower;
    private boolean riderFlight;

    @Override
    public boolean isControlledByLocalInstance() {
        return super.isControlledByLocalInstance();
    }

    // Minecraft's riding input path needs an explicit controlling passenger.
    // No saddle requirement: the tamed owner is the controller.
    @Override
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof Player rider && this.isOwnedBy(rider)
                ? rider : null;
    }

    @Override public boolean canJump() {
        return this.getFirstPassenger() instanceof Player && this.onGround();
    }
    @Override public void handleStartJump(int power) {
        this.riderLaunchPower = Math.max(0, Math.min(100, power));
    }
    @Override public void handleStopJump() { }
    @Override public void onPlayerJump(int power) {
        if (!(this.getControllingPassenger() instanceof Player) || !this.onGround()) return;
        this.riderLaunchPower = Math.max(0, Math.min(100, power));
        // Short charge = ordinary grounded hop. Long charge = flight takeoff.
        boolean takeOff = this.riderLaunchPower >= 50;
        this.riderFlight = takeOff;
        this.entityData.set(RIDER_FLYING, takeOff);
        this.escortFlight = false;
        this.flightDestination = null;
        this.getNavigation().stop();
        this.setFlightState(takeOff ? TAKING_OFF : GROUNDED);
        this.setNoGravity(takeOff);
        this.setDeltaMovement(this.getDeltaMovement().add(0,
                takeOff ? 0.30D + 0.005D * this.riderLaunchPower
                        : 0.35D + 0.002D * this.riderLaunchPower, 0));
        this.hasImpulse = true;
    }

    // Server-side flight physics
    @Override
    public void tick() {
        // Also enforce for entities loaded from older saves.
        if (!this.isInvulnerable()) this.setInvulnerable(true);
        super.tick();
        if (!level().isClientSide && com.devaxo.templeoftheaxolotl.underworld.ElysiumSanctuary.isProxy(this)) {
            // Sanctuary flight has no owner escort, attacks or work goals. Keep native flight animation state.
            if(getFlightState()==GROUNDED&&onGround()&&tickCount%240==0&&random.nextInt(3)==0){setFlightState(FLYING);setNoGravity(true);setDeltaMovement(getDeltaMovement().add(0,.20,0));}
            else if(getFlightState()==FLYING){double floor=com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.surface(blockPosition().getX(),blockPosition().getZ())+1;double targetY=floor+8+3*Math.sin(tickCount/35.0);if(tickCount%240>170){targetY=floor+.3;if(getY()<=floor+.5){setFlightState(GROUNDED);setNoGravity(false);}}
              if(getFlightState()==FLYING){double yaw=getYRot()+Math.sin(tickCount/27.0)*2;setYRot((float)yaw);double rad=Math.toRadians(yaw);setDeltaMovement(-Math.sin(rad)*.13,Math.max(-.16,Math.min(.16,(targetY-getY())*.08)),Math.cos(rad)*.13);}}
            return;
        }
        // Aquatic pitch follows actual swimming velocity, independently of aerial flight.
        // The mounted Allfather retains its rider-controlled pitch instead.
        if (ThermoclineSwimming.inWaterOrElysium(this) && this.getControllingPassenger() == null) {
            Vec3 swim = this.getDeltaMovement();
            double horizontal = Math.sqrt(swim.x * swim.x + swim.z * swim.z);
            if (horizontal + Math.abs(swim.y) > 0.025D) {
                float desiredPitch = (float) (-Math.toDegrees(Math.atan2(swim.y, Math.max(horizontal, 0.001D))));
                desiredPitch = net.minecraft.util.Mth.clamp(desiredPitch, -55.0F, 55.0F);
                this.setXRot(net.minecraft.util.Mth.rotLerp(0.20F, this.getXRot(), desiredPitch));
            } else {
                this.setXRot(net.minecraft.util.Mth.rotLerp(0.12F, this.getXRot(), 0.0F));
            }
        }

        // A mounted player must not retain stale fall distance during flight or landing.
        for (net.minecraft.world.entity.Entity passenger : this.getPassengers()) {
            passenger.fallDistance = 0.0F;
        }

        if (this.level().isClientSide) {
            int flightState=getFlightState();
            if(flightState != clientPrevFlightState) {
                clientPrevFlightState=flightState;
                flightTicks=0;
            } else if(flightState!=GROUNDED) {
                flightTicks++;
            }
            return;
        }

        if (flightCooldown > 0) {
            flightCooldown--;
        }

        LivingEntity combatTarget = this.getTarget();
        if (combatTarget != null && (!combatTarget.isAlive() || !canAttack(combatTarget)
                || this.isOrderedToSit() || this.isVehicle())) {
            this.setTarget(null);
            combatTarget = null;
        }
        if (combatTarget != null && getFlightState() == GROUNDED
                && this.distanceToSqr(combatTarget) > 16.0D && flightCooldown == 0) {
            beginEscortFlight();
        }
        if (innateStatsDirty) applyAcademyStats();
        tryFireHornVolley(combatTarget);
        int phase = getFlightState();

        if (riderFlight) {
            // The mounted variant also progresses its authored Takeoff clip.
            // Flight controls themselves remain unchanged during the animation.
            if (getFlightState() == TAKING_OFF && ++flightTicks >= TAKEOFF_TICKS)
                setFlightState(FLYING);
            if (!(this.getFirstPassenger() instanceof Player)) {
                riderFlight = false;
                this.entityData.set(RIDER_FLYING, false);
                this.escortFlight = false;
                this.flightDestination = null;
                if (!this.onGround()) beginLanding();
                else finishLanding();
                return;
            }
            this.setNoGravity(true);
            this.fallDistance = 0;
            // A collision with the ground usually clamps vertical velocity to zero.
            // Checking for negative Y velocity misses that landing and leaves flight active.
            if (this.onGround() || (this.verticalCollisionBelow && this.getDeltaMovement().y <= 0.0D)) {
                riderFlight = false;
                this.entityData.set(RIDER_FLYING, false);
                finishLanding();
            }
            return;
        }

        if (phase == GROUNDED) {
            // Reconcile stale mounted-flight state after dismount/reload.
            if (this.entityData.get(RIDER_FLYING)) {
                this.entityData.set(RIDER_FLYING, false);
            }
            if (this.isNoGravity()) this.setNoGravity(false);
            return;
        }

        // Gravity is disabled during controlled flight; never accumulate fall damage.
        this.fallDistance = 0.0F;

        LivingEntity owner = this.getOwner();
        if (escortFlight && combatTarget == null && (this.isOrderedToSit()
                || owner == null || !owner.isAlive()
                || owner.level() != this.level())) {
            if (phase == FLYING) {
                beginLanding();
                phase = LANDING;
            }
        }

        flightTicks++;
        airborneTicks++;

        // Takeoff: accelerate upward gradually.
        if (phase == TAKING_OFF) {
            this.setNoGravity(true);
            this.fallDistance = 0.0F;

            double progress = Math.min(
                    1.0,
                    (double) flightTicks / TAKEOFF_TICKS
            );

            double upwardSpeed = 0.04 + progress * 0.12;

            this.setDeltaMovement(
                    0,
                    upwardSpeed,
                    0
            );

            this.hasImpulse = true;

            if (flightTicks >= TAKEOFF_TICKS) {
                setFlightState(FLYING);
            }

            return;
        }

        // Hover toward the target block.
        if (phase == FLYING) {

            this.setNoGravity(true);
            this.fallDistance = 0.0F;

            if (combatTarget == null && !escortFlight && (flightDestination == null || airborneTicks > 180)) {
                beginLanding();
                return;
            }

            Vec3 target;
            if (combatTarget != null) {
                target = combatTarget.position().add(0, combatTarget.getBbHeight() * 0.5, 0);
                tryFireHornVolley(combatTarget);
            } else if (escortFlight && owner != null && owner.isAlive()
                    && !this.isOrderedToSit()) {
                // Follow the moving owner rather than a stale destination.
                target = owner.position().add(0, 2.5, 0);

                if (this.distanceToSqr(owner.getX(), this.getY(), owner.getZ()) <= ESCORT_LAND_DISTANCE_SQR
                        && Math.abs(this.getY() - owner.getY()) < 3.5
                        && hasSafeLandingGround()) {
                    beginLanding();
                    return;
                }
            } else {
                if (flightDestination == null) {
                    beginLanding();
                    return;
                }
                target = new Vec3(
                        flightDestination.getX() + 0.5,
                        flightDestination.getY() + 0.15,
                        flightDestination.getZ() + 0.5
                );
            }

            Vec3 difference = target.subtract(this.position());
            turnToward(target);

            double horizontalDistance = Math.sqrt(
                    difference.x * difference.x
                            + difference.z * difference.z
            );

            double speed = escortFlight ? 0.48 : 0.32;

            double velocityX = 0;
            double velocityZ = 0;

            if (horizontalDistance > 0.1) {
                velocityX = difference.x / horizontalDistance * speed;
                velocityZ = difference.z / horizontalDistance * speed;
            }

            double velocityY = Mth.clamp(
                    difference.y * 0.16,
                    escortFlight ? -0.26 : -0.18,
                    escortFlight ? 0.26 : 0.18
            );

            this.setDeltaMovement(
                    velocityX,
                    velocityY,
                    velocityZ
            );

            this.hasImpulse = true;

            if (!escortFlight && horizontalDistance < 0.65
                    && Math.abs(difference.y) < 0.8) {
                beginLanding();
            }

            return;
        }

        // Landing: slowly descend.
        if (phase == LANDING) {

            this.setNoGravity(true);

            // Autonomous landing needs an actual collision-resolved move here.
            // Merely setting delta movement can leave a flying mob hovering if
            // its normal tick movement does not consume that velocity.
            Vec3 descent = new Vec3(0.0D, -0.16D, 0.0D);
            this.setDeltaMovement(descent);
            this.move(net.minecraft.world.entity.MoverType.SELF, descent);
            this.fallDistance = 0.0F;
            this.hasImpulse = true;

            // move() updates collision/onGround; a blocked downward move is
            // also a reliable landing signal for the custom flying entity.
            if (this.onGround() || (this.verticalCollisionBelow
                    && this.getDeltaMovement().y <= 0.0D)) {
                finishLanding();
            }
            // Keep descending until actual ground contact. Returning to FLYING
            // here previously caused an endless FLYING/LANDING loop after dismount.
        }
    }

    private void turnToward(Vec3 target) {
        double dx = target.x - this.getX();
        double dz = target.z - this.getZ();
        if (dx * dx + dz * dz < 0.01) return;
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        this.setYRot(yaw);
        this.setYHeadRot(yaw);
        this.setYBodyRot(yaw);
    }

    private void beginFlight(BlockPos destination) {
        if (getFlightState() != GROUNDED) {
            return;
        }

        this.flightDestination = destination;
        this.escortFlight = false;
        this.airborneTicks = 0;
        this.getNavigation().stop();

        setFlightState(TAKING_OFF);
    }

    private void beginEscortFlight() {
        if (getFlightState() != GROUNDED) return;
        LivingEntity owner = this.getOwner();
        if (owner == null) return;
        this.flightDestination = owner.blockPosition();
        this.escortFlight = true;
        this.airborneTicks = 0;
        this.getNavigation().stop();
        setFlightState(TAKING_OFF);
    }

    private boolean hasSafeLandingGround() {
        // Check for solid ground beneath Axo, without demanding that
        // the owner's current block is clear of the entity's large hitbox.
        BlockPos feet = this.blockPosition();
        for (int down = 0; down <= 3; down++) {
            BlockPos floor = feet.below(down + 1);
            if (this.level().getBlockState(floor).isFaceSturdy(this.level(), floor, Direction.UP)) {
                return true;
            }
        }
        return false;
    }

    private void beginLanding() {
        if (getFlightState() == LANDING) {
            return;
        }

        flightTicks = 0;
        setFlightState(LANDING);
    }

    private void finishLanding() {
        this.riderFlight = false;
        this.entityData.set(RIDER_FLYING, false);
        this.fallDistance = 0.0F;
        this.setNoGravity(false);
        this.setDeltaMovement(Vec3.ZERO);

        this.flightDestination = null;
        this.escortFlight = false;
        this.flightCooldown = 40;

        setFlightState(GROUNDED);
    }

    // Walk close to the owner; fly when the owner gets too far away.
    private class RoyalEscortGoal extends Goal {
        private Vec3 lastPathTarget;
        private int pathRefreshTicks;

        private RoyalEscortGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        private boolean canEscort() {
            LivingEntity owner = AxolotlAllfatherEntity.this.getOwner();
            return AxolotlAllfatherEntity.this.isTame()
                    && !AxolotlAllfatherEntity.this.isOrderedToSit()
                    && owner != null && owner.isAlive()
                    && owner.level() == AxolotlAllfatherEntity.this.level()
                    && getFlightState() == GROUNDED
                    && getTarget() == null;
        }

        @Override
        public boolean canUse() {
            LivingEntity owner = AxolotlAllfatherEntity.this.getOwner();
            return canEscort() && owner != null
                    && AxolotlAllfatherEntity.this.distanceToSqr(owner)
                    > ESCORT_WALK_START_DISTANCE_SQR;
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity owner = AxolotlAllfatherEntity.this.getOwner();
            return canEscort() && owner != null
                    && AxolotlAllfatherEntity.this.distanceToSqr(owner)
                    > ESCORT_WALK_STOP_DISTANCE_SQR;
        }

        @Override
        public void start() {
            lastPathTarget = null;
            pathRefreshTicks = 0;
        }

        @Override
        public void tick() {
            LivingEntity owner = AxolotlAllfatherEntity.this.getOwner();
            if (owner == null) return;

            double distanceSqr = AxolotlAllfatherEntity.this.distanceToSqr(owner);
            if (distanceSqr >= ESCORT_TAKEOFF_DISTANCE_SQR && flightCooldown == 0) {
                beginEscortFlight();
                return;
            }

            // Allow the current path to run; frequent replanning causes circles.
            if (pathRefreshTicks > 0) pathRefreshTicks--;
            Vec3 ownerPos = owner.position();
            boolean ownerMoved = lastPathTarget == null
                    || ownerPos.distanceToSqr(lastPathTarget) >= 2.25;
            if (pathRefreshTicks == 0 &&
                    (ownerMoved || AxolotlAllfatherEntity.this.getNavigation().isDone())) {
                AxolotlAllfatherEntity.this.getNavigation().moveTo(owner, 1.0);
                lastPathTarget = ownerPos;
                pathRefreshTicks = 20;
            }
        }

        @Override
        public void stop() {
            AxolotlAllfatherEntity.this.getNavigation().stop();
            lastPathTarget = null;
        }
    }

    // Find a higher block ahead of Axo.
    private class ObstacleFlightGoal extends Goal {

        private ObstacleFlightGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {

            if (AxolotlAllfatherEntity.this.isOrderedToSit()) {
                return false;
            }

            // Royal Escort handles the owner's long-distance travel.
            LivingEntity owner = AxolotlAllfatherEntity.this.getOwner();
            if (owner != null && !AxolotlAllfatherEntity.this.isOrderedToSit()
                    && AxolotlAllfatherEntity.this.distanceToSqr(owner)
                    >= ESCORT_TAKEOFF_DISTANCE_SQR) {
                return false;
            }

            if (getFlightState() != GROUNDED) {
                return false;
            }

            if (flightCooldown > 0) {
                return false;
            }

            if (!AxolotlAllfatherEntity.this.onGround()) {
                return false;
            }

            // Look where Axo is facing, not at his actual velocity.
            // A blocked mob can have almost zero horizontal velocity.
            double yaw = Math.toRadians(AxolotlAllfatherEntity.this.getYRot());
            Vec3 direction = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));

            // Only launch when a solid obstacle is directly in front.
            BlockPos wall = BlockPos.containing(
                    AxolotlAllfatherEntity.this.getX() + direction.x * 1.4,
                    AxolotlAllfatherEntity.this.getY() + 0.5,
                    AxolotlAllfatherEntity.this.getZ() + direction.z * 1.4
            );
            if (AxolotlAllfatherEntity.this.level().getBlockState(wall)
                    .getCollisionShape(AxolotlAllfatherEntity.this.level(), wall).isEmpty()) {
                return false;
            }

            // Find a 2- or 3-block-high platform in the forward direction.
            // Check the entire entity's collision box at the landing point.
            for (int height = 2; height <= 3; height++) {
                BlockPos target = BlockPos.containing(
                        AxolotlAllfatherEntity.this.getX() + direction.x * 2.5,
                        AxolotlAllfatherEntity.this.getY() + height,
                        AxolotlAllfatherEntity.this.getZ() + direction.z * 2.5
                );
                BlockPos floor = target.below();
                if (!AxolotlAllfatherEntity.this.level().getBlockState(floor).isFaceSturdy(AxolotlAllfatherEntity.this.level(), floor, Direction.UP)) {
                    continue;
                }

                Vec3 landingCenter = new Vec3(
                        target.getX() + 0.5,
                        target.getY(),
                        target.getZ() + 0.5
                );
                Vec3 offset = landingCenter.subtract(
                        AxolotlAllfatherEntity.this.position()
                );
                if (!AxolotlAllfatherEntity.this.level().noCollision(
                        AxolotlAllfatherEntity.this,
                        AxolotlAllfatherEntity.this.getBoundingBox().move(offset)
                )) {
                    continue;
                }

                flightDestination = target;
                return true;
            }

            return false;
        }

        @Override
        public void start() {
            if (flightDestination != null) {
                beginFlight(flightDestination);
            }
        }

        @Override
        public boolean canContinueToUse() {
            return getFlightState() != GROUNDED;
        }
    }

    // Body animation state machine
    private PlayState bodyAnimation(
            AnimationState<AxolotlAllfatherEntity> state
    ) {
        AnimationController<AxolotlAllfatherEntity> controller =
                state.getController();

        int flightState = getFlightState();

        if (flightState != lastAnimatedFlightState) {
            lastAnimatedFlightState = flightState;
            walkingAnimationGraceTicks = 0;
            wasWalkingAnimation = false;
            animationPositionInitialized = false;
            controller.forceAnimationReset();
        }

        // Flight animations take priority.
        if (flightState != GROUNDED) {

            if (flightState == TAKING_OFF) {
                controller.setAnimationSpeed(1.0);
                return state.setAndContinue(TAKEOFF);
            }

            if (flightState == FLYING) {
                controller.setAnimationSpeed(1.0);
                return state.setAndContinue(FLYING_ANIMATION);
            }

            if (flightState == LANDING) {
                controller.setAnimationSpeed(1.0);
                return state.setAndContinue(LANDING_ANIMATION);
            }
        }

        // Existing sitting / standing behavior
        boolean sitting = this.isInSittingPose();

        if (sitting != wasSitting) {

            wasSitting = sitting;
            controller.forceAnimationReset();

            if (sitting) {
                standingUp = false;
                standingAnimationStarted = false;
            } else {
                standingUp = true;
                standingAnimationStarted = false;
            }
        }

        if (sitting) {
            controller.setAnimationSpeed(1.0);
            return state.setAndContinue(STANDING_TO_SITTING);
        }

        if (standingUp) {

            controller.setAnimationSpeed(1.0);

            if (!standingAnimationStarted) {
                standingAnimationStarted = true;
                return state.setAndContinue(SITTING_TO_STANDING);
            }

            if (controller.getAnimationState()
                    != AnimationController.State.STOPPED) {
                return PlayState.CONTINUE;
            }

            standingUp = false;
            standingAnimationStarted = false;
            controller.forceAnimationReset();
        }

        controller.setAnimationSpeed(1.0);

        // Measure real position changes rather than relying solely on the
        // client's motion vector (which may be zero for pathfinding mobs).
        double currentX = this.getX();
        double currentZ = this.getZ();
        boolean changedPosition = false;
        if (animationPositionInitialized) {
            double dx = currentX - lastAnimationX;
            double dz = currentZ - lastAnimationZ;
            changedPosition = dx * dx + dz * dz > 0.000001D;
        }
        lastAnimationX = currentX;
        lastAnimationZ = currentZ;
        animationPositionInitialized = true;

        Vec3 motion = this.getDeltaMovement();
        boolean moving = changedPosition || state.isMoving()
                || motion.x * motion.x + motion.z * motion.z > 0.0001D;

        // Briefly keep walking between network position updates.
        if (moving) {
            walkingAnimationGraceTicks = 6;
        } else if (walkingAnimationGraceTicks > 0) {
            walkingAnimationGraceTicks--;
        }

        boolean shouldWalk = walkingAnimationGraceTicks > 0;
        if (shouldWalk != wasWalkingAnimation) {
            wasWalkingAnimation = shouldWalk;
            walkTransitionJustChanged = true;
            if (shouldWalk) hasEverWalked = true;
            controller.forceAnimationReset();
        }

        if (shouldWalk) {
            controller.setAnimationSpeed(1.0);
            if (walkTransitionJustChanged) {
                walkTransitionJustChanged = false;
                return state.setAndContinue(BEGIN_WALK);
            }
            return state.setAndContinue(BEGIN_WALK);
        }

        if (walkTransitionJustChanged) {
            walkTransitionJustChanged = false;
            return state.setAndContinue(END_WALK);
        }
        // Re-applying the same sequence does not reset GeckoLib's playhead.
        return state.setAndContinue(hasEverWalked ? END_WALK : RESTING_WINGS);
    }

    @Override
    public void registerControllers(
            AnimatableManager.ControllerRegistrar controllers
    ) {

        controllers.add(
                new AnimationController<>(
                        this,
                        "crown_controller",
                        0,
                        state -> state.setAndContinue(CROWN_ORBIT)
                )
        );

        controllers.add(
                new AnimationController<>(
                        this,
                        "gills_controller",
                        0,
                        state -> state.setAndContinue(PASSIVE_GILLS)
                )
        );

        controllers.add(
                new AnimationController<>(
                        this,
                        "body_controller",
                        2,
                        this::bodyAnimation
                )
        );
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
