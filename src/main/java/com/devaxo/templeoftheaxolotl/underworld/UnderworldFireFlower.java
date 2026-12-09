package com.devaxo.templeoftheaxolotl.underworld;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.particles.ParticleTypes;
public final class UnderworldFireFlower extends DoublePlantBlock {
 public UnderworldFireFlower(Properties p){super(p);}
 @Override protected boolean mayPlaceOn(BlockState s,BlockGetter l,BlockPos p){return s.is(net.minecraft.tags.BlockTags.DIRT)||s.is(Blocks.BLACKSTONE)||s.is(Blocks.BASALT)||s.is(UnderworldBlocks.get("scorched_grass"))||s.is(UnderworldBlocks.get("scorched_soil"));}
 @Override public void animateTick(BlockState s,Level l,BlockPos p,RandomSource r){if(s.getValue(HALF)==net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER&&r.nextInt(5)==0)l.addParticle(ParticleTypes.FLAME,p.getX()+.3+r.nextDouble()*.4,p.getY()+.7,p.getZ()+.3+r.nextDouble()*.4,0,.02,0);}
}
