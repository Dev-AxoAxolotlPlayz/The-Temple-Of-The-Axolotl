package com.devaxo.templeoftheaxolotl.client;

import com.devaxo.templeoftheaxolotl.grave.LimboRecovery;
import com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public final class ElysianWaterVisual {
    private ElysianWaterVisual(){}
    public static boolean applies(BlockPos pos,FluidState fluid){
        var level=Minecraft.getInstance().level;
        return pos!=null&&fluid!=null&&(fluid.is(Fluids.WATER)||fluid.is(Fluids.FLOWING_WATER))
            &&level!=null&&LimboRecovery.isLimbo(level)&&UnderworldGeography.region(pos.getX(),pos.getZ())==4
            &&CelestialWaterMode.enabled();
    }
}
