package com.devaxo.templeoftheaxolotl.cosmic;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Seamless tinted glass: hide shared interior faces; no extra emissive draw geometry. */
public final class CosmicConnectedGlassBlock extends TransparentBlock {
    public CosmicConnectedGlassBlock(Properties properties) { super(properties); }
    @Override public boolean skipRendering(BlockState state, BlockState adjacentState, Direction face) {
        return adjacentState.is(this) || super.skipRendering(state, adjacentState, face);
    }
}
