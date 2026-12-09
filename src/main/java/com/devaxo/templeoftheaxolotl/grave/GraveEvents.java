package com.devaxo.templeoftheaxolotl.grave;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.*;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.minecraft.commands.Commands;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import com.devaxo.templeoftheaxolotl.cosmic.CosmicFloraBlocks;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class GraveEvents {
 private static final String GRAVE_ID="tota_grave_id", DEADLINE="spirit_deadline", ACTIVE="tota_spirit_deadline";
 private static long now(net.minecraft.server.MinecraftServer s){return s.overworld().getGameTime();}
 private static boolean expired(CompoundTag t,ServerLevel l){return t.getLong(DEADLINE)>0&&now(l.getServer())>=t.getLong(DEADLINE);}
 private static net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> spirit(){return com.devaxo.templeoftheaxolotl.effect.ModEffects.SPIRIT_WALKER;}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void spiritDeath(LivingDeathEvent e){if(e.getEntity() instanceof ServerPlayer p&&!LimboRecovery.active(p)&&!protectedTemple(p)&&!com.devaxo.templeoftheaxolotl.loot.WorldLoot.temple(p)&&p.hasEffect(spirit())&&p.getPersistentData().getLong(ACTIVE)>now(p.server)){e.setCanceled(true);p.setHealth(1);}}
 @SubscribeEvent public static void expire(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e){var server=e.getServer();if(now(server)%20!=0)return;for(var l:server.getAllLevels()){var ledger=GraveLedger.get(l);for(var record:ledger.all()){
  if(!expired(record,l))continue;var pos=BlockPos.of(record.getLong("pos"));if(!l.hasChunk(pos.getX()>>4,pos.getZ()>>4))continue;
  // Keep rejected spawn operations in the ledger; never scatter the same accepted stack again.
  var remaining=new ListTag();var list=record.getList("items",Tag.TAG_COMPOUND);for(int i=0;i<list.size();i++){var original=list.getCompound(i);var stack=ItemStack.parseOptional(l.registryAccess(),original.getCompound("stack"));if(stack.isEmpty()){remaining.add(original.copy());continue;}var drop=new net.minecraft.world.entity.item.ItemEntity(l,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,stack);if(!l.addFreshEntity(drop))remaining.add(original.copy());}
  record.put("items",remaining);int xp=record.getInt("xp");if(xp>0){net.minecraft.world.entity.ExperienceOrb.award(l,net.minecraft.world.phys.Vec3.atCenterOf(pos),xp);record.putInt("xp",0);}ledger.setDirty();
  if(remaining.isEmpty()){ledger.remove(pos);if(l.getBlockState(pos).is(ModBlocks.PEARLESCENT_GRAVE.get()))l.setBlock(pos,CosmicFloraBlocks.POTTED_PEARLESCENT_HIBISCUS.get().defaultBlockState(),3);}
 }}}
 @SubscribeEvent public static void spiritTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||LimboRecovery.active(p))return;long now=now(p.server);if(p.hasEffect(spirit())&&now>=p.getPersistentData().getLong(ACTIVE))p.removeEffect(spirit());if(p.tickCount%20!=0)return;for(int i=0;i<p.getInventory().getContainerSize();i++){var s=p.getInventory().getItem(i);if(keyId(s)==null)continue;var tag=s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();long deadline=tag.getLong(DEADLINE);if(deadline>0&&now>=deadline||!validKey(p,s)){p.getInventory().setItem(i,ItemStack.EMPTY);continue;}if(deadline>0){var existing=s.get(DataComponents.LORE);var lore=existing==null?java.util.List.<Component>of():existing.lines();var lines=new ArrayList<Component>();for(var line:lore)if(!line.getString().startsWith("Time Remaining: "))lines.add(line);long seconds=(deadline-now+19)/20;lines.add(Component.literal(String.format(java.util.Locale.ROOT,"Time Remaining: %02d:%02d",seconds/60,seconds%60)));s.set(DataComponents.LORE,new net.minecraft.world.item.component.ItemLore(lines));}}}

 private static final Map<ServerPlayer,GraveLocatorPayload> LAST_LOCATORS=new WeakHashMap<>();
 private static void syncLocators(ServerPlayer p,boolean force){
  if(LimboRecovery.journeyActive(p)&&LimboRecovery.isLimbo(p.level()))return;
  var level=p.serverLevel();var positions=GraveLedger.get(level).owned(p.getUUID()).stream().filter(t->!expired(t,level)).map(t->BlockPos.of(t.getLong("pos"))).sorted(Comparator.comparingDouble(pos->pos.distSqr(p.blockPosition()))).limit(128).toList();
  var packet=new GraveLocatorPayload(level.dimension().location().toString(),positions);if(force||!packet.equals(LAST_LOCATORS.get(p))){LAST_LOCATORS.put(p,packet);net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,packet);}
 }
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p)syncLocators(p,true);}
 @SubscribeEvent public static void locatorTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e){if(e.getEntity() instanceof ServerPlayer p&&p.tickCount%40==0)syncLocators(p,false);}
 @SubscribeEvent public static void changeDimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)syncLocators(p,true);}

 private static boolean protectedTemple(ServerPlayer p){var d=p.level().dimension();return d.equals(com.devaxo.templeoftheaxolotl.maze.TempleDimensionManager.TEMPLE_DIMENSION)||d.equals(com.devaxo.templeoftheaxolotl.maze.ShallowsExpedition.DIMENSION)||d.equals(com.devaxo.templeoftheaxolotl.maze.OriginTempleState.DIMENSION);}
 private static boolean safe(ServerLevel level,BlockPos pos){return level.hasChunk(pos.getX()>>4,pos.getZ()>>4)&&level.getWorldBorder().isWithinBounds(pos)&&pos.getY()>level.getMinBuildHeight()&&pos.getY()<level.getMaxBuildHeight()-1&&(level.isEmptyBlock(pos)||level.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.LiquidBlock)&&level.getBlockState(pos.below()).isFaceSturdy(level,pos.below(),Direction.UP)&&GraveLedger.get(level).at(pos)==null;}
 private static BlockPos find(ServerLevel level,BlockPos start){
  for(int radius=0;radius<=8;radius++)for(int dy:new int[]{0,1,-1,2,-2,3,-3,4,-4,5,-5,6,-6,7,-7,8,-8})for(int dx=-radius;dx<=radius;dx++)for(int dz=-radius;dz<=radius;dz++){
   if(Math.max(Math.abs(dx),Math.abs(dz))!=radius)continue;var q=start.offset(dx,dy,dz);if(safe(level,q))return q;}
  if(level.hasChunk(start.getX()>>4,start.getZ()>>4)){var top=new BlockPos(start.getX(),level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,start.getX(),start.getZ()),start.getZ());if(safe(level,top))return top;}
  return null;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent e){
  if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||p.isSpectator()||LimboRecovery.active(p)||LimboRecovery.isLimbo(p.level())||protectedTemple(p)||com.devaxo.templeoftheaxolotl.loot.WorldLoot.temple(p)||p.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY))return;
  int xp=com.devaxo.templeoftheaxolotl.promise.PromiseUpgrade.xp(p);var inventory=p.getInventory();var items=new ListTag();
  for(int i=0;i<inventory.getContainerSize();i++){var stack=inventory.getItem(i);if(!stack.isEmpty()){var t=new CompoundTag();t.put("stack",stack.save(p.registryAccess()));items.add(t);}}
  if(items.isEmpty()&&xp==0)return;
  var level=p.serverLevel();BlockPos at=find(level,p.blockPosition());if(at==null){level=p.server.overworld();at=find(level,level.getSharedSpawnPos());}
  if(at==null){p.sendSystemMessage(Component.literal("No safe grave site was found; normal death drops will be used."));return;}
  var record=new CompoundTag();record.putUUID("owner",p.getUUID());record.putUUID("id",UUID.randomUUID());record.putString("name",p.getGameProfile().getName());record.putLong("pos",at.asLong());record.putInt("xp",xp);record.put("items",items);record.putBoolean("spirit_pending",true);record.putLong(DEADLINE,now(p.server)+6000);
  var ledger=GraveLedger.get(level);if(!level.setBlock(at,ModBlocks.PEARLESCENT_GRAVE.get().defaultBlockState(),3))return;
  ledger.add(at,record); // The record and pot exist before inventory is cleared.
  inventory.clearContent();p.experienceLevel=0;p.experienceProgress=0;p.totalExperience=0;
  p.sendSystemMessage(Component.literal("Your Pearlescent Grave rests at "+at.toShortString()+" in "+level.dimension().location()+"."));
 }
 private static UUID keyId(ItemStack stack){if(!stack.is(ModItems.GRAVE_KEY.get()))return null;var tag=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();return tag.hasUUID(GRAVE_ID)?tag.getUUID(GRAVE_ID):null;}
 private static ItemStack key(CompoundTag record,ServerLevel level){var stack=new ItemStack(ModItems.GRAVE_KEY.get());var tag=new CompoundTag();tag.putUUID(GRAVE_ID,record.getUUID("id"));tag.putLong("grave_pos",record.getLong("pos"));tag.putString("grave_dimension",level.dimension().location().toString());if(record.getLong(DEADLINE)>0)tag.putLong(DEADLINE,record.getLong(DEADLINE));stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));stack.set(DataComponents.CUSTOM_NAME,Component.literal(record.getString("name")+"'s Grave Key"));var pos=BlockPos.of(record.getLong("pos"));stack.set(DataComponents.LORE,new net.minecraft.world.item.component.ItemLore(List.of(Component.literal("Pot this flower in your grave."),Component.literal("X: "+pos.getX()+"  Y: "+pos.getY()+"  Z: "+pos.getZ()),Component.literal("Dimension: "+level.dimension().location()))));return stack;}
 private static boolean validKey(ServerPlayer p,ItemStack stack){return validKey(p.server,stack);}
 private static boolean validKey(net.minecraft.server.MinecraftServer server,ItemStack stack){var data=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();var id=keyId(stack);if(id==null)return false;var dimension=net.minecraft.resources.ResourceLocation.tryParse(data.getString("grave_dimension"));if(dimension==null)return false;var l=server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,dimension));if(l==null)return false;var record=GraveLedger.get(l).at(BlockPos.of(data.getLong("grave_pos")));return record!=null&&id.equals(record.getUUID("id"))&&!expired(record,l);}
 @SubscribeEvent public static void droppedKey(net.neoforged.neoforge.event.tick.EntityTickEvent.Post e){if(e.getEntity() instanceof net.minecraft.world.entity.item.ItemEntity item&&item.level() instanceof ServerLevel l&&item.tickCount%40==0&&keyId(item.getItem())!=null&&!validKey(l.getServer(),item.getItem()))item.discard();}
 private static boolean hasKey(ServerPlayer p,UUID id){var inv=p.getInventory();for(int i=0;i<inv.getContainerSize();i++)if(id.equals(keyId(inv.getItem(i))))return true;return false;}
 private static int issueKeys(ServerPlayer p){int count=0;for(var level:p.server.getAllLevels())for(var record:GraveLedger.get(level).owned(p.getUUID())){if(expired(record,level)||hasKey(p,record.getUUID("id")))continue;var stack=key(record,level);if(p.getInventory().add(stack)){count++;}else{p.sendSystemMessage(Component.literal("Make inventory space and use /tota grave keys to recover your grave key."));return count;}}return count;}
 @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p){boolean grant=false;long deadline=0;for(var l:p.server.getAllLevels())for(var record:GraveLedger.get(l).owned(p.getUUID()))if(record.getBoolean("spirit_pending")){record.remove("spirit_pending");if(record.getLong(DEADLINE)==0)record.putLong(DEADLINE,now(p.server)+6000);GraveLedger.get(l).setDirty();if(!expired(record,l)){deadline=Math.max(deadline,record.getLong(DEADLINE));grant=true;}}if(grant){p.getPersistentData().putLong(ACTIVE,deadline);p.addEffect(new net.minecraft.world.effect.MobEffectInstance(spirit(),(int)Math.min(6000,deadline-now(p.server)),0));}issueKeys(p);syncLocators(p,true);}}
 @SubscribeEvent public static void commands(RegisterCommandsEvent e){e.getDispatcher().register(Commands.literal("tota").then(Commands.literal("grave").then(Commands.literal("keys").executes(c->{var p=c.getSource().getPlayerOrException();int count=issueKeys(p);p.sendSystemMessage(Component.literal("Grave keys issued: "+count));return count;}))));}
 public static void inspect(ServerPlayer p,BlockPos pos){var record=GraveLedger.get(p.serverLevel()).at(pos);if(record==null){p.sendSystemMessage(Component.literal("This grave is empty."));return;}p.sendSystemMessage(Component.literal(record.getString("name")+"'s Grave — pot the matching Pearlescent Grave Key here."));}
 public static void recover(ServerPlayer p,BlockPos pos,ItemStack held){
  var level=p.serverLevel();var ledger=GraveLedger.get(level);var record=ledger.at(pos);if(record==null)return;
  if(expired(record,level)||p.isSpectator()||!record.getUUID("owner").equals(p.getUUID())||!record.getUUID("id").equals(keyId(held))){inspect(p,pos);return;}
  // Return only successfully inserted items. Overflow remains owner-locked in the grave.
  var list=record.getList("items",Tag.TAG_COMPOUND);var remaining=new ListTag();
  for(int i=0;i<list.size();i++){var original=list.getCompound(i);var stack=ItemStack.parseOptional(p.registryAccess(),original.getCompound("stack"));
   if(stack.isEmpty()){remaining.add(original.copy());continue;}
   p.getInventory().add(stack);if(!stack.isEmpty()){var left=new CompoundTag();left.put("stack",stack.save(p.registryAccess()));remaining.add(left);}}
  record.put("items",remaining);int xp=record.getInt("xp");record.putInt("xp",0);if(xp>0)com.devaxo.templeoftheaxolotl.event.ProgressionEnchantments.transfer(p,xp);ledger.setDirty();
  if(remaining.isEmpty()){if(record.getLong(DEADLINE)==p.getPersistentData().getLong(ACTIVE)&&record.getLong(DEADLINE)>0&&p.hasEffect(spirit())){p.removeEffect(spirit());p.addEffect(new net.minecraft.world.effect.MobEffectInstance(spirit(),200,0));p.getPersistentData().putLong(ACTIVE,now(p.server)+200);}ledger.remove(pos);syncLocators(p,true);UUID id=record.getUUID("id");for(int i=0;i<p.getInventory().getContainerSize();i++){var s=p.getInventory().getItem(i);if(id.equals(keyId(s)))p.getInventory().setItem(i,ItemStack.EMPTY);}level.setBlock(pos,CosmicFloraBlocks.POTTED_PEARLESCENT_HIBISCUS.get().defaultBlockState(),3);p.sendSystemMessage(Component.literal("Your memories have returned. Rest well, little flower."));}
  else p.sendSystemMessage(Component.literal("Some items remain safely stored. Make room and use the key again."));
 }
 @SubscribeEvent public static void breakPot(BlockEvent.BreakEvent e){if(e.getState().is(ModBlocks.PEARLESCENT_GRAVE.get()))e.setCanceled(true);}
 @SubscribeEvent public static void explosion(ExplosionEvent.Detonate e){e.getAffectedBlocks().removeIf(pos->e.getLevel().getBlockState(pos).is(ModBlocks.PEARLESCENT_GRAVE.get()));}
}
