package com.devaxo.templeoftheaxolotl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static net.minecraft.commands.Commands.literal;

/** Local, persistent Starry Seas preference; no custom water geometry or boat physics. */
@EventBusSubscriber(modid = "temple_of_the_axolotl", value = Dist.CLIENT)
public final class CelestialWaterMode {
    private static final Path CONFIG = Path.of("config", "tota-water.properties");
    public static final String PACK_ID = "mod/temple_of_the_axolotl:resourcepacks/starry_seas";
    private static boolean initialSync;
    private CelestialWaterMode() {}

    // The selected built-in resource pack is the authoritative accessibility state.
    // Legacy properties are read only once so old installations retain their choice.
    private static Properties legacy() {
        Properties p = new Properties();
        try (var in = Files.newInputStream(CONFIG)) { p.load(in); }
        catch (IOException ignored) {}
        return p;
    }
    public static boolean enabled() {
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.getResourcePackRepository() != null
                && mc.getResourcePackRepository().getSelectedIds().contains(PACK_ID);
    }
    private static void markMigrated(boolean value) {
        Properties p = legacy();
        p.setProperty("celestialWater", Boolean.toString(value));
        p.setProperty("nativePackMigrated", "true");
        try {
            Files.createDirectories(CONFIG.getParent());
            try (var out = Files.newOutputStream(CONFIG)) { p.store(out, "TOTA Starry Seas migration"); }
        } catch (IOException ex) {
            com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl.LOGGER.warn("Could not save Starry Seas migration", ex);
        }
    }
    @SubscribeEvent
    public static void initialPackSelection(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        if (initialSync) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.getOverlay() != null || mc.options == null || mc.getResourcePackRepository() == null) return;
        var repo = mc.getResourcePackRepository();
        if (!repo.isAvailable(PACK_ID)) return;
        initialSync = true;
        Properties old = legacy();
        if (!Boolean.parseBoolean(old.getProperty("nativePackMigrated", "false"))) {
            // Honor any already-selected pack and explicit old preference. New clients default on.
            set(enabled() || Boolean.parseBoolean(old.getProperty("celestialWater", "true")));
        }
    }
    public static boolean set(boolean value) {
        Minecraft mc = Minecraft.getInstance();
        var repo = mc.getResourcePackRepository();
        if (repo == null || !repo.isAvailable(PACK_ID)) {
            say("Starry Seas resource pack unavailable; check the installation.");
            return false;
        }
        if (enabled() == value) { markMigrated(value); return true; }
        // Preserve all other selected packs and persist through Minecraft's options.
        var selected = new java.util.ArrayList<>(repo.getSelectedIds());
        selected.remove(PACK_ID);
        if (value) selected.add(PACK_ID);
        repo.setSelected(selected);
        var saved = new java.util.ArrayList<>(mc.options.resourcePacks);
        saved.remove(PACK_ID);
        if (value) saved.add(PACK_ID);
        mc.options.resourcePacks = saved;
        mc.options.save();
        markMigrated(value);
        mc.reloadResourcePacks();
        return true;
    }

    @SubscribeEvent
    public static void commands(RegisterClientCommandsEvent event) {
        var access=literal("accessibility");
        access.then(literal("celestialwaters")
            .then(literal("enable").executes(ctx->{if(!set(true))return 0;say("Starry Seas enabled; reloading textures");return 1;}))
            .then(literal("disable").executes(ctx->{if(!set(false))return 0;say("Vanilla water restored; reloading textures");return 1;}))
            .then(literal("status").executes(ctx->{say("Celestial water: "+enabled());return 1;}))
            .then(net.minecraft.commands.Commands.argument("enabled",com.mojang.brigadier.arguments.BoolArgumentType.bool()).executes(ctx->{return set(com.mojang.brigadier.arguments.BoolArgumentType.getBool(ctx,"enabled"))?1:0;})));
        access.then(literal("celestialskies")
            .then(literal("enable").executes(ctx->{CelestialAuroraMode.set(true);say("Auroras enabled");return 1;}))
            .then(literal("disable").executes(ctx->{CelestialAuroraMode.set(false);say("Auroras disabled");return 1;}))
            .then(literal("status").executes(ctx->{say("Auroras: "+CelestialAuroraMode.enabled());return 1;}))
            .then(net.minecraft.commands.Commands.argument("enabled",com.mojang.brigadier.arguments.BoolArgumentType.bool()).executes(ctx->{CelestialAuroraMode.set(com.mojang.brigadier.arguments.BoolArgumentType.getBool(ctx,"enabled"));return 1;})));
        access.then(literal("firstPersonModel").then(net.minecraft.commands.Commands.argument("enabled",com.mojang.brigadier.arguments.BoolArgumentType.bool()).executes(ctx->{FirstPersonModelMode.set(com.mojang.brigadier.arguments.BoolArgumentType.getBool(ctx,"enabled"));return 1;})));
        event.getDispatcher().register(literal("tota").then(access));
    }
    private static void say(String message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.displayClientMessage(Component.literal("[TOTA] " + message), false);
    }
}
