
package com.devaxo.templeoftheaxolotl;

import com.devaxo.templeoftheaxolotl.client.renderer.AxolotlAbsoluteRenderer;
import com.devaxo.templeoftheaxolotl.entity.ModEntities;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// This class only loads on the client.
@Mod(value = TempleOfTheAxolotl.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(
        modid = TempleOfTheAxolotl.MODID,
        value = Dist.CLIENT
)
public class TempleOfTheAxolotlClient {

    public TempleOfTheAxolotlClient(ModContainer container) {
        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                ConfigurationScreen::new
        );
    }

    @SubscribeEvent
    public static void registerStarrySeasPack(net.neoforged.neoforge.event.AddPackFindersEvent event) {
        if (event.getPackType() != net.minecraft.server.packs.PackType.CLIENT_RESOURCES) return;
        event.addPackFinders(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "resourcepacks/starry_seas"),
                net.minecraft.server.packs.PackType.CLIENT_RESOURCES,
                net.minecraft.network.chat.Component.literal("TOTA: Starry Seas"),
                net.minecraft.server.packs.repository.PackSource.BUILT_IN,
                false, net.minecraft.server.packs.repository.Pack.Position.TOP);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(()->{
            net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids.STYX.get(),net.minecraft.client.renderer.RenderType.translucent());
            net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids.STYX_FLOWING.get(),net.minecraft.client.renderer.RenderType.translucent());
            net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids.ELYSIUM.get(),net.minecraft.client.renderer.RenderType.translucent());
            net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids.ELYSIUM_FLOWING.get(),net.minecraft.client.renderer.RenderType.translucent());
            net.minecraft.client.renderer.Sheets.addWoodType(com.devaxo.templeoftheaxolotl.cosmic.CosmicFloraBlocks.LUNAWOOD);
            net.minecraft.client.renderer.Sheets.addWoodType(com.devaxo.templeoftheaxolotl.cosmic.CosmicFloraBlocks.BLOSSOMWOOD);
            for(var wood:com.devaxo.templeoftheaxolotl.underworld.UnderworldBlocks.WOODS.values())net.minecraft.client.renderer.Sheets.addWoodType(wood);
        });
        TempleOfTheAxolotl.LOGGER.info("HELLO FROM CLIENT SETUP");
        TempleOfTheAxolotl.LOGGER.info(
                "MINECRAFT NAME >> {}",
                Minecraft.getInstance().getUser().getName()
        );
    }

    @SubscribeEvent
    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(com.devaxo.templeoftheaxolotl.workstation.Workstations.FOOD_BARREL_MENU.get(),com.devaxo.templeoftheaxolotl.workstation.DungeonFoodBarrelScreen::new);
        event.register(com.devaxo.templeoftheaxolotl.workstation.Workstations.DRIVE_MENU.get(),com.devaxo.templeoftheaxolotl.workstation.KelpDriveScreen::new);
        event.register(com.devaxo.templeoftheaxolotl.workstation.Workstations.EXPORTER_MENU.get(),com.devaxo.templeoftheaxolotl.workstation.AnemoneExporterScreen::new);
        event.register(com.devaxo.templeoftheaxolotl.workstation.Workstations.ENCHANTER_MENU.get(),com.devaxo.templeoftheaxolotl.workstation.CelestialEnchanterScreen::new);
        event.register(com.devaxo.templeoftheaxolotl.palace.PalaceArmory.MENU.get(),com.devaxo.templeoftheaxolotl.palace.CelestialArmorDisplayScreen::new);
        event.register(com.devaxo.templeoftheaxolotl.celestial.CelestialTableMenus.TABLE.get(), com.devaxo.templeoftheaxolotl.celestial.CelestialTableScreen::new);
        event.register(com.devaxo.templeoftheaxolotl.reef.ReefDashboardMenuTypes.CONDUIT.get(),com.devaxo.templeoftheaxolotl.reef.ReefSelectionScreen::new);
        event.register(com.devaxo.templeoftheaxolotl.reef.ReefDashboardMenuTypes.PRINTER.get(),com.devaxo.templeoftheaxolotl.reef.ReefSelectionScreen::new);
        event.register(com.devaxo.templeoftheaxolotl.reef.ReefDashboardMenuTypes.GRINDSTONE.get(), com.devaxo.templeoftheaxolotl.reef.CelestialGrindstoneScreen::new);
        event.register(com.devaxo.templeoftheaxolotl.reef.ReefDashboardMenuTypes.DASHBOARD.get(), com.devaxo.templeoftheaxolotl.reef.ReefDashboardScreen::new);
        event.register(com.devaxo.templeoftheaxolotl.reef.ReefDashboardMenuTypes.WIRELESS.get(), com.devaxo.templeoftheaxolotl.reef.ReefDashboardScreen::new);
        event.register(com.devaxo.templeoftheaxolotl.reef.ReefDashboardMenuTypes.DRIVES.get(), com.devaxo.templeoftheaxolotl.reef.ReefDriveScreen::new);
        event.register(com.devaxo.templeoftheaxolotl.furnace.FurnaceRegistries.MENU.get(),com.devaxo.templeoftheaxolotl.furnace.OowooFurnaceScreen::new);
        event.register(com.devaxo.templeoftheaxolotl.furnace.FurnaceRegistries.BLAST_MENU.get(),com.devaxo.templeoftheaxolotl.furnace.OowooFurnaceScreen::new);
        event.register(
                com.devaxo.templeoftheaxolotl.kiln.KilnRegistries.MENU.get(),
                com.devaxo.templeoftheaxolotl.kiln.AnnealingKilnScreen::new
        );
    }

    // Attach the Promise as a player chestplate render layer, for both skin types.
    // The layer runs with vanilla's live torso transforms (crouch, swim, Elytra).
    @SubscribeEvent
    public static void addPromiseChestplateLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer renderer) {
                renderer.addLayer(new com.devaxo.templeoftheaxolotl.client.PromiseChestplateLayer(renderer));
            }
        }
    }

    // Register Axo's GeckoLib renderer!
    @SubscribeEvent
    public static void registerRenderers(
            EntityRenderersEvent.RegisterRenderers event
    ) {
        event.registerBlockEntityRenderer(com.devaxo.templeoftheaxolotl.underworld.UnderworldBlocks.GATE_ENTITY.get(),com.devaxo.templeoftheaxolotl.client.renderer.ElysianGateRenderer::new);
        event.registerBlockEntityRenderer(com.devaxo.templeoftheaxolotl.palace.PalaceArmory.ENTITY.get(), com.devaxo.templeoftheaxolotl.palace.CelestialArmorDisplayRenderer::new);
        event.registerBlockEntityRenderer(com.devaxo.templeoftheaxolotl.palace.PalaceArmory.WALL_ENTITY.get(), com.devaxo.templeoftheaxolotl.palace.CelestialWallDisplayRenderer::new);
        event.registerBlockEntityRenderer(com.devaxo.templeoftheaxolotl.reef.ReefBlockEntities.CORAL_FAUNA.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.CoralFaunaRenderer::new);
        event.registerBlockEntityRenderer(com.devaxo.templeoftheaxolotl.reef.ReefBlockEntities.CELESTIAL_TABLE.get(),
                ctx -> new com.devaxo.templeoftheaxolotl.client.renderer.CelestialWorkstationRenderer<>(ctx, "celestial_table"));
        event.registerBlockEntityRenderer(com.devaxo.templeoftheaxolotl.reef.ReefBlockEntities.CELESTIAL_GRINDSTONE.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.CelestialGrindstoneRenderer::new);
        event.registerBlockEntityRenderer(com.devaxo.templeoftheaxolotl.reef.ReefBlockEntities.STARRY_PEDESTAL.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.StarryPedestalRenderer::new);
        event.registerBlockEntityRenderer(com.devaxo.templeoftheaxolotl.reef.ReefBlockEntities.AQUARIUM_BLOCK.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AquariumFishRenderer::new);
        event.registerBlockEntityRenderer(com.devaxo.templeoftheaxolotl.reef.ReefBlockEntities.CONDUIT.get(),com.devaxo.templeoftheaxolotl.client.renderer.ConduitNoodleRenderer::new);
        event.registerBlockEntityRenderer(com.devaxo.templeoftheaxolotl.reef.ReefBlockEntities.AQUARIUM_CABLE.get(), com.devaxo.templeoftheaxolotl.client.renderer.AquariumCablePulseRenderer::new);
        event.registerBlockEntityRenderer(com.devaxo.templeoftheaxolotl.reef.ReefBlockEntities.REEF.get(), com.devaxo.templeoftheaxolotl.client.renderer.CoralReefCuteRenderer::new);
        event.registerBlockEntityRenderer(com.devaxo.templeoftheaxolotl.reef.ReefBlockEntities.DIVINE_CLUSTER.get(), com.devaxo.templeoftheaxolotl.client.renderer.DivineClusterCuteRenderer::new);
        event.registerBlockEntityRenderer(com.devaxo.templeoftheaxolotl.lore.LoreBlockEntities.LORE.get(), com.devaxo.templeoftheaxolotl.client.renderer.LoreBlockRenderer::new);
        event.registerBlockEntityRenderer(com.devaxo.templeoftheaxolotl.abyss.WatergateEntities.WATERGATE.get(), com.devaxo.templeoftheaxolotl.client.renderer.WatergateRenderer::new);
        event.registerBlockEntityRenderer(com.devaxo.templeoftheaxolotl.brewing.CosmicBrewingRegistries.ENTITY.get(), com.devaxo.templeoftheaxolotl.client.renderer.CosmicBrewingRenderer::new);
        event.registerBlockEntityRenderer(com.devaxo.templeoftheaxolotl.eclipse.EclipseBlockEntities.ALTAR.get(), com.devaxo.templeoftheaxolotl.client.renderer.CelestialAnvilRenderer::new);
        event.registerEntityRenderer(ModEntities.CHARON.get(),com.devaxo.templeoftheaxolotl.client.renderer.CharonRenderer::new);
        event.registerEntityRenderer(ModEntities.CHARON_FERRY.get(),com.devaxo.templeoftheaxolotl.client.renderer.CharonFerryRenderer::new);
        event.registerEntityRenderer(ModEntities.ELDRITCH_SEA_MINE.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.EldritchSeaMineRenderer::new);
        // New species share renderer plumbing but retain their unique bones and textures.
        event.registerEntityRenderer(ModEntities.BARREL_AMPHIPOD.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.BIGFIN_SQUID.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.CETUS.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.DEEP_SEA_LIZARDFISH.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.GIANT_BASKET_STAR.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.GIANT_ISOPOD.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.GIANT_OARFISH.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.GLOWING_SUCKER_OCTOPUS.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.JORMUNGANDR.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.LEEDSICHTHYS.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.LUSCA.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.PACIFIC_BLACKDRAGON.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.PACIFIC_VIPERFISH.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.SAWTOOTH_EEL.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.SEVEN_ARM_OCTOPUS.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.SUPERGIANT_AMPHIPOD.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.VAMPIRE_SQUID.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.VampireSquidRenderer::new);
        event.registerEntityRenderer(ModEntities.YETI_CRAB.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssBestiaryRenderer::new);
        event.registerEntityRenderer(ModEntities.SPECTROLOTL.get(),com.devaxo.templeoftheaxolotl.client.renderer.SpectrolotlRenderer::new);
        event.registerEntityRenderer(ModEntities.ABYSSAL_AXOLOTL.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AbyssalAxolotlRenderer::new);
        event.registerEntityRenderer(ModEntities.AXOBLOOP.get(), com.devaxo.templeoftheaxolotl.client.renderer.AxobloopRenderer::new);
        event.registerEntityRenderer(ModEntities.MEGOLOTL.get(), com.devaxo.templeoftheaxolotl.client.renderer.MegolotlRenderer::new);
        event.registerEntityRenderer(ModEntities.ABYSSAL_JELLYFISH.get(), com.devaxo.templeoftheaxolotl.client.renderer.AbyssalJellyfishRenderer::new);
        event.registerEntityRenderer(ModEntities.GHOSTFISH.get(), com.devaxo.templeoftheaxolotl.client.renderer.GhostfishRenderer::new);
        event.registerEntityRenderer(ModEntities.ABYSSAL_ANGLER.get(), com.devaxo.templeoftheaxolotl.client.renderer.AbyssalAnglerRenderer::new);
        event.registerEntityRenderer(ModEntities.AXOKRAKEN.get(), com.devaxo.templeoftheaxolotl.client.renderer.AxokrakenRenderer::new);
        event.registerEntityRenderer(ModEntities.MEROLOTL.get(), com.devaxo.templeoftheaxolotl.client.renderer.MerolotlRenderer::new);
        event.registerEntityRenderer(ModEntities.ATLANTEAN_MEROLOTL.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AtlanteanMerolotlRenderer::new);
        event.registerEntityRenderer(ModEntities.ATTACK_TENTACLE.get(), com.devaxo.templeoftheaxolotl.client.renderer.AttackTentacleRenderer::new);
        event.registerEntityRenderer(ModEntities.AXOCTHULU.get(), com.devaxo.templeoftheaxolotl.client.renderer.AxoCthuluRenderer::new);
        event.registerEntityRenderer(ModEntities.AXOLEVIATHAN.get(),com.devaxo.templeoftheaxolotl.client.renderer.AxoleviathanRenderer::new);
        event.registerEntityRenderer(ModEntities.SHORKOLOTL_100.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.Shorkolotl100Renderer::new);
        event.registerEntityRenderer(ModEntities.WAIFU_AXOLUTHU.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.WaifuAxoluthuRenderer::new);
        event.registerEntityRenderer(ModEntities.CLUCKLES.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.ClucklesRenderer::new);
        event.registerEntityRenderer(ModEntities.WRATH_HEAD_HITBOX.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.WrathHeadHitboxRenderer::new);
        event.registerEntityRenderer(ModEntities.BOSS_WRATH.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.BossWrathRenderer::new);
        event.registerEntityRenderer(ModEntities.AXOLOTL_ALLFATHER.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.AxolotlAllfatherRenderer::new);
        event.registerEntityRenderer(ModEntities.TAMEABLE_WRATH.get(),
                com.devaxo.templeoftheaxolotl.client.renderer.TameableWrathRenderer::new);
        event.registerEntityRenderer(
                ModEntities.AXOLOTL_ABSOLUTE.get(),
                AxolotlAbsoluteRenderer::new
        );
    }
}
