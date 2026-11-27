package com.devaxo.templeoftheaxolotl.celestial;

import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import com.devaxo.templeoftheaxolotl.promise.PromiseUpgrade;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

/** Session-bound; no Reef.IO dependency or stored block inventory. */
public final class CelestialTableMenu extends AbstractContainerMenu {
    private final TransientCraftingContainer crafting = new TransientCraftingContainer(this,3,3);
    private final ResultContainer craftingOutput = new ResultContainer();
    private final SimpleContainer reverse = new SimpleContainer(1) {
        @Override public void setChanged() { super.setChanged(); CelestialTableMenu.this.slotsChanged(this); }
    };
    private final SimpleContainer preview = new SimpleContainer(9);
    private final ContainerLevelAccess access;
    private final Player viewer;
    private boolean refreshing;

    public CelestialTableMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(CelestialTableMenus.TABLE.get(),id);
        this.access=access;
        this.viewer=inventory.player;
        for (int i=0;i<9;i++) addSlot(new Slot(crafting,i,28+(i%3)*18,48+(i/3)*18));
        addSlot(new ResultSlot(inventory.player,crafting,craftingOutput,0,105,66)); // #9
        addSlot(new Slot(reverse,0,151,48)); // #10
        for (int i=0;i<9;i++) {
            addSlot(new Slot(preview,i,198+(i%3)*18,48+(i/3)*18) { // #11..19
                @Override public boolean mayPlace(ItemStack stack) { return false; }
                @Override public boolean mayPickup(Player player) { return false; }
            });
        }
        for (int r=0;r<3;r++) for(int c=0;c<9;c++)
            addSlot(new Slot(inventory,9+r*9+c,59+c*18,148+r*18)); // #20..46
        for (int c=0;c<9;c++) addSlot(new Slot(inventory,c,59+c*18,206)); // #47..55
    }

    public boolean hasReversePreview() { return !preview.getItem(0).isEmpty(); }

    private void calculateCraft(ServerPlayer server) {
        var input=crafting.asCraftInput();
        var result=server.serverLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING,input,server.serverLevel());
        craftingOutput.setRecipeUsed(result.orElse(null));
        craftingOutput.setItem(0,result.map(holder->holder.value().assemble(input,server.registryAccess())).orElse(ItemStack.EMPTY));
    }
    private void calculateReverse(ServerPlayer server) {
        for(int i=0;i<9;i++) preview.setItem(i,ItemStack.EMPTY);
        Optional<CelestialUncrafting.Plan> plan=CelestialUncrafting.find(server.serverLevel(),reverse.getItem(0));
        if(plan.isPresent()) {
            var returned=plan.get().ingredients();
            for(int i=0;i<returned.size() && i<9;i++) preview.setItem(i,returned.get(i).copy());
        }
    }
    @Override public void slotsChanged(Container container) {
        if(refreshing) return;
        if(viewer instanceof ServerPlayer server) {
            refreshing=true;
            try {
                if(container==crafting)calculateCraft(server);
                else if(container==reverse)calculateReverse(server);
            } finally { refreshing=false; }
            broadcastChanges();
        } else super.slotsChanged(container);
    }
    @Override public boolean clickMenuButton(Player player,int button) {
        if(button!=0 || !(player instanceof ServerPlayer server) || !stillValid(player)) return false;
        var plan=CelestialUncrafting.find(server.serverLevel(),reverse.getItem(0));
        if(plan.isEmpty() || (!server.getAbilities().instabuild && PromiseUpgrade.xp(server) < CelestialUncrafting.COST)) return false;
        // Spend XP + input first. Return items only after successful authorization.
        ItemStack input=reverse.getItem(0);
        if(input.getCount()<plan.get().consume())return false;
        input.shrink(plan.get().consume());
        reverse.setChanged();
        if (!server.getAbilities().instabuild) server.giveExperiencePoints(-CelestialUncrafting.COST);
        for (ItemStack material : plan.get().ingredients()) {
            ItemStack refund=material.copy();
            server.getInventory().add(refund);
            if (!refund.isEmpty()) server.drop(refund,false);
        }
        server.getInventory().setChanged();
        broadcastChanges();
        return true;
    }
    @Override public boolean stillValid(Player player) {
        return stillValid(access,player,ModBlocks.CELESTIAL_TABLE.get());
    }
    @Override public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide) {
            clearContainer(player,crafting);
            clearContainer(player,reverse);
        }
    }
    @Override public ItemStack quickMoveStack(Player player,int index) {
        if(index<0 || index>=slots.size() || (index>=11 && index<20))return ItemStack.EMPTY;
        Slot slot=slots.get(index);
        if(!slot.hasItem())return ItemStack.EMPTY;
        ItemStack original=slot.getItem(),copy=original.copy();
        if(index==9) {
            if(!moveItemStackTo(original,20,56,true))return ItemStack.EMPTY;
            slot.onQuickCraft(original,copy);
        } else if(index<11) {
            if(!moveItemStackTo(original,20,56,false))return ItemStack.EMPTY;
        } else {
            // Shift-click goes to the crafting grid; reverse input is intentionally manual.
            if(!moveItemStackTo(original,0,9,false))return ItemStack.EMPTY;
        }
        if(original.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        if(original.getCount()==copy.getCount())return ItemStack.EMPTY;
        slot.onTake(player,original);
        return copy;
    }
}
