package com.devaxo.templeoftheaxolotl.promise;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import com.devaxo.templeoftheaxolotl.repository.CelestialRepository;
import com.devaxo.templeoftheaxolotl.entity.ClucklesLogistics;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class PromiseLootRouting {
 public static boolean route(ServerPlayer p,ItemEntity drop){
  if(!com.devaxo.templeoftheaxolotl.event.TrapLootOwnershipEvents.canCollect(p,drop))return false;
  var stack=drop.getItem();var original=stack.copy();int mode=ClucklesLogistics.magnetMode(p);
  if(mode==0){for(int page=0;page<CelestialRepository.pages(p)&&!stack.isEmpty();page++)stack.shrink(CelestialRepository.insertPage(p,page,stack));}
  else if(mode==1){
   // Promise temporarily swaps the selected hand; never insert into that slot before restoration.
   var inv=p.getInventory();
   for(int pass=0;pass<2&&!stack.isEmpty();pass++)for(int slot=0;slot<36&&!stack.isEmpty();slot++){
    if(slot==inv.selected)continue;
    var existing=inv.getItem(slot);
    if(pass==0&&!existing.isEmpty()&&net.minecraft.world.item.ItemStack.isSameItemSameComponents(existing,stack)){
     int amount=Math.min(stack.getCount(),Math.max(0,Math.min(existing.getMaxStackSize(),inv.getMaxStackSize())-existing.getCount()));existing.grow(amount);stack.shrink(amount);
    }else if(pass==1&&existing.isEmpty()){
     int amount=Math.min(stack.getCount(),Math.min(stack.getMaxStackSize(),inv.getMaxStackSize()));inv.setItem(slot,stack.copyWithCount(amount));stack.shrink(amount);
    }
   }
   inv.setChanged();
  }
  if(stack.getCount()<original.getCount()&&!drop.getPersistentData().getBoolean("tota_noodle_fetch"))com.devaxo.templeoftheaxolotl.entity.NoodleProgression.discover(p,original);
  if(stack.isEmpty())return true;
  if(com.devaxo.templeoftheaxolotl.loot.WorldLoot.eligible(p,stack)&&!drop.getPersistentData().hasUUID("tota_trap_loot_owner")){return com.devaxo.templeoftheaxolotl.loot.WorldLoot.capture(p,drop);}
  drop.setItem(stack);drop.setPos(p.getX(),p.getY()+.15,p.getZ());drop.setDeltaMovement(0,0,0);return false;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void block(BlockDropsEvent e){
  if(e.getBreaker() instanceof ServerPlayer p)e.getDrops().removeIf(d->PromiseActions.acting(p)?route(p,d):com.devaxo.templeoftheaxolotl.loot.WorldLoot.capture(p,d));
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void mark(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e){if(!e.isCanceled()&&e.getSource().getEntity() instanceof ServerPlayer p&&PromiseActions.acting(p))e.getEntity().getPersistentData().putUUID("tota_promise_xp",p.getUUID());}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void experience(net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent e){if(e.getEntity().level() instanceof net.minecraft.server.level.ServerLevel l&&e.getEntity().getPersistentData().hasUUID("tota_promise_xp")){var p=l.getServer().getPlayerList().getPlayer(e.getEntity().getPersistentData().getUUID("tota_promise_xp"));if(p!=null&&e.getDroppedExperience()>0){int xp=e.getDroppedExperience();e.setDroppedExperience(0);if(PromiseActions.acting(p))PromiseActions.queueExperience(p,xp);else{var orb=new net.minecraft.world.entity.ExperienceOrb(p.serverLevel(),p.getX(),p.getY(),p.getZ(),xp);int left=((com.devaxo.templeoftheaxolotl.mixin.PromiseExperienceRepairInvoker)orb).tota$repairPlayerItems(p,xp);if(left>0)p.giveExperiencePoints(left);}}}}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void mob(LivingDropsEvent e){
  if(e.getSource().getEntity() instanceof ServerPlayer p)e.getDrops().removeIf(d->PromiseActions.acting(p)?route(p,d):com.devaxo.templeoftheaxolotl.loot.WorldLoot.capture(p,d));
 }
}
