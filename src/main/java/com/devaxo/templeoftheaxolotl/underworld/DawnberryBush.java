package com.devaxo.templeoftheaxolotl.underworld;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
public final class DawnberryBush extends SweetBerryBushBlock {
 public DawnberryBush(Properties p){super(p);}
 @Override protected boolean mayPlaceOn(BlockState below,BlockGetter l,BlockPos p){return below.is(UnderworldBlocks.get("elysian_grass"))||below.is(UnderworldBlocks.get("elysian_soil"))||below.getBlock() instanceof FarmBlock;}
 @Override public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext ctx){var below=ctx.getLevel().getBlockState(ctx.getClickedPos().below());if(below.getBlock() instanceof FarmBlock&&below.getValue(BlockStateProperties.MOISTURE)==0)return null;return super.getStateForPlacement(ctx);}
 @Override protected void entityInside(BlockState s,Level l,BlockPos p,Entity e){} // no thorns or slowdown
 @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){if(s.getValue(AGE)<3)return InteractionResult.PASS;if(!l.isClientSide){popResource(l,p,new ItemStack(UnderworldBlocks.DAWNBERRY.get(),2+l.random.nextInt(2)));l.setBlock(p,s.setValue(AGE,1),3);}return InteractionResult.sidedSuccess(l.isClientSide);}
 @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos p,Player player,InteractionHand hand,BlockHitResult hit){if(stack.is(Items.BONE_MEAL)&&s.getValue(AGE)<3)return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;return s.getValue(AGE)==3?ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION:ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;}
}
