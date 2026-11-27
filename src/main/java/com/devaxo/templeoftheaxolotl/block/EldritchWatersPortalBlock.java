package com.devaxo.templeoftheaxolotl.block;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import java.util.Set;

/** Server-side entry and return for the Eldritch Waters encounter. */
public final class EldritchWatersPortalBlock extends Block {
    public static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "eldritch_waters"));
    private static final String RETURN_DIM = "TotaEldritchReturnDimension";
    private static final String RETURN_X = "TotaEldritchReturnX";
    private static final String RETURN_Y = "TotaEldritchReturnY";
    private static final String RETURN_Z = "TotaEldritchReturnZ";
    private static final BlockPos ARRIVAL = new BlockPos(0, 12, 0);

    public EldritchWatersPortalBlock(BlockBehaviour.Properties properties) { super(properties); }

    /** Only the music-powered Watergate is a valid entrance. The legacy portal block is inert. */
    public void activate(Level level, Player player) {
        if (level.isClientSide || !(player instanceof ServerPlayer sp) || level.dimension().equals(DIMENSION)) return;
        ServerLevel destination = sp.server.getLevel(DIMENSION);
        if (destination == null) {
            sp.displayClientMessage(Component.literal("Eldritch Waters dimension is unavailable."), true);
            return;
        }
        if (com.devaxo.templeoftheaxolotl.world.EldritchWipe.pending(sp.server)) {
            sp.displayClientMessage(Component.literal("Eldritch Waters wipe pending; restart the world."), true);
            return;
        }
        var encounter = com.devaxo.templeoftheaxolotl.world.EldritchEncounter.get(destination);
        if (encounter.closing()) {
            sp.displayClientMessage(Component.literal("Eldritch Waters is sealing. The next encounter cannot begin yet."), true);
            return;
        }
        // Compatibility cleanup for older arena saves. Never create a return portal again.
        destination.getChunk(0, 0);
        BlockPos oldReturn = ARRIVAL.below(2);
        if (destination.getBlockState(oldReturn).is(com.devaxo.templeoftheaxolotl.registry.ModBlocks.ELDRITCH_WATERS_PORTAL.get())) {
            var neighborFluid = destination.getFluidState(oldReturn.relative(net.minecraft.core.Direction.NORTH));
            destination.setBlock(oldReturn, neighborFluid.isEmpty()
                    ? Blocks.AIR.defaultBlockState() : neighborFluid.createLegacyBlock(), 3);
        }
        if (!sp.teleportTo(destination, ARRIVAL.getX()+.5, ARRIVAL.getY()+.5, ARRIVAL.getZ()+.5,
                Set.of(), sp.getYRot(), sp.getXRot())) return;
        com.devaxo.templeoftheaxolotl.world.EldritchEncounter.ensure(destination);
        sp.displayClientMessage(Component.literal("Eldritch Waters: defeat the summoned waves to expose each shield."), false);
    }

    // No clickable return portal: victory initiates automatic spawn-based extraction.
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hit) {
        return InteractionResult.PASS;
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level,
            BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
}
