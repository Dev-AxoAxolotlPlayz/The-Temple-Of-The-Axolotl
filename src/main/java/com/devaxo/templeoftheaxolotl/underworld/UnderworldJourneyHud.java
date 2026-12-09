package com.devaxo.templeoftheaxolotl.underworld;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.BossEvent;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import com.devaxo.templeoftheaxolotl.grave.LimboRecovery;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class UnderworldJourneyHud {
 private static final Map<UUID,ServerBossEvent> BARS=new HashMap<>();
 private static void clear(ServerPlayer p){var bar=BARS.remove(p.getUUID());if(bar!=null)bar.removeAllPlayers();}
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
 @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p){clear(p);if(!LimboRecovery.isLimbo(p.level()))p.displayClientMessage(Component.empty(),true);}}
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p))return;if(p.tickCount%10!=0)return;if(p.tickCount%20==0)RevivalPilgrimage.refreshNames(p);if(!p.isAlive()||!LimboRecovery.isLimbo(p.level())){clear(p);return;}
 var target=UnderworldJourney.trackingPosition(p);p.displayClientMessage(Component.literal(UnderworldJourney.trackingLabel(p)+": "+Math.round(p.position().distanceTo(target))+" blocks"),true);
 if(!LimboRecovery.journeyActive(p)){clear(p);return;}var session=LimboRecovery.session(p);int stage=LimboRecovery.stage(p);String title=stage<3?UnderworldTrials.status(session,stage):LimboRecovery.authorized(p)?"Trials complete — Elysium":"Trials complete — Return to Charon";if(LimboRecovery.active(p))title+=" | Lost soul fragments: "+session.getList("fragments",net.minecraft.nbt.Tag.TAG_COMPOUND).size();
 var bar=BARS.computeIfAbsent(p.getUUID(),id->{var b=new ServerBossEvent(Component.empty(),BossEvent.BossBarColor.YELLOW,BossEvent.BossBarOverlay.NOTCHED_6);b.addPlayer(p);return b;});bar.setName(Component.literal(title));bar.setProgress((3-stage)/3f);if(!LimboRecovery.active(p))LimboRecovery.locator(p,session);
 }
}
