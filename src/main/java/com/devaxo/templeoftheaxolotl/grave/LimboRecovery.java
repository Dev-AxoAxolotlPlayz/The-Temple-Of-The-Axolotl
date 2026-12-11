package com.devaxo.templeoftheaxolotl.grave;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.network.PacketDistributor;
import com.devaxo.templeoftheaxolotl.compass.TempleHudModules;
import com.devaxo.templeoftheaxolotl.effect.ModEffects;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.loot.*;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import com.devaxo.templeoftheaxolotl.reef.StarryPedestalEntity;

import com.devaxo.templeoftheaxolotl.underworld.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.effect.*;
import static com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.*;
/** Untimed death recovery. Session state is authoritative; keys are physical representations of earned flags. */
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class LimboRecovery {
 public static final ResourceKey<Level> DIMENSION=ResourceKey.create(Registries.DIMENSION,ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","limbo"));
 private static final String KEY="tota_limbo_session_v1", GRACE="tota_limbo_return_grace", FRAGMENT="tota_soul_fragment", OWNER="tota_soul_owner";
 private static final ResourceLocation HEALTH_ID=ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","soul_fracture");
 public static boolean isLimbo(Level level){return level.dimension().equals(DIMENSION);}
 public static boolean arrivalProtected(ServerPlayer p){return p.getPersistentData().getInt(GRACE)>0||p.getPersistentData().getLong(DeathTransitionPayload.PENDING)!=0&&p.server.overworld().getGameTime()-p.getPersistentData().getLong("tota_transition_started")<1200;}
 public static boolean active(ServerPlayer p){return p.getPersistentData().contains(KEY,Tag.TAG_COMPOUND);}
 public static boolean journeyActive(ServerPlayer p){return active(p)||RevivalPilgrimage.active(p);}
 public static CompoundTag session(ServerPlayer p){return p.getPersistentData().getCompound(!active(p)&&RevivalPilgrimage.active(p)?RevivalPilgrimage.SESSION:KEY);}
 public static void save(ServerPlayer p,CompoundTag s){p.getPersistentData().put(!active(p)&&RevivalPilgrimage.active(p)?RevivalPilgrimage.SESSION:KEY,s);}
 public static boolean authorized(ServerPlayer p){return !journeyActive(p)||session(p).getBoolean("crossed");}
 public static int stage(ServerPlayer p){return journeyActive(p)?Math.min(3,session(p).getInt("stage")):3;}
 private static int xp(ServerPlayer p){return com.devaxo.templeoftheaxolotl.promise.PromiseUpgrade.xp(p);}
 private static ItemStack stack(ServerPlayer p,CompoundTag n){return ItemStack.parseOptional(p.registryAccess(),n.getCompound("stack"));}
 private static CompoundTag slot(ServerPlayer p,ItemStack item,int i,boolean module){var t=new CompoundTag();t.putInt("slot",i);t.putBoolean("module",module);t.put("stack",item.save(p.registryAccess()));return t;}
 private static void clearPlayer(ServerPlayer p){p.getInventory().clearContent();for(int i=0;i<18;i++)TempleHudModules.storeSlot(p,i,ItemStack.EMPTY);p.experienceLevel=0;p.experienceProgress=0;p.totalExperience=0;p.getInventory().setChanged();}
 private static boolean protectedItem(ItemStack stack,CompoundTag entry){if(entry.getBoolean("module")||entry.getInt("slot")>=36&&entry.getInt("slot")<=39)return true;Item i=stack.getItem();return i instanceof SwordItem||i instanceof TridentItem||i instanceof BowItem||i instanceof CrossbowItem||i instanceof MaceItem||stack.is(ModItems.RING_OF_THE_ONE.get())||stack.is(ModItems.ABYSSAL_COMPANION_REGISTRY.get())||stack.is(ModItems.AXOLUTHUS_PROMISE.get());}
 private static void confiscate(ServerPlayer p,CompoundTag s){if(s.getBoolean("confiscated"))return;var drop=new ListTag();var items=s.getList("items",Tag.TAG_COMPOUND);for(int i=0;i<items.size();i++){var entry=items.getCompound(i);var st=stack(p,entry);if(st.isEmpty())continue;if(protectedItem(st,entry))DungeonRewardInventory.confiscate(p,entry);else drop.add(entry.getCompound("stack").copy());}LimboDrops.get(p.server.overworld()).enqueue(BlockPos.containing(s.getDouble("x"),s.getDouble("y"),s.getDouble("z")),drop,s.getInt("xpDrop"));s.remove("items");s.putBoolean("confiscated",true);save(p,s);}
 private static void marker(ServerPlayer p){var current=p.getEffect(ModEffects.YOU_ARE_NOT_ALONE);if(current==null||!current.isInfiniteDuration())p.addEffect(new MobEffectInstance(ModEffects.YOU_ARE_NOT_ALONE,-1,0,false,false,true));if(p.gameMode.getGameModeForPlayer()!=GameType.ADVENTURE)p.setGameMode(GameType.ADVENTURE);}
 private static void healthCap(ServerPlayer p,CompoundTag s){var a=p.getAttribute(Attributes.MAX_HEALTH);if(a==null)return;double desired=20-5*Math.min(3,s.getList("fragments",Tag.TAG_COMPOUND).size());var old=a.getModifier(HEALTH_ID);double current=a.getValue();if(Math.abs(current-desired)<.001)return;if(old!=null)a.removeModifier(HEALTH_ID);double base=a.getValue();double modifier=desired/Math.max(1,base)-1;if(Math.abs(modifier)>.0001)a.addTransientModifier(new AttributeModifier(HEALTH_ID,modifier,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());}
 private static void health(ServerPlayer p,CompoundTag s){p.removeAllEffects();marker(p);com.devaxo.templeoftheaxolotl.event.ProgressionEnchantments.refreshHealth(p);healthCap(p,s);p.clearFire();p.fallDistance=0;p.setAirSupply(p.getMaxAirSupply());p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);p.getFoodData().setSaturation(0);}
 public static boolean arrive(ServerPlayer p,ServerLevel l){if(com.devaxo.templeoftheaxolotl.guide.DeveloperDimensionReset.underworldPending(p.server))return false;var a=dock(0);UnderworldTerrain.area(l,a,20);UnderworldJourney.landmarks(l,0);p.stopRiding();return p.teleportTo(l,a.getX()+.5,a.getY(),a.getZ()+.5,Set.of(),p.getYRot(),p.getXRot());}
 public static void keys(ServerPlayer p,CompoundTag s){for(int k=0;k<3;k++){var item=UnderworldBlocks.KEYS.get(k).get();boolean keep=k<s.getInt("stage")&&!s.getBoolean("paid"),seen=false;for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(item)){if(!keep||seen)p.getInventory().setItem(i,ItemStack.EMPTY);else{p.getInventory().getItem(i).setCount(1);seen=true;}}if(keep&&!seen)p.getInventory().add(new ItemStack(item));}}
 public static boolean pay(ServerPlayer p){if(!journeyActive(p))return true;var s=session(p);if(s.getBoolean("paid"))return true;if(s.getInt("stage")<3)return false;keys(p,s);for(var key:UnderworldBlocks.KEYS)if(!p.getInventory().contains(new ItemStack(key.get())))return false;if(!active(p)&&RevivalPilgrimage.active(p)&&!s.getBoolean("crossed"))return true;s.putBoolean("paid",true);save(p,s);keys(p,s);return true;}
 private static boolean safeFragmentColumn(int x,int z,int r){if(!inside(x,z)||region(x,z)!=r||river(x,z)||pit(x,z)||lava(x,z)||wallColumn(z)||trialArea(x,z))return false;int h=surface(x,z);for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)if(region(x+dx,z+dz)!=r||pit(x+dx,z+dz)||lava(x+dx,z+dz)||river(x+dx,z+dz)||Math.abs(surface(x+dx,z+dz)-h)>1)return false;return true;}
 private static BlockPos fragmentSite(BlockPos origin,int r){for(int d=0;d<=96;d++)for(int x=-d;x<=d;x++)for(int z=-d;z<=d;z++){if(Math.max(Math.abs(x),Math.abs(z))!=d)continue;int xx=origin.getX()+x,zz=origin.getZ()+z;if(safeFragmentColumn(xx,zz,r))return new BlockPos(xx,surface(xx,zz)+1,zz);}return null;}
 private static boolean safeFragmentFeet(ServerLevel l,BlockPos q){var below=q.below();return l.getBlockState(below).isFaceSturdy(l,below,Direction.UP)&&!l.getBlockState(below).is(Blocks.MAGMA_BLOCK)&&!l.getBlockState(below).is(UnderworldBlocks.HELLFIRE.get())&&!l.getBlockState(below).is(Blocks.CAMPFIRE)&&!l.getBlockState(below).is(Blocks.SOUL_CAMPFIRE)&&l.getFluidState(q).isEmpty()&&l.getFluidState(q.above()).isEmpty()&&l.getBlockState(q).getCollisionShape(l,q).isEmpty()&&l.getBlockState(q.above()).getCollisionShape(l,q.above()).isEmpty()&&!l.getBlockState(q).is(UnderworldBlocks.HELLFIRE.get())&&!l.getBlockState(q.above()).is(UnderworldBlocks.HELLFIRE.get())&&!(l.getBlockState(q).getBlock() instanceof BaseFireBlock)&&!(l.getBlockState(q.above()).getBlock() instanceof BaseFireBlock);}
 private static BlockPos actualFragmentSite(ServerLevel l,BlockPos origin,int r){for(int d=0;d<=12;d++)for(int x=-d;x<=d;x++)for(int z=-d;z<=d;z++){if(Math.max(Math.abs(x),Math.abs(z))!=d)continue;int xx=origin.getX()+x,zz=origin.getZ()+z;if(!safeFragmentColumn(xx,zz,r)||!l.hasChunk(xx>>4,zz>>4))continue;int h=surface(xx,zz)+1;for(int dy=0;dy<=5;dy++){var q=new BlockPos(xx,h+dy,zz);if(safeFragmentFeet(l,q))return q;q=new BlockPos(xx,h-dy,zz);if(safeFragmentFeet(l,q))return q;}}return null;}
 private static void fragment(ServerPlayer p,CompoundTag s){var list=s.getList("fragments",Tag.TAG_COMPOUND);if(list.size()>=3)return;int i=p.getRandom().nextInt(3);var c=trial(i);int x=c.getX()+side(i+1)*(18+p.getRandom().nextInt(12)),z=c.getZ()+p.getRandom().nextInt(37)-18;var pos=fragmentSite(new BlockPos(x,surface(x,z)+1,z),i+1);if(pos==null)return;var n=new CompoundTag();n.putUUID("id",UUID.randomUUID());n.putLong("pos",pos.asLong());n.putInt("region",i+1);list.add(n);s.put("fragments",list);save(p,s);}
 @SubscribeEvent(priority=EventPriority.HIGH) public static void death(LivingDeathEvent e){if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||p.isSpectator())return;boolean inside=isLimbo(p.level());if(p.server.getWorldData().isHardcore()||WorldLoot.temple(p))return;var l=p.server.getLevel(DIMENSION);if(l==null||com.devaxo.templeoftheaxolotl.guide.DeveloperDimensionReset.underworldPending(p.server))return;
  com.devaxo.templeoftheaxolotl.entity.AbyssalCompanionRecovery.recallOnDeath(p);
  if(active(p)){if(!inside)return;p.getPersistentData().remove("tota_damned_selection");e.setCanceled(true);p.awardStat(Stats.DEATHS);UnderworldTrials.get(l).releasePlayer(p);UnderworldJourney.returnCompanion(p);UnderworldJourney.cancel(p);var s=session(p);UnderworldTrials.clearFaces(p);fragment(p,s);UnderworldTrials.escalate(p,s);save(p,s);DeathTransitionPayload.send(p,true);health(p,s);arrive(p,l);p.getPersistentData().putInt(GRACE,60);healthCap(p,s);p.setHealth(p.getMaxHealth());p.getPersistentData().putInt("tota_limbo_arrival_heal",5);keys(p,s);locator(p,s);return;}
  p.closeContainer();p.stopRiding();var s=new CompoundTag();s.putInt("version",3);s.putString("dimension",p.level().dimension().location().toString());s.putDouble("x",p.getX());s.putDouble("y",p.getY());s.putDouble("z",p.getZ());s.putInt("mode",p.gameMode.getGameModeForPlayer().getId());s.putFloat("originalHealth",p.getMaxHealth());s.putInt("xp",xp(p));s.putInt("xpDrop",Math.min(100,7*p.experienceLevel));s.putInt("stage",0);s.putInt("ferryRegion",0);s.put("fragments",new ListTag());var items=new ListTag();for(int i=0;i<p.getInventory().getContainerSize();i++){var held=p.getInventory().getItem(i);if(!held.isEmpty())items.add(slot(p,held,i,false));}for(int i=0;i<18;i++){var held=TempleHudModules.getSlot(p,i);if(!held.isEmpty())items.add(slot(p,held,i,true));}s.put("items",items);
  // Prepare arrival before confiscating anything. Failure leaves the vanilla death path intact.
  UnderworldTerrain.area(l,dock(0),20);UnderworldJourney.landmarks(l,0);e.setCanceled(true);p.awardStat(Stats.DEATHS);p.getPersistentData().put(KEY,s);DeathTransitionPayload.send(p,false);clearPlayer(p);s.putBoolean("confiscated",true);save(p,s);UnderworldTrials.initialize(p,s);save(p,s);health(p,s);arrive(p,l);healthCap(p,s);p.setHealth(p.getMaxHealth());p.getPersistentData().putInt("tota_limbo_arrival_heal",5);p.getPersistentData().putInt(GRACE,60);locator(p,s);p.sendSystemMessage(Component.literal("You Are Not Alone... Ring the bell to summon Charon."));
 }
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(!(e.getEntity() instanceof ServerPlayer p)||!active(p))return;var l=p.server.getLevel(DIMENSION);if(l==null||com.devaxo.templeoftheaxolotl.guide.DeveloperDimensionReset.underworldPending(p.server))return;var s=session(p);if(s.getInt("version")<2){s.putInt("version",3);s.putBoolean("confiscated",true);s.putInt("stage",0);s.putInt("ferryRegion",0);s.put("fragments",new ListTag());save(p,s);clearPlayer(p);arrive(p,l);}if(!isLimbo(p.level()))arrive(p,l);marker(p);healthCap(p,s);keys(p,s);locator(p,s);DeathTransitionPayload.resume(p);}
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p&&isLimbo(p.level())){p.getPersistentData().remove("tota_damned_selection");UnderworldTrials.get(p.serverLevel()).releasePlayer(p);UnderworldJourney.cancel(p);}}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p))return;var data=p.getPersistentData();if(data.getInt(GRACE)>0)data.putInt(GRACE,data.getInt(GRACE)-1);if(!active(p)){RevivalPilgrimage.tick(p);return;}if(!p.isAlive()||com.devaxo.templeoftheaxolotl.guide.DeveloperDimensionReset.underworldPending(p.server))return;if(!isLimbo(p.level())){var l=p.server.getLevel(DIMENSION);if(l!=null)arrive(p,l);return;}var s=session(p);if(!s.contains("ferryRegion")){s.putInt("ferryRegion",authorized(p)?4:Math.min(3,stage(p)+1));save(p,s);}marker(p);healthCap(p,s);if(data.getInt("tota_limbo_arrival_heal")>0){int ticks=data.getInt("tota_limbo_arrival_heal")-1;data.putInt("tota_limbo_arrival_heal",ticks);if(ticks==0){com.devaxo.templeoftheaxolotl.event.ProgressionEnchantments.refreshHealth(p);healthCap(p,s);p.setHealth(p.getMaxHealth());}}p.setAbsorptionAmount(0);p.getFoodData().setFoodLevel(20);p.getFoodData().setSaturation(0);p.getFoodData().setExhaustion(0);int i=stage(p);
  if(data.getLong(DeathTransitionPayload.PENDING)!=0&&p.server.overworld().getGameTime()-data.getLong("tota_transition_started")<1200){p.setDeltaMovement(Vec3.ZERO);return;}
  if(region(p.getX(),p.getZ())>s.getInt("ferryRegion")&&!UnderworldJourney.riding(p)){UnderworldJourney.cancel(p);var d=dock(Math.max(0,Math.min(4,s.getInt("ferryRegion"))));p.teleportTo(p.serverLevel(),d.getX()+.5,d.getY(),d.getZ()+.5,Set.of(),p.getYRot(),p.getXRot());}
  if(i<3&&UnderworldTrials.get(p.serverLevel()).timeout(p,s,i))return;
  if(p.tickCount%10==0){keys(p,s);if(i<3&&p.distanceToSqr(Vec3.atCenterOf(trial(i)))<24*24){UnderworldTrials.get(p.serverLevel()).manifest(p,s,i);save(p,s);}tickFragments(p,s);}
  if(p.tickCount%40==0)UnderworldJourney.trackCompanions(p,s);if(p.tickCount%10==0)locator(p,s);
 }
 public static void locator(ServerPlayer p,CompoundTag s){
  int i=Math.min(3,s.getInt("stage"));BlockPos target=i<3?trial(i):UnderworldJourney.homePosition(p.serverLevel());
  BlockPos nearest=null;double best=Double.POSITIVE_INFINITY;
  var fragments=s.getList("fragments",Tag.TAG_COMPOUND);
  for(int n=0;n<fragments.size();n++){
   BlockPos pos=BlockPos.of(fragments.getCompound(n).getLong("pos"));
   double distance=p.distanceToSqr(Vec3.atCenterOf(pos));
   if(distance<best){best=distance;nearest=pos;}
  }
  // First location remains the trial/home pointer. Optional second location is the owner's nearest outstanding fragment.
  PacketDistributor.sendToPlayer(p,new GraveLocatorPayload(DIMENSION.location().toString(),nearest==null?List.of(target):List.of(target,nearest)));
 }
 @SubscribeEvent public static void worldTick(ServerTickEvent.Post e){if(e.getServer().overworld().getGameTime()%20==0){LimboDrops.get(e.getServer().overworld()).tick(e.getServer().overworld());var l=e.getServer().getLevel(DIMENSION);if(l!=null)UnderworldTrials.get(l).reap(l);}}
 @SubscribeEvent public static void timeoutExplosion(net.neoforged.neoforge.event.level.ExplosionEvent.Detonate e){UnderworldTrials.filterTimeoutExplosion(e);}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void damage(LivingIncomingDamageEvent e){if(e.getEntity() instanceof ServerPlayer p&&(p.getPersistentData().getInt(GRACE)>0||active(p)&&com.devaxo.templeoftheaxolotl.guide.DeveloperDimensionReset.underworldPending(p.server)||active(p)&&isLimbo(p.level())&&p.getPersistentData().getLong(DeathTransitionPayload.PENDING)!=0&&p.server.overworld().getGameTime()-p.getPersistentData().getLong("tota_transition_started")<1200))e.setCanceled(true);if(e.getEntity().getPersistentData().hasUUID(FRAGMENT)){e.setCanceled(true);if(e.getSource().getEntity() instanceof ServerPlayer p&&e.getSource().getDirectEntity()==p&&e.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)&&p.getUUID().equals(e.getEntity().getPersistentData().getUUID(OWNER))&&active(p)){var s=session(p);var list=s.getList("fragments",Tag.TAG_COMPOUND);var id=e.getEntity().getPersistentData().getUUID(FRAGMENT);for(int i=0;i<list.size();i++)if(list.getCompound(i).getUUID("id").equals(id)){list.remove(i);s.put("fragments",list);save(p,s);healthCap(p,s);p.heal(5);p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,100,0));e.getEntity().discard();locator(p,s);break;}}}}
 // First-pass soul proxy: a named, unarmed, non-lootable ghost using a vanilla humanoid model.
 private static void tickFragments(ServerPlayer p,CompoundTag s){var l=p.serverLevel();var list=s.getList("fragments",Tag.TAG_COMPOUND);for(int i=0;i<list.size();i++){var n=list.getCompound(i);var pos=BlockPos.of(n.getLong("pos"));if(p.distanceToSqr(Vec3.atCenterOf(pos))>64*64)continue;UnderworldTerrain.ensure(l,pos);var id=n.getUUID("id");var existing=l.getEntitiesOfClass(Mob.class,new net.minecraft.world.phys.AABB(pos).inflate(72),m->m.getPersistentData().hasUUID(FRAGMENT)&&m.getPersistentData().getUUID(FRAGMENT).equals(id));Mob m=existing.isEmpty()?null:existing.get(0);int r=n.contains("region")?n.getInt("region"):region(pos.getX(),pos.getZ());n.putInt("region",r);if(!fragmentTravelColumn(l,pos,r)||!safeFragmentFeet(l,pos)){var safe=actualFragmentSite(l,pos,r);if(safe==null){var candidate=fragmentSite(pos,r);if(candidate!=null){UnderworldTerrain.area(l,candidate,4);safe=actualFragmentSite(l,candidate,r);}}if(safe==null)continue;pos=safe;n.putLong("pos",pos.asLong());if(m!=null){m.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,m.getYRot(),0);m.setDeltaMovement(Vec3.ZERO);}}if(m==null){m=EntityType.ZOMBIE.create(l);if(m==null)continue;m.getPersistentData().putUUID(FRAGMENT,id);m.getPersistentData().putUUID(OWNER,p.getUUID());m.setCustomName(p.getName());m.setCustomNameVisible(true);m.setGlowingTag(true);m.setSilent(true);m.setPersistenceRequired();m.setNoAi(true);m.setNoGravity(false);m.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);if(!l.addFreshEntity(m))continue;}if((m.onGround()||m.getY()-m.blockPosition().getY()<.08)&&fragmentTravelColumn(l,m.blockPosition(),r)&&safeFragmentFeet(l,m.blockPosition()))n.putLong("pos",m.blockPosition().asLong());}s.put("fragments",list);save(p,s);}
 // Movement safety is separate from conservative spawn-site selection: uneven land is traversable.
 private static boolean fragmentTravelColumn(ServerLevel l,BlockPos q,int r){
  int x=q.getX(),z=q.getZ();return inside(x,z)&&region(x,z)==r&&!river(x,z)&&!pit(x,z)&&!lava(x,z)&&!wallColumn(z)&&!trialArea(x,z)&&l.hasChunk(x>>4,z>>4);
 }
 private static boolean fleeStep(ServerLevel l,Mob m,Vec3 direction,double speed,int r,boolean hop){
  var v=direction.scale(speed);var box=m.getBoundingBox();
  // Probe the leading edge AND a landing beyond it, not the current block centre.
  double reach=m.getBbWidth()*.5+speed+.25;
  var q=BlockPos.containing(m.position().add(direction.scale(reach)));
  if(!fragmentTravelColumn(l,q,r))return false;
  boolean flat=safeFragmentFeet(l,q),up=safeFragmentFeet(l,q.above()),down=safeFragmentFeet(l,q.below());
  if(!flat&&!up&&!down)return false;
  if(!l.noCollision(m,box.move(v.x,0,v.z))){
   // A real one-block step. Raise the collider first, then advance while clear.
   // Unlike a vertical impulse alone, this cannot lose its forward movement to the wall.
   if((!m.onGround()&&l.noCollision(m,box.move(0,-.08,0)))||!up||!l.noCollision(m,box.move(0,1.01,0))||!l.noCollision(m,box.move(v.x,1.01,v.z)))return false;
   m.move(MoverType.SELF,new Vec3(0,1.01,0));
   m.setDeltaMovement(v.x,0,v.z);
  }else{
   double vy=m.getDeltaMovement().y;
   if(hop&&m.onGround()&&flat&&l.noCollision(m,box.move(0,.6,0)))vy=.42;
   m.setDeltaMovement(v.x,vy,v.z);
  }
  var before=m.position();m.move(MoverType.SELF,new Vec3(v.x,0,v.z));
  // Manual movement is already applied; do not carry unchecked horizontal momentum into the next tick.
  m.setDeltaMovement(0,m.getDeltaMovement().y,0);
  if(m.position().subtract(before).horizontalDistanceSqr()<.0001)return false;
  float yaw=(float)(Math.atan2(v.z,v.x)*180/Math.PI-90);m.setYRot(yaw);m.setYBodyRot(yaw);m.setYHeadRot(yaw);return true;
 }
 private static final java.util.Map<Mob,Double> fragmentPreY=new java.util.WeakHashMap<>();
 @SubscribeEvent public static void fragmentPre(EntityTickEvent.Pre e){if(e.getEntity() instanceof Mob m&&m.level() instanceof ServerLevel&&m.getPersistentData().hasUUID(FRAGMENT)){m.setNoGravity(false);fragmentPreY.put(m,m.getY());}}
 @SubscribeEvent public static void fragmentTick(EntityTickEvent.Post e){
  if(!(e.getEntity() instanceof Mob m)||!(m.level() instanceof ServerLevel l)||!m.getPersistentData().hasUUID(FRAGMENT))return;
  m.setNoGravity(false);
  var previousY=fragmentPreY.remove(m);double vertical=m.getDeltaMovement().y;
  if(previousY==null||Math.abs(m.getY()-previousY)<1e-6){
   if(m.onGround()&&vertical<0)vertical=0;
   vertical=Math.max(-.8,vertical-.08);m.move(MoverType.SELF,new Vec3(0,vertical,0));
   if(m.onGround()||m.verticalCollision)vertical=0;vertical*=.98;
  }
  m.setDeltaMovement(0,vertical,0);m.clearFire();m.setAirSupply(m.getMaxAirSupply());var data=m.getPersistentData();
  var p=l.getServer().getPlayerList().getPlayer(data.getUUID(OWNER));if(p==null||!active(p)||p.level()!=l){m.discard();return;}
  var away=m.position().subtract(p.position());int cycle=data.getInt("tota_flee_cycle");
  if(away.lengthSqr()<=25&&away.horizontalDistanceSqr()>.0001){
   double speed=cycle<100?.27:.11;var dir=new Vec3(away.x,0,away.z).normalize();int r=region(m.getX(),m.getZ());
   boolean hop=cycle<100&&cycle%12==0&&m.getRandom().nextInt(3)==0;
   boolean moved=fleeStep(l,m,dir,speed,r,hop);
   // If the direct escape is obstructed, try bounded alternate headings instead of pushing the wall forever.
   if(!moved){for(int angle:new int[]{45,-45,90,-90,135,-135}){if(fleeStep(l,m,dir.yRot((float)Math.toRadians(angle)),speed,r,false)){moved=true;break;}}}
   if(!moved)m.setDeltaMovement(0,m.getDeltaMovement().y,0);
   m.setSprinting(moved&&cycle<100);data.putInt("tota_flee_cycle",(cycle+1)%140);
  }else{m.setSprinting(false);m.setDeltaMovement(0,m.getDeltaMovement().y,0);if(cycle>=100)data.putInt("tota_flee_cycle",(cycle+1)%140);}
  if(m.tickCount%20!=0)return;boolean valid=false;var list=session(p).getList("fragments",Tag.TAG_COMPOUND);
  for(int i=0;i<list.size();i++)if(list.getCompound(i).getUUID("id").equals(data.getUUID(FRAGMENT)))valid=true;
  if(!valid)m.discard();
 }

 @SubscribeEvent public static void spawn(EntityJoinLevelEvent e){if(e.getLevel() instanceof ServerLevel l&&isLimbo(l)&&e.getEntity().getPersistentData().contains("tota_limbo_zombie_owner"))e.setCanceled(true);}
 @SubscribeEvent public static void pickup(net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Pre e){if(e.getPlayer() instanceof ServerPlayer p&&active(p)&&!e.getItemEntity().getItem().is(UnderworldBlocks.SOULDROP.get())&&!e.getItemEntity().getItem().is(UnderworldBlocks.DAMNED_GOLD_COIN.get()))e.setCanPickup(net.neoforged.neoforge.common.util.TriState.FALSE);}
 @SubscribeEvent public static void toss(ItemTossEvent e){if(e.getPlayer() instanceof ServerPlayer p&&active(p)){e.setCanceled(true);p.getInventory().add(e.getEntity().getItem());}}
 @SubscribeEvent public static void open(PlayerContainerEvent.Open e){if(e.getEntity() instanceof ServerPlayer p&&active(p)){if(e.getContainer() instanceof net.minecraft.world.inventory.MerchantMenu&&p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class,p.getBoundingBox().inflate(8),v->DamnedMerchant.merchant(v)&&v.getTradingPlayer()==p).size()>0)return;p.closeContainer();}}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void interact(PlayerInteractEvent.RightClickBlock e){if(!(e.getEntity() instanceof ServerPlayer p)||!journeyActive(p)||!isLimbo(p.level()))return;var s=session(p);int i=stage(p);if(i>=3||e.getPos().distSqr(trial(i))>24*24)return;e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);if(e.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND)return;var t=UnderworldTrials.get(p.serverLevel());if(t.click(p,s,i,e.getPos())){UnderworldTrials.clearFaces(p);s.putInt("stage",i+1);save(p,s);keys(p,s);locator(p,s);p.sendSystemMessage(Component.literal("Trial completed. Return to Charon."));}else save(p,s);}
 @SubscribeEvent public static void underworldDev(net.neoforged.neoforge.event.RegisterCommandsEvent e){var root=net.minecraft.commands.Commands.literal("underworld");
  for(String action:new String[]{"keys","souls","complete","solution"})root.then(net.minecraft.commands.Commands.literal(action).executes(c->{var p=c.getSource().getPlayerOrException();if(!journeyActive(p)||!isLimbo(p.level()))return 0;var s=session(p);if(action.equals("solution")){int i=stage(p);p.sendSystemMessage(Component.literal(i<3?UnderworldTrials.solution(s,i):"All trials complete."));return 1;}if(action.equals("keys")||action.equals("complete")){UnderworldTrials.get(p.serverLevel()).releasePlayer(p);UnderworldTrials.clearFaces(p);s.putInt("stage",3);s.putInt("ferryRegion",3);s.putBoolean("paid",false);s.putBoolean("crossed",false);}if(action.equals("souls")||action.equals("complete")){s.put("fragments",new ListTag());var remove=new java.util.ArrayList<net.minecraft.world.entity.Entity>();for(var entity:p.serverLevel().getAllEntities())if(entity.getPersistentData().hasUUID(FRAGMENT)&&entity.getPersistentData().hasUUID(OWNER)&&p.getUUID().equals(entity.getPersistentData().getUUID(OWNER)))remove.add(entity);for(var entity:remove)entity.discard();}save(p,s);keys(p,s);if(active(p))healthCap(p,s);locator(p,s);p.sendSystemMessage(Component.literal("DEV: "+action));return 1;}));
  var trials=net.minecraft.commands.Commands.literal("trial");for(int i=0;i<3;i++){final int index=i;var node=net.minecraft.commands.Commands.literal(Integer.toString(i+1));for(String variant:new String[]{"standard","advanced","hell"})node.then(net.minecraft.commands.Commands.literal(variant).executes(c->{var p=c.getSource().getPlayerOrException();if(!journeyActive(p)||!isLimbo(p.level()))return 0;UnderworldTrials.get(p.serverLevel()).force(p,session(p),index,variant.equals("hell")?2:variant.equals("advanced")?1:0);keys(p,session(p));locator(p,session(p));p.sendSystemMessage(Component.literal("DEV: Trial "+(index+1)+" "+variant));return 1;}));trials.then(node);}root.then(trials);com.devaxo.templeoftheaxolotl.guide.DevCommands.register(e,root);}
 private static void restoreOriginal(ServerPlayer p,CompoundTag s){
  var originals=s.getInt("version")>=3?s.getList("items",Tag.TAG_COMPOUND):DungeonRewardInventory.takeLimboLocked(p);
  
  clearPlayer(p);for(int i=0;i<originals.size();i++){var entry=originals.getCompound(i);var item=stack(p,entry);if(item.isEmpty())continue;int index=entry.getInt("slot");if(entry.getBoolean("module")&&index>=0&&index<18)TempleHudModules.storeSlot(p,index,item);else if(!entry.getBoolean("module")&&index>=0&&index<p.getInventory().getContainerSize()&&p.getInventory().getItem(index).isEmpty())p.getInventory().setItem(index,item);else if(!p.getInventory().add(item)&&!item.isEmpty())NoodleLootDelivery.deliver(p.serverLevel(),p.getUUID(),item);}
  
  if(s.getInt("version")>=3)com.devaxo.templeoftheaxolotl.event.ProgressionEnchantments.transfer(p,s.getInt("xp"));p.getInventory().setChanged();
 }
 public static boolean exit(ServerPlayer p){if(!isLimbo(p.level()))return false;var s=session(p);if(active(p)&&(!authorized(p)||!s.getList("fragments",Tag.TAG_COMPOUND).isEmpty())){p.sendSystemMessage(Component.literal("Reclaim your keys and every fragment of your soul first."));return false;}var l=p.server.overworld();var a=p.getRespawnPosition();if(a==null||!p.getRespawnDimension().equals(Level.OVERWORLD))a=l.getSharedSpawnPos();BlockPos safe=null;for(int r=0;r<=8&&safe==null;r++)for(int x=-r;x<=r&&safe==null;x++)for(int z=-r;z<=r&&safe==null;z++)for(int y=-2;y<=3;y++){var q=a.offset(x,y,z);if(l.getBlockState(q.below()).isFaceSturdy(l,q.below(),Direction.UP)&&l.getBlockState(q).isAir()&&l.getBlockState(q.above()).isAir()){safe=q;break;}}if(safe==null)safe=l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,l.getSharedSpawnPos());if(!p.teleportTo(l,safe.getX()+.5,safe.getY(),safe.getZ()+.5,Set.of(),p.getYRot(),p.getXRot()))return false;
  if(active(p)){if(s.hasUUID("damnedCompanion")){var ul=p.server.getLevel(DIMENSION);if(ul!=null&&ul.getEntity(s.getUUID("damnedCompanion")) instanceof com.devaxo.templeoftheaxolotl.entity.AbyssalAxolotlEntity axo){axo.stopRiding();axo.getPersistentData().remove("tota_damned_companion");axo.getPersistentData().remove("tota_damned_return");com.devaxo.templeoftheaxolotl.entity.AbyssalCompanionRegistry.recallLoaded(p,axo);}}p.getPersistentData().remove(KEY);p.getPersistentData().remove("tota_limbo_arrival_heal");p.getPersistentData().remove("tota_damned_selection");p.getPersistentData().remove(DeathTransitionPayload.PENDING);p.setGameMode(GameType.byId(s.getInt("mode")));p.removeEffect(ModEffects.YOU_ARE_NOT_ALONE);var aHp=p.getAttribute(Attributes.MAX_HEALTH);if(aHp!=null)aHp.removeModifier(HEALTH_ID);UnderworldTrials.clearFaces(p);restoreOriginal(p,s);p.setHealth(p.getMaxHealth());p.sendSystemMessage(Component.literal("Seems like it was a bad dream"));p.getPersistentData().putInt(GRACE,100);}for(int j=0;j<p.getInventory().getContainerSize();j++){var st=p.getInventory().getItem(j);if(st.is(UnderworldBlocks.SOULDROP.get())||st.is(UnderworldBlocks.DAMNED_GOLD_COIN.get()))p.getInventory().setItem(j,ItemStack.EMPTY);}com.devaxo.templeoftheaxolotl.loot.WorldLoot.clearUnderworldCurrency(p);PacketDistributor.sendToPlayer(p,new GraveLocatorPayload(l.dimension().location().toString(),List.of()));return true;
 }
}
