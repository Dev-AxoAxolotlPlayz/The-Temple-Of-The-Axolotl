package com.devaxo.templeoftheaxolotl.repository;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Shared grouping rules for Celestial Repository and Reef.IO.
 * Grouping never modifies item components or coalesces unlike variants.
 * Storage and GUI code must use this same rule to avoid client/server disagreement.
 */
public final class RepositoryItemGroups {
    private RepositoryItemGroups() {}

    /** A display group is based on registry identity and exact stored display name. */
    public record Key(String registryId, String displayName) {}

    public static Key key(ItemStack stack) {
        return new Key(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),
                stack.getHoverName().getString());
    }

    public static boolean sameGroup(ItemStack a, ItemStack b) {
        return !a.isEmpty() && !b.isEmpty() && Objects.equals(key(a), key(b));
    }

    /** Only native unstackables receive shared bundle-style group capacity. */
    public static boolean bundleEligible(ItemStack stack) {
        return !stack.isEmpty() && stack.getMaxStackSize() == 1;
    }

    public static int groupCapacity(ItemStack stack, int multiplier) {
        if (stack.isEmpty() || multiplier <= 0) return 0;
        return stack.getMaxStackSize() * multiplier;
    }

    /** Immutable snapshot of one physical storage slot and its distinct variants. */
    public record Variant(ItemStack sample, int quantity) {}
    public record Group(Key key, List<Variant> variants, int used, int capacity) {
        public int remaining() { return Math.max(0, capacity - used); }
    }

    /**
     * Packs legacy variant entries into slots without changing any stored ItemStack.
     * Stackable variants retain their own separate physical slots; only native
     * unstackables with the same key share a bundle-style slot.
     * Multiple slots are created when the group's shared capacity is exceeded.
     */
    public static List<Group> pack(List<Variant> source, int multiplier) {
        List<MutableGroup> packed = new ArrayList<>();
        for (Variant entry : source) {
            if (entry.sample() == null || entry.sample().isEmpty() || entry.quantity() <= 0) continue;
            ItemStack sample = entry.sample().copy();
            sample.setCount(1);
            int remaining = entry.quantity();
            int capacity = groupCapacity(sample, multiplier);
            boolean bundle = bundleEligible(sample);
            while (remaining > 0) {
                MutableGroup target = null;
                for (MutableGroup candidate : packed) {
                    if (candidate.used >= candidate.capacity || !candidate.key.equals(key(sample))) continue;
                    if (bundle && candidate.bundle) { target = candidate; break; }
                    if (!bundle && !candidate.bundle && candidate.variants.size() == 1 &&
                            ItemStack.isSameItemSameComponents(candidate.variants.get(0).sample(), sample)) {
                        target = candidate; break;
                    }
                }
                if (target == null) {
                    target = new MutableGroup(key(sample), capacity, bundle);
                    packed.add(target);
                }
                int amount = Math.min(remaining, target.capacity - target.used);
                boolean merged = false;
                for (int i = 0; i < target.variants.size(); i++) {
                    Variant old = target.variants.get(i);
                    if (ItemStack.isSameItemSameComponents(old.sample(), sample)) {
                        target.variants.set(i, new Variant(old.sample(), old.quantity() + amount));
                        merged = true;
                        break;
                    }
                }
                if (!merged) target.variants.add(new Variant(sample.copy(), amount));
                target.used += amount;
                remaining -= amount;
            }
        }
        List<Group> result = new ArrayList<>(packed.size());
        for (MutableGroup group : packed)
            result.add(new Group(group.key, List.copyOf(group.variants), group.used, group.capacity));
        return List.copyOf(result);
    }

    private static final class MutableGroup {
        final Key key;
        final int capacity;
        final boolean bundle;
        int used;
        final List<Variant> variants = new ArrayList<>();
        MutableGroup(Key key, int capacity, boolean bundle) {
            this.key = key;
            this.capacity = capacity;
            this.bundle = bundle;
        }
    }
}
