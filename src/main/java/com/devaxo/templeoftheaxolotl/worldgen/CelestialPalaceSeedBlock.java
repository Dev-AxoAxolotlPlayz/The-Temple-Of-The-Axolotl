package com.devaxo.templeoftheaxolotl.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** Placement-only test trigger. The large palace is assembled from staged, linked NBT sections. */
public final class CelestialPalaceSeedBlock extends Block {
    public CelestialPalaceSeedBlock(BlockBehaviour.Properties properties) { super(properties); }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(this) && !movedByPiston && level instanceof ServerLevel serverLevel) {
            CelestialPalaceBuilder.begin(serverLevel, pos);
        }
    }
}
