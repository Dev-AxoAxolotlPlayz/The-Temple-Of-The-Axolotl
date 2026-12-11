
package com.devaxo.templeoftheaxolotl.item;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.compass.TempleSeekerItem;
import com.devaxo.templeoftheaxolotl.effect.ModEffects;
import com.devaxo.templeoftheaxolotl.entity.ModEntities;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ArmorItem;

public final class ModItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(TempleOfTheAxolotl.MODID);


    // V32 Reef.IO: materials, storage drives and wireless module.
    public static final DeferredItem<Item> JELLYFISH_STINGER = basic("jellyfish_stinger", 64);
    public static final DeferredItem<Item> JELLY_MEMBRANE = basic("jelly_membrane", 64);
    public static final DeferredItem<Item> GHOSTFISH_SCALE = basic("ghostfish_scale", 64);
    public static final DeferredItem<Item> ANGLER_BULB = basic("angler_bulb", 64);
    public static final DeferredItem<Item> ANEMONE_BUNDLE = basic("anemone_bundle", 64);
    public static final DeferredItem<Item> KELP_BUNDLE = basic("kelp_bundle", 64);
    public static final DeferredItem<Item> SEAWEED_WRAPPED_FILLET = ITEMS.registerSimpleItem("seaweed_wrapped_fillet",new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(.8F).fast().build()));
    public static final DeferredItem<Item> CORAL_BASE = basic("coral_base", 64);
    public static final DeferredItem<Item> TROPICAL_FISH_DRIVE = basic("tropical_fish_drive", 1);
    public static final DeferredItem<Item> JELLYFISH_DRIVE = basic("jellyfish_drive", 1);
    public static final DeferredItem<Item> GHOSTFISH_DRIVE = basic("ghostfish_drive", 1);
    public static final DeferredItem<Item> ANGLER_DRIVE = basic("angler_drive", 1);
    public static final DeferredItem<Item> OOWOO_WIRELESS_NETWORKING = basic("oowoo_wireless_networking", 1);

    // Baby Noodle programmable companion items.
    public static final DeferredItem<Item> NOODLE_BUCKET = ITEMS.register("abyssal_axolotl_bucket", () ->
            new com.devaxo.templeoftheaxolotl.entity.NoodleBucketItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> SPECTROLOTL_BUCKET=ITEMS.register("spectrolotl_bucket",()->new com.devaxo.templeoftheaxolotl.entity.NoodleBucketItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> NOODLE_STARTER = ITEMS.register("baby_noodle_starter_bundle", () ->
            new com.devaxo.templeoftheaxolotl.entity.NoodleStarterItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> ABYSSAL_CHARM = ITEMS.register("abyssal_charm", () ->
            new com.devaxo.templeoftheaxolotl.entity.AbyssalCharmItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> NOODLE_COMMAND_BOOK = ITEMS.register("book_of_commands", () ->
            new com.devaxo.templeoftheaxolotl.entity.NoodleCommandBookItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> SEASHELL_COMMAND_WHISTLE = ITEMS.register("seashell_command_whistle", () -> new SeashellCommandWhistleItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> ABYSSAL_RING = basic("abyssal_ring", 1);
    public static final DeferredItem<Item> ABYSSAL_COMPANION_REGISTRY = ITEMS.register("abyssal_companion_registry", () ->
            new com.devaxo.templeoftheaxolotl.entity.NoodleCommandBookItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> ARCHITECTS_JOURNAL = ITEMS.register("architects_journal", () ->
            new com.devaxo.templeoftheaxolotl.entity.AxoluthuArchitectJournalItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> CELESTIAL_BLUEPRINT = ITEMS.register("celestial_blueprint", () ->
            new com.devaxo.templeoftheaxolotl.entity.AxoluthuCelestialBlueprintItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> NOODLE_TRAINING_MEDAL = ITEMS.register("training_medal", () ->
            new com.devaxo.templeoftheaxolotl.entity.NoodleMedalItem(new Item.Properties().stacksTo(1)));

    // Round 6: each Innate medal has its own registry identity. Legacy training_medal remains for command teaching.
    public static final DeferredItem<Item> NOODLE_DEMI_MEDAL = ITEMS.register("demi_medal", () ->
            new com.devaxo.templeoftheaxolotl.entity.NoodleMedalItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> NOODLE_FUSED_DEMI_MEDAL = ITEMS.register("fused_demi_medal", () ->
            new com.devaxo.templeoftheaxolotl.entity.NoodleMedalItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> NOODLE_QUASI_MEDAL = ITEMS.register("quasi_medal", () ->
            new com.devaxo.templeoftheaxolotl.entity.NoodleMedalItem(new Item.Properties().stacksTo(1)));
    public static final java.util.Map<String, DeferredItem<Item>> NOODLE_INNATE_MEDALS = registerInnateMedals();
    private static java.util.Map<String, DeferredItem<Item>> registerInnateMedals() {
        java.util.Map<String, DeferredItem<Item>> medals = new java.util.LinkedHashMap<>();
        for (String trait : java.util.List.of("creeper_sense", "blink", "impervious", "devilish", "angelic", "berserker", "tank", "prospector", "ghost", "homing", "gill_knowledge", "green_flippers","driller")) {
            medals.put(trait, ITEMS.register(trait + "_medal", () ->
                    new com.devaxo.templeoftheaxolotl.entity.NoodleMedalItem(new Item.Properties().stacksTo(1))));
        }
        return java.util.Collections.unmodifiableMap(medals);
    }

    // Axolite metal: future smithing-template ingredient.
    public static final DeferredItem<Item> STARDUST = basic("stardust", 64);
    public static final DeferredItem<net.minecraft.world.item.TridentItem> AXOLITE_TRIDENT = ITEMS.register("axolite_trident", () -> new AxoliteRepairTrident(new Item.Properties().durability(250).attributes(
            net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE,
                    new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "axolite_trident_damage"),
                        12.0, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                    net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED,
                    new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "axolite_trident_speed"),
                        -2.9, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                    net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                .build())));
    // Cosmic Trident: inherits vanilla TridentItem behavior and Axolite combat hooks.
    public static final DeferredItem<net.minecraft.world.item.TridentItem> COSMIC_TRIDENT = ITEMS.register("cosmic_trident", () -> new CosmicTridentItem(new Item.Properties().durability(250).attributes(
            net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE,
                    new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "cosmic_trident_damage"),
                        15.0, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                    net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED,
                    new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "cosmic_trident_speed"),
                        -2.9, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                    net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND).build())));
    public static final DeferredItem<Item> AXOLITE_PRONGS = basic("axolite_prongs", 64);
    public static final DeferredItem<Item> AXOLITE_HILT = basic("axolite_hilt", 64);
    public static final DeferredItem<Item> AXOLITE_POMMEL = basic("axolite_pommel", 64);
    public static final DeferredItem<Item> AXOLITE_INGOT = basic("axolite_ingot", 64);

    // Axolite tools: iron harvest restriction, 9 mining speed, 1561 durability.
    public static final DeferredItem<net.minecraft.world.item.PickaxeItem> AXOLITE_PICKAXE = ITEMS.register("axolite_pickaxe", () ->
            new net.minecraft.world.item.PickaxeItem(AxoliteTier.INSTANCE, new Item.Properties().attributes(
                    net.minecraft.world.item.PickaxeItem.createAttributes(AxoliteTier.INSTANCE, 1.0F, -2.8F))));
    public static final DeferredItem<net.minecraft.world.item.PickaxeItem> AXOLITE_PICKAXE_TIER_2 = ITEMS.register("axolite_pickaxe_tier_2", () ->
            new net.minecraft.world.item.PickaxeItem(AxolitePickaxeTier.SECOND, new Item.Properties().attributes(
                    net.minecraft.world.item.PickaxeItem.createAttributes(AxolitePickaxeTier.SECOND, 1.0F, -2.8F))));
    public static final DeferredItem<net.minecraft.world.item.PickaxeItem> AXOLITE_PICKAXE_TIER_3 = ITEMS.register("axolite_pickaxe_tier_3", () ->
            new net.minecraft.world.item.PickaxeItem(AxolitePickaxeTier.THIRD, new Item.Properties().attributes(
                    net.minecraft.world.item.PickaxeItem.createAttributes(AxolitePickaxeTier.THIRD, 1.0F, -2.8F))));
    public static boolean isAxolitePickaxe(net.minecraft.world.item.ItemStack stack) {
        return stack.is(AXOLITE_PICKAXE.get()) || stack.is(AXOLITE_PICKAXE_TIER_2.get()) || stack.is(AXOLITE_PICKAXE_TIER_3.get());
    }
    public static final DeferredItem<net.minecraft.world.item.AxeItem> AXOLITE_AXE = ITEMS.register("axolite_axe", () ->
            new net.minecraft.world.item.AxeItem(AxoliteTier.INSTANCE, new Item.Properties().attributes(
                    net.minecraft.world.item.AxeItem.createAttributes(AxoliteTier.INSTANCE, 6.0F, -3.1F))));
    public static final DeferredItem<net.minecraft.world.item.ShovelItem> AXOLITE_SHOVEL = ITEMS.register("axolite_shovel", () ->
            new net.minecraft.world.item.ShovelItem(AxoliteTier.INSTANCE, new Item.Properties().attributes(
                    net.minecraft.world.item.ShovelItem.createAttributes(AxoliteTier.INSTANCE, 1.5F, -3.0F))));
    public static final DeferredItem<net.minecraft.world.item.HoeItem> AXOLITE_HOE = ITEMS.register("axolite_hoe", () ->
            new net.minecraft.world.item.HoeItem(AxoliteTier.INSTANCE, new Item.Properties().attributes(
                    net.minecraft.world.item.HoeItem.createAttributes(AxoliteTier.INSTANCE, -2.0F, -1.0F))));
    public static final DeferredItem<net.minecraft.world.item.SwordItem> AXOLITE_SWORD = ITEMS.register("axolite_sword", () ->
            new net.minecraft.world.item.SwordItem(AxoliteTier.INSTANCE, new Item.Properties().attributes(
                    net.minecraft.world.item.SwordItem.createAttributes(AxoliteTier.INSTANCE, 3, -2.4F))));

    // Axolite stage 1: pink raw dust becomes cyan after smelting.
    public static final DeferredItem<Item> RAW_AXOLITE_DUST = basic("raw_axolite_dust", 64);
    public static final DeferredItem<Item> REFINED_AXOLITE_DUST = basic("refined_axolite_dust", 64);

    // Shorkolotl-100 microcrafting materials.
    public static final DeferredItem<Item> REINFORCED_IRON_PLATING = basic("reinforced_iron_plating", 64);
    public static final DeferredItem<Item> SCALDING_PLATE = basic("scalding_plate", 64);
    public static final DeferredItem<Item> METAL_ROD = basic("metal_rod", 64);
    public static final DeferredItem<Item> RIVET = basic("rivet", 64);
    public static final DeferredItem<Item> BOLT = basic("bolt", 64);
    public static final DeferredItem<Item> WASHER = basic("washer", 64);
    public static final DeferredItem<Item> SPRING = basic("spring", 64);
    public static final DeferredItem<Item> MALLEABLE_SHEETMETAL = basic("malleable_sheetmetal", 64);
    public static final DeferredItem<Item> METAL_GEAR = basic("metal_gear", 64);
    public static final DeferredItem<Item> MOLTEN_SAND = basic("molten_sand", 64);
    public static final DeferredItem<Item> GLASS_MOLD = basic("glass_mold", 64);
    public static final DeferredItem<Item> MOLTEN_GLASS_IN_A_MOLD = basic("molten_glass_in_a_mold", 64);
    public static final DeferredItem<Item> PRESSURE_TREATED_ACRYLIC_PANEL = basic("pressure_treated_acrylic_panel", 64);
    public static final DeferredItem<Item> GLOW_STRIP = basic("glow_strip", 64);

    // Shipyard component assemblies.
    public static final DeferredItem<Item> COCKPIT_GLASS = basic("cockpit_glass", 64);
    public static final DeferredItem<Item> AIR_JET_THRUSTER = basic("air_jet_thruster", 64);
    public static final DeferredItem<Item> TAIL_RUDDER = basic("tail_rudder", 64);
    public static final DeferredItem<Item> SHORKOLOTL_COCKPIT = basic("shorkolotl_cockpit", 64);
    public static final DeferredItem<Item> FLIPPER_STABILIZER = basic("flipper_stabilizer", 64);
    public static final DeferredItem<Item> SHORKOLOTL_HULL = basic("shorkolotl_hull", 64);
    public static final DeferredItem<Item> SHORKOLOTL_TAIL = basic("shorkolotl_tail", 64);
    public static final DeferredItem<Item> MACHINING_BLOCK = basic("machining_block", 64);
    public static final DeferredItem<Item> BOOM_TRUSS_BLOCK = basic("boom_truss_block", 64);
    public static final DeferredItem<Item> CRANE_HOOK = basic("crane_hook", 64);

    // Shipyard-only craftable, boat-style water deployment item.
    public static final DeferredItem<Shorkolotl100Item> SHORKOLOTL_100_ITEM =
            ITEMS.register("shorkolotl_100_item", () -> new Shorkolotl100Item(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<TempleSeekerItem> TEMPLE_SEEKER =
            ITEMS.register("temple_seeker", () -> new TempleSeekerItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<TempleLootbagItem> TEMPLE_LOOTBAG =
            ITEMS.register("temple_lootbag", () -> new TempleLootbagItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<LimboGravestoneItem> SEALED_LIMBO_GRAVE=ITEMS.register("sealed_limbo_gravestone",()->new LimboGravestoneItem(new Item.Properties()));
    public static final DeferredItem<LimboGravestoneItem> CRACKED_LIMBO_GRAVE=ITEMS.register("cracked_limbo_gravestone",()->new LimboGravestoneItem(new Item.Properties()));
    public static final DeferredItem<Item> GRAVE_KEY = ITEMS.register("pearlescent_grave_key", () -> new Item(new Item.Properties().stacksTo(1).fireResistant()));
    public static final DeferredItem<WorldLootBundleItem> WORLD_LOOT_BUNDLE = ITEMS.register("world_loot_bundle", () -> new WorldLootBundleItem(new Item.Properties()));

    // 08-D1.5.5.1 celestial soundtrack and collectible materials.
    public static final DeferredItem<Item> COSMIC_ESSENCE = basic("cosmic_essence", 64);
    public static final DeferredItem<Item> EYE_OF_THE_ABYSS = basic("eye_of_the_abyss", 64);
    public static final DeferredItem<Item> CELESTIAL_JUKEBOX = basic("celestial_jukebox", 1);
    public static final DeferredItem<Item> DISC_COSMIC_SEAS = ITEMS.register("disc_cosmic_seas", () -> new Item(new Item.Properties().stacksTo(1).jukeboxPlayable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.JUKEBOX_SONG, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "disc_cosmic_seas")))));
    public static final DeferredItem<Item> DISC_BENEATH_SURFACE = ITEMS.register("disc_beneath_surface", () -> new Item(new Item.Properties().stacksTo(1).jukeboxPlayable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.JUKEBOX_SONG, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "disc_beneath_surface")))));
    public static final DeferredItem<Item> DISC_OUT_OF_REACH = ITEMS.register("disc_out_of_reach", () -> new Item(new Item.Properties().stacksTo(1).jukeboxPlayable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.JUKEBOX_SONG, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "disc_out_of_reach")))));
    public static final DeferredItem<Item> DISC_RAGE = ITEMS.register("disc_rage", () -> new Item(new Item.Properties().stacksTo(1).jukeboxPlayable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.JUKEBOX_SONG, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "disc_rage")))));
    public static final DeferredItem<Item> DISC_REUNION = ITEMS.register("disc_reunion", () -> new Item(new Item.Properties().stacksTo(1).jukeboxPlayable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.JUKEBOX_SONG, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "disc_reunion")))));
    public static final DeferredItem<Item> DISC_DOMINION = ITEMS.register("disc_dominion", () -> new Item(new Item.Properties().stacksTo(1).jukeboxPlayable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.JUKEBOX_SONG, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "disc_dominion")))));

    // Patch 08-D1.5.2: dedicated equipment modules.
    public static final DeferredItem<Item> CELESTIAL_REPOSITORY = basic("celestial_repository_module", 1);
    public static final DeferredItem<Item> IRON_REPOSITORY = basic("iron_repository_module", 1);
    public static final DeferredItem<Item> GOLD_REPOSITORY = basic("gold_repository_module", 1);
    public static final DeferredItem<Item> DIAMOND_REPOSITORY = basic("diamond_repository_module", 1);
    public static final DeferredItem<Item> NETHERITE_REPOSITORY = basic("netherite_repository_module", 1);
    public static final DeferredItem<Item> ABYSSAL_EGG = ITEMS.register("abyssal_egg", () -> new AbyssalEggItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> HEART_OF_THE_ABYSS = basic("heart_of_the_abyss", 64);
    public static final DeferredItem<Item> AXOLITE_PLATING = basic("axolite_plating", 64);
    public static final DeferredItem<Item> ABYSSAL_TORCH = ITEMS.register("abyssal_torch", () ->
            new net.minecraft.world.item.BlockItem(
                    com.devaxo.templeoftheaxolotl.registry.ModBlocks.ABYSSAL_TORCH.get(), new Item.Properties()));
    public static final DeferredItem<Item> ABYSS_PRESSURE_GAUGE = basic("abyss_pressure_gauge", 1);
    public static final DeferredItem<Item> KRAKEN_LIMB = basic("kraken_limb", 64);
    public static final DeferredItem<Item> AXOLUTHUS_PROMISE = ITEMS.register("axoluthus_promise", () -> new UpgradeModuleItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> ABYSSAL_GILLS = ITEMS.register("abyssal_gills",()->new UpgradeModuleItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> ABYSSAL_LANTERN = basic("abyssal_lantern", 1);
    public static final DeferredItem<Item> CELESTIAL_MAGNET = ITEMS.register("celestial_magnet", () -> new UpgradeModuleItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> LOGISTICS_MAESTRO = basic("logistics_maestro", 1);
    public static final DeferredItem<Item> CELESTIAL_ANVIL = ITEMS.register("celestial_anvil", () ->
            new net.minecraft.world.item.BlockItem(
                    com.devaxo.templeoftheaxolotl.registry.ModBlocks.CELESTIAL_ANVIL_BLOCK.get(),
                    new Item.Properties().stacksTo(1)));

    private ModItems() {}

    // =========================================
    // ITEM HELPERS
    // =========================================

    private static DeferredItem<Item> basic(
            String id,
            int maxStackSize
    ) {
        return ITEMS.registerSimpleItem(
                id,
                new Item.Properties().stacksTo(maxStackSize)
        );
    }

    private static DeferredItem<Item> food(
            String id,
            int maxStackSize,
            int nutrition,
            float saturation,
            boolean alwaysEdible
    ) {
        FoodProperties.Builder builder = new FoodProperties.Builder()
                .nutrition(nutrition)
                .saturationModifier(saturation);

        if (id.equals("bowl_of_rice")) return ITEMS.register(id, () -> new RiceBowlItem(new Item.Properties().stacksTo(maxStackSize).food(builder.build())));
        if (alwaysEdible) {
            builder.alwaysEdible();
        }

        return ITEMS.registerSimpleItem(
                id,
                new Item.Properties()
                        .stacksTo(maxStackSize)
                        .food(builder.build())
        );
    }

    // =========================================
    // CELESTIAL SUSHI FOOD HELPER
    // =========================================

    private static DeferredItem<Item> celestialSushi(
            String id,
            int nutrition,
            float saturation,
            boolean oasis
    ) {
        FoodProperties.Builder builder = new FoodProperties.Builder()
                .nutrition(nutrition)
                .saturationModifier(saturation)
                .alwaysEdible();

        if (oasis) {

            // Regeneration II - 20 seconds
            builder.effect(
                    () -> new MobEffectInstance(
                            MobEffects.REGENERATION,
                            400,
                            1
                    ),
                    1.0F
            );

            // Absorption IV - 2 minutes
            builder.effect(
                    () -> new MobEffectInstance(
                            MobEffects.ABSORPTION,
                            2400,
                            3
                    ),
                    1.0F
            );

            // Resistance I - 5 minutes
            builder.effect(
                    () -> new MobEffectInstance(
                            MobEffects.DAMAGE_RESISTANCE,
                            6000,
                            0
                    ),
                    1.0F
            );

            // Fire Resistance I - 5 minutes
            builder.effect(
                    () -> new MobEffectInstance(
                            MobEffects.FIRE_RESISTANCE,
                            6000,
                            0
                    ),
                    1.0F
            );

            // Speed I - 5 minutes
            builder.effect(
                    () -> new MobEffectInstance(
                            MobEffects.MOVEMENT_SPEED,
                            6000,
                            0
                    ),
                    1.0F
            );

            // Freezing Immunity - 5 minutes
            builder.effect(
                    () -> new MobEffectInstance(
                            ModEffects.FREEZING_IMMUNITY,
                            6000,
                            0
                    ),
                    1.0F
            );

        } else {

            // Regeneration II - 10 seconds
            builder.effect(
                    () -> new MobEffectInstance(
                            MobEffects.REGENERATION,
                            200,
                            1
                    ),
                    1.0F
            );

            // Absorption II - 3 minutes
            builder.effect(
                    () -> new MobEffectInstance(
                            MobEffects.ABSORPTION,
                            3600,
                            1
                    ),
                    1.0F
            );
        }

        return ITEMS.registerSimpleItem(
                id,
                new Item.Properties()
                        .stacksTo(32)
                        .food(builder.build())
        );
    }

    // =========================================
    // AGRICULTURE & BASIC INGREDIENTS
    // =========================================

    public static final DeferredItem<Item> GRAIN =
            basic("grain", 64);

    public static final DeferredItem<Item> UNCOOKED_RICE =
            basic("uncooked_rice", 64);

    public static final DeferredItem<Item> KOJI =
            basic("koji", 64);

    public static final DeferredItem<Item> SALT =
            basic("salt", 64);

    public static final DeferredItem<Item> SALTWATER_BUCKET =
            basic("saltwater_bucket", 16);

    public static final DeferredItem<Item> UNCOOKED_RICE_BOWL =
            basic("uncooked_rice_bowl", 64);

    public static final DeferredItem<Item> BOWL_OF_RICE =
            food("bowl_of_rice", 64, 6, 0.15F, false);

    public static final DeferredItem<Item> SUSHI_RICE =
            basic("sushi_rice", 64);

    // =========================================
    // SUSHI INGREDIENTS & DISHES
    // =========================================

    public static final DeferredItem<Item> TROPICAL_FISH_FILLET =
            basic("tropical_fish_fillet", 64);

    public static final DeferredItem<Item> TROPICAL_FISH_SUSHI =
            food("tropical_fish_sushi", 64, 4, 0.3F, false);

    public static final DeferredItem<Item> GOLD_PAPER =
            basic("gold_paper", 64);

    public static final DeferredItem<Item> GOLDEN_TROPICAL_FISH_SUSHI =
            food("golden_tropical_fish_sushi", 32, 6, 0.6F, false);

    // Enhanced Golden Apple
    public static final DeferredItem<Item> AXOLOTLS_DREAM_SUSHI =
            celestialSushi(
                    "axolotls_dream_sushi",
                    8,
                    0.9F,
                    false
            );

    // Enhanced Enchanted Golden Apple
    public static final DeferredItem<Item> AXOLOTLS_OASIS_SUSHI =
            celestialSushi(
                    "axolotls_oasis_sushi",
                    10,
                    0.9F,
                    true
            );

    // =========================================
    // BENTO BOXES & TROPHIES
    // =========================================

    public static final DeferredItem<Item> DREAM_BENTO_BOX =
            basic("dream_bento_box", 16);

    public static final DeferredItem<Item> OASIS_BENTO_BOX =
            basic("oasis_bento_box", 16);

    public static final DeferredItem<Item> WHITE_AXOLOTL_TROPHY =
            basic("white_axolotl_trophy", 1);

    public static final DeferredItem<Item> BLACK_AXOLOTL_TROPHY =
            basic("black_axolotl_trophy", 1);

    // =========================================
    // ROYAL KITCHEN TOOLS
    // =========================================

    // 32 durability, loses 2 per crafting use.
    public static final DeferredItem<Item> MEAT_TENDERIZER =
            ITEMS.register(
                    "meat_tenderizer",
                    () -> new CraftingToolItem(
                            new Item.Properties().durability(32),
                            2
                    )
            );

    // 128 durability, loses 1 per crafting use.
    public static final DeferredItem<Item> FILLET_KNIFE =
            ITEMS.register(
                    "fillet_knife",
                    () -> new CraftingToolItem(
                            new Item.Properties().durability(128),
                            1
                    )
            );

    // Reusable crafting catalyst, no durability loss.
    public static final DeferredItem<Item> HANDHELD_HYDRAULIC_PRESS =
            ITEMS.register(
                    "handheld_hydraulic_press",
                    () -> new CraftingToolItem(
                            new Item.Properties().stacksTo(1),
                            0
                    )
            );

    // =========================================
    // CELESTIAL CRAFTING MATERIALS
    // =========================================

    // Celestial progression ingredients.
    public static final DeferredItem<Item> SHARD_OF_DIVINITY = basic("shard_of_divinity", 64);
    public static final DeferredItem<Item> ORB_OF_ENVY = basic("orb_of_envy", 64);
    public static final DeferredItem<Item> CELESTIAL_KEY = basic("celestial_key", 1);

    // =========================================
    // Axolite armor: Diamond durability and Netherite-level combat protection.
    public static final DeferredItem<AxoliteArmorItem> AXOLITE_HELMET = ITEMS.register("axolite_helmet", () ->
            new AxoliteArmorItem(ArmorMaterials.DIAMOND, ArmorItem.Type.HELMET, new Item.Properties().durability(363)));
    public static final DeferredItem<AxoliteArmorItem> AXOLITE_CHESTPLATE = ITEMS.register("axolite_chestplate", () ->
            new AxoliteArmorItem(ArmorMaterials.DIAMOND, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(528)));
    public static final DeferredItem<AxoliteArmorItem> AXOLITE_LEGGINGS = ITEMS.register("axolite_leggings", () ->
            new AxoliteArmorItem(ArmorMaterials.DIAMOND, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(495)));
    public static final DeferredItem<AxoliteArmorItem> AXOLITE_BOOTS = ITEMS.register("axolite_boots", () ->
            new AxoliteArmorItem(ArmorMaterials.DIAMOND, ArmorItem.Type.BOOTS, new Item.Properties().durability(429)));

// CELESTIAL AXOLOTL ARMOR
// =========================================

    public static final DeferredItem<CelestialArmorItem> AXOLOTL_CHESTPLATE =
            ITEMS.register("axolotl_chestplate",
                    () -> new CelestialArmorItem(
                            ArmorMaterials.NETHERITE,
                            ArmorItem.Type.CHESTPLATE,
                            new Item.Properties().stacksTo(1)
                    ));

    public static final DeferredItem<CelestialArmorItem> AXOLOTL_LEGGINGS =
            ITEMS.register("axolotl_leggings",
                    () -> new CelestialArmorItem(
                            ArmorMaterials.NETHERITE,
                            ArmorItem.Type.LEGGINGS,
                            new Item.Properties().stacksTo(1)
                    ));

    public static final DeferredItem<CelestialArmorItem> AXOLOTL_BOOTS =
            ITEMS.register("axolotl_boots",
                    () -> new CelestialArmorItem(
                            ArmorMaterials.NETHERITE,
                            ArmorItem.Type.BOOTS,
                            new Item.Properties().stacksTo(1)
                    ));

    public static final DeferredItem<Item> YIN_SINGULARITY =
            basic("yin_singularity", 1);

    public static final DeferredItem<Item> YANG_SINGULARITY =
            basic("yang_singularity", 1);


    public static final DeferredItem<Item> RING_OF_THE_ONE =
            ITEMS.register(
                    "ring_of_the_one",
                    () -> new RingOfTheOneItem(
                            RingOfTheOneItem.createProperties()
                    )
            );



    public static final DeferredItem<Item> AXOLOTL_ABSOLUTE =
            ITEMS.register(
                    "axolotl_absolute",
                    () -> new AxolotlAbsoluteItem(
                            AxolotlAbsoluteItem.createProperties()
                    )
            );


    /** Celestial Tesseract = Temple Seeker + four Eyes of the Abyss. */
    public static final DeferredItem<CelestialTesseractItem> CELESTIAL_TESSERACT =
            ITEMS.register("celestial_tesseract", () -> new CelestialTesseractItem(
                    new Item.Properties().stacksTo(1).fireResistant()));
    public static final DeferredItem<DeferredSpawnEggItem> AXOLOTL_ALLFATHER_SPAWN_EGG =
            ITEMS.register("axolotl_allfather_spawn_egg", () -> new DeferredSpawnEggItem(
                    ModEntities.AXOLOTL_ALLFATHER, 0xEAE9FF, 0x49DFE6, new Item.Properties()));

    // =========================================
    // AXOLOTL ABOVE ALL - TEMPORARY SPAWN EGG
    // =========================================

    public static final DeferredItem<DeferredSpawnEggItem> ABYSSAL_AXOLOTL_SPAWN_EGG = ITEMS.register(
            "abyssal_axolotl_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.ABYSSAL_AXOLOTL,
                    0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ATLANTEAN_MEROLOTL_SPAWN_EGG = ITEMS.register(
            "atlantean_merolotl_spawn_egg", () -> new DeferredSpawnEggItem(
                    ModEntities.ATLANTEAN_MEROLOTL,0x50E9EF,0x07538F,new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> MEROLOTL_SPAWN_EGG = ITEMS.register(
            "merolotl_spawn_egg", () -> new DeferredSpawnEggItem(
                    ModEntities.MEROLOTL, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> AXOLOTL_ABSOLUTE_SPAWN_EGG =
            ITEMS.register(
                    "axolotl_above_all_spawn_egg",
                    () -> new DeferredSpawnEggItem(
                            ModEntities.AXOLOTL_ABSOLUTE,
                            0xFFFFFF,
                            0xFFFFFF,
                            new Item.Properties().stacksTo(64)
                    )
            );

    public static final DeferredItem<DeferredSpawnEggItem> WAIFU_AXOLUTHU_SPAWN_EGG = ITEMS.register(
            "waifu_axoluthu_spawn_egg", () -> new DeferredSpawnEggItem(
                    ModEntities.WAIFU_AXOLUTHU, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> CLUCKLES_SPAWN_EGG = ITEMS.register(
            "cluckles_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.CLUCKLES,
                    0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> BOSS_WRATH_SPAWN_EGG = ITEMS.register(
            "boss_wrath_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.BOSS_WRATH,
                    0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> TAMEABLE_WRATH_SPAWN_EGG = ITEMS.register(
            "tameable_wrath_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.TAMEABLE_WRATH,
                    0xFFFFFF, 0xFFFFFF, new Item.Properties()));

    // Seven Abyssal creature spawn eggs.
    public static final DeferredItem<DeferredSpawnEggItem> MEGOLOTL_SPAWN_EGG = ITEMS.register(
            "megolotl_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.MEGOLOTL, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ABYSSAL_JELLYFISH_SPAWN_EGG = ITEMS.register(
            "abyssal_jellyfish_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.ABYSSAL_JELLYFISH, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> AXOBLOOP_SPAWN_EGG = ITEMS.register(
            "axobloop_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.AXOBLOOP, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> GHOSTFISH_SPAWN_EGG = ITEMS.register(
            "ghostfish_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.GHOSTFISH, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ABYSSAL_ANGLER_SPAWN_EGG = ITEMS.register(
            "abyssal_angler_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.ABYSSAL_ANGLER, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> AXOCTHULU_SPAWN_EGG = ITEMS.register(
            "axocthulu_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.AXOCTHULU,
                    0x211033, 0xB56BDF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> AXOLEVIATHAN_SPAWN_EGG = ITEMS.register(
            "axoleviathan_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.AXOLEVIATHAN, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> AXOKRAKEN_SPAWN_EGG = ITEMS.register(
            "axokraken_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.AXOKRAKEN, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));

    // GeckoLib bestiary creature spawn eggs for creative testing and debugging.
    public static final DeferredItem<DeferredSpawnEggItem> BARREL_AMPHIPOD_SPAWN_EGG = ITEMS.register(
            "barrel_amphipod_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.BARREL_AMPHIPOD,
                    0x5B6E80, 0xC8B58B, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> BIGFIN_SQUID_SPAWN_EGG = ITEMS.register(
            "bigfin_squid_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.BIGFIN_SQUID,
                    0x17394F, 0x58CBD6, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> CETUS_SPAWN_EGG = ITEMS.register(
            "cetus_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.CETUS,
                    0x17394F, 0x58CBD6, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> DEEP_SEA_LIZARDFISH_SPAWN_EGG = ITEMS.register(
            "deep_sea_lizardfish_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.DEEP_SEA_LIZARDFISH,
                    0x17394F, 0x58CBD6, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> GIANT_BASKET_STAR_SPAWN_EGG = ITEMS.register(
            "giant_basket_star_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.GIANT_BASKET_STAR,
                    0x17394F, 0x58CBD6, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> GIANT_ISOPOD_SPAWN_EGG = ITEMS.register(
            "giant_isopod_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.GIANT_ISOPOD,
                    0x5B6E80, 0xC8B58B, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> GIANT_OARFISH_SPAWN_EGG = ITEMS.register(
            "giant_oarfish_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.GIANT_OARFISH,
                    0x17394F, 0x58CBD6, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> GLOWING_SUCKER_OCTOPUS_SPAWN_EGG = ITEMS.register(
            "glowing_sucker_octopus_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.GLOWING_SUCKER_OCTOPUS,
                    0x17394F, 0x58CBD6, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> JORMUNGANDR_SPAWN_EGG = ITEMS.register(
            "jormungandr_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.JORMUNGANDR,
                    0x17394F, 0x58CBD6, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> LEEDSICHTHYS_SPAWN_EGG = ITEMS.register(
            "leedsichthys_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.LEEDSICHTHYS,
                    0x17394F, 0x58CBD6, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> LUSCA_SPAWN_EGG = ITEMS.register(
            "lusca_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.LUSCA,
                    0x17394F, 0x58CBD6, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> PACIFIC_BLACKDRAGON_SPAWN_EGG = ITEMS.register(
            "pacific_blackdragon_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.PACIFIC_BLACKDRAGON,
                    0x17394F, 0x58CBD6, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> PACIFIC_VIPERFISH_SPAWN_EGG = ITEMS.register(
            "pacific_viperfish_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.PACIFIC_VIPERFISH,
                    0x17394F, 0x58CBD6, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SAWTOOTH_EEL_SPAWN_EGG = ITEMS.register(
            "sawtooth_eel_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.SAWTOOTH_EEL,
                    0x17394F, 0x58CBD6, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SEVEN_ARM_OCTOPUS_SPAWN_EGG = ITEMS.register(
            "seven_arm_octopus_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.SEVEN_ARM_OCTOPUS,
                    0x17394F, 0x58CBD6, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SUPERGIANT_AMPHIPOD_SPAWN_EGG = ITEMS.register(
            "supergiant_amphipod_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.SUPERGIANT_AMPHIPOD,
                    0x5B6E80, 0xC8B58B, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> VAMPIRE_SQUID_SPAWN_EGG = ITEMS.register(
            "vampire_squid_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.VAMPIRE_SQUID,
                    0x17394F, 0x58CBD6, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> YETI_CRAB_SPAWN_EGG = ITEMS.register(
            "yeti_crab_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.YETI_CRAB,
                    0x5B6E80, 0xC8B58B, new Item.Properties()));

    // =========================================
    // CREATIVE TAB ICON ITEM
    // =========================================

    public static final DeferredItem<Item> AXOLOTL_TAB_ICON =
            basic("axolotl_tab_icon", 1);

    // =========================================
    // CREATIVE MODE TAB
    // =========================================

    public static void addToCreativeTab(
            CreativeModeTab.Output output
    ) {

        output.accept(RAW_AXOLITE_DUST.get());
        output.accept(REFINED_AXOLITE_DUST.get());
        output.accept(AXOLITE_INGOT.get());
        output.accept(AXOLITE_PRONGS.get());
        output.accept(AXOLITE_HILT.get());
        output.accept(AXOLITE_POMMEL.get());
        output.accept(AXOLITE_TRIDENT.get());
        output.accept(COSMIC_TRIDENT.get());
        output.accept(HEART_OF_THE_ABYSS.get());
        output.accept(ABYSSAL_EGG.get());
        output.accept(AXOLITE_PICKAXE.get());
        output.accept(AXOLITE_PICKAXE_TIER_2.get());
        output.accept(AXOLITE_PICKAXE_TIER_3.get());
        output.accept(AXOLITE_AXE.get());
        output.accept(AXOLITE_SHOVEL.get());
        output.accept(AXOLITE_HOE.get());
        output.accept(AXOLITE_SWORD.get());

        output.accept(GRAIN.get());
        output.accept(UNCOOKED_RICE.get());
        output.accept(KOJI.get());
        output.accept(SALT.get());
        output.accept(SALTWATER_BUCKET.get());
        output.accept(UNCOOKED_RICE_BOWL.get());
        output.accept(BOWL_OF_RICE.get());
        output.accept(SUSHI_RICE.get());

        output.accept(TROPICAL_FISH_FILLET.get());
        output.accept(TROPICAL_FISH_SUSHI.get());
        output.accept(GOLD_PAPER.get());
        output.accept(GOLDEN_TROPICAL_FISH_SUSHI.get());
        output.accept(AXOLOTLS_DREAM_SUSHI.get());
        output.accept(AXOLOTLS_OASIS_SUSHI.get());

        output.accept(DREAM_BENTO_BOX.get());
        output.accept(OASIS_BENTO_BOX.get());
        output.accept(WHITE_AXOLOTL_TROPHY.get());
        output.accept(BLACK_AXOLOTL_TROPHY.get());

        output.accept(MEAT_TENDERIZER.get());
        output.accept(FILLET_KNIFE.get());
        output.accept(HANDHELD_HYDRAULIC_PRESS.get());
        output.accept(REINFORCED_IRON_PLATING.get());
        output.accept(SCALDING_PLATE.get());
        output.accept(METAL_ROD.get());
        output.accept(RIVET.get());
        output.accept(BOLT.get());
        output.accept(WASHER.get());
        output.accept(SPRING.get());
        output.accept(MALLEABLE_SHEETMETAL.get());
        output.accept(METAL_GEAR.get());
        output.accept(MOLTEN_SAND.get());
        output.accept(GLASS_MOLD.get());
        output.accept(MOLTEN_GLASS_IN_A_MOLD.get());
        output.accept(PRESSURE_TREATED_ACRYLIC_PANEL.get());
        output.accept(GLOW_STRIP.get());
        output.accept(COCKPIT_GLASS.get());
        output.accept(AIR_JET_THRUSTER.get());
        output.accept(TAIL_RUDDER.get());
        output.accept(SHORKOLOTL_COCKPIT.get());
        output.accept(FLIPPER_STABILIZER.get());
        output.accept(SHORKOLOTL_HULL.get());
        output.accept(SHORKOLOTL_100_ITEM.get());
        output.accept(SHORKOLOTL_TAIL.get());
        output.accept(MACHINING_BLOCK.get());
        output.accept(BOOM_TRUSS_BLOCK.get());
        output.accept(CRANE_HOOK.get());



        output.accept(SHARD_OF_DIVINITY.get());
        output.accept(ORB_OF_ENVY.get());
        output.accept(CELESTIAL_KEY.get());
        output.accept(AXOLITE_HELMET.get());
        output.accept(AXOLITE_CHESTPLATE.get());
        output.accept(AXOLITE_LEGGINGS.get());
        output.accept(AXOLITE_BOOTS.get());
        output.accept(AXOLOTL_CHESTPLATE.get());
        output.accept(AXOLOTL_LEGGINGS.get());
        output.accept(AXOLOTL_BOOTS.get());
        output.accept(TEMPLE_SEEKER.get());
        output.accept(TEMPLE_LOOTBAG.get());
        output.accept(CELESTIAL_REPOSITORY.get());
        output.accept(IRON_REPOSITORY.get());
        output.accept(GOLD_REPOSITORY.get());
        output.accept(DIAMOND_REPOSITORY.get());
        output.accept(NETHERITE_REPOSITORY.get());
        output.accept(AXOLITE_PLATING.get());
        output.accept(CELESTIAL_MAGNET.get());
        output.accept(ABYSS_PRESSURE_GAUGE.get());
        output.accept(AXOLUTHUS_PROMISE.get());
        output.accept(KRAKEN_LIMB.get());
        output.accept(ABYSSAL_GILLS.get());
        output.accept(ABYSSAL_LANTERN.get());
        output.accept(ABYSSAL_TORCH.get());
        // V32 Reef.IO: all craftable materials, storage drives and the wireless module.
        output.accept(JELLYFISH_STINGER.get());
        output.accept(JELLY_MEMBRANE.get());
        output.accept(GHOSTFISH_SCALE.get());
        output.accept(ANGLER_BULB.get());
        output.accept(ANEMONE_BUNDLE.get());
        output.accept(KELP_BUNDLE.get());
        output.accept(SEAWEED_WRAPPED_FILLET.get());
        output.accept(CORAL_BASE.get());
        output.accept(TROPICAL_FISH_DRIVE.get());
        output.accept(JELLYFISH_DRIVE.get());
        output.accept(GHOSTFISH_DRIVE.get());
        output.accept(ANGLER_DRIVE.get());
        output.accept(OOWOO_WIRELESS_NETWORKING.get());

        output.accept(NOODLE_BUCKET.get());
        output.accept(NOODLE_STARTER.get());
        output.accept(NOODLE_TRAINING_MEDAL.get());
        output.accept(ABYSSAL_CHARM.get());
        output.accept(SEASHELL_COMMAND_WHISTLE.get());
        output.accept(NOODLE_COMMAND_BOOK.get());
        output.accept(ABYSSAL_RING.get());
        output.accept(ABYSSAL_COMPANION_REGISTRY.get());
        output.accept(STARDUST.get());
        output.accept(LOGISTICS_MAESTRO.get());
        output.accept(CELESTIAL_ANVIL.get());
        output.accept(COSMIC_ESSENCE.get());
        output.accept(EYE_OF_THE_ABYSS.get());
        output.accept(CELESTIAL_TESSERACT.get());
        output.accept(AXOLOTL_ALLFATHER_SPAWN_EGG.get());
        output.accept(CELESTIAL_JUKEBOX.get());
        output.accept(DISC_COSMIC_SEAS.get());
        output.accept(DISC_BENEATH_SURFACE.get());
        output.accept(DISC_OUT_OF_REACH.get());
        output.accept(DISC_RAGE.get());
        output.accept(DISC_REUNION.get());
        output.accept(DISC_DOMINION.get());
        output.accept(YIN_SINGULARITY.get());
        output.accept(YANG_SINGULARITY.get());
        output.accept(RING_OF_THE_ONE.get());
        output.accept(AXOLOTL_ABSOLUTE.get());
        output.accept(AXOLOTL_ABSOLUTE_SPAWN_EGG.get());
        output.accept(ABYSSAL_AXOLOTL_SPAWN_EGG.get());
        output.accept(BARREL_AMPHIPOD_SPAWN_EGG.get());
        output.accept(BIGFIN_SQUID_SPAWN_EGG.get());
        output.accept(CETUS_SPAWN_EGG.get());
        output.accept(DEEP_SEA_LIZARDFISH_SPAWN_EGG.get());
        output.accept(GIANT_BASKET_STAR_SPAWN_EGG.get());
        output.accept(GIANT_ISOPOD_SPAWN_EGG.get());
        output.accept(GIANT_OARFISH_SPAWN_EGG.get());
        output.accept(GLOWING_SUCKER_OCTOPUS_SPAWN_EGG.get());
        output.accept(JORMUNGANDR_SPAWN_EGG.get());
        output.accept(LEEDSICHTHYS_SPAWN_EGG.get());
        output.accept(LUSCA_SPAWN_EGG.get());
        output.accept(PACIFIC_BLACKDRAGON_SPAWN_EGG.get());
        output.accept(PACIFIC_VIPERFISH_SPAWN_EGG.get());
        output.accept(SAWTOOTH_EEL_SPAWN_EGG.get());
        output.accept(SEVEN_ARM_OCTOPUS_SPAWN_EGG.get());
        output.accept(SUPERGIANT_AMPHIPOD_SPAWN_EGG.get());
        output.accept(VAMPIRE_SQUID_SPAWN_EGG.get());
        output.accept(YETI_CRAB_SPAWN_EGG.get());

        output.accept(MEROLOTL_SPAWN_EGG.get());
        output.accept(ATLANTEAN_MEROLOTL_SPAWN_EGG.get());
        output.accept(MEGOLOTL_SPAWN_EGG.get());
        output.accept(ABYSSAL_JELLYFISH_SPAWN_EGG.get());
        output.accept(AXOBLOOP_SPAWN_EGG.get());
        output.accept(GHOSTFISH_SPAWN_EGG.get());
        output.accept(ABYSSAL_ANGLER_SPAWN_EGG.get());
        output.accept(AXOLEVIATHAN_SPAWN_EGG.get());
        output.accept(AXOCTHULU_SPAWN_EGG.get());
        output.accept(AXOKRAKEN_SPAWN_EGG.get());
        output.accept(CLUCKLES_SPAWN_EGG.get());
        output.accept(WAIFU_AXOLUTHU_SPAWN_EGG.get());
        output.accept(TAMEABLE_WRATH_SPAWN_EGG.get());
        output.accept(BOSS_WRATH_SPAWN_EGG.get());
    }
}
