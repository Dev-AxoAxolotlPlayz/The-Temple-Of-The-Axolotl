package com.devaxo.templeoftheaxolotl.underworld;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;
public final class UnderworldHellfire extends Block {
 public static final BooleanProperty TRANSIENT=BooleanProperty.create("transient"), SURGE=BooleanProperty.create("surge");
 public static final EnumProperty<DoubleBlockHalf> HALF=BlockStateProperties.DOUBLE_BLOCK_HALF;
 public static final MapCodec<UnderworldHellfire> CODEC=simpleCodec(UnderworldHellfire::new);
 public UnderworldHellfire(Properties p){super(p);registerDefaultState(defaultBlockState().setValue(TRANSIENT,false).setValue(SURGE,false).setValue(HALF,DoubleBlockHalf.LOWER));}
 @Override protected MapCodec<? extends Block> codec(){return CODEC;}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(TRANSIENT,HALF,SURGE);}
 public static boolean place(ServerLevel l,BlockPos p,boolean temporary){if(!l.isEmptyBlock(p)||!l.isEmptyBlock(p.above()))return false;var s=UnderworldBlocks.HELLFIRE.get().defaultBlockState().setValue(TRANSIENT,temporary);l.setBlock(p,s,3);l.setBlock(p.above(),s.setValue(HALF,DoubleBlockHalf.UPPER),3);return true;}
 public static boolean burst(ServerLevel l,BlockPos p,int lifetime){if(!l.isEmptyBlock(p)||!l.isEmptyBlock(p.above()))return false;var s=UnderworldBlocks.HELLFIRE.get().defaultBlockState().setValue(TRANSIENT,true).setValue(SURGE,true);l.setBlock(p,s,3);l.setBlock(p.above(),s.setValue(HALF,DoubleBlockHalf.UPPER),3);l.scheduleTick(p,UnderworldBlocks.HELLFIRE.get(),lifetime);return true;}
 @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moved){super.onPlace(s,l,p,old,moved);if(!l.isClientSide&&!old.is(this)&&s.getValue(TRANSIENT)&&s.getValue(HALF)==DoubleBlockHalf.LOWER&&!s.getValue(SURGE))l.scheduleTick(p,this,60);}
 @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){if(s.getValue(TRANSIENT)){var base=s.getValue(HALF)==DoubleBlockHalf.LOWER?p:p.below();if(l.getBlockState(base.above()).is(this)&&l.getBlockState(base.above()).getValue(TRANSIENT))l.removeBlock(base.above(),false);if(l.getBlockState(base).is(this)&&l.getBlockState(base).getValue(TRANSIENT)){l.removeBlock(base,false);l.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF,base.getX()+.5,base.getY()+.9,base.getZ()+.5,4,.2,.35,.2,.02);}}else if(s.getValue(SURGE)){l.setBlock(p,s.setValue(SURGE,false),3);}}
 @Override protected void entityInside(BlockState s,Level l,BlockPos p,Entity e){if(!l.isClientSide&&e instanceof LivingEntity living&&!living.fireImmune()){living.hurt(living.damageSources().inFire(),2);}}
}
