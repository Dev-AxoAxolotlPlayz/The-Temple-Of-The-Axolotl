package com.devaxo.templeoftheaxolotl.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;

/** Three-dimensional patrol with an enforced deep-water waypoint ceiling. */
public class AbyssalFreeSwimGoal extends Goal {
    private int minPatrolY() { return mob instanceof AbyssalAnglerEntity ? 103 : mob.level().getMinBuildHeight() + 2; }
    private int maxPatrolY() {
        if (mob instanceof AbyssalAnglerEntity) return 112;
        if (mob instanceof AxobloopEntity) return 103;
        return mob.level().getMaxBuildHeight() - 3;
    }
    private final PathfinderMob mob;
    private final double speed;
    private int cooldown;
    private Vec3 target;

    public AbyssalFreeSwimGoal(PathfinderMob mob, double speed) {
        this.mob = mob;
        this.speed = speed;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override public boolean canUse() { return ThermoclineSwimming.inSwimmingFluid(mob); }
    @Override public boolean canContinueToUse() { return ThermoclineSwimming.inSwimmingFluid(mob); }

    @Override public void tick() {
        if (mob.level().isClientSide) return;
        boolean outsideHabitat = mob.getY() > maxPatrolY() || mob.getY() < minPatrolY();
        // Never retain an invalid patrol waypoint, even after a chase or external displacement.
        if (target != null && (target.y > maxPatrolY() + 0.5 || target.y < minPatrolY())) target = null;
        if (target == null || mob.position().distanceToSqr(target) < 5.0 || --cooldown <= 0) {
            target = choose(outsideHabitat);
            cooldown = outsideHabitat ? 30 : 180 + mob.getRandom().nextInt(160);
        }
        if (target != null) mob.getMoveControl().setWantedPosition(target.x, target.y, target.z, speed);
    }

    private Vec3 choose(boolean recovery) {
        int minY = Math.max(minPatrolY(), mob.level().getMinBuildHeight() + 2);
        int maxY = Math.min(maxPatrolY(), mob.level().getMaxBuildHeight() - 3);
        if (minY > maxY) return null;
        for (int i = 0; i < 40; i++) {
            int x = mob.blockPosition().getX() + mob.getRandom().nextInt(65) - 32;
            int z = mob.blockPosition().getZ() + mob.getRandom().nextInt(65) - 32;
            int y = recovery
                    ? Math.max(minY, Math.min(maxY, mob.blockPosition().getY() + (mob.getY() > maxY ? -12 : 12)))
                    : Math.min(maxY, mob.blockPosition().getY() + mob.getRandom().nextInt(25) - 12);
            y = Math.max(minY, y);
            BlockPos p = new BlockPos(x, y, z);
            if (!mob.level().getChunkSource().hasChunk(p.getX() >> 4, p.getZ() >> 4)) continue;
            if (ThermoclineSwimming.isNavigable(mob, p)) {
                return Vec3.atCenterOf(p);
            }
        }
        return null;
    }

    @Override public void stop() { target = null; cooldown = 0; }
}
