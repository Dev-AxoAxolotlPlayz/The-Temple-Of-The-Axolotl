package com.devaxo.templeoftheaxolotl.guide;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.cosmic.CosmicRealmEvents;
import com.devaxo.templeoftheaxolotl.grave.LimboRecovery;
import com.devaxo.templeoftheaxolotl.underworld.*;
import net.minecraft.commands.*;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Dev-only, deferred dimension resets. Player data and external deterministic caches are never deleted. */
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class DeveloperDimensionReset {
 private enum Target {
  UNDERWORLD("underworld","Underworld",LimboRecovery.DIMENSION), COSMIC("cosmic","Realm of the Cosmic",CosmicRealmEvents.REALM);
  final String id,name; final ResourceKey<Level> dimension;
  Target(String id,String name,ResourceKey<Level> dimension){this.id=id;this.name=name;this.dimension=dimension;}
 }
 private static Path root(MinecraftServer s){return s.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();}
 private static Path marker(MinecraftServer s,Target t){return root(s).resolve("tota_"+t.id+"_wipe.pending");}
 private static Path epoch(MinecraftServer s,Target t){return root(s).resolve("tota_"+t.id+"_reset_epoch.txt");}
 private static final Map<MinecraftServer,EnumSet<Target>> pending=new WeakHashMap<>();
 private static EnumSet<Target> pending(MinecraftServer s){return pending.computeIfAbsent(s,k->{var set=EnumSet.noneOf(Target.class);for(var t:Target.values())if(Files.isRegularFile(marker(k,t)))set.add(t);return set;});}
 public static boolean underworldPending(MinecraftServer s){return pending(s).contains(Target.UNDERWORLD);}
 public static boolean cosmicPending(MinecraftServer s){return pending(s).contains(Target.COSMIC);}
 private static BlockPos safeLanding(ServerLevel world){var spawn=world.getSharedSpawnPos();for(int radius=0;radius<=16;radius++)for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++){if(Math.max(Math.abs(x),Math.abs(z))!=radius)continue;var feet=world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,spawn.offset(x,0,z));var floor=feet.below();if(feet.getY()<=world.getMinBuildHeight()+1||feet.getY()>=world.getMaxBuildHeight()-2)continue;if(!world.getBlockState(floor).isFaceSturdy(world,floor,Direction.UP)||!world.getBlockState(feet).getCollisionShape(world,feet).isEmpty()||!world.getBlockState(feet.above()).getCollisionShape(world,feet.above()).isEmpty()||!world.getFluidState(feet).isEmpty()||!world.getFluidState(feet.above()).isEmpty())continue;return feet;}return null;}
 private static boolean evacuate(ServerPlayer p,BlockPos feet){if(feet==null)return false;p.stopRiding();return p.teleportTo(p.server.overworld(),feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),p.getYRot(),p.getXRot());}
 public static int cosmic(CommandSourceStack s){return request(s,Target.COSMIC);}
 public static int underworld(CommandSourceStack s){return request(s,Target.UNDERWORLD);}
 @SubscribeEvent public static void commands(RegisterCommandsEvent e){DevCommands.register(e,Commands.literal("underworld").then(Commands.literal("reset").executes(c->underworld(c.getSource())).then(Commands.literal("confirm").executes(c->underworld(c.getSource())))));}
 private static int request(CommandSourceStack source,Target t){if(!source.hasPermission(2))return 0;var server=source.getServer();var level=server.getLevel(t.dimension);if(level==null){source.sendFailure(Component.literal(t.name+" is unavailable."));return 0;}if(pending(server).contains(t)){source.sendFailure(Component.literal(t.name+" reset already queued. Close the world/server and restart."));return 0;}
  var landing=safeLanding(server.overworld());if(landing==null){source.sendFailure(Component.literal("Reset cancelled: no safe Overworld landing."));return 0;}
  // Refuse live deceased sessions rather than risk interrupting an inventory or recovery transaction.
  if(t==Target.UNDERWORLD&&server.getPlayerList().getPlayers().stream().anyMatch(LimboRecovery::active)){source.sendFailure(Component.literal("Underworld reset cancelled: a deceased soul is online. Complete recovery or log out before resetting."));return 0;}
  for(var p:List.copyOf(level.players())){if(t==Target.UNDERWORLD){UnderworldJourney.cancel(p);UnderworldTrials.get(level).releasePlayer(p);}if(!evacuate(p,landing)){source.sendFailure(Component.literal("Reset cancelled: player evacuation failed."));return 0;}}
  if(!level.players().isEmpty()){source.sendFailure(Component.literal("Reset cancelled: players remain inside."));return 0;}
  try{Files.writeString(marker(server,t),t.name+" only\n",StandardOpenOption.CREATE,StandardOpenOption.TRUNCATE_EXISTING);pending(server).add(t);}catch(IOException ex){source.sendFailure(Component.literal("Could not queue reset: "+ex.getMessage()));return 0;}
  source.sendSuccess(()->Component.literal(t.name+" reset queued. Close the world / stop the server, then restart. All builds, entities and dimension-local data in that dimension will be erased. Other dimensions and player data remain."),true);return 1;
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void login(PlayerEvent.PlayerLoggedInEvent e){if(!(e.getEntity() instanceof ServerPlayer p))return;for(var t:Target.values()){String tag="tota_dev_reset_epoch_"+t.id;String current="";try{if(Files.isRegularFile(epoch(p.server,t)))current=Files.readString(epoch(p.server,t));}catch(IOException ex){TempleOfTheAxolotl.LOGGER.error("Could not read reset epoch",ex);continue;}boolean inside=p.level().dimension().equals(t.dimension);if(inside&&(pending(p.server).contains(t)||!current.equals(p.getPersistentData().getString(tag)))){if(!evacuate(p,safeLanding(p.server.overworld())))continue;}p.getPersistentData().putString(tag,current);}}
 @SubscribeEvent public static void guard(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||p.tickCount%20!=0)return;for(var t:pending(p.server))if(p.level().dimension().equals(t.dimension))evacuate(p,safeLanding(p.server.overworld()));}
 @SubscribeEvent public static void stopped(ServerStoppedEvent e){var server=e.getServer();var root=root(server);for(var t:Target.values()){var request=marker(server,t);if(!Files.isRegularFile(request))continue;var target=root.resolve("dimensions").resolve(TempleOfTheAxolotl.MODID).resolve(t.dimension.location().getPath()).normalize();try{if(!target.startsWith(root)||target.equals(root))throw new IOException("Unsafe reset path");for(Path q=target;!q.equals(root);q=q.getParent())if(Files.isSymbolicLink(q))throw new IOException("Refusing symbolic link: "+q);if(Files.exists(target))try(var walk=Files.walk(target)){for(var part:walk.sorted(Comparator.reverseOrder()).toList())Files.delete(part);}Files.writeString(epoch(server,t),UUID.randomUUID().toString(),StandardOpenOption.CREATE,StandardOpenOption.TRUNCATE_EXISTING);Files.delete(request);TempleOfTheAxolotl.LOGGER.warn("Developer dimension reset complete: {}",target);}catch(IOException ex){TempleOfTheAxolotl.LOGGER.error("Reset failed; marker retained: "+target,ex);}}pending.remove(server);UnderworldTerrain.clearRuntimeQueues();}
 private DeveloperDimensionReset(){}
}
