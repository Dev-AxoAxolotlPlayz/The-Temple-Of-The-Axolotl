package com.devaxo.templeoftheaxolotl.palace;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.Containers;

/** Stationary, rotatable pedestal: no armor stand, mob, or client-side entity is spawned. */
public final class CelestialArmorDisplayBlock extends BaseEntityBlock {
 public static final MapCodec<CelestialArmorDisplayBlock> CODEC=simpleCodec(CelestialArmorDisplayBlock::new);
 public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
 public CelestialArmorDisplayBlock(BlockBehaviour.Properties props){super(props);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH));}
 @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block,BlockState> b){b.add(FACING);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext ctx){return defaultBlockState().setValue(FACING,ctx.getHorizontalDirection().getOpposite());}
 @Override public BlockState rotate(BlockState state,Rotation rotation){return state.setValue(FACING,rotation.rotate(state.getValue(FACING)));}
 @Override public BlockState mirror(BlockState state,Mirror mirror){return rotate(state,mirror.getRotation(state.getValue(FACING)));}
 @Override public RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
 @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new CelestialArmorDisplayEntity(pos,state);}
 @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
   if(player instanceof ServerPlayer server){
     server.openMenu(new SimpleMenuProvider((id,inv,p)->new CelestialArmorDisplayMenu(id,inv,ContainerLevelAccess.create(level,pos),pos),
       Component.translatable("container.temple_of_the_axolotl.celestial_armor_display")),b->b.writeBlockPos(pos));
   }
   return InteractionResult.sidedSuccess(level.isClientSide);
 }
 @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moved){
   if(!state.is(next.getBlock())){
     if(level.getBlockEntity(pos) instanceof CelestialArmorDisplayEntity be){
       Containers.dropContents(level,pos,be.inventory());level.updateNeighbourForOutputSignal(pos,this);
     }
     super.onRemove(state,level,pos,next,moved);
   }
 }
}
