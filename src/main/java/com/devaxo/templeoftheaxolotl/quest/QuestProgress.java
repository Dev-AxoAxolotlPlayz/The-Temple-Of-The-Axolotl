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
 private static final String HIGH="tota_quests_v2_high", EXTRA="tota_quests_v3_extra", MIGRATED="tota_quests_advancements_v1";
 private static String path(int id){return String.format(java.util.Locale.ROOT,"quests/q%03d",id);}
 private static net.minecraft.advancements.AdvancementHolder holder(ServerPlayer p,int id){return p.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",path(id)));}
 private static boolean missing(ServerPlayer p,int id){var a=holder(p,id);return a==null||!p.getAdvancements().getOrStartProgress(a).isDone();}
 private static boolean grant(ServerPlayer p,int id){var a=holder(p,id);return a!=null&&p.getAdvancements().award(a,"complete");}
 private static long bank(ServerPlayer p,int start){long b=0;for(int id=start;id<Math.min(start+64,QuestCatalog.ALL.length);id++)if(!missing(p,id))b|=1L<<(id-start);return b;}
 public static long bits(ServerPlayer p){return bank(p,0);}
 public static long high(ServerPlayer p){return bank(p,64);}
 public static long extra(ServerPlayer p){return bank(p,128);}
 private static void migrate(ServerPlayer p){var t=p.getPersistentData();if(t.getBoolean(MIGRATED))return;for(int i=0;i<148;i++)if((t.getLong(i<64?DATA:i<128?HIGH:EXTRA)&(1L<<(i%64)))!=0){if(holder(p,i)==null)return;grant(p,i);}t.putBoolean(MIGRATED,true);}
 private static boolean eligible(ServerPlayer p){return !p.isCreative()&&!p.isSpectator()&&!com.devaxo.templeoftheaxolotl.grave.LimboRecovery.active(p);}
 public static void signal(ServerPlayer p,int id){if(id<0||id>=QuestCatalog.ALL.length||!eligible(p))return;migrate(p);if(!missing(p,id)||!grant(p,id))return; // one reward roll per completed quest, server-owned
  var random=p.getRandom();int xp=switch(mainChapter(id)){case 0->20;case 1->10;case 2->20+random.nextInt(21);case 3->25+random.nextInt(26);default->0;};
  p.giveExperiencePoints(xp);
  switch(mainChapter(id)){
   case 0->give(p,Pre07Items.STONES.get(0).get(),1+random.nextInt(3));
   case 1->{give(p,Items.TROPICAL_FISH,1+random.nextInt(4));give(p,Pre07Items.STONES.get(0).get(),1+random.nextInt(2));}
   case 2->{give(p,ModItems.STARDUST.get(),random.nextInt(3));give(p,Pre07Items.STONES.get(0).get(),random.nextInt(3));}
   case 3->{give(p,Pre07Items.STONES.get(1).get(),random.nextInt(2));give(p,Pre07Items.STONES.get(0).get(),1+random.nextInt(3));give(p,ModItems.RAW_AXOLITE_DUST.get(),random.nextInt(2));}
  }
  galleryRewards(p);
  PacketDistributor.sendToPlayer(p,snapshot(p,false,id));
 }
 private static int mainChapter(int id){int c=QuestCatalog.chapter(id);return id<148?(c==11?10:c):c<=2?0:c<=5?1:c<=8?2:3;}
 private static void galleryRewards(ServerPlayer p){if(!eligible(p))return;var data=p.getPersistentData();var claimed=data.getCompound("tota_gallery_reward_claims");if(data.getBoolean("tota_gallery_smile_reward"))claimed.putBoolean("smiling_abyssal_axolotl",true);long bits=bits(p);for(var reward:com.devaxo.templeoftheaxolotl.palace.GalleryProgress.rewards(p.serverLevel()).entrySet()){String art=reward.getKey();if(missing(p,reward.getValue())||claimed.getBoolean(art))continue;claimed.putBoolean(art,true);give(p,com.devaxo.templeoftheaxolotl.palace.PalacePaintings.ALL.get(art).get(),1);}data.put("tota_gallery_reward_claims",claimed);}
 private static void give(ServerPlayer p,Item item,int n){if(n==0)return;var stack=new ItemStack(item,n);p.getInventory().add(stack);if(!stack.isEmpty())p.drop(stack,false);}
 private static QuestPayload snapshot(ServerPlayer p,boolean open,int id){var done=new java.util.ArrayList<Integer>();for(var q:QuestCatalog.ALL)if(!missing(p,q.id()))done.add(q.id());var audit=new java.util.HashSet<String>();return new QuestPayload(done,audit,open,id);}
 public static void sync(ServerPlayer p,boolean open){migrate(p);PacketDistributor.sendToPlayer(p,snapshot(p,open,-1));}
 private static java.util.Set<Item> owned(ServerPlayer p){
  java.util.Set<Item> items=new java.util.HashSet<>();
  for(int i=0;i<p.getInventory().getContainerSize();i++){var stack=p.getInventory().getItem(i);if(!stack.isEmpty())items.add(stack.getItem());}
  var carried=p.containerMenu.getCarried();if(!carried.isEmpty())items.add(carried.getItem());
  for(int page=0;page<com.devaxo.templeoftheaxolotl.repository.CelestialRepository.pages(p);page++)
   for(var entry:com.devaxo.templeoftheaxolotl.repository.CelestialRepository.readPage(p,page))if(!entry.sample().isEmpty())items.add(entry.sample().getItem());
  for(int slot=0;slot<18;slot++){var stack=TempleHudModules.getSlot(p,slot);if(!stack.isEmpty())items.add(stack.getItem());}
  for(var stack:com.devaxo.templeoftheaxolotl.compass.CelestialQuickPockets.storedItems(p))if(!stack.isEmpty())items.add(stack.getItem());
  return items;
 }
 private static boolean u8Gills(ItemStack s){return s.is(ModItems.ABYSSAL_GILLS.get())&&com.devaxo.templeoftheaxolotl.promise.PromiseUpgrade.level(s)==8;}
 private static boolean hasU8Gills(ServerPlayer p){
  for(int i=0;i<p.getInventory().getContainerSize();i++)if(u8Gills(p.getInventory().getItem(i)))return true;
  if(u8Gills(p.containerMenu.getCarried()))return true;
  for(int i=0;i<18;i++)if(u8Gills(TempleHudModules.getSlot(p,i)))return true;
  for(int page=0;page<com.devaxo.templeoftheaxolotl.repository.CelestialRepository.pages(p);page++)for(var entry:com.devaxo.templeoftheaxolotl.repository.CelestialRepository.readPage(p,page))if(u8Gills(entry.sample()))return true;
  for(var st:com.devaxo.templeoftheaxolotl.compass.CelestialQuickPockets.storedItems(p))if(u8Gills(st))return true;
  return false;
 }
 private static boolean has(java.util.Set<Item> items,String id){var key=ResourceLocation.parse(id);return BuiltInRegistries.ITEM.containsKey(key)&&items.contains(BuiltInRegistries.ITEM.get(key));}
 private static boolean adv(ServerPlayer p,String id){var a=p.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",id));return a!=null&&p.getAdvancements().getOrStartProgress(a).isDone();}
 public static boolean hasFlag(ServerPlayer p,int bit){return flagged(p,bit);}
 public static void flag(ServerPlayer p,int bit){if(eligible(p))p.getPersistentData().putLong(FLAGS,p.getPersistentData().getLong(FLAGS)|(1L<<bit));}
 private static boolean flagged(ServerPlayer p,int bit){return (p.getPersistentData().getLong(FLAGS)&(1L<<bit))!=0;}
 private static final String MOD="temple_of_the_axolotl:";
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p){migrate(p);signal(p,0);galleryRewards(p);sync(p,false);}}
 @SubscribeEvent public static void clone(PlayerEvent.Clone e){for(String key:new String[]{DATA,HIGH,EXTRA,FLAGS})e.getEntity().getPersistentData().putLong(key,e.getOriginal().getPersistentData().getLong(key));e.getEntity().getPersistentData().putBoolean(MIGRATED,e.getOriginal().getPersistentData().getBoolean(MIGRATED));e.getEntity().getPersistentData().put("tota_quest_demi_pairs",e.getOriginal().getPersistentData().getCompound("tota_quest_demi_pairs").copy());e.getEntity().getPersistentData().putBoolean("tota_gallery_smile_reward",e.getOriginal().getPersistentData().getBoolean("tota_gallery_smile_reward"));e.getEntity().getPersistentData().put("tota_gallery_reward_claims",e.getOriginal().getPersistentData().getCompound("tota_gallery_reward_claims").copy());}
 @SubscribeEvent public static void commands(RegisterCommandsEvent e){e.getDispatcher().register(Commands.literal("tota").then(Commands.literal("quests").executes(c->{sync(c.getSource().getPlayerOrException(),true);return 1;})));}
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||p.tickCount%20!=0||!eligible(p))return;
  galleryRewards(p);
  if(java.util.stream.IntStream.range(0,QuestCatalog.ALL.length).noneMatch(id->missing(p,id)))return;
  var items=owned(p);
  if(missing(p,123)&&p.level().getBiome(p.blockPosition()).unwrapKey().map(k->k.location().getPath().equals("pale_garden")).orElse(false))signal(p,123);
  if(missing(p,124)&&items.stream().anyMatch(i->BuiltInRegistries.ITEM.getKey(i).getPath().equals("open_eyeblossom"))&&items.stream().anyMatch(i->BuiltInRegistries.ITEM.getKey(i).getPath().equals("closed_eyeblossom")))signal(p,124);
  if(missing(p,125)&&p.level().dimension().equals(net.minecraft.world.level.Level.OVERWORLD)){var mansion=p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).get(ResourceLocation.parse("minecraft:mansion"));if(mansion!=null&&p.serverLevel().structureManager().getStructureAt(p.blockPosition(),mansion).isValid())signal(p,125);}
  if(missing(p,128)&&has(items,MOD+"jellyfish_stinger"))signal(p,128);
  if(missing(p,129)&&has(items,MOD+"ghostfish_scale"))signal(p,129);
  if(missing(p,130)&&has(items,MOD+"kraken_limb"))signal(p,130);
  if(missing(p,131)&&has(items,MOD+"angler_bulb"))signal(p,131);
  if(missing(p,132)&&has(items,MOD+"anemone_bundle"))signal(p,132);
  if(missing(p,133)&&has(items,MOD+"coral_base"))signal(p,133);
  if(missing(p,134)&&has(items,MOD+"oowoo_conduit"))signal(p,134);
  if(missing(p,138)&&has(items,MOD+"tropical_fish_drive"))signal(p,138);
  if(missing(p,139)&&has(items,MOD+"jellyfish_drive"))signal(p,139);
  if(missing(p,140)&&has(items,MOD+"ghostfish_drive"))signal(p,140);
  if(missing(p,141)&&has(items,MOD+"angler_drive"))signal(p,141);
  if(missing(p,142)&&has(items,MOD+"oowoo_furnace"))signal(p,142);
  if(missing(p,143)&&has(items,MOD+"oowoo_blast_furnace"))signal(p,143);
  if(missing(p,144)&&has(items,MOD+"divine_cluster"))signal(p,144);
  if(missing(p,145)&&has(items,MOD+"oowoo_wireless_networking"))signal(p,145);
  if(missing(p,136)&&has(items,MOD+"aquarium_cable"))signal(p,136);
  if(p.level().dimension().equals(com.devaxo.templeoftheaxolotl.abyss.AbyssTrialEvents.ABYSS)){
   var structure=p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).get(ResourceLocation.parse(MOD+"sandy_treedome"));
   if(structure!=null&&p.serverLevel().structureManager().getStructureAt(p.blockPosition(),structure).isValid()){signal(p,126);if(has(items,MOD+"abyssal_watergate"))signal(p,127);}
  }
  if(missing(p,77)&&has(items,MOD+"shard_of_divinity"))signal(p,77);
  if(missing(p,78)&&has(items,MOD+"handheld_hydraulic_press"))signal(p,78);
  if(missing(p,79)&&has(items,MOD+"reinforced_iron_plating"))signal(p,79);
  if(missing(p,80)&&has(items,MOD+"malleable_sheetmetal"))signal(p,80);
  if(missing(p,81)&&has(items,MOD+"scalding_plate"))signal(p,81);
  if(missing(p,82)&&has(items,MOD+"axolite_plating"))signal(p,82);
  if(missing(p,83)&&has(items,MOD+"annealing_kiln"))signal(p,83);
  if(missing(p,84)&&has(items,MOD+"molten_sand"))signal(p,84);
  if(missing(p,85)&&has(items,MOD+"glass_mold"))signal(p,85);
  if(missing(p,86)&&has(items,MOD+"molten_glass_in_a_mold"))signal(p,86);
  if(missing(p,87)&&has(items,MOD+"pressure_treated_acrylic_panel"))signal(p,87);
  if(missing(p,88)&&has(items,MOD+"metal_rod"))signal(p,88);
  if(missing(p,89)&&has(items,MOD+"spring"))signal(p,89);
  if(missing(p,90)&&has(items,MOD+"boom_truss_block"))signal(p,90);
  if(missing(p,91)&&has(items,MOD+"machining_block"))signal(p,91);
  if(missing(p,92)&&has(items,MOD+"washer"))signal(p,92);
  if(missing(p,93)&&has(items,MOD+"metal_gear"))signal(p,93);
  if(missing(p,94)&&has(items,MOD+"bolt"))signal(p,94);
  if(missing(p,95)&&has(items,MOD+"crane_hook"))signal(p,95);
  if(missing(p,96)&&has(items,MOD+"shipyard_crane"))signal(p,96);
  if(missing(p,97)&&has(items,MOD+"gold_paper"))signal(p,97);
  if(missing(p,98)&&has(items,MOD+"golden_tropical_fish_sushi"))signal(p,98);
  if(missing(p,99)&&has(items,MOD+"axolotls_dream_sushi"))signal(p,99);
  if(missing(p,100)&&has(items,MOD+"axolotls_oasis_sushi"))signal(p,100);
  if(missing(p,101)&&has(items,MOD+"dream_bento_box"))signal(p,101);
  if(missing(p,102)&&has(items,MOD+"white_axolotl_trophy"))signal(p,102);
  if(missing(p,103)&&has(items,MOD+"black_axolotl_trophy"))signal(p,103);
  if(missing(p,104)&&has(items,MOD+"yang_singularity"))signal(p,104);
  if(missing(p,105)&&has(items,MOD+"yin_singularity"))signal(p,105);
  if(missing(p,106)&&has(items,MOD+"ring_of_the_one"))signal(p,106);
  if(missing(p,107)&&has(items,MOD+"cosmic_enchanter"))signal(p,107);
  if(missing(p,101)&&has(items,MOD+"oasis_bento_box"))signal(p,101);
  if(missing(p,110)&&has(items,"minecraft:bedrock"))signal(p,110);
  if(missing(p,111)&&has(items,MOD+"cockpit_glass"))signal(p,111);
  if(missing(p,112)&&has(items,MOD+"air_jet_thruster"))signal(p,112);
  if(missing(p,113)&&has(items,MOD+"tail_rudder"))signal(p,113);
  if(missing(p,114)&&has(items,MOD+"shorkolotl_cockpit"))signal(p,114);
  if(missing(p,115)&&has(items,MOD+"flipper_stabilizer"))signal(p,115);
  if(missing(p,116)&&has(items,MOD+"shorkolotl_hull"))signal(p,116);
  if(missing(p,117)&&has(items,MOD+"shorkolotl_tail"))signal(p,117);
  if(missing(p,118)&&has(items,MOD+"glow_strip"))signal(p,118);
  if(missing(p,119)&&has(items,MOD+"shorkolotl_100_item"))signal(p,119);
  if(missing(p,121)&&has(items,MOD+"rivet"))signal(p,121);
  if(missing(p,122)&&hasU8Gills(p))signal(p,122);
  if(missing(p,120)&&p.level().dimension().equals(com.devaxo.templeoftheaxolotl.abyss.AbyssTrialEvents.ABYSS)&&p.getY()<=100)signal(p,120);
  if(missing(p,108)){for(int i=0;i<p.getInventory().getContainerSize();i++){var st=p.getInventory().getItem(i);if(st.is(ModItems.RING_OF_THE_ONE.get())&&com.devaxo.templeoftheaxolotl.item.RingOfTheOneItem.hasSupernova(st))signal(p,108);}}

  if(missing(p,57)&&has(items,MOD+"kelpdrive_chest"))flag(p,57);
  if(missing(p,58)&&has(items,MOD+"celestial_enchanter"))signal(p,58);
  if(missing(p,69)&&has(items,MOD+"disc_cosmic_seas"))signal(p,69);
  for(int slot=0;slot<18;slot++){var equipped=TempleHudModules.getSlot(p,slot);if(equipped.is(ModItems.ABYSS_PRESSURE_GAUGE.get()))signal(p,70);if(equipped.is(ModItems.ABYSSAL_GILLS.get()))signal(p,71);}
  if(p.level().dimension().equals(net.minecraft.world.level.Level.OVERWORLD))for(int id:new int[]{60,72})if(missing(p,id)){
    var structure=p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).get(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",id==60?"tota_thetemple":"merolotl_ruins"));
    if(structure!=null&&p.serverLevel().structureManager().getStructureAt(p.blockPosition(),structure).isValid())signal(p,id);
  }
  if(missing(p,17)&&has(items,MOD+"uncooked_rice"))signal(p,17);
  if(missing(p,44)&&has(items,"minecraft:heart_of_the_sea"))signal(p,44);
  if(missing(p,46)&&has(items,MOD+"axolite_helmet")&&has(items,MOD+"axolite_chestplate")&&has(items,MOD+"axolite_leggings")&&has(items,MOD+"axolite_boots"))signal(p,46);
  if(missing(p,51)&&has(items,MOD+"cosmic_essence"))signal(p,51);
  if(missing(p,52)&&has(items,MOD+"celestial_anvil"))signal(p,52);
  if(missing(p,56)&&TempleHudModules.getSlot(p,6).is(ModItems.CELESTIAL_ANVIL.get()))signal(p,56);
  if(missing(p,55)&&java.util.Arrays.stream(new net.minecraft.world.entity.EquipmentSlot[]{net.minecraft.world.entity.EquipmentSlot.HEAD,net.minecraft.world.entity.EquipmentSlot.CHEST,net.minecraft.world.entity.EquipmentSlot.LEGS,net.minecraft.world.entity.EquipmentSlot.FEET}).allMatch(slot->com.devaxo.templeoftheaxolotl.cosmic.CosmicOxygenUpgrade.family(p.getItemBySlot(slot))!=0&&com.devaxo.templeoftheaxolotl.cosmic.CosmicOxygenUpgrade.tier(p.getItemBySlot(slot))==8))signal(p,55);
  if(missing(p,3)&&p.containerMenu instanceof com.devaxo.templeoftheaxolotl.repository.CelestialRepositoryMenu)signal(p,3);
  if(missing(p,5)&&p.containerMenu instanceof com.devaxo.templeoftheaxolotl.compass.CelestialModulesMenu)signal(p,5);
  if(missing(p,9)&&has(items,MOD+"training_medal"))signal(p,9);
  if(missing(p,14)&&flagged(p,14)&&has(items,"minecraft:axolotl_bucket"))signal(p,14);

  if(missing(p,15)&&flagged(p,15)&&(TempleHudModules.getSlot(p,14).is(ModItems.ABYSSAL_COMPANION_REGISTRY.get())||TempleHudModules.getSlot(p,17).is(ModItems.ABYSSAL_COMPANION_REGISTRY.get())))signal(p,15);
  if(missing(p,16)&&flagged(p,16)&&has(items,MOD+"grain"))signal(p,16);
  if(missing(p,20)&&has(items,MOD+"koji"))signal(p,20);
  if(missing(p,26)&&has(items,"minecraft:golden_pickaxe"))signal(p,26);
  if(missing(p,27)&&has(items,MOD+"raw_axolite_dust"))signal(p,27);
  // Armor upgrade is awarded on taking an actual smithing result, not mere possession.
  if(missing(p,31)&&has(items,MOD+"axolite_pickaxe"))signal(p,31);
  if(missing(p,32)&&has(items,MOD+"axolite_pickaxe_tier_2"))signal(p,32);
  if(missing(p,33)&&has(items,MOD+"axolite_pickaxe_tier_3"))signal(p,33);
  if(missing(p,35)&&p.level().dimension().equals(net.minecraft.world.level.Level.OVERWORLD)){
   var structure=p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).get(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","shallows_ruin"));
   if(structure!=null&&p.serverLevel().structureManager().getStructureAt(p.blockPosition(),structure).isValid())signal(p,35);
  }
  // Entry is awarded on successful portal teleport.

  if(missing(p,38)&&Pre07Items.STONES.stream().anyMatch(stone->items.contains(stone.get())))signal(p,38);
 }
 @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGH) public static void vegetation(net.neoforged.neoforge.event.level.BlockDropsEvent e){
  if(!(e.getBreaker() instanceof ServerPlayer p)||!eligible(p))return;
  String id=BuiltInRegistries.BLOCK.getKey(e.getState().getBlock()).toString();
  if(java.util.Set.of("minecraft:short_grass","minecraft:bush","minecraft:short_dry_grass","minecraft:tall_dry_grass","minecraft:red_shrub","minecraft:fern","minecraft:tall_fern").contains(id)&&e.getDrops().stream().anyMatch(drop->drop.getItem().is(ModItems.GRAIN.get())))flag(p,16);
 }
 @SubscribeEvent public static void bucket(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e){if(e.getEntity() instanceof ServerPlayer p&&e.getTarget() instanceof net.minecraft.world.entity.animal.axolotl.Axolotl&&e.getItemStack().is(Items.WATER_BUCKET)&&!has(owned(p),"minecraft:axolotl_bucket"))flag(p,14);}
 @SubscribeEvent public static void crafted(PlayerEvent.ItemCraftedEvent e){if(!(e.getEntity() instanceof ServerPlayer p))return;var id=BuiltInRegistries.ITEM.getKey(e.getCrafting().getItem()).toString();craftedResult(p,e.getCrafting());
  switch(id){case MOD+"handheld_hydraulic_press"->signal(p,78);case MOD+"reinforced_iron_plating"->signal(p,79);case MOD+"malleable_sheetmetal"->signal(p,80);case MOD+"scalding_plate"->signal(p,81);case MOD+"axolite_plating"->signal(p,82);case MOD+"annealing_kiln"->signal(p,83);case MOD+"molten_sand"->signal(p,84);case MOD+"glass_mold"->signal(p,85);case MOD+"molten_glass_in_a_mold"->signal(p,86);case MOD+"pressure_treated_acrylic_panel"->signal(p,87);case MOD+"metal_rod"->signal(p,88);case MOD+"spring"->signal(p,89);case MOD+"boom_truss_block"->signal(p,90);case MOD+"machining_block"->signal(p,91);case MOD+"washer"->signal(p,92);case MOD+"metal_gear"->signal(p,93);case MOD+"bolt"->signal(p,94);case MOD+"rivet"->signal(p,121);case MOD+"crane_hook"->signal(p,95);case MOD+"shipyard_crane"->signal(p,96);case MOD+"gold_paper"->signal(p,97);case MOD+"golden_tropical_fish_sushi"->signal(p,98);case MOD+"axolotls_dream_sushi"->signal(p,99);case MOD+"axolotls_oasis_sushi"->signal(p,100);case MOD+"dream_bento_box",MOD+"oasis_bento_box"->signal(p,101);case MOD+"white_axolotl_trophy"->signal(p,102);case MOD+"black_axolotl_trophy"->signal(p,103);case MOD+"yang_singularity"->signal(p,104);case MOD+"yin_singularity"->signal(p,105);case MOD+"ring_of_the_one"->signal(p,106);case MOD+"cosmic_enchanter"->signal(p,107);case MOD+"cockpit_glass"->signal(p,111);case MOD+"air_jet_thruster"->signal(p,112);case MOD+"tail_rudder"->signal(p,113);case MOD+"shorkolotl_cockpit"->signal(p,114);case MOD+"flipper_stabilizer"->signal(p,115);case MOD+"shorkolotl_hull"->signal(p,116);case MOD+"shorkolotl_tail"->signal(p,117);case MOD+"glow_strip"->signal(p,118);case MOD+"shorkolotl_100_item"->signal(p,119);default->{}}
  switch(id){
  case MOD+"kelpdrive_chest"->flag(p,57);case MOD+"temple_seeker"->signal(p,59);case MOD+"axolite_pickaxe"->signal(p,31);case MOD+"axolite_pickaxe_tier_2"->signal(p,32);case MOD+"axolite_pickaxe_tier_3"->signal(p,33);case MOD+"abyssal_companion_registry"->flag(p,15);case MOD+"uncooked_rice"->signal(p,17);case MOD+"uncooked_rice_bowl"->flag(p,18);case MOD+"saltwater_bucket"->flag(p,19);
  case MOD+"fillet_knife"->signal(p,21);case MOD+"meat_tenderizer"->signal(p,22);case MOD+"tropical_fish_fillet"->signal(p,23);case MOD+"sushi_rice"->signal(p,24);case MOD+"tropical_fish_sushi"->signal(p,25);
  case MOD+"diary_of_an_axolotl"->signal(p,45);case MOD+"axolite_prongs"->signal(p,47);case MOD+"axolite_hilt"->signal(p,48);case MOD+"axolite_pommel"->signal(p,49);case MOD+"axolite_trident"->signal(p,50);case MOD+"axolite_ingot"->signal(p,29);case MOD+"tier_2_ominous_trap_stone",MOD+"tier_3_ominous_trap_stone",MOD+"tier_4_ominous_trap_stone"->{int tier=id.contains("tier_2_")?1:id.contains("tier_3_")?2:3;int total=0;for(int i=0;i<e.getInventory().getContainerSize();i++){var in=e.getInventory().getItem(i);if(in.is(Pre07Items.STONES.get(tier-1).get()))total+=in.getCount();}if(total>=8)signal(p,41);}default->{} }
 }
 @SubscribeEvent public static void smelted(PlayerEvent.ItemSmeltedEvent e){if(!(e.getEntity() instanceof ServerPlayer p))return;String id=BuiltInRegistries.ITEM.getKey(e.getSmelting().getItem()).toString();switch(id){case MOD+"bowl_of_rice"->{if(flagged(p,18))signal(p,18);}case MOD+"salt"->{if(flagged(p,19))signal(p,19);}case MOD+"refined_axolite_dust"->signal(p,28);default->{}}}

 public static void craftedResult(ServerPlayer p,ItemStack s){if(!eligible(p))return;
  if(s.is(ModItems.AXOLOTL_ABSOLUTE.get()))signal(p,150);if(s.is(ModItems.AXOLOTL_CHESTPLATE.get()))signal(p,151);if(s.is(ModItems.AXOLOTL_LEGGINGS.get()))signal(p,152);if(s.is(ModItems.AXOLOTL_BOOTS.get()))signal(p,153);
  var kind=com.devaxo.templeoftheaxolotl.entity.NoodleInnates.kind(s);var traits=com.devaxo.templeoftheaxolotl.entity.NoodleInnates.traits(s);
  var standard=java.util.List.of("creeper_sense","blink","impervious","devilish","angelic","berserker","tank","prospector","ghost","driller","gill_knowledge","green_flippers");int i=standard.indexOf(kind);if(i>=0){signal(p,154);signal(p,155+i);}if(kind.equals("demi")&&traits.isEmpty())signal(p,167);
  if(com.devaxo.templeoftheaxolotl.entity.NoodleInnates.fused(s)&&traits.size()==2&&com.devaxo.templeoftheaxolotl.entity.NoodleInnates.validPair(traits.get(0),traits.get(1))){var set=new java.util.TreeSet<>(traits);String pair=String.join(":",set);var data=p.getPersistentData();var pairs=data.getCompound("tota_quest_demi_pairs");pairs.putBoolean(pair,true);data.put("tota_quest_demi_pairs",pairs);if(pairs.getAllKeys().size()>=6)signal(p,168);}
  if(kind.equals("quasi")&&new java.util.HashSet<>(traits).size()==4)signal(p,169);
 }
 public static void companionInnates(ServerPlayer p,com.devaxo.templeoftheaxolotl.entity.AbyssalAxolotlEntity a,int slots){String[][] pairs={{"ghost","angelic"},{"ghost","prospector"},{"devilish","prospector"},{"driller","prospector"},{"driller","ghost"},{"driller","angelic"}};int n=0;for(int i=0;i<pairs.length;i++)if(a.hasInnate(pairs[i][0])&&a.hasInnate(pairs[i][1])){signal(p,170+i);n++;}if(a.hasInnate("driller")&&a.hasInnate("prospector")&&a.hasInnate("angelic"))signal(p,176);if(n>=2)signal(p,177);if(n>=3)signal(p,178);if(slots==5)signal(p,179);}
}
