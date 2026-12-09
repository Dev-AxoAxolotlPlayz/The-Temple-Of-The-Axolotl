package com.devaxo.templeoftheaxolotl.workstation;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
public class MachineSlot extends Slot {
 private final java.util.function.IntSupplier multiplier;
 public MachineSlot(Container c,int i,int x,int y,java.util.function.IntSupplier m){super(c,i,x,y);multiplier=m;}
 @Override public int getMaxStackSize(){return 64*multiplier.getAsInt();}
 @Override public int getMaxStackSize(ItemStack s){return s.getMaxStackSize()*multiplier.getAsInt();}
 @Override public ItemStack remove(int amount){return super.remove(Math.min(amount,getItem().getMaxStackSize()));}
}
