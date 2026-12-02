package com.devaxo.templeoftheaxolotl.palace;
import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.LinkedHashMap;
import java.util.Map;

/** Item IDs retained; each artwork uses one registered block with indexed physical tiles. */
public final class PalacePaintings {
 private PalacePaintings(){}
 public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TempleOfTheAxolotl.MODID);
 public static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TempleOfTheAxolotl.MODID);
 public static final Map<String,DeferredBlock<PalaceCanvasBlock>> CANVASES=new LinkedHashMap<>();
 public static final Map<String, DeferredItem<PalacePaintingItem>> ALL=new LinkedHashMap<>();
 private static void register(String id){CANVASES.put(id,BLOCKS.register("canvas_"+id,()->new PalaceCanvasBlock(id,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion().strength(0.5f).pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK).lightLevel(state->15))));ALL.put(id,ITEMS.register("painting_"+id,()->new PalacePaintingItem(id,new Item.Properties().stacksTo(16))));}
 static {
  register("diary_02");
  register("diary_08");
  register("diary_17");
  register("diary_21");
  register("diary_22");
  register("diary_24");
  register("diary_32");
  register("diary_36");
  register("diary_01");
  register("diary_20");
  register("diary_14");
  register("axocthulu_beneath_the_cosmic_temple");
  register("axoleviathan_hunting_grounds");
  register("realm_of_the_cosmic");
  register("ethereal_abyss");
  register("atlantis");
  register("smiling_abyssal_axolotl");
  register("moonlit_axolotl_reefscape");
 }
 public static void register(IEventBus bus){BLOCKS.register(bus);ITEMS.register(bus);}
}
