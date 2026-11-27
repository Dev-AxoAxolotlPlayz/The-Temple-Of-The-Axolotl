package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.repository.RepositoryItemGroups;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Server-owned, paginated six-row inventory. The first 45 slots contain either
 * group summaries or exact variants; the bottom row contains navigation and
 * deposit actions. Every action rechecks frequency authorization and live power.
 * This inventory never contains the actual saved stacks, and its virtual icons
 * are never inserted back into storage.
 */
public final class ReefWirelessInventory extends SimpleContainer {
    private static final int PAGE_SIZE = 45;
    private final ServerPlayer owner;
    private final UUID frequency;
    private int page = 0;
    private RepositoryItemGroups.Key selectedKey;
    private int selectedOrdinal = -1;
    private long viewedRevision = Long.MIN_VALUE;
    private int viewedPage = -1;
    private int viewedOrdinal = -2;
    private List<RepositoryItemGroups.Group> groups = List.of();
    private List<ItemStack> visible = List.of();
    private final List<RepositoryItemGroups.Variant> selectedVariants = new ArrayList<>();

    public ReefWirelessInventory(ServerPlayer owner, UUID frequency) {
        super(54);
        this.owner = owner;
        this.frequency = frequency;
    }

    private static ItemStack icon(ItemStack original, String label) {
        ItemStack result = original.copyWithCount(1);
        result.set(DataComponents.ITEM_NAME, Component.literal(label));
        return result;
    }

    private static ItemStack button(net.minecraft.world.item.Item item, String label) {
        return icon(new ItemStack(item), label);
    }

    private void rebuild() {
        var storage = ReefFrequencyStorage.get(owner.serverLevel());
        long version = storage.revision();
        if (version == viewedRevision && viewedPage == page && viewedOrdinal == selectedOrdinal) return;
        viewedRevision = version;
        viewedPage = page;
        viewedOrdinal = selectedOrdinal;
        var conduit = ReefWirelessAccess.verified(owner, frequency);
        int multiplier = 1;
        if (conduit != null) {
            // Group presentation uses the greatest installed drive multiplier.
            // Real admission still uses heterogeneous per-drive capacity checks.
            for (ReefDriveTier tier : conduit.installedDriveTiers())
                multiplier = Math.max(multiplier, tier.multiplier());
        }
        groups = RepositoryItemGroups.pack(storage.snapshot(frequency), multiplier);
        selectedVariants.clear();
        if (selectedOrdinal >= 0) {
            if (selectedOrdinal >= groups.size() || !groups.get(selectedOrdinal).key().equals(selectedKey)) {
                selectedOrdinal = -1;
                selectedKey = null;
            } else {
                selectedVariants.addAll(groups.get(selectedOrdinal).variants());
            }
        }
        int size = selectedOrdinal >= 0 ? selectedVariants.size() : groups.size();
        int pages = Math.max(1, (size + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.min(page, pages - 1);
        List<ItemStack> refreshed = new ArrayList<>(54);
        for (int slot = 0; slot < 54; slot++) refreshed.add(ItemStack.EMPTY);
        for (int index = 0; index < PAGE_SIZE; index++) {
            int row = page * PAGE_SIZE + index;
            if (row >= size) break;
            if (selectedOrdinal >= 0) {
                var variant = selectedVariants.get(row);
                refreshed.set(index, variant.sample().copyWithCount(
                        Math.min(variant.quantity(), variant.sample().getMaxStackSize())));
            } else {
                var group = groups.get(row);
                ItemStack sample = group.variants().get(0).sample();
                if (group.variants().size() > 1)
                    refreshed.set(index, icon(sample, "▶ " + group.key().displayName() +
                            " (" + group.variants().size() + " variants, " + group.used() + "/" + group.capacity() + ")"));
                else refreshed.set(index, sample.copyWithCount(Math.min(sample.getMaxStackSize(), group.used())));
            }
        }
        refreshed.set(45, button(Items.ARROW, "Previous page"));
        refreshed.set(46, button(Items.HOPPER, "Deposit held item"));
        refreshed.set(47, button(Items.CHEST, "Deposit inventory"));
        refreshed.set(49, button(Items.BOOK, selectedOrdinal < 0 ? "Groups" : "Back to groups"));
        refreshed.set(51, button(Items.PAPER, (selectedOrdinal >= 0 ? "Variants" : "Groups") +
                " · page " + (page + 1) + "/" + pages));
        refreshed.set(53, button(Items.ARROW, "Next page"));
        visible = List.copyOf(refreshed);
        viewedPage = page;
        viewedOrdinal = selectedOrdinal;
    }

    @Override public ItemStack getItem(int slot) {
        if (slot < 0 || slot >= 54) return ItemStack.EMPTY;
        rebuild();
        return visible.get(slot).copy();
    }

    @Override public boolean canPlaceItem(int slot, ItemStack stack) { return false; }

    private void invalidate() { viewedRevision = Long.MIN_VALUE; }

    @Override public ItemStack removeItem(int slot, int requested) {
        if (slot < 0 || slot >= 54 || requested <= 0 || !stillValid(owner)) return ItemStack.EMPTY;
        rebuild();
        if (slot >= PAGE_SIZE) {
            int size = selectedOrdinal >= 0 ? selectedVariants.size() : groups.size();
            int pages = Math.max(1, (size + PAGE_SIZE - 1) / PAGE_SIZE);
            switch (slot) {
                case 45 -> page = (page + pages - 1) % pages;
                case 53 -> page = (page + 1) % pages;
                case 49 -> { selectedOrdinal = -1; selectedKey = null; page = 0; }
                case 46 -> {
                    ItemStack held = owner.getMainHandItem();
                    if (!held.isEmpty()) held.shrink(ReefWirelessAccess.deposit(owner, frequency, held));
                }
                case 47 -> {
                    for (int index = 0; index < 36; index++) {
                        ItemStack stack = owner.getInventory().getItem(index);
                        if (stack.isEmpty()) continue;
                        int moved = ReefWirelessAccess.deposit(owner, frequency, stack);
                        if (moved > 0) stack.shrink(moved);
                    }
                    owner.getInventory().setChanged();
                }
                default -> { return ItemStack.EMPTY; }
            }
            invalidate();
            owner.containerMenu.broadcastChanges();
            return ItemStack.EMPTY;
        }
        int index = page * PAGE_SIZE + slot;
        if (selectedOrdinal < 0) {
            if (index >= groups.size()) return ItemStack.EMPTY;
            var group = groups.get(index);
            if (group.variants().size() > 1) {
                selectedOrdinal = index;
                selectedKey = group.key();
                page = 0;
                invalidate();
                owner.containerMenu.broadcastChanges();
                return ItemStack.EMPTY;
            }
            ItemStack withdrawn = ReefFrequencyStorage.get(owner.serverLevel())
                    .extract(frequency, group.variants().get(0).sample(), requested);
            invalidate();
            return withdrawn;
        }
        if (index >= selectedVariants.size()) return ItemStack.EMPTY;
        ItemStack withdrawn = ReefFrequencyStorage.get(owner.serverLevel())
                .extract(frequency, selectedVariants.get(index).sample(), requested);
        invalidate();
        return withdrawn;
    }

    @Override public ItemStack removeItemNoUpdate(int slot) { return removeItem(slot, 64); }
    @Override public void setItem(int slot, ItemStack stack) { /* Virtual menu: no writes. */ }
    @Override public boolean stillValid(Player player) {
        return player == owner && ReefWirelessAccess.verified(owner, frequency) != null;
    }
    @Override public void clearContent() { /* Never clear world-saved frequency storage. */ }
}
