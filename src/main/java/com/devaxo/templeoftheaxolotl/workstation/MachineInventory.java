package com.devaxo.templeoftheaxolotl.workstation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
/** Counts are saved separately: vanilla ItemStack codecs must never serialize oversized counts to disk. */
public class MachineInventory extends SimpleContainer {
 private final java.util.function.IntSupplier multiplier;private final int fuel;
 public MachineInventory(int size,java.util.function.IntSupplier mult,int fuel){super(size);this.multiplier=mult;this.fuel=fuel;}
 public int limit(int slot,ItemStack s){return s.getMaxStackSize()*(slot==fuel?1:multiplier.getAsInt());}
 @Override public int getMaxStackSize(){return 256;}
 @Override public void setItem(int slot,ItemStack s){if(s.isEmpty()){super.setItem(slot,ItemStack.EMPTY);return;}int n=s.getCount();super.setItem(slot,s.copyWithCount(1));getItem(slot).setCount(n);setChanged();}
 public void saveBulk(CompoundTag t,HolderLookup.Provider reg){var list=new ListTag();for(int i=0;i<getContainerSize();i++){var s=getItem(i);if(s.isEmpty())continue;var n=new CompoundTag();n.putInt("Slot",i);n.putInt("Count",s.getCount());n.put("Sample",s.copyWithCount(1).save(reg));list.add(n);}t.put("BulkItems",list);}
 public void loadBulk(CompoundTag t,HolderLookup.Provider reg){if(!t.contains("BulkItems")){var old=NonNullList.withSize(getContainerSize(),ItemStack.EMPTY);ContainerHelper.loadAllItems(t,old,reg);for(int i=0;i<old.size();i++)setItem(i,old.get(i));return;}clearContent();var list=t.getList("BulkItems",Tag.TAG_COMPOUND);for(int i=0;i<list.size();i++){var n=list.getCompound(i);int slot=n.getInt("Slot"),count=n.getInt("Count");var s=ItemStack.parseOptional(reg,n.getCompound("Sample"));if(slot>=0&&slot<getContainerSize()&&count>0&&!s.isEmpty())setItem(slot,s.copyWithCount(count));}}
}
