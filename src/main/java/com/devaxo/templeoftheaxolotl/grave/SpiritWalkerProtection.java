package com.devaxo.templeoftheaxolotl.grave;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import com.devaxo.templeoftheaxolotl.effect.ModEffects;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class SpiritWalkerProtection {
 public static boolean active(LivingEntity e){return e instanceof ServerPlayer p&&p.hasEffect(ModEffects.SPIRIT_WALKER)&&!LimboRecovery.active(p);}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void target(LivingChangeTargetEvent e){if(active(e.getNewAboutToBeSetTarget()))e.setNewAboutToBeSetTarget(null);}
 @SubscribeEvent public static void tick(EntityTickEvent.Post e){if(e.getEntity() instanceof Mob m&&!m.level().isClientSide&&active(m.getTarget()))m.setTarget(null);if(e.getEntity() instanceof ServerPlayer p&&active(p))p.fallDistance=0;}
 @SubscribeEvent public static void fall(LivingFallEvent e){if(active(e.getEntity())){e.setCanceled(true);e.getEntity().fallDistance=0;}}
}
