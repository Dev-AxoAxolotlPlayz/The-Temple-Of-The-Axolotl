package com.devaxo.templeoftheaxolotl.promise;
import java.util.*;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.entity.AxokrakenEntity;
import com.devaxo.templeoftheaxolotl.entity.WaifuAxoluthuEntity;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class PromiseActions {
 public static boolean acting(ServerPlayer p){return ACTIVE.contains(p);}
 private static final Set<ServerPlayer> ACTIVE=Collections.newSetFromMap(new IdentityHashMap<>());
 // A freshly observed block stays eligible for 10 seconds (200 game ticks).
 // LinkedHashMap preserves a fair retry order without duplicating block positions.
 private static final int TARGET_TTL=200;
 private static final int MAX_PENDING=4096;
 private record Job(Object level, ItemStack tool, LinkedHashMap<BlockPos,Integer> blocks, net.minecraft.world.level.block.Block vein, Set<BlockPos> visited,BlockPos seed){}
 // A pulse remembers its *job*, not the chain's original role: combat and
 // locomotion chains may be borrowed while idle and returned on demand.
 private record Pulse(Vec3 point,int expires,int arm,boolean mining){}
 private static final Map<ServerPlayer,List<Pulse>> PULSES=new WeakHashMap<>();
 private static final Map<ServerPlayer,int[]> NEXT=new WeakHashMap<>();
 private static void pulse(ServerPlayer p,Vec3 point,int arm,boolean mining){
     var list=PULSES.computeIfAbsent(p,k->new ArrayList<>());
     list.removeIf(a->a.arm()==arm);
     list.add(new Pulse(point,p.tickCount+3,arm,mining));
     while(list.size()>8)list.remove(0);
 }
 private static void pulseCombat(ServerPlayer p,Vec3 point){
     int arm=4*(NEXT.computeIfAbsent(p,k->new int[2])[0]++ & 1);
     pulse(p,point,arm,false);
 }
 static List<PromiseSnapshot.Contact> contacts(ServerPlayer p,int max){
     var list=PULSES.get(p);if(list==null)return List.of();
     var settings=PromiseState.settings(p);
     list.removeIf(a->a.expires()<p.tickCount
             || (a.mining()&&!settings.getBoolean("mining"))
             || (!a.mining()&&settings.getInt("combat")==0));
     return list.stream().skip(Math.max(0,list.size()-max)).limit(max)
             .map(a->new PromiseSnapshot.Contact(a.arm(),a.point())).toList();
 }
 private static final Map<ServerPlayer,Integer> LAST_COMBAT=new WeakHashMap<>();
 // Extra combat strokes are owned by the two designated mining arms ONLY.
 // Track their cooldowns separately so assistance never shortens normal weapon swing timing.
 private static final Map<ServerPlayer,int[]> LAST_MINING_ARM_COMBAT=new WeakHashMap<>();
 private static final Map<ServerPlayer,Integer> LAST_MINING_ASSIST=new WeakHashMap<>();
 private static boolean meleeWeapon(ItemStack stack){
  var item=stack.getItem();
  return item instanceof SwordItem || item instanceof AxeItem || item instanceof TridentItem
      || item instanceof MaceItem || stack.is(ModItems.RING_OF_THE_ONE.get());
 }
 private static boolean innateAttack(ServerPlayer p,LivingEntity target){
  // Match the existing innate tentacle damage without applying held-weapon effects.
  int slot=p.getInventory().selected;
  ItemStack original=p.getInventory().getItem(slot);
  ACTIVE.add(p);
  try{
   p.getInventory().setItem(slot,ItemStack.EMPTY);
   return target.hurt(new net.minecraft.world.damagesource.DamageSource(p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","promise_innate"))),p),8.0F + 2.0F * PromiseUpgrade.overdrive(p));
  }finally{
   p.getInventory().setItem(slot,original);
   ACTIVE.remove(p);
  }
 }
 private static final Map<ServerPlayer,Job> JOBS=new WeakHashMap<>();
 private static boolean enabled(ServerPlayer p){return PromiseState.installed(p)&&!p.isSpectator()&&p.isAlive();}
 @SubscribeEvent public static void loot(LivingDropsEvent e){if(e.getEntity() instanceof AxokrakenEntity a)e.getDrops().add(new ItemEntity(a.level(),a.getX(),a.getY(),a.getZ(),new ItemStack(ModItems.KRAKEN_LIMB.get())));}
 @SubscribeEvent public static void commands(RegisterCommandsEvent e){
 var root=Commands.literal("promise");
 root.then(Commands.literal("veinMining").then(Commands.argument("enabled",com.mojang.brigadier.arguments.BoolArgumentType.bool()).executes(c->{var p=c.getSource().getPlayerOrException();var s=PromiseState.settings(p);s.putBoolean("veinMining",com.mojang.brigadier.arguments.BoolArgumentType.getBool(c,"enabled"));PromiseState.set(p,s);return 1;})));
 root.then(Commands.literal("mining").executes(c->{var p=c.getSource().getPlayerOrException();var s=PromiseState.settings(p);s.putBoolean("mining",!s.getBoolean("mining"));PromiseState.set(p,s);p.sendSystemMessage(Component.literal("Mining: "+s.getBoolean("mining")));return 1;}));
 root.then(Commands.literal("combat").then(Commands.argument("mode",IntegerArgumentType.integer(0,2)).executes(c->{var p=c.getSource().getPlayerOrException();var s=PromiseState.settings(p);s.putInt("combat",IntegerArgumentType.getInteger(c,"mode"));PromiseState.set(p,s);return 1;})));
 for(String key:List.of("left","right","above","below","depth"))root.then(Commands.literal(key).then(Commands.argument("value",IntegerArgumentType.integer(key.equals("depth")?1:0,15)).executes(c->{var p=c.getSource().getPlayerOrException();var s=PromiseState.settings(p);int value=IntegerArgumentType.getInteger(c,"value"),n=PromiseUpgrade.level(p);int max=key.equals("depth")?PromiseUpgrade.depth(p):key.equals("left")||key.equals("right")?PromiseUpgrade.width(n)-1:PromiseUpgrade.height(n)-1;String other=switch(key){case "left"->"right";case "right"->"left";case "above"->"below";case "below"->"above";default->"";};if(value+(other.isEmpty()?0:s.getInt(other))>max)return 0;s.putInt(key,value);PromiseState.set(p,s);return 1;})));
 e.getDispatcher().register(Commands.literal("tota").then(root));}
 @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void mining(BlockEvent.BreakEvent e){if(com.devaxo.templeoftheaxolotl.combat.RingOreVeinMining.active()||com.devaxo.templeoftheaxolotl.loot.WorldLoot.ringActive()||e.isCanceled()||!(e.getPlayer() instanceof ServerPlayer p)||ACTIVE.contains(p)||!enabled(p)||!PromiseState.settings(p).getBoolean("mining")||p.isCreative())return;
 var s=PromiseState.settings(p);
 if(s.getBoolean("veinMining")){
     var job=new Job(p.level(),p.getMainHandItem().copy(),new LinkedHashMap<>(),e.getState().getBlock(),new HashSet<>(),e.getPos().immutable());
     job.visited().add(e.getPos().immutable());
     enqueueVein(p,job,e.getPos());JOBS.put(p,job);return;
 }
 int n=PromiseUpgrade.level(p),o=PromiseUpgrade.overdrive(p),
     l=Math.min(s.getInt("left")+o,PromiseUpgrade.width(p)-1),
     r=Math.min(s.getInt("right")+o,PromiseUpgrade.width(p)-1-l),
     u=Math.min(s.getInt("above")+o,PromiseUpgrade.height(p)-1),
     d=Math.min(s.getInt("below")+o,PromiseUpgrade.height(p)-1-u),
     depth=Math.max(1,Math.min(s.getInt("depth"),PromiseUpgrade.depth(p)));
 Direction forward=p.getDirection(),right=forward.getClockWise();
 Job job=JOBS.get(p);
 if(job==null||job.vein()!=null||job.level()!=p.level()||job.tool().getItem()!=p.getMainHandItem().getItem()){
     job=new Job(p.level(),p.getMainHandItem().copy(),new LinkedHashMap<>(),null,new HashSet<>(),null);
     JOBS.put(p,job);
 }
 // Merge new mining strokes with unfinished ones instead of replacing the job.
 // An already queued block retains its original deadline, preventing infinite refresh.
 var pending=job.blocks();
 int expires=p.tickCount+TARGET_TTL;
 for(int z=0;z<depth;z++)for(int y=-d;y<=u;y++)for(int x=-l;x<=r;x++){
     if(x==0&&y==0&&z==0)continue;
     BlockPos pos=e.getPos().relative(forward,z).relative(right,x).above(y).immutable();
     Integer oldExpiry=pending.get(pos);
     if(oldExpiry!=null && oldExpiry>p.tickCount)continue;
     pending.remove(pos);
     // Bound memory when mining huge areas continuously.
     if(pending.size()>=MAX_PENDING)pending.remove(pending.keySet().iterator().next());
     pending.put(pos,expires);
 }}
 private static void enqueueVein(ServerPlayer p,Job job,BlockPos from){
     for(Direction face:Direction.values()){
         BlockPos next=from.relative(face).immutable();
         if(job.blocks().size()>=MAX_PENDING || job.visited().size()>=65536)break;
         if(!reach(p,Vec3.atCenterOf(next)) || !p.serverLevel().hasChunk(next.getX()>>4,next.getZ()>>4)
             || !p.serverLevel().getBlockState(next).is(job.vein()) || !job.visited().add(next))continue;
         job.blocks().put(next,Integer.MAX_VALUE);
     }
 }
 private static boolean reach(ServerPlayer p,Vec3 target){return PromiseAnchorPlanner.inCube(p.position().add(0,1,0),target,PromiseUpgrade.reach(p));}
 private static void preserve(ServerPlayer p,Runnable action){ItemStack tool=p.getMainHandItem();int slot=p.getInventory().selected;ACTIVE.add(p);try{p.getInventory().setItem(slot,tool.copy());action.run();}finally{p.getInventory().setItem(slot,tool);ACTIVE.remove(p);}}
 private static boolean valid(ServerPlayer p,LivingEntity t){return t!=null&&t!=p&&t.isAlive()&&t.level()==p.level()&&!(t instanceof com.devaxo.templeoftheaxolotl.entity.AxoCthuluEntity)&&!(t instanceof Player)&&!(t instanceof TamableAnimal a&&a.isTame())&&!(t instanceof WaifuAxoluthuEntity)&&!p.isAlliedTo(t)&&reach(p,t.position());}
 // Reserve combat chains only when they are actually hunting or retaliating.
 // A combat toggle with no enemy nearby should not strand two idle limbs.
 private static boolean combatEngaged(ServerPlayer p){
     int mode=PromiseState.settings(p).getInt("combat");
     if(mode==0)return false;
     if(p.tickCount-LAST_COMBAT.getOrDefault(p,-10000)<4)return true;
     if(p.tickCount-p.getLastHurtMobTimestamp()<100 && valid(p,p.getLastHurtMob()))return true;
     if(mode!=2)return false;
     if(p.tickCount-p.getLastHurtByMobTimestamp()<100 && valid(p,p.getLastHurtByMob()))return true;
     return !p.level().getEntitiesOfClass(LivingEntity.class,
             p.getBoundingBox().inflate(PromiseUpgrade.reach(p)),
             a->a instanceof Enemy&&valid(p,a)).isEmpty();
 }
 private static List<Integer> freeMiningArms(ServerPlayer p){
     Set<Integer> occupied=new HashSet<>(PromiseLocomotion.occupiedArms(p));
     if(combatEngaged(p)){occupied.add(0);occupied.add(4);}
     var pulses=PULSES.get(p);
     if(pulses!=null)for(var pulse:pulses)
         // Mining takes priority over a recent borrowed COMBAT animation on 1/5.
         // Ordinary combat slots 0/4 stay reserved while their hit is finishing.
         if(!pulse.mining() && pulse.expires()>=p.tickCount && pulse.arm()%4!=1)
             occupied.add(pulse.arm());
     // The ordinary mining pair has priority, followed by spare combat and
     // locomotion limbs. A limb is never used twice in the same tick.
     List<Integer> result=new ArrayList<>(8);
     for(int arm:new int[]{1,5,0,4,2,6,3,7})if(!occupied.contains(arm))result.add(arm);
     return result;
 }
 private static void mineCached(ServerPlayer p,Job job){
     var pending=job.blocks();
     // Dynamically borrow all unused tentacles (up to eight per tick). Busy
     // combat tentacles, locomotion anchors and swimming strokes take priority.
     // Unreachable/unloaded targets retain their ORIGINAL 10-second expiry.
     List<Integer> available=freeMiningArms(p);
     int inspected=0,successes=0;
     while(!pending.isEmpty()&&inspected++<Math.max(32,available.size()*8)
             &&successes<available.size()){
         var first=pending.entrySet().iterator().next();
         BlockPos b=first.getKey();int expires=first.getValue();
         pending.remove(b);
         if(p.tickCount>=expires)continue;
         var level=p.serverLevel();
         if(!level.hasChunk(b.getX()>>4,b.getZ()>>4)||!reach(p,Vec3.atCenterOf(b))){
             if(job.vein()==null)pending.put(b,expires); // Shaped mining retains its retry window.
             continue;
         }
         if(!level.mayInteract(p,b))continue;
         var state=level.getBlockState(b);
         String id=BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
         if(state.isAir()||(job.vein()!=null&&!state.is(job.vein()))||state.getDestroySpeed(level,b)<0||id.contains("bedrock")
             || !(!state.requiresCorrectToolForDrops() || p.getMainHandItem().isCorrectToolForDrops(state)
               || p.getMainHandItem().is(ModItems.RING_OF_THE_ONE.get())))continue;
         boolean[] broken={false};
         preserve(p,()->broken[0]=p.gameMode.destroyBlock(b));
         if(broken[0]){
             if(job.vein()!=null)enqueueVein(p,job,b);
             pulse(p,Vec3.atCenterOf(b),available.get(successes),true);
             successes++;
         }
         // Failed protected/unclearable targets are terminal, rather than retried
         // repeatedly and spamming cancelable block-break events for 10 seconds.
     }
 }
 // Keep the original auto/retaliate targeting modes for both primary and helper arms.
 private static LivingEntity combatTarget(ServerPlayer p,int mode){
     LivingEntity t=p.tickCount-p.getLastHurtMobTimestamp()<100?p.getLastHurtMob():null;
     if(!valid(p,t)&&mode==2){
         t=p.tickCount-p.getLastHurtByMobTimestamp()<100?p.getLastHurtByMob():null;
         if(!valid(p,t))
             t=p.level().getEntitiesOfClass(LivingEntity.class,
                     p.getBoundingBox().inflate(PromiseUpgrade.reach(p)),
                     a->a instanceof Enemy&&valid(p,a)).stream()
                     .min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
     }
     return valid(p,t)?t:null;
 }

 /** Borrow only the two mining limbs (1 and 5) that are actually idle. */
 private static void miningArmCombatAssist(ServerPlayer p,LivingEntity primary,int mode,int interval){
     if(primary==null)return;
     // Actual anchors take precedence. Swimming uses the mining limbs for strokes
     // when Mining is OFF and mobility has borrowed them, even without anchors.
     Set<Integer> occupied=new HashSet<>(PromiseLocomotion.occupiedArms(p));
     var pulses=PULSES.get(p);
     if(pulses!=null)for(var stroke:pulses)
         if(stroke.mining() && stroke.expires()>=p.tickCount)occupied.add(stroke.arm());

     int[] last=LAST_MINING_ARM_COMBAT.computeIfAbsent(p,k->new int[]{-10000,-10000});
     int armCooldown=Math.max(20,interval);
     int sharedCooldown=Math.max(8,interval/2);
     if(p.tickCount-LAST_MINING_ASSIST.getOrDefault(p,-10000)<sharedCooldown)return;
     // Prefer the least recently used arm instead of repeatedly selecting one side.
     int first=last[0]<=last[1]?0:1;
     for(int offset=0;offset<2;offset++){
         int index=(first+offset)&1;
         int arm=index==0?1:5;
         if(occupied.contains(arm)||p.tickCount-last[index]<armCooldown)continue;
         LivingEntity target=primary;
         // Respect normal damage immunity; on full-auto, a spare arm may instead
         // hit a different nearby hostile (same target protection and reach rules).
         if(target.invulnerableTime>0 && mode==2){
             target=p.level().getEntitiesOfClass(LivingEntity.class,
                     p.getBoundingBox().inflate(PromiseUpgrade.reach(p)),
                     a->a instanceof Enemy && a!=primary && a.invulnerableTime<=0 && valid(p,a))
                     .stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
         }
         if(!valid(p,target)||target.invulnerableTime>0)continue;
         if(innateAttack(p,target)){
             last[index]=p.tickCount;
             LAST_MINING_ASSIST.put(p,p.tickCount);
             pulse(p,target.getBoundingBox().getCenter(),arm,false);
             break; // Never apply more than one helper hit in the same tick.
         }
     }
 }
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
     if(!(e.getEntity() instanceof ServerPlayer p))return;
     if(!enabled(p)){
         JOBS.remove(p);PULSES.remove(p);NEXT.remove(p);LAST_COMBAT.remove(p);
         LAST_MINING_ARM_COMBAT.remove(p);LAST_MINING_ASSIST.remove(p);
         return;
     }
     var s=PromiseState.settings(p);
     Job j=JOBS.get(p);
     if(j!=null){
         if(j.level()!=p.level()||!s.getBoolean("mining")||p.isCreative()
             ||j.tool().getItem()!=p.getMainHandItem().getItem()||(j.vein()!=null)!=s.getBoolean("veinMining"))JOBS.remove(p);
         else if(j.vein()!=null&&(!p.serverLevel().hasChunk(j.seed().getX()>>4,j.seed().getZ()>>4)||p.serverLevel().getBlockState(j.seed()).is(j.vein())))JOBS.remove(p);
         else{
             mineCached(p,j); // Mining happens first, reserving arms 1/5 when busy.
             if(j.blocks().isEmpty())JOBS.remove(p);
         }
     }
     int mode=s.getInt("combat");
     if(mode==0){
         LAST_COMBAT.remove(p);LAST_MINING_ARM_COMBAT.remove(p);
         LAST_MINING_ASSIST.remove(p);
         return;
     }
     boolean weapon=meleeWeapon(p.getMainHandItem());
     // Weapon swings already include the transient Promise attack-speed attribute.
     double speed=weapon?p.getAttributeValue(Attributes.ATTACK_SPEED):1.6D + PromiseUpgrade.overdrive(p);
     int interval=(int)Math.ceil(20.0D/Math.max(0.01D,speed));
     LivingEntity target=combatTarget(p,mode);
     if(target==null)return;
     // Normal combat arms retain the original attack timing and vanilla weapon path.
     if(p.tickCount-LAST_COMBAT.getOrDefault(p,-10000)>=interval
             && (!weapon||p.getAttackStrengthScale(0)>=1.0F)){
         LAST_COMBAT.put(p,p.tickCount);
         if(weapon)preserve(p,()->p.attack(target));
         else innateAttack(p,target);
         pulseCombat(p,target.getBoundingBox().getCenter());
     }
     // Idle mining limbs can land extra innate strikes, but may never steal
     // a current mining stroke or attached locomotion tentacle.
     miningArmCombatAssist(p,target,mode,interval);
 }
}
