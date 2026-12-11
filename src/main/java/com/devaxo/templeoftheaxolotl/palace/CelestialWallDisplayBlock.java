package com.devaxo.templeoftheaxolotl.palace;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 12x12x3 pixel freestanding frame, with the outward normal chosen at placement. */
public final class CelestialWallDisplayBlock extends BaseEntityBlock {
 public static final MapCodec<CelestialWallDisplayBlock> CODEC=simpleCodec(CelestialWallDisplayBlock::new);
 public static final DirectionProperty FACING=BlockStateProperties.FACING;
 public static final BooleanProperty GLOW=BooleanProperty.create("glowing");
 public CelestialWallDisplayBlock(Properties properties){super(properties);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(GLOW,false));}
 @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,GLOW);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getClickedFace());}
 @Override public BlockState rotate(BlockState state,Rotation r){return state.setValue(FACING,r.rotate(state.getValue(FACING)));}
 @Override public BlockState mirror(BlockState state,Mirror m){return state.setValue(FACING,m.mirror(state.getValue(FACING)));}
 @Override public RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
 @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new CelestialWallDisplayEntity(pos,state);}
 @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext ctx){return switch(state.getValue(FACING)){
  case NORTH->Block.box(2,2,13,14,14,16);case SOUTH->Block.box(2,2,0,14,14,3);
  case WEST->Block.box(13,2,2,16,14,14);case EAST->Block.box(0,2,2,3,14,14);
  case UP->Block.box(2,0,2,14,3,14);case DOWN->Block.box(2,13,2,14,16,14);
 };}
 @Override protected boolean hasAnalogOutputSignal(BlockState state){return true;}
 @Override protected int getAnalogOutputSignal(BlockState state,Level level,BlockPos pos){return level.getBlockEntity(pos) instanceof CelestialWallDisplayEntity be?be.signal():0;}
 @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
  if(!(level.getBlockEntity(pos) instanceof CelestialWallDisplayEntity be))return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
  if(player.isSpectator())return ItemInteractionResult.FAIL;
  if(stack.is(Items.GLOW_INK_SAC)&&!state.getValue(GLOW)){
   if(!level.isClientSide){level.setBlock(pos,state.setValue(GLOW,true),3);if(!player.getAbilities().instabuild)stack.shrink(1);}return ItemInteractionResult.SUCCESS;
  }
  if(stack.is(Items.SHEARS)&&player.isShiftKeyDown()){
   if(!level.isClientSide&&state.getValue(GLOW))level.setBlock(pos,state.setValue(GLOW,false),3);return ItemInteractionResult.SUCCESS;
  }
  if(stack.isEmpty())return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
  if(!level.isClientSide){if(be.item().isEmpty()){if(be.insert(stack)&&!player.getAbilities().instabuild)stack.shrink(1);}else be.turn();}
  return ItemInteractionResult.SUCCESS;
 }
 @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
  if(player.isSpectator())return InteractionResult.PASS;
  if(!level.isClientSide&&level.getBlockEntity(pos) instanceof CelestialWallDisplayEntity be){if(player.isShiftKeyDown()){ItemStack stack=be.take();if(!stack.isEmpty()&&!player.getInventory().add(stack))player.drop(stack,false);}else be.turn();}
  return InteractionResult.sidedSuccess(level.isClientSide);
 }
 @Override protected void attack(BlockState state,Level level,BlockPos pos,Player player){
  if(!level.isClientSide&&!player.isSpectator()&&level.getBlockEntity(pos) instanceof CelestialWallDisplayEntity be&&!be.item().isEmpty()){
   ItemStack stack=be.take();if(!player.getInventory().add(stack))player.drop(stack,false);
  }
 }
 @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moving){
  if(!state.is(next.getBlock())&&!level.isClientSide&&level.getBlockEntity(pos) instanceof CelestialWallDisplayEntity be){ItemStack item=be.take();if(!item.isEmpty())Containers.dropItemStack(level,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,item);level.updateNeighbourForOutputSignal(pos,this);}
  super.onRemove(state,level,pos,next,moving);
 }
}
