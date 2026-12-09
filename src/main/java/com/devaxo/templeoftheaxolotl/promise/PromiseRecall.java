package com.devaxo.templeoftheaxolotl.promise;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import com.devaxo.templeoftheaxolotl.network.*;
import com.devaxo.templeoftheaxolotl.loot.WorldLoot;
import com.devaxo.templeoftheaxolotl.grave.LimboRecovery;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class PromiseRecall {
 private static final String UNTIL="tota_recall_until";
 private record Cut(ServerLevel level,Vec3 pos,BlockPos home,long start,int od,boolean gravity,float yaw,float pitch){}
 private static final Map<UUID,Cut> CUTS=new ConcurrentHashMap<>();
 public static boolean active(ServerPlayer p){return CUTS.containsKey(p.getUUID());}
 public static int remaining(ServerPlayer p){return (int)Math.max(0,Math.min(Integer.MAX_VALUE,p.getPersistentData().getLong(UNTIL)-p.server.overworld().getGameTime()));}
 public static boolean eligible(ServerPlayer p){return PromiseState.installed(p)&&PromiseUpgrade.overdrive(p)>0;}
 public static boolean ready(ServerPlayer p){return eligible(p)&&!active(p)&&remaining(p)==0&&!WorldLoot.temple(p)&&!LimboRecovery.active(p)&&p.isAlive()&&!p.isSpectator()&&!p.isPassenger();}
 private static BlockPos safe(ServerLevel l,BlockPos a){if(a==null)return null;for(int r=0;r<=8;r++)for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++)for(int y=-2;y<=3;y++){var q=a.offset(x,y,z);var floor=l.getBlockState(q.below());if(l.getWorldBorder().isWithinBounds(q)&&floor.isFaceSturdy(l,q.below(),Direction.UP)&&!floor.is(Blocks.MAGMA_BLOCK)&&!floor.is(Blocks.CAMPFIRE)&&!floor.is(Blocks.SOUL_CAMPFIRE)&&!floor.is(Blocks.CACTUS)&&l.getBlockState(q).isAir()&&l.getBlockState(q.above()).isAir())return q;}return null;}
 public static void start(ServerPlayer p){if(!ready(p))return;var l=p.server.overworld();var a=Level.OVERWORLD.equals(p.getRespawnDimension())?p.getRespawnPosition():null;var home=safe(l,a);if(home==null)home=safe(l,l.getSharedSpawnPos());if(home==null){p.sendSystemMessage(net.minecraft.network.chat.Component.literal("No safe home destination."));return;}PromiseLocomotion.releaseHover(p);p.closeContainer();p.stopUsingItem();p.setSprinting(false);p.setDeltaMovement(Vec3.ZERO);CUTS.put(p.getUUID(),new Cut(p.serverLevel(),p.position(),home,p.server.overworld().getGameTime(),PromiseUpgrade.overdrive(p),p.isNoGravity(),p.getYRot(),p.getXRot()));p.getPersistentData().putBoolean("tota_recall_prior_gravity",p.isNoGravity());p.setNoGravity(true);sync(p,0);}
 private static void sync(ServerPlayer p,int elapsed){PacketDistributor.sendToPlayer(p,new RecallStatePayload(eligible(p),ready(p),remaining(p),elapsed));}
 private static void end(ServerPlayer p,Cut c){CUTS.remove(p.getUUID());p.setNoGravity(c.gravity());p.getPersistentData().remove("tota_recall_prior_gravity");p.setDeltaMovement(Vec3.ZERO);sync(p,-1);}
 private static final DustParticleOptions CYAN=new DustParticleOptions(new org.joml.Vector3f(.1f,.9f,1f),.75f);
 private static void dot(ServerLevel l,Vec3 o,double x,double z){l.sendParticles(CYAN,o.x+x,o.y,o.z+z,1,0,0,0,0);}
 private static void line(ServerLevel l,Vec3 o,double a,double b,double c,double d){for(int i=0;i<=8;i++)dot(l,o,a+(c-a)*i/8,b+(d-b)*i/8);}
 private static void sigil(ServerPlayer p,Cut c){var l=c.level();var o=c.pos().add(0,.04,0);for(int i=0;i<48;i++){double a=i*Math.PI/24;dot(l,o,1.45*Math.cos(a),1.45*Math.sin(a));}line(l,o,-.65,-.4,.65,-.4);line(l,o,-.65,.4,.65,.4);for(int s:new int[]{-1,1}){line(l,o,s*.65,-.4,s*.65,.4);for(int n=-1;n<=1;n++)line(l,o,s*.65,n*.25,s*1.04,n*.38);dot(l,o,s*.28,-.12);}line(l,o,-.15,.18,.15,.18);}
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p))return;var c=CUTS.get(p.getUUID());if(c==null){if(p.tickCount%20==0)sync(p,-1);return;}if(p.level()!=c.level()||!eligible(p)||!p.isAlive()){end(p,c);return;}int t=(int)(p.server.overworld().getGameTime()-c.start());p.setPos(c.pos().x,c.pos().y,c.pos().z);p.setDeltaMovement(Vec3.ZERO);p.setYRot(c.yaw());p.setXRot(c.pitch());p.fallDistance=0;p.setNoGravity(true);if(t>=80){var l=p.server.overworld();var q=safe(l,c.home());if(q!=null&&p.teleportTo(l,q.getX()+.5,q.getY(),q.getZ()+.5,Set.of(),c.yaw(),c.pitch())){c.level().sendParticles(ParticleTypes.POOF,c.pos().x,c.pos().y+1,c.pos().z,35,.4,.6,.4,.05);p.getPersistentData().putLong(UNTIL,p.server.overworld().getGameTime()+1200L*(5-c.od()));}end(p,c);return;}if(t>=54&&t%2==0)sigil(p,c);var packet=new PromiseSyncPayload(p.getUUID(),new PromiseSnapshot(true,false,false,false,PromiseUpgrade.level(p)+2*c.od(),List.of(),t));for(var viewer:p.serverLevel().players())if(viewer.distanceToSqr(p)<16384)PacketDistributor.sendToPlayer(viewer,packet);if(t%2==0)sync(p,t);}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void damage(LivingIncomingDamageEvent e){if(e.getEntity() instanceof ServerPlayer p&&active(p))e.setCanceled(true);}
 @SubscribeEvent public static void knock(LivingKnockBackEvent e){if(e.getEntity() instanceof ServerPlayer p&&active(p))e.setCanceled(true);}
 @SubscribeEvent public static void attack(AttackEntityEvent e){if(e.getEntity() instanceof ServerPlayer p&&active(p))e.setCanceled(true);}
 @SubscribeEvent public static void use(PlayerInteractEvent.RightClickItem e){if(e.getEntity() instanceof ServerPlayer p&&active(p))e.setCanceled(true);}
 @SubscribeEvent public static void block(PlayerInteractEvent.RightClickBlock e){if(e.getEntity() instanceof ServerPlayer p&&active(p))e.setCanceled(true);}
 @SubscribeEvent public static void left(PlayerInteractEvent.LeftClickBlock e){if(e.getEntity() instanceof ServerPlayer p&&active(p))e.setCanceled(true);}
 @SubscribeEvent public static void entity(PlayerInteractEvent.EntityInteract e){if(e.getEntity() instanceof ServerPlayer p&&active(p))e.setCanceled(true);}
 @SubscribeEvent public static void entitySpecific(PlayerInteractEvent.EntityInteractSpecific e){if(e.getEntity() instanceof ServerPlayer p&&active(p))e.setCanceled(true);}
 @SubscribeEvent public static void toss(ItemTossEvent e){if(e.getPlayer() instanceof ServerPlayer p&&active(p)){e.setCanceled(true);p.getInventory().add(e.getEntity().getItem());}}
 @SubscribeEvent public static void open(PlayerContainerEvent.Open e){if(e.getEntity() instanceof ServerPlayer p&&active(p))p.closeContainer();}
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p&&p.getPersistentData().contains("tota_recall_prior_gravity")){p.setNoGravity(p.getPersistentData().getBoolean("tota_recall_prior_gravity"));p.getPersistentData().remove("tota_recall_prior_gravity");}}
 @SubscribeEvent public static void clone(PlayerEvent.Clone e){if(e.getOriginal().getPersistentData().contains(UNTIL))e.getEntity().getPersistentData().putLong(UNTIL,e.getOriginal().getPersistentData().getLong(UNTIL));}
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p){var c=CUTS.remove(p.getUUID());if(c!=null){p.setNoGravity(c.gravity());p.getPersistentData().remove("tota_recall_prior_gravity");}}}
}
