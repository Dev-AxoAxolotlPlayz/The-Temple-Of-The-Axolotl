package com.devaxo.templeoftheaxolotl.reef;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class CoralReefBlock extends BaseEntityBlock {
    public static final MapCodec<CoralReefBlock> CODEC = simpleCodec(CoralReefBlock::new);
    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    public CoralReefBlock(Properties properties) { super(properties); }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.ENTITYBLOCK_ANIMATED; }
    @Override @Nullable public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new CoralReefBlockEntity(pos, state); }
    @Override protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, net.minecraft.world.level.Level level,
            BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.BlockHitResult hit) {
        if (level.isClientSide) return net.minecraft.world.InteractionResult.SUCCESS;
        if (!(player instanceof net.minecraft.server.level.ServerPlayer server) ||
                !(level.getBlockEntity(pos) instanceof CoralReefBlockEntity reef)) return net.minecraft.world.InteractionResult.FAIL;
        server.openMenu(new net.minecraft.world.SimpleMenuProvider(
                (id, inv, who) -> new ReefDriveMenu(id, inv, reef),
                net.minecraft.network.chat.Component.literal("Reef.IO")), buf -> buf.writeBlockPos(pos));
        return net.minecraft.world.InteractionResult.CONSUME;
    }

    @Override protected float getDestroyProgress(BlockState state, net.minecraft.world.entity.player.Player player,
            net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof CoralReefBlockEntity reef
                && reef.hasForeignDrives(player.getUUID())) return 0.0F;
        return super.getDestroyProgress(state, player, level, pos);
    }
    @Override protected void onRemove(BlockState state, net.minecraft.world.level.Level level, BlockPos pos,
            BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof CoralReefBlockEntity reef) reef.dropInstalledDrives();
        super.onRemove(state, level, pos, newState, moving);
    }
}
