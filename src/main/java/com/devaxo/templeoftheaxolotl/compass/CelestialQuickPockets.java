package com.devaxo.templeoftheaxolotl.compass;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.network.CelestialQuickPocketsStatePayload;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** Nine persistent, server-owned quickswap pockets, with six REAL ItemStacks each. */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID)
public final class CelestialQuickPockets {
    public static final String KEY = "tota_celestial_quick_pockets_v1";
    public static final int POCKETS = 9;
    public static final int STACKS_PER_POCKET = 6;
    public static final int SWAP = 0, DEPOSIT = 1, WITHDRAW = 2, TOGGLE_LOCK = 3, CLEAR = 4, RETURN_ALL = 5;

    private CelestialQuickPockets() {}

    private static final class Pocket {
        ItemStack template = ItemStack.EMPTY;
        final List<ItemStack> stacks = new ArrayList<>();
    }
    private static final class State {
        boolean locked;
        final Pocket[] pockets = new Pocket[POCKETS];
        // hotbar location -> original pocket + 1 (zero means no pocket ownership)
        final int[] homes = new int[9];
        State() { for (int i = 0; i < POCKETS; i++) pockets[i] = new Pocket(); }
    }

    private static ItemStack parse(ServerPlayer player, CompoundTag tag) {
        if (tag == null || tag.isEmpty()) return ItemStack.EMPTY;
        ItemStack stack = ItemStack.parseOptional(player.registryAccess(), tag);
        if (!stack.isEmpty()) stack.setCount(Math.min(stack.getCount(), stack.getMaxStackSize()));
        return stack;
    }

    private static State load(ServerPlayer player) {
        State state = new State();
        CompoundTag tag = player.getPersistentData().getCompound(KEY);
        state.locked = tag.getBoolean("Locked");
        int[] homes = tag.getIntArray("Homes");
        for (int i = 0; i < Math.min(9, homes.length); i++)
            state.homes[i] = homes[i] >= 1 && homes[i] <= POCKETS ? homes[i] : 0;
        ListTag list = tag.getList("Pockets", 10);
        for (int i = 0; i < Math.min(POCKETS, list.size()); i++) {
            Pocket pocket = state.pockets[i];
            CompoundTag entry = list.getCompound(i);
            pocket.template = parse(player, entry.getCompound("Template"));
            if (!pocket.template.isEmpty()) pocket.template.setCount(1);
            ListTag stacks = entry.getList("Stacks", 10);
            for (int j = 0; j < Math.min(STACKS_PER_POCKET, stacks.size()); j++) {
                ItemStack stack = parse(player, stacks.getCompound(j));
                if (stack.isEmpty()) continue;
                if (pocket.template.isEmpty()) {
                    pocket.template = stack.copy();
                    pocket.template.setCount(1);
                }
                if (matches(pocket.template, stack)) pocket.stacks.add(stack);
            }
        }
        return state;
    }

    public static List<ItemStack> storedItems(ServerPlayer player) {
        List<ItemStack> out = new ArrayList<>();
        for (Pocket pocket : load(player).pockets) for (ItemStack stack : pocket.stacks) out.add(stack.copy());
        return out;
    }

    private static CompoundTag write(ServerPlayer player, State state) {
        CompoundTag root = new CompoundTag();
        root.putBoolean("Locked", state.locked);
        root.putIntArray("Homes", state.homes);
        ListTag entries = new ListTag();
        for (Pocket pocket : state.pockets) {
            CompoundTag entry = new CompoundTag();
            if (!pocket.template.isEmpty()) entry.put("Template", pocket.template.save(player.registryAccess()));
            ListTag contents = new ListTag();
            for (ItemStack stack : pocket.stacks)
                if (!stack.isEmpty()) contents.add(stack.save(player.registryAccess()));
            entry.put("Stacks", contents);
            entries.add(entry);
        }
        root.put("Pockets", entries);
        return root;
    }

    private static void saveAndSync(ServerPlayer player, State state) {
        CompoundTag tag = write(player, state);
        player.getPersistentData().put(KEY, tag);
        PacketDistributor.sendToPlayer(player, new CelestialQuickPocketsStatePayload(tag));
        player.getInventory().setChanged();
        player.inventoryMenu.broadcastChanges();
    }

    public static void sync(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new CelestialQuickPocketsStatePayload(write(player, load(player))));
    }

    /** Damage can change during use; enchantments, potion effects, names and other components must still match. */
    private static boolean matches(ItemStack template, ItemStack stack) {
        if (template.isEmpty() || stack.isEmpty() || !template.is(stack.getItem())) return false;
        ItemStack a = template.copy(), b = stack.copy();
        a.setCount(1); b.setCount(1);
        if (a.isDamageableItem() && b.isDamageableItem()) {
            a.set(DataComponents.DAMAGE, 0);
            b.set(DataComponents.DAMAGE, 0);
        }
        normalizeMode(a);normalizeMode(b);
        return ItemStack.isSameItemSameComponents(a, b);
    }

    private static void normalizeMode(ItemStack s){
        boolean ring=s.is(com.devaxo.templeoftheaxolotl.item.ModItems.RING_OF_THE_ONE.get());boolean trident=com.devaxo.templeoftheaxolotl.item.AxoliteTridentMode.isAxoliteFamily(s);if(!ring&&!trident)return;
        var data=s.get(DataComponents.CUSTOM_DATA);if(data!=null){var n=data.copyTag();for(String key:ring?java.util.List.of("tota_ring_mining","tota_sustainable_farming","tota_tree_mode"):java.util.List.of("tota_trident_no_homing"))n.remove(key);if(n.isEmpty())s.remove(DataComponents.CUSTOM_DATA);else s.set(DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.of(n));}
        if(ring)s.remove(DataComponents.TOOL);
        if(trident)net.minecraft.world.item.enchantment.EnchantmentHelper.updateEnchantments(s,m->m.removeIf(h->h.is(net.minecraft.world.item.enchantment.Enchantments.LOYALTY)||h.is(net.minecraft.world.item.enchantment.Enchantments.RIPTIDE)));
    }
    /** Insert as many of an item as fit; never exceed six actual sub-stacks. */
    private static ItemStack insert(Pocket pocket, ItemStack stack) {
        ItemStack remainder = stack.copy();
        if (remainder.isEmpty()) return ItemStack.EMPTY;
        if (!pocket.template.isEmpty() && !matches(pocket.template, remainder)) return remainder;
        if (pocket.template.isEmpty()) {
            pocket.template = remainder.copy();
            pocket.template.setCount(1);
        }
        for (ItemStack stored : pocket.stacks) {
            if (!ItemStack.isSameItemSameComponents(stored, remainder)) continue;
            int amount = Math.min(remainder.getCount(), stored.getMaxStackSize() - stored.getCount());
            if (amount > 0) { stored.grow(amount); remainder.shrink(amount); }
            if (remainder.isEmpty()) return ItemStack.EMPTY;
        }
        while (!remainder.isEmpty() && pocket.stacks.size() < STACKS_PER_POCKET) {
            int amount = Math.min(remainder.getCount(), remainder.getMaxStackSize());
            ItemStack part = remainder.copy();
            part.setCount(amount);
            pocket.stacks.add(part);
            remainder.shrink(amount);
        }
        return remainder;
    }

    private static boolean activeIn(State state, int pocket) {
        for (int home : state.homes) if (home == pocket + 1) return true;
        return false;
    }

    /** Count inventory space excluding the hand about to be replaced; a donor slot can also be freed. */
    private static boolean fitsInventory(ServerPlayer player, ItemStack item, int selected, int donor) {
        if (item.isEmpty()) return true;
        int remaining = item.getCount();
        for (int i = 0; i < 36; i++) {
            if (i == selected) continue;
            ItemStack existing = i == donor ? ItemStack.EMPTY : player.getInventory().getItem(i);
            int space = existing.isEmpty() ? item.getMaxStackSize()
                    : ItemStack.isSameItemSameComponents(existing, item) ? Math.max(0, existing.getMaxStackSize() - existing.getCount()) : 0;
            remaining -= space;
            if (remaining <= 0) return true;
        }
        return false;
    }

    private static void addToInventory(ServerPlayer player, ItemStack item, int selected) {
        ItemStack remaining = item.copy();
        if (remaining.isEmpty()) return;
        for (int i = 0; i < 36 && !remaining.isEmpty(); i++) {
            if (i == selected) continue;
            ItemStack existing = player.getInventory().getItem(i);
            if (existing.isEmpty() || !ItemStack.isSameItemSameComponents(existing, remaining)) continue;
            int count = Math.min(remaining.getCount(), existing.getMaxStackSize() - existing.getCount());
            if (count > 0) { existing.grow(count); remaining.shrink(count); }
        }
        for (int i = 0; i < 36 && !remaining.isEmpty(); i++) {
            if (i == selected || !player.getInventory().getItem(i).isEmpty()) continue;
            int count = Math.min(remaining.getCount(), remaining.getMaxStackSize());
            ItemStack placed = remaining.copy();
            placed.setCount(count);
            player.getInventory().setItem(i, placed);
            remaining.shrink(count);
        }
        // fitsInventory() is checked before any mutation; never deliberately discard a remainder.
        if (!remaining.isEmpty()) player.drop(remaining, false);
    }

    private static int findUnassigned(State state, int excluded) {
        // Never recycle the very pocket whose item is being swapped out!
        for (int i = 0; i < POCKETS; i++)
            if (i != excluded && state.pockets[i].template.isEmpty() && !activeIn(state, i)) return i;
        for (int i = 0; i < POCKETS; i++)
            if (i != excluded && state.pockets[i].stacks.isEmpty() && !activeIn(state, i)) return i;
        return -1;
    }

    private static void swap(ServerPlayer player, State state, int target) {
        int hotbar = player.getInventory().selected;
        Pocket incomingPocket = state.pockets[target];
        int donor = -1;
        ItemStack incoming = ItemStack.EMPTY;
        if (!incomingPocket.stacks.isEmpty()) {
            incoming = incomingPocket.stacks.remove(incomingPocket.stacks.size() - 1).copy();
        } else {
            // Item is already equipped in a different hotbar slot: bring it here instead of duplicating it.
            for (int i = 0; i < 9; i++) {
                if (i == hotbar || state.homes[i] != target + 1) continue;
                ItemStack existing = player.getInventory().getItem(i);
                if (matches(incomingPocket.template, existing)) { donor = i; incoming = existing.copy(); break; }
            }
        }
        if (incoming.isEmpty()) return;
        ItemStack outgoing = player.getInventory().getItem(hotbar).copy();
        int originalHome = state.homes[hotbar] - 1;
        boolean returnHome = originalHome >= 0 && originalHome < POCKETS
                && matches(state.pockets[originalHome].template, outgoing);
        ItemStack loose = outgoing;
        if (!outgoing.isEmpty() && returnHome) loose = insert(state.pockets[originalHome], outgoing);
        else if (!outgoing.isEmpty() && !state.locked && !(outgoing.getItem() instanceof ArmorItem)) {
            int free = findUnassigned(state, target);
            if (free >= 0) {
                Pocket pocket = state.pockets[free];
                pocket.template = ItemStack.EMPTY;
                loose = insert(pocket, outgoing);
            }
        }
        // Inventory must be able to accept every leftover item BEFORE the operation commits.
        if (!fitsInventory(player, loose, hotbar, donor)) {
            player.displayClientMessage(Component.literal("No room to quickswap; free an inventory or pocket slot."), true);
            return;
        }
        if (donor >= 0) {
            player.getInventory().setItem(donor, ItemStack.EMPTY);
            state.homes[donor] = 0;
        }
        player.getInventory().setItem(hotbar, incoming);
        state.homes[hotbar] = target + 1;
        addToInventory(player, loose, hotbar);
        saveAndSync(player, state);
    }

    private static void deposit(ServerPlayer player, State state, int target) {
        int hotbar = player.getInventory().selected;
        ItemStack hand = player.getInventory().getItem(hotbar);
        if (hand.isEmpty() || hand.getItem() instanceof ArmorItem) return;
        Pocket pocket = state.pockets[target];
        // Lock protects assignments, not the ability to put a saved tool back.
        // In locked mode ONLY the exact saved item (including components, except
        // ordinary durability wear) may be returned. Never rebind a locked pocket.
        if (state.locked && (pocket.template.isEmpty() || !matches(pocket.template, hand))) return;
        if (!pocket.template.isEmpty() && !matches(pocket.template, hand)) {
            if (!pocket.stacks.isEmpty() || activeIn(state, target)) return;
            pocket.template = ItemStack.EMPTY; // unlocked, vacant assignment: allow rebind
        }
        ItemStack remainder = insert(pocket, hand);
        if (remainder.getCount() == hand.getCount()) return; // full, no transfer
        player.getInventory().setItem(hotbar, remainder);
        // A partial deposit leaves the rest in hand: retain its original home mapping.
        if (remainder.isEmpty() || state.homes[hotbar] == 0
                || !matches(state.pockets[state.homes[hotbar] - 1].template, remainder))
            state.homes[hotbar] = 0;
        saveAndSync(player, state);
    }

    private static void withdraw(ServerPlayer player, State state, int target) {
        if (state.locked) return;
        Pocket pocket = state.pockets[target];
        if (pocket.stacks.isEmpty()) return;
        ItemStack item = pocket.stacks.get(pocket.stacks.size() - 1).copy();
        int hotbar = player.getInventory().selected;
        if (!fitsInventory(player, item, hotbar, -1)) {
            player.displayClientMessage(Component.literal("Inventory is full."), true);
            return;
        }
        pocket.stacks.remove(pocket.stacks.size() - 1);
        addToInventory(player, item, hotbar);
        saveAndSync(player, state);
    }

    /**
     * Clearing a saved pocket must not delete items or keep an invisible hotbar binding.
     * Plan ALL six stack transfers before changing inventory or pocket contents, so a
     * nearly-full inventory rejects the request atomically rather than losing items.
     */
    private static void clear(ServerPlayer player, State state, int target) {
        if (state.locked) {
            player.displayClientMessage(Component.literal("Unlock the wheel before clearing a pocket."), true);
            return;
        }
        Pocket pocket = state.pockets[target];
        ItemStack[] planned = new ItemStack[36];
        boolean[] modified = new boolean[36];
        for (int i = 0; i < planned.length; i++) {
            planned[i] = player.getInventory().getItem(i).copy();
        }
        for (ItemStack stored : pocket.stacks) {
            ItemStack remaining = stored.copy();
            // Prefer merging exact stacks, preserving enchants, potion contents,
            // damage and other data components of every real stored ItemStack.
            for (int i = 0; i < planned.length && !remaining.isEmpty(); i++) {
                ItemStack existing = planned[i];
                if (existing.isEmpty() || !ItemStack.isSameItemSameComponents(existing, remaining)) continue;
                int space = Math.min(remaining.getCount(), existing.getMaxStackSize() - existing.getCount());
                if (space > 0) {
                    existing.grow(space);
                    remaining.shrink(space);
                    modified[i] = true;
                }
            }
            for (int i = 0; i < planned.length && !remaining.isEmpty(); i++) {
                if (!planned[i].isEmpty()) continue;
                int count = Math.min(remaining.getCount(), remaining.getMaxStackSize());
                ItemStack part = remaining.copy();
                part.setCount(count);
                planned[i] = part;
                remaining.shrink(count);
                modified[i] = true;
            }
            if (!remaining.isEmpty()) {
                player.displayClientMessage(Component.literal("Not enough inventory space to clear pocket "
                        + (target + 1) + ". Nothing was moved."), true);
                return;
            }
        }
        for (int i = 0; i < planned.length; i++) {
            if (modified[i]) player.getInventory().setItem(i, planned[i]);
        }
        // Detach all hotbar slots still associated with this pocket. This is
        // especially important when the final item is currently in the player's hand.
        for (int i = 0; i < state.homes.length; i++) {
            if (state.homes[i] == target + 1) state.homes[i] = 0;
        }
        pocket.stacks.clear();
        pocket.template = ItemStack.EMPTY;
        saveAndSync(player, state);
        player.displayClientMessage(Component.literal("Pocket " + (target + 1) + " cleared."), true);
    }

    /**
     * One-click hotbar return. Previously assigned pockets are preferred, then
     * other matching saved templates. When unlocked, truly empty pockets may be
     * assigned to previously unsaved hotbar items. Neither a locked assignment
     * nor a non-matching saved template is ever overwritten.
     *
     * All transfers occur on the server. insert() can only consume the part that
     * fits, so excess remains in the original hotbar slot; no items are dropped.
     */
    private static void returnAllHotbar(ServerPlayer player, State state) {
        int stacksReturned = 0;
        int unchanged = 0;
        boolean changed = false;
        for (int hotbar = 0; hotbar < 9; hotbar++) {
            ItemStack inHand = player.getInventory().getItem(hotbar);
            if (inHand.isEmpty() || inHand.getItem() instanceof ArmorItem) continue;

            int savedHome = state.homes[hotbar] - 1;
            int chosen = -1;
            // Prefer the original home when it still fits the saved item.
            if (savedHome >= 0 && savedHome < POCKETS
                    && matches(state.pockets[savedHome].template, inHand)
                    && canStore(state.pockets[savedHome], inHand)) chosen = savedHome;
            // Existing saved assignment wins over assigning a brand-new pocket.
            if (chosen < 0) {
                for (int pocket = 0; pocket < POCKETS; pocket++) {
                    if (matches(state.pockets[pocket].template, inHand)
                            && canStore(state.pockets[pocket], inHand)) {
                        chosen = pocket;
                        break;
                    }
                }
            }
            // Unlocked wheel: unused pockets may learn a previously unsaved item.
            if (chosen < 0 && !state.locked) {
                for (int pocket = 0; pocket < POCKETS; pocket++) {
                    if (state.pockets[pocket].template.isEmpty()
                            && state.pockets[pocket].stacks.isEmpty()
                            && !activeIn(state, pocket)) {
                        chosen = pocket;
                        break;
                    }
                }
            }
            if (chosen < 0) { unchanged++; continue; }
            ItemStack remainder = insert(state.pockets[chosen], inHand);
            if (remainder.getCount() == inHand.getCount()) { unchanged++; continue; }

            player.getInventory().setItem(hotbar, remainder);
            // A partially returned stack still belongs to the chosen saved
            // pocket, so a later return can finish storing it safely.
            state.homes[hotbar] = remainder.isEmpty() ? 0 : chosen + 1;
            stacksReturned++;
            changed = true;
            if (!remainder.isEmpty()) unchanged++; // Six sub-stacks reached capacity.
        }
        if (changed) saveAndSync(player, state);
        player.displayClientMessage(Component.literal(stacksReturned == 0
                ? "No hotbar items could be returned (check saved pockets and capacity)."
                : "Returned " + stacksReturned + " hotbar slot(s) to saved pockets."
                    + (unchanged > 0 ? " " + unchanged + " slot(s) still contain items." : "")), true);
    }

    /** Any free sub-stack or space in an exact same-components stack. */
    private static boolean canStore(Pocket pocket, ItemStack stack) {
        if (pocket.template.isEmpty() || !matches(pocket.template, stack)) return false;
        if (pocket.stacks.size() < STACKS_PER_POCKET) return true;
        for (ItemStack stored : pocket.stacks)
            if (ItemStack.isSameItemSameComponents(stored, stack)
                    && stored.getCount() < stored.getMaxStackSize()) return true;
        return false;
    }

    /** All requested item transfers and validations run on the logical server. */
    public static void handle(ServerPlayer player, int action, int target) {
        if (player.containerMenu != player.inventoryMenu || player.isSpectator()) return;
        State state = load(player);
        if (action == TOGGLE_LOCK) {
            state.locked = !state.locked;
            saveAndSync(player, state);
        } else if (action == RETURN_ALL) {
            returnAllHotbar(player, state);
        } else if (target >= 0 && target < POCKETS) {
            switch (action) {
                case SWAP -> swap(player, state, target);
                case DEPOSIT -> deposit(player, state, target);
                case WITHDRAW -> withdraw(player, state, target);
                case CLEAR -> clear(player, state, target);
                default -> { }
            }
        }
    }

    /** The radial pockets are a personal inventory and must survive player recreation. */
    @SubscribeEvent public static void onClone(PlayerEvent.Clone event) {
        CompoundTag old = event.getOriginal().getPersistentData();
        if (old.contains(KEY)) event.getEntity().getPersistentData().put(KEY, old.getCompound(KEY).copy());
    }
}
