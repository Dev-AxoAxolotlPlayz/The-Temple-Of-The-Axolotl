package com.devaxo.templeoftheaxolotl.block;

import com.devaxo.templeoftheaxolotl.repository.CelestialRepository;
import com.devaxo.templeoftheaxolotl.repository.RepositoryItemGroups;
import com.devaxo.templeoftheaxolotl.reef.OowooConduitBlockEntity;
import com.devaxo.templeoftheaxolotl.reef.ReefStorageAccess;
import com.devaxo.templeoftheaxolotl.reef.ReefFrequencyStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.UUID;

/** A player-owned Repository bridge. The mode controls automatic, real item transfer. */
public final class AbyssalChestEntity extends BlockEntity {
    public static final int OFF = 0;
    public static final int INPUT = 1;   // Celestial Repository -> attached Reef.IO drives
    public static final int OUTPUT = 2;  // attached Reef.IO drives -> Celestial Repository
    private static final int WORK_PER_PASS = 8;

    private UUID owner;
    private int ioMode = OFF;

    public AbyssalChestEntity(BlockPos pos, BlockState state) {
        super(AbyssalChestEntities.CHEST.get(), pos, state);
    }

    public UUID owner() { return owner; }
    public void setOwner(UUID id) { owner = id; setChanged(); }
    public int ioMode() { return ioMode; }
    public String modeName() { return switch (ioMode) { case INPUT -> "INPUT"; case OUTPUT -> "OUTPUT"; default -> "OFF"; }; }

    public void setIoMode(int mode) {
        if (mode < OFF || mode > OUTPUT) return;
        if (ioMode == mode) return;
        ioMode = mode;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }
    public void cycleIoMode() { setIoMode((ioMode + 1) % 3); }

    /** Compatibility for any callers still expecting the original two-state API. */
    public boolean depositToReef() { return ioMode == INPUT; }
    public void toggleDepositToReef() { cycleIoMode(); }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (owner != null) tag.putUUID("RepositoryOwner", owner);
        tag.putInt("ReefIOMode", ioMode);
        // Kept for compatibility with older builds: true represented INPUT.
        tag.putBoolean("DepositToReef", ioMode == INPUT);
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        owner = tag.hasUUID("RepositoryOwner") ? tag.getUUID("RepositoryOwner") : null;
        ioMode = tag.contains("ReefIOMode", Tag.TAG_INT)
                ? Math.clamp(tag.getInt("ReefIOMode"), OFF, OUTPUT)
                : tag.getBoolean("DepositToReef") ? INPUT : OFF;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AbyssalChestEntity chest) {
        if (!(level instanceof ServerLevel server) || chest.ioMode == OFF || chest.owner == null
                || server.getGameTime() % 5L != 0L) return;
        ServerPlayer player = server.getServer().getPlayerList().getPlayer(chest.owner);
        if (player == null) return;
        OowooConduitBlockEntity conduit = com.devaxo.templeoftheaxolotl.reef.OowooAquariumNetwork.controllerFor(server,pos);
        if(conduit!=null && (!chest.owner.equals(conduit.activeOwnerId()) ||
                !conduit.network().workstations().contains(pos)))conduit=null;
        if (conduit == null) return;
        if (chest.ioMode == INPUT) inputToReef(player, conduit, server);
        else if (chest.ioMode == OUTPUT) outputToRepository(player, conduit);
    }

    private static void inputToReef(ServerPlayer player, OowooConduitBlockEntity conduit, ServerLevel server) {
        int processed = 0;
        // Reverse iteration protects live group indices while successful transfers remove variants.
        for (int page = CelestialRepository.pages(player) - 1; page >= 0 && processed < WORK_PER_PASS; page--) {
            var groups = CelestialRepository.readGroups(player, page);
            for (int group = groups.size() - 1; group >= 0 && processed < WORK_PER_PASS; group--) {
                var variants = groups.get(group).variants();
                for (int variant = variants.size() - 1; variant >= 0 && processed < WORK_PER_PASS; variant--) {
                    var v = variants.get(variant);
                    processed++;
                    if (v.quantity() <= 0) continue;
                    int moved = ReefStorageAccess.depositBulk(player, conduit, v.sample(), v.quantity());
                    if (moved <= 0) continue;
                    ItemStack removed = CelestialRepository.extractGroupVariant(player, page, group, variant, moved);
                    boolean matched = !removed.isEmpty() && ItemStack.isSameItemSameComponents(removed, v.sample());
                    int committed = matched ? removed.getCount() : 0;
                    if (committed != moved) {
                        int reversed = ReefFrequencyStorage.get(server).undoDeposit(
                                conduit.activeFrequencyId(), v.sample(), moved - committed);
                        // A rollback shortfall remains inside the drive. Never synthesize a
                        // second copy: the original Repository entry was not fully removed.
                        if (reversed < moved - committed)
                            org.slf4j.LoggerFactory.getLogger(AbyssalChestEntity.class)
                                    .warn("Reef.IO source rollback incomplete: {} items remain in network",
                                            moved - committed - reversed);
                        if (!matched && !removed.isEmpty()) {
                            int refunded = CelestialRepository.insertPage(player, page, removed);
                            if (refunded < removed.getCount()) returnItems(player,
                                    removed.copyWithCount(removed.getCount() - refunded));
                        }
                    }
                }
            }
        }
        if (processed > 0) CelestialRepository.consolidate(player);
    }

    private static void outputToRepository(ServerPlayer player, OowooConduitBlockEntity conduit) {
        int processed = 0;
        // This snapshot contains the *actual*, component-aware variants saved in the drives.
        // Recheck authorisation for every extraction; do not blindly modify a drive's NBT.
        for (RepositoryItemGroups.Variant variant : ReefStorageAccess.view(player, conduit)) {
            if (processed++ >= WORK_PER_PASS) break;
            ItemStack sample = variant.sample();
            if (sample.isEmpty() || variant.quantity() <= 0) continue;
            // Avoid round-trip writes when the Repository is already full.
            if (!hasRepositoryRoom(player, sample)) continue;
            int requested = Math.min(sample.getMaxStackSize(), variant.quantity());
            ItemStack extracted = ReefStorageAccess.withdraw(player, conduit, sample, requested);
            if (extracted.isEmpty()) continue;
            int remaining = extracted.getCount();
            for (int page = 0; page < CelestialRepository.pages(player) && remaining > 0; page++) {
                int accepted = CelestialRepository.insertPage(player, page, extracted.copyWithCount(remaining));
                remaining -= accepted;
            }
            if (remaining > 0) {
                int restored = ReefStorageAccess.depositBulk(player, conduit, extracted.copyWithCount(1), remaining);
                // Never discard output if a Reef/drive goes offline during a transfer.
                if (restored < remaining) returnItems(player, extracted.copyWithCount(remaining - restored));
            }
        }
        if (processed > 0) CelestialRepository.consolidate(player);
    }

    private static boolean hasRepositoryRoom(ServerPlayer player, ItemStack sample) {
        for (int p = 0; p < CelestialRepository.pages(player); p++) {
            var groups = CelestialRepository.readGroups(player, p);
            if (groups.size() > CelestialRepository.TYPES) continue;
            if (groups.size() < CelestialRepository.TYPES) return true;
            for (RepositoryItemGroups.Group group : groups) {
                if (RepositoryItemGroups.sameGroup(group.variants().get(0).sample(), sample)
                        && (RepositoryItemGroups.bundleEligible(sample)
                            || ItemStack.isSameItemSameComponents(group.variants().get(0).sample(), sample))
                        && group.used() < group.capacity()) return true;
            }
        }
        return false;
    }

    private static void returnItems(ServerPlayer owner, ItemStack stack) {
        if (stack.isEmpty()) return;
        owner.getInventory().add(stack);
        if (!stack.isEmpty()) owner.drop(stack, false);
    }
}
