package com.devaxo.templeoftheaxolotl.reef;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.Nullable;

/** The horizontal facing is the reserved Abyssal Chest connection side. */
public final class OowooConduitBlock extends BaseEntityBlock {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    // Separate from power: overload must never re-enable seat collision.
    public static final BooleanProperty DOCKED = BooleanProperty.create("docked");
    private static final net.minecraft.world.phys.shapes.VoxelShape DOCKED_SEAT =
            net.minecraft.world.phys.shapes.Shapes.or(
                net.minecraft.world.level.block.Block.box(0,0,0,16,3,16),
                net.minecraft.world.level.block.Block.box(0,3,0,3,16,3),
                net.minecraft.world.level.block.Block.box(13,3,0,16,16,3),
                net.minecraft.world.level.block.Block.box(0,3,13,3,16,16),
                net.minecraft.world.level.block.Block.box(13,3,13,16,16,16));
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final MapCodec<OowooConduitBlock> CODEC = simpleCodec(OowooConduitBlock::new);
    public OowooConduitBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ACTIVE, false).setValue(DOCKED,false));
    }
    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) { builder.add(FACING, ACTIVE,DOCKED); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
    @Override protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.BlockHitResult hit) {
        if (!level.isClientSide && player instanceof net.minecraft.server.level.ServerPlayer owner
                && level.getBlockEntity(pos) instanceof OowooConduitBlockEntity conduit) {
            owner.openMenu(new net.minecraft.world.SimpleMenuProvider(
                    (id, inventory, p) -> new OowooConduitMenu(id, inventory, conduit, owner),
                    net.minecraft.network.chat.Component.literal("OowoO Conduit | Noodle Frequency")));
        }
        return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(BlockState state,
            net.minecraft.world.level.BlockGetter level,BlockPos pos,
            net.minecraft.world.phys.shapes.CollisionContext context) {
        // No top collision plate: visitors do not stand on the seated Noodle.
        // The raised corner supports enclose a hollow display space.
        return state.getValue(DOCKED) ? DOCKED_SEAT :
                net.minecraft.world.level.block.Block.box(0,0,0,16,16,16);
    }
    @Override @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ReefBlockEntities.CONDUIT.get(), OowooConduitBlockEntity::serverTick);
    }
    @Override @Nullable public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new OowooConduitBlockEntity(pos, state); }
}
