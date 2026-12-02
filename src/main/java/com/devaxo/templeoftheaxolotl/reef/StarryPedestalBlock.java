package com.devaxo.templeoftheaxolotl.reef;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** All items are decorative; special compatible ones receive network power. */
public final class StarryPedestalBlock extends BaseEntityBlock {
    public static final MapCodec<StarryPedestalBlock> CODEC=simpleCodec(StarryPedestalBlock::new);
    public StarryPedestalBlock(Properties properties){super(properties);}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override public RenderShape getRenderShape(BlockState state){return RenderShape.ENTITYBLOCK_ANIMATED;}
    @Override @Nullable public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new StarryPedestalEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return level.isClientSide?null:createTickerHelper(type,ReefBlockEntities.STARRY_PEDESTAL.get(),StarryPedestalEntity::serverTick);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level level,BlockPos pos,
            Player player,InteractionHand hand,BlockHitResult hit){
        if(!(level.getBlockEntity(pos) instanceof StarryPedestalEntity pedestal))return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if(pedestal.isHomecomingCharging())return ItemInteractionResult.SUCCESS;
        // An occupied pedestal always gives its stored stack back first, even when
        // the player is holding a different item. Never replace/overwrite it.
        if(!pedestal.held().isEmpty()) {
            if(level.isClientSide) pedestal.clearClientPreview();
            if(!level.isClientSide) {
                ItemStack removed=pedestal.extract();
                if(!removed.isEmpty() && !player.getInventory().add(removed))player.drop(removed,false);
            }
            return ItemInteractionResult.SUCCESS;
        }
        if(stack.isEmpty())return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if(level.isClientSide)return ItemInteractionResult.SUCCESS;
        if(pedestal.insert(stack)&&!player.getAbilities().instabuild)stack.shrink(1);
        return ItemInteractionResult.SUCCESS;
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(level.isClientSide) {
            if (level.getBlockEntity(pos) instanceof StarryPedestalEntity preview) preview.clearClientPreview();
            return InteractionResult.SUCCESS;
        }
        if(level.getBlockEntity(pos) instanceof StarryPedestalEntity pedestal){
            if(pedestal.isHomecomingCharging())return InteractionResult.CONSUME;
            ItemStack result=pedestal.extract();
            if(!result.isEmpty() && !player.getInventory().add(result))player.drop(result,false);
        }
        return InteractionResult.CONSUME;
    }
    @Override protected void onRemove(BlockState old,Level level,BlockPos pos,BlockState next,boolean moving){
        if(!old.is(next.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof StarryPedestalEntity pedestal){
            ItemStack item=pedestal.abortHomecoming();
            if(!item.isEmpty())Containers.dropItemStack(level,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,item);
        }
        super.onRemove(old,level,pos,next,moving);
    }
}
