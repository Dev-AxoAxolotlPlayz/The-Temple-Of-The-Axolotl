package com.devaxo.templeoftheaxolotl.quest;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.commands.Commands;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import com.devaxo.templeoftheaxolotl.pre07.Pre07Items;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.compass.TempleHudModules;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class QuestProgress {
 private static final String DATA="tota_quests_v1", FLAGS="tota_quest_action_flags_v1";
 public static long bits(ServerPlayer p){return p.getPersistentData().getLong(DATA);}
 private static boolean missing(ServerPlayer p,int id){return (bits(p)&(1L<<id))==0;}
 private static boolean eligible(ServerPlayer p){return !p.isCreative()&&!p.isSpectator();}
 public static void signal(ServerPlayer p,int id){if(id<0||id>=QuestCatalog.ALL.length||!eligible(p))return;long mask=1L<<id;if((bits(p)&mask)!=0)return;
  p.getPersistentData().putLong(DATA,bits(p)|mask); // one reward roll per completed quest, server-owned
  var random=p.getRandom();int xp=switch(QuestCatalog.chapter(id)){case 0->20;case 1->10;case 2->20+random.nextInt(21);default->25+random.nextInt(26);};
  p.giveExperiencePoints(xp);
  switch(QuestCatalog.chapter(id)){
   case 0->give(p,Pre07Items.STONES.get(0).get(),1+random.nextInt(3));
   case 1->{give(p,Items.TROPICAL_FISH,1+random.nextInt(4));give(p,Pre07Items.STONES.get(0).get(),1+random.nextInt(2));}
   case 2->{give(p,ModItems.STARDUST.get(),random.nextInt(3));give(p,Pre07Items.STONES.get(0).get(),random.nextInt(3));}
   default->{give(p,Pre07Items.STONES.get(1).get(),random.nextInt(2));give(p,Pre07Items.STONES.get(0).get(),1+random.nextInt(3));give(p,ModItems.RAW_AXOLITE_DUST.get(),random.nextInt(2));}
  }
  p.sendSystemMessage(Component.literal("Quest complete: "+QuestCatalog.ALL[id].title()+" (+"+xp+" XP)"));sync(p,false);
 }
 private static void give(ServerPlayer p,Item item,int n){if(n==0)return;var stack=new ItemStack(item,n);p.getInventory().add(stack);if(!stack.isEmpty())p.drop(stack,false);}
 public static void sync(ServerPlayer p,boolean open){PacketDistributor.sendToPlayer(p,new QuestPayload(bits(p),open));}
 private static boolean has(ServerPlayer p,String id){var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));return item!=Items.AIR&&p.getInventory().contains(new ItemStack(item));}
 private static boolean adv(ServerPlayer p,String id){var a=p.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",id));return a!=null&&p.getAdvancements().getOrStartProgress(a).isDone();}
 public static void flag(ServerPlayer p,int bit){if(eligible(p))p.getPersistentData().putLong(FLAGS,p.getPersistentData().getLong(FLAGS)|(1L<<bit));}
 private static boolean flagged(ServerPlayer p,int bit){return (p.getPersistentData().getLong(FLAGS)&(1L<<bit))!=0;}
 private static final String MOD="temple_of_the_axolotl:";
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p){signal(p,0);sync(p,false);}}
 @SubscribeEvent public static void clone(PlayerEvent.Clone e){for(String key:new String[]{DATA,FLAGS})e.getEntity().getPersistentData().putLong(key,e.getOriginal().getPersistentData().getLong(key));}
 @SubscribeEvent public static void commands(RegisterCommandsEvent e){e.getDispatcher().register(Commands.literal("tota").then(Commands.literal("quests").executes(c->{sync(c.getSource().getPlayerOrException(),true);return 1;})));}
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||p.tickCount%20!=0||!eligible(p))return;
  if(missing(p,3)&&p.containerMenu instanceof com.devaxo.templeoftheaxolotl.repository.CelestialRepositoryMenu)signal(p,3);
  if(missing(p,5)&&p.containerMenu instanceof com.devaxo.templeoftheaxolotl.compass.CelestialModulesMenu)signal(p,5);
  if(missing(p,9)&&has(p,MOD+"training_medal"))signal(p,9);
  if(missing(p,14)&&flagged(p,14)&&has(p,"minecraft:axolotl_bucket"))signal(p,14);

  if(missing(p,15)&&flagged(p,15)&&(TempleHudModules.getSlot(p,14).is(ModItems.ABYSSAL_COMPANION_REGISTRY.get())||TempleHudModules.getSlot(p,17).is(ModItems.ABYSSAL_COMPANION_REGISTRY.get())))signal(p,15);
  if(missing(p,16)&&adv(p,"cuisine/grass_rice_grain"))signal(p,16); // legacy acquisition advancement; vegetation attribution not exact
  if(missing(p,20)&&has(p,MOD+"koji"))signal(p,20);
  if(missing(p,26)&&has(p,"minecraft:golden_pickaxe"))signal(p,26);
  if(missing(p,27)&&has(p,MOD+"raw_axolite_dust"))signal(p,27);
  if(missing(p,31)&&has(p,MOD+"axolite_pickaxe"))signal(p,31);
  if(missing(p,32)&&has(p,MOD+"axolite_pickaxe_tier_2"))signal(p,32);
  if(missing(p,33)&&has(p,MOD+"axolite_pickaxe_tier_3"))signal(p,33);
  if(missing(p,35)&&adv(p,"shallows/discover"))signal(p,35);
  if(missing(p,36)&&p.level().dimension().equals(com.devaxo.templeoftheaxolotl.maze.ShallowsExpedition.DIMENSION))signal(p,36);
  if(missing(p,37)&&adv(p,"shallows/sentinel"))signal(p,37);
  if(missing(p,38)&&(bits(p)&(1L<<37))!=0&&has(p,MOD+"tier_1_ominous_trap_stone"))signal(p,38);
 }
 @SubscribeEvent public static void bucket(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e){if(e.getEntity() instanceof ServerPlayer p&&e.getTarget() instanceof net.minecraft.world.entity.animal.axolotl.Axolotl&&e.getItemStack().is(Items.WATER_BUCKET)&&!has(p,"minecraft:axolotl_bucket"))flag(p,14);}
 @SubscribeEvent public static void crafted(PlayerEvent.ItemCraftedEvent e){if(!(e.getEntity() instanceof ServerPlayer p))return;var id=BuiltInRegistries.ITEM.getKey(e.getCrafting().getItem()).toString();switch(id){
  case MOD+"abyssal_companion_registry"->flag(p,15);case MOD+"uncooked_rice"->signal(p,17);case MOD+"uncooked_rice_bowl"->flag(p,18);case MOD+"saltwater_bucket"->flag(p,19);
  case MOD+"fillet_knife"->signal(p,21);case MOD+"meat_tenderizer"->signal(p,22);case MOD+"tropical_fish_fillet"->signal(p,23);case MOD+"sushi_rice"->signal(p,24);case MOD+"tropical_fish_sushi"->signal(p,25);
  case MOD+"axolite_helmet",MOD+"axolite_chestplate",MOD+"axolite_leggings",MOD+"axolite_boots"->signal(p,30);case MOD+"axolite_ingot"->signal(p,29);case MOD+"tier_2_ominous_trap_stone",MOD+"tier_3_ominous_trap_stone",MOD+"tier_4_ominous_trap_stone"->signal(p,41);default->{} }
 }
 @SubscribeEvent public static void smelted(PlayerEvent.ItemSmeltedEvent e){if(!(e.getEntity() instanceof ServerPlayer p))return;String id=BuiltInRegistries.ITEM.getKey(e.getSmelting().getItem()).toString();switch(id){case MOD+"bowl_of_rice"->{if(flagged(p,18))signal(p,18);}case MOD+"salt"->{if(flagged(p,19))signal(p,19);}case MOD+"refined_axolite_dust"->signal(p,28);default->{}}}
}
