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
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING=net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
    public CelestialGrindstoneBlock(Properties properties){super(properties);registerDefaultState(stateDefinition.any().setValue(FACING,net.minecraft.core.Direction.UP));}
    @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block,BlockState> b){b.add(FACING);}
    @Override public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getClickedFace());}
    @Override public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState s,net.minecraft.world.level.BlockGetter l,BlockPos p,net.minecraft.world.phys.shapes.CollisionContext c){var base=s.getValue(FACING).getOpposite();return net.minecraft.world.phys.shapes.Shapes.or(com.devaxo.templeoftheaxolotl.workstation.SixFaceShapes.oriented(base,0,16,0,3),com.devaxo.templeoftheaxolotl.workstation.SixFaceShapes.oriented(base,2.5,13.5,3,16));}
    @Override public net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(BlockState s,net.minecraft.world.level.BlockGetter l,BlockPos p,net.minecraft.world.phys.shapes.CollisionContext c){return getShape(s,l,p,c);}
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
