package com.devaxo.templeoftheaxolotl.grave;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
public final class GravePotBlock extends Block {
 public GravePotBlock(Properties props){super(props);}
 @Override protected boolean canBeReplaced(BlockState state,net.minecraft.world.level.material.Fluid fluid){return false;}
 @Override protected boolean canBeReplaced(BlockState state,net.minecraft.world.item.context.BlockPlaceContext context){return false;}
 @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext ctx){return Block.box(4,0,4,12,7,12);}
 @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){if(player instanceof ServerPlayer p)GraveEvents.inspect(p,pos);return InteractionResult.sidedSuccess(level.isClientSide());}
 @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){if(player instanceof ServerPlayer p)GraveEvents.recover(p,pos,stack);return ItemInteractionResult.sidedSuccess(level.isClientSide());}
}
