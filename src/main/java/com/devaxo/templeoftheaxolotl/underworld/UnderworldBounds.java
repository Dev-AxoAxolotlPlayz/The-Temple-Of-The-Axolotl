package com.devaxo.templeoftheaxolotl.underworld;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.protocol.game.ClientboundInitializeBorderPacket;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import com.devaxo.templeoftheaxolotl.grave.LimboRecovery;
import static com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.*;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class UnderworldBounds {
 private static final Set<Long> riverTickets=java.util.concurrent.ConcurrentHashMap.newKeySet();
 private static final Set<UUID> sentBorder=new HashSet<>();
 private static ServerLevel owner;
 public static void discovered(ServerLevel l,ChunkPos cp){
  if(!chunkInside(cp.x,cp.z)||l.getForcedChunks().contains(cp.toLong()))return;
  for(int z=cp.getMinBlockZ();z<=cp.getMaxBlockZ();z++)for(int x=cp.getMinBlockX();x<=cp.getMaxBlockX();x++)if(inside(x,z)&&river(x,z)){riverTickets.add(cp.toLong());return;}
 }
 public static boolean prepare(ServerLevel l,double x,double z){
  if(!inside(x,z))return false;
  var p=BlockPos.containing(x,WATER,z);var cp=new ChunkPos(p);
  // Request the water corridor in front of the ferry before moving; no logical teleport over unloaded terrain.
  discovered(l,cp);if(!l.getChunkSource().hasChunk(cp.x,cp.z))return false;
  UnderworldTerrain.ensure(l,p);UnderworldTerrain.prepareCorridor(l,p);return true;
 }
 @SubscribeEvent public static void tick(ServerTickEvent.Post e){
  var l=e.getServer().getLevel(LimboRecovery.DIMENSION);if(l==null||com.devaxo.templeoftheaxolotl.guide.DeveloperDimensionReset.underworldPending(e.getServer()))return;
  if(owner!=l){owner=l;sentBorder.clear();}
  var b=l.getWorldBorder();if(b.getCenterX()!=0||b.getCenterZ()!=1250||b.getSize()!=2500){b.setCenter(0,1250);b.setSize(2500);}
  int budget=4;for(long id:List.copyOf(riverTickets)){if(budget<=0)break;riverTickets.remove(id);var cp=new ChunkPos(id);if(!chunkInside(cp.x,cp.z))continue;if(!l.getForcedChunks().contains(id)){l.setChunkForced(cp.x,cp.z,true);budget--;}}
 }
 @SubscribeEvent public static void player(PlayerTickEvent.Post e){if(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p){boolean in=LimboRecovery.isLimbo(p.level());if(in?sentBorder.add(p.getUUID()):sentBorder.remove(p.getUUID()))p.connection.send(new ClientboundInitializeBorderPacket(p.level().getWorldBorder()));}}
 @SubscribeEvent public static void join(EntityJoinLevelEvent e){if(e.getLevel() instanceof ServerLevel l&&LimboRecovery.isLimbo(l)&&!(e.getEntity() instanceof Player)&&!inside(e.getEntity().getX(),e.getEntity().getZ()))e.setCanceled(true);}
 @SubscribeEvent public static void entity(EntityTickEvent.Pre e){if(e.getEntity().level() instanceof ServerLevel l&&LimboRecovery.isLimbo(l)&&!(e.getEntity() instanceof Player)&&!inside(e.getEntity().getX(),e.getEntity().getZ()))e.setCanceled(true);}
 private UnderworldBounds(){}
}
