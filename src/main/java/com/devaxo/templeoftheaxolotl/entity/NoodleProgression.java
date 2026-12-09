package com.devaxo.templeoftheaxolotl.entity;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class NoodleProgression {
 private static final String DISCOVERY="tota_survival_discovery";
 public static boolean survival(ServerPlayer p){return p.gameMode.getGameModeForPlayer()==GameType.SURVIVAL;}
 public static void discover(ServerPlayer p,ItemStack stack){
  if(!survival(p)||stack.isEmpty())return;
  String id=BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
  CompoundTag seen=p.getPersistentData().getCompound(DISCOVERY);
  if(!seen.getBoolean(id)){seen.putBoolean(id,true);p.getPersistentData().put(DISCOVERY,seen);}
 }
 public static boolean known(ServerPlayer p,Item item){return p.getPersistentData().getCompound(DISCOVERY).getBoolean(BuiltInRegistries.ITEM.getKey(item).toString());}
 @SubscribeEvent public static void pickup(ItemEntityPickupEvent.Post e){if(e.getPlayer() instanceof ServerPlayer p&&!e.getItemEntity().getPersistentData().getBoolean("tota_noodle_fetch"))discover(p,e.getOriginalStack());}
 @SubscribeEvent public static void crafted(PlayerEvent.ItemCraftedEvent e){if(e.getEntity() instanceof ServerPlayer p)discover(p,e.getCrafting());}
 @SubscribeEvent public static void smelted(PlayerEvent.ItemSmeltedEvent e){if(e.getEntity() instanceof ServerPlayer p)discover(p,e.getSmelting());}
 @SubscribeEvent public static void clone(PlayerEvent.Clone e){if(e.getOriginal().getPersistentData().contains(DISCOVERY))e.getEntity().getPersistentData().put(DISCOVERY,e.getOriginal().getPersistentData().getCompound(DISCOVERY).copy());}
 public static int threshold(int level){return 100+20*(Math.max(1,level)-1);}
 public static int baseXp(int level){int n=Math.max(0,Math.min(49,level-1));return 100*n+10*n*(n-1);}
 public static int level(int xp){int l=1;while(l<50&&xp>=baseXp(l+1))l++;return l;}
 public static int progress(int xp){return Math.max(0,xp-baseXp(level(xp)));}
 public static int rarity(Item item){String id=BuiltInRegistries.ITEM.getKey(item).getPath();return switch(id){
 case "ancient_debris" -> 4;
 case "diamond","emerald","ghast_tear","nautilus_shell","phantom_membrane","rabbit_foot","blaze_rod","ender_pearl" -> 3;
 case "lapis_lazuli","redstone","quartz","amethyst_shard","glowstone_dust","obsidian","crying_obsidian","gunpowder","slime_ball","prismarine_shard","prismarine_crystals" -> 2;
 default -> 1;};}
 public static int minLevel(Item item){return switch(rarity(item)){case 4->26;case 3->16;case 2->6;default->1;};}
 public static int allowance(int level){return Math.min(64,4+2*(level-1));}
 public static long cooldown(Map<Item,Integer> plan){long extra=0;for(var e:plan.entrySet())extra+=(long)e.getValue()*rarity(e.getKey())*20;return 2400+extra;}
 public static boolean permit(ServerPlayer p,AbyssalAxolotlEntity a,Map<Item,Integer> plan){
  if(!survival(p)||a.busy()||plan.isEmpty())return false;
  long wait=a.fetchReadyAt()-p.level().getGameTime();
  if(wait>0){p.sendSystemMessage(Component.literal("Fetch cooldown: "+((wait+19)/20)+"s"));return false;}
  int total=0;
  for(var e:plan.entrySet()){
   if(e.getValue()<1||NoodleFetchRules.forbidden(e.getKey())||!known(p,e.getKey())||a.noodleLevel()<minLevel(e.getKey())){p.sendSystemMessage(Component.literal("Resource not yet discovered or unlocked: "+e.getKey().getDescription().getString()));return false;}
   total+=e.getValue();if(total>allowance(a.noodleLevel())){p.sendSystemMessage(Component.literal("This noodle can fetch up to "+allowance(a.noodleLevel())+" items per trip."));return false;}
  }
  return true;
 }
}
