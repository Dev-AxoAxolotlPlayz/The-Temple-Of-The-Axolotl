package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.repository.RepositoryItemGroups;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Actual storage belongs to the physical fish-drive ItemStack, never the Noodle/frequency. */
public final class ReefDriveStorage {
    private ReefDriveStorage() {}
    private static final String ROOT = "TotaReefDrive";
    private static long serverRevision;
    public static long revision() { return serverRevision; }
    static void notifySocketsChanged() { serverRevision++; }

    private static CompoundTag getRoot(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompound(ROOT);
    }
    public static boolean storageEligible(ItemStack stack){return ReefDriveTier.of(stack)==null||getRoot(stack).getList("Items",Tag.TAG_COMPOUND).isEmpty();}
    public static UUID owner(ItemStack drive) {
        CompoundTag data = getRoot(drive);
        return data.hasUUID("Owner") ? data.getUUID("Owner") : null;
    }
    public static boolean canAccess(ItemStack drive, UUID player) {
        UUID bound = owner(drive);
        return player != null && (bound == null || bound.equals(player));
    }
    public static List<RepositoryItemGroups.Variant> contents(ItemStack drive, HolderLookup.Provider lookup) {
        List<RepositoryItemGroups.Variant> contents = new ArrayList<>();
        if (drive == null || drive.isEmpty() || ReefDriveTier.of(drive) == null) return contents;
        ListTag entries = getRoot(drive).getList("Items", Tag.TAG_COMPOUND);
        for (int index = 0; index < entries.size(); index++) {
            CompoundTag entry = entries.getCompound(index);
            ItemStack sample = ItemStack.parseOptional(lookup, entry.getCompound("Stack"));
            int quantity = entry.getInt("Quantity");
            if (sample.isEmpty() || quantity < 1) continue;
            contents.add(new RepositoryItemGroups.Variant(sample.copyWithCount(1), quantity));
        }
        return contents;
    }
    public static long bytesUsed(ItemStack drive, HolderLookup.Provider lookup) {
        long bytes = 0;
        for (var variant : contents(drive, lookup)) bytes += ReefDriveBudget.bytesPerItem(variant.sample()) * (long)variant.quantity();
        return bytes;
    }
    public static int uniqueUsed(ItemStack drive, HolderLookup.Provider lookup) {
        return contents(drive, lookup).size();
    }
    public static boolean populated(ItemStack drive, HolderLookup.Provider lookup) {
        return !contents(drive, lookup).isEmpty();
    }
    /** Only a verified server transaction may bind or rewrite the drive. */
    static void rewrite(ItemStack drive, UUID owner, List<RepositoryItemGroups.Variant> entries,
                        HolderLookup.Provider lookup) {
        if (ReefDriveTier.of(drive) == null || owner == null) return;
        CompoundTag custom = drive.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        CompoundTag data = custom.getCompound(ROOT);
        UUID existing = data.hasUUID("Owner") ? data.getUUID("Owner") : null;
        if (existing != null && !existing.equals(owner)) return;
        data.putUUID("Owner", owner);
        data.putInt("Version", 2);
        ListTag items = new ListTag();
        for (var variant : entries) {
            if (variant.sample().isEmpty() || variant.quantity() <= 0) continue;
            CompoundTag entry = new CompoundTag();
            entry.put("Stack", variant.sample().copyWithCount(1).save(lookup));
            entry.putInt("Quantity", variant.quantity());
            items.add(entry);
        }
        data.put("Items", items);
        custom.put(ROOT, data);
        drive.set(DataComponents.CUSTOM_DATA, CustomData.of(custom));
        serverRevision++;
    }
    public static int status(ItemStack drive, HolderLookup.Provider lookup, UUID viewer) {
        ReefDriveTier tier = ReefDriveTier.of(drive);
        if (tier == null) return 0; // empty socket
        if (!canAccess(drive, viewer)) return 4; // locked by another player
        long used = bytesUsed(drive, lookup);
        if (used >= tier.byteCapacity()) return 3; // full bytes
        if (uniqueUsed(drive, lookup) >= tier.uniqueTypes()) return 2; // full types, bytes left
        return 1; // installed and room remains
    }
    /** Owner may unbind only after withdrawing every saved variant. */
    public static boolean unbindEmpty(ItemStack drive, UUID actor, HolderLookup.Provider lookup) {
        if (!actor.equals(owner(drive)) || populated(drive, lookup)) return false;
        CompoundTag custom = drive.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        custom.remove(ROOT);
        drive.set(DataComponents.CUSTOM_DATA, CustomData.of(custom));
        serverRevision++;
        return true;
    }
}
