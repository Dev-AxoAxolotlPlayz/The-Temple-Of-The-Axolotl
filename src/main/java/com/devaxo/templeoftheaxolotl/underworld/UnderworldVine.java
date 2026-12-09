package com.devaxo.templeoftheaxolotl.underworld;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
public final class UnderworldVine extends com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant {
 public UnderworldVine(Properties p){super(p);}
 @Override protected boolean canSurvive(BlockState s,LevelReader l,BlockPos p){var above=l.getBlockState(p.above());return above.is(this)||above.is(net.minecraft.tags.BlockTags.LEAVES)||above.is(net.minecraft.tags.BlockTags.LOGS)||above.isCollisionShapeFullBlock(l,p.above());}
}
