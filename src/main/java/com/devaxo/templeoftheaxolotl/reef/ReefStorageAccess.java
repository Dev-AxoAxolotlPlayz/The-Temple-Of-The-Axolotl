package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.repository.RepositoryItemGroups;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Server-side gateway for local Conduit storage operations. */
public final class ReefStorageAccess {
    private ReefStorageAccess() {}

    private static UUID verifiedFrequency(ServerPlayer player, OowooConduitBlockEntity conduit) {
        if (player == null || conduit == null || !conduit.isPowered()) return null;
        if (!(conduit.getLevel() instanceof ServerLevel level) || level.getServer() != player.getServer()) return null;
        if (!level.getChunkSource().hasChunk(conduit.getBlockPos().getX() >> 4, conduit.getBlockPos().getZ() >> 4)) return null;
        UUID frequency = conduit.activeFrequencyId();
        if (frequency == null || !player.getUUID().equals(conduit.activeOwnerId())) return null;
        return ReefFrequencyRegistry.get(level).canAccess(frequency, player.getUUID()) ? frequency : null;
    }

    public static List<RepositoryItemGroups.Variant> view(ServerPlayer player, OowooConduitBlockEntity conduit) {
        UUID id = verifiedFrequency(player, conduit);
        return id == null ? List.of() : ReefFrequencyStorage.get((ServerLevel) conduit.getLevel()).snapshot(id);
    }

    /** Returns accepted quantity. The caller must remove exactly that amount from the source. */
    public static int deposit(ServerPlayer player, OowooConduitBlockEntity conduit, ItemStack offered) {
        UUID id = verifiedFrequency(player, conduit);
        if (id == null || offered == null || offered.isEmpty()) return 0;
        return depositBulk(player, conduit, offered.copyWithCount(1), offered.getCount());
    }

    public static int depositBulk(ServerPlayer player, OowooConduitBlockEntity conduit, ItemStack sample, int amount) {
        UUID checked = verifiedFrequency(player, conduit);
        if (checked == null || sample == null || sample.isEmpty() || amount <= 0) return 0;
        ReefFrequencyStorage storage = ReefFrequencyStorage.get((ServerLevel) conduit.getLevel());
        return storage.insertValidatedBulk(checked, sample.copyWithCount(1), amount);
    }

    public static ItemStack withdraw(ServerPlayer player, OowooConduitBlockEntity conduit,
                                     ItemStack exactSample, int requested) {
        UUID id = verifiedFrequency(player, conduit);
        return id == null ? ItemStack.EMPTY : ReefFrequencyStorage.get((ServerLevel) conduit.getLevel()).extract(id, exactSample, requested);
    }
}
