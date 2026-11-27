package com.devaxo.templeoftheaxolotl.reef;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Celestial workstation; 3 working slots, 9 saved filter specimens, stored XP. */
public final class CelestialGrindstoneBlock extends BaseEntityBlock {
    public static final MapCodec<CelestialGrindstoneBlock> CODEC=simpleCodec(CelestialGrindstoneBlock::new);
    public CelestialGrindstoneBlock(Properties properties){super(properties);}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override public RenderShape getRenderShape(BlockState state){return RenderShape.ENTITYBLOCK_ANIMATED;}
    @Override public @Nullable BlockEntity newBlockEntity(BlockPos pos,BlockState state){
        return new CelestialGrindstoneEntity(pos,state);
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return level.isClientSide ? null : createTickerHelper(type,ReefBlockEntities.CELESTIAL_GRINDSTONE.get(),
                (l,p,s,e)->e.process());
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,BlockHitResult hit){
        if(player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof CelestialGrindstoneEntity grind){
            sp.openMenu(new MenuProvider(){
                @Override public Component getDisplayName(){return Component.literal("Celestial Grindstone");}
                @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player owner){
                    return new CelestialGrindstoneMenu(id,inv,grind);
                }
            }, buf->buf.writeBlockPos(pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moving){
        if(!state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof CelestialGrindstoneEntity machine){
            net.minecraft.world.Containers.dropContents(level,pos,machine.items);
            if(level instanceof net.minecraft.server.level.ServerLevel server && machine.storedExperience()>0)
                net.minecraft.world.entity.ExperienceOrb.award(server,net.minecraft.world.phys.Vec3.atCenterOf(pos),machine.storedExperience());
        }
        super.onRemove(state,level,pos,next,moving);
    }
}
