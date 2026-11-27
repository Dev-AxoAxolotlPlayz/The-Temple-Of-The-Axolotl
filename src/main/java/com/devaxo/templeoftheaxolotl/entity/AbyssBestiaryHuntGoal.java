package com.devaxo.templeoftheaxolotl.entity;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/** Fluid-aware pursuit: bypasses vanilla water-path failure at thermocline blocks. */
public final class AbyssBestiaryHuntGoal extends Goal {
    private final AbyssBestiaryEntity hunter;
    private int attackCooldown;

    public AbyssBestiaryHuntGoal(AbyssBestiaryEntity hunter) {
        this.hunter = hunter;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }
    @Override public boolean canUse() {
        return hunter.getTarget() != null && hunter.getTarget().isAlive()
                && ThermoclineSwimming.inSwimmingFluid(hunter);
    }
    @Override public boolean canContinueToUse() { return canUse(); }
    @Override public void tick() {
        LivingEntity prey = hunter.getTarget();
        if (prey == null || !prey.isAlive()) return;
        hunter.getLookControl().setLookAt(prey, 25F, 25F);
        hunter.getMoveControl().setWantedPosition(prey.getX(), prey.getY() + prey.getBbHeight() * 0.4,
                prey.getZ(), 1.15D);
        if (attackCooldown > 0) attackCooldown--;
        double reach = hunter.getBbWidth() * 0.5 + prey.getBbWidth() * 0.5 + 0.8;
        double dy = Math.abs(hunter.getY() + hunter.getBbHeight() * 0.5 - prey.getY() - prey.getBbHeight() * 0.5);
        if (attackCooldown == 0 && hunter.distanceToSqr(prey) <= reach * reach + 2.0 && dy < 2.8) {
            hunter.doHurtTarget(prey);
            attackCooldown = 22;
        }
    }
    @Override public void stop() {
        hunter.getMoveControl().setWantedPosition(hunter.getX(), hunter.getY(), hunter.getZ(), 0);
    }
}
