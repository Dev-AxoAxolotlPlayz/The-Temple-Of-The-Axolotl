package com.devaxo.templeoftheaxolotl.cosmic;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Two-block flower with the same substrate rules as both cosmic saplings. */
public final class CosmicHibiscusBlock extends DoublePlantBlock {
    public CosmicHibiscusBlock(Properties p){super(p);}
    @Override protected boolean mayPlaceOn(BlockState state,BlockGetter level,BlockPos pos){
        return state.isCollisionShapeFullBlock(level,pos);
    }
}
