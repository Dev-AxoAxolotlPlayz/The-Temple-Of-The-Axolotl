package com.devaxo.templeoftheaxolotl.entity;

import com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids;
import com.devaxo.templeoftheaxolotl.pre07.SubthermalThermoclineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Entity;

/** Shared fluid waypoint rules for licensed large swimmers. */
public final class ThermoclineSwimming {
    private ThermoclineSwimming() { }
    public static boolean licensed(PathfinderMob mob) {
        return mob.getType().is(SubthermalThermoclineBlock.SUBTHERMAL);
    }
    private static boolean isThermocline(net.minecraft.world.level.material.FluidState state) {
        return state.is(Pre07Fluids.THERMOCLINE.get())
                || state.is(Pre07Fluids.THERMOCLINE_FLOWING.get());
    }
    public static boolean inThermocline(PathfinderMob mob) {
        return licensed(mob) && isThermocline(mob.level().getFluidState(mob.blockPosition()));
    }
    /** NeoForge tracks custom fluid immersion separately from vanilla water.
     * Both Elysian source and flowing fluids share this type. Use actual immersion
     * height, not a feet-block guess (which is inaccurate at shallow surfaces). */
    public static boolean inElysianWater(Entity entity) {
        return entity.getFluidTypeHeight(Pre07Fluids.ELYSIUM_TYPE.get()) > 0.0D;
    }
    public static boolean inWaterOrElysium(Entity entity) {
        return entity.isInWater() || inElysianWater(entity);
    }
    public static boolean inSwimmingFluid(PathfinderMob mob) {
        return inWaterOrElysium(mob) || inThermocline(mob) || (mob instanceof AbyssalAxolotlEntity a && a.isSpectral() && (mob.level().getFluidState(mob.blockPosition()).is(Pre07Fluids.STYX.get())||mob.level().getFluidState(mob.blockPosition()).is(Pre07Fluids.STYX_FLOWING.get())));
    }
    public static boolean isNavigable(PathfinderMob mob, BlockPos pos) {
        var fluid = mob.level().getFluidState(pos);
        // Even though the layer is tagged as water for swim physics, non-subthermal
        // creatures must NOT use it as a pathfinding shortcut through the barrier.
        if (isThermocline(fluid)) return licensed(mob);
        return fluid.is(FluidTags.WATER)
                && mob.level().getBlockState(pos).getCollisionShape(mob.level(), pos).isEmpty();
    }
}
