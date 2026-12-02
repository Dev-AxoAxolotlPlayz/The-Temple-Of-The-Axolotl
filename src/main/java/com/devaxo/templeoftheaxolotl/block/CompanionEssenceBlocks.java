package com.devaxo.templeoftheaxolotl.block;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.*;
import java.util.*;

/** Decorative, non-gated derivatives of companion-awarded Essence blocks.
 * The base Essence blocks intentionally have no crafting recipe; their acquisition
 * is controlled by the already-established owner-only companion request system.
 */
public final class CompanionEssenceBlocks {
    private CompanionEssenceBlocks() {}
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TempleOfTheAxolotl.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TempleOfTheAxolotl.MODID);
    public static final Map<String, DeferredBlock<? extends Block>> BY_NAME = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<BlockItem>> CREATIVE = new LinkedHashMap<>();
    private static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.QUARTZ_BLOCK).strength(2.0F, 6.0F).requiresCorrectToolForDrops();
    }
    private static void item(String id, DeferredBlock<? extends Block> holder) {
        BY_NAME.put(id,holder);
        CREATIVE.put(id,ITEMS.register(id,()->new BlockItem(holder.get(),new Item.Properties())));
    }
    private static DeferredBlock<Block> cube(String id) {
        DeferredBlock<Block> holder = BLOCKS.register(id,()->new Block(props())); item(id,holder); return holder;
    }
    private static void shapes(String source, DeferredBlock<Block> parent) {
        String id=source+"_stairs"; item(id,BLOCKS.register(id,()->new StairBlock(parent.get().defaultBlockState(),props())));
        id=source+"_slab"; item(id,BLOCKS.register(id,()->new SlabBlock(props())));
        id=source+"_wall"; item(id,BLOCKS.register(id,()->new WallBlock(props().noOcclusion())));
    }
    private static void family(String name) {
        DeferredBlock<Block> base=cube(name+"_essence_block");
        DeferredBlock<Block> polished=cube("polished_"+name+"_essence");
        DeferredBlock<Block> bricks=cube(name+"_essence_bricks");
        cube("chiseled_"+name+"_essence");
        shapes(name+"_essence_block",base);
        shapes("polished_"+name+"_essence",polished);
        shapes(name+"_essence_bricks",bricks);
    }
    static {for(String name:List.of("above_all","wrath","axothulu","allfather"))family(name);}
    public static Block get(String id) {return Objects.requireNonNull(BY_NAME.get(id),id).get();}
    public static void register(IEventBus bus) {
        BLOCKS.register(bus);ITEMS.register(bus);bus.addListener(CompanionEssenceBlocks::creative);
    }
    private static void creative(BuildCreativeModeTabContentsEvent event) {
        if(event.getTabKey()==CreativeModeTabs.BUILDING_BLOCKS)
            for(var entry:CREATIVE.values())event.accept(entry.get());
    }
}
