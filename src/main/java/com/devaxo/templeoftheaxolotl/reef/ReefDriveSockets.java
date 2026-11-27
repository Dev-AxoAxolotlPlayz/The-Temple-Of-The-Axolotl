package com.devaxo.templeoftheaxolotl.reef;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Exactly two actual fish-drive sockets; never silently discards a rejected stack. */
public final class ReefDriveSockets extends SimpleContainer {
    private final CoralReefBlockEntity reef;
    private final Player owner;
    public ReefDriveSockets(CoralReefBlockEntity reef, Player owner) { super(CoralReefBlockEntity.SOCKETS); this.reef=reef; this.owner=owner; }
    public boolean canRemoveDrive(int index) {
        return index >= 0 && index < CoralReefBlockEntity.SOCKETS && reef.canReplaceDrive(index, ItemStack.EMPTY, owner.getUUID());
    }
    @Override public ItemStack getItem(int index) {
        return index >= 0 && index < CoralReefBlockEntity.SOCKETS ? reef.getDrive(index) : ItemStack.EMPTY;
    }
    @Override public boolean canPlaceItem(int index, ItemStack stack) {
        return index >= 0 && index < CoralReefBlockEntity.SOCKETS && ReefDriveTier.of(stack) != null
                && reef.canReplaceDrive(index, stack, owner.getUUID());
    }
    @Override public void setItem(int index, ItemStack stack) {
        if (index >= 0 && index < CoralReefBlockEntity.SOCKETS) reef.setDrive(index, stack, owner.getUUID());
    }
    @Override public ItemStack removeItem(int index, int amount) {
        if (index < 0 || index >= CoralReefBlockEntity.SOCKETS || amount < 1 || !canRemoveDrive(index)) return ItemStack.EMPTY;
        ItemStack taken = reef.getDrive(index);
        return reef.setDrive(index, ItemStack.EMPTY, owner.getUUID()) ? taken : ItemStack.EMPTY;
    }
    @Override public ItemStack removeItemNoUpdate(int index) { return removeItem(index,1); }
    @Override public int getMaxStackSize() { return 1; }
    @Override public boolean stillValid(Player player) {
        return player == owner && reef.getLevel() != null
                && reef.getLevel().getBlockEntity(reef.getBlockPos()) == reef
                && player.distanceToSqr(reef.getBlockPos().getX()+.5,reef.getBlockPos().getY()+.5,reef.getBlockPos().getZ()+.5) <= 64;
    }
    @Override public void clearContent() { /* Don't erase installed persistent drives. */ }
}
