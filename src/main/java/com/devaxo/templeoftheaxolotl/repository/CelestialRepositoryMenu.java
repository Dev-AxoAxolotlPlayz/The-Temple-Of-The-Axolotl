package com.devaxo.templeoftheaxolotl.repository;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.Container;
import net.minecraft.world.item.enchantment.Enchantments;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.TransientCraftingContainer;

/** Bulk counts live only in the persistent repository, never in client ItemStacks. */
public final class CelestialRepositoryMenu extends AbstractContainerMenu {
    private long lastRepositoryRevision = Long.MIN_VALUE;
    private final SimpleContainer display = new SimpleContainer(CelestialRepository.TYPES);
    private final int[] counts = new int[CelestialRepository.TYPES];
    private final Inventory inventory;
    // Server-authoritative embedded workstation inventories.
    private final CraftingContainer craft = new TransientCraftingContainer(this, 3, 3);
    private final ResultContainer craftResult = new ResultContainer();
    private final SimpleContainer repair = new SimpleContainer(1);
    private final SimpleContainer repairResult = new SimpleContainer(1);
    private boolean updatingCraft = false;
    private boolean updatingRepair = false;
    private int craftEnabled = 0, repairEnabled = 0;
    public boolean hasCrafting() { return craftEnabled != 0; }
    public boolean hasAnvil() { return repairEnabled != 0; }
    private boolean hasModule(ServerPlayer p, int slot, net.minecraft.world.item.Item item) {
        return com.devaxo.templeoftheaxolotl.compass.TempleHudModules.getSlot(p, slot).is(item);
    }

    private int logisticsEquipped = 0, logisticsInbound = 1, logisticsOutbound = 0;
    private int logisticsRadius = 16, magnetMode = 0, logisticsPanel = 0;
    public boolean hasLogistics() { return logisticsEquipped != 0; }
    public boolean logisticsPanel() { return logisticsPanel != 0; }
    public boolean logisticsInbound() { return logisticsInbound != 0; }
    public boolean logisticsOutbound() { return logisticsOutbound != 0; }
    public int logisticsRadius() { return logisticsRadius; }
    public int magnetMode() { return magnetMode; }
    // Filtered views are virtual: never rearrange or rewrite physical storage.
    private int pantryMode;
    public boolean pantry(){return pantryMode!=0;}
    private int activeFilter = 0; // 0 all, 1 ore, 2 equipment, 3 mob drop, 4 other
    private final int[] visiblePhysicalPage = new int[CelestialRepository.TYPES];
    private final int[] visiblePhysicalIndex = new int[CelestialRepository.TYPES];
    private final int[] visibleVariantIndex = new int[CelestialRepository.TYPES];
    private final int[] groupVariants = new int[CelestialRepository.TYPES];
    private final int[] selectedVariant = new int[CelestialRepository.TYPES];
    public int variantCount(int slot) { return groupVariants[slot]; }
    // The expanded page is a virtual view. It never moves or repacks saved items.
    private int expandedPhysicalPage = -1, expandedPhysicalIndex = -1, expandedVariantPage = 0;
    private RepositoryItemGroups.Key expandedKey;
    private int expandedMode = 0, expandedPageCount = 1;
    public boolean showingVariants() { return expandedMode != 0; }
    public int displayedPage() { return showingVariants() ? expandedVariantPage : activePage; }
    private RepositoryItemGroups.Group expandedGroup(ServerPlayer player) {
        if (expandedPhysicalPage < 0 || expandedPhysicalIndex < 0) return null;
        var groups = CelestialRepository.readGroups(player, expandedPhysicalPage);
        if (expandedPhysicalIndex >= groups.size()) return null;
        var group = groups.get(expandedPhysicalIndex);
        return group.key().equals(expandedKey) ? group : null;
    }
    private void closeExpansion() {
        expandedPhysicalPage = -1; expandedPhysicalIndex = -1;
        expandedVariantPage = 0; expandedMode = 0; expandedPageCount = 1;
        expandedKey = null;
    }

    private int filteredPageCount = 1;
    public int activeFilter() { return activeFilter; }
    private record Location(int page, int index, CelestialRepository.Entry entry) {}
    private java.util.List<Location> frozenOrdering;
    private boolean shiftHeld, bulkCrafting;
    private java.util.List<Location> matching(ServerPlayer player) {
        java.util.ArrayList<Location> matches = new java.util.ArrayList<>();
        for (int page = 0; page < CelestialRepository.pages(player); page++) {
            var groups = CelestialRepository.readGroups(player, page);
            for (int index = 0; index < groups.size(); index++) {
                var group = groups.get(index);
                if (RepositoryCategories.matches(group.variants().get(0).sample(), activeFilter)) {
                    var v = group.variants().get(0);
                    int found=-1;
                    if(group.variants().size()==1)for(int k=0;k<matches.size();k++){var old=matches.get(k);if(ItemStack.isSameItemSameComponents(old.entry().sample(),v.sample())&&CelestialRepository.readGroups(player,old.page()).get(old.index()).variants().size()==1){found=k;break;}}
                    if(found<0)matches.add(new Location(page,index,new CelestialRepository.Entry(v.sample(),group.used())));
                    else{var old=matches.get(found);matches.set(found,new Location(old.page(),old.index(),new CelestialRepository.Entry(old.entry().sample(),old.entry().quantity()+group.used())));}
                }
            }
        }
        matches.sort(java.util.Comparator.comparingInt((Location loc)->loc.entry().quantity()).reversed());
        if(frozenOrdering!=null){var ordered=new java.util.ArrayList<Location>();for(var old:frozenOrdering){Location found=null;if(old!=null){for(var next:matches)if(ItemStack.isSameItemSameComponents(old.entry().sample(),next.entry().sample())){found=next;break;}if(found!=null)matches.remove(found);}ordered.add(found);}ordered.addAll(matches);frozenOrdering=ordered;return ordered;}
        return matches;
    }
    private int activePage = 0;
    private int moduleEquipped = 0;
    private int upgradeLevel;
    public int upgradeLevel(){return upgradeLevel;}
    public int activePage() { return activePage; }
    public int tier() { return moduleEquipped; }
    public boolean hasSecondPage() { return moduleEquipped != 0; }
    public int pageCount() { return showingVariants() ? expandedPageCount : filteredPageCount; }
    private boolean equipped(ServerPlayer player) { return CelestialRepository.pages(player) > 0; }

    private boolean oxygenView;
    public void setOxygenView(boolean value) { oxygenView = value; }
    public static final int PLAYER_X = 155;

    public CelestialRepositoryMenu(int id, Inventory inventory) {
        super(CelestialRepositoryMenuTypes.REPOSITORY.get(), id);
        this.inventory = inventory;
        addDataSlot(new DataSlot(){public int get(){return upgradeLevel;}public void set(int v){upgradeLevel=v;}});
        addDataSlot(new DataSlot(){public int get(){return pantryMode;}public void set(int n){pantryMode=n;}});
        for (int i = 0; i < CelestialRepository.TYPES; i++) {
            final int index = i;
            addSlot(new Slot(display, i, 8 + (i % 7) * 18, 26 + (i / 7) * 18) {
                @Override public boolean isActive() { return !oxygenView; }
                @Override public boolean mayPickup(Player player) { return false; }
                @Override public boolean mayPlace(ItemStack stack) { return false; }
                @Override public boolean allowModification(Player player) { return false; }
            });
            addDataSlot(new DataSlot() {
                @Override public int get() { return counts[index]; }
                @Override public void set(int value) { counts[index] = value; }
            });
            addDataSlot(new DataSlot() {
                @Override public int get() { return groupVariants[index]; }
                @Override public void set(int value) { groupVariants[index] = value; }
            });
        }
        addDataSlot(new DataSlot() {
            @Override public int get() { return expandedMode; }
            @Override public void set(int value) { expandedMode = value; }
        });
        addDataSlot(new DataSlot() {
            @Override public int get() { return expandedVariantPage; }
            @Override public void set(int value) { expandedVariantPage = value; }
        });
        addDataSlot(new DataSlot() {
            @Override public int get() { return expandedPageCount; }
            @Override public void set(int value) { expandedPageCount = value; }
        });
        addDataSlot(new DataSlot() {
            @Override public int get() { return activeFilter; }
            @Override public void set(int value) { activeFilter = value; }
        });
        addDataSlot(new DataSlot() {
            @Override public int get() { return filteredPageCount; }
            @Override public void set(int value) { filteredPageCount = value; }
        });
        addDataSlot(new DataSlot() {
            @Override public int get() { return activePage; }
            @Override public void set(int value) { activePage = value; }
        });
        addDataSlot(new DataSlot() {
            @Override public int get() { return moduleEquipped; }
            @Override public void set(int value) { moduleEquipped = value; }
        });
        addDataSlot(new DataSlot() {
            @Override public int get() { return craftEnabled; }
            @Override public void set(int v) { craftEnabled = v; }
        });
        addDataSlot(new DataSlot() {
            @Override public int get() { return repairEnabled; }
            @Override public void set(int v) { repairEnabled = v; }
        });
        for (int field = 0; field < 6; field++) {
            final int index = field;
            addDataSlot(new DataSlot() {
                @Override public int get() { return switch (index) {
                    case 0 -> logisticsEquipped; case 1 -> logisticsInbound;
                    case 2 -> logisticsOutbound; case 3 -> logisticsRadius;
                    case 4 -> magnetMode; default -> logisticsPanel;
                }; }
                @Override public void set(int v) { switch (index) {
                    case 0 -> logisticsEquipped = v; case 1 -> logisticsInbound = v;
                    case 2 -> logisticsOutbound = v; case 3 -> logisticsRadius = v;
                    case 4 -> magnetMode = v; default -> logisticsPanel = v;
                } }
            });
        }
        // Workstations occupy the empty upper-right region.
        for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++)
            addSlot(new Slot(craft, c + r * 3, 159 + c * 18, 27 + r * 18) {
                @Override public boolean mayPlace(ItemStack stack) { return craftEnabled != 0; }
            });
        // Use Minecraft's real crafting result slot. Its onTake implementation
        // consumes each ingredient and handles recipe remainder items.
        // A plain Slot does not provide those crafting semantics.
        addSlot(new ResultSlot(inventory.player, craft, craftResult, 0, 229, 45) {
            @Override public boolean mayPickup(Player player) {
                return craftEnabled != 0 && super.mayPickup(player);
            }
            @Override public void onTake(Player player, ItemStack stack) {
                super.onTake(player, stack);
                if(player instanceof ServerPlayer p && com.devaxo.templeoftheaxolotl.compass.TempleHudModules.getSlot(p,5).is(net.minecraft.world.item.Items.CRAFTING_TABLE)) com.devaxo.templeoftheaxolotl.quest.QuestProgress.signal(p,12);
            }
        });
        addSlot(new Slot(repair, 0, 277, 29) {
            @Override public boolean mayPlace(ItemStack stack) { return repairEnabled != 0 && stack.isDamageableItem(); }
        });
        addSlot(new Slot(repairResult, 0, 277, 65) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
            @Override public boolean mayPickup(Player player) { return repairEnabled != 0 && super.mayPickup(player); }
            @Override public void onTake(Player player, ItemStack stack) {
                super.onTake(player, stack);
                if (player instanceof ServerPlayer server) {
                    ItemStack original = repair.getItem(0);
                    if (!original.isEmpty() && original.isDamageableItem()) {
                        int cost = Math.max(1, original.getDamageValue() - stack.getDamageValue());
                        if (hasMending(server, original)) cost = (cost + 1) / 2;
                        int available = server.totalExperience;
                        if (!server.getAbilities().instabuild) server.giveExperiencePoints(-Math.min(cost, available));
                        repair.setItem(0, ItemStack.EMPTY);
                        repairResult.setItem(0, ItemStack.EMPTY);
                    }
                }
            }
        });
        // Full 3x9 inventory and hotbar beside the 7x8 bulk repository.
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inventory, col + row * 9 + 9, PLAYER_X + col * 18, 104 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col, PLAYER_X + col * 18, 162));
        if (inventory.player instanceof ServerPlayer server) refresh(server);
    }

    private void refresh(ServerPlayer player) {
        moduleEquipped = CelestialRepository.tier(player);upgradeLevel=CelestialRepository.upgrade(player);
        if (moduleEquipped >= 4) CelestialRepository.consolidate(player);
        logisticsEquipped = hasModule(player, 7, com.devaxo.templeoftheaxolotl.item.ModItems.LOGISTICS_MAESTRO.get()) ? 1 : 0;
        logisticsInbound = com.devaxo.templeoftheaxolotl.entity.ClucklesLogistics.inbound(player) ? 1 : 0;
        logisticsOutbound = com.devaxo.templeoftheaxolotl.entity.ClucklesLogistics.outbound(player) ? 1 : 0;
        logisticsRadius = com.devaxo.templeoftheaxolotl.entity.ClucklesLogistics.radius(player);
        magnetMode = com.devaxo.templeoftheaxolotl.entity.ClucklesLogistics.magnetMode(player);
        craftEnabled = hasModule(player, 5, Items.CRAFTING_TABLE) ? 1 : 0;
        repairEnabled = hasModule(player, 6, com.devaxo.templeoftheaxolotl.item.ModItems.CELESTIAL_ANVIL.get()) ? 1 : 0;
        updateCraft(player);
        updateRepair(player);
        RepositoryItemGroups.Group expanded = expandedMode != 0 ? expandedGroup(player) : null;
        if (expandedMode != 0 && expanded == null) closeExpansion();
        if(pantry()){if(!shiftHeld)GluttonousPantry.compact(player);var foods=GluttonousPantry.read(player);filteredPageCount=1;for(int i=0;i<CelestialRepository.TYPES;i++){var food=foods[i];visiblePhysicalPage[i]=-1;visiblePhysicalIndex[i]=-1;visibleVariantIndex[i]=0;groupVariants[i]=0;counts[i]=food==null?0:food.count();display.setItem(i,food==null?ItemStack.EMPTY:food.sample().copy());}} else if (expanded != null) {
            expandedPageCount = Math.max(1, (expanded.variants().size() + CelestialRepository.TYPES - 1) / CelestialRepository.TYPES);
            expandedVariantPage = Math.min(expandedVariantPage, expandedPageCount - 1);
            for (int i = 0; i < CelestialRepository.TYPES; i++) {
                int variantIndex = expandedVariantPage * CelestialRepository.TYPES + i;
                if (variantIndex < expanded.variants().size()) {
                    var variant = expanded.variants().get(variantIndex);
                    visiblePhysicalPage[i] = expandedPhysicalPage;
                    visiblePhysicalIndex[i] = expandedPhysicalIndex;
                    visibleVariantIndex[i] = variantIndex;
                    groupVariants[i] = 1;
                    counts[i] = variant.quantity();
                    display.setItem(i, variant.sample().copy());
                } else {
                    visiblePhysicalPage[i] = -1;
                    visiblePhysicalIndex[i] = -1;
                    visibleVariantIndex[i] = 0;
                    groupVariants[i] = 0;
                    counts[i] = 0;
                    display.setItem(i, ItemStack.EMPTY);
                }
            }
        } else {
            java.util.List<Location> filtered = matching(player);
            filteredPageCount = Math.max(1, (filtered.size() + CelestialRepository.TYPES - 1) / CelestialRepository.TYPES);
            if (activePage >= pageCount()) activePage = 0;
            var physical = activeFilter == 0 ? CelestialRepository.readGroups(player, activePage) : java.util.List.<RepositoryItemGroups.Group>of();
            for (int i = 0; i < CelestialRepository.TYPES; i++) {
                Location location = null;
                if (activePage * CelestialRepository.TYPES + i < filtered.size())
                    location = filtered.get(activePage * CelestialRepository.TYPES + i);
                if (location != null) {
                    visiblePhysicalPage[i] = location.page();
                    visiblePhysicalIndex[i] = location.index();
                    var group = CelestialRepository.readGroups(player, location.page()).get(location.index());
                    int v = Math.floorMod(selectedVariant[i], group.variants().size());
                    visibleVariantIndex[i] = v;
                    groupVariants[i] = group.variants().size();
                    display.setItem(i, group.variants().get(v).sample().copy());
                    counts[i] = location.entry().quantity();
                } else {
                    visiblePhysicalPage[i] = -1;
                    visiblePhysicalIndex[i] = -1;
                    display.setItem(i, ItemStack.EMPTY);
                    counts[i] = 0;
                    visibleVariantIndex[i] = 0;
                    groupVariants[i] = 0;
                }
            }
        }
        lastRepositoryRevision = CelestialRepository.revision(player);
        broadcastFullState();
    }

    private static boolean hasMending(ServerPlayer player, ItemStack stack) {
        var holder = player.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
            .getOrThrow(Enchantments.MENDING);
        return stack.getOrDefault(net.minecraft.core.component.DataComponents.ENCHANTMENTS, net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY).getLevel(holder) > 0;
    }
    private void updateCraft(ServerPlayer player) {
        if (updatingCraft) return;
        updatingCraft = true;
        ItemStack output = ItemStack.EMPTY;
        if (craftEnabled != 0) {
            var input = craft.asCraftInput();
            var match = player.serverLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, player.serverLevel());
            if (match.isPresent()) output = match.get().value().assemble(input, player.registryAccess());
        }
        craftResult.setItem(0, output);
        updatingCraft = false;
    }
    private void updateRepair(ServerPlayer player) {
        if (updatingRepair) return;
        updatingRepair = true;
        ItemStack input = repair.getItem(0);
        ItemStack output = ItemStack.EMPTY;
        if (repairEnabled != 0 && input.isDamageableItem() && input.isDamaged()) {
            int available = player.getAbilities().instabuild ? Integer.MAX_VALUE : player.totalExperience;
            int durability = hasMending(player, input) ? available * 2 : available;
            if (durability > 0) {
                output = input.copy();
                output.setDamageValue(Math.max(0, input.getDamageValue() - durability));
            }
        }
        repairResult.setItem(0, output);
        updatingRepair = false;
    }
    @Override public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (inventory != null && inventory.player instanceof ServerPlayer player) {
            if (container == craft && !bulkCrafting) updateCraft(player);
            if (container == repair) updateRepair(player);
        }
    }
    @Override public void broadcastChanges() {
        if(bulkCrafting)return;
        if (inventory.player instanceof ServerPlayer server
                && lastRepositoryRevision != CelestialRepository.revision(server)) {
            refresh(server);
        }
        super.broadcastChanges();
    }
    @Override public void removed(Player player) {
        super.removed(player);
        if (player instanceof ServerPlayer server) {
            for (int i = 0; i < 9; i++) {
                ItemStack stack = craft.removeItemNoUpdate(i);
                if (!stack.isEmpty() && !server.getInventory().add(stack)) server.drop(stack, false);
            }
            ItemStack stack = repair.removeItemNoUpdate(0);
            if (!stack.isEmpty() && !server.getInventory().add(stack)) server.drop(stack, false);
        }
    }
    @Override public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof ServerPlayer server) || server.containerMenu != this) return false;
        if(id==26){shiftHeld=true;if(frozenOrdering==null&&!pantry())frozenOrdering=matching(server);return true;}
        if(id==27){shiftHeld=false;frozenOrdering=null;GluttonousPantry.compact(server);refresh(server);return true;}
        if(id==28){
            if(pantry()){
                for(var e:GluttonousPantry.read(server)){if(e==null)continue;int accepted=depositAny(server,e.sample().copyWithCount(e.count()));if(accepted>0)GluttonousPantry.takeMatching(server,e.sample(),accepted);}
            }else{
                for(int pg=0;pg<CelestialRepository.pages(server);pg++)for(var e:CelestialRepository.readPage(server,pg))if(GluttonousPantry.edible(server,e.sample())){int accepted=GluttonousPantry.insert(server,-1,e.sample().copyWithCount(e.quantity()));if(accepted>0)CelestialRepository.takeMatching(server,e.sample(),accepted);}
            }
            if(!shiftHeld)GluttonousPantry.compact(server);refresh(server);return true;
        }
        if(id==25){pantryMode=pantry()?0:1;closeExpansion();activePage=0;refresh(server);return true;}
        if(pantry()&&id>=20&&id<=24){pantryMode=0;}
        if(pantry()&&(id==7||id==1||id==8))return false;
        if (id == 9 && showingVariants()) { closeExpansion(); refresh(server); return true; }
        if (id >= 100 && id < 100 + CelestialRepository.TYPES && equipped(server)) {
            if (showingVariants()) { closeExpansion(); refresh(server); return true; }
            int slot = id - 100;
            if (visiblePhysicalPage[slot] < 0) return false;
            var groups = CelestialRepository.readGroups(server, visiblePhysicalPage[slot]);
            if (visiblePhysicalIndex[slot] >= groups.size()) return false;
            var group = groups.get(visiblePhysicalIndex[slot]);
            if (group.variants().size() < 2) return false;
            expandedPhysicalPage = visiblePhysicalPage[slot];
            expandedPhysicalIndex = visiblePhysicalIndex[slot];
            expandedKey = group.key();
            expandedVariantPage = 0;
            expandedMode = 1;
            refresh(server); return true;
        }
        if (id == 7 && equipped(server) && server.containerMenu == this) {
            for (int i=9;i<36;i++) {
                ItemStack stack=inventory.getItem(i);
                if(stack.isEmpty()) continue;
                if(GluttonousPantry.matches(server,stack))stack.shrink(GluttonousPantry.insert(server,-1,stack));
                if(stack.isEmpty()){inventory.setItem(i,ItemStack.EMPTY);continue;}
                int destination = activeFilter == 0 && !showingVariants() ? Math.min(activePage, CelestialRepository.pages(server) - 1) : 0;
                stack.shrink(CelestialRepository.insertPage(server,destination,stack));
                for(int page=0;page<CelestialRepository.pages(server) && !stack.isEmpty();page++) {
                    if(page!=destination) stack.shrink(CelestialRepository.insertPage(server,page,stack));
                }
                if(stack.isEmpty()) inventory.setItem(i,ItemStack.EMPTY);
            }
            inventory.setChanged(); refresh(server); broadcastChanges(); return true;
        }
        if (id >= 20 && id <= 24 && equipped(server)) {
            closeExpansion();
            activeFilter = id - 20; frozenOrdering=null;
            activePage = 0;
            refresh(server);
            return true;
        }
        if (id == 8 && equipped(server)) { if (showingVariants()) expandedVariantPage = (expandedVariantPage + pageCount() - 1) % pageCount(); else activePage = (activePage + pageCount() - 1) % pageCount(); refresh(server); return true; }
        if (id == 1 && equipped(server)) { if (showingVariants()) expandedVariantPage = (expandedVariantPage + 1) % pageCount(); else activePage = (activePage + 1) % pageCount(); refresh(server); return true; }
        if (id == 2 && logisticsEquipped != 0) { logisticsPanel = 1 - logisticsPanel; refresh(server); return true; }
        if (id == 3 && logisticsEquipped != 0) { com.devaxo.templeoftheaxolotl.entity.ClucklesLogistics.toggleInbound(server); refresh(server); return true; }
        if (id == 4 && logisticsEquipped != 0) { com.devaxo.templeoftheaxolotl.entity.ClucklesLogistics.toggleOutbound(server); refresh(server); return true; }
        if (id == 5 && logisticsEquipped != 0) { com.devaxo.templeoftheaxolotl.entity.ClucklesLogistics.cycleRadius(server); refresh(server); return true; }
        if (id == 6) { com.devaxo.templeoftheaxolotl.entity.ClucklesLogistics.cycleMagnet(server); refresh(server); return true; }
        return false;
    }

    /**
     * Server-authoritative recipe fill. Only the open Repository menu may call it.
     * The recipe id is resolved on the server; clients never dictate extracted stacks.
     * We preflight the whole recipe before modifying either inventory or bulk storage.
     */
    public boolean fillFromBulk(ServerPlayer player, net.minecraft.resources.ResourceLocation recipeId,boolean maxTransfer) {
        if (player.containerMenu != this || !hasModule(player, 5, Items.CRAFTING_TABLE)) return false;
        var holder = player.serverLevel().getRecipeManager().byKey(recipeId);
        if (holder.isEmpty() || !(holder.get().value() instanceof CraftingRecipe recipe)) return false;
        // Existing grid contents are left untouched; this prevents loss of remainder items.
        for (int i = 0; i < 9; i++) if (!craft.getItem(i).isEmpty()) return false;
        var ingredients = recipe.getIngredients();
        if (ingredients.size() > 9) return false;
        int width = recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe shaped ? shaped.getWidth() : 3;
        int height = recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe shaped ? shaped.getHeight() : 3;
        if (width > 3 || height > 3) return false;
        // Reserve from a local copy of the complete supply, so duplicate ingredients
        // cannot accidentally consume the same single stored item twice.
        java.util.ArrayList<ItemStack> samples = new java.util.ArrayList<>();
        java.util.ArrayList<Integer> available = new java.util.ArrayList<>();
        for(int page=0;page<CelestialRepository.pages(player);page++)for(var entry:CelestialRepository.readPage(player,page))mergeSupply(samples,available,entry.sample(),entry.quantity());
        for(var e:GluttonousPantry.read(player))if(e!=null)mergeSupply(samples,available,e.sample(),e.count());
        for(int i=0;i<36;i++){var stack=player.getInventory().getItem(i);if(!stack.isEmpty())mergeSupply(samples,available,stack,stack.getCount());}
        int[] selected = new int[9];
        java.util.Arrays.fill(selected, -1);
        int[] targets = new int[9];
        for (int i = 0; i < ingredients.size(); i++) {
            int target = recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe
                    ? (i / width) * 3 + (i % width) : i;
            if (target >= 9) return false;
            targets[i] = target;
        }
        int batches=1;
        if(maxTransfer){int low=1,high=64;while(low<=high){int mid=(low+high)/2;if(reserveIngredients(ingredients,0,samples,new java.util.ArrayList<>(available),selected,mid,new int[]{20000})){batches=mid;low=mid+1;}else high=mid-1;}}
        if(!reserveIngredients(ingredients,0,samples,new java.util.ArrayList<>(available),selected,batches,new int[]{20000}))return false;
        // Verify the chosen variants actually match the recipe in the 3x3 grid.
        var proposed = new net.minecraft.world.item.ItemStack[9];
        java.util.Arrays.fill(proposed, ItemStack.EMPTY);
        for (int i = 0; i < ingredients.size(); i++) {
            if (selected[i] >= 0) {
                proposed[targets[i]] = samples.get(selected[i]).copyWithCount(batches);
            }
        }
        var input = net.minecraft.world.item.crafting.CraftingInput.of(3, 3, java.util.Arrays.asList(proposed));
        if (!recipe.matches(input, player.serverLevel())) return false;
        // All source checks passed. Extract exact item+component variants; if an
        // unexpected shortage appears, refuse to populate the grid.
        java.util.ArrayList<ItemStack> extracted=new java.util.ArrayList<>();
        for(int i=0;i<ingredients.size();i++){
            int source=selected[i];if(source<0){extracted.add(ItemStack.EMPTY);continue;}
            ItemStack sample=samples.get(source);int remaining=batches;
            for(int slot=0;slot<36&&remaining>0;slot++){
                ItemStack stack=player.getInventory().getItem(slot);
                if(!stack.isEmpty()&&ItemStack.isSameItemSameComponents(stack,sample)){int n=Math.min(remaining,stack.getCount());stack.shrink(n);remaining-=n;}
            }
            remaining-=CelestialRepository.takeMatching(player,sample,remaining);
            remaining-=GluttonousPantry.takeMatching(player,sample,remaining);
            extracted.add(sample.copyWithCount(batches-remaining));
            if(remaining>0){for(var returned:extracted){if(returned.isEmpty())continue;player.getInventory().add(returned);for(int page=0;page<CelestialRepository.pages(player)&&!returned.isEmpty();page++)returned.shrink(CelestialRepository.insertPage(player,page,returned));if(!returned.isEmpty())player.drop(returned,false);}refresh(player);return false;}
        }
        for(int i=0;i<extracted.size();i++)if(!extracted.get(i).isEmpty())craft.setItem(targets[i],extracted.get(i));
        player.getInventory().setChanged();
        updateCraft(player);
        refresh(player);
        return true;
    }

    private static void mergeSupply(java.util.List<ItemStack> samples,java.util.List<Integer> counts,ItemStack stack,int count){for(int i=0;i<samples.size();i++)if(ItemStack.isSameItemSameComponents(samples.get(i),stack)){counts.set(i,(int)Math.min(Integer.MAX_VALUE,(long)counts.get(i)+count));return;}samples.add(stack.copyWithCount(1));counts.add(count);}
    private static boolean reserveIngredients(java.util.List<net.minecraft.world.item.crafting.Ingredient> ingredients,
                                              int index, java.util.List<ItemStack> samples,
                                              java.util.List<Integer> counts, int[] selected,int batches,int[] budget) {
        if(--budget[0]<0)return false;
        if (index == ingredients.size()) return true;
        var ingredient = ingredients.get(index);
        if (ingredient.isEmpty()) {
            selected[index] = -1;
            return reserveIngredients(ingredients, index + 1, samples, counts, selected,batches,budget);
        }
        for (int i = 0; i < samples.size(); i++) {
            if (counts.get(i) < batches || samples.get(i).getMaxStackSize()<batches || !ingredient.test(samples.get(i))) continue;
            counts.set(i, counts.get(i) - batches);
            selected[index] = i;
            if (reserveIngredients(ingredients, index + 1, samples, counts, selected,batches,budget)) return true;
            counts.set(i, counts.get(i) + batches);
        }
        selected[index] = -1;
        return false;
    }

    public int quantity(int index) { return counts[index]; }

    @Override public void clicked(int slotId, int button, ClickType type, Player player) {
        if (!(player instanceof ServerPlayer server)) return;
        if (slotId >= 0 && slotId < CelestialRepository.TYPES && lastRepositoryRevision != CelestialRepository.revision(server)) {
            refresh(server); return;
        }
        if(pantry()&&slotId>=0&&slotId<CelestialRepository.TYPES){if(type==ClickType.QUICK_MOVE)shiftHeld=true;if(type==ClickType.PICKUP&&!getCarried().isEmpty()){var carried=getCarried();int moved=GluttonousPantry.insert(server,slotId,button==1?carried.copyWithCount(1):carried);carried.shrink(moved);setCarried(carried.isEmpty()?ItemStack.EMPTY:carried);}else if((type==ClickType.PICKUP&&button==0)||type==ClickType.QUICK_MOVE){var withdrawn=GluttonousPantry.take(server,slotId,type==ClickType.QUICK_MOVE?display.getItem(slotId).getMaxStackSize():1);if(!withdrawn.isEmpty()){server.getInventory().add(withdrawn);if(!withdrawn.isEmpty()){int moved=GluttonousPantry.insert(server,slotId,withdrawn);withdrawn.shrink(moved);if(!withdrawn.isEmpty())com.devaxo.templeoftheaxolotl.loot.NoodleLootDelivery.deliver(server.serverLevel(),server.getUUID(),withdrawn);}}}refresh(server);return;}
        if (slotId >= CelestialRepository.TYPES && slotId < CelestialRepository.TYPES + 12) {
            if (slotId < CelestialRepository.TYPES + 10 && craftEnabled == 0) return;
            if (slotId >= CelestialRepository.TYPES + 10 && repairEnabled == 0) return;
            if(type==ClickType.QUICK_MOVE && slotId<CelestialRepository.TYPES+10){quickMoveStack(player,slotId);return;}
            super.clicked(slotId, button, type, player);
            updateCraft(server);
            updateRepair(server);
            return;
        }
        if (slotId >= CelestialRepository.TYPES + 12 && slotId < slots.size()) {
            // Normal player slots remain vanilla-clickable. Shift-click deposits safely.
            if (type == ClickType.QUICK_MOVE) {
                Slot slot = slots.get(slotId);
                if (slot.hasItem()) {
                    ItemStack stack = slot.getItem();
                    int moved = pantry()?GluttonousPantry.insert(server,-1,stack):depositAny(server, stack);
                    if (moved > 0) { stack.shrink(moved); slot.setChanged(); }
                }
                refresh(server);
                return;
            }
            super.clicked(slotId, button, type, player);
            return;
        }
        if (slotId < 0 || slotId >= CelestialRepository.TYPES) {
            super.clicked(slotId, button, type, player);
            return;
        }
        if (type == ClickType.PICKUP && !getCarried().isEmpty()) {
            // A held cursor stack is deposited directly into bulk storage.
            ItemStack carried = getCarried();
            ItemStack offered = carried.copy();
            if (button == 1) offered.setCount(1);
            int moved = depositAny(server, offered);
            if (moved > 0) { carried.shrink(moved); setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried); }
        } else if (type == ClickType.PICKUP && button == 1) {
            // Preserve the legacy right-click main-hand deposit shortcut.
            ItemStack hand = server.getMainHandItem();
            int moved = depositAny(server, hand);
            if (moved > 0) hand.shrink(moved);
        } else if (((type == ClickType.PICKUP && button == 0)||type == ClickType.QUICK_MOVE) && !showingVariants() && groupVariants[slotId] > 1) {
            // A collapsed multi-variant group opens instead of withdrawing a random variant.
            clickMenuButton(server, 100 + slotId);
            return;
        } else if ((type == ClickType.PICKUP && button == 0) || type == ClickType.QUICK_MOVE) {
            if(type==ClickType.QUICK_MOVE&&frozenOrdering==null){shiftHeld=true;frozenOrdering=matching(server);}
            int requested=type==ClickType.QUICK_MOVE?display.getItem(slotId).getMaxStackSize():1;
            ItemStack withdrawn;
            if(showingVariants()||groupVariants[slotId]>1)withdrawn=CelestialRepository.extractGroupVariant(server,visiblePhysicalPage[slotId],visiblePhysicalIndex[slotId],visibleVariantIndex[slotId],requested);
            else{var sample=display.getItem(slotId);withdrawn=ItemStack.EMPTY;
              for(int page=0;page<CelestialRepository.pages(server)&&requested>0;page++){var groups=CelestialRepository.readGroups(server,page);for(int g=groups.size()-1;g>=0&&requested>0;g--){var group=groups.get(g);if(group.variants().size()!=1||!ItemStack.isSameItemSameComponents(group.variants().get(0).sample(),sample))continue;var taken=CelestialRepository.extractGroupVariant(server,page,g,0,requested);if(taken.isEmpty())continue;requested-=taken.getCount();if(withdrawn.isEmpty())withdrawn=taken;else withdrawn.grow(taken.getCount());}}
            }
            if (!withdrawn.isEmpty()) {
                server.getInventory().add(withdrawn);
                if (!withdrawn.isEmpty()) server.drop(withdrawn, false);
            }
        }
        refresh(server);
    }

    private int depositAny(ServerPlayer p,ItemStack offered){var copy=offered.copy();for(int page=0;page<CelestialRepository.pages(p)&&!copy.isEmpty();page++)copy.shrink(CelestialRepository.insertPage(p,page,copy));return offered.getCount()-copy.getCount();}
    @Override public ItemStack quickMoveStack(Player player, int slot) {
        if(!(player instanceof ServerPlayer p)||craftEnabled==0)return ItemStack.EMPTY;
        int index=slot-CelestialRepository.TYPES;
        if(index>=0&&index<9){ItemStack stack=craft.getItem(index);if(stack.isEmpty())return ItemStack.EMPTY;
            ItemStack original=stack.copy();com.devaxo.templeoftheaxolotl.loot.WorldLoot.transfer(p,stack,0,false);com.devaxo.templeoftheaxolotl.loot.WorldLoot.transfer(p,stack,1,false);stack.shrink(com.devaxo.templeoftheaxolotl.loot.WorldLoot.insertCache(p,stack));craft.setItem(index,stack.isEmpty()?ItemStack.EMPTY:stack);updateCraft(p);refresh(p);broadcastChanges();return original;
        }
        if(index!=9)return ItemStack.EMPTY;
        ItemStack first=craftResult.getItem(0).copy();if(first.isEmpty())return ItemStack.EMPTY;
        bulkCrafting=true;try{for(int n=0;n<256;n++){
            ItemStack result=craftResult.getItem(0).copy();if(result.isEmpty()||!ItemStack.isSameItemSameComponents(first,result))break;
            int room=0;for(int i=0;i<36;i++){var cur=p.getInventory().getItem(i);if(cur.isEmpty())room+=result.getMaxStackSize();else if(ItemStack.isSameItemSameComponents(cur,result))room+=Math.max(0,cur.getMaxStackSize()-cur.getCount());}
            if(room<result.getCount()&&!com.devaxo.templeoftheaxolotl.loot.WorldLoot.canCache(p,result.copyWithCount(result.getCount()-room)))break;
            // Real ResultSlot performs recipe consumption and remainder routing once.
            ItemStack taken=slots.get(slot).remove(result.getCount());if(taken.isEmpty())break;slots.get(slot).onTake(p,taken);
            com.devaxo.templeoftheaxolotl.loot.WorldLoot.transfer(p,taken,1,false);taken.shrink(com.devaxo.templeoftheaxolotl.loot.WorldLoot.insertCache(p,taken));if(!taken.isEmpty())com.devaxo.templeoftheaxolotl.loot.NoodleLootDelivery.deliver(p.serverLevel(),p.getUUID(),taken);
            updateCraft(p);
        }
        }finally{bulkCrafting=false;}refresh(p);broadcastChanges();return first;
    }
    @Override public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) { return false; }
    @Override public boolean stillValid(Player player) { return true; }
}
