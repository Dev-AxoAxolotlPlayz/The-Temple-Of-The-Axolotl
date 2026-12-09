package com.devaxo.templeoftheaxolotl.maze;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class TempleDeathProtection {
 private static final String PENDING="tota_lethal_ejection";
 private static boolean temple(ServerPlayer p){var d=p.level().dimension();return d.equals(TempleDimensionManager.TEMPLE_DIMENSION)||d.equals(ShallowsExpedition.DIMENSION)||d.equals(OriginTempleState.DIMENSION);}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void death(LivingDeathEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p)||!temple(p))return;
  e.setCanceled(true);p.setHealth(p.getMaxHealth());p.clearFire();p.fallDistance=0;
  if(!p.getPersistentData().getBoolean(PENDING)){
   p.getPersistentData().putBoolean(PENDING,true);
   com.devaxo.templeoftheaxolotl.quest.QuestProgress.signal(p,43);
   if(p.level().dimension().equals(TempleDimensionManager.TEMPLE_DIMENSION)) com.devaxo.templeoftheaxolotl.loot.DungeonRewardInventory.fail(p);
   p.displayClientMessage(Component.literal("The Temple ejects you before your final breath."),true);
  }
 }
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
  if(!(e.getEntity() instanceof ServerPlayer p)||!p.getPersistentData().getBoolean(PENDING))return;
  if(temple(p)){
   p.setHealth(p.getMaxHealth());p.clearFire();p.fallDistance=0;p.setAirSupply(p.getMaxAirSupply());
   if(p.level().dimension().equals(ShallowsExpedition.DIMENSION))ShallowsExpedition.exit(p);
   else if(p.level().dimension().equals(OriginTempleState.DIMENSION))OriginTempleTravel.rescueExit(p);
   else if(TempleTravel.exit(p))com.devaxo.templeoftheaxolotl.quest.QuestProgress.signal(p,68);
  }
  if(!temple(p))p.getPersistentData().remove(PENDING);
 }
}
