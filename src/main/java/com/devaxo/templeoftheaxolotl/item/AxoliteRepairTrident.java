package com.devaxo.templeoftheaxolotl.item;
import net.minecraft.world.item.*;
public final class AxoliteRepairTrident extends TridentItem {
 public AxoliteRepairTrident(Item.Properties properties){super(properties);}
 @Override public boolean isValidRepairItem(ItemStack stack,ItemStack material){return material.is(ModItems.REFINED_AXOLITE_DUST.get())||super.isValidRepairItem(stack,material);}
}
