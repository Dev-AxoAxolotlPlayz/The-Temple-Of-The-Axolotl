package com.devaxo.templeoftheaxolotl.repository;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Patch 08-D1: persistent, server-authoritative bulk storage.
 * A stored entry is one unique item+component variant, with a long-independent
 * integer quantity up to 32 native stacks. Stored ItemStack is a ONE-item
 * prototype so vanilla stack serialization never truncates bulk counts.
 */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID)
public final class CelestialRepository {
    public static final int TYPES = 56;
    public static final int STACK_MULTIPLIER = 32;
    private static final String KEY = "tota_celestial_repository_v1";
    private static final String SECOND_KEY = "tota_celestial_repository_page_two_prototype";
    private static final String THIRD_KEY = "tota_celestial_repository_page_three";
    private static final String FOURTH_KEY = "tota_celestial_repository_page_four";
    private static final String UPGRADE_KEY = "tota_repository_upgrade_page_h10";
    private CelestialRepository() {}
    private static final String REVISION_KEY = "tota_repository_revision";
    public static long revision(ServerPlayer player) { return player.getPersistentData().getLong(REVISION_KEY); }
    public static void markChanged(ServerPlayer player){changed(player);}
    private static void changed(ServerPlayer player) { player.getPersistentData().putLong(REVISION_KEY, revision(player) + 1); }

    public record Entry(ItemStack sample, int quantity) {
        public int capacity() { return sample.getMaxStackSize() * STACK_MULTIPLIER; }
    }
    public static int tier(ServerPlayer player) {
        ItemStack module = com.devaxo.templeoftheaxolotl.compass.TempleHudModules.getSlot(player, 3);
        if (module.is(com.devaxo.templeoftheaxolotl.item.ModItems.NETHERITE_REPOSITORY.get())) return 5;
        if (module.is(com.devaxo.templeoftheaxolotl.item.ModItems.DIAMOND_REPOSITORY.get())) return 4;
        if (module.is(com.devaxo.templeoftheaxolotl.item.ModItems.GOLD_REPOSITORY.get())) return 3;
        if (module.is(com.devaxo.templeoftheaxolotl.item.ModItems.IRON_REPOSITORY.get())) return 2;
        if (module.is(com.devaxo.templeoftheaxolotl.item.ModItems.CELESTIAL_REPOSITORY.get())) return 1;
        return 0;
    }
    public static int basePages(ServerPlayer player) { return tier(player) >= 5 ? 4 : tier(player) >= 2 ? 3 : tier(player) >= 1 ? 2 : 1; }
    public static int upgrade(ServerPlayer p){return RepositoryUpgrade.level(com.devaxo.templeoftheaxolotl.compass.TempleHudModules.getSlot(p,3));}
    private static int overflowCapacity(ServerPlayer p){return Math.max(upgrade(p)*9, readGroups(p,basePages(p)).size());}
    public static int pages(ServerPlayer player) { return basePages(player)+(upgrade(player)>0||readGroups(player,basePages(player)).size()>0?1:0); }
    public static int pageCapacity(ServerPlayer p,int page){return page<basePages(p)?TYPES:upgrade(p)*9; }
    public static int multiplier(ServerPlayer player) { return tier(player) >= 5 ? 128 : tier(player) >= 3 ? 64 : 32; }
    private static String key(ServerPlayer p,int page) { return page>=basePages(p)?UPGRADE_KEY:page == 0 ? KEY : page == 1 ? SECOND_KEY : page == 2 ? THIRD_KEY : FOURTH_KEY; }
    private static final String GROUP_SUFFIX = "_grouped_v2";
    private static String groupedKey(ServerPlayer p,int page) { return key(p,page) + GROUP_SUFFIX; }

    /** Reads all exact variants, including those nested inside shared unstackable slots. */
    public static java.util.List<Entry> readPage(ServerPlayer player, int page) {
        java.util.ArrayList<Entry> result = new java.util.ArrayList<>();
        if (player.getPersistentData().contains(groupedKey(player,page), Tag.TAG_LIST)) {
            for (RepositoryItemGroups.Group group : readGroups(player, page))
                for (RepositoryItemGroups.Variant v : group.variants())
                    result.add(new Entry(v.sample().copy(), v.quantity()));
            return result;
        }
        ListTag list = player.getPersistentData().getList(key(player,page), Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            ItemStack sample = ItemStack.parseOptional(player.registryAccess(), tag.getCompound("item"));
            if (sample.isEmpty()) continue;
            sample.setCount(1);
            int count = tag.getInt("quantity");
            if (count > 0) result.add(new Entry(sample, count));
        }
        return result;
    }
    /** Physical groups, not variant entries. Legacy pages are grouped on read, without destructive migration. */
    public static java.util.List<RepositoryItemGroups.Group> readGroups(ServerPlayer player, int page) {
        if (!player.getPersistentData().contains(groupedKey(player,page), Tag.TAG_LIST)) {
            java.util.List<RepositoryItemGroups.Variant> legacy = new java.util.ArrayList<>();
            for (Entry entry : readPage(player, page))
                legacy.add(new RepositoryItemGroups.Variant(entry.sample(), entry.quantity()));
            return RepositoryItemGroups.pack(legacy, multiplier(player));
        }
        ListTag list = player.getPersistentData().getList(groupedKey(player,page), Tag.TAG_COMPOUND);
        java.util.List<RepositoryItemGroups.Group> groups = new java.util.ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            ListTag variants = list.getCompound(i).getList("variants", Tag.TAG_COMPOUND);
            java.util.List<RepositoryItemGroups.Variant> members = new java.util.ArrayList<>();
            int used = 0;
            for (int j = 0; j < variants.size(); j++) {
                CompoundTag item = variants.getCompound(j);
                ItemStack sample = ItemStack.parseOptional(player.registryAccess(), item.getCompound("item"));
                int amount = item.getInt("quantity");
                if (sample.isEmpty() || amount <= 0) continue;
                sample.setCount(1);
                members.add(new RepositoryItemGroups.Variant(sample, amount));
                used += amount;
            }
            if (!members.isEmpty()) {
                ItemStack sample = members.get(0).sample();
                groups.add(new RepositoryItemGroups.Group(RepositoryItemGroups.key(sample), java.util.List.copyOf(members),
                        used, RepositoryItemGroups.groupCapacity(sample, multiplier(player))));
            }
        }
        return groups;
    }
    private static void writeGroups(ServerPlayer player, int page, java.util.List<RepositoryItemGroups.Group> groups) {
        ListTag list = new ListTag();
        for (var group : groups) {
            CompoundTag record = new CompoundTag();
            ListTag variants = new ListTag();
            for (var variant : group.variants()) {
                if (variant.quantity() <= 0 || variant.sample().isEmpty()) continue;
                CompoundTag tag = new CompoundTag();
                ItemStack sample = variant.sample().copy(); sample.setCount(1);
                tag.put("item", sample.save(player.registryAccess()));
                tag.putInt("quantity", variant.quantity());
                variants.add(tag);
            }
            if (!variants.isEmpty()) { record.put("variants", variants); list.add(record); }
        }
        player.getPersistentData().put(groupedKey(player,page), list);
        changed(player);
    }
    private static void writePage(ServerPlayer player, int page, java.util.List<Entry> entries) {
        java.util.List<RepositoryItemGroups.Variant> variants = new java.util.ArrayList<>();
        for (Entry e : entries) variants.add(new RepositoryItemGroups.Variant(e.sample(), e.quantity()));
        writeGroups(player, page, RepositoryItemGroups.pack(variants, multiplier(player)));
    }
    public static java.util.List<Entry> read(ServerPlayer p) { return readPage(p, 0); }
    public static java.util.List<Entry> readSecond(ServerPlayer p) { return readPage(p, 1); }
    public static int insert(ServerPlayer p, ItemStack s) { return insertPage(p, 0, s); }
    public static int insertSecond(ServerPlayer p, ItemStack s) { return insertPage(p, 1, s); }
    public static ItemStack extract(ServerPlayer p, int i, int n) { return extractPage(p, 0, i, n); }
    public static ItemStack extractSecond(ServerPlayer p, int i, int n) { return extractPage(p, 1, i, n); }

    public static int insertPage(ServerPlayer player, int page, ItemStack offered) {
        if (offered.isEmpty() || !com.devaxo.templeoftheaxolotl.reef.ReefDriveStorage.storageEligible(offered) || page < 0 || page >= pages(player)) return 0;
        int remaining = offered.getCount();
        int start = tier(player) >= 4 ? 0 : page;
        int end = tier(player) >= 4 ? pages(player) : page + 1;
        for (int p = start; p < end && remaining > 0; p++) {
            int beforePage=remaining;
            java.util.List<RepositoryItemGroups.Group> groups = new java.util.ArrayList<>(readGroups(player, p));
            // Legacy overfull pages are not truncated or rewritten until they can be safely represented.
            if (groups.size() > pageCapacity(player,p)) continue;
            for (int i = 0; i < groups.size() && remaining > 0; i++) {
                var group = groups.get(i);
                if (!RepositoryItemGroups.sameGroup(group.variants().get(0).sample(), offered)) continue;
                boolean bundle = RepositoryItemGroups.bundleEligible(offered);
                if (!bundle && !ItemStack.isSameItemSameComponents(group.variants().get(0).sample(), offered)) continue;
                int amount = Math.min(remaining, Math.max(0, group.capacity() - group.used()));
                if (amount <= 0) continue;
                java.util.List<RepositoryItemGroups.Variant> variants = new java.util.ArrayList<>(group.variants());
                boolean merged = false;
                for (int j = 0; j < variants.size(); j++) {
                    var v = variants.get(j);
                    if (ItemStack.isSameItemSameComponents(v.sample(), offered)) {
                        variants.set(j, new RepositoryItemGroups.Variant(v.sample(), v.quantity() + amount));
                        merged = true; break;
                    }
                }
                if (!merged) variants.add(new RepositoryItemGroups.Variant(offered.copyWithCount(1), amount));
                groups.set(i, new RepositoryItemGroups.Group(group.key(), java.util.List.copyOf(variants),
                        group.used() + amount, group.capacity()));
                remaining -= amount;
            }
            int capacity = RepositoryItemGroups.groupCapacity(offered, multiplier(player));
            while (remaining > 0 && groups.size() < pageCapacity(player,p)) {
                int amount = Math.min(remaining, capacity);
                ItemStack sample = offered.copyWithCount(1);
                groups.add(new RepositoryItemGroups.Group(RepositoryItemGroups.key(sample),
                        java.util.List.of(new RepositoryItemGroups.Variant(sample, amount)), amount, capacity));
                remaining -= amount;
            }
            if(remaining!=beforePage)writeGroups(player, p, groups);
        }
        return offered.getCount() - remaining;
    }
    /** Withdraws a specific exact variant from a physical group slot. */
    public static ItemStack extractGroupVariant(ServerPlayer player, int page, int groupIndex, int variantIndex, int requested) {
        if (page < 0 || page >= pages(player) || requested <= 0) return ItemStack.EMPTY;
        var groups = new java.util.ArrayList<>(readGroups(player, page));
        if (groupIndex < 0 || groupIndex >= groups.size()) return ItemStack.EMPTY;
        var group = groups.get(groupIndex);
        if (variantIndex < 0 || variantIndex >= group.variants().size()) return ItemStack.EMPTY;
        var variant = group.variants().get(variantIndex);
        int amount = Math.min(requested, variant.quantity());
        ItemStack withdrawn = variant.sample().copyWithCount(amount);
        var variants = new java.util.ArrayList<>(group.variants());
        if (amount == variant.quantity()) variants.remove(variantIndex);
        else variants.set(variantIndex, new RepositoryItemGroups.Variant(variant.sample(), variant.quantity() - amount));
        if (variants.isEmpty()) groups.remove(groupIndex);
        else groups.set(groupIndex, new RepositoryItemGroups.Group(group.key(), java.util.List.copyOf(variants),
                group.used() - amount, group.capacity()));
        writeGroups(player, page, groups);
        return withdrawn;
    }
    public static ItemStack extractPage(ServerPlayer player, int page, int index, int requested) {
        return extractGroupVariant(player, page, index, 0, requested);
    }
    public static void consolidate(ServerPlayer player) {
        if (tier(player) < 4) return;
        int pages = pages(player);
        java.util.ArrayList<RepositoryItemGroups.Group> all = new java.util.ArrayList<>();
        int[] sizes = new int[pages];
        boolean gap = false;
        boolean changedLayout = false;
        for (int page = 0; page < pages; page++) {
            var groups = readGroups(player, page);
            sizes[page] = groups.size();
            if (gap && !groups.isEmpty()) changedLayout = true;
            if (groups.size() < pageCapacity(player,page)) gap = true;
            all.addAll(groups);
        }
        if (!changedLayout) return;
        int capacity=0; for(int page=0;page<pages;page++)capacity+=pageCapacity(player,page);
        if(all.size()>capacity)return;
        // Move whole groups only. Never repack exact component variants or overflow pages.
        int cursor = 0;
        for (int page = 0; page < pages; page++) {
            int end = Math.min(cursor + pageCapacity(player,page), all.size());
            writeGroups(player, page, new java.util.ArrayList<>(all.subList(cursor, end)));
            cursor = end;
        }
    }
    /** Extract ingredients across pages for the embedded workstation; server-only. */
    public static int countAvailable(ServerPlayer player, ItemStack ingredient) {
        int count = 0;
        for (int p = 0; p < pages(player); p++)
            for (Entry e : readPage(player, p))
                if (ItemStack.isSameItemSameComponents(e.sample(), ingredient)) count += e.quantity();
        return count;
    }
    public static int takeMatching(ServerPlayer player, ItemStack ingredient, int requested) {
        int taken = 0;
        for (int p = 0; p < pages(player) && taken < requested; p++) {
            var groups = new java.util.ArrayList<>(readGroups(player, p));
            boolean changed = false;
            for (int i = groups.size() - 1; i >= 0 && taken < requested; i--) {
                var group = groups.get(i);
                var variants = new java.util.ArrayList<>(group.variants());
                int removed = 0;
                for (int j = variants.size() - 1; j >= 0 && taken < requested; j--) {
                    var v = variants.get(j);
                    if (!ItemStack.isSameItemSameComponents(v.sample(), ingredient)) continue;
                    int n = Math.min(requested - taken, v.quantity());
                    taken += n; removed += n; changed = true;
                    if (n == v.quantity()) variants.remove(j);
                    else variants.set(j, new RepositoryItemGroups.Variant(v.sample(), v.quantity() - n));
                }
                if (variants.isEmpty()) groups.remove(i);
                else if (removed > 0) groups.set(i, new RepositoryItemGroups.Group(group.key(),
                        java.util.List.copyOf(variants), group.used() - removed, group.capacity()));
            }
            if (changed) writeGroups(player, p, groups);
        }
        return taken;
    }

    @SubscribeEvent
    public static void clonePlayer(PlayerEvent.Clone event) {
        CompoundTag original = event.getOriginal().getPersistentData();
        CompoundTag target = event.getEntity().getPersistentData();
        // Copy physical storage keys, independent of the equipped module or active page count.
        // Otherwise a respawn with a different module could hide a legacy page or omit U1-U8 storage.
        for (String storageKey : new String[]{KEY, SECOND_KEY, THIRD_KEY, FOURTH_KEY, UPGRADE_KEY}) {
            if (original.contains(storageKey, Tag.TAG_LIST))
                target.put(storageKey, original.get(storageKey).copy());
            String groupKey = storageKey + GROUP_SUFFIX;
            if (original.contains(groupKey, Tag.TAG_LIST))
                target.put(groupKey, original.get(groupKey).copy());
        }
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("tota")
            .then(Commands.literal("repository")
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    var entries = read(player);
                    player.sendSystemMessage(Component.literal("Celestial Repository: " + entries.size() + "/" + TYPES + " variants"));
                    for (int i = 0; i < entries.size(); i++) {
                        Entry e = entries.get(i);
                        player.sendSystemMessage(Component.literal("#" + (i + 1) + " " + e.sample().getHoverName().getString() + " x" + e.quantity() + "/" + e.capacity()));
                    }
                    return entries.size();
                })
                .then(Commands.literal("open").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    player.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, who) ->
                            new CelestialRepositoryMenu(id, inv), Component.literal("Celestial Repository")));
                    return 1;
                }))
                .then(Commands.literal("deposit_hand").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    ItemStack hand = player.getMainHandItem();
                    int moved = insert(player, hand);
                    if (moved > 0) hand.shrink(moved);
                    player.sendSystemMessage(Component.literal("Deposited " + moved + " items; " + hand.getCount() + " remain in hand."));
                    return moved;
                }))
                .then(Commands.literal("withdraw")
                    .then(Commands.argument("slot", IntegerArgumentType.integer(1, TYPES))
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 64))
                            .executes(ctx -> {
                                ServerPlayer player = ctx.getSource().getPlayerOrException();
                                int index = IntegerArgumentType.getInteger(ctx, "slot") - 1;
                                int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                ItemStack taken = extract(player, index, amount);
                                if (taken.isEmpty()) return 0;
                                int count = taken.getCount();
                                if (!player.getInventory().add(taken) && !taken.isEmpty()) player.drop(taken, false);
                                else if (!taken.isEmpty()) player.drop(taken, false);
                                player.sendSystemMessage(Component.literal("Withdrew " + count + " items from Repository slot " + (index + 1)));
                                return count;
                            }))))));
    }
}
