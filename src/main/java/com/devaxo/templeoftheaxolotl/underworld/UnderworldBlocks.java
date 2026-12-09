package com.devaxo.templeoftheaxolotl.underworld;
import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.world.item.*;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.registries.*;
import java.util.*;
public final class UnderworldBlocks {
 public static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TempleOfTheAxolotl.MODID);
 public static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> ENTITY_TYPES=DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE,TempleOfTheAxolotl.MODID);
 public static final DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,net.minecraft.world.level.block.entity.BlockEntityType<ElysianGateEntity>> GATE_ENTITY=ENTITY_TYPES.register("elysian_gate",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(ElysianGateEntity::new,get("gates_of_elysium"),get("elysian_doors")).build(null));
 public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TempleOfTheAxolotl.MODID);
 public static final Map<String,DeferredBlock<? extends Block>> BY_NAME=new LinkedHashMap<>();
 public static final Map<String,DeferredItem<? extends Item>> CREATIVE=new LinkedHashMap<>();
 public static final Map<String,WoodType> WOODS=new LinkedHashMap<>();
 public static final String[] SOILS={"forsaken","asphodel","anguished","scorched","elysian"};
 public static final String[] FAMILIES={"hollowbark_hallow","memory","weeping_willow","scorched","soulwood"};
 public static Block get(String id){return BY_NAME.get(id).get();}
 private static <T extends Block> DeferredBlock<T> block(String id,java.util.function.Supplier<T> f){var b=BLOCKS.register(id,f);BY_NAME.put(id,b);CREATIVE.put(id,ITEMS.register(id,()->new BlockItem(b.get(),new Item.Properties())));return b;}
 private static <T extends Block> DeferredBlock<T> internal(String id,java.util.function.Supplier<T> f){var b=BLOCKS.register(id,f);BY_NAME.put(id,b);return b;}
 private static BlockBehaviour.Properties wood(){return BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_PLANKS);}
 private static BlockBehaviour.Properties elysianStone(){return BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).mapColor(MapColor.TERRACOTTA_WHITE);}
 private static BlockBehaviour.Properties plant(){return BlockBehaviour.Properties.ofFullCopy(Blocks.POPPY).noCollission().noOcclusion();}
 private static void family(String id){
  WoodType wt=WoodType.register(new WoodType(TempleOfTheAxolotl.MODID+":"+id,BlockSetType.SPRUCE));WOODS.put(id,wt);
  block(id+"_log",()->new UnderworldLog(id,false,wood()));block(id+"_wood",()->new UnderworldLog(id,true,wood()));
  block("stripped_"+id+"_log",()->new RotatedPillarBlock(wood()));block("stripped_"+id+"_wood",()->new RotatedPillarBlock(wood()));
  var planks=block(id+"_planks",()->new Block(wood()));block(id+"_stairs",()->new StairBlock(planks.get().defaultBlockState(),wood()));block(id+"_slab",()->new SlabBlock(wood()));block(id+"_planks_vertical_slab",()->new com.devaxo.templeoftheaxolotl.palace.PalaceShapeBlocks.VerticalSlab(wood().noOcclusion()));
  block(id+"_fence",()->new FenceBlock(wood().noOcclusion()));block(id+"_fence_gate",()->new FenceGateBlock(wt,wood().noOcclusion()));
  block(id+"_door",()->new DoorBlock(BlockSetType.SPRUCE,wood().noOcclusion()));block(id+"_trapdoor",()->new TrapDoorBlock(BlockSetType.SPRUCE,wood().noOcclusion()));
  block(id+"_pressure_plate",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicPlayerPressurePlate(BlockSetType.SPRUCE,wood()));block(id+"_button",()->new ButtonBlock(BlockSetType.SPRUCE,30,wood().noCollission()));
  if(!id.equals("scorched"))block(id+"_leaves",()->new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_LEAVES)));
  var sapling=block(id+"_sapling",()->new UnderworldSapling(id,BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_SAPLING).randomTicks()));internal("potted_"+id+"_sapling",()->new FlowerPotBlock(()->(FlowerPotBlock)Blocks.FLOWER_POT,sapling,BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT)));
  var standing=internal(id+"_sign",()->new StandingSignBlock(wt,wood().noOcclusion()));var wall=internal(id+"_wall_sign",()->new WallSignBlock(wt,wood().noOcclusion()));
  var hanging=internal(id+"_hanging_sign",()->new CeilingHangingSignBlock(wt,wood().noOcclusion()));var wallHang=internal(id+"_wall_hanging_sign",()->new WallHangingSignBlock(wt,wood().noOcclusion()));
  CREATIVE.put(id+"_sign",ITEMS.register(id+"_sign",()->new SignItem(new Item.Properties().stacksTo(16),standing.get(),wall.get())));
  CREATIVE.put(id+"_hanging_sign",ITEMS.register(id+"_hanging_sign",()->new HangingSignItem(hanging.get(),wallHang.get(),new Item.Properties().stacksTo(16))));
 }
 public static final DeferredBlock<FracturedObsidian> FRACTURED_OBSIDIAN=internal("fractured_obsidian",()->new FracturedObsidian(BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).strength(-1,3600000).noLootTable()));
 public static final DeferredBlock<UnderworldHellfire> HELLFIRE=internal("hellfire",()->new UnderworldHellfire(BlockBehaviour.Properties.ofFullCopy(Blocks.FIRE).strength(-1,3600000).lightLevel(s->15).noLootTable().noCollission().noOcclusion()));
 public static final DeferredBlock<DawnberryBush> DAWNBERRY_BUSH=internal("dawnberry_bush",()->new DawnberryBush(BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH).randomTicks()));
 public static final DeferredItem<Item> DAWNBERRY=ITEMS.register("dawnberry",()->new ItemNameBlockItem(DAWNBERRY_BUSH.get(),new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(.1f).build())));
 public static final DeferredItem<Item> SOULDROP=ITEMS.register("souldrop",()->new SouldropItem(new Item.Properties().food(new FoodProperties.Builder().nutrition(0).saturationModifier(0).alwaysEdible().fast().build())));
 public static final DeferredItem<Item> REVIVAL_COIN=ITEMS.register("revival_coin",()->new Item(new Item.Properties().stacksTo(1)));
 public static final DeferredItem<Item> BLESSED_REVIVAL_COIN=ITEMS.register("blessed_revival_coin",()->new Item(new Item.Properties().stacksTo(1)));
 public static final DeferredItem<Item> DAMNED_GOLD_COIN=ITEMS.register("damned_gold_coin",()->new DamnedGoldCoin(new Item.Properties().stacksTo(16)));
 public static final String[] KEY_IDS={"key_of_the_forgotten","key_of_misery","key_of_pain"};
 public static final java.util.List<DeferredItem<Item>> KEYS=new java.util.ArrayList<>();
 static {
  for(String id:KEY_IDS){var key=ITEMS.register(id,()->new Item(new Item.Properties().stacksTo(1)));KEYS.add(key);CREATIVE.put(id,key);}
  CREATIVE.put("damned_gold_coin",DAMNED_GOLD_COIN);CREATIVE.put("dawnberry",DAWNBERRY);CREATIVE.put("souldrop",SOULDROP);
  for(String f:FAMILIES)family(f);
  for(String id:SOILS){block(id+"_soil",()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT)));block(id+"_grass",()->new UnderworldGrass(id,BlockBehaviour.Properties.ofFullCopy(Blocks.GRASS_BLOCK)));}
  block("forsaken_grass_tuft",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("withered_bush",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("ghost_reed",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("asphodel",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("pale_meadow_grass",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("tall_meadow_grass",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("mourning_grass",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("weeping_fern",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("sorrow_bloom",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("gloom_bush",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("wiltroot",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("charred_brush",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("ash_grass",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("cinder_thorns",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("basalt_bloom",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("hellroot",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("elysian_grass_tuft",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("tall_elysian_grass",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("blessed_tuft",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("golden_reed",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("soulbloom_bush",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("sunveil_bush",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("halo_shrub",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("elysian_lily",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("sunpetal",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("halo_blossom",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("softglow_bloom",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("gracebell",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("paradise_orchid",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("petal_carpet",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("soul_moss",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("elysian_fern",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicGardenPlants.Plant(plant()));
  block("willow_vines",()->new UnderworldVine(plant()));
  block("forsaken_sand",()->new ColoredFallingBlock(new net.minecraft.util.ColorRGBA(0x747774),BlockBehaviour.Properties.ofFullCopy(Blocks.SAND)));
  block("asphodel_sand",()->new ColoredFallingBlock(new net.minecraft.util.ColorRGBA(0xCCCBB1),BlockBehaviour.Properties.ofFullCopy(Blocks.SAND)));
  block("anguished_sand",()->new ColoredFallingBlock(new net.minecraft.util.ColorRGBA(0x626D80),BlockBehaviour.Properties.ofFullCopy(Blocks.SAND)));
  block("scorched_sand",()->new ColoredFallingBlock(new net.minecraft.util.ColorRGBA(0x3B3634),BlockBehaviour.Properties.ofFullCopy(Blocks.SAND)));
  block("elysian_sand",()->new ColoredFallingBlock(new net.minecraft.util.ColorRGBA(0xE8DAAA),BlockBehaviour.Properties.ofFullCopy(Blocks.SAND)));
  CREATIVE.put("raw_elysian_iron",ITEMS.register("raw_elysian_iron",()->new Item(new Item.Properties())));
  CREATIVE.put("elysian_iron_ingot",ITEMS.register("elysian_iron_ingot",()->new Item(new Item.Properties())));
  block("elysian_iron_ore",()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE)));
  block("elysian_iron_block",()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)));
  var bricks=block("elysian_stone_bricks",()->new Block(elysianStone()));
  block("cracked_elysian_stone_bricks",()->new Block(elysianStone()));
  block("mossy_elysian_stone_bricks",()->new Block(elysianStone()));
  block("chiseled_elysian_stone_bricks",()->new Block(elysianStone()));
  block("elysian_stone_brick_stairs",()->new StairBlock(bricks.get().defaultBlockState(),elysianStone().noOcclusion()));
  block("elysian_stone_brick_slab",()->new SlabBlock(elysianStone()));
  block("elysian_stone_brick_wall",()->new WallBlock(elysianStone().noOcclusion()));
  block("elysian_stone_bricks_vertical_slab",()->new com.devaxo.templeoftheaxolotl.palace.PalaceShapeBlocks.VerticalSlab(elysianStone().noOcclusion()));
  block("elysian_stone_bricks_vertical_stairs",()->new com.devaxo.templeoftheaxolotl.palace.PalaceShapeBlocks.VerticalStairs(elysianStone().noOcclusion()));
  for(String id:new String[]{"elysian_pillar","elysian_wall_panel","elysian_wall_topper"})block(id,()->new Block(elysianStone()));
  block("elysian_glass",()->new com.devaxo.templeoftheaxolotl.cosmic.CosmicConnectedGlassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).noOcclusion().lightLevel(st->10)));
  block("elysian_glass_pane",()->new IronBarsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS_PANE).noOcclusion().lightLevel(st->10)));
  block("elysian_iron_bars",()->new IronBarsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS).noOcclusion()));
  for(String prefix:new String[]{"asphodel","mourning","tartarus"})for(String suffix:new String[]{"stone_bricks","pillar","wall_panel","wall_topper"})block(prefix+"_"+suffix,()->new Block(elysianStone()));
  block("gates_of_elysium",()->new ElysianGateBlock(7,8,elysianStone().noOcclusion().noLootTable()));
  block("elysian_doors",()->new ElysianGateBlock(3,3,elysianStone().noOcclusion().noLootTable()));
  block("fire_flower",()->new UnderworldFireFlower(BlockBehaviour.Properties.ofFullCopy(Blocks.ROSE_BUSH).noCollission().noOcclusion().lightLevel(st->7)));

 }
 public static void register(IEventBus bus){BLOCKS.register(bus);ITEMS.register(bus);ENTITY_TYPES.register(bus);bus.addListener(UnderworldBlocks::signEntities);bus.addListener(UnderworldBlocks::pots);}
 private static void pots(net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e){e.enqueueWork(()->{for(String f:FAMILIES)((FlowerPotBlock)Blocks.FLOWER_POT).addPlant(BY_NAME.get(f+"_sapling").getId(),BY_NAME.get("potted_"+f+"_sapling"));});}
 private static void signEntities(BlockEntityTypeAddBlocksEvent e){for(String f:FAMILIES){e.modify(BlockEntityType.SIGN,get(f+"_sign"),get(f+"_wall_sign"));e.modify(BlockEntityType.HANGING_SIGN,get(f+"_hanging_sign"),get(f+"_wall_hanging_sign"));}}
}
