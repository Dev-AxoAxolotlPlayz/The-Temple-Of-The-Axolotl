package com.devaxo.templeoftheaxolotl.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Reusable test seed. New placement starts building; empty-hand right-click retries/shows status. */
public final class CelestialPalaceSeedTwoBlock extends Block {
    public CelestialPalaceSeedTwoBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (oldState.is(this) || movedByPiston || !(level instanceof ServerLevel serverLevel)) return;
        // Placement has no Player parameter. Use the nearby placer for in-game status when available.
        Player nearby = serverLevel.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5,
                pos.getZ() + 0.5, 8.0, false);
        ServerPlayer requester = nearby instanceof ServerPlayer sp ? sp : null;
        CelestialPalaceTwoBuilder.begin(serverLevel, pos, requester);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            if (player.isShiftKeyDown()) {
                CelestialPalaceTwoBuilder.cancel(serverLevel, pos, serverPlayer);
            } else {
                CelestialPalaceTwoBuilder.begin(serverLevel, pos, serverPlayer);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
