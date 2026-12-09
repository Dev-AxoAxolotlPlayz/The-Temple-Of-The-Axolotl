package com.devaxo.templeoftheaxolotl.underworld;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import com.devaxo.templeoftheaxolotl.grave.LimboRecovery;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class TrialSiteProtection {
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void protectBreak(BlockEvent.BreakEvent e){if(e.getLevel() instanceof ServerLevel l&&LimboRecovery.isLimbo(l)&&UnderworldGeography.trialArea(e.getPos().getX(),e.getPos().getZ()))e.setCanceled(true);}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void protectPlace(BlockEvent.EntityPlaceEvent e){if(e.getLevel() instanceof ServerLevel l&&LimboRecovery.isLimbo(l)&&UnderworldGeography.trialArea(e.getPos().getX(),e.getPos().getZ()))e.setCanceled(true);}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void protectClick(PlayerInteractEvent.RightClickBlock e){if(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p&&LimboRecovery.isLimbo(p.level())&&UnderworldGeography.trialArea(e.getPos().getX(),e.getPos().getZ())&&(!LimboRecovery.journeyActive(p)||LimboRecovery.stage(p)>=3||e.getPos().distSqr(UnderworldGeography.trial(LimboRecovery.stage(p)))>24*24||!UnderworldTrials.get(p.serverLevel()).owns(p,LimboRecovery.stage(p)))){e.setCanceled(true);e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);}}
}
