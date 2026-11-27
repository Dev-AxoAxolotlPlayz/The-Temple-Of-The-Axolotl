package com.devaxo.templeoftheaxolotl.promise;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Promise lives in a HUD module slot: it is not a held/equipped attribute item. */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID)
public final class PromiseOverdriveAttackSpeed {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(
            TempleOfTheAxolotl.MODID, "promise_overdrive_attack_speed");
    private PromiseOverdriveAttackSpeed() {}

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var attribute = player.getAttribute(Attributes.ATTACK_SPEED);
        if (attribute == null) return;
        int desired = PromiseState.installed(player) ? PromiseUpgrade.overdrive(player) : 0;
        var old = attribute.getModifier(ID);
        if (old != null && old.amount() != desired) {
            attribute.removeModifier(ID);
            old = null;
        }
        if (old == null && desired > 0)
            attribute.addTransientModifier(new AttributeModifier(ID, desired,
                    AttributeModifier.Operation.ADD_VALUE));
    }
}
