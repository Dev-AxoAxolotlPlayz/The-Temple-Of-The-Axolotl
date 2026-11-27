package com.devaxo.templeoftheaxolotl.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;

/** Damageable internally for vanilla use checks, but never wears or shows a bar. */
public final class CosmicTridentItem extends TridentItem {
    public CosmicTridentItem(Properties properties) { super(properties); }
    @Override public boolean isBarVisible(ItemStack stack) { return false; }
}
