package com.devaxo.templeoftheaxolotl.abyss;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

/** Protect the lower Ethereal Abyss from naturally spawned surface animals. */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID)
public final class EtherealAbyssSurfaceWildlifeSpawns {
    private EtherealAbyssSurfaceWildlifeSpawns() {}

    @SubscribeEvent
    public static void check(MobSpawnEvent.PositionCheck event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL
                || !event.getEntity().level().dimension().equals(AbyssTrialEvents.ABYSS)
                || event.getY() >= 111.0) return;
        EntityType<?> type = event.getEntity().getType();
        if (type == EntityType.TROPICAL_FISH || type == EntityType.DOLPHIN) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }
}
