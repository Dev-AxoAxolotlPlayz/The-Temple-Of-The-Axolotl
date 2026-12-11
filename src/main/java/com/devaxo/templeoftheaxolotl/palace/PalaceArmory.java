package com.devaxo.templeoftheaxolotl.palace;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PalaceArmory {
 private PalaceArmory(){}
 public static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TempleOfTheAxolotl.MODID);
 public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TempleOfTheAxolotl.MODID);
 public static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,TempleOfTheAxolotl.MODID);
 public static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create(Registries.MENU,TempleOfTheAxolotl.MODID);
 public static final DeferredBlock<CelestialArmorDisplayBlock> BLOCK=BLOCKS.register("celestial_armor_display",()->new CelestialArmorDisplayBlock(BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.QUARTZ).sound(net.minecraft.world.level.block.SoundType.STONE).noOcclusion().strength(2.5f).pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));
 public static final DeferredItem<BlockItem> ITEM=ITEMS.register("celestial_armor_display",()->new BlockItem(BLOCK.get(),new Item.Properties()));
 public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<CelestialArmorDisplayEntity>> ENTITY=ENTITIES.register("celestial_armor_display",()->BlockEntityType.Builder.of(CelestialArmorDisplayEntity::new,BLOCK.get()).build(null));
 public static final DeferredHolder<MenuType<?>,MenuType<CelestialArmorDisplayMenu>> MENU=MENUS.register("celestial_armor_display",()->IMenuTypeExtension.create((id,inv,buf)->new CelestialArmorDisplayMenu(id,inv,buf.readBlockPos())));
 public static final DeferredBlock<CelestialWallDisplayBlock> WALL=BLOCKS.register("celestial_wall_display",()->new CelestialWallDisplayBlock(BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.QUARTZ).sound(net.minecraft.world.level.block.SoundType.METAL).noOcclusion().strength(1.5f).pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));
 public static final DeferredItem<BlockItem> WALL_ITEM=ITEMS.register("celestial_wall_display",()->new BlockItem(WALL.get(),new Item.Properties()));
 public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<CelestialWallDisplayEntity>> WALL_ENTITY=ENTITIES.register("celestial_wall_display",()->BlockEntityType.Builder.of(CelestialWallDisplayEntity::new,WALL.get()).build(null));
 public static void register(IEventBus bus){BLOCKS.register(bus);ITEMS.register(bus);ENTITIES.register(bus);MENUS.register(bus);}
}
