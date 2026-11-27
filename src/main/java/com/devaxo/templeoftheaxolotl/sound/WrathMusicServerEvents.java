package com.devaxo.templeoftheaxolotl.sound;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.entity.BossWrathEntity;
import com.devaxo.templeoftheaxolotl.network.WrathMusicStatePayload;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server authoritative Wrath encounter detection, per player for multiplayer. */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID)
public final class WrathMusicServerEvents {
    private static final double AUDIBLE_RADIUS = 96D;
    private static final Map<UUID, Boolean> PREVIOUS = new HashMap<>();
    private WrathMusicServerEvents() { }

    @SubscribeEvent public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % 10 != 0) return;
        boolean active = !player.isSpectator() && player.isAlive()
            && !player.serverLevel().getEntitiesOfClass(BossWrathEntity.class,
                  player.getBoundingBox().inflate(AUDIBLE_RADIUS),
                  BossWrathEntity::isRageMusicEncounterActive).isEmpty();
        Boolean before = PREVIOUS.put(player.getUUID(), active);
        // Immediate state changes + heartbeat, so dropped updates never stick.
        if (before == null || before != active || player.tickCount % 40 == 0) {
            PacketDistributor.sendToPlayer(player, new WrathMusicStatePayload(active));
        }
    }

    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) PREVIOUS.remove(p.getUUID());
    }
}
