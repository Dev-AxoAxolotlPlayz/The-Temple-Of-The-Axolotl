package com.devaxo.templeoftheaxolotl.reef;

import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** Physical Reef/drive theft prevention; the owner ID is saved on the drive item. */
public final class ReefDriveProtection {
    private ReefDriveProtection() {}
    /** Reject unauthorized Reef removal even in Creative, not merely with survival hardness. */
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel().getBlockEntity(event.getPos()) instanceof CoralReefBlockEntity reef
                && reef.hasForeignDrives(event.getPlayer().getUUID())) event.setCanceled(true);
    }
    /** Keep valuable, installed drives out of ordinary explosion loot/drop paths. */
    public static void onExplosion(ExplosionEvent.Detonate event) {
        event.getAffectedBlocks().removeIf(pos ->
                event.getLevel().getBlockEntity(pos) instanceof CoralReefBlockEntity reef
                        && reef.hasBoundDrives());
    }
    /** Dropped owner-bound drives can be collected only by their original owner. */
    public static void onPickup(ItemEntityPickupEvent.Pre event) {
        var stack = event.getItemEntity().getItem();
        if (ReefDriveTier.of(stack) == null) return;
        var owner = ReefDriveStorage.owner(stack);
        if (owner != null && !owner.equals(event.getPlayer().getUUID()))
            event.setCanPickup(TriState.FALSE);
    }
}
