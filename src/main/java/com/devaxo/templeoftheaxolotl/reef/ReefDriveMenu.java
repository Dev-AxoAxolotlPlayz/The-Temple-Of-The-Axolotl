package com.devaxo.templeoftheaxolotl.reef;

import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;

/** Coral Reef Drive console. The server validates every socket transfer and its owner. */
public final class ReefDriveMenu extends AbstractContainerMenu {
    private final CoralReefBlockEntity reef;
    private final ContainerData statuses;
    private final net.minecraft.world.Container sockets;
    public ReefDriveMenu(int id, Inventory inventory, BlockPos pos) {
        this(id, inventory, (CoralReefBlockEntity)null);
    }
    public ReefDriveMenu(int id, Inventory inventory, CoralReefBlockEntity reef) {
        super(ReefDashboardMenuTypes.DRIVES.get(), id);
        this.reef=reef;
        this.sockets = reef == null ? new SimpleContainer(2) : new ReefDriveSockets(reef,inventory.player);
        this.statuses = reef == null ? new SimpleContainerData(2) : new ContainerData() {
            @Override public int get(int index) {
                if (index<0 || index>=2 || reef.getLevel()==null) return 0;
                return ReefDriveStorage.status(reef.getDrive(index), inventory.player.registryAccess(),inventory.player.getUUID());
            }
            @Override public void set(int index,int value) {}
            @Override public int getCount() { return 2; }
        };
        addDataSlots(statuses);
        for (int i=0;i<2;i++) {
            int slot=i;
            int x=i==0?48:164;
            int y=65;
            addSlot(new Slot(sockets,i,x,y) {
                @Override public boolean mayPlace(ItemStack stack) {
                    return reef == null ? ReefDriveTier.of(stack)!=null
                            : sockets.canPlaceItem(slot,stack);
                }
                @Override public boolean mayPickup(Player player) {
                    return reef == null || player.level().isClientSide
                            || ((ReefDriveSockets)sockets).canRemoveDrive(slot);
                }
                @Override public int getMaxStackSize() { return 1; }
                @Override public int getMaxStackSize(ItemStack stack) { return 1; }
            });
        }
        for (int y=0;y<3;y++) for (int x=0;x<9;x++)
            addSlot(new Slot(inventory,x+y*9+9,25+x*18,137+y*18));
        for (int x=0;x<9;x++) addSlot(new Slot(inventory,x,25+x*18,194));
    }
    public int status(int slot) { return slot<0||slot>=2 ? 0 : statuses.get(slot); }
    @Override public boolean stillValid(Player player) {
        return reef == null || sockets.stillValid(player);
    }
    /** Avoid partial or unauthorized drive swaps through quick-move/shift-click. */
    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}
