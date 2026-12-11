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
    private int page=0;
    public OowooConduitMenu(int id, Inventory inventory, OowooConduitBlockEntity conduit, ServerPlayer owner) {
        super(ReefDashboardMenuTypes.CONDUIT.get(), id, inventory, new SimpleContainer(27), 3);
        this.conduit = conduit;
        this.choices = new ArrayList<>(AbyssalCompanionRegistry.dockableNoodles(owner));

        refresh(owner);
    }
    private void refresh(ServerPlayer owner){
        var d=slots.get(0).container;d.clearContent();
        for(int i=0;i<23;i++){int index=page*23+i;if(index>=choices.size())break;UUID uuid=choices.get(index);ItemStack icon=new ItemStack(Items.TROPICAL_FISH);icon.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,Component.literal(AbyssalCompanionRegistry.dockingName(owner,uuid)+" ["+AbyssalCompanionRegistry.dockingState(owner,uuid)+"]"));d.setItem(i,icon);}
        put(23,Items.ARROW,"Previous page");put(24,Items.PAPER,"Page "+(page+1)+" / "+Math.max(1,(choices.size()+22)/23));put(25,Items.ARROW,"Next page");var assigned=conduit.assignedNoodleId();String status=assigned==null?"Empty Conduit":owner.getUUID().equals(conduit.assignedOwnerId())?"Undock "+AbyssalCompanionRegistry.dockingName(owner,assigned)+" | "+(conduit.isPowered()?"Powered":"Not powered"):"Occupied by another owner";put(26,assigned==null?Items.GRAY_DYE:Items.BARRIER,status);broadcastChanges();
    }
    private void put(int slot,net.minecraft.world.item.Item item,String name){var icon=new ItemStack(item);icon.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,Component.literal(name));slots.get(slot).container.setItem(slot,icon);}
    @Override public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= 0 && slotId < 27) {
            if (player instanceof ServerPlayer owner && stillValid(owner)) {
                if(clickType!=ClickType.PICKUP)return;
                if(slotId==23||slotId==25){page=Math.max(0,Math.min(Math.max(0,(choices.size()-1)/23),page+(slotId==23?-1:1)));refresh(owner);return;}
                if(slotId==24)return;
                if (slotId == 26) {
                    if (conduit.clearAssignment(owner)) owner.sendSystemMessage(Component.literal("OowoO Conduit disconnected."));
                } else if (slotId < 23 && page*23+slotId < choices.size()) {
                    UUID id = choices.get(page*23+slotId);
                    if (conduit.assign(owner,id)) owner.sendSystemMessage(Component.literal("Noodle assigned! Docking initiated."));
                    else owner.sendSystemMessage(Component.literal("Unable to dock Noodle. Check registry state, dimension and seat clearance."));
                }
                owner.closeContainer();
            }
            return;
        }
        if(slotId>=27&&clickType==ClickType.PICKUP)super.clicked(slotId,button,clickType,player);
    }
    @Override public boolean stillValid(Player player) {
        return !conduit.isRemoved() && conduit.getLevel() == player.level()
                && player.distanceToSqr(conduit.getBlockPos().getX()+.5, conduit.getBlockPos().getY()+.5,
                        conduit.getBlockPos().getZ()+.5) <= 64;
    }
    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}
