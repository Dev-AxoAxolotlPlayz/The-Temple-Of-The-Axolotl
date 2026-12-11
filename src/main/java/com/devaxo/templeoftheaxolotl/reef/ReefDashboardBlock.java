package com.devaxo.templeoftheaxolotl.reef;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Initial physical bridge block. Terminal UI will use this validated endpoint discovery. */
public final class ReefDashboardBlock extends Block {
    public static final MapCodec<ReefDashboardBlock> CODEC = simpleCodec(ReefDashboardBlock::new);
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public ReefDashboardBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ACTIVE, false).setValue(FACING, Direction.NORTH));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE, FACING);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
    @Override protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState s,net.minecraft.world.level.BlockGetter l,BlockPos p,net.minecraft.world.phys.shapes.CollisionContext c){
        var base=net.minecraft.world.phys.shapes.Shapes.or(Block.box(1,0,1,15,2,15),Block.box(5,2,5,11,7,11),Block.box(2,7,2,14,9,14));
        var head=switch(s.getValue(FACING)){case NORTH->Block.box(2,9,9,14,16,15);case SOUTH->Block.box(2,9,1,14,16,7);case EAST->Block.box(1,9,2,7,16,14);default->Block.box(9,9,2,15,16,14);};
        return net.minecraft.world.phys.shapes.Shapes.or(base,head);
    }
    @Override protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        super.onPlace(state, level, pos, old, moved);
        if (!level.isClientSide) level.scheduleTick(pos, this, 1);
    }
    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean active = ReefDashboardNetwork.hasPoweredConnection(level, pos);
        if (state.getValue(ACTIVE) != active) level.setBlock(pos, state.setValue(ACTIVE, active), 3);
        level.scheduleTick(pos, this, 10);
    }
    @Override protected MapCodec<? extends Block> codec() { return CODEC; }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer owner) {
            owner.openMenu(new net.minecraft.world.SimpleMenuProvider(
                    (id, inventory, p) -> new ReefDashboardMenu(id, inventory, pos),
                    Component.literal("Reef.IO | Crafting Dashboard")), buf -> buf.writeBlockPos(pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
