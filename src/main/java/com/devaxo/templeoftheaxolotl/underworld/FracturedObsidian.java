package com.devaxo.templeoftheaxolotl.underworld;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
public final class FracturedObsidian extends Block {
 public static final IntegerProperty AGE=IntegerProperty.create("age",0,3);
 public FracturedObsidian(Properties p){super(p);registerDefaultState(defaultBlockState().setValue(AGE,0));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(AGE);}
 @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moved){super.onPlace(s,l,p,old,moved);if(!l.isClientSide&&!old.is(this))l.scheduleTick(p,this,40+l.random.nextInt(40));}
 @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){if(!l.getBlockState(p).is(this))return;if(s.getValue(AGE)>=3)l.setBlock(p,Blocks.LAVA.defaultBlockState(),3);else{l.setBlock(p,s.cycle(AGE),3);l.scheduleTick(p,this,20+r.nextInt(20));}}
}
