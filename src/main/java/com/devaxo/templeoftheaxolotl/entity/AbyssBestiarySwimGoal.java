package com.devaxo.templeoftheaxolotl.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** Loaded-chunk-only waypoint selection with species-specific depth limits. */
public final class AbyssBestiarySwimGoal extends Goal {
    private final AbyssBestiaryEntity mob;
    private Vec3 waypoint;
    private int cooldown;

    public AbyssBestiarySwimGoal(AbyssBestiaryEntity mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE));
    }
    @Override public boolean canUse() { return ThermoclineSwimming.inSwimmingFluid(mob); }
    @Override public boolean canContinueToUse() { return canUse(); }
    @Override public void tick() {
        if (mob.level().isClientSide) return;
        var sp = mob.species();
        if (waypoint == null || mob.position().distanceToSqr(waypoint) < 4 || --cooldown <= 0 ||
                waypoint.y < sp.minY || waypoint.y > sp.maxY) {
            waypoint = choose();
            cooldown = 70 + mob.getRandom().nextInt(130);
        }
        if (waypoint != null) mob.getMoveControl().setWantedPosition(waypoint.x, waypoint.y, waypoint.z, 0.8);
    }
    private Vec3 choose() {
        var sp = mob.species();
        for (int i = 0; i < 25; i++) {
            int x = mob.blockPosition().getX() + mob.getRandom().nextInt(37) - 18;
            int z = mob.blockPosition().getZ() + mob.getRandom().nextInt(37) - 18;
            int y = Math.max(sp.minY, Math.min(sp.maxY,
                    mob.blockPosition().getY() + mob.getRandom().nextInt(19) - 9));
            BlockPos pos = new BlockPos(x,y,z);
            if (!mob.level().getChunkSource().hasChunk(x >> 4, z >> 4)) continue;
            if (!ThermoclineSwimming.isNavigable(mob, pos)
                    || !ThermoclineSwimming.isNavigable(mob, pos.above())) continue;
            Vec3 candidate = Vec3.atCenterOf(pos);
            if (!clearFluidRoute(candidate)) continue;
            return candidate;
        }
        return null;
    }
    /** Avoid selecting an apparently clear endpoint through solid rock/reef walls. */
    private boolean clearFluidRoute(Vec3 destination) {
        Vec3 start = mob.position().add(0.0, mob.getBbHeight() * 0.5, 0.0);
        Vec3 delta = destination.subtract(start);
        int steps = Math.max(1, (int)Math.ceil(delta.length() * 2.0));
        for (int i = 1; i <= steps; i++) {
            BlockPos probe = BlockPos.containing(start.add(delta.scale((double)i / steps)));
            if (!mob.level().getChunkSource().hasChunk(probe.getX() >> 4, probe.getZ() >> 4)
                    || !ThermoclineSwimming.isNavigable(mob, probe)) return false;
        }
        return true;
    }
    @Override public void stop() { waypoint = null; cooldown = 0; }
}
