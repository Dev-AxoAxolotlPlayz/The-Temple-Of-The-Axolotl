package com.devaxo.templeoftheaxolotl.cosmic;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Server-authoritative ~50% terrestrial gravity; no attribute overrides or per-chunk tasks. */
public final class CosmicGravity {
    @SubscribeEvent public void tick(EntityTickEvent.Post e) {
        var entity=e.getEntity();
        if(!(entity.level() instanceof ServerLevel level) || !level.dimension().equals(CosmicRealmEvents.REALM)
                || entity.isNoGravity() || entity.onGround() || entity.isInWaterOrBubble() || entity.isInLava()
                || entity.isPassenger() || (entity instanceof LivingEntity living && living.isFallFlying()))return;
        if (entity instanceof Player player && player.getAbilities().flying)return;
        if(!(entity instanceof LivingEntity || entity instanceof ItemEntity || entity instanceof FallingBlockEntity))return;
        var delta=entity.getDeltaMovement();
        // Vanilla gravity for these entities is approximately 0.08/tick.
        // Restore half after the normal gravity step, preserving horizontal motion.
        entity.setDeltaMovement(delta.x,Math.min(.55,delta.y+.04),delta.z);
    }
}
