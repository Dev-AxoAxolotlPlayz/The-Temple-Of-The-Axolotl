package com.devaxo.templeoftheaxolotl.entity;

import com.devaxo.templeoftheaxolotl.item.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;
import java.util.*;

/** Phase 1 companion. Commands and item rewards are authoritative on the server. */
public class AbyssalAxolotlEntity extends TamableAnimal implements GeoEntity {
    public boolean visualDockSwim;

    /**
     * Docked Noodles should not shove players or other entities. Docking is a physical
     * assignment/seat state, NOT a power state: overload, low OowoO, or an inactive
     * neighboring controller must not suddenly make a seated Noodle collide again.
     *
     * Display-like docking: no entity push/collision/normal interaction while
     * seated on its assigned Conduit. The Registry owns intentional undocking.
     * The client mirrors this via REEF_DOCKED.
     */
    // Visual geometry stays full-sized, but the seated entity has a tiny hitbox.
    // Block/seat collision is handled by OowooConduitBlock's hollow frame.
    private boolean reefSeatCollision;
    public void setReefSeatCollision(boolean docked) {
        if(reefSeatCollision==docked)return;
        reefSeatCollision=docked;
        refreshDimensions();
    }
    // LivingEntity#getDimensions(Pose) is final in Minecraft 1.21.1.
    // Its protected getDefaultDimensions(Pose) hook retains the small docked seat box.
    @Override protected net.minecraft.world.entity.EntityDimensions getDefaultDimensions(net.minecraft.world.entity.Pose pose) {
        return reefSeatCollision ? net.minecraft.world.entity.EntityDimensions.fixed(.05F,.05F)
                : super.getDefaultDimensions(pose);
    }
    public boolean reefIsDocked() {
        if (level().isClientSide) return entityData.get(REEF_DOCKED);
        if (!isTame() || !isOrderedToSit()) return false;
        var target = getPersistentData().getCompound("ReefDockTarget");
        if (!target.contains("Pos", net.minecraft.nbt.Tag.TAG_LONG)
                || !level().dimension().location().toString().equals(target.getString("Dimension"))) return false;
        var pos = net.minecraft.core.BlockPos.of(target.getLong("Pos"));
        if (!(level().getBlockEntity(pos) instanceof com.devaxo.templeoftheaxolotl.reef.OowooConduitBlockEntity conduit)
                || !conduit.isAssignedTo(getUUID())
                || !java.util.Objects.equals(conduit.assignedOwnerId(), getOwnerUUID())) return false;
        // Do not allow displacement to revoke docking; that would re-enable
        // collision at precisely the moment another entity pushes this Noodle.
        return true;
    }

    /** The OowoO seat is a fixed physical anchor, not an ordinary sit AI goal. */
    private void enforceDockAnchor() {
        if (!reefIsDocked()) return;
        noPhysics = true;
        setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        getNavigation().stop();
        if (!level().isClientSide) {
            var target = net.minecraft.core.BlockPos.of(getPersistentData()
                    .getCompound("ReefDockTarget").getLong("Pos"));
            double x=target.getX()+0.5, y=target.getY()+1.0, z=target.getZ()+0.5;
            if (distanceToSqr(x,y,z)>0.000001) moveTo(x,y,z,getYRot(),getXRot());
        }
    }
    @Override public void move(net.minecraft.world.entity.MoverType type, net.minecraft.world.phys.Vec3 delta) {
        if (reefIsDocked()) return; // Prevent pre-tick pushing and fluid movement altogether.
        super.move(type, delta);
    }
    @Override public boolean isPushable() {
        return !reefIsDocked() && super.isPushable();
    }
    @Override public boolean isPickable() {
        return !reefIsDocked() && super.isPickable();
    }
    @Override public void push(net.minecraft.world.entity.Entity entity) {
        if (!reefIsDocked()) super.push(entity);
    }
    @Override public boolean canCollideWith(net.minecraft.world.entity.Entity other) {
        return !reefIsDocked() && super.canCollideWith(other);
    }
    @Override public boolean canBeCollidedWith() {
        return !reefIsDocked() && super.canBeCollidedWith();
    }

    // Bonded companions persist; ordinary untamed Noodles behave as wild fauna.
    // Vanilla persistence flags still cover named, bucketed, or otherwise persistent mobs.
    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !isTame();
    }

    private static final EntityDataAccessor<net.minecraft.core.BlockPos> DRILL_BEAM_POS = SynchedEntityData.defineId(AbyssalAxolotlEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Boolean> DRILL_BEAM_ACTIVE = SynchedEntityData.defineId(AbyssalAxolotlEntity.class, EntityDataSerializers.BOOLEAN);
    private int drillBeamUntil;
    public net.minecraft.core.BlockPos drillBeamTarget(){return entityData.get(DRILL_BEAM_ACTIVE)?entityData.get(DRILL_BEAM_POS):null;}
    public void showDrillBeam(net.minecraft.core.BlockPos pos){entityData.set(DRILL_BEAM_POS,pos.immutable());entityData.set(DRILL_BEAM_ACTIVE,true);drillBeamUntil=tickCount+10;}
    private static final EntityDataAccessor<Integer> BEAM_TARGET = SynchedEntityData.defineId(AbyssalAxolotlEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BEAM_UNTIL = SynchedEntityData.defineId(AbyssalAxolotlEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SITTING = SynchedEntityData.defineId(AbyssalAxolotlEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SPECTRAL=SynchedEntityData.defineId(AbyssalAxolotlEntity.class,EntityDataSerializers.BOOLEAN);
    public boolean isSpectral(){return entityData.get(SPECTRAL)||getType()==ModEntities.SPECTROLOTL.get();}
    public void setSpectral(boolean spectral){entityData.set(SPECTRAL,spectral);}
    private static final EntityDataAccessor<Boolean> REEF_DOCKED = SynchedEntityData.defineId(AbyssalAxolotlEntity.class, EntityDataSerializers.BOOLEAN);
    
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private String permanentName = "";
    private final java.util.List<String> learnedInnates = new java.util.ArrayList<>();
    private int innateSlotsUsed = 0;
    private final java.util.List<String> innateMedalGroups = new java.util.ArrayList<>();
    private int innateBlinkCooldown = 0;
    private int innateGhostCooldown = 0;
    private boolean innateStatsDirty = true;
    private static final net.minecraft.resources.ResourceLocation INNATE_MAX_HP = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "noodle_innate_hp");
    private static final net.minecraft.resources.ResourceLocation INNATE_ARMOR = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "noodle_innate_armor");
    private static final net.minecraft.resources.ResourceLocation INNATE_TOUGHNESS = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "noodle_innate_toughness");
    public boolean hasInnate(String id){return learnedInnates.contains(id);}
    private void updateInnateStats(){
        if (level().isClientSide) return;
        var hp=getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        var armor=getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        var toughness=getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS);
        if(hp!=null){
            hp.removeModifier(INNATE_MAX_HP);
            // Compute percentage bonus from base HP, then apply the flat penalty.
            double delta=(hasInnate("tank")?hp.getBaseValue():0.0) - (hasInnate("berserker")?hp.getBaseValue()*0.20:0.0);
            if(delta!=0) hp.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(INNATE_MAX_HP,delta,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        }
        if(armor!=null){armor.removeModifier(INNATE_ARMOR);if(hasInnate("tank"))armor.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(INNATE_ARMOR,30,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));}
        if(toughness!=null){toughness.removeModifier(INNATE_TOUGHNESS);if(hasInnate("tank"))toughness.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(INNATE_TOUGHNESS,20,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));}
        innateStatsDirty=false;
        if(getHealth()>getMaxHealth())setHealth(getMaxHealth());
    }
    // Vanilla TamableAnimal implementations can replace attributes when becoming tamed.
    // Preserve the wild companion's current max-health baseline instead.
    @Override public void setTame(boolean tame, boolean applyTamingSideEffects) {
        var healthAttribute = getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        double originalBase = healthAttribute == null ? 0.0 : healthAttribute.getBaseValue();
        float originalHealth = getHealth();
        super.setTame(tame, applyTamingSideEffects);
        if (healthAttribute != null && originalBase > 0.0) {
            healthAttribute.setBaseValue(originalBase);
            innateStatsDirty = true;
            if (!level().isClientSide) updateInnateStats();
            setHealth(Math.min(originalHealth, getMaxHealth()));
        }
    }
    @Override public boolean fireImmune(){return hasInnate("devilish") || hasInnate("impervious") || super.fireImmune();}
    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source,float amount){
        return !hasInnate("impervious") && super.hurt(source,amount);
    }
    private int noodleXp;
    private int fetchXpCost;
    private boolean drilling;
    private int drillCursor;
    public boolean startDrill(ServerPlayer p){if(!hasInnate("driller")){p.sendSystemMessage(Component.literal("This noodle has not learned Driller."));return false;}cancelJob();drilling=true;drillCursor=0;setGuarding(false);setOrderedToSit(false);p.sendSystemMessage(Component.literal("Drill mode active."));return true;}
    private boolean workaholic(){return hasInnate("driller")&&hasInnate("angelic");}
    private BlockPos gardenHome;
    private int gardenCursor;
    public boolean gardening(){return gardenHome!=null;}
    public boolean startGarden(ServerPlayer p){if(!hasInnate("green_flippers")){p.sendSystemMessage(Component.literal("This noodle has not learned Green Flippers."));return false;}var home=NoodleGardening.find(p);if(home==null){p.sendSystemMessage(Component.literal("Stand near a composter first."));return false;}cancelJob();gardenHome=home;gardenCursor=0;setGuarding(false);setOrderedToSit(false);p.sendSystemMessage(Component.literal("Garden assigned: "+home.toShortString()));return true;}

    private long fetchReadyAt;
    public boolean spendNoodleXp(int cost){if(cost<0||cost>noodleXp)return false;noodleXp-=cost;return true;}
    public int noodleXp(){return noodleXp;}
    public int noodleLevel(){return NoodleProgression.level(noodleXp);}
    public long fetchReadyAt(){return fetchReadyAt;}
    public void awardNoodleXp(int amount){if(isTame()&&!level().isClientSide)noodleXp=(int)Math.min(Integer.MAX_VALUE,(long)noodleXp+Math.max(0,amount));}
    private int jobTicks = 0;
    private int jobQuantity = 0;
    private Item jobItem = Items.AIR;
    
    private java.util.UUID greetingTarget;
    private int greetingTicks = 0;
    private boolean greetingLeft;
    private boolean greetingNuzzled;
    private boolean scoutingDiamonds;
    private net.minecraft.core.BlockPos diamondLocation;
    private boolean guarding = false;
    private int boopCooldown;
    private int ownerAttackStamp = -1, ownerHurtStamp = -1;
    private net.minecraft.core.BlockPos digSite;
    private boolean previousSit, previousGuard;
    private int digStallTicks;
    private boolean diggingJob;
    private boolean activelyFollowingOwner = false;
    private boolean delivering = false;
    private final java.util.Map<Item, Integer> materialDelivery = new java.util.LinkedHashMap<>();

    public AbyssalAxolotlEntity(EntityType<? extends TamableAnimal> type, Level level) { super(type, level); this.moveControl = new NoodleSwimControl(this); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder); builder.define(SPECTRAL,false); builder.define(SITTING, false); builder.define(REEF_DOCKED, false); builder.define(DRILL_BEAM_POS,net.minecraft.core.BlockPos.ZERO);builder.define(DRILL_BEAM_ACTIVE,false);builder.define(BEAM_TARGET, -1); builder.define(BEAM_UNTIL, 0);
    }
    @Override public void setOrderedToSit(boolean sit) { super.setOrderedToSit(sit); entityData.set(SITTING, sit); }
    // Target speeds in blocks/tick: normal/follow 9.6 b/s, guard 13 b/s.
    private static final double SWIM_SPEED = 0.48D;
    private static final double GUARD_SPEED = 0.65D;
    private static final double FETCH_LAND_SPEED = 0.32D;
    private static final double GUARD_RADIUS_SQR = 100.0D;
    private void limitMovementToOwnerSpeed() { /* Fixed mode speeds replace the old owner-velocity cap. */ }
    private static final double OWNER_DEFENSE_RADIUS = 18.0D;
    private static final double BENDS_CURE_RADIUS = 8.0D;

    @Override protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level) {
        return new net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation(this, level);
    }


    // Keep the existing land/water AI, amphibious navigation and animations in
    // agreement, even when the water has its own registered NeoForge FluidType.
    @Override public boolean isInWater() {
        return super.isInWater() || ThermoclineSwimming.inElysianWater(this);
    }

    private boolean elysianSanctuaryShoreRoute(){
        return ThermoclineSwimming.inElysianWater(this)
                && com.devaxo.templeoftheaxolotl.underworld.ElysiumSanctuary.isProxy(this)
                && getNavigation().isInProgress();
    }
    private boolean shorePursuit(){return elysianSanctuaryShoreRoute()||(isSpectral()&&!isTame()&&getNavigation().isInProgress())||getOwner()!=null&&!ThermoclineSwimming.inWaterOrElysium(getOwner())&&(activelyFollowingOwner||busy()||guarding);}
    @Override public boolean canDrownInFluidType(net.neoforged.neoforge.fluids.FluidType type) {return !(isSpectral()&&type==com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids.STYX_TYPE.get())&&super.canDrownInFluidType(type);}
    @Override public int getMaxAirSupply() { return 300; }
    @Override protected int increaseAirSupply(int air) { return getMaxAirSupply(); }

    @Override public void travel(net.minecraft.world.phys.Vec3 input) {
        if (reefIsDocked()) { setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO); return; }
        if (ThermoclineSwimming.inSwimmingFluid(this)) {
            // Use the custom 3D swim controller without land-style upward buoyancy.
            moveRelative(0.02F, input);
            limitMovementToOwnerSpeed();
            net.minecraft.world.phys.Vec3 motion = getDeltaMovement();
            // Never launch above the water surface while pursuing a navigation target.
            net.minecraft.core.BlockPos above = blockPosition().above();
            if (motion.y > 0 && level().getFluidState(above).isEmpty() && !shorePursuit()) {
                motion = new net.minecraft.world.phys.Vec3(motion.x, 0, motion.z);
                setDeltaMovement(motion);
            }
            move(net.minecraft.world.entity.MoverType.SELF, motion);
            setDeltaMovement(getDeltaMovement().scale(0.86D));
        } else {
            limitMovementToOwnerSpeed();
            super.travel(input);
            limitMovementToOwnerSpeed();
        }
    }

    @Override protected void registerGoals() {
        // Aquatic companions must not use FloatGoal: it constantly pushes them to the surface.
        // Their 3D water navigation handles depth instead.
        goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        // Explicit Reef.IO docking overrides ordinary owner-follow, but not combat targeting.
        goalSelector.addGoal(2, new Goal() {
            { setFlags(EnumSet.of(Flag.MOVE)); }
            private net.minecraft.core.BlockPos target() {
                var data = getPersistentData().getCompound("ReefDockTarget");
                if (!data.contains("Pos", net.minecraft.nbt.Tag.TAG_LONG)
                        || !level().dimension().location().toString().equals(data.getString("Dimension"))) return null;
                var pos = net.minecraft.core.BlockPos.of(data.getLong("Pos"));
                if (!(level().getBlockEntity(pos) instanceof com.devaxo.templeoftheaxolotl.reef.OowooConduitBlockEntity conduit)
                        || !conduit.isAssignedTo(getUUID())) return null;
                return pos;
            }
            @Override public boolean canUse() { return isTame() && !isOrderedToSit() && target() != null; }
            @Override public boolean canContinueToUse() { return canUse(); }
            @Override public void tick() {
                var pos = target();
                if (pos == null) return;
                double x = pos.getX()+0.5, y = pos.getY()+1.0, z = pos.getZ()+0.5;
                if (distanceToSqr(x,y,z) <= 2.25D) {
                    if (level().noCollision(AbyssalAxolotlEntity.this, getBoundingBox().move(
                            x-getX(), y-getY(), z-getZ()))) {
                        moveTo(x,y,z,getYRot(),getXRot());
                        getNavigation().stop(); setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
                        setOrderedToSit(true);
                    }
                } else if (tickCount % 10 == 0) {
                    getNavigation().moveTo(x,y,z,1.1D);
                }
            }
        });
        goalSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.Goal() {
            { setFlags(java.util.EnumSet.of(Flag.MOVE)); }
            @Override public boolean canUse() { return jobTicks > 0 || delivering; }
            @Override public boolean canContinueToUse() { return jobTicks > 0 || delivering; }
            @Override public void tick() {
                // Gathering and delivery movement are controlled by the job tick.

            }
        });
        goalSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.Goal() {
            { setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK)); }
            @Override public boolean canUse() { return greetingTarget != null; }
            @Override public boolean canContinueToUse() { return greetingTarget != null; }
            @Override public void tick() { tickGreeting(); }
        });
        goalSelector.addGoal(3, new Goal() {
            { setFlags(EnumSet.of(Flag.MOVE)); }
            @Override public boolean canUse() { return guarding && !busy() && !isOrderedToSit() && validEnemy(getTarget()) && getOwner() != null && distanceToSqr(getOwner()) <= GUARD_RADIUS_SQR; }
            @Override public boolean canContinueToUse() { return canUse(); }
            @Override public void tick() {
                LivingEntity target = getTarget();
                if (target == null) return;
                if (getOwner() == null || distanceToSqr(getOwner()) > GUARD_RADIUS_SQR) {
                    setTarget(null);
                    stopMovement();
                } else if (distanceToSqr(target) <= 64 && hasLineOfSight(target)) stopMovement();
                else if (target.distanceToSqr(getOwner()) <= GUARD_RADIUS_SQR)
                    moveToward(target.getX(), target.getY(), target.getZ());
                else stopMovement();
            }
            @Override public void stop() { stopMovement(); }
        });
        // Vanilla FollowOwnerGoal rejects water-bound navigation in 1.21.1.
        // Use a water-compatible following goal; never teleport or replace the companion.
        goalSelector.addGoal(4, new Goal() {
            { setFlags(EnumSet.of(Flag.MOVE)); }
            private LivingEntity owner;
            @Override public boolean canUse() {
                owner = getOwner();
                return isTame() && !getPersistentData().getBoolean("tota_damned_return") && !isOrderedToSit() && !busy() && greetingTarget == null
                        && owner != null && owner.isAlive()
                        && distanceToSqr(owner) > 8.0D * 8.0D;
            }
            @Override public boolean canContinueToUse() {
                return isTame() && !getPersistentData().getBoolean("tota_damned_return") && !isOrderedToSit() && !busy() && greetingTarget == null
                        && owner != null && owner.isAlive()
                        && distanceToSqr(owner) > 5.0D * 5.0D;
            }
            @Override public void start() {
                activelyFollowingOwner = true;
                getNavigation().stop();
            }
            @Override public void tick() {
                if (owner == null) return;
                // Trail behind the owner's velocity, preserving Y for aquatic and future Angelic flight.
                net.minecraft.world.phys.Vec3 heading = owner.getDeltaMovement();
                heading = new net.minecraft.world.phys.Vec3(heading.x, 0, heading.z);
                if (heading.lengthSqr() < 0.01D) {
                    float yaw = owner.getYRot() * ((float)Math.PI / 180F);
                    heading = new net.minecraft.world.phys.Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
                }
                net.minecraft.world.phys.Vec3 trail = owner.position().subtract(heading.normalize().scale(5.0D));
                double gap = distanceTo(owner);
                double boost = gap > 16 ? 2.2D : gap > 10 ? 1.65D : gap > 8 ? 1.3D : 1.0D;
                if (isInWater()) {
                    getNavigation().stop();
                    getMoveControl().setWantedPosition(trail.x, owner.getY() + owner.getBbHeight() * 0.35D,
                            trail.z, boost);
                } else if ((spectralFlight() || hasInnate("angelic")) && !isOrderedToSit() && !busy()) {
                    // True aerial pursuit: land pathfinding cannot steer a hovering entity.
                    getNavigation().stop();
                    net.minecraft.world.phys.Vec3 delta = new net.minecraft.world.phys.Vec3(
                            trail.x - getX(), spectralFlight()?0:owner.getY() + 1.0D - getY(), trail.z - getZ());
                    if (delta.lengthSqr() > 1.0D) {
                        double speed = gap > 10.0D ? 0.48D : 0.32D;
                        net.minecraft.world.phys.Vec3 desired = delta.normalize().scale(speed);
                        net.minecraft.world.phys.Vec3 current = getDeltaMovement();
                        net.minecraft.world.phys.Vec3 steer = new net.minecraft.world.phys.Vec3(
                                current.x * 0.65D + desired.x * 0.35D,
                                current.y * 0.65D + desired.y * 0.35D,
                                current.z * 0.65D + desired.z * 0.35D);
                        if (level().noCollision(AbyssalAxolotlEntity.this, getBoundingBox().move(steer)))
                            setDeltaMovement(steer);
                    }
                } else {
                    if ((tickCount+getId()) % 10 == 0) getNavigation().moveTo(trail.x, trail.y, trail.z, 1.1D * boost);
                    // A short, collision-checked ledge step allows safe two-block descents.
                    if (getNavigation().isDone() && onGround()
                            && owner.getY() < getY() - 0.5D && owner.getY() >= getY() - 2.5D
                            && distanceToSqr(owner) < 12.0D * 12.0D) {
                        net.minecraft.world.phys.Vec3 toward = new net.minecraft.world.phys.Vec3(
                                owner.getX() - getX(), 0, owner.getZ() - getZ());
                        if (toward.lengthSqr() > 0.01D) {
                            toward = toward.normalize().scale(0.13D);
                            if (level().noCollision(AbyssalAxolotlEntity.this,
                                    getBoundingBox().move(toward.x, 0, toward.z)))
                                setDeltaMovement(getDeltaMovement().add(toward.x, 0, toward.z));
                        }
                    }
                }
            }
            @Override public void stop() {
                activelyFollowingOwner = false;
                owner = null;
                getNavigation().stop();
            }
        });
        // Wild Noodles use real 3D swim waypoints. The thermocline's block shape is
        // intentionally solid for unlicensed mobs; these Noodles have the subthermal
        // tag and must evaluate their own entity-specific fluid permissions instead.
        goalSelector.addGoal(5, new Goal() {
            { setFlags(EnumSet.of(Flag.MOVE)); }
            private net.minecraft.world.phys.Vec3 waypoint;
            private net.minecraft.world.phys.Vec3 lastPosition;
            private int remaining;
            private int stalledTicks;
            private boolean swimming() {
                return com.devaxo.templeoftheaxolotl.entity.ThermoclineSwimming
                        .inSwimmingFluid(AbyssalAxolotlEntity.this);
            }
            @Override public boolean canUse() {
                return !isTame() && swimming() && !elysianSanctuaryShoreRoute() && !isOrderedToSit() && !busy()
                        && greetingTarget == null && getTarget() == null && random.nextInt(55) == 0;
            }
            @Override public boolean canContinueToUse() {
                return !isTame() && swimming() && !elysianSanctuaryShoreRoute() && remaining > 0 && !isOrderedToSit()
                        && !busy() && greetingTarget == null && getTarget() == null
                        && !activelyFollowingOwner && waypoint != null;
            }
            private boolean clearRoute(net.minecraft.world.phys.Vec3 destination) {
                net.minecraft.world.phys.Vec3 origin = position().add(0, getBbHeight() * .5D, 0);
                net.minecraft.world.phys.Vec3 diff = destination.subtract(origin);
                int samples = Math.max(1, (int)Math.ceil(diff.length() * 2.0D));
                for (int step = 1; step <= samples; step++) {
                    net.minecraft.core.BlockPos probe = net.minecraft.core.BlockPos.containing(
                            origin.add(diff.scale((double)step / samples)));
                    if (!level().getChunkSource().hasChunk(probe.getX() >> 4, probe.getZ() >> 4)
                            || !ThermoclineSwimming.isNavigable(AbyssalAxolotlEntity.this, probe))
                        return false;
                }
                return true;
            }
            private boolean selectWaypoint() {
                for (int attempt = 0; attempt < 24; attempt++) {
                    net.minecraft.core.BlockPos probe = blockPosition().offset(
                            random.nextInt(25) - 12, random.nextInt(11) - 5,
                            random.nextInt(25) - 12);
                    if (!level().getChunkSource().hasChunk(probe.getX() >> 4, probe.getZ() >> 4)
                            || !ThermoclineSwimming.isNavigable(AbyssalAxolotlEntity.this, probe)
                            || !ThermoclineSwimming.isNavigable(AbyssalAxolotlEntity.this, probe.above()))
                        continue;
                    var destination = net.minecraft.world.phys.Vec3.atCenterOf(probe);
                    if (distanceToSqr(destination) < 9.0D || !clearRoute(destination)) continue;
                    waypoint = destination;
                    remaining = 55 + random.nextInt(65);
                    stalledTicks = 0;
                    lastPosition = position();
                    return true;
                }
                waypoint = null;
                remaining = 0;
                return false;
            }
            @Override public void start() { selectWaypoint(); }
            @Override public void tick() {
                if (waypoint == null) return;
                --remaining;
                if (lastPosition != null && position().distanceToSqr(lastPosition) < .015D)
                    ++stalledTicks;
                else { stalledTicks = 0; lastPosition = position(); }
                if (distanceToSqr(waypoint) < 2.25D || stalledTicks > 25 || remaining <= 0) {
                    if (!selectWaypoint()) return;
                }
                getMoveControl().setWantedPosition(waypoint.x, waypoint.y, waypoint.z, .65D);
            }
            @Override public void stop() {
                waypoint = null;
                lastPosition = null;
                stalledTicks = 0;
                remaining = 0;
                getMoveControl().setWantedPosition(getX(), getY(), getZ(), 0);
            }
        });
        goalSelector.addGoal(6, new RandomStrollGoal(this, 0.75) {
            @Override public boolean canUse() { return !isTame() && !isInWater() && !busy() && !isOrderedToSit() && super.canUse(); }
        });
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    /** Smooth 3D aquatic pursuit, limited to 103% of the owner's current vehicle-adjusted speed. */
    private static final class NoodleSwimControl extends net.minecraft.world.entity.ai.control.MoveControl {
        private final AbyssalAxolotlEntity noodle;
        NoodleSwimControl(AbyssalAxolotlEntity noodle) { super(noodle); this.noodle = noodle; }
        @Override public void tick() {
            if (!com.devaxo.templeoftheaxolotl.entity.ThermoclineSwimming.inSwimmingFluid(noodle)) {
                // Restore vanilla land steering; otherwise ground pathfinding can never move.
                super.tick();
                return;
            }
            if (operation != Operation.MOVE_TO) {
                noodle.setSpeed(0);
                return;
            }
            net.minecraft.world.phys.Vec3 delta = new net.minecraft.world.phys.Vec3(
                    wantedX - noodle.getX(), wantedY - noodle.getY(), wantedZ - noodle.getZ());
            if (delta.lengthSqr() < 0.04D) { noodle.setSpeed(0); return; }
            net.minecraft.world.phys.Vec3 direction = delta.normalize();
            double gap = noodle.getOwner() == null ? 0 : noodle.distanceTo(noodle.getOwner());
            double desiredSpeed = noodle.guarding ? GUARD_SPEED : SWIM_SPEED * (noodle.activelyFollowingOwner && gap > 8 ? (gap > 16 ? 2.2D : gap > 10 ? 1.65D : 1.3D) : 1.0D);
            // Don't chase a target above the waterline with a vertical leap.
            if (direction.y > 0 && noodle.level().getFluidState(noodle.blockPosition().above()).isEmpty() && !noodle.shorePursuit()) {
                direction = new net.minecraft.world.phys.Vec3(direction.x, 0, direction.z).normalize();
            }
            net.minecraft.world.phys.Vec3 desired = direction.scale(desiredSpeed);
            noodle.setDeltaMovement(noodle.getDeltaMovement().lerp(desired, 0.20D));
            noodle.limitMovementToOwnerSpeed();
            noodle.setYRot((float)(net.minecraft.util.Mth.atan2(direction.z, direction.x) * (180D / Math.PI)) - 90F);
            noodle.yBodyRot = noodle.getYRot();
            // Vanilla X rotation follows the actual 3D swim target (positive pitch = down).
            double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
            float targetPitch = (float) (-net.minecraft.util.Mth.atan2(delta.y, horizontal) * (180D / Math.PI));
            noodle.setXRot(net.minecraft.util.Mth.rotLerp(0.22F, noodle.getXRot(), targetPitch));
            noodle.setSpeed(0);
        }
    }
    @Override public boolean causeFallDamage(float distance, float multiplier, net.minecraft.world.damagesource.DamageSource source) {
        return !hasInnate("angelic") && super.causeFallDamage(distance,multiplier,source);
    }
    @Override public boolean isFood(ItemStack stack) { return false; }
    @Override public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob mate) { return null; }
    public String permanentName() { return permanentName; }
    public boolean hasPermanentName() { return !permanentName.isBlank(); }
    public boolean assignName(ServerPlayer player, String requested) {
        if (!isTame() || !isOwnedBy(player) || hasPermanentName()) return false;
        String clean = requested.strip();
        if (clean.length() < 1 || clean.length() > 32 || !clean.matches("[\\p{L}\\p{N} _-]+")) return false;
        permanentName = clean; setCustomName(Component.literal(clean)); setCustomNameVisible(true); acknowledge(); com.devaxo.templeoftheaxolotl.quest.QuestProgress.signal(player,7); return true;
    }
    @Override public void setCustomName(Component name) {
        if (hasPermanentName() && (name == null || !permanentName.equals(name.getString()))) return;
        super.setCustomName(name);
    }
    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (com.devaxo.templeoftheaxolotl.entity.NoodleInnates.isMedal(stack) && !com.devaxo.templeoftheaxolotl.entity.NoodleInnates.traits(stack).isEmpty()) {
            if (!isTame() || !isOwnedBy(player)) return InteractionResult.FAIL;
            if (!level().isClientSide && player instanceof ServerPlayer owner) {
                var incoming = com.devaxo.templeoftheaxolotl.entity.NoodleInnates.traits(stack);
                boolean valid = !(isSpectral() && incoming.contains("ghost")) && com.devaxo.templeoftheaxolotl.entity.NoodleInnates.canApply(learnedInnates, stack)
                    && innateSlotsUsed + com.devaxo.templeoftheaxolotl.entity.NoodleInnates.cost(stack) <= 5;
                if (valid) {
                    learnedInnates.addAll(incoming);
                    String medalKind = com.devaxo.templeoftheaxolotl.entity.NoodleInnates.kind(stack);
                    if (("quasi".equals(medalKind) && incoming.size() == 4)
                            || (com.devaxo.templeoftheaxolotl.entity.NoodleInnates.fused(stack) && incoming.size() == 2)) {
                        innateMedalGroups.add(("quasi".equals(medalKind) ? "quasi:" : "demi:")
                                + String.join(":", incoming));
                    }
                    innateSlotsUsed += com.devaxo.templeoftheaxolotl.entity.NoodleInnates.cost(stack);
                    com.devaxo.templeoftheaxolotl.quest.QuestProgress.companionInnates(owner,this,innateSlotsUsed);
                    innateStatsDirty=true;
                    if (!owner.getAbilities().instabuild) stack.shrink(1);
                    owner.sendSystemMessage(Component.literal("Innate learned! Capacity: " + innateSlotsUsed + "/5"));
                } else owner.sendSystemMessage(Component.literal("This medal is incompatible or exceeds the five-slot capacity."));
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (stack.is(Items.NAME_TAG)) return InteractionResult.FAIL;
        if (!isTame() && (isSpectral()?stack.is(Items.GHAST_TEAR):stack.is(ModItems.ABYSSAL_TORCH.get()))) {
            if (!level().isClientSide && player instanceof ServerPlayer owner) {
                tame(owner); setOrderedToSit(false);
                if (!owner.getAbilities().instabuild) stack.shrink(1);
                if(isSpectral())owner.sendSystemMessage(Component.literal("Your ghostly noodle trusts you now..."));
                owner.sendSystemMessage(Component.literal(isSpectral()?"Name it in chat: Your name is <name>":"Your Abyssal Axolotl trusts you! Name it in chat: Your name is <name>"));
                level().broadcastEntityEvent(this, (byte)7);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if ((isTame() && isOwnedBy(player) || isSpectral() && !isTame()) && (isSpectral()?stack.is(com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids.STYX_BUCKET.get()):(stack.is(Items.WATER_BUCKET)||stack.is(com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids.ELYSIUM_BUCKET.get())))) {
            if (!level().isClientSide && player instanceof ServerPlayer owner) {
                ItemStack bucket = com.devaxo.templeoftheaxolotl.entity.NoodleItems.makeFilledBucket(this);
                if (!owner.getAbilities().instabuild) stack.shrink(1);
                if (!owner.getInventory().add(bucket)) owner.drop(bucket, false);
                discard();
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (isTame() && isOwnedBy(player) && stack.isEmpty()) {
            if (!level().isClientSide) setOrderedToSit(!isOrderedToSit());
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }
    public void acknowledge() { if (!level().isClientSide) { triggerAnim("ack_head", "ack"); } }
    public net.minecraft.world.entity.Entity activeLaserTarget() {
        // Server clears the synchronized target; client and server tick counts need not match.
        int id = entityData.get(BEAM_TARGET);
        return id < 0 ? null : level().getEntity(id);
    }
    public boolean isGuarding() { return guarding; }
    public void setGuarding(boolean value) { guarding = value && !workaholic(); if (!guarding) setTarget(null); }
    public boolean busy() { return jobTicks > 0 || delivering || greetingTarget != null; }
    public boolean greet(net.minecraft.world.entity.LivingEntity target) {
        if (busy() || !target.isAlive() || target == this || target.getCustomName() == null) return false;
        greetingTarget = target.getUUID(); greetingTicks = 0; greetingNuzzled = false;
        setGuarding(false); setOrderedToSit(false); return true;
    }
    private void tickGreeting() {
        if (!(level() instanceof ServerLevel server) || greetingTarget == null) return;
        net.minecraft.world.entity.Entity entity = server.getEntity(greetingTarget);
        if (!(entity instanceof net.minecraft.world.entity.LivingEntity target) || !target.isAlive() || distanceToSqr(target) > 1024 || ++greetingTicks > 240) {
            finishGreeting(); return;
        }
        if (!greetingNuzzled) {
            // Stand to the side of the target, using its horizontal facing vector.
            net.minecraft.world.phys.Vec3 forward = target.getLookAngle();
            net.minecraft.world.phys.Vec3 side = new net.minecraft.world.phys.Vec3(-forward.z, 0, forward.x).normalize();
            net.minecraft.world.phys.Vec3 desired = target.position().add(side.scale(1.2));
            if (distanceToSqr(desired) > 2.25) {
                getNavigation().moveTo(desired.x, desired.y, desired.z, 1.05); return;
            }
            getNavigation().stop();
            net.minecraft.world.phys.Vec3 toTarget = target.position().subtract(position());
            net.minecraft.world.phys.Vec3 facing = getLookAngle();
            greetingLeft = facing.x * toTarget.z - facing.z * toTarget.x > 0;
            triggerAnim("ack_head", "ack");
            greetingNuzzled = true; greetingTicks = 0;
        } else if (greetingTicks == 10) {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.HEART,
                (getX()+target.getX())/2, Math.min(getY()+getBbHeight(), target.getY()+target.getBbHeight()),
                (getZ()+target.getZ())/2, 7, .3, .25, .3, .02);
        } else if (greetingTicks >= 55) finishGreeting();
    }
    private void finishGreeting() { greetingTarget = null; greetingTicks = 0; greetingNuzzled = false; getNavigation().stop(); }
    private net.minecraft.core.BlockPos scoutOrigin;
    private int scoutCursor;
    private double scoutDistance;
    public boolean scoutDiamond(ServerPlayer owner) {
        if (busy()) return false;
        if(!NoodleProgression.permit(owner,this,Map.of(Items.DIAMOND,1)))return false;
        beginDigJob(); scoutOrigin=blockPosition(); scoutCursor=0; scoutDistance=Double.MAX_VALUE;
        scoutingDiamonds=true;diamondLocation=null;jobItem=Items.AIR;jobQuantity=1;jobTicks=100;delivering=false;
        setOrderedToSit(false);acknowledge();return true;
    }
    private void tickScout(ServerPlayer owner){
        var level=owner.serverLevel();int min=level.getMinBuildHeight(),height=Math.min(32,level.getMaxBuildHeight())-min;
        if(height<=0){cancelJob();return;}
        int total=33*33*height;
        var pos=new net.minecraft.core.BlockPos.MutableBlockPos();
        for(int budget=0;budget<512&&scoutCursor<total;budget++,scoutCursor++){
            int column=scoutCursor/height,x=scoutOrigin.getX()-16+column/33,z=scoutOrigin.getZ()-16+column%33;
            if(!level.hasChunk(x>>4,z>>4)){scoutCursor=(column+1)*height-1;continue;}
            pos.set(x,min+scoutCursor%height,z);var state=level.getBlockState(pos);
            if(state.is(net.minecraft.world.level.block.Blocks.DIAMOND_ORE)||state.is(net.minecraft.world.level.block.Blocks.DEEPSLATE_DIAMOND_ORE)){
                double distance=pos.distSqr(scoutOrigin);if(distance<scoutDistance){scoutDistance=distance;diamondLocation=pos.immutable();}
            }
        }
        if(scoutCursor>=total){scoutOrigin=null;if(diamondLocation==null){owner.sendSystemMessage(Component.literal(permanentName+" found no nearby diamond ore."));cancelJob();}}
    }
    public boolean fetch(Item item, int quantity) {
        if(!(getOwner() instanceof ServerPlayer p))return false;
        var plan=NoodleFetchRules.plan(p,this,Map.of(item,quantity));
        if(plan==null||!NoodleProgression.permit(p,this,plan.items())||plan.xp()>noodleXp){p.sendSystemMessage(Component.literal("This noodle cannot afford or fetch that resource."));return false;}
        fetchXpCost=plan.xp();beginDigJob(); jobItem = item; jobQuantity = plan.items().get(item);
        jobTicks = 20 * (5 + Math.round(10f * Math.min(4095, jobQuantity - 1) / 4095f));
        materialDelivery.clear(); delivering = false; setOrderedToSit(false); acknowledge();return true;
    }
    public boolean fetchMaterials(java.util.Map<Item,Integer> materials, int craftCount) {
        if(!(getOwner() instanceof ServerPlayer p))return false;
        var plan=NoodleFetchRules.plan(p,this,materials);
        if(plan==null||!NoodleProgression.permit(p,this,plan.items())||plan.xp()>noodleXp){p.sendSystemMessage(Component.literal("This noodle cannot afford or fetch those resources."));return false;}
        fetchXpCost=plan.xp();beginDigJob(); materialDelivery.clear(); materialDelivery.putAll(plan.items());
        jobItem = Items.AIR; jobQuantity = Math.max(1, craftCount);
        jobTicks = 20 * (5 + Math.round(10f * Math.min(4095, Math.max(0, materials.values().stream().mapToInt(Integer::intValue).sum()-1)) / 4095f));
        delivering = false; setOrderedToSit(false); acknowledge();return true;
    }
    private void beginDigJob() { previousSit=isOrderedToSit(); previousGuard=guarding; guarding=false; setTarget(null); diggingJob=true; digSite=null; digStallTicks=0; getNavigation().stop(); }
    public void cancelJob() { scoutOrigin=null; drilling=false; gardenHome=null; fetchXpCost=0; if(diggingJob){diggingJob=false;setOrderedToSit(previousSit);guarding=previousGuard;} digSite=null; scoutingDiamonds = false; diamondLocation = null; finishGreeting(); jobTicks = 0; jobQuantity = 0; jobItem = Items.AIR; delivering = false; materialDelivery.clear(); }
    @Override public void tick() {
        // CRITICAL: vanilla tick performs movement/collisions, so anchor BEFORE it.
        noPhysics = reefIsDocked();
        setReefSeatCollision(noPhysics);
        if (noPhysics) enforceDockAnchor();
        super.tick();
        if(!level().isClientSide&&tickCount%20==0&&getPersistentData().getBoolean("tota_damned_companion")&&getOwner() instanceof ServerPlayer owner){var session=com.devaxo.templeoftheaxolotl.grave.LimboRecovery.session(owner);if(com.devaxo.templeoftheaxolotl.grave.LimboRecovery.active(owner)&&session.hasUUID("damnedCompanion")&&getUUID().equals(session.getUUID("damnedCompanion"))){session.putLong("damnedLastPos",blockPosition().asLong());com.devaxo.templeoftheaxolotl.grave.LimboRecovery.save(owner,session);}}
        if (!level().isClientSide && com.devaxo.templeoftheaxolotl.underworld.ElysiumSanctuary.isProxy(this)) return;
        // Physics must be disabled on both logical sides. Previously the client
        // returned before applying the synced dock state, leaving a solid body.
        if (level().isClientSide) {
            noPhysics = entityData.get(REEF_DOCKED);
            setReefSeatCollision(noPhysics);
            return;
        }
        boolean docked = reefIsDocked();
        if (entityData.get(REEF_DOCKED) != docked) entityData.set(REEF_DOCKED, docked);
        noPhysics = docked; // stops block/vehicle pushes, restored automatically when undocked
        setReefSeatCollision(docked);
        if (docked) {
            enforceDockAnchor();
            // Docked means inert display, not ordinary AI still running after
            // the snap-to-anchor operation and reintroducing velocity later.
            return;
        }
        // Release legacy player passengers, but never unseat ferry passengers.
        if(isSpectral()&&getVehicle() instanceof ServerPlayer)stopRiding();
        if(isSpectral()&&getPersistentData().getBoolean("tota_damned_companion")&&!getPersistentData().getBoolean("tota_damned_return")&&getOwner() instanceof ServerPlayer rider&&rider.level()==level()&&rider.isAlive()&&!rider.isPassenger()&&!isPassenger()){
            if(com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.onDock(rider.blockPosition().getX(),rider.blockPosition().getZ())){
                setOrderedToSit(false);if(distanceToSqr(rider)>1.5&&tickCount%5==0)getNavigation().moveTo(rider,1.2);
            }
        }
        if(isSpectral()&&!isTame()&&tickCount%10==0){var lure=level().getNearestPlayer(this,16);if(lure!=null&&!lure.isSpectator()&&(lure.getMainHandItem().is(Items.GHAST_TEAR)||lure.getOffhandItem().is(Items.GHAST_TEAR)))getNavigation().moveTo(lure,1.2);}
        if(gardenHome!=null&&level() instanceof ServerLevel gardenLevel){if(!hasInnate("green_flippers")){cancelJob();return;}if(tickCount%40==0)gardenCursor=NoodleGardening.tick(this,gardenLevel,gardenHome,gardenCursor);return;}
        if(!level().isClientSide&&entityData.get(DRILL_BEAM_ACTIVE)&&(!drilling||tickCount>=drillBeamUntil))entityData.set(DRILL_BEAM_ACTIVE,false);
        if (entityData.get(BEAM_TARGET) >= 0 && tickCount >= entityData.get(BEAM_UNTIL)) {
            entityData.set(BEAM_TARGET, -1);
        }
        limitMovementToOwnerSpeed();
        // Flight uses direct velocity steering, not MoveControl, so it must also
        // update the server-authoritative heading (including body and head).
        if ((spectralFlight()||hasInnate("angelic")) && !isInWater() && !isOrderedToSit() && !busy() && !onGround()) {
            net.minecraft.world.phys.Vec3 motion = getDeltaMovement();
            double horizontal = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            if (horizontal > 0.025D) {
                float heading = (float)(Math.toDegrees(Math.atan2(motion.z, motion.x)) - 90.0D);
                float yaw = net.minecraft.util.Mth.rotLerp(0.35F, getYRot(), heading);
                setYRot(yaw);
                setYBodyRot(yaw);
                setYHeadRot(yaw);
                float pitch = (float)(-Math.toDegrees(Math.atan2(motion.y, horizontal)));
                setXRot(net.minecraft.util.Mth.rotLerp(0.22F, getXRot(),
                        net.minecraft.util.Mth.clamp(pitch, -45.0F, 45.0F)));
            }
        }
        if(innateStatsDirty)updateInnateStats();
        if(tickCount%100==0&&getOwner() instanceof ServerPlayer qp)com.devaxo.templeoftheaxolotl.quest.QuestProgress.companionInnates(qp,this,innateSlotsUsed);
        tickInnateAbilities();
        // Restore air and cure only the actual owner, using the existing persistent Bends state.
        if (ThermoclineSwimming.inSwimmingFluid(this)) setAirSupply(getMaxAirSupply());
        if (tickCount % 20 == 0 && isTame() && getOwner() instanceof ServerPlayer owner
                && distanceToSqr(owner) <= BENDS_CURE_RADIUS * BENDS_CURE_RADIUS
                && com.devaxo.templeoftheaxolotl.event.BendsEvents.hasBends(owner)) {
            com.devaxo.templeoftheaxolotl.event.BendsEvents.cure(owner);
            com.devaxo.templeoftheaxolotl.quest.QuestProgress.signal(owner,13);
            if (level() instanceof ServerLevel server) server.sendParticles(
                    net.minecraft.core.particles.ParticleTypes.HEART, owner.getX(), owner.getY() + 1,
                    owner.getZ(), 6, .35, .35, .35, .03);
        }
        if(workaholic()){guarding=false;setTarget(null);}else tickBoop();
        if(drilling&&hasInnate("driller")&&tickCount%10==0&&getOwner() instanceof ServerPlayer drillerOwner&&level() instanceof ServerLevel drillLevel)drillCursor=NoodleDriller.tick(this,drillerOwner,drillLevel,drillCursor);
        if(scoutOrigin!=null && getOwner() instanceof ServerPlayer scoutOwner){tickScout(scoutOwner);return;}
        if (jobTicks > 0 && getOwner() instanceof Player owner) {
            if (digSite != null && !suitableDigSite(digSite)) digSite=null;
            if (digSite == null && (tickCount+getId())%20==0) digSite=chooseDigSite(owner);
            // Recovery: never allow a failed route or inaccessible site to freeze a job indefinitely.
            if (++digStallTicks >= 100) {
                digSite = chooseDigSite(owner);
                getNavigation().stop();
                digStallTicks = 0;
            }
            if (digSite == null && digStallTicks == 99) {
                // Use current safe ground if no distant site can be reached.
                var here = blockPosition();
                if (suitableDigSite(here)) digSite = here;
            }
            if (digSite != null) {
                var center = net.minecraft.world.phys.Vec3.atBottomCenterOf(digSite);
                if (distanceToSqr(center) > 1.5) moveToward(center.x, center.y, center.z);
                else {
                    stopMovement();
                    if (boopCooldown != 25) getLookControl().setLookAt(getX(), getY()-1, getZ(), 90, 90);
                    if (tickCount % 5 == 0 && level() instanceof ServerLevel server)
                        server.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, level().getBlockState(digSite.below())), getX(), getY()+.1, getZ(), 5, .2,.1,.2,.02);
                    digStallTicks = 0;
                    if (--jobTicks == 0) delivering = true;
                }
            }
        }
        if (delivering && getOwner() instanceof Player owner) {
            moveToward(owner.getX(), owner.getY(), owner.getZ());
            if (distanceToSqr(owner) < 9) {
                if(!(owner instanceof ServerPlayer spOwner)||!NoodleProgression.survival(spOwner)){cancelJob();return;}
                Map<Item,Integer> completed=materialDelivery.isEmpty()?Map.of(jobItem,jobQuantity):materialDelivery;
                if(!scoutingDiamonds){
                    for(var resource:completed.entrySet())if(!NoodleProgression.known(spOwner,resource.getKey())||noodleLevel()<NoodleProgression.minLevel(resource.getKey())){cancelJob();return;}
                    if(completed.values().stream().mapToInt(Integer::intValue).sum()>NoodleProgression.allowance(noodleLevel())){cancelJob();return;}
                    var currentPlan=NoodleFetchRules.plan(spOwner,this,completed);
                    if(currentPlan==null||!currentPlan.items().equals(completed)||currentPlan.xp()!=fetchXpCost){spOwner.sendSystemMessage(Component.literal("Fetch eligibility or recipe cost changed; request cancelled."));cancelJob();return;}
                    if(!spendNoodleXp(fetchXpCost)){spOwner.sendSystemMessage(Component.literal("Insufficient noodle XP."));cancelJob();return;}
                    fetchReadyAt=level().getGameTime()+NoodleProgression.cooldown(completed)*(fetchXpCost>0?2:1);
                    if(fetchXpCost==0)awardNoodleXp(hasInnate("prospector")||hasInnate("ghost")?8:5);
                }else{fetchReadyAt=level().getGameTime()+2400;awardNoodleXp(5);}

                if (scoutingDiamonds && diamondLocation != null) {
                    ItemStack fish = new ItemStack(Items.TROPICAL_FISH);
                    fish.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Diamond Prospecting Fish"));
                    fish.set(net.minecraft.core.component.DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(java.util.List.of(
                        Component.literal("Diamond ore located: X " + diamondLocation.getX() + ", Z " + diamondLocation.getZ()))));
                    if(level() instanceof ServerLevel server)com.devaxo.templeoftheaxolotl.loot.NoodleLootDelivery.deliver(server,getOwnerUUID(),fish);
                    if (owner instanceof ServerPlayer sp) sp.sendSystemMessage(Component.literal(permanentName + " found a diamond ore location! Check the tropical fish."));
                } else if (materialDelivery.isEmpty()) {
                    // One 15% roll per completed Fetch order; no additional gathering time.
                    int count=fetchXpCost==0 && hasInnate("prospector") && random.nextFloat()<(hasInnate("ghost") ? 0.30f : 0.15f) ? Math.min(jobQuantity*2,NoodleProgression.allowance(noodleLevel())) : jobQuantity;
                    dropFetched(jobItem, jobQuantity);
                    if (count > jobQuantity) { dropProspectedBonus(jobItem, count-jobQuantity); celebrateLuckyFind(owner); }
                    if (owner instanceof ServerPlayer sp) sp.sendSystemMessage(Component.literal(permanentName + " brought back " + jobQuantity + " " + jobItem.getDescription().getString() + "!"));
                } else {
                    boolean doubled=fetchXpCost==0 && hasInnate("prospector") && materialDelivery.values().stream().mapToInt(Integer::intValue).sum()*2<=NoodleProgression.allowance(noodleLevel()) && random.nextFloat()<(hasInnate("ghost") ? 0.30f : 0.15f);
                    materialDelivery.forEach((item,count)->{
                        dropFetched(item,count);
                        if(doubled)dropProspectedBonus(item,count);
                    });
                    if (doubled) celebrateLuckyFind(owner);
                    if (owner instanceof ServerPlayer sp) sp.sendSystemMessage(Component.literal(permanentName + " delivered the requested recipe ingredients!"));
                }
                if(!scoutingDiamonds) com.devaxo.templeoftheaxolotl.quest.QuestProgress.signal(spOwner,11);
                cancelJob();
            }
        }
    }
    private void celebrateLuckyFind(Player owner) {
        if (level() instanceof ServerLevel server) {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.TOTEM_OF_UNDYING,
                    getX(),getY()+0.65,getZ(),22,0.45,0.4,0.45,0.08);
            if (owner instanceof ServerPlayer sp) sp.sendSystemMessage(
                    Component.literal("✦ Lucky Find! "+getName().getString()+" discovered bonus treasures!")
                            .withStyle(net.minecraft.ChatFormatting.GOLD));
        }
    }
    private void dropFetched(Item item,int amount){
        String path=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getPath();
        if(hasInnate("devilish")&&hasInnate("prospector")&&(path.startsWith("raw_")||path.equals("ancient_debris")))dropProspectedBonus(item,amount);else dropSupply(item,amount);
    }
    // The raw-ore smelting synergy applies to base and bonus quantities.
    private void dropProspectedBonus(Item item, int amount) {
        if (!hasInnate("devilish") || !(level() instanceof ServerLevel server) || !(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getPath().startsWith("raw_")||item==Items.ANCIENT_DEBRIS)) {
            dropSupply(item,amount);
            return;
        }
        var input = new net.minecraft.world.item.crafting.SingleRecipeInput(new ItemStack(item));
        var recipe = server.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.SMELTING,input,server);
        if (recipe.isPresent()) {
            ItemStack output = recipe.get().value().assemble(input,server.registryAccess());
            if (!output.isEmpty()) {
                int count = Math.max(1,output.getCount());
                for (int i=0;i<amount;i++) dropSupply(output.getItem(),count);
                return;
            }
        }
        dropSupply(item,amount);
    }
    private void stopMovement() {
        getNavigation().stop();
        getMoveControl().setWantedPosition(getX(), getY(), getZ(), 0);
        if (isInWater()) setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
    }
    private void moveToward(double x, double y, double z) {
        if (isInWater()) { getNavigation().stop(); getMoveControl().setWantedPosition(x,y,z,1.0); }
        else if(spectralFlight()){
            getNavigation().stop();var delta=new net.minecraft.world.phys.Vec3(x-getX(),0,z-getZ());var v=getDeltaMovement();
            if(delta.horizontalDistanceSqr()>.09){var step=delta.normalize().scale(Math.min(.36,delta.horizontalDistance()*.3));if(level().noCollision(this,getBoundingBox().move(step)))setDeltaMovement(step.x,v.y,step.z);}
        } else if ((tickCount+getId()) % 10 == 0) getNavigation().moveTo(x,y,z,1.15);
    }
    private boolean validEnemy(LivingEntity e) {
        if(isSpectral()&&e!=null&&com.devaxo.templeoftheaxolotl.underworld.UnderworldSpectres.spectral(e))return e.isAlive()&&e.getPersistentData().getInt(com.devaxo.templeoftheaxolotl.underworld.UnderworldSpectres.REGION)>0&&e.getPersistentData().getInt(com.devaxo.templeoftheaxolotl.underworld.UnderworldSpectres.REGION)<4;return CompanionTargetWhitelist.valid(this, e);
    }
    private boolean autoEnemy(LivingEntity e, LivingEntity owner) {
        if(isSpectral()&&e!=null&&com.devaxo.templeoftheaxolotl.underworld.UnderworldSpectres.spectral(e))return validEnemy(e);return CompanionTargetWhitelist.auto(this, e, owner);
    }
    private void tickBoop() {
        if (boopCooldown > 0) --boopCooldown;
        LivingEntity owner = getOwner();
        if (!isTame() || owner == null || !owner.isAlive() || (hasInnate("ghost")&&!isSpectral())) { setTarget(null); return; }
        boolean pursue = guarding && !busy() && !isOrderedToSit();
        double range = pursue ? OWNER_DEFENSE_RADIUS : 8;
        LivingEntity target = getTarget();
        if (!validEnemy(target) || (!pursue && distanceToSqr(target)>64) || (pursue && target.distanceToSqr(owner)>GUARD_RADIUS_SQR)) target = null;
        LivingEntity assist = null;
        if (owner.getLastHurtMobTimestamp() != ownerAttackStamp) {
            ownerAttackStamp = owner.getLastHurtMobTimestamp();
            assist = owner.getLastHurtMob();
        }
        if (owner.getLastHurtByMobTimestamp() != ownerHurtStamp) {
            ownerHurtStamp = owner.getLastHurtByMobTimestamp();
            LivingEntity attacker = owner.getLastHurtByMob();
            if (validEnemy(attacker) && (!validEnemy(assist) || distanceToSqr(attacker)<distanceToSqr(assist))) assist=attacker;
        }
        if (validEnemy(assist) && distanceToSqr(assist)<=range*range && (target==null || distanceToSqr(assist)<distanceToSqr(target))) target=assist;
        if (target == null && (tickCount+getId()) % 10 == 0) {
            target = level().getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(range),e->autoEnemy(e,owner) && distanceToSqr(e)<=range*range && (pursue || hasLineOfSight(e)))
                .stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        }
        setTarget(target);
        if (target == null || boopCooldown != 0 || distanceToSqr(target)>64 || !hasLineOfSight(target)) return;
        getLookControl().setLookAt(target,90,90);
        var end=target.getBoundingBox().getCenter();
        var start=getEyePosition();
        var direction=end.subtract(start).normalize();
        start=start.add(direction.scale(getBbWidth()*.4));
        // Client renders one continuous dark-blue beam; no dust-particle approximation.
        entityData.set(BEAM_TARGET, target.getId());
        entityData.set(BEAM_UNTIL, tickCount + 5);
        float multiplier=1f + (hasInnate("berserker")?1f:0f) + (hasInnate("tank")?.5f:0f) + (hasInnate("devilish")?.5f:0f);
        float damage=9f*multiplier;
        if(hasInnate("creeper_sense") && target instanceof net.minecraft.world.entity.monster.Creeper)damage=Math.max(damage,target.getHealth()+1);
        if(target.hurt(damageSources().mobAttack(this),damage)){awardNoodleXp(hasInnate("berserker")||hasInnate("devilish")?3:2);if(owner instanceof ServerPlayer p&&target==owner.getLastHurtByMob())com.devaxo.templeoftheaxolotl.quest.QuestProgress.signal(p,10);}
        float attackSpeed=1f + (hasInnate("berserker")?1f:0f) - (hasInnate("tank")?.1f:0f) + (hasInnate("devilish")?.25f:0f);
        boopCooldown=Math.max(2,Math.round(25/attackSpeed));
        if(hasInnate("creeper_sense") && target instanceof net.minecraft.world.entity.monster.Creeper)boopCooldown=Math.min(boopCooldown,5);
    }
    private boolean spectralFlight(){
        if(!isSpectral()||!isTame()||isPassenger()||isOrderedToSit()||busy()||ThermoclineSwimming.inSwimmingFluid(this)||reefIsDocked()||getPersistentData().getBoolean("tota_damned_return"))return false;
        var owner=getOwner();return !(owner!=null&&com.devaxo.templeoftheaxolotl.grave.LimboRecovery.isLimbo(level())&&com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.onDock(owner.blockPosition().getX(),owner.blockPosition().getZ()));
    }
    private double spectralGround(double x,double z,double y){
        var l=level();var start=net.minecraft.core.BlockPos.containing(x,y,z);
        if(!l.hasChunk(start.getX()>>4,start.getZ()>>4))return Double.NaN;
        for(int d=0;d<=12;d++){
            var q=start.below(d);if(q.getY()<l.getMinBuildHeight())break;
            var shape=l.getBlockState(q).getCollisionShape(l,q);var fluid=l.getFluidState(q);
            if(fluid.is(net.minecraft.tags.FluidTags.WATER)
                    ||fluid.is(com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids.STYX.get())
                    ||fluid.is(com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids.STYX_FLOWING.get())){
                return q.getY()+Math.max(fluid.getHeight(l,q),shape.isEmpty()?0:shape.max(net.minecraft.core.Direction.Axis.Y));
            }
            if(!shape.isEmpty())return q.getY()+shape.max(net.minecraft.core.Direction.Axis.Y);
        }
        return Double.NaN;
    }
    private void tickSpectralFlight(){
        if(!spectralFlight()){setNoGravity(false);return;}
        double ground=spectralGround(getX(),getZ(),getY());
        if(!Double.isFinite(ground)){
            var motion=getDeltaMovement();
            ground=spectralGround(getX()+motion.x*2,getZ()+motion.z*2,getY());
        }
        if(!Double.isFinite(ground)){setNoGravity(false);return;}
        setNoGravity(true);fallDistance=0;
        var v=getDeltaMovement();double goal=ground+1.2;
        var owner=getOwner();if(owner!=null&&owner.level()==level())goal=Math.max(ground+.6,Math.min(ground+2.6,owner.getY()+1.1));
        if(getTarget()!=null&&getTarget().isAlive())goal=Math.max(ground+.6,Math.min(ground+2.6,getTarget().getY()+.8));
        double vy=net.minecraft.util.Mth.clamp((goal-getY())*.18,-.25,.25);
        vy=Math.max(-.35,Math.min(vy,ground+3-getY()));
        if(!level().noCollision(this,getBoundingBox().move(0,vy,0)))vy=0;
        setDeltaMovement(v.x,vy,v.z);
    }
    private void tickInnateAbilities(){
        if(innateBlinkCooldown>0)--innateBlinkCooldown;
        if(innateGhostCooldown>0)--innateGhostCooldown;
        if(!(level() instanceof ServerLevel server))return;
        var owner=getOwner();
        if(isSpectral()&&isTame()){tickSpectralFlight();}
        else if(hasInnate("angelic")){
            fallDistance = 0;
            setNoGravity(!busy() && !isOrderedToSit() && !isPassenger() && !isInWater());
            if(tickCount%12==0)server.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,getX(),getY()+0.4,getZ(),2,.35,.25,.35,.01);
            if (!isInWater() && !isOrderedToSit() && !isPassenger() && !busy() && !activelyFollowingOwner) {
                // Keep the noodle about one block above the closest solid surface.
                // Apply small acceleration rather than teleporting every tick.
                net.minecraft.core.BlockPos below = blockPosition();
                for (int d=0; d<=12; d++) {
                    var probe = below.below(d);
                    if (!server.getChunkSource().hasChunk(probe.getX() >> 4, probe.getZ() >> 4)) break;
                    if (!server.getBlockState(probe).getCollisionShape(server, probe).isEmpty()) {
                        double targetY = probe.getY() + 2.0;
                        double error = targetY - getY();
                        double vy = net.minecraft.util.Mth.clamp(error * 0.12 - getDeltaMovement().y * 0.18, -0.22, 0.22);
                        setDeltaMovement(getDeltaMovement().x, getDeltaMovement().y + vy, getDeltaMovement().z);
                        break;
                    }
                }
            } else if (isOrderedToSit() || isPassenger()) {
                setNoGravity(false);
            }
            if(!isInWater() && !onGround() && getDeltaMovement().y<-.22)setDeltaMovement(getDeltaMovement().x,-.22,getDeltaMovement().z);
        }else if(isNoGravity())setNoGravity(false);
        if(owner!=null && hasInnate("blink") && innateBlinkCooldown==0){
            // Protect the owner in dangerous lava or below-world falls by exchanging positions.
            boolean rescue=owner.isInLava() || owner.getY()<server.getMinBuildHeight()+4;
            if(rescue){
                var p=position();
                if(!isInLava() && getY()>server.getMinBuildHeight()+5){
                    var danger=owner.position();
                    owner.teleportTo(p.x,p.y,p.z);
                    teleportTo(danger.x,Math.max(server.getMinBuildHeight()+2,danger.y),danger.z);
                    innateBlinkCooldown=20*30;
                    server.sendParticles(net.minecraft.core.particles.ParticleTypes.PORTAL,p.x,p.y,p.z,32,.5,.5,.5,.1);
                }
            }else if(distanceToSqr(owner)>24*24 && !busy() && !isOrderedToSit()){
                teleportTo(owner.getX()+1,owner.getY(),owner.getZ()+1);
                innateBlinkCooldown=20*10;
            }
        }
        if(hasInnate("ghost") && innateGhostCooldown==0 && owner!=null && !isOrderedToSit()){
            innateGhostCooldown=20*12;
            // Heavenly Lamplighter: the two independently applied Innates unlock hanging lanterns.
            // Check loaded blocks only; never force-load a chunk or replace existing structures.
            if (hasInnate("angelic") && !isInWater() && tickCount % 2 == 0) {
                net.minecraft.core.BlockPos origin = blockPosition();
                boolean placed = false;
                for (int dy = 2; dy <= 9 && !placed; dy++) {
                    net.minecraft.core.BlockPos ceiling = origin.above(dy);
                    net.minecraft.core.BlockPos lantern = ceiling.below();
                    if (!server.getChunkSource().hasChunk(ceiling.getX() >> 4, ceiling.getZ() >> 4) || !server.getChunkSource().hasChunk(lantern.getX() >> 4, lantern.getZ() >> 4)) continue;
                    if (server.getBlockState(lantern).isAir()
                            && server.getBlockState(ceiling).isFaceSturdy(server, ceiling, net.minecraft.core.Direction.DOWN)
                            && server.getMaxLocalRawBrightness(lantern) <= 4) {
                        server.setBlock(lantern, net.minecraft.world.level.block.Blocks.SOUL_LANTERN.defaultBlockState()
                                .setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true), 3);
                        server.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME,
                                lantern.getX()+0.5, lantern.getY()+0.5, lantern.getZ()+0.5, 8, .2,.2,.2,.01);
                        placed = true;
                    }
                }
                if (placed) return;
            }
            var pos=blockPosition();
            // Only use natural darkness and vacant, supported positions; never replace a player block.
            if(server.getMaxLocalRawBrightness(pos)<=4 && server.getBlockState(pos).isAir()
                && server.getBlockState(pos.below()).isFaceSturdy(server,pos.below(),net.minecraft.core.Direction.UP)){
                server.setBlock(pos,net.minecraft.world.level.block.Blocks.SOUL_LANTERN.defaultBlockState(),3);
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME,getX(),getY()+.5,getZ(),8,.3,.3,.3,.01);
            }
        }
    }
    private boolean suitableDigSite(net.minecraft.core.BlockPos pos) {
        return level().hasChunk(pos.getX()>>4,pos.getZ()>>4) && level().getBlockState(pos).getCollisionShape(level(),pos).isEmpty()
            && level().getBlockState(pos.below()).isFaceSturdy(level(),pos.below(),net.minecraft.core.Direction.UP)
            && level().getFluidState(pos).isEmpty() || level().hasChunk(pos.getX()>>4,pos.getZ()>>4) && level().getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER) && level().getBlockState(pos.below()).isFaceSturdy(level(),pos.below(),net.minecraft.core.Direction.UP);
    }
    private net.minecraft.core.BlockPos chooseDigSite(Player owner) {
        var origin=owner.blockPosition();
        int testedPaths=0;
        int firstAngle=random.nextInt(16);
        for(int step=0;step<16;step++) {
            int angle=(firstAngle+step)%16;
            double theta=angle*Math.PI/8;
            for(int y=0;y<=12;y++) for(int sign:new int[]{-1,1}) {
                var candidate=origin.offset((int)Math.round(10*Math.cos(theta)),y*sign,(int)Math.round(10*Math.sin(theta)));
                if(suitableDigSite(candidate)){if(isInWater() || getNavigation().createPath(candidate,0)!=null)return candidate;if(++testedPaths>=3)return null;}
            }
        }
        return null;
    }
    private void dropSupply(Item item, int amount) {
        if(!(level() instanceof ServerLevel server)||getOwnerUUID()==null)return;
        while(amount>0&&item!=Items.AIR){int n=Math.min(amount,item.getDefaultMaxStackSize());com.devaxo.templeoftheaxolotl.loot.NoodleLootDelivery.deliver(server,getOwnerUUID(),new ItemStack(item,n));amount-=n;}
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);tag.putBoolean("Spectral",isSpectral()); tag.putString("PermanentName", permanentName);
        tag.putBoolean("NoodleDrilling",drilling);tag.putInt("NoodleDrillCursor",drillCursor);
        if(gardenHome!=null){tag.putLong("NoodleGardenHome",gardenHome.asLong());tag.putInt("NoodleGardenCursor",gardenCursor);}
        tag.putInt("NoodleXP",noodleXp);tag.putInt("NoodleFetchXpCost",fetchXpCost);tag.putBoolean("NoodleFetchRulesV2",true);tag.putInt("NoodleLevel",noodleLevel());tag.putLong("NoodleFetchReady",fetchReadyAt);
        if(scoutOrigin!=null){tag.putLong("ScoutOrigin",scoutOrigin.asLong());tag.putInt("ScoutCursor",scoutCursor);tag.putDouble("ScoutDistance",scoutDistance);}
        com.devaxo.templeoftheaxolotl.entity.NoodleInnates.writeTraits(tag, learnedInnates);
        tag.putInt("NoodleInnateSlots", innateSlotsUsed);
        net.minecraft.nbt.ListTag groups = new net.minecraft.nbt.ListTag();
        for (String group : innateMedalGroups) groups.add(net.minecraft.nbt.StringTag.valueOf(group));
        tag.put("NoodleMedalGroups", groups);
        tag.putInt("NoodleBlinkCooldown",innateBlinkCooldown);
        tag.putInt("NoodleGhostCooldown",innateGhostCooldown);
        tag.putBoolean("NoodleGuarding", guarding);
        tag.putBoolean("NoodleSitting", entityData.get(SITTING));
        tag.putInt("JobTicks", jobTicks); tag.putInt("JobQuantity", jobQuantity);
        tag.putString("JobItem", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(jobItem).toString());
        tag.putBoolean("Delivering", delivering);
        tag.putBoolean("DiggingJob",diggingJob); tag.putBoolean("PreviousSit",previousSit); tag.putBoolean("PreviousGuard",previousGuard);
        if(digSite!=null) tag.putLong("DigSite",digSite.asLong());
        tag.putBoolean("ScoutingDiamonds", scoutingDiamonds);
        if (diamondLocation != null) tag.putLong("DiamondLocation", diamondLocation.asLong());
        net.minecraft.nbt.ListTag entries = new net.minecraft.nbt.ListTag();
        materialDelivery.forEach((item, count) -> {
            CompoundTag entry = new CompoundTag();
            entry.putString("Id", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).toString());
            entry.putInt("Count", count); entries.add(entry);
        });
        tag.put("Materials", entries);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);setSpectral(tag.getBoolean("Spectral")); permanentName = tag.getString("PermanentName");
        drilling=tag.getBoolean("NoodleDrilling");drillCursor=Math.floorMod(tag.getInt("NoodleDrillCursor"),2197);
        gardenHome=tag.contains("NoodleGardenHome")?BlockPos.of(tag.getLong("NoodleGardenHome")):null;gardenCursor=Math.floorMod(tag.getInt("NoodleGardenCursor"),81);
        noodleXp=Math.max(0,tag.getInt("NoodleXP"));fetchXpCost=Math.max(0,tag.getInt("NoodleFetchXpCost"));fetchReadyAt=tag.getLong("NoodleFetchReady");
        scoutOrigin=tag.contains("ScoutOrigin")?net.minecraft.core.BlockPos.of(tag.getLong("ScoutOrigin")):null;scoutCursor=tag.getInt("ScoutCursor");scoutDistance=tag.getDouble("ScoutDistance");
        learnedInnates.clear(); learnedInnates.addAll(com.devaxo.templeoftheaxolotl.entity.NoodleInnates.readTraits(tag));
        innateBlinkCooldown=tag.getInt("NoodleBlinkCooldown");innateGhostCooldown=tag.getInt("NoodleGhostCooldown");innateStatsDirty=true;
        innateMedalGroups.clear();
        net.minecraft.nbt.ListTag savedGroups = tag.getList("NoodleMedalGroups", net.minecraft.nbt.Tag.TAG_STRING);
        for (int i = 0; i < savedGroups.size(); i++) innateMedalGroups.add(savedGroups.getString(i));
        innateSlotsUsed = tag.contains("NoodleInnateSlots")
                ? Math.min(5, Math.max(0, tag.getInt("NoodleInnateSlots")))
                : learnedInnates.size();
        if (!permanentName.isBlank()) { super.setCustomName(Component.literal(permanentName)); setCustomNameVisible(true); }
        setOrderedToSit(tag.getBoolean("NoodleSitting")); guarding = tag.getBoolean("NoodleGuarding");
        jobTicks = tag.getInt("JobTicks"); jobQuantity = tag.getInt("JobQuantity"); delivering = tag.getBoolean("Delivering");
        net.minecraft.resources.ResourceLocation savedItem = net.minecraft.resources.ResourceLocation.tryParse(tag.getString("JobItem"));
        jobItem = savedItem != null && net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(savedItem)
                ? net.minecraft.core.registries.BuiltInRegistries.ITEM.get(savedItem) : Items.AIR;
        diggingJob=tag.getBoolean("DiggingJob"); previousSit=tag.getBoolean("PreviousSit"); previousGuard=tag.getBoolean("PreviousGuard"); digSite=tag.contains("DigSite")?net.minecraft.core.BlockPos.of(tag.getLong("DigSite")):null;
        scoutingDiamonds = tag.getBoolean("ScoutingDiamonds");
        diamondLocation = tag.contains("DiamondLocation") ? net.minecraft.core.BlockPos.of(tag.getLong("DiamondLocation")) : null;
        materialDelivery.clear();
        net.minecraft.nbt.ListTag entries = tag.getList("Materials", net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int i = 0; i < entries.size(); i++) {
            CompoundTag entry = entries.getCompound(i);
            net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(entry.getString("Id"));
            if (id != null && net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(id)) {
                materialDelivery.put(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id), Math.max(0, Math.min(4096, entry.getInt("Count"))));
            }
        }
        if (!tag.getBoolean("NoodleFetchRulesV2")&&(jobTicks>0||delivering)&&!scoutingDiamonds)cancelJob();
        if (jobItem == Items.AIR && materialDelivery.isEmpty() && !scoutingDiamonds && !delivering && jobTicks > 0) cancelJob();
        // Before this balance fix both wild and tamed Noodles were registered at
        // 24 base HP. The vanilla Attributes NBT preserves that obsolete base
        // across saves, buckets, and Registry snapshots. Upgrade only that
        // exact legacy value; other customized bases are left alone.
        if (!level().isClientSide) {
            var maxHp = getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
            if (maxHp != null && Math.abs(maxHp.getBaseValue() - 24.0D) < 0.001D) {
                double oldMax = 24.0D
                        * (1.0D + (hasInnate("tank") ? 1.0D : 0.0D)
                        - (hasInnate("berserker") ? 0.20D : 0.0D));
                // Read the saved current HP directly: vanilla may temporarily
                // clamp HP while loading attributes before Innates are restored.
                float previousHealth = tag.contains("Health", net.minecraft.nbt.Tag.TAG_FLOAT)
                        ? tag.getFloat("Health") : getHealth();
                boolean wasFull = previousHealth >= oldMax - 0.01D;
                maxHp.setBaseValue(40.0D);
                innateStatsDirty = true;
                updateInnateStats(); // Reapply Innates against the 40-HP base.
                if (wasFull) setHealth(getMaxHealth());
                else setHealth(Math.min(previousHealth, getMaxHealth()));
            }
        }
    }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 5, state -> {
            if (entityData.get(SITTING)) return state.setAndContinue(RawAnimation.begin().thenLoop("sitting"));
            // Angelic aerial locomotion shares the aquatic swim cycle, not the cow-like land walk.
            if (visualDockSwim) return state.setAndContinue(RawAnimation.begin().thenLoop("swim_animation"));
            if ((isSpectral()&&isTame()&&!isPassenger() || hasInnate("angelic")) && !isInWater() && !isOrderedToSit() && !onGround())
                return state.setAndContinue(RawAnimation.begin().thenLoop("swim_animation"));
            if (state.isMoving()) return state.setAndContinue(RawAnimation.begin().thenLoop(ThermoclineSwimming.inSwimmingFluid(this) ? "swim_animation" : "land_walking"));
            return state.setAndContinue(RawAnimation.begin().thenLoop("idle_gills"));
        }));
        controllers.add(new AnimationController<>(this, "ack_head", 0, state -> PlayState.STOP)
            .triggerableAnim("ack", RawAnimation.begin().thenPlay("tota_smile_sequence")));

    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
