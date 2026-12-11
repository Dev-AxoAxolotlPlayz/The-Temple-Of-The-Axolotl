package com.devaxo.templeoftheaxolotl.underworld;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.*;
import com.devaxo.templeoftheaxolotl.entity.AbyssalCompanionRegistry;
import com.devaxo.templeoftheaxolotl.entity.AbyssalAxolotlEntity;
import com.devaxo.templeoftheaxolotl.entity.ThermoclineSwimming;
import com.devaxo.templeoftheaxolotl.entity.ModEntities;
import com.devaxo.templeoftheaxolotl.entity.WaifuAxoluthuEntity;
import com.devaxo.templeoftheaxolotl.grave.LimboRecovery;
import static com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.*;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class ElysiumSanctuary {
 private static final String ID=UnderworldSpectres.SANCTUARY, OWNER="tota_elysium_owner", FALLEN="tota_elysium_fallen";
 private static CompoundTag entries(ServerPlayer p){return p.getPersistentData().getCompound(AbyssalCompanionRegistry.KEY);}
 /** Legacy noodle snapshots use saveWithoutId and may have no EntityType at all.
  * Never query a defaulted registry for an unknown/empty ID (its default is pig). */
 private static EntityType<?> companionType(CompoundTag n){
  String category=n.getString("Category");
  if(AbyssalCompanionRegistry.noodleCategory(category)||n.getCompound("Entity").contains("NoodleXP"))return spectral(n)?ModEntities.SPECTROLOTL.get():ModEntities.ABYSSAL_AXOLOTL.get();
  if(n.getBoolean("AxoluthuBond"))return ModEntities.WAIFU_AXOLUTHU.get();
  for(String id:new String[]{n.getString("EntityType"),n.getCompound("Entity").getString("id")}){
   if(id.isBlank())continue;
   var key=ResourceLocation.tryParse(id);
   if(key!=null&&BuiltInRegistries.ENTITY_TYPE.containsKey(key))return BuiltInRegistries.ENTITY_TYPE.get(key);
  }
  return null; // Unknown companion: retain registry record, never invent another species.
 }
 public static boolean isProxy(Entity e){return e.getPersistentData().hasUUID(ID);}
 private static boolean spectral(CompoundTag n){return "Spectral".equals(n.getString("Category"))||n.getCompound("Entity").getBoolean("Spectral");}
 private static Mob create(ServerLevel l,CompoundTag n){
  var type=companionType(n);if(type==null)return null;
  var entity=type.create(l);
  if(!(entity instanceof Mob mob)||!(mob instanceof TamableAnimal)&&!(mob instanceof WaifuAxoluthuEntity)&&type!=EntityType.AXOLOTL)return null;
  // Sanctuary entities are temporary representations, NOT the actual recalled pet.
  // Copy only appearance fields; never load original UUID, ownership, inventories,
  // dimensions, jobs, AI targets, or death state into a second live entity.
  var saved=n.getCompound("Entity");
  if("minecraft".equals(BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace())){
   var visual=mob.saveWithoutId(new CompoundTag());
   for(String field:new String[]{"Age","Variant","variant","CollarColor","CatType","RabbitType","Color","MarkVariant"})
    if(saved.contains(field))visual.put(field,saved.get(field).copy());
   try{mob.load(visual);}catch(RuntimeException ex){return null;}
  }
  if(mob instanceof AbyssalAxolotlEntity noodle){noodle.setSpectral(spectral(n));if(saved.contains("Age"))noodle.setAge(saved.getInt("Age"));}
  mob.setNoAi(false);
  return mob;
 }
 private static boolean matches(Mob m,CompoundTag entry){
  return m.getType()==companionType(entry)&&(!(m instanceof AbyssalAxolotlEntity noodle)||noodle.isSpectral()==spectral(entry));
 }
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||!LimboRecovery.isLimbo(p.level())||region(p.getZ())!=4||p.tickCount%60!=0)return;var l=p.serverLevel();var data=entries(p);var loaded=new java.util.ArrayList<Mob>();for(var entity:l.getAllEntities())if(entity instanceof Mob m&&m.getPersistentData().hasUUID(ID)&&m.getPersistentData().getUUID(OWNER).equals(p.getUUID()))loaded.add(m);Set<UUID> present=new HashSet<>();for(var m:loaded){var n=m.getPersistentData();UUID id=n.getUUID(ID);var entry=data.getCompound(id.toString());String state=entry.getString("State");if(!state.equals("stored")&&!state.equals("revive")||!matches(m,entry)||!present.add(id)){m.discard();continue;}n.putBoolean(FALLEN,state.equals("revive")||spectral(entry));}
  int budget=8;for(String k:data.getAllKeys()){if(budget<=0)break;var n=data.getCompound(k);if(!n.hasUUID("UUID")||present.contains(n.getUUID("UUID"))||!Set.of("stored","revive").contains(n.getString("State")))continue;UUID id=n.getUUID("UUID");var m=create(l,n);if(m==null)continue;m.setUUID(UUID.nameUUIDFromBytes(("elysium:"+p.getUUID()+":"+id).getBytes(java.nio.charset.StandardCharsets.UTF_8)));int dx=Math.floorMod(id.hashCode(),29)-14,dz=Math.floorMod(id.hashCode()/31,29)-14;var q=home().offset(dx,0,dz);if(m.getType()==EntityType.AXOLOTL||m instanceof AbyssalAxolotlEntity||m instanceof net.minecraft.world.entity.animal.WaterAnimal){q=home().offset(29,-5,dz);}UnderworldTerrain.ensure(l,q);m.getPersistentData().putUUID(ID,id);m.getPersistentData().putUUID(OWNER,p.getUUID());m.getPersistentData().putBoolean(FALLEN,n.getString("State").equals("revive")||spectral(n));m.setCustomName(Component.literal(n.getString("Name")));m.setCustomNameVisible(true);m.setPersistenceRequired();m.setCanPickUpLoot(false);m.moveTo(q.getX()+.5,q.getY(),q.getZ()+.5,0,0);if(l.addFreshEntity(m)){present.add(id);budget--;}}
 }
 public static void revived(ServerPlayer p,UUID id){if(!LimboRecovery.isLimbo(p.level()))return;var l=p.serverLevel();for(var m:l.getEntitiesOfClass(Mob.class,new AABB(home()).inflate(80),m->m.getPersistentData().hasUUID(ID)&&m.getPersistentData().getUUID(ID).equals(id)&&m.getPersistentData().getUUID(OWNER).equals(p.getUUID()))){m.clearFire();m.removeAllEffects();m.setTicksFrozen(0);m.setAirSupply(m.getMaxAirSupply());m.fallDistance=0;m.setTarget(null);m.setHealth(m.getMaxHealth());m.getPersistentData().putBoolean(FALLEN,spectral(entries(p).getCompound(id.toString())));l.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF,m.getX(),m.getY()+.5,m.getZ(),20,.4,.3,.4,.02);}}
 @SubscribeEvent public static void proxyTick(EntityTickEvent.Post e){if(!(e.getEntity() instanceof Mob m)||!(m.level() instanceof ServerLevel l)||!m.getPersistentData().hasUUID(ID))return;var p=l.getServer().getPlayerList().getPlayer(m.getPersistentData().getUUID(OWNER));if(p!=null&&(!Set.of("stored","revive").contains(entries(p).getCompound(m.getPersistentData().getUUID(ID).toString()).getString("State"))||!matches(m,entries(p).getCompound(m.getPersistentData().getUUID(ID).toString())))){m.discard();return;}m.setTarget(null);m.clearFire();
  // H12: sanctuary noodles are untamed visual proxies and already have a native
  // 3D swim goal. Recover any old lakebed sit state, and do not compete with
  // their aquatic goal by issuing lakebed targets. Dry shore targets remain allowed.
  boolean elysianNoodleSwimming=m instanceof AbyssalAxolotlEntity&&ThermoclineSwimming.inElysianWater(m);
  if(elysianNoodleSwimming&&m instanceof AbyssalAxolotlEntity noodle&&noodle.isOrderedToSit()){
   noodle.setOrderedToSit(false);noodle.setInSittingPose(false);noodle.getNavigation().stop();
  }
  if(m instanceof TamableAnimal pet&&m.onGround()&&!ThermoclineSwimming.inWaterOrElysium(m)&&m.tickCount%160==0){boolean rest=l.random.nextInt(4)==0;pet.setOrderedToSit(rest);pet.setInSittingPose(rest);if(rest)m.getNavigation().stop();}if(!(m instanceof TamableAnimal t&&t.isOrderedToSit())&&m instanceof PathfinderMob&&m.tickCount%100==0&&m.getNavigation().isDone()){double x=m.getX()+l.random.nextInt(33)-16,z=m.getZ()+l.random.nextInt(33)-16;if(inside(x,z)&&region(x,z)==4&&l.hasChunk((int)Math.floor(x)>>4,(int)Math.floor(z)>>4)){int y=surface((int)Math.floor(x),(int)Math.floor(z))+1;if(!elysianNoodleSwimming||l.getFluidState(BlockPos.containing(x,y,z)).isEmpty())m.getNavigation().moveTo(x,y,z,.8);}}m.setAirSupply(m.getMaxAirSupply());if(!inside(m.getX(),m.getZ())||region(m.getX(),m.getZ())!=4){m.teleportTo(home().getX()+.5,home().getY(),home().getZ()+.5);}}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void protect(LivingIncomingDamageEvent e){if(e.getEntity().getPersistentData().hasUUID(ID)||e.getSource().getEntity()!=null&&e.getSource().getEntity().getPersistentData().hasUUID(ID))e.setCanceled(true);}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void interact(PlayerInteractEvent.EntityInteract e){if(e.getTarget().getPersistentData().hasUUID(ID)){e.setCanceled(true);e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);}}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void interactSpecific(PlayerInteractEvent.EntityInteractSpecific e){if(e.getTarget().getPersistentData().hasUUID(ID)){e.setCanceled(true);e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);}}
}
