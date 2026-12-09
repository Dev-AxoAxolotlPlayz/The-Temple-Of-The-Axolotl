package com.devaxo.templeoftheaxolotl.furnace;
import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.*;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
public final class FurnaceRegistries {
 public static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,TempleOfTheAxolotl.MODID);
 public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<OowooFurnaceEntity>> FURNACE=ENTITIES.register("oowoo_furnace",()->BlockEntityType.Builder.of(OowooFurnaceEntity::new,ModBlocks.OOWOO_FURNACE.get(),ModBlocks.OOWOO_BLAST_FURNACE.get()).build(null));
 public static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create(Registries.MENU,TempleOfTheAxolotl.MODID);
 public static final DeferredHolder<MenuType<?>,MenuType<OowooFurnaceMenu>> MENU=MENUS.register("oowoo_furnace",()->IMenuTypeExtension.create((id,inv,buf)->new OowooFurnaceMenu(id,inv,buf.readBlockPos(),buf.readBoolean()?buf.readBlockPos():null,false)));
 public static final DeferredHolder<MenuType<?>,MenuType<OowooFurnaceMenu>> BLAST_MENU=MENUS.register("oowoo_blast_furnace",()->IMenuTypeExtension.create((id,inv,buf)->new OowooFurnaceMenu(id,inv,buf.readBlockPos(),buf.readBoolean()?buf.readBlockPos():null,true)));
}
