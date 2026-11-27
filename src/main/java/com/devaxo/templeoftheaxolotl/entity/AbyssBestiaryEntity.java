package com.devaxo.templeoftheaxolotl.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Generic mechanics, unique GeckoLib rigs and animation clips per species. */
public class AbyssBestiaryEntity extends PathfinderMob implements GeoEntity {
    private final AbyssBestiarySpecies species;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public AbyssBestiaryEntity(EntityType<? extends PathfinderMob> type, Level level, AbyssBestiarySpecies species) {
        super(type, level);
        this.species = species;
        // Species-aware goals are added after the parent mob constructor has run.
        configureGoals();
        if (!species.bottomWalker) {
            this.moveControl = new MoveControl(this) {
                @Override public void tick() {
                    if (!ThermoclineSwimming.inSwimmingFluid(AbyssBestiaryEntity.this)) { super.tick(); return; }
                    if (operation != Operation.MOVE_TO) { AbyssBestiaryEntity.this.setSpeed(0); return; }
                    Vec3 delta = new Vec3(wantedX - getX(), wantedY - getY(), wantedZ - getZ());
                    if (delta.lengthSqr() < 0.16) { AbyssBestiaryEntity.this.setSpeed(0); return; }
                    Vec3 direction = delta.normalize();
                    setDeltaMovement(getDeltaMovement().lerp(direction.scale(Math.max(0.045, speedModifier * 0.16)), 0.13));
                    setYRot((float)(Mth.atan2(direction.z, direction.x) * 180 / Math.PI) - 90);
                    yBodyRot = getYRot();
                    float pitch = (float)(-Mth.atan2(direction.y,
                            Math.sqrt(direction.x * direction.x + direction.z * direction.z)) * 180 / Math.PI);
                    setXRot(Mth.rotLerp(0.12F, getXRot(), Mth.clamp(pitch, -45, 45)));
                    setSpeed(0);
                }
            };
        }
    }

    public AbyssBestiarySpecies species() { return species; }
    // Mob constructs navigation inside super(...), before species is assigned.
    // Read the registered EntityType ID during that early step; don't default all fish to walkers.
    private boolean isGroundSpecies() {
        if (species != null) return species.bottomWalker;
        var key = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(getType());
        return switch (key.getPath()) {
            case "barrel_amphipod", "giant_isopod", "supergiant_amphipod", "yeti_crab" -> true;
            default -> false;
        };
    }
    @Override protected PathNavigation createNavigation(Level level) {
        if (!isGroundSpecies()) return new WaterBoundPathNavigation(this, level);
        GroundPathNavigation navigation = new GroundPathNavigation(this, level);
        navigation.setCanFloat(false);
        return navigation;
    }
    @Override protected void registerGoals() { /* Initialized by superclass before species field exists. */ }
    private static final double TERRITORIAL_RANGE = 6.0D;
    private void configureGoals() {
        // Unlike the old single hostile flag, defensive wildlife does not acquire
        // players beyond its territory, and neutral wildlife only retaliates.
        if (species.disposition != AbyssBestiarySpecies.Disposition.PASSIVE && species.attack > 0D) {
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
            if (species.disposition == AbyssBestiarySpecies.Disposition.TERRITORIAL) {
                targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true,
                    target -> target instanceof Player player && !player.isCreative() && !player.isSpectator()
                        && distanceToSqr(player) <= TERRITORIAL_RANGE * TERRITORIAL_RANGE));
            } else if (species.disposition == AbyssBestiarySpecies.Disposition.HUNTER) {
                targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true,
                    target -> target instanceof Player player && !player.isCreative() && !player.isSpectator()));
                // Predatory abyss fauna actually hunts vanilla fish as well as players.
                targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractFish.class, true));
            }
            if (species.bottomWalker) goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.10, true));
            else goalSelector.addGoal(1, new AbyssBestiaryHuntGoal(this));
        }
        if (species.bottomWalker) {
            goalSelector.addGoal(3, new RandomStrollGoal(this, 0.9D, 75));
            goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        } else {
            goalSelector.addGoal(3, new AbyssBestiarySwimGoal(this));
            goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        }
    }
    @Override public void tick() {
        super.tick();
        if (level().isClientSide) return;
        var target = getTarget();
        if (target == null) return;
        // Proximity aggression ends when the intruder backs away. All animals
        // also abandon invalid targets, avoiding endless navigation loops.
        double leash = species.disposition == AbyssBestiarySpecies.Disposition.TERRITORIAL ? 12D
                : species.disposition == AbyssBestiarySpecies.Disposition.NEUTRAL ? 22D : 36D;
        if (!target.isAlive() || target.isSpectator() || (target instanceof Player p && p.isCreative())
                || distanceToSqr(target) > leash * leash) {
            setTarget(null);
            getNavigation().stop();
        }
    }
    /** No water breathing penalty for seabed invertebrates or deep-water fish. */
    @Override protected int decreaseAirSupply(int air) { return air; }
    @Override protected int increaseAirSupply(int air) { return getMaxAirSupply(); }
    @Override public void travel(Vec3 input) {
        if (!species.bottomWalker && ThermoclineSwimming.inSwimmingFluid(this)) {
            moveRelative(0.02F, input);
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.91));
        } else super.travel(input);
    }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 5, state -> {
            double velocity = getDeltaMovement().horizontalDistanceSqr();
            boolean moving = velocity > 0.0015 || (getTarget() != null && getNavigation().isInProgress());
            String clip;
            if (species.bottomWalker) {
                clip = !moving ? "idle" : velocity > 0.07 ? "walk_fast" : "walk";
            } else {
                clip = !moving ? "idle" : getTarget() != null ? "chase" : "swim";
            }
            state.setAnimation(RawAnimation.begin().thenLoop("animation." + species.id + "." + clip));
            return PlayState.CONTINUE;
        }));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public boolean removeWhenFarAway(double distance) {
        return super.removeWhenFarAway(distance);
    }
}
