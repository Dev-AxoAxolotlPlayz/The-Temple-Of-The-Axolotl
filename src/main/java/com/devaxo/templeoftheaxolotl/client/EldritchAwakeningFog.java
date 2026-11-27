package com.devaxo.templeoftheaxolotl.client;

import com.devaxo.templeoftheaxolotl.entity.AxoCthuluEntity;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Dimension-specific crimson world fog. No screen-space overlay or physics changes. */
@EventBusSubscriber(modid = "temple_of_the_axolotl", value = Dist.CLIENT)
public final class EldritchAwakeningFog {
    private static float crimson;
    private static long lastTick = Long.MIN_VALUE;
    private EldritchAwakeningFog() { }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void color(ViewportEvent.ComputeFogColor event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null
                || !mc.level.dimension().location().getPath().equals("eldritch_waters")) {
            crimson = 0f;
            lastTick = Long.MIN_VALUE;
            return;
        }
        boolean awakened = !mc.level.getEntitiesOfClass(AxoCthuluEntity.class,
                mc.player.getBoundingBox().inflate(512),
                boss -> boss.isAlive() && boss.getEncounterStage() >= 4).isEmpty();
        long tick = mc.level.getGameTime();
        if (tick != lastTick) {
            lastTick = tick;
            // Gentle fade-in during Awakening; retain the red atmosphere for Phase V.
            if (awakened) crimson = Math.min(1f, crimson + 0.015f);
            else crimson = Math.max(0f, crimson - 0.035f);
        }
        if (crimson < 0.001f) return;
        event.setRed(event.getRed() * (1f - crimson) + 0.42f * crimson);
        event.setGreen(event.getGreen() * (1f - crimson) + 0.025f * crimson);
        event.setBlue(event.getBlue() * (1f - crimson) + 0.055f * crimson);
    }
}
