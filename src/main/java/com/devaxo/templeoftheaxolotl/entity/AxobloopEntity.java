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

/** Abyss swimmer with model-fitted entity dimensions. */
public class AxobloopEntity extends PathfinderMob implements GeoEntity {
    // Abyss inhabitants persist across player-distance despawn checks.
    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    private int terrainCooldown;
    private net.minecraft.core.BlockPos lastTerrainProbe;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public AxobloopEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.moveControl = new net.minecraft.world.entity.ai.control.MoveControl(this) {
            @Override public void tick() {
                if (!ThermoclineSwimming.inSwimmingFluid(AxobloopEntity.this)) { super.tick(); return; }
                if (operation != Operation.MOVE_TO) { AxobloopEntity.this.setDeltaMovement(getDeltaMovement().scale(0.94)); AxobloopEntity.this.setSpeed(0); return; }
                Vec3 delta = new Vec3(wantedX - getX(), wantedY - getY(), wantedZ - getZ());
                if (delta.lengthSqr() < 0.16) { AxobloopEntity.this.setSpeed(0); return; }
                Vec3 dir = delta.normalize();
                setDeltaMovement(getDeltaMovement().lerp(dir.scale(Math.max(0.12, speedModifier * 0.40)), 0.20));
                setYRot((float)(net.minecraft.util.Mth.atan2(dir.z, dir.x) * 180 / Math.PI) - 90);
                yBodyRot = getYRot();
                float wantedPitch = (float)(-net.minecraft.util.Mth.atan2(dir.y,
                        Math.sqrt(dir.x * dir.x + dir.z * dir.z)) * 180 / Math.PI);
                setXRot(net.minecraft.util.Mth.rotLerp(0.12F, getXRot(),
                        net.minecraft.util.Mth.clamp(wantedPitch, -50F, 50F)));
                setSpeed(0);
            }
        };
    }
    @Override protected PathNavigation createNavigation(Level level) { return new WaterBoundPathNavigation(this, level); }
    @Override protected void registerGoals() {
        goalSelector.addGoal(2, new AbyssalFreeSwimGoal(this, 1.10));
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }
    @Override public void travel(Vec3 input) {
        if (ThermoclineSwimming.inSwimmingFluid(this)) {
            moveRelative(0.02F, input);
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.90));
        } else super.travel(input);
    }
    @Override public void tick() {
        super.tick();
        if (level().isClientSide || !(level() instanceof net.minecraft.server.level.ServerLevel server)) return;
        Vec3 velocity = getDeltaMovement();
        if (velocity.lengthSqr() > 0.0005D) {
            float pitch = (float) -Math.toDegrees(Math.atan2(velocity.y, Math.hypot(velocity.x, velocity.z)));
            setXRot(net.minecraft.util.Mth.rotLerp(0.15F, getXRot(),
                    net.minecraft.util.Mth.clamp(pitch, -55F, 55F)));
        }
        // The Bloop remains neutral. Only real AABB overlap causes a swallow.
        for (net.minecraft.world.entity.player.Player player : server.getEntitiesOfClass(
                net.minecraft.world.entity.player.Player.class, getBoundingBox(),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && !p.isPassenger())) {
            if (getBoundingBox().intersects(player.getBoundingBox())) {
                // Kill bypasses armor and dodge; the damage source is still attributable to the Bloop.
                var type = server.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(net.minecraft.resources.ResourceKey.create(
                                net.minecraft.core.registries.Registries.DAMAGE_TYPE,
                                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        "temple_of_the_axolotl", "axobloop_swallowed")));
                var swallow = new net.minecraft.world.damagesource.DamageSource(type, this);
                player.hurt(swallow, Float.MAX_VALUE);
                if (player.isAlive()) player.kill();
            }
        }
        for (Shorkolotl100Entity sub : server.getEntitiesOfClass(Shorkolotl100Entity.class,
                getBoundingBox(), e -> e.isAlive())) {
            if (getBoundingBox().intersects(sub.getBoundingBox())) {
                // Use the existing submarine hull-damage API, twice if needed.
                for (int n = 0; n < 4 && sub.isAlive(); n++) sub.leviathanHullHit();
            }
        }
        if (terrainCooldown-- <= 0 && velocity.lengthSqr() > 0.01D) {
            terrainCooldown = 10;
            var box = getBoundingBox();
            Vec3 direction = velocity.normalize();
            Vec3 center = box.getCenter();
            double reach = Math.min(
                    Math.abs(direction.x) < 1e-6 ? Double.POSITIVE_INFINITY : box.getXsize() / (2 * Math.abs(direction.x)),
                    Math.min(Math.abs(direction.y) < 1e-6 ? Double.POSITIVE_INFINITY : box.getYsize() / (2 * Math.abs(direction.y)),
                    Math.abs(direction.z) < 1e-6 ? Double.POSITIVE_INFINITY : box.getZsize() / (2 * Math.abs(direction.z))));
            var probe = net.minecraft.core.BlockPos.containing(center.add(direction.scale(reach)));
            if (!probe.equals(lastTerrainProbe) || horizontalCollision || verticalCollision) {
                lastTerrainProbe = probe;
                com.devaxo.templeoftheaxolotl.abyss.TemporaryLeviathanTerrain.get(server).devourSphere(server, probe, 16);
            }
        }
    }
    @Override protected int decreaseAirSupply(int air) { return air; }
    @Override protected int increaseAirSupply(int air) { return getMaxAirSupply(); }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 5, state -> {
            boolean swimming = getDeltaMovement().lengthSqr() > 0.0025;
            state.setAnimation(RawAnimation.begin().thenLoop("animation.axobloop." + (swimming ? "swim" : "idle")));
            return PlayState.CONTINUE;
        }));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
