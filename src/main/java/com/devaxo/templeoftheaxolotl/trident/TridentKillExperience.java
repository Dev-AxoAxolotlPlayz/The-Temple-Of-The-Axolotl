package com.devaxo.templeoftheaxolotl.trident;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.item.AxoliteTridentMode;
import com.devaxo.templeoftheaxolotl.mixin.AxoliteArrowStackAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

/** Redirect only XP awarded by our player's thrown trident kills; unrelated orbs are untouched. */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID)
public final class TridentKillExperience {
    private TridentKillExperience() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTridentKillExperience(LivingExperienceDropEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel)) return;
        var damage = event.getEntity().getLastDamageSource();
        if (damage == null || !(damage.getDirectEntity() instanceof ThrownTrident trident)) return;
        if (!PersistentTridents.marked(trident)
                || !(trident.getOwner() instanceof ServerPlayer shooter)
                || !AxoliteTridentMode.isAxoliteFamily(((AxoliteArrowStackAccessor) trident).tota$pickupStack())) return;
        int amount = event.getDroppedExperience();
        if (amount <= 0) return;
        event.setDroppedExperience(0); // no physical orbs => cannot be collected a second time
        shooter.giveExperiencePoints(amount);
    }
}
