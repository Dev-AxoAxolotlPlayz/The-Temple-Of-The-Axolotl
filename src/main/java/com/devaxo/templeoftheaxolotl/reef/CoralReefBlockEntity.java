package com.devaxo.templeoftheaxolotl.reef;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Two persistent, server-controlled fish-drive sockets. No client-side capacity claims. */
public final class CoralReefBlockEntity extends BlockEntity implements software.bernie.geckolib.animatable.GeoBlockEntity {
    private final software.bernie.geckolib.animatable.instance.AnimatableInstanceCache geoCache = software.bernie.geckolib.util.GeckoLibUtil.createInstanceCache(this);
    @Override public void registerControllers(software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar c) { }
    @Override public software.bernie.geckolib.animatable.instance.AnimatableInstanceCache getAnimatableInstanceCache() { return geoCache; }
    public static final int SOCKETS = 2;
    private final ItemStack[] drives = new ItemStack[SOCKETS];

    public CoralReefBlockEntity(BlockPos pos, BlockState state) {
        super(ReefBlockEntities.REEF.get(), pos, state);
        for (int i = 0; i < SOCKETS; i++) drives[i] = ItemStack.EMPTY;
    }
    public ItemStack getDrive(int slot) {
        return slot >= 0 && slot < SOCKETS ? drives[slot].copy() : ItemStack.EMPTY;
    }
    /** Returns false if slot is invalid or stack is not a registered fish drive. */
    public boolean setDrive(int slot, ItemStack stack) {
        if (level == null || level.isClientSide || slot < 0 || slot >= SOCKETS) return false;
        if (stack == null || !canReplaceDrive(slot, stack)) return false;
        drives[slot] = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        setChanged();
        ReefDriveStorage.notifySocketsChanged();
        return true;
    }
    /** Bound drives can only be replaced or removed by their permanent owner. */
    public boolean canReplaceDrive(int slot, ItemStack replacement) {
        return canReplaceDrive(slot, replacement, null);
    }
    public boolean canReplaceDrive(int slot, ItemStack replacement, java.util.UUID actor) {
        if (slot < 0 || slot >= SOCKETS || level == null || level.isClientSide) return false;
        if (replacement != null && !replacement.isEmpty() && ReefDriveTier.of(replacement) == null) return false;
        if (actor == null) return ReefDriveStorage.owner(drives[slot]) == null
                && (replacement == null || ReefDriveStorage.owner(replacement) == null);
        return ReefDriveStorage.canAccess(drives[slot], actor)
                && (replacement == null || ReefDriveStorage.canAccess(replacement, actor));
    }
    public boolean setDrive(int slot, ItemStack stack, java.util.UUID actor) {
        if (level == null || level.isClientSide || !canReplaceDrive(slot, stack, actor)) return false;
        drives[slot] = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        setChanged();
        ReefDriveStorage.notifySocketsChanged();
        return true;
    }
    /** Internal write of the SAME installed drive after an authenticated storage transaction. */
    boolean storeDriveData(int slot, ItemStack updated) {
        if (slot < 0 || slot >= SOCKETS || level == null || level.isClientSide
                || ReefDriveTier.of(drives[slot]) != ReefDriveTier.of(updated)) return false;
        drives[slot] = updated.copyWithCount(1);
        setChanged();
        return true;
    }
    public boolean hasForeignDrives(java.util.UUID player) {
        for (ItemStack drive : drives) if (!ReefDriveStorage.canAccess(drive, player)) return true;
        return false;
    }
    /** Preserve owner-bound contents even if the Reef is destroyed through an external mod. */
    public boolean hasBoundDrives() {
        for (ItemStack drive : drives) if (!drive.isEmpty() && ReefDriveStorage.owner(drive) != null) return true;
        return false;
    }
    /** Drops retain all embedded saved items and owner IDs. */
    public void dropInstalledDrives() {
        if (!(level instanceof net.minecraft.server.level.ServerLevel server)) return;
        for (int i = 0; i < SOCKETS; i++) {
            ItemStack drive = drives[i];
            if (!drive.isEmpty()) {
                net.minecraft.world.entity.item.ItemEntity dropped = new net.minecraft.world.entity.item.ItemEntity(server,
                        worldPosition.getX()+.5, worldPosition.getY()+.5, worldPosition.getZ()+.5, drive.copy());
                java.util.UUID boundOwner = ReefDriveStorage.owner(drive);
                if (boundOwner != null) dropped.setTarget(boundOwner);
                dropped.setDefaultPickUpDelay();
                server.addFreshEntity(dropped);
                drives[i] = ItemStack.EMPTY;
            }
        }
        setChanged();
        ReefDriveStorage.notifySocketsChanged();
    }
    public int totalEntryCapacity() {
        int total = 0;
        for (ItemStack drive : drives) {
            ReefDriveTier tier = ReefDriveTier.of(drive);
            if (tier != null) total += tier.slots();
        }
        return total;
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ListTag list = new ListTag();
        for (int i = 0; i < SOCKETS; i++) {
            if (drives[i].isEmpty()) continue;
            CompoundTag entry = new CompoundTag();
            entry.putByte("Slot", (byte)i);
            entry.put("Stack", drives[i].save(registries));
            list.add(entry);
        }
        tag.put("Drives", list);
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        for (int i = 0; i < SOCKETS; i++) drives[i] = ItemStack.EMPTY;
        ListTag list = tag.getList("Drives", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            int slot = entry.getByte("Slot");
            if (slot < 0 || slot >= SOCKETS) continue;
            ItemStack stack = ItemStack.parseOptional(registries, entry.getCompound("Stack"));
            if (ReefDriveTier.of(stack) != null) drives[slot] = stack.copyWithCount(1);
        }
    }
}
