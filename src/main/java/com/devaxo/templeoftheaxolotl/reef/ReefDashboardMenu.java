package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.repository.RepositoryItemGroups;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.HashSet;
import java.util.Set;

/** Server-validated, paged Reef.IO inventory terminal. Vanilla 9x6 screen avoids custom packets. */
public final class ReefDashboardMenu extends ChestMenu {
    private static final int ITEMS_PER_PAGE = 45;
    private static final int CRAFT_INPUT_START = 90;
    static final int CRAFT_RESULT = 99;
    static final int MASS_CRAFT_BUTTON = 408;
    private static final int MASS_CRAFT_STACKS = 10;
    private static final int MASS_CRAFTS_PER_TICK = 32;
    private static final long MASS_CRAFT_NANOS = 4_000_000L;
    private static final int REMOTE_START = 100;
    private static final int MACHINE_ROWS = 2;
    private static final int MACHINE_SLOT_COUNT = MACHINE_ROWS * 3;
    // DataSlots: selected machine type, machine page, ten per-type counts,
    // two rows of burn/cooking/total progress, output destination and auto-refill.
    // All settings are synchronized server -> client.
    private final SimpleContainerData workshopData = new SimpleContainerData(21);
    private static final int SHIFT_DESTINATION_DATA = 18; // 0: inventory, 1: Reef.IO
    private static final int AUTO_RESTOCK_DATA = 19;      // 0: off, 1: on
    private static final int CHEST_IO_MODE_DATA = 20;    // -2: no chests, -1: mixed, 0/1/2: off/input/output
    private final CraftingContainer craftingGrid = new TransientCraftingContainer(this, 3, 3);
    private final ResultContainer craftingResult = new ResultContainer();
    private final SimpleContainer[] remoteMirrors = {new SimpleContainer(3), new SimpleContainer(3)};
    private boolean updatingRecipe;
    private boolean refillingGrid;
    private ResourceLocation currentCraftRecipe;
    private ResourceLocation massCraftRecipe;
    private ItemStack massCraftOutput = ItemStack.EMPTY;
    private long massCraftRemaining; // finished output items, not recipe executions
    private long lastMassCraftTick = Long.MIN_VALUE;
    private int machineKind = -1; // -1 means the remote workstation panel is collapsed
    private int machinePage = 0;
    // Pin exact block positions while a machine page is selected. If a machine is
    // removed, an in-flight click must never silently target a different furnace.
    private final ReefDashboardNetwork.Workstation[] pinnedStations = new ReefDashboardNetwork.Workstation[MACHINE_ROWS];
    private final BlockPos dashboard;
    private final SimpleContainer display;
    private final List<Entry> entries = new ArrayList<>();
    private int page;
    private String searchQuery = "";
    private int sortMode = 0; // 0 Name, 1 Mod, 2 Item Count, 3 Tag
    private boolean descending = false;
    private static final String[] SORT_LABELS = {"Name", "Mod", "Item Count", "Tag"};
    private long lastRevision = -1;
    private int lastNetworkHash;
    private final Player viewer;
    private boolean refreshing;
    private record ExactKey(net.minecraft.world.item.Item item) {}
    private ExactKey expandedKey;
    private final boolean wireless;
    public boolean wireless(){return wireless;}
    private final List<GroupEntry> groups = new ArrayList<>();
    private final List<Entry> visible = new ArrayList<>();
    private record GroupEntry(ExactKey key, ItemStack icon, int total, List<Entry> variants) {}

    private record DriveLocation(String dimension, BlockPos reefPos, int socket) {}
    private record Entry(UUID frequency, ItemStack sample, int quantity) {}

    public ReefDashboardMenu(int id, Inventory inventory, BlockPos dashboard) {
        this(id, inventory, dashboard, false);
    }
    public ReefDashboardMenu(int id, Inventory inventory, BlockPos dashboard, boolean wireless){this(id,inventory,dashboard,new SimpleContainer(54),wireless);
    }

    private ReefDashboardMenu(int id, Inventory inventory, BlockPos dashboard, SimpleContainer display, boolean wireless) {
        super((wireless?ReefDashboardMenuTypes.WIRELESS:ReefDashboardMenuTypes.DASHBOARD).get(), id, inventory, display, 6);
        this.wireless=wireless;
        this.dashboard = dashboard.immutable();
        this.viewer = inventory.player;
        this.display = display;
        // Move inventory / storage into the middle of the larger custom screen.
        // Preserve exact indices 0..89; the slot-zero routing fix must survive.
        for (int i = 0; i < 90; i++) {
            Slot original = slots.get(i);
            int x = original.x + (wireless?0:122);
            int y = original.y + (i >= 54 ? 28 : 21);
            Slot moved = i < 54 ? new Slot(display, i, x, y) {
                @Override public boolean mayPlace(ItemStack stack) { return false; }
                @Override public boolean mayPickup(Player player) { return false; }
            } : new Slot(original.container, original.getContainerSlot(), x, y);
            moved.index = i;
            slots.set(i, moved);
        }
        if(!wireless){
        for (int i = 0; i < 9; i++)
            addSlot(new Slot(craftingGrid, i, 31 + i % 3 * 18, 32 + i / 3 * 18));
        addSlot(new ResultSlot(inventory.player, craftingGrid, craftingResult, 0, 49, 107) {
            @Override public void onTake(Player player, ItemStack crafted) {
                // Capture the exact ingredient variants before vanilla handles
                // consumption, remainders, recipe unlocks and crafting hooks.
                ItemStack[] template = new ItemStack[9];
                for (int i = 0; i < 9; i++) template[i] = craftingGrid.getItem(i).copyWithCount(
                        craftingGrid.getItem(i).isEmpty() ? 0 : 1);
                super.onTake(player, crafted);
                if (player instanceof ServerPlayer owner && autoRestock())
                    refillAfterCraft(owner, template);
            }
        });
        for (int row = 0; row < MACHINE_ROWS; row++)
            for (int slot = 0; slot < 3; slot++)
                addSlot(new LiveFurnaceSlot(row, slot, 373 + (slot == 1 ? 0 : slot == 2 ? 52 : 0),
                        45 + row * 69 + (slot == 1 ? 23 : 0)));
        }
        // Both client and server start with no active workstation panel. The
        // synchronized DataSlot will carry selection changes from the server.
        workshopData.set(0, -1);
        workshopData.set(SHIFT_DESTINATION_DATA, 0);
        workshopData.set(AUTO_RESTOCK_DATA, 1);
        workshopData.set(CHEST_IO_MODE_DATA, -2);
        addDataSlots(workshopData);
        if (inventory.player instanceof ServerPlayer owner) {
            pinStations(owner);
            updateWorkshop(owner);
            refresh(owner);
            if(!wireless)recomputeRecipe(owner);
        }
    }

    public boolean shiftCraftToStorage() { return workshopData.get(SHIFT_DESTINATION_DATA) != 0; }
    public boolean autoRestock() { return workshopData.get(AUTO_RESTOCK_DATA) != 0; }
    public int chestIoMode() { return workshopData.get(CHEST_IO_MODE_DATA); }
    public int machineKind() { return workshopData.get(0); }
    public int machinePage() { return workshopData.get(1); }
    public int machineCount(int kind) { return kind >= 0 && kind < kinds().length ? workshopData.get(2 + kind) : 0; }
    public int machineProgress(int row, int part) { return workshopData.get(12 + row * 3 + part); }
    public static ReefDashboardNetwork.WorkstationKind[] kinds() {
        return ReefDashboardNetwork.WorkstationKind.values();
    }

    private List<ReefDashboardNetwork.Workstation> matchingStations(ServerPlayer owner) {
        return ReefDashboardNetwork.workstations(owner, dashboard).stream()
                .filter(s -> s.kind().ordinal() == machineKind).toList();
    }

    private void pinStations(ServerPlayer owner) {
        if(wireless)return;
        var list = matchingStations(owner);
        for (int row = 0; row < MACHINE_ROWS; row++) {
            int at = machinePage * MACHINE_ROWS + row;
            pinnedStations[row] = at >= 0 && at < list.size() ? list.get(at) : null;
        }
    }

    private ReefDashboardNetwork.Workstation currentStation(ServerPlayer owner, int row) {
        if (!stillValid(owner) || row < 0 || row >= MACHINE_ROWS) return null;
        var station = pinnedStations[row];
        if (station == null || station.kind().ordinal() != machineKind) return null;
        return ReefDashboardNetwork.canUseWorkstation(owner, dashboard, station.pos(), station.kind()) ? station : null;
    }

    private AbstractFurnaceBlockEntity currentFurnace(ServerPlayer owner, int row) {
        var station = currentStation(owner, row);
        if (station == null || !station.kind().cooks()) return null;
        return owner.level().getBlockEntity(station.pos()) instanceof AbstractFurnaceBlockEntity furnace ? furnace : null;
    }

    private void updateWorkshop(ServerPlayer owner) {
        if(wireless)return;
        var chests = ReefDashboardNetwork.connectedChests(owner, dashboard);
        int collectiveMode = -2;
        for (var chest : chests) {
            if (collectiveMode == -2) collectiveMode = chest.ioMode();
            else if (collectiveMode != chest.ioMode()) { collectiveMode = -1; break; }
        }
        workshopData.set(CHEST_IO_MODE_DATA, collectiveMode);
        var stations = ReefDashboardNetwork.workstations(owner, dashboard);
        for (var kind : kinds()) {
            int count = 0;
            for (var machine : stations) if (machine.kind() == kind) count++;
            workshopData.set(2 + kind.ordinal(), count);
        }
        // If the final workstation of a selected type disappears (or its
        // Conduit powers down), collapse its tab and invalidate all remote slots.
        int count = machineKind >= 0 && machineKind < kinds().length
                ? workshopData.get(2 + machineKind) : 0;
        if (machineKind >= 0 && count == 0) {
            machineKind = -1;
            machinePage = 0;
            java.util.Arrays.fill(pinnedStations, null);
        } else if (machineKind >= 0) {
            machinePage = Math.min(machinePage, Math.max(0, (count - 1) / MACHINE_ROWS));
        }
        workshopData.set(0, machineKind);
        workshopData.set(1, machinePage);
        for (int row = 0; row < MACHINE_ROWS; row++) {
            int base = 12 + row * 3;
            var furnace = currentFurnace(owner, row);
            if (furnace == null) {
                workshopData.set(base, 0); workshopData.set(base + 1, 0); workshopData.set(base + 2, 0);
                continue;
            }
            // Only reading the real furnace's saved processing state, not running a
            // second simulation or creating any additional experience.
            var saved = furnace.saveWithoutMetadata(owner.registryAccess());
            workshopData.set(base, saved.getInt("BurnTime"));
            workshopData.set(base + 1, saved.getInt("CookTime"));
            workshopData.set(base + 2, saved.getInt("CookTimeTotal"));
        }
    }

    /** Remote slots are views of the real furnace block entities, never copies. */
    private final class LiveFurnaceSlot extends Slot {
        private final int row, machineSlot;
        LiveFurnaceSlot(int row, int machineSlot, int x, int y) {
            super(remoteMirrors[row], machineSlot, x, y);
            this.row = row;
            this.machineSlot = machineSlot;
        }
        private AbstractFurnaceBlockEntity live() {
            return viewer instanceof ServerPlayer owner ? currentFurnace(owner, row) : null;
        }
        @Override public boolean isActive() {
            return machineKind() >= 0 && machineKind() < 3
                    && machineCount(machineKind()) > machinePage() * MACHINE_ROWS + row;
        }
        @Override public ItemStack getItem() {
            var furnace = live();
            return furnace == null ? super.getItem() : furnace.getItem(machineSlot);
        }
        @Override public void set(ItemStack stack) {
            var furnace = live();
            if (furnace == null) { if (!(viewer instanceof ServerPlayer)) super.set(stack); return; }
            furnace.setItem(machineSlot, stack);
            furnace.setChanged();
        }
        @Override public ItemStack remove(int count) {
            var furnace = live();
            if (furnace == null) return ItemStack.EMPTY;
            ItemStack removed = furnace.removeItem(machineSlot, count);
            furnace.setChanged();
            return removed;
        }
        @Override public boolean mayPlace(ItemStack stack) {
            var furnace = live();
            if (machineSlot == 2) return false;
            return furnace == null ? !(viewer instanceof ServerPlayer) : furnace.canPlaceItem(machineSlot, stack);
        }
        @Override public boolean mayPickup(Player player) {
            if (!(player instanceof ServerPlayer owner)) return true;
            var furnace = currentFurnace(owner, row);
            return furnace != null && !furnace.getItem(machineSlot).isEmpty();
        }
        @Override public void setChanged() {
            var furnace = live();
            if (furnace != null) furnace.setChanged();
            else super.setChanged();
        }
        @Override public void onTake(Player player, ItemStack stack) {
            if (machineSlot == 2 && player instanceof ServerPlayer owner) {
                var furnace = currentFurnace(owner, row);
                if (furnace != null) furnace.awardUsedRecipesAndPopExperience(owner);
            }
            super.onTake(player, stack);
        }
    }

    /**
     * JEI recipe fill for the Dashboard's real 3x3 grid.
     *
     * Never trust a client's recipe ingredients or storage counts. The server
     * resolves the recipe, checks the entire grid, and independently verifies
     * every connected owned/powered Conduit. Ingredient variants (including
     * enchantments/components) must match exactly when withdrawn.
     */
    public boolean fillFromNetwork(ServerPlayer owner, net.minecraft.resources.ResourceLocation recipeId) {
        if (wireless)return false;
        if (owner.containerMenu != this || !stillValid(owner)) return false;
        stopMassCraft();
        if(java.util.stream.IntStream.range(0,9).anyMatch(i->!craftingGrid.getItem(i).isEmpty()))clearCraftingGrid(owner);
        for (int i = 0; i < 9; i++) if (!craftingGrid.getItem(i).isEmpty()) return false;

        var found = owner.serverLevel().getRecipeManager().byKey(recipeId);
        if (found.isEmpty() || !(found.get().value() instanceof net.minecraft.world.item.crafting.CraftingRecipe recipe))
            return false;
        var ingredients = recipe.getIngredients();
        if (ingredients.isEmpty() || ingredients.size() > 9) return false;
        boolean shaped = recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe;
        int width = shaped ? ((net.minecraft.world.item.crafting.ShapedRecipe) recipe).getWidth() : 3;
        int height = shaped ? ((net.minecraft.world.item.crafting.ShapedRecipe) recipe).getHeight() : 3;
        if (width <= 0 || width > 3 || height <= 0 || height > 3) return false;

        // One verified access path per frequency: multiple Conduits may bridge
        // the same pool, but must never duplicate its contents in this supply.
        java.util.LinkedHashMap<UUID, OowooConduitBlockEntity> authorized = new java.util.LinkedHashMap<>();
        for (var endpoint : networks(owner)) {
            if (owner.level().getBlockEntity(endpoint.conduitPos()) instanceof OowooConduitBlockEntity conduit
                    && !authorized.containsKey(endpoint.frequency())
                    && !ReefStorageAccess.view(owner, conduit).isEmpty()) {
                authorized.put(endpoint.frequency(), conduit);
            }
        }
        List<CraftSupply> sources = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        // Player inventory comes FIRST in the reservation search. Only after
        // exhausting eligible player stacks do we withdraw from Reef.IO.
        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = owner.getInventory().getItem(slot);
            if (stack.isEmpty()) continue;
            sources.add(new CraftSupply(stack.copyWithCount(1), null, null, slot));
            counts.add(stack.getCount());
        }
        for (var connection : authorized.entrySet()) {
            for (var variant : ReefStorageAccess.view(owner, connection.getValue())) {
                if (variant.sample().isEmpty() || variant.quantity() <= 0) continue;
                sources.add(new CraftSupply(variant.sample().copyWithCount(1), connection.getKey(),
                        connection.getValue(), -1));
                counts.add(variant.quantity());
            }
        }

        int[] chosen = new int[ingredients.size()];
        java.util.Arrays.fill(chosen, -1);
        if (!reserveCraftingIngredients(ingredients, 0, sources, counts, chosen)) return false;

        // Map shaped ingredient indices into the 3x3 grid. Shapeless recipes
        // occupy sequential cells. Verify using the actual server recipe matcher.
        int[] targets = new int[ingredients.size()];
        ItemStack[] proposal = new ItemStack[9];
        java.util.Arrays.fill(proposal, ItemStack.EMPTY);
        for (int i = 0; i < ingredients.size(); i++) {
            int cell = shaped ? (i / width) * 3 + (i % width) : i;
            if (cell >= 9) return false;
            targets[i] = cell;
            if (chosen[i] >= 0) proposal[cell] = sources.get(chosen[i]).sample().copyWithCount(1);
        }
        var proposedInput = net.minecraft.world.item.crafting.CraftingInput.of(3, 3, java.util.Arrays.asList(proposal));
        if (!recipe.matches(proposedInput, owner.serverLevel())) return false;

        // Recheck the player stacks before touching storage. Recipe/connection
        // state remains on the server thread throughout the transaction.
        int[] fromInventory = new int[36];
        for (int id : chosen) {
            if (id < 0) continue;
            CraftSupply source = sources.get(id);
            if (source.playerSlot() >= 0) {
                int slot = source.playerSlot();
                fromInventory[slot]++;
                ItemStack current = owner.getInventory().getItem(slot);
                if (!ItemStack.isSameItemSameComponents(current, source.sample())
                        || current.getCount() < fromInventory[slot]) return false;
            }
        }

        // Reserve the network portion before debiting the player's inventory.
        // If any exact extraction fails, restore every previously removed item
        // to its original frequency; the crafting grid stays untouched.
        List<NetworkWithdrawal> withdrawn = new ArrayList<>();
        ItemStack[] actual = new ItemStack[ingredients.size()];
        java.util.Arrays.fill(actual, ItemStack.EMPTY);
        ReefFrequencyStorage storage = ReefFrequencyStorage.get(owner.serverLevel());
        for (int i = 0; i < chosen.length; i++) {
            int id = chosen[i];
            if (id < 0) continue;
            CraftSupply source = sources.get(id);
            if (source.playerSlot() >= 0) {
                actual[i] = source.sample().copyWithCount(1);
                continue;
            }
            ItemStack taken = ReefStorageAccess.withdraw(owner, source.conduit(), source.sample(), 1);
            if (taken.isEmpty() || taken.getCount() != 1
                    || !ItemStack.isSameItemSameComponents(taken, source.sample())) {
                // Never discard an unexpected withdrawal: refund it as well.
                if (!taken.isEmpty()) withdrawn.add(new NetworkWithdrawal(source.frequency(), taken));
                for (NetworkWithdrawal entry : withdrawn)
                    storage.rollbackBulk(entry.frequency(), entry.stack(), entry.stack().getCount());
                return false;
            }
            withdrawn.add(new NetworkWithdrawal(source.frequency(), taken));
            actual[i] = taken;
        }
        for (int slot = 0; slot < fromInventory.length; slot++) {
            if (fromInventory[slot] > 0) owner.getInventory().getItem(slot).shrink(fromInventory[slot]);
        }

        // Write the actual withdrawn stacks, not ghost JEI ingredients. Suppress
        // intermediate recomputations until all nine slots are populated.
        updatingRecipe = true;
        try {
            for (int i = 0; i < actual.length; i++) {
                if (!actual[i].isEmpty()) craftingGrid.setItem(targets[i], actual[i]);
            }
        } finally {
            updatingRecipe = false;
        }
        recomputeRecipe(owner);
        refresh(owner);
        return true;
    }

    private record CraftSupply(ItemStack sample, UUID frequency, OowooConduitBlockEntity conduit, int playerSlot) {}
    private record NetworkWithdrawal(UUID frequency, ItemStack stack) {}

    private static boolean reserveCraftingIngredients(
            List<net.minecraft.world.item.crafting.Ingredient> ingredients, int index,
            List<CraftSupply> sources, List<Integer> counts, int[] chosen) {
        if (index == ingredients.size()) return true;
        var ingredient = ingredients.get(index);
        if (ingredient.isEmpty()) {
            chosen[index] = -1;
            return reserveCraftingIngredients(ingredients, index + 1, sources, counts, chosen);
        }
        for (int source = 0; source < sources.size(); source++) {
            int count = counts.get(source);
            if (count <= 0 || !ingredient.test(sources.get(source).sample())) continue;
            counts.set(source, count - 1);
            chosen[index] = source;
            if (reserveCraftingIngredients(ingredients, index + 1, sources, counts, chosen)) return true;
            counts.set(source, count);
        }
        chosen[index] = -1;
        return false;
    }

    /** Server-side list of distinct powered, authorized storage connections. */
    private LinkedHashMap<UUID, OowooConduitBlockEntity> authorizedStorage(ServerPlayer owner) {
        LinkedHashMap<UUID, OowooConduitBlockEntity> result = new LinkedHashMap<>();
        for (var endpoint : networks(owner)) {
            if (result.containsKey(endpoint.frequency())) continue;
            var conduit=conduitFor(owner,endpoint);
            if (conduit!=null && conduit.isPowered()) result.put(endpoint.frequency(), conduit);
        }
        return result;
    }

    /** Amount of a specific variant that fits in the 36 player inventory slots. */
    private static int playerCapacity(ServerPlayer owner, ItemStack sample) {
        if (sample.isEmpty()) return 0;
        long space = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack held = owner.getInventory().getItem(i);
            if (held.isEmpty()) space += sample.getMaxStackSize();
            else if (ItemStack.isSameItemSameComponents(held, sample))
                space += Math.max(0, Math.min(held.getMaxStackSize(), sample.getMaxStackSize()) - held.getCount());
        }
        return (int) Math.min(Integer.MAX_VALUE, space);
    }

    /** Real ingredient, not a ghost: first player inventory, then authorized Reef.IO. */
    private ItemStack takeOneIngredient(ServerPlayer owner, ItemStack sample) {return takeIngredient(owner,sample,1);}
    private ItemStack takeIngredient(ServerPlayer owner, ItemStack sample,int amount) {
        if (sample.isEmpty()) return ItemStack.EMPTY;
        for (int slot = 0; slot < 36; slot++) {
            ItemStack held = owner.getInventory().getItem(slot);
            if (!held.isEmpty() && ItemStack.isSameItemSameComponents(held, sample)) {
                ItemStack taken = held.split(amount);
                owner.getInventory().setChanged();
                return taken;
            }
        }
        for (var conduit : authorizedStorage(owner).values()) {
            ItemStack taken = ReefStorageAccess.withdraw(owner, conduit, sample, amount);
            if (!taken.isEmpty()) return taken;
        }
        return ItemStack.EMPTY;
    }

    /** Refill only emptied ingredient cells, leaving vanilla crafting remainders alone. */
    private boolean bulkCrafting;
    private void refillAfterCraft(ServerPlayer owner, ItemStack[] template) {
        if (refillingGrid || owner.containerMenu != this || !stillValid(owner)) return;
        refillingGrid = true;
        updatingRecipe = true;
        try {
            for (int i = 0; i < 9; i++) {
                if (!template[i].isEmpty() && craftingGrid.getItem(i).isEmpty()) {
                    ItemStack next = takeIngredient(owner, template[i],1);
                    if (!next.isEmpty()) craftingGrid.setItem(i, next);
                }
            }
        } finally {
            updatingRecipe = false;
            refillingGrid = false;
        }
        recomputeRecipe(owner);
        if(!bulkCrafting)refresh(owner);
    }

    /** Network first, player inventory second; retain overflow. */
    private void clearCraftingGrid(ServerPlayer owner) {
        if (owner.containerMenu != this || !stillValid(owner)) return;
        updatingRecipe = true;
        boolean gridHasOverflow = false;
        try {
            for (int cell = 0; cell < 9; cell++) {
                ItemStack held = craftingGrid.getItem(cell);
                if (held.isEmpty()) continue;
                ItemStack remainder = held.copy();
                for (var conduit : authorizedStorage(owner).values()) {
                    if (remainder.isEmpty()) break;
                    remainder.shrink(ReefStorageAccess.depositBulk(owner, conduit,
                            remainder.copyWithCount(1), remainder.getCount()));
                }
                if (!remainder.isEmpty()) owner.getInventory().add(remainder);
                // If all destinations are full, leave the unreturned portion
                // in the actual grid: the X button must never void items.
                craftingGrid.setItem(cell, remainder);
                if (!remainder.isEmpty()) gridHasOverflow = true;
            }
        } finally { updatingRecipe = false; }
        if (gridHasOverflow) owner.displayClientMessage(Component.literal(
                "Reef.IO: no room for every grid item; leftovers remain in the crafting grid."), true);
        owner.getInventory().setChanged();
        recomputeRecipe(owner);
        refresh(owner);
    }

    /** Shift-click output to storage: only commit if ALL output items fit. */
    private boolean depositCraftOutput(ServerPlayer owner, ItemStack crafted) {
        if (crafted.isEmpty()) return false;
        for (var conduit : authorizedStorage(owner).values()) {
            // Same budget validation as ReefStorageAccess, but require a full
            // output stack so the craft is never committed only partially.
            int accepted = ReefStorageAccess.depositBulk(owner, conduit,
                    crafted.copyWithCount(1), crafted.getCount());
            if (accepted == crafted.getCount()) return true;
            if (accepted > 0) {
                // Unexpected partial acceptance: reverse this transaction.
                UUID frequency = conduit.activeFrequencyId();
                if (frequency != null) ReefFrequencyStorage.get(owner.serverLevel())
                        .undoDeposit(frequency, crafted.copyWithCount(1), accepted);
                return false;
            }
        }
        return false;
    }

    /** Pull the currently displayed storage page to the player's inventory. */
    private void withdrawVisiblePage(ServerPlayer owner) {
        if (owner.containerMenu != this || !stillValid(owner)) return;
        refresh(owner);
        var connections = authorizedStorage(owner);
        List<Entry> available = new ArrayList<>();
        int start = page * ITEMS_PER_PAGE;
        int end = Math.min(start + ITEMS_PER_PAGE, visible.size());
        if (expandedKey != null) {
            for(Entry variant:visible.subList(start,end))for(GroupEntry group:groups)if(group.key().equals(expandedKey))for(Entry entry:group.variants())if(ItemStack.isSameItemSameComponents(entry.sample(),variant.sample()))available.add(entry);
        } else {
            List<GroupEntry> matching = matchedGroups();
            for (int i = start; i < Math.min(end, matching.size()); i++)
                available.addAll(matching.get(i).variants());
        }
        // Bound the transfer to one visible page (not all stored networks).
        for (Entry entry : available) {
            OowooConduitBlockEntity conduit = connections.get(entry.frequency());
            if (conduit == null) continue;
            int quantity = entry.quantity();
            while (quantity > 0) {
                int fit = playerCapacity(owner, entry.sample());
                if (fit <= 0) break;
                int requested = Math.min(quantity, Math.min(fit, entry.sample().getMaxStackSize()));
                ItemStack taken = ReefStorageAccess.withdraw(owner, conduit, entry.sample(), requested);
                if (taken.isEmpty()) break;
                quantity -= taken.getCount();
                ItemStack overflow = taken.copy();
                owner.getInventory().add(overflow);
                if (!overflow.isEmpty()) ReefFrequencyStorage.get(owner.serverLevel())
                        .rollbackBulk(entry.frequency(), overflow.copyWithCount(1), overflow.getCount());
            }
        }
        owner.getInventory().setChanged();
        refresh(owner);
    }

    private void recomputeRecipe(ServerPlayer owner) {
        if (updatingRecipe) return;
        updatingRecipe = true;
        try {
            var input = craftingGrid.asCraftInput();
            var found = owner.serverLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, owner.serverLevel());
            ItemStack result = found.map(recipe -> recipe.value().assemble(input, owner.registryAccess()))
                    .orElse(ItemStack.EMPTY);
            currentCraftRecipe = found.map(recipe -> recipe.id()).orElse(null);
            craftingResult.setRecipeUsed(found.orElse(null));
            craftingResult.setItem(0, result);
            if(!bulkCrafting)super.broadcastChanges();
        } finally { updatingRecipe = false; }
    }

    @Override public void slotsChanged(net.minecraft.world.Container container) {
        if (container == craftingGrid && viewer instanceof ServerPlayer owner){if(!bulkCrafting)recomputeRecipe(owner);}
        else super.slotsChanged(container);
    }

    @Override public void removed(Player player) {
        stopMassCraft();
        super.removed(player);
        if (!player.level().isClientSide) clearContainer(player, craftingGrid);
    }

    private void openNative(ServerPlayer owner, int row) {
        var station = currentStation(owner, row);
        if (station == null || station.kind().cooks()) return;
        // For workstations with *session* inventories, vanilla menus are
        // authoritative for recipes, returns, XP and enchantment cost. Their
        // remote sessions keep the actual workstation block as their context.
        var level = owner.serverLevel();
        BlockPos position = station.pos();
        var kind = station.kind();
        if(kind==ReefDashboardNetwork.WorkstationKind.OOWOO_FURNACE||kind==ReefDashboardNetwork.WorkstationKind.OOWOO_BLAST_FURNACE){if(level.getBlockEntity(position) instanceof com.devaxo.templeoftheaxolotl.furnace.OowooFurnaceEntity f)f.openRemote(owner,dashboard);return;}
        owner.openMenu(new SimpleMenuProvider((id, inv, player) -> {
            ContainerLevelAccess access = ContainerLevelAccess.create(level, position);
            return switch (kind) {
                case CELESTIAL_GRINDSTONE -> level.getBlockEntity(position) instanceof CelestialGrindstoneEntity grind
                    ? new CelestialGrindstoneMenu(id,inv,grind,dashboard) : null;
                case COSMIC_BREWING -> level.getBlockEntity(position) instanceof com.devaxo.templeoftheaxolotl.brewing.CosmicBrewingEntity
                    ? new com.devaxo.templeoftheaxolotl.brewing.CosmicBrewingMenu(id,inv,position,dashboard) : null;
                case STONECUTTER -> new net.minecraft.world.inventory.StonecutterMenu(id, inv, access) {
                    @Override public boolean stillValid(Player p) {
                        return p instanceof ServerPlayer sp && ReefDashboardNetwork.canUseWorkstation(sp, dashboard, position, kind);
                    }
                };
                case GRINDSTONE -> new net.minecraft.world.inventory.GrindstoneMenu(id, inv, access) {
                    @Override public boolean stillValid(Player p) {
                        return p instanceof ServerPlayer sp && ReefDashboardNetwork.canUseWorkstation(sp, dashboard, position, kind);
                    }
                };
                case SMITHING -> new net.minecraft.world.inventory.SmithingMenu(id, inv, access) {
                    @Override public boolean stillValid(Player p) {
                        return p instanceof ServerPlayer sp && ReefDashboardNetwork.canUseWorkstation(sp, dashboard, position, kind);
                    }
                };
                case ANVIL -> new net.minecraft.world.inventory.AnvilMenu(id, inv, access) {
                    @Override public boolean stillValid(Player p) {
                        return p instanceof ServerPlayer sp && ReefDashboardNetwork.canUseWorkstation(sp, dashboard, position, kind);
                    }
                };
                default -> null;
            };
        }, Component.literal("Reef.IO Remote " + kind.label)), buf -> buf.writeBlockPos(position));
    }

    @Override public boolean stillValid(Player player) {
        if(wireless)return !(player instanceof ServerPlayer owner)||!networks(owner).isEmpty();
        return player.level().getBlockState(dashboard).getBlock() instanceof ReefDashboardBlock
                && player.distanceToSqr(dashboard.getX() + .5, dashboard.getY() + .5, dashboard.getZ() + .5) <= 64;
    }

    private List<ReefDashboardNetwork.Endpoint> networks(ServerPlayer owner) {
        if(!wireless)return ReefDashboardNetwork.connected(owner, dashboard);
        var result=new ArrayList<ReefDashboardNetwork.Endpoint>();
        for(var f:ReefFrequencyRegistry.get(owner.serverLevel()).forOwner(owner.getUUID())){var c=ReefWirelessAccess.verified(owner,f.noodleId());if(c!=null)result.add(new ReefDashboardNetwork.Endpoint(f.noodleId(),c.getBlockPos(),c.network().reefs().size(),0));}return result;
    }

    private OowooConduitBlockEntity conduitFor(ServerPlayer owner,ReefDashboardNetwork.Endpoint e){return wireless?ReefWirelessAccess.verified(owner,e.frequency()):owner.level().getBlockEntity(e.conduitPos()) instanceof OowooConduitBlockEntity c?c:null;}
    private void refresh(ServerPlayer owner) {
        if (!stillValid(owner)) return;
        refreshing = true;
        var endpoints = networks(owner);
        entries.clear();
        ReefFrequencyStorage storage = ReefFrequencyStorage.get((ServerLevel) owner.level());
        // Multiple active OowoO controllers can see the same physical Reef
        // through the shared cable component. Read each installed *drive slot*
        // once rather than calling snapshot(frequency) for every controller.
        // Its first authorized frequency remains the withdrawal route.
        Set<DriveLocation> visitedDrives = new HashSet<>();
        long usedBytes = 0L, capacityBytes = 0L;
        int usedTypes = 0, capacityTypes = 0;
        for (var endpoint : endpoints) {
            var conduit=conduitFor(owner,endpoint);if(conduit==null)continue;
            for (BlockPos reefPos : conduit.network().reefs()) {
                if (!(conduit.getLevel().getBlockEntity(reefPos) instanceof CoralReefBlockEntity reef)) continue;
                for (int socket = 0; socket < CoralReefBlockEntity.SOCKETS; socket++) {
                    ItemStack drive = reef.getDrive(socket);
                    ReefDriveTier tier = ReefDriveTier.of(drive);
                    if (tier == null || !ReefDriveStorage.canAccess(drive, owner.getUUID())) continue;
                    if (!visitedDrives.add(new DriveLocation(conduit.getLevel().dimension().location().toString(),reefPos.immutable(), socket))) continue;
                    capacityBytes += tier.byteCapacity();
                    capacityTypes += tier.uniqueTypes();
                    for (RepositoryItemGroups.Variant variant : ReefDriveStorage.contents(drive, owner.level().registryAccess())) {
                        if (variant.sample().isEmpty() || variant.quantity() <= 0) continue;
                        entries.add(new Entry(endpoint.frequency(), variant.sample().copyWithCount(1), variant.quantity()));
                        usedBytes += ReefDriveBudget.bytesPerItem(variant.sample()) * (long) variant.quantity();
                        usedTypes++;
                    }
                }
            }
        }
        Map<ExactKey, List<Entry>> grouped = new LinkedHashMap<>();
        for (Entry entry : entries) grouped.computeIfAbsent(new ExactKey(entry.sample().getItem()), k -> new ArrayList<>()).add(entry);
        groups.clear();
        for (var group : grouped.entrySet()) {
            long total = 0;
            for (Entry e : group.getValue()) total += e.quantity();
            groups.add(new GroupEntry(group.getKey(), group.getValue().get(0).sample(), (int)Math.min(Integer.MAX_VALUE, total), List.copyOf(group.getValue())));
        }
        // Sort collapsed groups, not individual network variants. A stable secondary
        // name order makes repeated refreshes deterministic and keeps click routing intact.
        java.util.Comparator<GroupEntry> byName = java.util.Comparator.comparing(
                g -> g.icon().getHoverName().getString().toLowerCase(java.util.Locale.ROOT));
        java.util.Comparator<GroupEntry> comparator = switch (sortMode) {
            case 1 -> java.util.Comparator.<GroupEntry, String>comparing(
                    g -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(g.icon().getItem()).getNamespace())
                    .thenComparing(byName);
            case 2 -> java.util.Comparator.<GroupEntry>comparingInt(GroupEntry::total).thenComparing(byName);
            case 3 -> java.util.Comparator.<GroupEntry, String>comparing(g ->
                    net.minecraft.core.registries.BuiltInRegistries.ITEM.wrapAsHolder(g.icon().getItem()).tags()
                        .map(t -> t.location().toString()).sorted().findFirst().orElse("~"))
                    .thenComparing(byName);
            default -> byName;
        };
        if (descending) comparator = comparator.reversed();
        groups.sort(comparator);
        if (expandedKey != null && !grouped.containsKey(expandedKey)) expandedKey = null;
        // Filtering is performed on the server so the visible slot indices and
        // authorization checks always refer to the same set of entries.
        List<GroupEntry> matchingGroups = new ArrayList<>();
        for (GroupEntry group : groups) {
            if (searchQuery.isEmpty() || group.variants().stream().anyMatch(v->v.sample().getHoverName().getString().toLowerCase(java.util.Locale.ROOT).contains(searchQuery))) matchingGroups.add(group);
        }
        visible.clear();
        if (expandedKey == null) {
            for (GroupEntry group : matchingGroups) visible.add(new Entry(group.variants().get(0).frequency(), group.icon(), group.total()));
        } else {
            visible.addAll(exactVariants(grouped.get(expandedKey)));
        }
        int maxPage = visible.isEmpty() ? 0 : (visible.size() - 1) / ITEMS_PER_PAGE;
        page = Math.min(page, maxPage);
        for (int i = 0; i < 54; i++) display.setItem(i, ItemStack.EMPTY);
        for (int i = 0; i < ITEMS_PER_PAGE && page * ITEMS_PER_PAGE + i < visible.size(); i++) {
            Entry entry = visible.get(page * ITEMS_PER_PAGE + i);
            ItemStack icon = entry.sample().copyWithCount(1);
            boolean collapsed = expandedKey == null;
            int variants = collapsed ? exactVariants(matchingGroups.get(page * ITEMS_PER_PAGE + i).variants()).size() : 1;
            icon.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                    Component.literal(entry.sample().getHoverName().getString() + " x" + entry.quantity() + (variants>1?" ["+variants+" variants >]":"")
                            )
                            .withStyle(style -> style.withItalic(false)));
            net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,icon,t->t.putInt("tota_reef_display_quantity",entry.quantity()));
            display.setItem(i, icon);
        }
        ItemStack previous = new ItemStack(Items.ARROW);
        previous.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Previous page").withStyle(style -> style.withItalic(false)));
        display.setItem(45, previous);
        if (expandedKey != null) {
            ItemStack back = new ItemStack(Items.BARRIER);
            back.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Back to grouped inventory").withStyle(style -> style.withItalic(false)));
            display.setItem(47, back);
        }
        // Totals were computed from those same unique installed drive slots.
        ItemStack status = new ItemStack(Items.BOOK);
        status.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                Component.literal("Reef.IO | Page " + (page + 1) + "/" + (maxPage + 1)
                        + " | " + endpoints.size() + " networks | " + groups.size() + " groups"
                        + " | Drives total: " + usedBytes + "/" + capacityBytes + " bytes, "
                        + usedTypes + "/" + capacityTypes + " types"
                        + (expandedKey == null ? "" : " | expanded")));
        display.setItem(49, status);
        ItemStack sortInfo = new ItemStack(Items.COMPASS);
        sortInfo.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                Component.literal("Sort: " + SORT_LABELS[sortMode] + (descending ? " (descending)" : " (ascending)"))
                        .withStyle(style -> style.withItalic(false)));
        display.setItem(50, sortInfo);
        ItemStack next = new ItemStack(Items.ARROW);
        next.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Next page").withStyle(style -> style.withItalic(false)));
        display.setItem(53, next);
        lastRevision = storage.revision();
        lastNetworkHash = endpoints.hashCode();
        super.broadcastChanges();
        refreshing = false;
    }

    @Override public void broadcastChanges() {
        if(bulkCrafting)return;
        if (!refreshing && viewer instanceof ServerPlayer owner && stillValid(owner)) {
            if (owner.containerMenu == this && !massCraftOutput.isEmpty()) runMassCraftBatch(owner);
            updateWorkshop(owner);
            var storage = ReefFrequencyStorage.get((ServerLevel) owner.level());
            if (storage.revision() != lastRevision || networks(owner).hashCode() != lastNetworkHash) {
                refresh(owner);
                return;
            }
        }
        super.broadcastChanges();
    }

    @Override public void clicked(int slotId, int button, ClickType type, Player player) {
        if (!(player instanceof ServerPlayer owner)) {
            // Display slots are server-controlled. Never predict their withdrawals.
            if (slotId >= 0 && slotId < 54) return;
            super.clicked(slotId, button, type, player);
            return;
        }
        if (!stillValid(owner)) return;
        // Any manual slot interaction cancels the queued operation before changing its inputs.
        stopMassCraft();
        if (!wireless && slotId == CRAFT_RESULT && type == ClickType.QUICK_MOVE) {
            craftOneStack(owner);
            return; // do not enter vanilla's repeated QUICK_MOVE loop
        }
        if (slotId >= 0 && slotId < 54) {
            if (slotId == 45) { page = Math.max(0, page - 1); refresh(owner); return; }
            if (slotId == 53) { page = Math.min(maxPage(), page + 1); refresh(owner); return; }
            if (slotId == 47 && expandedKey != null) { expandedKey = null; page = 0; refresh(owner); return; }
            if (slotId >= ITEMS_PER_PAGE) return;
            // Always refresh authorization and exact item data before a withdrawal.
            refresh(owner);
            int index = page * ITEMS_PER_PAGE + slotId;
            if (index >= visible.size()) return;
            if(expandedKey==null){var group=matchedGroups().get(index);if(exactVariants(group.variants()).size()>1){expandedKey=group.key();page=0;refresh(owner);return;}}
            Entry entry = visible.get(index);
            var connections=authorizedStorage(owner);
            // Shift-click a storage item to place one actual item directly into
            // the next empty crafting-grid slot. Never create a ghost copy.
            if (!wireless && type == ClickType.QUICK_MOVE) {
                for (int grid = 0; grid < 9; grid++) if (craftingGrid.getItem(grid).isEmpty()) {
                    ItemStack ingredient = ItemStack.EMPTY;
                    for(var conduit:connections.values()){ingredient=ReefStorageAccess.withdraw(owner,conduit,entry.sample(),1);if(!ingredient.isEmpty())break;}
                    if (!ingredient.isEmpty()) craftingGrid.setItem(grid, ingredient);
                    refresh(owner);
                    return;
                }
            }
            int requested = button == 1 ? 1 : entry.sample().getMaxStackSize();
            if (type == ClickType.QUICK_MOVE) requested = entry.sample().getMaxStackSize();
            // Determine space BEFORE extracting to prevent dropping or deleting overflow.
            int available = 0;
            for (ItemStack existing : owner.getInventory().items) {
                if (existing.isEmpty()) available += entry.sample().getMaxStackSize();
                else if (ItemStack.isSameItemSameComponents(existing, entry.sample()))
                    available += Math.max(0, existing.getMaxStackSize() - existing.getCount());
                if (available >= requested) break;
            }
            requested = Math.min(requested, available);
            if (requested > 0) {
                for(var conduit:connections.values()){if(requested<=0)break;
                ItemStack extracted = ReefStorageAccess.withdraw(owner, conduit, entry.sample(), requested);
                requested-=extracted.getCount();
                if (!extracted.isEmpty()) {
                    ItemStack remainder = extracted.copy();
                    owner.getInventory().add(remainder);
                    // In case inventory changed during action, put the remainder back.
                    if (!remainder.isEmpty()) {int returned=ReefStorageAccess.deposit(owner, conduit, remainder);remainder.shrink(returned);if(!remainder.isEmpty())owner.drop(remainder,false);}
                }}
            }
            refresh(owner);
            return;
        }
        // Player inventory works normally; deposit via cursor into the terminal is deliberately
        // disabled until transactional source-slot integration is complete.
        super.clicked(slotId, button, type, player);
    }

    /** Mouse wheel and buttons use the normal server-validated menu-button packet. */
    @Override public boolean clickMenuButton(Player player, int buttonId) {
        if (!(player instanceof ServerPlayer owner) || !stillValid(owner)) return false;
        if(wireless && ((buttonId>=300&&buttonId<=402)||(buttonId>=404&&buttonId<=MASS_CRAFT_BUTTON)))return false;
        if (buttonId == MASS_CRAFT_BUTTON) {
            if (massCraftOutput.isEmpty()) startMassCraft(owner); // one bounded request at a time
            return true;
        }
        if (buttonId == 400 || buttonId == 401 || buttonId == 402 || buttonId == 403
                || buttonId == 320 || buttonId == 321) stopMassCraft();
        if (buttonId == 0) page = Math.max(0, page - 1);
        else if (buttonId == 1) page = Math.min(maxPage(), page + 1);
        else if (buttonId == 2) { expandedKey = null; page = 0; }
        else if (buttonId == 3) { sortMode = (sortMode + 1) % SORT_LABELS.length; page = 0; }
        else if (buttonId == 4) { descending = !descending; page = 0; }
        else if (buttonId == 400) {
            workshopData.set(SHIFT_DESTINATION_DATA, shiftCraftToStorage() ? 0 : 1);
        } else if (buttonId == 401) {
            workshopData.set(AUTO_RESTOCK_DATA, autoRestock() ? 0 : 1);
        } else if (buttonId == 402) {
            clearCraftingGrid(owner);
            return true;
        } else if (buttonId == 403) {
            withdrawVisiblePage(owner);
            return true;
        } else if (buttonId >= 404 && buttonId <= 407) {
            var chests = ReefDashboardNetwork.connectedChests(owner, dashboard);
            if (chests.isEmpty()) return false;
            // Explicit absolute target: 405 OFF, 406 INPUT, 407 OUTPUT.
            // 404 (old cycling client) safely means OFF, never an intermediate OUTPUT.
            int requestedMode = buttonId == 404 ? 0 : buttonId - 405;
            for (var chest : chests) chest.setIoMode(requestedMode);
            workshopData.set(CHEST_IO_MODE_DATA, requestedMode);
            owner.displayClientMessage(Component.literal("Reef.IO chests: "
                    + (requestedMode == 1 ? "INPUT" : requestedMode == 2 ? "OUTPUT" : "OFF")
                    + " (" + chests.size() + " connected)"), true);
        }
        else if (buttonId >= 300 && buttonId < 310) {
            int requested = buttonId - 300;
            if (workshopData.get(2 + requested) <= 0) return false;
            // Clicking the currently open tab collapses the entire workstation
            // panel. A different tab opens its type and resets pagination.
            machineKind = (machineKind == requested ? -1 : requested);
            machinePage = 0;
        } else if (buttonId == 310) {
            if (machineKind < 0) return false;
            machinePage = Math.max(0, machinePage - 1);
        } else if (buttonId == 311) {
            if (machineKind < 0) return false;
            machinePage = Math.min(
                    Math.max(0, (workshopData.get(2 + machineKind) - 1) / MACHINE_ROWS), machinePage + 1);
        }
        else if (buttonId == 320 || buttonId == 321) {
            openNative(owner, buttonId - 320);
            return true;
        }
        else if (buttonId == 2000) {
            if (!searchQuery.isEmpty()) searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
            page = 0;
        } else if (buttonId == 2001) {
            searchQuery = "";
            page = 0;
        } else if (buttonId >= 1000 + 32 && buttonId <= 1000 + 126) {
            if (searchQuery.length() >= 40) return false;
            searchQuery += Character.toString((char) (buttonId - 1000)).toLowerCase(java.util.Locale.ROOT);
            page = 0;
        } else return false;
        if (buttonId >= 300 && buttonId <= 311) pinStations(owner);
        updateWorkshop(owner);
        refresh(owner);
        return true;
    }

    private static List<Entry> exactVariants(List<Entry> entries){
        List<Entry> result=new ArrayList<>();
        for(Entry e:entries){int index=-1;for(int i=0;i<result.size();i++)if(ItemStack.isSameItemSameComponents(result.get(i).sample(),e.sample())){index=i;break;}
            if(index<0)result.add(e);else{Entry old=result.get(index);result.set(index,new Entry(old.frequency(),old.sample(),(int)Math.min(Integer.MAX_VALUE,(long)old.quantity()+e.quantity())));}}
        return result;
    }
    private List<GroupEntry> matchedGroups() {
        List<GroupEntry> result = new ArrayList<>();
        for (GroupEntry group : groups) {
            if (searchQuery.isEmpty() || group.variants().stream().anyMatch(v->v.sample().getHoverName().getString().toLowerCase(java.util.Locale.ROOT).contains(searchQuery))) result.add(group);
        }
        return result;
    }

    private int maxPage() { return visible.isEmpty() ? 0 : (visible.size() - 1) / ITEMS_PER_PAGE; }

    /** Shift-click is one stack of FINISHED output, not one stack of recipe executions. */
    private void craftOneStack(ServerPlayer owner) {
        if (owner.containerMenu != this || !stillValid(owner) || !getCarried().isEmpty()) return;
        recomputeRecipe(owner);
        ItemStack sample = craftingResult.getItem(0).copy();
        if (sample.isEmpty()) return;
        ResourceLocation recipe = currentCraftRecipe;
        int remaining = sample.getMaxStackSize();
        boolean made = false;
        bulkCrafting = true;
        try {
            while (sameCraft(recipe, sample)) {
                int count = craftingResult.getItem(0).getCount();
                if (count > remaining || !craftOnce(owner)) break;
                remaining -= count;
                made = true;
            }
        } finally { bulkCrafting = false; }
        if (made) finishCraftBatch(owner);
    }

    private boolean sameCraft(ResourceLocation recipe, ItemStack sample) {
        ItemStack result = craftingResult.getItem(0);
        return recipe != null && recipe.equals(currentCraftRecipe) && !result.isEmpty()
                && result.getCount() == sample.getCount()
                && ItemStack.isSameItemSameComponents(result, sample);
    }

    /** Only consume ingredients after a full recipe yield fits the selected destination. */
    private boolean craftOnce(ServerPlayer owner) {
        ItemStack result = craftingResult.getItem(0).copy();
        if (result.isEmpty() || owner.containerMenu != this || !stillValid(owner)) return false;
        if (shiftCraftToStorage()) {
            if (!depositCraftOutput(owner, result)) return false;
        } else {
            if (playerCapacity(owner, result) < result.getCount()) return false;
            ItemStack remaining = result.copy();
            owner.getInventory().add(remaining);
            if (!remaining.isEmpty()) owner.drop(remaining, false);
        }
        Slot source = slots.get(CRAFT_RESULT);
        // Remove the virtual result through ResultSlot, retaining vanilla crafting hooks.
        source.remove(result.getCount());
        source.onTake(owner, result);
        if (!autoRestock()) recomputeRecipe(owner);
        return true;
    }

    private void finishCraftBatch(ServerPlayer owner) {
        owner.getInventory().setChanged();
        refresh(owner);
    }

    private void stopMassCraft() {
        massCraftOutput = ItemStack.EMPTY;
        massCraftRecipe = null;
        massCraftRemaining = 0;
    }

    private void startMassCraft(ServerPlayer owner) {
        if (wireless || owner.containerMenu != this || !stillValid(owner) || !getCarried().isEmpty()) return;
        recomputeRecipe(owner);
        ItemStack output = craftingResult.getItem(0).copy();
        if (output.isEmpty() || currentCraftRecipe == null) return;
        // Ten stacks of finished output per request; indivisible recipe yields
        // that would cross this limit are not crafted.
        massCraftRemaining = (long) MASS_CRAFT_STACKS * output.getMaxStackSize();
        massCraftRecipe = currentCraftRecipe;
        massCraftOutput = output;
        runMassCraftBatch(owner);
    }

    /** Continue across normal menu broadcasts, at most once per server tick. */
    private void runMassCraftBatch(ServerPlayer owner) {
        if (massCraftOutput.isEmpty()) return;
        if (owner.containerMenu != this || !stillValid(owner) || !getCarried().isEmpty()) {
            stopMassCraft();
            return;
        }
        long tick = owner.serverLevel().getGameTime();
        if (tick == lastMassCraftTick) return;
        lastMassCraftTick = tick;
        recomputeRecipe(owner);
        boolean made = false;
        long started = System.nanoTime();
        bulkCrafting = true;
        try {
            for (int i = 0; i < MASS_CRAFTS_PER_TICK; i++) {
                if (massCraftRemaining < massCraftOutput.getCount()
                        || !sameCraft(massCraftRecipe, massCraftOutput) || !craftOnce(owner)) {
                    stopMassCraft();
                    break;
                }
                made = true;
                massCraftRemaining -= massCraftOutput.getCount();
                if (massCraftRemaining < massCraftOutput.getCount()
                        || !sameCraft(massCraftRecipe, massCraftOutput)) {
                    stopMassCraft();
                    break;
                }
                if (System.nanoTime() - started >= MASS_CRAFT_NANOS) break;
            }
        } finally { bulkCrafting = false; }
        if (made) finishCraftBatch(owner);
    }

    /**
     * Route shift-click by real slot type, never treat a virtual craft result
     * as an item that can be shrunk without consuming ingredients.
     */
    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (!(player instanceof ServerPlayer owner) || owner.containerMenu != this
                || !stillValid(owner)) return ItemStack.EMPTY;
        if (index < 54 || index >= slots.size()) return ItemStack.EMPTY;
        Slot source = slots.get(index);
        if (!source.hasItem()) return ItemStack.EMPTY;
        ItemStack original = source.getItem();
        ItemStack sample = original.copy();

        if (index == CRAFT_RESULT) {
            stopMassCraft();
            craftOneStack(owner);
            return ItemStack.EMPTY; // never invite a second vanilla quick-move iteration
        }

        // Shift-clicking a crafting input returns it to the inventory rather
        // than accidentally depositing it into storage (or deleting a result).
        if (index >= CRAFT_INPUT_START && index < CRAFT_RESULT) {
            ItemStack remainder = original.copy();
            owner.getInventory().add(remainder);
            int returned = original.getCount() - remainder.getCount();
            if (returned <= 0) return ItemStack.EMPTY;
            original.shrink(returned);
            source.setChanged();
            recomputeRecipe(owner);
            return sample;
        }

        // Live machine slots should never be bulk-deposited by their mirror.
        if (index >= REMOTE_START) return ItemStack.EMPTY;

        // Existing player shift-click = deposit stack to authorized storage.
        int remaining = original.getCount();
        for (var conduit : authorizedStorage(owner).values()) {
            if (remaining <= 0) break;
            remaining -= ReefStorageAccess.depositBulk(owner, conduit,
                    sample.copyWithCount(1), remaining);
        }
        int deposited = original.getCount() - remaining;
        if (deposited <= 0) return ItemStack.EMPTY;
        original.shrink(deposited);
        source.setChanged();
        refresh(owner);
        return sample;
    }
}
