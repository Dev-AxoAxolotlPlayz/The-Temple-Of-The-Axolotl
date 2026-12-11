package com.devaxo.templeoftheaxolotl.registry;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.block.TemplePortalBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/** Register the portal block and its matching inventory item. */
public final class ModBlocks {
    private ModBlocks() {}

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(TempleOfTheAxolotl.MODID);
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(TempleOfTheAxolotl.MODID);
    public static void addCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(TEMPLE_PORTAL_ITEM.get());
            event.accept(OOWOO_CONDUIT_ITEM.get());
            event.accept(AQUARIUM_CABLE_ITEM.get());
            event.accept(AQUARIUM_BLOCK_ITEM.get());
            event.accept(STARRY_PEDESTAL_ITEM.get());
            event.accept(CELESTIAL_TABLE_ITEM.get());
            event.accept(CELESTIAL_GRINDSTONE_ITEM.get());
            event.accept(CORAL_REEF_ITEM.get());
            event.accept(REEF_DASHBOARD_ITEM.get());
            event.accept(OOWOO_PRINTER_ITEM.get());
            event.accept(DIVINE_CLUSTER_ITEM.get());
            event.accept(ABYSSAL_CHEST_ITEM.get());
            event.accept(SHALLOWS_PORTAL_ITEM.get());
            event.accept(SHALLOWS_EXIT_PORTAL_ITEM.get());
            event.accept(LORE_BLOCK_ITEM.get());
            event.accept(BROKEN_LORE_BLOCK_ITEM.get());
            event.accept(ABYSSAL_LORE_BLOCK_ITEM.get());
            event.accept(BROKEN_ABYSSAL_LORE_BLOCK_ITEM.get());
            event.accept(DIARY_ITEM.get());
            event.accept(FIELD_GUIDE_ITEM.get());
            event.accept(CELESTIAL_PALACE_SEED_ITEM.get());
            event.accept(CELESTIAL_PALACE_SEED_TWO_ITEM.get());
        }
    }

    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.block.AbyssalChestBlock> ABYSSAL_CHEST =
            BLOCKS.register("abyssal_chest", () -> new com.devaxo.templeoftheaxolotl.block.AbyssalChestBlock(
                    BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK).sound(net.minecraft.world.level.block.SoundType.STONE).strength(2.5f).noOcclusion().lightLevel(s->7).pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));
    public static final DeferredItem<BlockItem> ABYSSAL_CHEST_ITEM = ITEMS.register("abyssal_chest",
            () -> new BlockItem(ABYSSAL_CHEST.get(), new Item.Properties()));

    // Temporary, light-emitting celestial ground residue left by the companion.
    public static final DeferredBlock<Block> CELESTIAL_FOOTSTEP = BLOCKS.register("celestial_footstep",
            () -> new com.devaxo.templeoftheaxolotl.block.CelestialFootstepBlock(
                    BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.COLOR_CYAN)
                            .noCollission().noOcclusion().instabreak().noLootTable()
                            .lightLevel(state -> 4)));

    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.grave.GravePotBlock> PEARLESCENT_GRAVE = BLOCKS.register("pearlescent_grave", () -> new com.devaxo.templeoftheaxolotl.grave.GravePotBlock(BlockBehaviour.Properties.of().strength(-1,3600000).forceSolidOn().noOcclusion().noLootTable().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));

    // Axolite: two variants with a shared Golden Pickaxe harvesting restriction.
    public static final DeferredBlock<Block> AXOLITE_ORE = BLOCKS.register("axolite_ore", () ->
            new com.devaxo.templeoftheaxolotl.axolite.AxoliteOreBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_ORE).lightLevel(state -> 3)));
    public static final DeferredBlock<Block> DEEPSLATE_AXOLITE_ORE = BLOCKS.register("deepslate_axolite_ore", () ->
            new com.devaxo.templeoftheaxolotl.axolite.AxoliteOreBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_REDSTONE_ORE).lightLevel(state -> 3)));
    public static final DeferredItem<BlockItem> AXOLITE_ORE_ITEM = ITEMS.register("axolite_ore", () -> new BlockItem(AXOLITE_ORE.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> DEEPSLATE_AXOLITE_ORE_ITEM = ITEMS.register("deepslate_axolite_ore", () -> new BlockItem(DEEPSLATE_AXOLITE_ORE.get(), new Item.Properties()));

    public static final DeferredBlock<Block> OOWOO_PRINTER = BLOCKS.register("oowoo_printer", () -> new com.devaxo.templeoftheaxolotl.reef.OowooPrinterBlock(BlockBehaviour.Properties.of().strength(4.0F).mapColor(net.minecraft.world.level.material.MapColor.COLOR_CYAN)));
    public static final DeferredItem<BlockItem> OOWOO_PRINTER_ITEM = ITEMS.register("oowoo_printer", () -> new BlockItem(OOWOO_PRINTER.get(), new Item.Properties()));
    public static final DeferredBlock<Block> OOWOO_FURNACE = BLOCKS.register("oowoo_furnace", () -> new com.devaxo.templeoftheaxolotl.furnace.OowooFurnaceBlock(BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.COLOR_CYAN).strength(3.5F)));
    public static final DeferredItem<BlockItem> OOWOO_FURNACE_ITEM = ITEMS.register("oowoo_furnace", () -> new BlockItem(OOWOO_FURNACE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> OOWOO_BLAST_FURNACE = BLOCKS.register("oowoo_blast_furnace", () -> new com.devaxo.templeoftheaxolotl.furnace.OowooFurnaceBlock(BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.COLOR_CYAN).strength(3.5F)));
    public static final DeferredItem<BlockItem> OOWOO_BLAST_FURNACE_ITEM = ITEMS.register("oowoo_blast_furnace", () -> new BlockItem(OOWOO_BLAST_FURNACE.get(), new Item.Properties()));
    // Stage-one Annealing Kiln: placeable cyan workstation shell; inventory/processing follows in next phase.
    public static final DeferredBlock<Block> ANNEALING_KILN = BLOCKS.register("annealing_kiln",
            () -> new com.devaxo.templeoftheaxolotl.kiln.AnnealingKilnBlock(BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.COLOR_CYAN).strength(3.5F)));
    public static final DeferredItem<BlockItem> ANNEALING_KILN_ITEM = ITEMS.register("annealing_kiln",
            () -> new BlockItem(ANNEALING_KILN.get(), new Item.Properties()));

    /** Supernova-treated bedrock; mined through the ring's 600-tick server-controlled ritual. */
    public static final DeferredBlock<Block> STAR_BLASTED_BEDROCK =
            BLOCKS.register("star_blasted_bedrock", () -> new Block(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK)
                            .strength(1000000.0F, 3600000.0F).noLootTable()));

    public static final DeferredBlock<TemplePortalBlock> TEMPLE_PORTAL =
            BLOCKS.register("temple_portal", () -> new TemplePortalBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.EMERALD_BLOCK)
                            .strength(-1.0F, 3600000.0F)
                            .noLootTable()));

    /** Luminous sea-lantern-style entrance to Eldritch Waters. */
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.block.EldritchWatersPortalBlock> ELDRITCH_WATERS_PORTAL =
            BLOCKS.register("eldritch_waters_portal", () -> new com.devaxo.templeoftheaxolotl.block.EldritchWatersPortalBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.SEA_LANTERN).lightLevel(state -> 15).strength(-1.0F, 3600000.0F).noLootTable()));
    public static final DeferredItem<BlockItem> ELDRITCH_WATERS_PORTAL_ITEM = ITEMS.register("eldritch_waters_portal",
            () -> new BlockItem(ELDRITCH_WATERS_PORTAL.get(), new Item.Properties()));

    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.block.ShallowsPortalBlock> SHALLOWS_PORTAL =
            BLOCKS.register("shallows_portal", () -> new com.devaxo.templeoftheaxolotl.block.ShallowsPortalBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.LAPIS_BLOCK).strength(-1.0F, 3600000.0F).noLootTable(), false));
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.block.ShallowsPortalBlock> SHALLOWS_EXIT_PORTAL =
            BLOCKS.register("shallows_exit_portal", () -> new com.devaxo.templeoftheaxolotl.block.ShallowsPortalBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_BLOCK).strength(-1.0F, 3600000.0F).noLootTable(), true));
    public static final DeferredItem<BlockItem> SHALLOWS_PORTAL_ITEM = ITEMS.register("shallows_portal",
            () -> new BlockItem(SHALLOWS_PORTAL.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> SHALLOWS_EXIT_PORTAL_ITEM = ITEMS.register("shallows_exit_portal",
            () -> new BlockItem(SHALLOWS_EXIT_PORTAL.get(), new Item.Properties()));

    public static final DeferredBlock<Block> ABYSSAL_TORCH = BLOCKS.register("abyssal_torch",
            () -> new com.devaxo.templeoftheaxolotl.block.AbyssalTorchBlock(
                    BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.DEEPSLATE).sound(net.minecraft.world.level.block.SoundType.DEEPSLATE).strength(2.5F).noOcclusion().lightLevel(state -> 15)));

    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.abyss.WatergateBlock> ABYSSAL_WATERGATE =
            BLOCKS.register("abyssal_watergate", () -> new com.devaxo.templeoftheaxolotl.abyss.WatergateBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.PRISMARINE).noOcclusion().strength(-1.0F, 3600000.0F).noLootTable()));
    /** Single-use personal return anchor, placed only in the Ethereal Abyss. */
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.abyss.AbyssExtractionAnchorBlock> ABYSS_EXTRACTION_ANCHOR =
            BLOCKS.register("abyss_extraction_anchor", () -> new com.devaxo.templeoftheaxolotl.abyss.AbyssExtractionAnchorBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.SEA_LANTERN).strength(2.0F).noLootTable()));
    public static final DeferredItem<BlockItem> ABYSS_EXTRACTION_ANCHOR_ITEM = ITEMS.register("abyss_extraction_anchor",
            () -> new BlockItem(ABYSS_EXTRACTION_ANCHOR.get(), new Item.Properties().stacksTo(1)));

    // Invisible solid blocks for the Watergate's two pillars and top lintel.
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.abyss.WatergateFrameBlock> ABYSSAL_WATERGATE_FRAME =
            BLOCKS.register("abyssal_watergate_frame", () -> new com.devaxo.templeoftheaxolotl.abyss.WatergateFrameBlock(
                    BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.NONE).strength(-1.0F, 3600000.0F).noOcclusion().noLootTable()));

    public static final DeferredItem<BlockItem> ABYSSAL_WATERGATE_ITEM = ITEMS.register("abyssal_watergate",
            () -> new com.devaxo.templeoftheaxolotl.item.StructureGeoBlockItem(ABYSSAL_WATERGATE.get(), new Item.Properties(), "abyssal_watergate"));

    /** Placeable dark Celestial Anvil; vanilla anvil interaction and geometry. */
    public static final DeferredBlock<Block> CELESTIAL_ANVIL_BLOCK =
            BLOCKS.register("celestial_anvil", () -> new com.devaxo.templeoftheaxolotl.eclipse.EclipseAltarBlock(
                    BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.METAL).strength(5.0F, 1200.0F).lightLevel(state -> 3)));

    // One-use lore sources: the intact version transforms into the globally depleted variant.
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.lore.LoreBlock> LORE_BLOCK =
            BLOCKS.register("lore_block", () -> new com.devaxo.templeoftheaxolotl.lore.LoreBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).noOcclusion().strength(-1.0F, 3600000.0F).noLootTable()));
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.lore.BrokenLoreBlock> BROKEN_LORE_BLOCK =
            BLOCKS.register("broken_lore_block", () -> new com.devaxo.templeoftheaxolotl.lore.BrokenLoreBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).noOcclusion().strength(-1.0F, 3600000.0F).noLootTable()));
    // Abyss discoveries use their own block IDs and persistence, but the Diary's art assets.
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.lore.AbyssalLoreBlock> ABYSSAL_LORE_BLOCK =
            BLOCKS.register("abyssal_lore_block", () -> new com.devaxo.templeoftheaxolotl.lore.AbyssalLoreBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).noOcclusion().strength(-1.0F, 3600000.0F).noLootTable(), false));
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.lore.AbyssalLoreBlock> BROKEN_ABYSSAL_LORE_BLOCK =
            BLOCKS.register("broken_abyssal_lore_block", () -> new com.devaxo.templeoftheaxolotl.lore.AbyssalLoreBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).noOcclusion().strength(-1.0F, 3600000.0F).noLootTable(), true));
    public static final DeferredItem<com.devaxo.templeoftheaxolotl.lore.LoreBlockItem> ABYSSAL_LORE_BLOCK_ITEM = ITEMS.register("abyssal_lore_block",
            () -> new com.devaxo.templeoftheaxolotl.lore.LoreBlockItem(ABYSSAL_LORE_BLOCK.get(), new Item.Properties(), false));
    public static final DeferredItem<com.devaxo.templeoftheaxolotl.lore.LoreBlockItem> BROKEN_ABYSSAL_LORE_BLOCK_ITEM = ITEMS.register("broken_abyssal_lore_block",
            () -> new com.devaxo.templeoftheaxolotl.lore.LoreBlockItem(BROKEN_ABYSSAL_LORE_BLOCK.get(), new Item.Properties(), true));

    public static final DeferredItem<com.devaxo.templeoftheaxolotl.lore.LoreBlockItem> LORE_BLOCK_ITEM = ITEMS.register("lore_block",
            () -> new com.devaxo.templeoftheaxolotl.lore.LoreBlockItem(LORE_BLOCK.get(), new Item.Properties(), false));
    public static final DeferredItem<com.devaxo.templeoftheaxolotl.lore.LoreBlockItem> BROKEN_LORE_BLOCK_ITEM = ITEMS.register("broken_lore_block",
            () -> new com.devaxo.templeoftheaxolotl.lore.LoreBlockItem(BROKEN_LORE_BLOCK.get(), new Item.Properties(), true));

    public static final DeferredItem<com.devaxo.templeoftheaxolotl.guide.FieldGuideItem> FIELD_GUIDE_ITEM =
            ITEMS.register("axolotls_field_guide", () -> new com.devaxo.templeoftheaxolotl.guide.FieldGuideItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<com.devaxo.templeoftheaxolotl.lore.DiaryItem> DIARY_ITEM =
            ITEMS.register("diary_of_an_axolotl", () -> new com.devaxo.templeoftheaxolotl.lore.DiaryItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<BlockItem> TEMPLE_PORTAL_ITEM =
            ITEMS.register("temple_portal", () ->
                    new BlockItem(TEMPLE_PORTAL.get(), new Item.Properties()));


    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.shipyard.ShipyardCraneBlock> SHIPYARD_CRANE =
            BLOCKS.register("shipyard_crane", () -> new com.devaxo.templeoftheaxolotl.shipyard.ShipyardCraneBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WARPED_HYPHAE).strength(4.0F).noOcclusion()));
    public static final DeferredItem<BlockItem> SHIPYARD_CRANE_ITEM = ITEMS.register("shipyard_crane",
            () -> new com.devaxo.templeoftheaxolotl.item.StructureGeoBlockItem(SHIPYARD_CRANE.get(), new Item.Properties(), "shipyard_crane"));

    // Independent workstation: a normal 3x3 crafting table plus canonical reverse crafting.
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.celestial.CelestialTableBlock> CELESTIAL_TABLE =
            BLOCKS.register("celestial_table", () -> new com.devaxo.templeoftheaxolotl.celestial.CelestialTableBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE).strength(3.5f)));
    public static final DeferredItem<BlockItem> CELESTIAL_TABLE_ITEM = ITEMS.register("celestial_table",
            () -> new com.devaxo.templeoftheaxolotl.item.StructureGeoBlockItem(CELESTIAL_TABLE.get(),new Item.Properties(),"celestial_table"));

    // V32 Reef.IO foundation blocks (functional block entities and seating follow in later stages).
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.reef.StarryPedestalBlock> STARRY_PEDESTAL =
            BLOCKS.register("starry_pedestal", () -> new com.devaxo.templeoftheaxolotl.reef.StarryPedestalBlock(
                    BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK).sound(net.minecraft.world.level.block.SoundType.STONE).strength(4f).noOcclusion().lightLevel(s->0)));
    public static final DeferredItem<BlockItem> STARRY_PEDESTAL_ITEM = ITEMS.register("starry_pedestal",
            () -> new com.devaxo.templeoftheaxolotl.item.StructureGeoBlockItem(STARRY_PEDESTAL.get(),new Item.Properties(),"starry_pedestal"));
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.reef.AquariumCableBlock> AQUARIUM_CABLE =
            BLOCKS.register("aquarium_cable", () -> new com.devaxo.templeoftheaxolotl.reef.AquariumCableBlock(
                    BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.COLOR_CYAN)
                    .strength(2.8f).noOcclusion().lightLevel(s -> s.getValue(com.devaxo.templeoftheaxolotl.reef.AquariumCableBlock.ACTIVE) ? 12 : 2)));
    public static final DeferredItem<BlockItem> AQUARIUM_CABLE_ITEM = ITEMS.register("aquarium_cable",
            () -> new BlockItem(AQUARIUM_CABLE.get(),new Item.Properties()));
    // Decorative connected aquarium; bucket-backed fish displays, never part of OowoO wiring.
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.reef.AquariumBlock> AQUARIUM_BLOCK =
            BLOCKS.register("aquarium_block", () -> new com.devaxo.templeoftheaxolotl.reef.AquariumBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).mapColor(net.minecraft.world.level.material.MapColor.COLOR_CYAN)
                            .strength(0.8f).noOcclusion().lightLevel(state -> 5)));
    public static final DeferredItem<BlockItem> AQUARIUM_BLOCK_ITEM = ITEMS.register("aquarium_block",
            () -> new BlockItem(AQUARIUM_BLOCK.get(), new Item.Properties()));
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.reef.CelestialGrindstoneBlock> CELESTIAL_GRINDSTONE =
            BLOCKS.register("celestial_grindstone", () -> new com.devaxo.templeoftheaxolotl.reef.CelestialGrindstoneBlock(
                    BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.METAL).sound(net.minecraft.world.level.block.SoundType.STONE).strength(4f).noOcclusion()));
    public static final DeferredItem<BlockItem> CELESTIAL_GRINDSTONE_ITEM = ITEMS.register("celestial_grindstone",
            () -> new com.devaxo.templeoftheaxolotl.item.StructureGeoBlockItem(CELESTIAL_GRINDSTONE.get(),new Item.Properties(),"celestial_grindstone"));
    public static final DeferredBlock<Block> OOWOO_CONDUIT = BLOCKS.register("oowoo_conduit", () -> new com.devaxo.templeoftheaxolotl.reef.OowooConduitBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WARPED_HYPHAE).strength(3.0F).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK).lightLevel(st->st.getValue(com.devaxo.templeoftheaxolotl.reef.OowooConduitBlock.ACTIVE)?10:5)));
    public static final DeferredItem<BlockItem> OOWOO_CONDUIT_ITEM = ITEMS.register("oowoo_conduit", () -> new BlockItem(OOWOO_CONDUIT.get(), new Item.Properties()));
    public static final DeferredBlock<Block> REEF_DASHBOARD = BLOCKS.register("reef_dashboard", () ->
            new com.devaxo.templeoftheaxolotl.reef.ReefDashboardBlock(
                    BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK).sound(net.minecraft.world.level.block.SoundType.STONE).strength(3.0f).lightLevel(s->10)));
    public static final DeferredItem<BlockItem> REEF_DASHBOARD_ITEM = ITEMS.register("reef_dashboard", () ->
            new BlockItem(REEF_DASHBOARD.get(), new Item.Properties()));

    public static final DeferredBlock<Block> CORAL_REEF = BLOCKS.register("coral_reef", () -> new com.devaxo.templeoftheaxolotl.reef.CoralReefBlock(BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.COLOR_PINK).sound(net.minecraft.world.level.block.SoundType.CORAL_BLOCK).strength(3.0F).noOcclusion()));
    public static final DeferredItem<BlockItem> CORAL_REEF_ITEM = ITEMS.register("coral_reef", () -> new com.devaxo.templeoftheaxolotl.item.StructureGeoBlockItem(CORAL_REEF.get(), new Item.Properties(), "coral_reef_cute"));
    public static final DeferredBlock<Block> DIVINE_CLUSTER = BLOCKS.register("divine_cluster", () -> new com.devaxo.templeoftheaxolotl.reef.DivineClusterBlock(BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.COLOR_PURPLE).sound(net.minecraft.world.level.block.SoundType.AMETHYST_CLUSTER).strength(3.0F).noOcclusion().lightLevel(s->5)));
    public static final DeferredItem<BlockItem> DIVINE_CLUSTER_ITEM = ITEMS.register("divine_cluster", () -> new com.devaxo.templeoftheaxolotl.item.StructureGeoBlockItem(DIVINE_CLUSTER.get(), new Item.Properties(), "divine_cluster_cute"));

    // Celestial Palace: one placement starts a staged chain of nested NBT structures.
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.worldgen.CelestialPalaceSeedBlock> CELESTIAL_PALACE_SEED =
            BLOCKS.register("celestial_palace_seed", () -> new com.devaxo.templeoftheaxolotl.worldgen.CelestialPalaceSeedBlock(
                    BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.QUARTZ).sound(net.minecraft.world.level.block.SoundType.STONE).strength(3.0f)));
    public static final DeferredItem<BlockItem> CELESTIAL_PALACE_SEED_ITEM = ITEMS.register("celestial_palace_seed",
            () -> new BlockItem(CELESTIAL_PALACE_SEED.get(), new Item.Properties()));

    // Independent test structure: compact palace, front-center construction marker.
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.worldgen.CelestialPalaceSeedTwoBlock> CELESTIAL_PALACE_SEED_TWO =
            BLOCKS.register("celestial_palace_seed_two", () -> new com.devaxo.templeoftheaxolotl.worldgen.CelestialPalaceSeedTwoBlock(
                    BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.QUARTZ).sound(net.minecraft.world.level.block.SoundType.STONE).strength(3.0f)));
    public static final DeferredItem<BlockItem> CELESTIAL_PALACE_SEED_TWO_ITEM = ITEMS.register("celestial_palace_seed_two",
            () -> new BlockItem(CELESTIAL_PALACE_SEED_TWO.get(), new Item.Properties()));

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
    }
}
