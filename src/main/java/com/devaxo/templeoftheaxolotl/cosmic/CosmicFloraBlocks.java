package com.devaxo.templeoftheaxolotl.cosmic;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.level.block.entity.BlockEntityType;
import java.util.*;

/** Standalone cosmic building/flora registry; no replacement of existing IDs. */
public final class CosmicFloraBlocks {
    private CosmicFloraBlocks() {}
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TempleOfTheAxolotl.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TempleOfTheAxolotl.MODID);
    public static final Map<String, DeferredBlock<? extends Block>> BY_NAME = new LinkedHashMap<>();
    public static final Map<String, net.neoforged.neoforge.registries.DeferredItem<? extends Item>> CREATIVE = new LinkedHashMap<>();
    public static final Set<Block> LUNAR_BLOCKS = Collections.newSetFromMap(new IdentityHashMap<>());
    public static DeferredBlock<? extends Block> get(String id) {return BY_NAME.get(id);}

    private static <T extends Block> DeferredBlock<T> block(String id, java.util.function.Supplier<T> factory) {
        DeferredBlock<T> b = BLOCKS.register(id, factory);
        BY_NAME.put(id,b);
        CREATIVE.put(id,ITEMS.register(id,()->new BlockItem(b.get(),new Item.Properties())));
        return b;
    }
    private static <T extends Block> DeferredBlock<T> internal(String id,java.util.function.Supplier<T> factory){
        DeferredBlock<T> b=BLOCKS.register(id,factory);BY_NAME.put(id,b);return b;
    }
    private static BlockBehaviour.Properties woodProps(boolean lunar) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_PLANKS)
                .mapColor(lunar ? MapColor.COLOR_LIGHT_BLUE : MapColor.COLOR_PURPLE)
                .lightLevel(s -> lunar ? MoonPhaseLights.level() : 0);
    }
    private static BlockBehaviour.Properties leafProps(boolean lunar) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_LEAVES)
                .mapColor(lunar ? MapColor.COLOR_LIGHT_BLUE : MapColor.COLOR_PURPLE)
                .lightLevel(s -> lunar ? MoonPhaseLights.level() : 0);
    }
    private static BlockBehaviour.Properties saplingProps(boolean lunar) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_SAPLING)
                .lightLevel(s -> lunar ? MoonPhaseLights.level() : 0);
    }
    public static final WoodType LUNAWOOD=WoodType.register(new WoodType(TempleOfTheAxolotl.MODID+":lunawood",BlockSetType.CHERRY));
    public static final WoodType BLOSSOMWOOD=WoodType.register(new WoodType(TempleOfTheAxolotl.MODID+":star_speckled_blossom",BlockSetType.CHERRY));
    private static void family(String prefix, boolean lunar) {
        WoodType signWood=lunar?LUNAWOOD:BLOSSOMWOOD;
        // Use vanilla wood behavior (including doors, gates and redstone), custom textures and IDs.
        DeferredBlock<Block> log = block(prefix+"_log", () -> new RotatedPillarBlock(woodProps(lunar)));
        block(prefix+"_wood", () -> new RotatedPillarBlock(woodProps(lunar)));
        block("stripped_"+prefix+"_log", () -> new RotatedPillarBlock(woodProps(lunar)));
        block("stripped_"+prefix+"_wood", () -> new RotatedPillarBlock(woodProps(lunar)));
        DeferredBlock<Block> planks = block(prefix+"_planks", () -> new Block(woodProps(lunar)));
        block(prefix+"_stairs", () -> new StairBlock(planks.get().defaultBlockState(),woodProps(lunar)));
        block(prefix+"_slab", () -> new SlabBlock(woodProps(lunar)));
        block(prefix+"_fence", () -> new FenceBlock(woodProps(lunar).noOcclusion()));
        block(prefix+"_fence_gate", () -> new FenceGateBlock(WoodType.CHERRY,woodProps(lunar).noOcclusion()));
        block(prefix+"_door", () -> new CosmicPairedDoorBlock(BlockSetType.CHERRY,woodProps(lunar).noOcclusion()));
        block(prefix+"_trapdoor", () -> new TrapDoorBlock(BlockSetType.CHERRY,woodProps(lunar).noOcclusion()));
        block(prefix+"_pressure_plate", () -> new CosmicPlayerPressurePlate(BlockSetType.CHERRY,woodProps(lunar)));
        block(prefix+"_button", () -> new ButtonBlock(BlockSetType.CHERRY,30,woodProps(lunar).noCollission()));
        block(prefix+"_leaves", () -> new LeavesBlock(leafProps(lunar)));
        block(prefix+"_sapling", () -> new CosmicSaplingBlock(lunar,saplingProps(lunar)));
        DeferredBlock<StandingSignBlock> standing = BLOCKS.register(prefix+"_sign", () -> new StandingSignBlock(signWood, woodProps(lunar).noOcclusion()));
        DeferredBlock<WallSignBlock> wall = BLOCKS.register(prefix+"_wall_sign", () -> new WallSignBlock(signWood, woodProps(lunar).noOcclusion()));
        DeferredBlock<CeilingHangingSignBlock> hanging = BLOCKS.register(prefix+"_hanging_sign", () -> new CeilingHangingSignBlock(signWood, woodProps(lunar).noOcclusion()));
        DeferredBlock<WallHangingSignBlock> wallHanging = BLOCKS.register(prefix+"_wall_hanging_sign", () -> new WallHangingSignBlock(signWood, woodProps(lunar).noOcclusion()));
        BY_NAME.put(prefix+"_sign",standing); BY_NAME.put(prefix+"_wall_sign",wall);
        BY_NAME.put(prefix+"_hanging_sign",hanging); BY_NAME.put(prefix+"_wall_hanging_sign",wallHanging);
        CREATIVE.put(prefix+"_sign",ITEMS.register(prefix+"_sign",() -> new SignItem(new Item.Properties().stacksTo(16),standing.get(),wall.get())));
        CREATIVE.put(prefix+"_hanging_sign",ITEMS.register(prefix+"_hanging_sign",() -> new HangingSignItem(hanging.get(),wallHanging.get(),new Item.Properties().stacksTo(16))));
    }
    static {
        family("star_speckled_blossom",false);
        family("lunawood",true);
    }
    // Creative-only placement is deliberately absent: the Cosmic Anchor exists only on the spawn platform.
    public static final DeferredBlock<CosmicExtractionAnchorBlock> COSMIC_EXTRACTION_ANCHOR =
            BLOCKS.register("cosmic_extraction_anchor",()->new CosmicExtractionAnchorBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).strength(-1.0F,3600000.0F)
                    .noLootTable().lightLevel(state->8)));
    public static final DeferredBlock<ColoredFallingBlock> COSMIC_SAND = block("cosmic_sand", () ->
            new ColoredFallingBlock(new ColorRGBA(0xDDE7EE),BlockBehaviour.Properties.ofFullCopy(Blocks.SAND).lightLevel(s->0)));
    public static final DeferredBlock<ColoredFallingBlock> CELESTIAL_SAND = block("celestial_sand", () ->
            new ColoredFallingBlock(new ColorRGBA(0xF3D277),BlockBehaviour.Properties.ofFullCopy(Blocks.SAND).lightLevel(s->5)));
    // Single-block connected luminous glass; deliberately NO pane variants.
    public static final DeferredBlock<CosmicConnectedGlassBlock> CELESTIAL_GLASS = block("celestial_glass", () ->
            new CosmicConnectedGlassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)
                    .mapColor(MapColor.COLOR_PURPLE).noOcclusion().lightLevel(state -> 10)));
    public static final DeferredBlock<CosmicConnectedGlassBlock> ABYSSAL_GLASS = block("abyssal_glass", () ->
            new CosmicConnectedGlassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)
                    .mapColor(MapColor.COLOR_CYAN).noOcclusion().lightLevel(state -> 10)));
    private static void stone(String name) {
        DeferredBlock<Block> root = block(name, () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE)));
        block(name+"_stairs", () -> new StairBlock(root.get().defaultBlockState(),BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE)));
        block(name+"_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE)));
        block(name+"_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE).noOcclusion()));
    }
    static {stone("cosmic_sandstone");stone("cut_cosmic_sandstone");stone("smooth_cosmic_sandstone");}
    static {stone("celestial_sandstone");stone("cut_celestial_sandstone");stone("smooth_celestial_sandstone");}
    public static final DeferredBlock<Block> CHISELED_COSMIC_SANDSTONE = block("chiseled_cosmic_sandstone", () ->
            new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE)));
    public static final DeferredBlock<Block> CHISELED_CELESTIAL_SANDSTONE = block("chiseled_celestial_sandstone", () ->
            new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE)));
    public static final DeferredBlock<DoublePlantBlock> PEARLESCENT_HIBISCUS = block("pearlescent_hibiscus", () ->
            new CosmicHibiscusBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.PEONY).noCollission().noOcclusion().lightLevel(s->0)));
    public static final DeferredBlock<FlowerPotBlock> POTTED_PEARLESCENT_HIBISCUS = internal("potted_pearlescent_hibiscus", () ->
            new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, PEARLESCENT_HIBISCUS,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().noCollission().lightLevel(s->0)));

    public static final DeferredBlock<CosmicConnectedGlassBlock> COSMIC_GLASS = block("cosmic_glass", () ->
            new CosmicConnectedGlassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).mapColor(MapColor.COLOR_YELLOW).noOcclusion().lightLevel(s->10)));
    private static BlockBehaviour.Properties plantProps(){return BlockBehaviour.Properties.ofFullCopy(Blocks.POPPY).noCollission().noOcclusion().lightLevel(s->0);}
    public static final DeferredBlock<CosmicGardenPlants.Blossom> LUNAR_BLOSSOM=block("lunar_blossom",()->new CosmicGardenPlants.Blossom(plantProps().randomTicks()));
    public static final DeferredBlock<FlowerPotBlock> POTTED_LUNAR_BLOSSOM=internal("potted_lunar_blossom",()->new CosmicGardenPlants.BlossomPot(BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).lightLevel(s->0).randomTicks()));
    public static final DeferredBlock<CosmicGardenPlants.Vine> ASTRAL_VINES=block("astral_vines",()->new CosmicGardenPlants.Vine(BlockBehaviour.Properties.ofFullCopy(Blocks.TWISTING_VINES).lightLevel(s->0).randomTicks()));
    public static final DeferredBlock<CosmicGardenPlants.VineBody> ASTRAL_VINES_PLANT=internal("astral_vines_plant",()->new CosmicGardenPlants.VineBody(BlockBehaviour.Properties.ofFullCopy(Blocks.TWISTING_VINES_PLANT).lightLevel(s->0)));
    public static final DeferredBlock<CosmicGardenPlants.Moss> COSMIC_MOSS=block("cosmic_moss",()->new CosmicGardenPlants.Moss(BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_BLOCK).lightLevel(s->0)));
    public static final DeferredBlock<CarpetBlock> COSMIC_MOSS_CARPET=block("cosmic_moss_carpet",()->new CosmicGardenPlants.MossCarpet(BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_CARPET).lightLevel(s->0)));
    // Candidate grass/fern/mushroom concepts included as editable first-pass flora for the ecosystem.
    public static final DeferredBlock<CosmicGardenPlants.Grass> STARDUST_GRASS=block("stardust_grass",()->new CosmicGardenPlants.Grass(plantProps().randomTicks()));
    public static final DeferredBlock<DoublePlantBlock> TALL_STARDUST_GRASS=block("tall_stardust_grass",()->new CosmicHibiscusBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS).lightLevel(s->0)));
    public static final DeferredBlock<CosmicGardenPlants.Plant> ASTRAL_FERN=block("astral_fern",()->new CosmicGardenPlants.Plant(plantProps()));
    public static final DeferredBlock<CosmicGardenPlants.Plant> MOONCAP=block("mooncap",()->new CosmicGardenPlants.Plant(plantProps()));
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.block.CoralFaunaBlock> SMALL_LUNAR_CORAL=block("small_lunar_coral",()->new com.devaxo.templeoftheaxolotl.block.CoralFaunaBlock(BlockBehaviour.Properties.of().noOcclusion().strength(.5f).lightLevel(st->0),1,true));
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.block.CoralFaunaBlock> MEDIUM_LUNAR_CORAL=block("medium_lunar_coral",()->new com.devaxo.templeoftheaxolotl.block.CoralFaunaBlock(BlockBehaviour.Properties.of().noOcclusion().strength(.5f).lightLevel(st->0),2,true));
    public static final DeferredBlock<com.devaxo.templeoftheaxolotl.block.CoralFaunaBlock> LARGE_LUNAR_CORAL=block("large_lunar_coral",()->new com.devaxo.templeoftheaxolotl.block.CoralFaunaBlock(BlockBehaviour.Properties.of().noOcclusion().strength(.5f).lightLevel(st->0),3,true));

    public static void register(IEventBus bus) {
        BLOCKS.register(bus); ITEMS.register(bus);
        bus.addListener(CosmicFloraBlocks::addSignBlockEntities);
        bus.addListener(CosmicFloraBlocks::addPottedFlower);
    }
    private static void addPottedFlower(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(PEARLESCENT_HIBISCUS.getId(), POTTED_PEARLESCENT_HIBISCUS);
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(LUNAR_BLOSSOM.getId(), POTTED_LUNAR_BLOSSOM);
        });
    }
    private static void addSignBlockEntities(BlockEntityTypeAddBlocksEvent event) {
        for(String f:List.of("star_speckled_blossom","lunawood")) {
            event.modify(BlockEntityType.SIGN, BY_NAME.get(f+"_sign").get(), BY_NAME.get(f+"_wall_sign").get());
            event.modify(BlockEntityType.HANGING_SIGN, BY_NAME.get(f+"_hanging_sign").get(), BY_NAME.get(f+"_wall_hanging_sign").get());
        }
    }
}
