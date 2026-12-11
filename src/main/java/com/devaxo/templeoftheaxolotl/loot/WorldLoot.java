package com.devaxo.templeoftheaxolotl.loot;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.repository.CelestialRepository;
import com.devaxo.templeoftheaxolotl.entity.NoodleProgression;
import com.devaxo.templeoftheaxolotl.event.TrapLootOwnershipEvents;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class WorldLoot {
 public static final String CACHE="tota_world_loot_v1", PHYSICAL="tota_drop_physical_items";
 public static final String AUTO_DEPOSIT="tota_world_loot_auto_deposit";
 public static boolean autoDeposit(ServerPlayer p){return p.getPersistentData().getBoolean(AUTO_DEPOSIT);}
 public static void toggleAutoDeposit(ServerPlayer p){p.getPersistentData().putBoolean(AUTO_DEPOSIT,!autoDeposit(p));}
 private static final Map<UUID,Integer> CACHE_CURSOR=new HashMap<>();
 @SubscribeEvent public static void depositTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e){
  if(!(e.getEntity() instanceof ServerPlayer p)||p.tickCount%2!=0||!autoDeposit(p)||p.isSpectator()||com.devaxo.templeoftheaxolotl.grave.LimboRecovery.active(p))return;
  var cache=readCache(p);if(cache.empty())return;int start=CACHE_CURSOR.getOrDefault(p.getUUID(),0);boolean changed=false;
  for(int i=0;i<32;i++){int slot=(start+i)%CountedLoot.TYPES;var entry=cache.get(slot);if(entry==null)continue;
   if(cache.claimBounded(p,slot,0,256)>0){NoodleProgression.discover(p,entry.sample());changed=true;}}
  CACHE_CURSOR.put(p.getUUID(),(start+32)%CountedLoot.TYPES);if(changed)saveCache(p,cache);
 }
 private static final String CONTENTS="world_loot", OWNER="owner", RETRY="tota_world_loot_retry_v1";
 private record Batch(ServerLevel level,Vec3 pos,boolean physical,CountedLoot loot){}
 private static final Map<ServerPlayer,List<Batch>> PENDING=new IdentityHashMap<>();
 private static final ThreadLocal<ServerPlayer> RING=new ThreadLocal<>();
 public static boolean physical(ServerPlayer p){return !p.getPersistentData().contains(PHYSICAL)||p.getPersistentData().getBoolean(PHYSICAL);}
 public static boolean temple(ServerPlayer p){var key=p.level().dimension();return key.equals(com.devaxo.templeoftheaxolotl.maze.TempleDimensionManager.TEMPLE_DIMENSION)||key.equals(com.devaxo.templeoftheaxolotl.maze.OriginTempleState.DIMENSION)||key.equals(com.devaxo.templeoftheaxolotl.maze.ShallowsExpedition.DIMENSION)||key.equals(com.devaxo.templeoftheaxolotl.block.EldritchWatersPortalBlock.DIMENSION);}
 public static CountedLoot readCache(ServerPlayer p){return CountedLoot.read(p,p.getPersistentData().getList(CACHE,Tag.TAG_COMPOUND));}
 public static void saveCache(ServerPlayer p,CountedLoot loot){p.getPersistentData().put(CACHE,loot.save(p));}
 public static void clearUnderworldCurrency(ServerPlayer p){var cache=readCache(p);purgeCurrency(cache);saveCache(p,cache);var batches=PENDING.get(p);if(batches!=null)for(var batch:batches)purgeCurrency(batch.loot());}
 private static void purgeCurrency(CountedLoot loot){for(int i=0;i<CountedLoot.TYPES;i++){var entry=loot.get(i);if(entry!=null&&(entry.sample().is(com.devaxo.templeoftheaxolotl.underworld.UnderworldBlocks.SOULDROP.get())||entry.sample().is(com.devaxo.templeoftheaxolotl.underworld.UnderworldBlocks.DAMNED_GOLD_COIN.get())))loot.subtract(i,entry.quantity());}}
 public static boolean bundle(ItemStack stack){return stack.is(ModItems.WORLD_LOOT_BUNDLE.get());}
 private static CompoundTag data(ItemStack stack){return stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();}
 public static boolean owner(ServerPlayer p,ItemStack stack){var t=data(stack);return t.hasUUID(OWNER)&&t.getUUID(OWNER).equals(p.getUUID());}
 private static CountedLoot readBundle(ServerPlayer p,ItemStack stack){return CountedLoot.read(p,data(stack).getList(CONTENTS,Tag.TAG_COMPOUND));}
 private static ItemStack pack(ServerPlayer p,CountedLoot loot){var s=new ItemStack(ModItems.WORLD_LOOT_BUNDLE.get());var tag=new CompoundTag();tag.putUUID(OWNER,p.getUUID());tag.put(CONTENTS,loot.save(p));s.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));return s;}
 public static boolean eligible(ServerPlayer p,ItemStack stack){return !p.isCreative()&&!p.isSpectator()&&!temple(p)&&!stack.isEmpty()&&!bundle(stack)&&!stack.is(ModItems.TEMPLE_LOOTBAG.get())&&!stack.is(ModItems.GRAVE_KEY.get());}
 public static boolean capture(ServerPlayer p,ItemEntity item){
  if(!eligible(p,item.getItem())||!TrapLootOwnershipEvents.canCollect(p,item)||item.getPersistentData().getBoolean("tota_noodle_fetch"))return false;
  enqueue(p,p.serverLevel(),item.position(),item.getItem(),physical(p));return true;
 }
 public static int insertCache(ServerPlayer p,ItemStack stack){if(stack.isEmpty())return 0;var cache=readCache(p);long left=cache.insert(stack,stack.getCount());int moved=stack.getCount()-(int)left;if(moved>0)saveCache(p,cache);return moved;}
 public static boolean canCache(ServerPlayer p,ItemStack stack){return readCache(p).insert(stack,stack.getCount())==0;}
 public static boolean routeStack(ServerPlayer p,ItemStack s,Vec3 pos){if(!eligible(p,s))return false;enqueue(p,p.serverLevel(),pos,s,physical(p));return true;}
 public static void enqueuePhysical(ServerPlayer p,ItemStack s,Vec3 pos){enqueue(p,p.serverLevel(),pos,s,true);}
 private static void enqueue(ServerPlayer p,ServerLevel level,Vec3 pos,ItemStack s,boolean physical){
  if(s.isEmpty())return;var batches=PENDING.computeIfAbsent(p,k->new ArrayList<>());long remain=s.getCount();
  // Reuse local aggregates; no entity search for each bamboo segment.
  for(var b:batches){if(b.level()!=level||b.physical()!=physical||(physical&&b.pos().distanceToSqr(pos)>36))continue;
   remain=b.loot().insert(s,remain);if(remain==0)return;
  }var loot=new CountedLoot();loot.insert(s,remain);batches.add(new Batch(level,pos,physical,loot));
 }
 // Scoped Ring vegetation attribution; nested calls restore their prior context.
 public static boolean ringActive(){return RING.get()!=null;}
 public static void ringHarvest(ServerPlayer p,Runnable action){var prior=RING.get();RING.set(p);try{action.run();}finally{if(prior==null)RING.remove();else RING.set(prior);}}
 public static boolean captureRing(net.minecraft.world.level.Level level,BlockPos pos,ItemStack stack){var p=RING.get();if(p==null||p.level()!=level||!eligible(p,stack)||!level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS))return false;enqueue(p,p.serverLevel(),Vec3.atCenterOf(pos),stack,physical(p));return true;}
 /** Returns actual count inserted. No alternate destination when selected storage is full. */
 public static int transfer(ServerPlayer p,ItemStack offered,int mode,boolean skipSelected){
  int before=offered.getCount();if(before<=0||mode==2)return 0;
  if(mode==0){for(int page=0;page<CelestialRepository.pages(p)&&!offered.isEmpty();page++)offered.shrink(CelestialRepository.insertPage(p,page,offered));}
  else {var inv=p.getInventory();for(int pass=0;pass<2&&!offered.isEmpty();pass++)for(int slot=0;slot<36&&!offered.isEmpty();slot++){
   if(skipSelected&&slot==inv.selected)continue;var existing=inv.getItem(slot);int moved=0;
   if(pass==0&&!existing.isEmpty()&&ItemStack.isSameItemSameComponents(existing,offered)){moved=Math.min(offered.getCount(),Math.max(0,Math.min(existing.getMaxStackSize(),inv.getMaxStackSize())-existing.getCount()));existing.grow(moved);}
   else if(pass==1&&existing.isEmpty()){moved=Math.min(offered.getCount(),Math.min(offered.getMaxStackSize(),inv.getMaxStackSize()));inv.setItem(slot,offered.copyWithCount(moved));}offered.shrink(moved);
  }inv.setChanged();}
  return before-offered.getCount();
 }
 /** Pick up contents, not the physical bag marker. Overflow stays inside. */
 public static void collectBundle(ServerPlayer p,ItemEntity item,int mode){
  if(!owner(p,item.getItem())||!TrapLootOwnershipEvents.canCollect(p,item)||p.isSpectator())return;
  var loot=readBundle(p,item.getItem());boolean changed=false;
  for(int i=0;i<CountedLoot.TYPES;i++){var e=loot.get(i);if(e==null)continue;if(loot.claim(p,i,mode,true)>0){NoodleProgression.discover(p,e.sample());changed=true;}}
  if(loot.empty())item.discard();else if(changed)item.setItem(pack(p,loot));
 }
 public static ItemStack collectHeld(ServerPlayer p,ItemStack bag){if(!owner(p,bag)||p.isSpectator())return bag;var loot=readBundle(p,bag);var cache=readCache(p);for(int i=0;i<CountedLoot.TYPES;i++){var e=loot.get(i);if(e==null)continue;long moved=loot.claim(p,i,1,true);var remainder=loot.get(i);if(remainder!=null){long accepted=remainder.quantity()-cache.insert(remainder.sample(),remainder.quantity());loot.subtract(i,accepted);moved+=accepted;}if(moved>0)NoodleProgression.discover(p,e.sample());}saveCache(p,cache);return loot.empty()?ItemStack.EMPTY:pack(p,loot);}
 @SubscribeEvent public static void pickup(ItemEntityPickupEvent.Pre e){
  var item=e.getItemEntity();if(!bundle(item.getItem()))return;
  e.setCanPickup(net.neoforged.neoforge.common.util.TriState.FALSE);
  if(e.getPlayer() instanceof ServerPlayer p&&!item.hasPickUpDelay()&&owner(p,item.getItem())){
   long now=p.serverLevel().getGameTime();var tag=item.getPersistentData();
   if(now>=tag.getLong("tota_bundle_next_pickup")){tag.putLong("tota_bundle_next_pickup",now+10);collectBundle(p,item,1);}
  }
 }
 /** Keep overflow at the owner's feet, never repeatedly respawn it. */
 public static void magnet(ServerPlayer p,ItemEntity item,int mode){
  if(!TrapLootOwnershipEvents.canCollect(p,item))return;
  if(bundle(item.getItem())){if(!owner(p,item.getItem()))return;collectBundle(p,item,mode);}
  else{var stack=item.getItem().copy();int accepted=transfer(p,stack,mode,false);
   if(accepted>0&&!item.getPersistentData().getBoolean("tota_noodle_fetch"))NoodleProgression.discover(p,item.getItem());
   if(stack.isEmpty()){item.discard();return;}
   // Preserve protected or fetch-marked entities; ordinary overflow joins a bundle.
   if(eligible(p,stack)&&!item.getPersistentData().getBoolean("tota_noodle_fetch")&&!item.getPersistentData().hasUUID("tota_trap_loot_owner")){enqueue(p,p.serverLevel(),p.position(),stack,physical(p));item.discard();return;}
   if(accepted>0)item.setItem(stack);
  }
  if(item.isAlive()&&item.distanceToSqr(p)>.35){item.setPos(p.getX(),p.getY()+.1,p.getZ());item.setDeltaMovement(0,0,0);}
 }
 private static boolean flushPhysical(ServerPlayer p,Batch b){
  if(!b.level().hasChunk((int)Math.floor(b.pos().x)>>4,(int)Math.floor(b.pos().z)>>4))return false;
  for(var item:b.level().getEntitiesOfClass(ItemEntity.class,new AABB(b.pos(),b.pos()).inflate(6),e->bundle(e.getItem())&&owner(p,e.getItem())&&e.position().distanceToSqr(b.pos())<=36)){
   var existing=readBundle(p,item.getItem());boolean changed=false;
   for(int i=0;i<CountedLoot.TYPES;i++){var e=b.loot().get(i);if(e==null)continue;long remain=existing.insert(e.sample(),e.quantity());long moved=e.quantity()-remain;if(moved>0){b.loot().subtract(i,moved);changed=true;}}
   if(changed)item.setItem(pack(p,existing));if(b.loot().empty())return true;
  }
  if(b.loot().empty())return true;
  var entity=new ItemEntity(b.level(),b.pos().x,b.pos().y+.1,b.pos().z,pack(p,b.loot()));entity.setDefaultPickUpDelay();entity.setUnlimitedLifetime();entity.setDeltaMovement(0,0,0);
  return b.level().addFreshEntity(entity);
 }
 private static void persistRetry(ServerPlayer p){
  var batches=PENDING.remove(p);if(batches==null||batches.isEmpty())return;
  var list=new ListTag();for(var b:batches){var tag=new CompoundTag();tag.putString("dimension",b.level().dimension().location().toString());tag.putDouble("x",b.pos().x);tag.putDouble("y",b.pos().y);tag.putDouble("z",b.pos().z);tag.putBoolean("physical",b.physical());tag.put("loot",b.loot().save(p));list.add(tag);}
  p.getPersistentData().put(RETRY,list);
 }
 private static void restoreRetry(ServerPlayer p){
  if(!p.getPersistentData().contains(RETRY))return;var list=p.getPersistentData().getList(RETRY,Tag.TAG_COMPOUND);
  var batches=PENDING.computeIfAbsent(p,k->new ArrayList<>());
  for(int i=0;i<list.size();i++){var t=list.getCompound(i);var key=net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,net.minecraft.resources.ResourceLocation.parse(t.getString("dimension")));
   ServerLevel level=p.server.getLevel(key);var pos=new Vec3(t.getDouble("x"),t.getDouble("y"),t.getDouble("z"));
   if(level==null){level=p.serverLevel();pos=p.position();}var loot=CountedLoot.read(p,t.getList("loot",Tag.TAG_COMPOUND));if(!loot.empty())batches.add(new Batch(level,pos,t.getBoolean("physical"),loot));
  }p.getPersistentData().remove(RETRY);
 }
 private static void flush(ServerPlayer p){var batches=PENDING.get(p);if(batches==null)return;var cache=readCache(p);boolean changed=false;
  for(var it=batches.iterator();it.hasNext();){var b=it.next();if(!b.physical()){
   for(int i=0;i<CountedLoot.TYPES;i++){var e=b.loot().get(i);if(e==null)continue;long remain=cache.insert(e.sample(),e.quantity());long moved=e.quantity()-remain;if(moved>0){b.loot().subtract(i,moved);changed=true;}}
  }if(b.loot().empty()||(b.physical()&&flushPhysical(p,b)))it.remove();}
  if(changed)saveCache(p,cache);if(batches.isEmpty())PENDING.remove(p);
 }
 @SubscribeEvent public static void tick(ServerTickEvent.Post e){for(var p:List.copyOf(PENDING.keySet()))flush(p);}
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p){flush(p);persistRetry(p);CACHE_CURSOR.remove(p.getUUID());}}
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p)restoreRetry(p);}
 @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p)restoreRetry(p);}
 @SubscribeEvent public static void stop(net.neoforged.neoforge.event.server.ServerStoppingEvent e){for(var p:List.copyOf(PENDING.keySet())){flush(p);persistRetry(p);}}
 @SubscribeEvent public static void clone(PlayerEvent.Clone e){if(e.getOriginal() instanceof ServerPlayer p){flush(p);persistRetry(p);}for(String key:List.of(CACHE,PHYSICAL,RETRY,AUTO_DEPOSIT))if(e.getOriginal().getPersistentData().contains(key))e.getEntity().getPersistentData().put(key,e.getOriginal().getPersistentData().get(key).copy());}
}
