package com.devaxo.templeoftheaxolotl.loot;
import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import com.devaxo.templeoftheaxolotl.entity.AbyssalAxolotlEntity;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class NoodleLootDelivery extends SavedData {
 private final Map<UUID,List<ItemStack>> pending=new HashMap<>();
 private static NoodleLootDelivery get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(NoodleLootDelivery::new,NoodleLootDelivery::load),"tota_noodle_delivery_v1");}
 private static NoodleLootDelivery load(CompoundTag tag,HolderLookup.Provider access){var d=new NoodleLootDelivery();var list=tag.getList("pending",Tag.TAG_COMPOUND);for(int i=0;i<list.size();i++){var t=list.getCompound(i);var s=ItemStack.parseOptional(access,t.getCompound("stack"));if(t.hasUUID("owner")&&!s.isEmpty())d.pending.computeIfAbsent(t.getUUID("owner"),k->new ArrayList<>()).add(s);}return d;}
 @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider access){var list=new ListTag();pending.forEach((owner,items)->{for(var s:items){if(s.isEmpty())continue;var t=new CompoundTag();t.putUUID("owner",owner);t.put("stack",s.save(access));list.add(t);}});tag.put("pending",list);return tag;}
 public static void deliver(ServerLevel level,UUID owner,ItemStack offered){if(owner==null||offered.isEmpty())return;var stack=offered.copy();var p=level.getServer().getPlayerList().getPlayer(owner);if(p!=null)stack.shrink(WorldLoot.insertCache(p,stack));if(stack.isEmpty())return;var d=get(level);var items=d.pending.computeIfAbsent(owner,k->new ArrayList<>());for(var s:items){if(!ItemStack.isSameItemSameComponents(s,stack))continue;int n=Math.min(stack.getCount(),Math.max(0,s.getMaxStackSize()-s.getCount()));s.grow(n);stack.shrink(n);if(stack.isEmpty())break;}if(!stack.isEmpty())items.add(stack);d.setDirty();}
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||p.tickCount%20!=0)return;var d=get(p.serverLevel());var items=d.pending.get(p.getUUID());if(items==null)return;int n=0;for(var it=items.iterator();it.hasNext()&&n++<16;){var s=it.next();int moved=WorldLoot.insertCache(p,s);if(moved>0){s.shrink(moved);d.setDirty();}if(s.isEmpty())it.remove();}if(items.isEmpty()){d.pending.remove(p.getUUID());d.setDirty();}else if(items.size()>16)java.util.Collections.rotate(items,-Math.min(16,items.size()));}
 @SubscribeEvent public static void drops(LivingDropsEvent e){if(!(e.getSource().getEntity() instanceof AbyssalAxolotlEntity a)||a.getOwnerUUID()==null||!(a.level() instanceof ServerLevel level))return;var p=level.getServer().getPlayerList().getPlayer(a.getOwnerUUID());for(var drop:e.getDrops()){if(p!=null&&p.level()==level&&WorldLoot.routeStack(p,drop.getItem(),drop.position()))continue;deliver(level,a.getOwnerUUID(),drop.getItem());}e.getDrops().clear();}
}
