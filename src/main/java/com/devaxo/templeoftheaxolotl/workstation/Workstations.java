package com.devaxo.templeoftheaxolotl.workstation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.*;
public final class Workstations {
 private static final String ID="temple_of_the_axolotl";
 public static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(ID);
 public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(ID);
 public static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,ID);
 public static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create(Registries.MENU,ID);
 public static final DeferredBlock<KelpDriveBlock> DRIVE=BLOCKS.register("kelpdrive_chest",()->new KelpDriveBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CHEST).strength(3)));
 public static final DeferredItem<BlockItem> DRIVE_ITEM=ITEMS.register("kelpdrive_chest",()->new BlockItem(DRIVE.get(),new Item.Properties()));
 public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<KelpDriveEntity>> DRIVE_ENTITY=ENTITIES.register("kelpdrive_chest",()->BlockEntityType.Builder.of(KelpDriveEntity::new,DRIVE.get()).build(null));
 public static final DeferredHolder<MenuType<?>,MenuType<KelpDriveMenu>> DRIVE_MENU=MENUS.register("kelpdrive_chest",()->IMenuTypeExtension.create((id,inv,buf)->new KelpDriveMenu(id,inv,buf.readBlockPos())));
 public static final DeferredBlock<AnemoneExporterBlock> EXPORTER=BLOCKS.register("anemone_exporter",()->new AnemoneExporterBlock(BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.COLOR_CYAN).sound(SoundType.COPPER).noOcclusion().strength(3)));
 public static final DeferredItem<BlockItem> EXPORTER_ITEM=ITEMS.register("anemone_exporter",()->new BlockItem(EXPORTER.get(),new Item.Properties()));
 public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<AnemoneExporterEntity>> EXPORTER_ENTITY=ENTITIES.register("anemone_exporter",()->BlockEntityType.Builder.of(AnemoneExporterEntity::new,EXPORTER.get()).build(null));
 public static final DeferredHolder<MenuType<?>,MenuType<AnemoneExporterMenu>> EXPORTER_MENU=MENUS.register("anemone_exporter",()->IMenuTypeExtension.create((id,inv,buf)->new AnemoneExporterMenu(id,inv,buf.readBlockPos())));
 public static final DeferredHolder<MenuType<?>,MenuType<DungeonFoodBarrelMenu>> FOOD_BARREL_MENU=MENUS.register("dungeon_food_barrel",()->IMenuTypeExtension.create((id,inv,buf)->new DungeonFoodBarrelMenu(id,inv,buf.readBlockPos(),new net.minecraft.world.SimpleContainer(27))));
 public static final DeferredBlock<CelestialEnchanterBlock> ENCHANTER=BLOCKS.register("celestial_enchanter",()->new CelestialEnchanterBlock(BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.COLOR_RED).sound(SoundType.STONE).noOcclusion().lightLevel(s->7).strength(4)));
 public static final DeferredItem<BlockItem> ENCHANTER_ITEM=ITEMS.register("celestial_enchanter",()->new BlockItem(ENCHANTER.get(),new Item.Properties()));
 public static final DeferredBlock<CelestialEnchanterBlock> COSMIC_ENCHANTER=BLOCKS.register("cosmic_enchanter",()->new CelestialEnchanterBlock(BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.COLOR_RED).sound(SoundType.STONE).noOcclusion().lightLevel(s->7).strength(4)));
 public static final DeferredItem<BlockItem> COSMIC_ENCHANTER_ITEM=ITEMS.register("cosmic_enchanter",()->new BlockItem(COSMIC_ENCHANTER.get(),new Item.Properties()));
 public static final DeferredHolder<MenuType<?>,MenuType<CelestialEnchanterMenu>> ENCHANTER_MENU=MENUS.register("celestial_enchanter",()->IMenuTypeExtension.create((id,inv,buf)->new CelestialEnchanterMenu(id,inv,buf.readBlockPos())));
 private static void capabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent e){e.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK,DRIVE_ENTITY.get(),(be,side)->be.automation());}
 public static void register(IEventBus bus){bus.addListener(Workstations::capabilities);BLOCKS.register(bus);ITEMS.register(bus);ENTITIES.register(bus);MENUS.register(bus);}
}