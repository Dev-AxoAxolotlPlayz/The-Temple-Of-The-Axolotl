package com.devaxo.templeoftheaxolotl;

import com.devaxo.templeoftheaxolotl.effect.ModEffects;
import com.devaxo.templeoftheaxolotl.pre07.*;
import com.devaxo.templeoftheaxolotl.compass.TempleSeekerEvents;
import com.devaxo.templeoftheaxolotl.worldgen.TempleWorldgenPlacements;
import com.devaxo.templeoftheaxolotl.entity.ModEntities;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.loot.ModLootModifiers;
import com.devaxo.templeoftheaxolotl.loot.DungeonRewardEvents;
import com.devaxo.templeoftheaxolotl.loot.DungeonRewardDevCommands;
import com.devaxo.templeoftheaxolotl.maze.AxoMazeCommands;
import com.devaxo.templeoftheaxolotl.traps.ModTrapBlocks;
import com.devaxo.templeoftheaxolotl.traps.ModTrapItems;
import net.neoforged.neoforge.common.NeoForge;
import com.devaxo.templeoftheaxolotl.maze.TempleDimensionManager;
import com.devaxo.templeoftheaxolotl.maze.TempleTravel;
import com.mojang.logging.LogUtils;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import org.slf4j.Logger;
import com.devaxo.templeoftheaxolotl.traps.TrapRuntime;
import com.devaxo.templeoftheaxolotl.loot.TempleRewardMenuTypes;

@Mod(TempleOfTheAxolotl.MODID)
public class TempleOfTheAxolotl {

    public static final String MODID = "temple_of_the_axolotl";
    public static final Logger LOGGER = LogUtils.getLogger();

    // =========================================
    // CREATIVE MODE TAB
    // =========================================

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> AXO_TAB =
            CREATIVE_MODE_TABS.register("axo_tab", () ->
                    CreativeModeTab.builder()
                            .title(Component.literal("Temple of the Axolotl"))

                            .icon(() ->
                                    ModItems.AXOLOTL_TAB_ICON
                                            .get()
                                            .getDefaultInstance()
                            )

                            .displayItems((parameters, output) -> {

                                // Existing mod items
                                ModItems.addToCreativeTab(output);
                                // Handpicked Palace highlights; full building palette lives in Building Blocks.
                                output.accept(com.devaxo.templeoftheaxolotl.palace.PalaceArmory.ITEM.get());
        output.accept(com.devaxo.templeoftheaxolotl.palace.PalaceArmory.WALL_ITEM.get());
                                output.accept(com.devaxo.templeoftheaxolotl.workstation.Workstations.DRIVE_ITEM.get());
                                output.accept(com.devaxo.templeoftheaxolotl.workstation.Workstations.EXPORTER_ITEM.get());
                                output.accept(com.devaxo.templeoftheaxolotl.workstation.Workstations.ENCHANTER_ITEM.get());
                                output.accept(com.devaxo.templeoftheaxolotl.workstation.Workstations.COSMIC_ENCHANTER_ITEM.get());
                                for (var painting: com.devaxo.templeoftheaxolotl.palace.PalacePaintings.ALL.values()) output.accept(painting.get());
                                for (String glass: com.devaxo.templeoftheaxolotl.palace.PalaceArchitecture.GLASS_PIECES)
                                    output.accept(com.devaxo.templeoftheaxolotl.palace.PalaceArchitecture.CREATIVE.get(glass).get());

                                // Temple portal (custom emerald-looking block)
                                output.accept(ModBlocks.TEMPLE_PORTAL_ITEM.get());
                                output.accept(ModBlocks.SHALLOWS_PORTAL_ITEM.get());
                                output.accept(ModBlocks.SHALLOWS_EXIT_PORTAL_ITEM.get());
                output.accept(ModBlocks.LORE_BLOCK_ITEM.get());
                output.accept(ModBlocks.BROKEN_LORE_BLOCK_ITEM.get());
                output.accept(ModBlocks.ABYSSAL_LORE_BLOCK_ITEM.get());
                output.accept(ModBlocks.BROKEN_ABYSSAL_LORE_BLOCK_ITEM.get());
                                output.accept(ModBlocks.DIARY_ITEM.get());
                                output.accept(ModBlocks.FIELD_GUIDE_ITEM.get());
                                // V32 Reef.IO placeable network components.
                                output.accept(ModBlocks.OOWOO_CONDUIT_ITEM.get());
                                output.accept(ModBlocks.CORAL_REEF_ITEM.get());
                                output.accept(ModBlocks.REEF_DASHBOARD_ITEM.get());
                                output.accept(ModBlocks.AQUARIUM_CABLE_ITEM.get());
                                output.accept(ModBlocks.AQUARIUM_BLOCK_ITEM.get());
                                output.accept(ModBlocks.STARRY_PEDESTAL_ITEM.get());
                                output.accept(ModBlocks.CELESTIAL_TABLE_ITEM.get());
                                output.accept(ModBlocks.CELESTIAL_GRINDSTONE_ITEM.get());
                                output.accept(ModBlocks.DIVINE_CLUSTER_ITEM.get());
                                output.accept(ModBlocks.SHIPYARD_CRANE_ITEM.get());
                                output.accept(ModBlocks.ANNEALING_KILN_ITEM.get());
                                output.accept(ModBlocks.OOWOO_FURNACE_ITEM.get());
                                output.accept(ModBlocks.OOWOO_PRINTER_ITEM.get());
                                output.accept(ModBlocks.OOWOO_BLAST_FURNACE_ITEM.get());
                                output.accept(ModBlocks.AXOLITE_ORE_ITEM.get());
                                output.accept(ModBlocks.DEEPSLATE_AXOLITE_ORE_ITEM.get());
                                output.accept(ModBlocks.ABYSSAL_WATERGATE_ITEM.get());
                                output.accept(com.devaxo.templeoftheaxolotl.brewing.CosmicBrewingRegistries.STAND_ITEM.get());
                                for(var entry:com.devaxo.templeoftheaxolotl.block.CompanionEssenceBlocks.CREATIVE.values())
                    output.accept(entry.get());
                for(var entry:com.devaxo.templeoftheaxolotl.cosmic.CosmicFloraBlocks.CREATIVE.values())
                                    output.accept(entry.get());

                                // =====================================
                                // THE FOUR CURSED FLOOR BRICKS
                                // =====================================

                                output.accept(ModTrapItems.RNGESUS_TRAP.get());
                                output.accept(ModTrapItems.SPIKE_TRAP.get());
                                output.accept(ModTrapItems.HONEYBRICK_TRAP.get());
                                output.accept(ModTrapItems.SNEAK_TRAP.get());
                                output.accept(Pre07Items.CELESTIAL_CACHE.get());
                                output.accept(Pre07Fluids.DILUTED_BUCKET.get());
                                output.accept(Pre07Fluids.STYX_BUCKET.get());
                                output.accept(Pre07Fluids.ELYSIUM_BUCKET.get());
                                output.accept(Pre07Fluids.AMBROSIA_BOTTLE.get());
                                for(var entry:com.devaxo.templeoftheaxolotl.underworld.UnderworldBlocks.CREATIVE.values())output.accept(entry.get());
                                output.accept(Pre07Items.TRIAL_TRAP_SPAWNER.get());
                                for(var item:Pre07Items.STONES) output.accept(item.get());
                                for(var item:Pre07Items.CRACKED) output.accept(item.get());
                            })
                            .build()
            );

    // =========================================
    // MOD INITIALIZATION
    // =========================================

    public TempleOfTheAxolotl(
            IEventBus modEventBus,
            ModContainer modContainer
    ) {

        // Explicit MOD-bus registration avoids deprecated EventBusSubscriber.bus() usage.
        if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
            modEventBus.addListener(com.devaxo.templeoftheaxolotl.client.ShorkolotlPilotInput.Registration::register);
            modEventBus.addListener(com.devaxo.templeoftheaxolotl.client.CelestialRadialWheel.Registration::register);
            modEventBus.addListener(com.devaxo.templeoftheaxolotl.client.EtherealAbyssNoClouds::register);
            modEventBus.addListener(com.devaxo.templeoftheaxolotl.client.CosmicSkyEffects::register);
            NeoForge.EVENT_BUS.register(new com.devaxo.templeoftheaxolotl.client.CosmicLeafSparkles());
            NeoForge.EVENT_BUS.register(new com.devaxo.templeoftheaxolotl.client.LunarMothParticle.Ambient());
            modEventBus.addListener(com.devaxo.templeoftheaxolotl.client.LunarMothParticle::register);
        }
        // NeoForge MOD bus: avoid deprecated EventBusSubscriber.Bus.MOD annotation.
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.reef.ReefChunkTickets::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.event.HarvestComponents.Defaults::setup);
        // Register custom spawn-relative temple structure placement.
        com.devaxo.templeoftheaxolotl.abyss.WatergateEntities.TYPES.register(modEventBus);
        TempleWorldgenPlacements.PLACEMENTS.register(modEventBus);
        com.devaxo.templeoftheaxolotl.axolite.AxoliteWorldgen.FEATURES.register(modEventBus);
        com.devaxo.templeoftheaxolotl.worldgen.ShallowsRuinStructures.STRUCTURES.register(modEventBus);
        com.devaxo.templeoftheaxolotl.worldgen.PearlVillageStructures.STRUCTURES.register(modEventBus);
        com.devaxo.templeoftheaxolotl.worldgen.PearlVillagePieceTypes.TYPES.register(modEventBus);
        com.devaxo.templeoftheaxolotl.worldgen.AbyssLandmarkRegistries.STRUCTURES.register(modEventBus);
        com.devaxo.templeoftheaxolotl.worldgen.AbyssLandmarkRegistries.PIECES.register(modEventBus);
        com.devaxo.templeoftheaxolotl.worldgen.ShallowsRuinPieceTypes.TYPES.register(modEventBus);
        TempleRewardMenuTypes.MENUS.register(modEventBus);
        com.devaxo.templeoftheaxolotl.compat.U8ArmorIngredient.TYPES.register(modEventBus);
        com.devaxo.templeoftheaxolotl.brewing.CosmicBrewingRegistries.BLOCKS.register(modEventBus);
        com.devaxo.templeoftheaxolotl.brewing.CosmicBrewingRegistries.ITEMS.register(modEventBus);
        com.devaxo.templeoftheaxolotl.brewing.CosmicBrewingRegistries.ENTITIES.register(modEventBus);
        com.devaxo.templeoftheaxolotl.brewing.CosmicBrewingRegistries.MENUS.register(modEventBus);
        com.devaxo.templeoftheaxolotl.eclipse.EclipseMenus.MENUS.register(modEventBus);
        com.devaxo.templeoftheaxolotl.eclipse.EclipseBlockEntities.TYPES.register(modEventBus);
        com.devaxo.templeoftheaxolotl.block.AbyssalChestEntities.TYPES.register(modEventBus);
        com.devaxo.templeoftheaxolotl.compass.CelestialModulesMenuTypes.MENUS.register(modEventBus);
        com.devaxo.templeoftheaxolotl.repository.CelestialRepositoryMenuTypes.MENUS.register(modEventBus);
        com.devaxo.templeoftheaxolotl.reef.ReefDashboardMenuTypes.MENUS.register(modEventBus);
        com.devaxo.templeoftheaxolotl.celestial.CelestialTableMenus.MENUS.register(modEventBus);

        com.devaxo.templeoftheaxolotl.kiln.KilnRegistries.ENTITIES.register(modEventBus);
        com.devaxo.templeoftheaxolotl.kiln.KilnRegistries.MENUS.register(modEventBus);
        com.devaxo.templeoftheaxolotl.furnace.FurnaceRegistries.ENTITIES.register(modEventBus);
        com.devaxo.templeoftheaxolotl.furnace.FurnaceRegistries.MENUS.register(modEventBus);
        // Cosmic Moon: independent blocks, trees and decoration features.
        com.devaxo.templeoftheaxolotl.cosmic.CosmicFloraBlocks.register(modEventBus);
        com.devaxo.templeoftheaxolotl.underworld.UnderworldBlocks.register(modEventBus);
        com.devaxo.templeoftheaxolotl.underworld.DamnedMerchant.PROFESSIONS.register(modEventBus);
        com.devaxo.templeoftheaxolotl.cosmic.CosmicParticles.TYPES.register(modEventBus);
        com.devaxo.templeoftheaxolotl.cosmic.CosmicLandscapeFeature.FEATURES.register(modEventBus);
        // Entity registration
        ModEntities.ENTITY_TYPES.register(modEventBus);

        // Temple portal block and item registration (register once)
        ModBlocks.register(modEventBus);
        com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks.register(modEventBus);
        com.devaxo.templeoftheaxolotl.block.CompanionEssenceBlocks.register(modEventBus);
        // Palace construction toolkit; all source blocks are registered before dependent shapes.
        com.devaxo.templeoftheaxolotl.palace.PalaceArchitecture.register(modEventBus);
        com.devaxo.templeoftheaxolotl.palace.PalacePaintings.register(modEventBus);
        com.devaxo.templeoftheaxolotl.palace.PalaceArmory.register(modEventBus);
        com.devaxo.templeoftheaxolotl.workstation.Workstations.register(modEventBus);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.palace.PalaceCreative::add);
        // Reef.IO block entities must be bound before Conduit/Reef placement.
        com.devaxo.templeoftheaxolotl.reef.ReefBlockEntities.TYPES.register(modEventBus);
        com.devaxo.templeoftheaxolotl.shipyard.ShipyardRegistries.BLOCK_ENTITIES.register(modEventBus);
        com.devaxo.templeoftheaxolotl.shipyard.ShipyardRegistries.MENUS.register(modEventBus);
        com.devaxo.templeoftheaxolotl.lore.LoreBlockEntities.TYPES.register(modEventBus);
        NeoForge.EVENT_BUS.register(com.devaxo.templeoftheaxolotl.worldgen.CelestialPalaceBuilder.class);
        NeoForge.EVENT_BUS.register(com.devaxo.templeoftheaxolotl.worldgen.CelestialPalaceTwoBuilder.class);
        NeoForge.EVENT_BUS.register(new com.devaxo.templeoftheaxolotl.cosmic.MoonPhaseLights());
        NeoForge.EVENT_BUS.addListener(com.devaxo.templeoftheaxolotl.cosmic.CosmicDevCommands::register);

        NeoForge.EVENT_BUS.register(new com.devaxo.templeoftheaxolotl.cosmic.CosmicRealmEvents());
        NeoForge.EVENT_BUS.register(new com.devaxo.templeoftheaxolotl.cosmic.CosmicGravity());
        NeoForge.EVENT_BUS.register(new com.devaxo.templeoftheaxolotl.abyss.AbyssTrialEvents());
        NeoForge.EVENT_BUS.register(new com.devaxo.templeoftheaxolotl.abyss.WatergateRageEvents());
        NeoForge.EVENT_BUS.register(new com.devaxo.templeoftheaxolotl.worldgen.PearlVillagePopulationEvents());
        NeoForge.EVENT_BUS.register(new com.devaxo.templeoftheaxolotl.abyss.AbyssTerrainEvents());

        // Item registration
        ModItems.ITEMS.register(modEventBus);
        com.devaxo.templeoftheaxolotl.abyss.AbyssExtractionAnchorEntity.TYPES.register(modEventBus);
        com.devaxo.templeoftheaxolotl.sound.CelestialMusicSounds.SOUNDS.register(modEventBus);

        // Floor trap block and item registration
        ModTrapBlocks.BLOCKS.register(modEventBus);
        ModTrapItems.ITEMS.register(modEventBus);
        Pre07Blocks.BLOCKS.register(modEventBus);
        Pre07Items.ITEMS.register(modEventBus);
        Pre07BlockEntities.TYPES.register(modEventBus);
        Pre07Fluids.TYPES.register(modEventBus);
        Pre07Fluids.FLUIDS.register(modEventBus);
        Pre07Fluids.BLOCKS.register(modEventBus);
        Pre07Fluids.ITEMS.register(modEventBus);

        // Mob effect registration
        ModEffects.EFFECTS.register(modEventBus);

        // Loot modifier registration
        ModLootModifiers.SERIALIZERS.register(modEventBus);

        // Creative tab registration
        CREATIVE_MODE_TABS.register(modEventBus);

        // Register formerly annotation-driven payload handlers on the MOD bus.
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.compass.TempleNavigationPayload.Registration::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.AxoliteCompassPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.eclipse.EclipseInscriptionPayload.Registration::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.InventoryStorageOpenPayload.Registration::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.ShorkolotlHeadlightPayload.Registration::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.AbyssalRosterPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.AbyssalRosterRequestPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.AbyssalCompanionActionPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.CelestialRadialActionPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.TridentFovPayload::register);
        modEventBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, com.devaxo.templeoftheaxolotl.registry.CreativeBookFilter::filter);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.CelestialRadialStatePayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.CelestialQuickPocketsActionPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.CelestialQuickPocketsStatePayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.CelestialRadialOpenBookPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.AxoluthuJournalPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.AxoluthuProjectionSyncPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.AxoluthuJournalRequestPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.AxoluthuBlueprintClaimPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.AbyssalLorePayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.RepositoryRecipeFillPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.RepositoryPickPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.ArmorDisplayRotationPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.AccessibilityStatePayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.quest.QuestPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.grave.GraveLocatorPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.grave.DeathTransitionPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.underworld.SpectralVisualPayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.underworld.CharonRoutePayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.underworld.DamnedCoinPayload::register);
        // Boss state is decided by the server and synced to each client for music priority.
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.WrathMusicStatePayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.EldritchMusicStatePayload::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.WatergateRumblePayload::register);

        // Explicit mod-bus lifecycle/network registrations (no deprecated annotation bus selectors).
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.BedrockMiningPayload.Registration::register);
        modEventBus.addListener(com.devaxo.templeoftheaxolotl.network.CelestialJumpNetworking.Registration::registerPayloads);
        if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
            modEventBus.addListener(com.devaxo.templeoftheaxolotl.compass.TempleSeekerClient::onClientSetup);
            modEventBus.addListener(com.devaxo.templeoftheaxolotl.client.SpawnEggNoTint::register);
            modEventBus.addListener(com.devaxo.templeoftheaxolotl.pre07.Pre07FluidClientExtensions::register);
            modEventBus.addListener(com.devaxo.templeoftheaxolotl.client.TempleRewardScreenRegistration::register);
            // Diary formatting must register before Patchouli parses the book.
            com.devaxo.templeoftheaxolotl.client.DiaryFontRegistration.register();
            modEventBus.addListener(com.devaxo.templeoftheaxolotl.eclipse.EclipseScreenRegistration::register);
            modEventBus.addListener(com.devaxo.templeoftheaxolotl.shipyard.ShipyardClient::screens);
            modEventBus.addListener(com.devaxo.templeoftheaxolotl.shipyard.ShipyardClient::renderers);
        }

        // Maze development commands
        // Server-authoritative protection for physically persistent, owner-bound Reef Drives.
        NeoForge.EVENT_BUS.addListener(com.devaxo.templeoftheaxolotl.reef.ReefDriveProtection::onBreak);
        NeoForge.EVENT_BUS.addListener(com.devaxo.templeoftheaxolotl.reef.ReefDriveProtection::onExplosion);
        NeoForge.EVENT_BUS.addListener(com.devaxo.templeoftheaxolotl.reef.ReefDriveProtection::onPickup);
        NeoForge.EVENT_BUS.addListener(AxoMazeCommands::register);
        NeoForge.EVENT_BUS.addListener(com.devaxo.templeoftheaxolotl.abyss.MerfolkVillageTestCommands::register);
        NeoForge.EVENT_BUS.addListener(com.devaxo.templeoftheaxolotl.maze.OriginMazeCommands::register);
        NeoForge.EVENT_BUS.register(new com.devaxo.templeoftheaxolotl.maze.OriginTempleTravel());
        NeoForge.EVENT_BUS.register(new com.devaxo.templeoftheaxolotl.maze.OriginSanctumRescue());
        NeoForge.EVENT_BUS.register(new DungeonRewardEvents());
        NeoForge.EVENT_BUS.register(new DungeonRewardDevCommands());
        NeoForge.EVENT_BUS.addListener(TrapRuntime::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(com.devaxo.templeoftheaxolotl.pre07.TrialTrapDeathEvents::onDeath);
        NeoForge.EVENT_BUS.register(new TempleDimensionManager());
        NeoForge.EVENT_BUS.register(new TempleTravel());
        NeoForge.EVENT_BUS.register(new com.devaxo.templeoftheaxolotl.maze.ShallowsExpedition());
        NeoForge.EVENT_BUS.register(new com.devaxo.templeoftheaxolotl.entity.SecondFallResurrection());
        NeoForge.EVENT_BUS.register(new com.devaxo.templeoftheaxolotl.maze.TempleCompanionRestrictions());
        NeoForge.EVENT_BUS.register(new com.devaxo.templeoftheaxolotl.pre07.DilutedIchorAlchemy());
        NeoForge.EVENT_BUS.register(new TempleSeekerEvents());

        // Mod configuration
        modContainer.registerConfig(
                ModConfig.Type.COMMON,
                Config.SPEC
        );

        LOGGER.info("The Temple of the Axolotl awakens!");
    }
}
