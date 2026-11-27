package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.entity.AbyssalCompanionRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Vanilla chest-compatible, server-authoritative selection screen. No custom packet needed. */
public final class OowooConduitMenu extends ChestMenu {
    private final OowooConduitBlockEntity conduit;
    private final List<UUID> choices;
    public OowooConduitMenu(int id, Inventory inventory, OowooConduitBlockEntity conduit, ServerPlayer owner) {
        super(MenuType.GENERIC_9x3, id, inventory, new SimpleContainer(27), 3);
        this.conduit = conduit;
        this.choices = new ArrayList<>(AbyssalCompanionRegistry.dockableNoodles(owner));
        for (int slot = 0; slot < 27; slot++) {
            final int index = slot;
            var old = this.slots.get(slot);
            this.slots.set(slot, new Slot(old.container, old.getContainerSlot(), old.x, old.y) {
                @Override public boolean mayPlace(ItemStack stack) { return false; }
                @Override public boolean mayPickup(Player player) { return false; }
            });
        }
        for (int index = 0; index < Math.min(26, choices.size()); index++) {
            UUID uuid = choices.get(index);
            ItemStack icon = new ItemStack(Items.TROPICAL_FISH);
            String name = AbyssalCompanionRegistry.dockingName(owner, uuid);
            String state = AbyssalCompanionRegistry.dockingState(owner, uuid);
            icon.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                    Component.literal((name.isBlank() ? "Noodle" : name) + " [" + state + "]"));
            this.slots.get(index).container.setItem(index, icon);
        }
        ItemStack disconnect = new ItemStack(Items.BARRIER);
        disconnect.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Disconnect Noodle"));
        this.slots.get(26).container.setItem(26, disconnect);
    }
    @Override public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= 0 && slotId < 27) {
            if (player instanceof ServerPlayer owner && stillValid(owner)) {
                if (slotId == 26) {
                    if (conduit.clearAssignment(owner)) owner.sendSystemMessage(Component.literal("OowoO Conduit disconnected."));
                } else if (slotId < choices.size()) {
                    UUID id = choices.get(slotId);
                    if (conduit.assign(owner,id)) owner.sendSystemMessage(Component.literal("Noodle assigned! Docking initiated."));
                    else owner.sendSystemMessage(Component.literal("Unable to dock Noodle. Check registry state, dimension and seat clearance."));
                }
                owner.closeContainer();
            }
            return;
        }
        super.clicked(slotId,button,clickType,player);
    }
    @Override public boolean stillValid(Player player) {
        return !conduit.isRemoved() && conduit.getLevel() == player.level()
                && player.distanceToSqr(conduit.getBlockPos().getX()+.5, conduit.getBlockPos().getY()+.5,
                        conduit.getBlockPos().getZ()+.5) <= 64;
    }
    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}
