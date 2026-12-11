package com.devaxo.templeoftheaxolotl.loot;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
/** Counted storage never serializes illegal oversized ItemStacks. */
public final class CountedLoot {
 public static final int TYPES=DungeonRewardInventory.SLOTS;
 public record Entry(ItemStack sample,long quantity) {}
 private final Entry[] entries=new Entry[TYPES];
 public Entry get(int i){return entries[i];}
 public boolean empty(){for(var e:entries)if(e!=null)return false;return true;}
 public static CountedLoot read(ServerPlayer p,ListTag data){
  var result=new CountedLoot();
  for(int i=0;i<data.size();i++){var t=data.getCompound(i);int slot=t.getInt("slot");long n=t.getLong("quantity");
   if(slot<0||slot>=TYPES||n<=0)continue;
   var sample=ItemStack.parseOptional(p.registryAccess(),t.getCompound("stack"));
   if(!sample.isEmpty())result.entries[slot]=new Entry(sample.copyWithCount(1),n);
  }return result;
 }
 public ListTag save(ServerPlayer p){var list=new ListTag();for(int i=0;i<TYPES;i++){var e=entries[i];if(e==null)continue;
  var t=new CompoundTag();t.putInt("slot",i);t.putLong("quantity",e.quantity());t.put("stack",e.sample().save(p.registryAccess()));list.add(t);
 }return list;}
 /** Return unaccepted quantity, never truncate a long. */
 public long insert(ItemStack sample,long n){if(sample.isEmpty()||n<=0)return n;int free=-1;
  for(int i=0;i<TYPES;i++){var e=entries[i];if(e==null){if(free<0)free=i;continue;}
   if(ItemStack.isSameItemSameComponents(e.sample(),sample)){long moved=Math.min(n,Long.MAX_VALUE-e.quantity());entries[i]=new Entry(e.sample(),e.quantity()+moved);return n-moved;}
  }if(free>=0){entries[free]=new Entry(sample.copyWithCount(1),n);return 0;}return n;
 }
 public void subtract(int slot,long n){var e=entries[slot];if(e==null||n<=0)return;entries[slot]=n>=e.quantity()?null:new Entry(e.sample(),e.quantity()-n);}
 /** Never create an oversized stack; stop as soon as the destination refuses more. */
 public long claim(ServerPlayer p,int slot,int mode,boolean all){var e=entries[slot];if(e==null||p.isSpectator())return 0;
  // A single action is bounded even if a Repository module has an enormous capacity.
  int attempts=all?256:1;
  return claimBounded(p,slot,mode,attempts);
 }
 public long claimBounded(ServerPlayer p,int slot,int mode,int attempts){var e=entries[slot];if(e==null||p.isSpectator())return 0;
  if(mode==0){int count=(int)Math.min(e.quantity(),(long)Math.max(1,attempts)*e.sample().getMaxStackSize());var stack=e.sample().copyWithCount(count);int accepted=WorldLoot.transfer(p,stack,0,false);subtract(slot,accepted);return accepted;}
  long left=e.quantity(),moved=0;
  for(int i=0;i<attempts&&left>0;i++){int count=(int)Math.min(left,e.sample().getMaxStackSize());
   var stack=e.sample().copyWithCount(count);int accepted=WorldLoot.transfer(p,stack,mode,false);
   if(accepted<=0)break;left-=accepted;moved+=accepted;if(accepted<count)break;
  }subtract(slot,moved);return moved;
 }
}
