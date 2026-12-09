package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.repository.RepositoryItemGroups;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Compatibility API over the real, item-persistent Reef Drives. No Noodle-owned inventory. */
public final class ReefFrequencyStorage {
    private final ServerLevel serverLevel;
    private ReefFrequencyStorage(ServerLevel level) { serverLevel = level; }
    public static ReefFrequencyStorage get(ServerLevel level) { return new ReefFrequencyStorage(level); }
    public long revision() { return ReefDriveStorage.revision(); }

    private record Location(CoralReefBlockEntity reef, int slot, UUID owner, ServerLevel level) {}
    private List<Location> locations(UUID noodleId) {
        if (noodleId == null) return List.of();
        var registry = ReefFrequencyRegistry.get(serverLevel);
        var anchor = registry.anchor(noodleId);
        if (anchor == null) return List.of();
        ServerLevel level = serverLevel.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, anchor.dimension()));
        if (level == null || !level.getChunkSource().hasChunk(anchor.pos().getX() >> 4, anchor.pos().getZ() >> 4)
                || !(level.getBlockEntity(anchor.pos()) instanceof OowooConduitBlockEntity conduit)
                || !conduit.isPowered() || !noodleId.equals(conduit.activeFrequencyId())) return List.of();
        UUID owner = conduit.activeOwnerId();
        if (owner == null || !registry.canAccess(noodleId, owner)) return List.of();
        List<Location> result = new ArrayList<>();
        for (var pos : conduit.network().reefs()) {
            if (!level.getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) continue;
            if (level.getBlockEntity(pos) instanceof CoralReefBlockEntity reef) {
                for (int slot = 0; slot < CoralReefBlockEntity.SOCKETS; slot++) {
                    ItemStack drive = reef.getDrive(slot);
                    if (ReefDriveTier.of(drive) != null && ReefDriveStorage.canAccess(drive, owner))
                        result.add(new Location(reef, slot, owner, level));
                }
            }
        }
        return result;
    }
    public List<RepositoryItemGroups.Variant> snapshot(UUID noodleId) {
        List<RepositoryItemGroups.Variant> all = new ArrayList<>();
        for (Location location : locations(noodleId)) {
            all.addAll(ReefDriveStorage.contents(location.reef().getDrive(location.slot()), location.level().registryAccess()));
        }
        return List.copyOf(all);
    }
    /** Safe distribution over physical drive budgets, with first-deposit permanent owner binding. */
    public int insertValidatedBulk(UUID noodleId, ItemStack sample, int quantity) {
        return insertValidatedBulk(noodleId, sample, quantity, false);
    }
    public int simulateInsert(UUID noodleId, ItemStack sample, int quantity) {
        return insertValidatedBulk(noodleId, sample, quantity, true);
    }
    private int insertValidatedBulk(UUID noodleId, ItemStack sample, int quantity, boolean simulate) {
        if (sample == null || sample.isEmpty() || quantity <= 0 || !ReefDriveStorage.storageEligible(sample)) return 0;
        int remaining = quantity;
        for (Location location : locations(noodleId)) {
            if (remaining <= 0) break;
            ItemStack drive = location.reef().getDrive(location.slot());
            ReefDriveTier tier = ReefDriveTier.of(drive);
            if (tier == null) continue;
            var contents = ReefDriveStorage.contents(drive, location.level().registryAccess());
            int lo = 0, hi = remaining;
            while (lo < hi) {
                int mid = lo + (hi - lo + 1) / 2;
                List<RepositoryItemGroups.Variant> candidate = new ArrayList<>(contents);
                candidate.add(new RepositoryItemGroups.Variant(sample.copyWithCount(1), mid));
                if (ReefDriveBudget.fits(candidate, List.of(tier))) lo = mid;
                else hi = mid - 1;
            }
            if (lo == 0) continue;
            boolean merged = false;
            for (int i=0; i<contents.size(); i++) {
                var prev=contents.get(i);
                if (ItemStack.isSameItemSameComponents(prev.sample(), sample)) {
                    if ((long) prev.quantity()+lo > Integer.MAX_VALUE) { lo=0; break; }
                    contents.set(i,new RepositoryItemGroups.Variant(prev.sample(),prev.quantity()+lo));
                    merged=true; break;
                }
            }
            if (lo <= 0) continue;
            if (!merged) contents.add(new RepositoryItemGroups.Variant(sample.copyWithCount(1), lo));
            if (simulate) { remaining -= lo; continue; }
            ReefDriveStorage.rewrite(drive,location.owner(), contents,location.level().registryAccess());
            if (location.reef().storeDriveData(location.slot(), drive)) remaining -= lo;
        }
        return quantity - remaining;
    }
    public int insertValidated(UUID noodleId, ItemStack stack) {
        return stack == null || stack.isEmpty() ? 0 : insertValidatedBulk(noodleId, stack.copyWithCount(1), stack.getCount());
    }
    public int insert(UUID noodleId, ItemStack stack, int ignoredSlots, int ignoredMultiplier) {
        return insertValidated(noodleId, stack);
    }
    /** Revert a speculative deposit without giving items to a player.
     * Used only when the source inventory failed to commit its matching removal. */
    public int undoDeposit(UUID noodleId, ItemStack sample, int quantity) {
        if (sample == null || sample.isEmpty() || quantity <= 0) return 0;
        int remaining = quantity;
        for (Location location : locations(noodleId)) {
            if (remaining <= 0) break;
            ItemStack drive = location.reef().getDrive(location.slot());
            var contents = ReefDriveStorage.contents(drive, location.level().registryAccess());
            for (int i = 0; i < contents.size() && remaining > 0; i++) {
                var current = contents.get(i);
                if (!ItemStack.isSameItemSameComponents(current.sample(), sample)) continue;
                int removing = Math.min(remaining, current.quantity());
                if (removing == current.quantity()) contents.remove(i);
                else contents.set(i, new RepositoryItemGroups.Variant(current.sample(), current.quantity() - removing));
                ReefDriveStorage.rewrite(drive, location.owner(), contents, location.level().registryAccess());
                if (location.reef().storeDriveData(location.slot(), drive)) remaining -= removing;
                break;
            }
        }
        return quantity - remaining;
    }
    public int rollbackBulk(UUID noodleId, ItemStack sample, int quantity) {
        return insertValidatedBulk(noodleId, sample, quantity);
    }
    public ItemStack extract(UUID noodleId, ItemStack sample, int wanted) {
        if (sample == null || sample.isEmpty() || wanted < 1) return ItemStack.EMPTY;
        for (Location location : locations(noodleId)) {
            ItemStack drive=location.reef().getDrive(location.slot());
            var contents=ReefDriveStorage.contents(drive, location.level().registryAccess());
            for (int i=0; i<contents.size(); i++) {
                var v=contents.get(i);
                if (!ItemStack.isSameItemSameComponents(v.sample(),sample)) continue;
                int count=Math.min(Math.min(wanted, v.quantity()), sample.getMaxStackSize());
                if (count <= 0) continue;
                if (count==v.quantity()) contents.remove(i);
                else contents.set(i,new RepositoryItemGroups.Variant(v.sample(),v.quantity()-count));
                ReefDriveStorage.rewrite(drive,location.owner(),contents,location.level().registryAccess());
                if (location.reef().storeDriveData(location.slot(),drive)) return v.sample().copyWithCount(count);
                return ItemStack.EMPTY;
            }
        }
        return ItemStack.EMPTY;
    }
    public int occupiedSlots(UUID noodleId, int ignoredMultiplier) { return snapshot(noodleId).size(); }
}
