package com.devaxo.templeoftheaxolotl.repository;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.InteractionHand;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl") public final class RepositoryBuildingEvents {
 private record Pending(int slot,ItemStack sample,long tick){}
 private static final java.util.Map<ServerPlayer,Pending> attempted=new java.util.WeakHashMap<>();
 private static final java.util.Map<ServerPlayer,Pending> pending=new java.util.WeakHashMap<>();
 @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void before(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e){
  if(!(e.getEntity() instanceof ServerPlayer p)||e.getHand()!=InteractionHand.MAIN_HAND)return;attempted.remove(p);var hand=p.getMainHandItem();if(!e.isCanceled()&&!p.isCreative()&&!p.isSpectator()&&RepositoryUpgrade.refill(p)&&hand.getCount()==1&&hand.getItem() instanceof BlockItem)attempted.put(p,new Pending(p.getInventory().selected,hand.copyWithCount(1),p.serverLevel().getGameTime()));}
 @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void placed(BlockEvent.EntityPlaceEvent e){
  if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator()||!RepositoryUpgrade.refill(p))return;
  var q=attempted.remove(p);if(q==null||q.slot()!=p.getInventory().selected||q.tick()!=p.serverLevel().getGameTime()||!(q.sample().getItem() instanceof BlockItem block)||!e.getPlacedBlock().is(block.getBlock()))return;pending.put(p,q);
 }
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p))return;Pending q=pending.remove(p);if(q==null||!RepositoryUpgrade.refill(p)||!p.isAlive()||p.getInventory().selected!=q.slot()||!p.getInventory().getItem(q.slot()).isEmpty()||p.serverLevel().getGameTime()-q.tick()>2)return;
 int n=CelestialRepository.takeMatching(p,q.sample(),q.sample().getMaxStackSize());if(n>0){p.getInventory().setItem(q.slot(),q.sample().copyWithCount(n));p.inventoryMenu.broadcastChanges();}}
}