package com.devaxo.templeoftheaxolotl.block;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.world.level.block.*;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/** Full decorative pearl and polished emerald building families.
 * Emeralds enter ONLY through stonecutting and cannot be Celestial-Table reversed.
 */
public final class PearlEmeraldBlocks {
    private PearlEmeraldBlocks() {}
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TempleOfTheAxolotl.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TempleOfTheAxolotl.MODID);
    private static final java.util.Map<String, DeferredBlock<? extends Block>> BLOCKS_BY_ID = new java.util.LinkedHashMap<>();
    private static final java.util.Map<String, DeferredItem<BlockItem>> ITEMS_BY_ID = new java.util.LinkedHashMap<>();
    private static BlockBehaviour.Properties properties(boolean emerald) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.QUARTZ_BLOCK)
            .strength(3.0f, 6.0f).requiresCorrectToolForDrops().lightLevel(s -> emerald ? 3 : 4);
    }
    private static DeferredBlock<Block> cube(String name, boolean emerald) {
        DeferredBlock<Block> block = BLOCKS.register(name, () -> new Block(properties(emerald)));
        registerItem(name, block); return block;
    }
    private static void registerItem(String name, DeferredBlock<? extends Block> block) {
        BLOCKS_BY_ID.put(name, block);
        ITEMS_BY_ID.put(name, ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties())));
    }
    private static void shapes(String prefix, DeferredBlock<? extends Block> parent, boolean emerald) {
        registerItem(prefix + "_slab", BLOCKS.register(prefix + "_slab", () -> new SlabBlock(properties(emerald))));
        registerItem(prefix + "_stairs", BLOCKS.register(prefix + "_stairs", () -> new StairBlock(parent.get().defaultBlockState(), properties(emerald))));
        registerItem(prefix + "_wall", BLOCKS.register(prefix + "_wall", () -> new WallBlock(properties(emerald).noOcclusion())));
    }
    public static final DeferredBlock<Block> PEARL = cube("pearl", false);
    static { shapes("pearl", PEARL, false); }
    public static final DeferredBlock<Block> PEARL_BRICKS = cube("pearl_bricks", false);
    static { shapes("pearl_bricks", PEARL_BRICKS, false); }
    public static final DeferredBlock<Block> POLISHED_PEARL = cube("polished_pearl", false);
    static { shapes("polished_pearl", POLISHED_PEARL, false); }
    public static final DeferredBlock<Block> POLISHED_PEARL_BRICKS = cube("polished_pearl_bricks", false);
    static { shapes("polished_pearl_bricks", POLISHED_PEARL_BRICKS, false); }
    public static final DeferredBlock<Block> CHISELED_ABYSSAL_SANDSTONE = sandstoneCube("chiseled_abyssal_sandstone");
    public static final DeferredBlock<Block> CHISELED_PEARL = cube("chiseled_pearl", false);
    public static final DeferredBlock<Block> CHISELED_POLISHED_EMERALD = cube("chiseled_polished_emerald", true);
    public static final DeferredBlock<Block> POLISHED_EMERALD = cube("polished_emerald", true);
    static { shapes("polished_emerald", POLISHED_EMERALD, true); }
    public static final DeferredBlock<Block> POLISHED_EMERALD_BRICKS = cube("polished_emerald_bricks", true);
    static { shapes("polished_emerald_bricks", POLISHED_EMERALD_BRICKS, true); }

    // A complete, softly sparkling seabed construction palette. Sand itself
    // uses vanilla falling-sand physics; no chiseled variants are registered.
    private static BlockBehaviour.Properties sandStoneProps() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE).strength(1.2f, 4.0f)
                .requiresCorrectToolForDrops();
    }
    private static DeferredBlock<Block> sandstoneCube(String name) {
        DeferredBlock<Block> block = BLOCKS.register(name, () -> new Block(sandStoneProps()));
        registerItem(name, block); return block;
    }
    private static void sandstoneShapes(String prefix, DeferredBlock<? extends Block> parent) {
        registerItem(prefix + "_slab", BLOCKS.register(prefix + "_slab", () -> new SlabBlock(sandStoneProps())));
        registerItem(prefix + "_stairs", BLOCKS.register(prefix + "_stairs", () -> new StairBlock(parent.get().defaultBlockState(), sandStoneProps())));
        registerItem(prefix + "_wall", BLOCKS.register(prefix + "_wall", () -> new WallBlock(sandStoneProps().noOcclusion())));
    }
    public static final DeferredBlock<AbyssalSandBlock> ABYSSAL_SAND = BLOCKS.register("abyssal_sand", () ->
            new AbyssalSandBlock(new ColorRGBA(0x83E5F2), BlockBehaviour.Properties.ofFullCopy(Blocks.SAND)));
    static { registerItem("abyssal_sand", ABYSSAL_SAND); }
    public static final DeferredBlock<Block> ABYSSAL_SANDSTONE = sandstoneCube("abyssal_sandstone");
    static { sandstoneShapes("abyssal_sandstone", ABYSSAL_SANDSTONE); }
    public static final DeferredBlock<Block> CUT_ABYSSAL_SANDSTONE = sandstoneCube("cut_abyssal_sandstone");
    static { sandstoneShapes("cut_abyssal_sandstone", CUT_ABYSSAL_SANDSTONE); }
    public static final DeferredBlock<Block> SMOOTH_ABYSSAL_SANDSTONE = sandstoneCube("smooth_abyssal_sandstone");
    static { sandstoneShapes("smooth_abyssal_sandstone", SMOOTH_ABYSSAL_SANDSTONE); }
    public static final DeferredBlock<Block> ABYSSAL_GEOTHERMAL_VENT = BLOCKS.register("abyssal_geothermal_vent", () ->
            new AbyssalGeothermalVentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BASALT).strength(2.0f, 5.0f)));
    static { registerItem("abyssal_geothermal_vent", ABYSSAL_GEOTHERMAL_VENT); }
    public static final DeferredBlock<Block> JELLYFISH_FIELD_FLORA = BLOCKS.register("jellyfish_field_flora", () ->
            new JellyfishFieldFloraBlock(BlockBehaviour.Properties.of().noCollission().noOcclusion()
                    .lightLevel(state -> 2)));
    static { registerItem("jellyfish_field_flora", JELLYFISH_FIELD_FLORA); }
    // Multi-block reef-anemone geometry: base + optional middle + crown.
    // Decorative worldgen parts are separate waterlogged blocks, not glass cubes.
    public static final DeferredBlock<Block> ANEMONE_MIDDLE = BLOCKS.register("anemone_middle", () ->
            new JellyfishFieldFloraBlock(BlockBehaviour.Properties.of().noCollission().noOcclusion()));
    public static final DeferredBlock<Block> ANEMONE_CROWN = BLOCKS.register("anemone_crown", () ->
            new JellyfishFieldFloraBlock(BlockBehaviour.Properties.of().noCollission().noOcclusion()));

    // Proper 3-tier animated GeckoLib coral flora; old static anemone blocks
    // remain registered so existing worlds do not lose saved block IDs.
    private static BlockBehaviour.Properties faunaProps(){return BlockBehaviour.Properties.of()
            .noOcclusion().strength(.5f).noLootTable();}
    public static final DeferredBlock<CoralFaunaBlock> SMALL_CORAL_FLORA = BLOCKS.register("small_coral_flora",
            () -> new CoralFaunaBlock(faunaProps(),1));
    static { registerItem("small_coral_flora",SMALL_CORAL_FLORA); }
    public static final DeferredBlock<CoralFaunaBlock> MEDIUM_CORAL_FAUNA = BLOCKS.register("medium_coral_fauna",
            () -> new CoralFaunaBlock(faunaProps(),2));
    static { registerItem("medium_coral_fauna",MEDIUM_CORAL_FAUNA); }
    public static final DeferredBlock<CoralFaunaBlock> LARGE_CORAL_FAUNA = BLOCKS.register("large_coral_fauna",
            () -> new CoralFaunaBlock(faunaProps(),3));
    static { registerItem("large_coral_fauna",LARGE_CORAL_FAUNA); }
    public static final DeferredBlock<CoralFaunaPartBlock> CORAL_FAUNA_PART = BLOCKS.register("coral_fauna_part",
            () -> new CoralFaunaPartBlock(BlockBehaviour.Properties.of().noCollission().noOcclusion().noLootTable().strength(.1f)));

    public static Block get(String name) {
        var holder = BLOCKS_BY_ID.get(name);
        if (holder == null) throw new IllegalArgumentException("Unknown architectural block: " + name);
        return holder.get();
    }
    public static void register(IEventBus bus) {
        BLOCKS.register(bus); ITEMS.register(bus);
        bus.addListener(PearlEmeraldBlocks::creative);
    }
    private static void creative(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            for (var entry : ITEMS_BY_ID.entrySet()) {
                // Only Chiseled Pearl lacks approved character artwork.
                // Chiseled Polished Emerald now displays the Merolotl carving.
                if (entry.getKey().equals("chiseled_pearl")) continue;
                e.accept(entry.getValue().get());
            }
        }
    }
}
