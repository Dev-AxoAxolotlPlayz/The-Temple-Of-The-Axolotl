package com.devaxo.templeoftheaxolotl.event;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.entity.AtlanteanMerolotlEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** Per-aggressor collective retaliation with no permanent village-gossip penalties. */
@EventBusSubscriber(modid=TempleOfTheAxolotl.MODID)
public final class AtlanteanVillageDefense {
    private AtlanteanVillageDefense(){}
    @SubscribeEvent public static void onHurt(LivingDamageEvent.Post event){
        if(!(event.getEntity() instanceof AtlanteanMerolotlEntity victim)
                || !(event.getSource().getEntity() instanceof Player player)
                || victim.level().isClientSide() || event.getNewDamage()<=0)return;
        for(AtlanteanMerolotlEntity neighbor:victim.level().getEntitiesOfClass(
                AtlanteanMerolotlEntity.class,victim.getBoundingBox().inflate(32.0)))
            neighbor.raiseAlarm(player);
    }
}
