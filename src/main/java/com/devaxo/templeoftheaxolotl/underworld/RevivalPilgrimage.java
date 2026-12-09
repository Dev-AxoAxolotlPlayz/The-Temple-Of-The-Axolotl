package com.devaxo.templeoftheaxolotl.underworld;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import com.devaxo.templeoftheaxolotl.grave.LimboRecovery;
import static com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.*;
public final class RevivalPilgrimage {
 public static final String SESSION="tota_revival_session",CLAIMS="tota_revival_claims";
 public static boolean active(ServerPlayer p){return p.getPersistentData().contains(SESSION,Tag.TAG_COMPOUND);}
 public static boolean shrineOpen(ServerPlayer p){return LimboRecovery.isLimbo(p.level())&&p.getPersistentData().contains("tota_shrine_until")&&p.getPersistentData().getLong("tota_shrine_until")>=p.serverLevel().getGameTime()&&p.distanceToSqr(Vec3.atCenterOf(UnderworldJourney.revivalLectern(p.serverLevel())))<36;}
 public static void openShrine(ServerPlayer p){p.getPersistentData().putLong("tota_shrine_until",p.serverLevel().getGameTime()+1200);}
 public static void closeShrine(ServerPlayer p){p.getPersistentData().remove("tota_shrine_until");}
 private static CompoundTag claims(ServerPlayer p){return p.getPersistentData().getCompound(CLAIMS);}
 private static ItemStack coin(ServerPlayer p,UUID id,UUID nonce,boolean blessed){var s=new ItemStack(blessed?UnderworldBlocks.BLESSED_REVIVAL_COIN.get():UnderworldBlocks.REVIVAL_COIN.get());var t=new CompoundTag();t.putUUID("owner",p.getUUID());t.putUUID("companion",id);t.putUUID("nonce",nonce);s.set(DataComponents.CUSTOM_DATA,CustomData.of(t));nameCoin(p,s,id);return s;}
 private static void nameCoin(ServerPlayer p,ItemStack s,UUID id){String name=com.devaxo.templeoftheaxolotl.entity.AbyssalCompanionRegistry.dockingName(p,id);if(name.isBlank())return;var label=Component.translatable(s.getItem().getDescriptionId()).append(" — ").append(name);if(!label.equals(s.get(DataComponents.CUSTOM_NAME)))s.set(DataComponents.CUSTOM_NAME,label);}
 public static void refreshNames(ServerPlayer p){for(int i=0;i<p.getInventory().getContainerSize();i++){var s=p.getInventory().getItem(i);if(!s.is(UnderworldBlocks.REVIVAL_COIN.get())&&!s.is(UnderworldBlocks.BLESSED_REVIVAL_COIN.get()))continue;var t=s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();if(t.hasUUID("owner")&&p.getUUID().equals(t.getUUID("owner"))&&t.hasUUID("companion"))nameCoin(p,s,t.getUUID("companion"));}}
 private static boolean matches(ServerPlayer p,ItemStack s,UUID id,boolean blessed){if(!s.is(blessed?UnderworldBlocks.BLESSED_REVIVAL_COIN.get():UnderworldBlocks.REVIVAL_COIN.get()))return false;var n=claims(p).getCompound(id.toString());var t=s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();return n.getInt("phase")== (blessed?2:0)&&n.hasUUID("nonce")&&t.hasUUID("nonce")&&n.getUUID("nonce").equals(t.getUUID("nonce"))&&t.hasUUID("owner")&&p.getUUID().equals(t.getUUID("owner"))&&t.hasUUID("companion")&&id.equals(t.getUUID("companion"));}
 private static int find(ServerPlayer p,UUID id){for(int i=0;i<p.getInventory().getContainerSize();i++)if(matches(p,p.getInventory().getItem(i),id,true))return i;return -1;}
 public static String action(ServerPlayer p,UUID id){return shrineOpen(p)?find(p,id)>=0?"Revive":"Awaiting Revival":claims(p).contains(id.toString())?"Awaiting Revival":"Claim Coin";}
 public static void claim(ServerPlayer p,UUID id){if(shrineOpen(p)||claims(p).contains(id.toString()))return;var all=claims(p);var n=new CompoundTag();var nonce=UUID.randomUUID();n.putUUID("nonce",nonce);n.putInt("phase",0);if(!p.getInventory().add(coin(p,id,nonce,false))){p.sendSystemMessage(Component.literal("Make room for the Revival Coin."));return;}all.put(id.toString(),n);p.getPersistentData().put(CLAIMS,all);}
 public static boolean consume(ServerPlayer p,UUID id){if(!shrineOpen(p))return false;int i=find(p,id);if(i<0)return false;p.getInventory().getItem(i).shrink(1);var all=claims(p);all.remove(id.toString());p.getPersistentData().put(CLAIMS,all);return true;}
 // The legacy single UUID remains readable; new sessions persist an ordered list of companion IDs.
 private static LinkedHashSet<UUID> companions(CompoundTag q){var ids=new LinkedHashSet<UUID>();if(q.contains("companions",Tag.TAG_LIST)){var list=q.getList("companions",Tag.TAG_COMPOUND);for(int i=0;i<list.size();i++){var item=list.getCompound(i);if(item.hasUUID("id"))ids.add(item.getUUID("id"));}}else if(q.hasUUID("companion"))ids.add(q.getUUID("companion"));return ids;}
 private static void storeCompanions(CompoundTag q,Collection<UUID> ids){var list=new ListTag();for(UUID id:ids){var item=new CompoundTag();item.putUUID("id",id);list.add(item);}q.put("companions",list);q.remove("companion");}
 public static boolean begin(ServerPlayer p,int dock){
  var s=p.getMainHandItem();if(!s.is(UnderworldBlocks.REVIVAL_COIN.get()))return false;
  var t=s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
  if(LimboRecovery.active(p)||dock!=0||!t.hasUUID("companion")||!matches(p,s,t.getUUID("companion"),false)){p.sendSystemMessage(Component.literal("Charon: A valid Revival Coin and a journey from the Shores are required."));return true;}
  boolean continuing=active(p);var q=continuing?p.getPersistentData().getCompound(SESSION):new CompoundTag();var ids=companions(q);UUID id=t.getUUID("companion");
  if(continuing&&(q.getInt("stage")!=0||q.getInt("ferryRegion")!=0||q.contains("puzzle0")||q.getBoolean("paid")||q.getBoolean("crossed")||ids.isEmpty()||UnderworldJourney.riding(p))){p.sendSystemMessage(Component.literal("Charon: Offer all Revival Coins before departing for the first trial."));return true;}
  if(!ids.add(id)){p.sendSystemMessage(Component.literal("Charon: I already hold that companion's coin."));return true;}
  var all=claims(p);var n=all.getCompound(id.toString());n.putInt("phase",1);all.put(id.toString(),n);p.getPersistentData().put(CLAIMS,all);s.shrink(1);
  if(!continuing){q.putInt("stage",0);q.putInt("ferryRegion",0);UnderworldTrials.initialize(p,q);}
  storeCompanions(q,ids);
  if(ids.size()>1){q.putBoolean("bulkHell",true);for(int i=0;i<3;i++){q.remove("puzzle"+i);q.remove("forceHard"+i);q.putInt("forceDifficulty"+i,2);}}
  p.getPersistentData().put(SESSION,q);
  p.sendSystemMessage(Component.literal(ids.size()>1?"Charon: "+ids.size()+" companions. All three trials shall be Hell.":"Charon: Complete the three trials, then return to me. Offer any additional Revival Coins before departing."));
  return false;
 }
 public static void finish(ServerPlayer p){
  if(!active(p)||LimboRecovery.active(p))return;var q=p.getPersistentData().getCompound(SESSION);if(!q.getBoolean("crossed")||q.getInt("stage")<3)return;
  var ids=companions(q);if(ids.isEmpty())return;var all=claims(p);
  // Validate every remaining claim before taking the keys, then issue one coin at a time.
  for(UUID id:ids){var n=all.getCompound(id.toString());if(n.getInt("phase")!=1||!n.hasUUID("nonce"))return;}
  if(!LimboRecovery.pay(p))return;
  q=LimboRecovery.session(p);storeCompanions(q,ids);LimboRecovery.save(p,q);
  for(UUID id:new ArrayList<>(ids)){
   var n=all.getCompound(id.toString());var reward=coin(p,id,n.getUUID("nonce"),true);
   if(!p.getInventory().add(reward)){if(p.tickCount%100==0)p.sendSystemMessage(Component.literal("Charon: Make room for your Blessed Revival Coins."));return;}
   n.putInt("phase",2);all.put(id.toString(),n);p.getPersistentData().put(CLAIMS,all);ids.remove(id);storeCompanions(q,ids);LimboRecovery.save(p,q);
  }
  p.getPersistentData().remove(SESSION);net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,new com.devaxo.templeoftheaxolotl.grave.GraveLocatorPayload(LimboRecovery.DIMENSION.location().toString(),java.util.List.of()));p.sendSystemMessage(Component.literal("Charon: Your Blessed Revival Coins are ready."));
 }
 public static void tick(ServerPlayer p){if(!active(p)||!LimboRecovery.isLimbo(p.level())||LimboRecovery.active(p))return;var s=LimboRecovery.session(p);int i=LimboRecovery.stage(p);if(region(p.getX(),p.getZ())>s.getInt("ferryRegion")&&!UnderworldJourney.riding(p)){var d=dock(Math.min(4,s.getInt("ferryRegion")));p.teleportTo(p.serverLevel(),d.getX()+.5,d.getY(),d.getZ()+.5,Set.of(),p.getYRot(),p.getXRot());}if(i<3)UnderworldTrials.get(p.serverLevel()).timeout(p,s,i);if(p.tickCount%10==0){LimboRecovery.keys(p,s);if(i<3&&p.distanceToSqr(Vec3.atCenterOf(trial(i)))<576)UnderworldTrials.get(p.serverLevel()).manifest(p,s,i);LimboRecovery.save(p,s);if(region(p.getZ())==4)finish(p);}}
}
