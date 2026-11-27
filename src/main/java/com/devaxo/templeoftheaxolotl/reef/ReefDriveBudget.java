package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.repository.RepositoryItemGroups;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Capacity validator for a heterogeneous set of installed fish drives.
 * Never trusts a client-provided slot count or multiplier.
 */
public final class ReefDriveBudget {
    private ReefDriveBudget() {}

    /** Each exact item/component variant occupies one type. Byte cost scales with
     * the native stack limit: 64-stack=1, 16-stack=4, unstackable=64. */
    public static long bytesPerItem(ItemStack sample) {
        return Math.max(1L, (64L + Math.max(1, sample.getMaxStackSize()) - 1L) /
                Math.max(1, sample.getMaxStackSize()));
    }

    public static boolean fits(List<RepositoryItemGroups.Variant> variants, List<ReefDriveTier> drives) {
        if (variants == null || drives == null) return false;
        List<RepositoryItemGroups.Variant> pending = new ArrayList<>();
        for (var v : variants) if (v != null && v.sample() != null && !v.sample().isEmpty() && v.quantity() > 0) {
            boolean merged = false;
            for (int i = 0; i < pending.size(); i++) {
                var old = pending.get(i);
                if (ItemStack.isSameItemSameComponents(old.sample(), v.sample())) {
                    long sum = (long)old.quantity() + v.quantity();
                    if (sum > Integer.MAX_VALUE) return false;
                    pending.set(i, new RepositoryItemGroups.Variant(old.sample(), (int)sum));
                    merged = true; break;
                }
            }
            if (!merged) pending.add(new RepositoryItemGroups.Variant(v.sample(), v.quantity()));
        }
        if (pending.isEmpty()) return true;
        List<ReefDriveTier> sorted = new ArrayList<>(drives);
        sorted.sort(Comparator.comparingLong(ReefDriveTier::byteCapacity).reversed());
        // Existing frequencies are represented as pooled capacity; each variant
        // consumes one unique-type allocation and its complete byte quantity.
        long bytes = 0;
        for (var v : pending) {
            long cost = bytesPerItem(v.sample()) * v.quantity();
            if (Long.MAX_VALUE - bytes < cost) return false;
            bytes += cost;
        }
        long totalBytes = 0;
        long totalTypes = 0;
        for (var tier : sorted) {
            totalBytes += tier.byteCapacity();
            totalTypes += tier.uniqueTypes();
        }
        return bytes <= totalBytes && pending.size() <= totalTypes;
    }
}
