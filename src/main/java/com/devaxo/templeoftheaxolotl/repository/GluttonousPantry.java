package com.devaxo.templeoftheaxolotl.repository;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import java.util.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class GluttonousPantry {
 private static final String KEY="tota_gluttonous_pantry_v1";
 public static final int SIZE=CelestialRepository.TYPES;
 public record Entry(ItemStack sample,int count){}
 public static Entry[] read(ServerPlayer p){var entries=new Entry[SIZE];var list=p.getPersistentData().getList(KEY,Tag.TAG_COMPOUND);for(int i=0;i<list.size();i++){var tag=list.getCompound(i);int slot=tag.getInt("slot"),n=tag.getInt("count");if(slot<0||slot>=SIZE||n<=0)continue;var item=ItemStack.parseOptional(p.registryAccess(),tag.getCompound("item"));if(!item.isEmpty()){int match=-1;for(int j=0;j<SIZE;j++)if(entries[j]!=null&&ItemStack.isSameItemSameComponents(entries[j].sample(),item)&&(long)entries[j].count()+n<=Integer.MAX_VALUE){match=j;break;}if(match>=0){var old=entries[match];entries[match]=new Entry(old.sample(),old.count()+n);}else entries[slot]=new Entry(item.copyWithCount(1),n);}}return entries;}
 private static void save(ServerPlayer p,Entry[] entries){var list=new ListTag();for(int i=0;i<SIZE;i++){var e=entries[i];if(e==null||e.count()<=0)continue;var tag=new CompoundTag();tag.putInt("slot",i);tag.putInt("count",e.count());tag.put("item",e.sample().save(p.registryAccess()));list.add(tag);}p.getPersistentData().put(KEY,list);CelestialRepository.markChanged(p);}
 public static boolean edible(ServerPlayer p,ItemStack s){return !s.isEmpty()&&s.getFoodProperties(p)!=null;}
 public static int insert(ServerPlayer p,int slot,ItemStack offered){if(!edible(p,offered))return 0;var entries=read(p);for(int i=0;i<SIZE;i++)if(entries[i]!=null&&ItemStack.isSameItemSameComponents(entries[i].sample(),offered)){slot=i;break;}int remaining=offered.getCount();for(int pass=0;pass<(slot>=0?1:2);pass++)for(int i=0;i<SIZE&&remaining>0;i++){if(slot>=0&&slot!=i)continue;var e=entries[i];if(e!=null&&!ItemStack.isSameItemSameComponents(e.sample(),offered))continue;if(slot<0&&((pass==0)!=(e!=null)))continue;int old=e==null?0:e.count();int amount=Math.min(remaining,Math.max(0,Integer.MAX_VALUE-old));if(amount>0){entries[i]=new Entry(offered.copyWithCount(1),old+amount);remaining-=amount;}}if(remaining!=offered.getCount())save(p,entries);return offered.getCount()-remaining;}
 public static boolean matches(ServerPlayer p,ItemStack offered){for(var e:read(p))if(e!=null&&ItemStack.isSameItemSameComponents(e.sample(),offered))return true;return false;}
 public static ItemStack take(ServerPlayer p,int slot,int count){if(slot<0||slot>=SIZE||count<=0)return ItemStack.EMPTY;var entries=read(p);var e=entries[slot];if(e==null)return ItemStack.EMPTY;int n=Math.min(Math.min(count,e.count()),e.sample().getMaxStackSize());entries[slot]=n==e.count()?null:new Entry(e.sample(),e.count()-n);save(p,entries);return e.sample().copyWithCount(n);}
 public static int takeMatching(ServerPlayer p,ItemStack sample,int amount){if(amount<=0)return 0;var entries=read(p);int left=amount;for(int i=0;i<SIZE&&left>0;i++){var e=entries[i];if(e==null||!ItemStack.isSameItemSameComponents(e.sample(),sample))continue;int n=Math.min(left,e.count());entries[i]=n==e.count()?null:new Entry(e.sample(),e.count()-n);left-=n;}if(left!=amount)save(p,entries);return amount-left;}
 public static void compact(ServerPlayer p){var entries=read(p);var sorted=new ArrayList<Entry>();for(var e:entries)if(e!=null)sorted.add(e);sorted.sort(Comparator.comparingInt(Entry::count).reversed());var next=new Entry[SIZE];for(int i=0;i<sorted.size();i++)next[i]=sorted.get(i);boolean changed=false;for(int i=0;i<SIZE;i++)if(entries[i]!=next[i]){changed=true;break;}if(changed)save(p,next);}
 @SubscribeEvent public static void clone(PlayerEvent.Clone e){if(e.getOriginal().getPersistentData().contains(KEY))e.getEntity().getPersistentData().put(KEY,e.getOriginal().getPersistentData().get(KEY).copy());}
}
