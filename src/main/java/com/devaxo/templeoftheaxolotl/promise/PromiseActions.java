package com.devaxo.templeoftheaxolotl.promise;
import java.util.*;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.entity.AxokrakenEntity;
import com.devaxo.templeoftheaxolotl.entity.WaifuAxoluthuEntity;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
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
 private static final Map<ServerPlayer,Integer> XP=new WeakHashMap<>();
 public static ServerPlayer experienceOwner(ServerLevel l){return ACTIVE.stream().filter(p->p.level()==l).findFirst().orElse(null);}
 public static void queueExperience(ServerPlayer p,int amount){XP.merge(p,amount,(a,b)->(int)Math.min(Integer.MAX_VALUE,(long)a+b));}
 private static void payExperience(ServerPlayer p){Integer amount=XP.remove(p);if(amount==null||amount<=0)return;var orb=new net.minecraft.world.entity.ExperienceOrb(p.serverLevel(),p.getX(),p.getY(),p.getZ(),amount);int remaining=((com.devaxo.templeoftheaxolotl.mixin.PromiseExperienceRepairInvoker)orb).tota$repairPlayerItems(p,amount);if(remaining>0)p.giveExperiencePoints(remaining);}
 private static final ThreadLocal<ServerPlayer> OFFENSE=new ThreadLocal<>();
 @SubscribeEvent public static void armorPiercing(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e){if(OFFENSE.get()!=null&&e.getSource().getEntity()==OFFENSE.get()&&(e.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)||com.devaxo.templeoftheaxolotl.combat.SiphonEvents.isSecondaryDamage()))e.addReductionModifier(net.neoforged.neoforge.common.damagesource.DamageContainer.Reduction.ARMOR,(container,reduction)->0f);}
 private static void attackWithPromise(ServerPlayer p,LivingEntity target){var old=OFFENSE.get();OFFENSE.set(p);boolean swim=p.isSwimming(),sprint=p.isSprinting();Vec3 velocity=p.getDeltaMovement();try{p.attack(target);}finally{if(swim&&p.isInWater()){p.setSprinting(sprint);p.setSwimming(true);p.setDeltaMovement(velocity);p.hurtMarked=true;}if(old==null)OFFENSE.remove();else OFFENSE.set(old);}}
 private static final Set<ServerPlayer> ACTIVE=Collections.newSetFromMap(new IdentityHashMap<>());
 // A freshly observed block stays eligible for 10 seconds (200 game ticks).
 // LinkedHashMap preserves a fair retry order without duplicating block positions.
 private static final int TARGET_TTL=200;
 private static final int MAX_PENDING=4096;
 private record Job(Object level, ItemStack tool, LinkedHashMap<BlockPos,Integer> blocks, net.minecraft.world.level.block.Block vein, Set<BlockPos> visited,BlockPos seed,Vec3 origin,int reach,int budget,int[] used){}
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
             || (a.mining()&&!settings.getBoolean("mining")&&!(PromiseUpgrade.overdrive(p)==4&&settings.getInt("combat")!=0))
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
   ACTIVE.remove(p);payExperience(p);
  }
 }
 private static final Map<ServerPlayer,Job> JOBS=new WeakHashMap<>();
 private static final Map<ServerPlayer,Job> AUTO=new WeakHashMap<>();
 private static final Map<ServerPlayer,Integer> ORE_SCAN=new WeakHashMap<>();
 private static boolean ore(net.minecraft.world.level.block.state.BlockState s){return s.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c","ores")))||BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().endsWith("_ore")||s.is(net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS);}
 private static boolean autoAllowed(ServerPlayer p){var settings=PromiseState.settings(p);return PromiseUpgrade.overdrive(p)==4&&settings.getInt("miningMode")!=2&&(settings.getBoolean("mining")||settings.getInt("combat")!=0)&&!p.isCreative();}
 // Scan bounded, nearest-first offsets. Do not let the old Cartesian cursor
 // postpone ore immediately beside the wearer. The cached offsets contain no world state.
 private static final Map<ServerPlayer,BlockPos> ORE_ORIGIN=new WeakHashMap<>();
 private static final Map<Integer,List<BlockPos>> ORE_OFFSETS=new HashMap<>();
 private static List<BlockPos> oreOffsets(int r){return ORE_OFFSETS.computeIfAbsent(r,k->{var all=new ArrayList<BlockPos>();for(int x=-k;x<=k;x++)for(int y=-k;y<=k;y++)for(int z=-k;z<=k;z++)all.add(new BlockPos(x,y,z));all.sort(Comparator.comparingLong(b->(long)b.getX()*b.getX()+(long)b.getY()*b.getY()+(long)b.getZ()*b.getZ()));return List.copyOf(all);});}
 private static boolean oreVisible(ServerPlayer p,BlockPos b){var level=p.serverLevel();if(new net.minecraft.world.phys.AABB(b).inflate(.02).intersects(p.getBoundingBox()))return true;Vec3 center=Vec3.atCenterOf(b);for(Vec3 from:List.of(p.getEyePosition(),p.position().add(0,.2,0),p.getBoundingBox().getCenter())){var hit=level.clip(new net.minecraft.world.level.ClipContext(from,center,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));if(hit.getBlockPos().equals(b))return true;}return false;}
 private static ItemStack oreTool(ServerPlayer p){var tool=new ItemStack(ModItems.AXOLITE_PICKAXE_TIER_3.get());p.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).get(net.minecraft.world.item.enchantment.Enchantments.FORTUNE).ifPresent(h->tool.enchant(h,3));return tool;}
 private static boolean specialCrystal(ServerPlayer p,BlockPos b){var l=p.serverLevel();var s=l.getBlockState(b);if(s.is(net.minecraft.world.level.block.Blocks.GLOWSTONE))return l.dimension().equals(net.minecraft.world.level.Level.NETHER);if(!s.is(net.minecraft.world.level.block.Blocks.AMETHYST_CLUSTER))return false;return l.getBlockState(b.relative(s.getValue(net.minecraft.world.level.block.AmethystClusterBlock.FACING).getOpposite())).is(net.minecraft.world.level.block.Blocks.BUDDING_AMETHYST);}
 private static Job findOre(ServerPlayer p){int r=PromiseUpgrade.reach(p);var offsets=oreOffsets(r);int cursor=Math.floorMod(ORE_SCAN.getOrDefault(p,0),offsets.size());var level=p.serverLevel();BlockPos origin=p.blockPosition();if(!origin.equals(ORE_ORIGIN.put(p,origin)))cursor=0;BlockPos best=null;double distance=Double.POSITIVE_INFINITY;int limit=Math.min(1536,offsets.size());for(int i=0;i<limit+Math.min(125,offsets.size());i++){int index=i<125?i:(cursor+i-125)%offsets.size();if(index>=offsets.size())continue;var b=origin.offset(offsets.get(index));if(!level.hasChunk(b.getX()>>4,b.getZ()>>4)||!reach(p,Vec3.atCenterOf(b)))continue;double d=p.distanceToSqr(Vec3.atCenterOf(b));if(d>=distance||!(ore(level.getBlockState(b))||specialCrystal(p,b))||!level.mayInteract(p,b)||!oreVisible(p,b))continue;best=b;distance=d;}ORE_SCAN.put(p,(cursor+limit)%offsets.size());if(best==null)return null;var pending=new LinkedHashMap<BlockPos,Integer>();pending.put(best,Integer.MAX_VALUE);var visited=new HashSet<BlockPos>();visited.add(best);ORE_SCAN.put(p,0);var tool=oreTool(p);var block=level.getBlockState(best);if(specialCrystal(p,best)){var silk=new ItemStack(ModItems.AXOLITE_PICKAXE_TIER_3.get());p.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).get(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH).ifPresent(h->silk.enchant(h,1));tool=silk;}return new Job(level,tool,pending,block.getBlock(),visited,best,p.position().add(0,1,0),r,block.is(net.minecraft.world.level.block.Blocks.AMETHYST_CLUSTER)?1:Integer.MAX_VALUE,new int[]{0});}
 private static final Map<ServerPlayer,Deque<Job>> SHAPED_ORES=new WeakHashMap<>();
 private static void shapeOre(ServerPlayer p,BlockPos b,net.minecraft.world.level.block.state.BlockState state){if(!ore(state)||PromiseState.settings(p).getInt("miningMode")!=1)return;var queue=SHAPED_ORES.computeIfAbsent(p,k->new ArrayDeque<>());if(queue.stream().anyMatch(job->job.visited().contains(b)||job.blocks().containsKey(b)))return;int cap=PromiseUpgrade.overdrive(p)==4?Integer.MAX_VALUE:PromiseState.budget(p);var job=new Job(p.level(),cap==Integer.MAX_VALUE?oreTool(p):p.getMainHandItem().copy(),new LinkedHashMap<>(),state.getBlock(),new HashSet<>(),b,p.position().add(0,1,0),PromiseUpgrade.reach(p),cap,new int[]{1});job.visited().add(b);enqueueVein(p,job,b);if(!job.blocks().isEmpty())queue.add(job);}
 private static boolean shapeOreJob(ServerPlayer p,Job j){var q=SHAPED_ORES.get(p);return q!=null&&q.peek()==j;}
 private static void mineShapeOres(ServerPlayer p){var queue=SHAPED_ORES.get(p);if(queue==null)return;if(PromiseState.settings(p).getInt("miningMode")!=1){SHAPED_ORES.remove(p);return;}var job=queue.peek();if(job!=null){if(job.level()!=p.level()||!autoJob(p,job)&&job.tool().getItem()!=p.getMainHandItem().getItem()||p.serverLevel().getBlockState(job.seed()).is(job.vein()))queue.poll();else{mineCached(p,job);if(job.blocks().isEmpty()||job.used()[0]>=job.budget())queue.poll();}}if(queue.isEmpty())SHAPED_ORES.remove(p);}
 private static void automatic(ServerPlayer p){if(!autoAllowed(p)){AUTO.remove(p);return;}if(JOBS.containsKey(p)||SHAPED_ORES.containsKey(p))return;var j=AUTO.get(p);if(j==null||j.level()!=p.level()){j=findOre(p);if(j==null)return;AUTO.put(p,j);}mineCached(p,j);if(j.blocks().isEmpty())AUTO.remove(p);}
 private static boolean autoJob(ServerPlayer p,Job j){return AUTO.get(p)==j||shapeOreJob(p,j)&&PromiseUpgrade.overdrive(p)==4;}
 private static boolean canDrop(ServerPlayer p,Job j,net.minecraft.world.level.block.state.BlockState state){return autoJob(p,j)||!state.requiresCorrectToolForDrops()||p.getMainHandItem().isCorrectToolForDrops(state)||p.getMainHandItem().is(ModItems.RING_OF_THE_ONE.get());}
 private static void mineWithVirtualTool(ServerPlayer p,Job j,BlockPos b,boolean[] broken){int slot=p.getInventory().selected;var original=p.getMainHandItem();var tool=j.tool().copy();var state=p.serverLevel().getBlockState(b);var rule=new net.minecraft.world.item.component.Tool.Rule(net.minecraft.core.HolderSet.direct(net.minecraft.core.registries.BuiltInRegistries.BLOCK.wrapAsHolder(state.getBlock())),java.util.Optional.of(9.0F),java.util.Optional.of(true));tool.set(net.minecraft.core.component.DataComponents.TOOL,new net.minecraft.world.item.component.Tool(java.util.List.of(rule),1.0F,0));ACTIVE.add(p);try{p.getInventory().setItem(slot,tool);broken[0]=p.gameMode.destroyBlock(b);}finally{p.getInventory().setItem(slot,original);ACTIVE.remove(p);payExperience(p);}}

 private static boolean enabled(ServerPlayer p){return PromiseState.installed(p)&&!PromiseRecall.active(p)&&!p.isSpectator()&&p.isAlive();}
 @SubscribeEvent public static void loot(LivingDropsEvent e){if(e.getEntity() instanceof AxokrakenEntity a)e.getDrops().add(new ItemEntity(a.level(),a.getX(),a.getY(),a.getZ(),new ItemStack(ModItems.KRAKEN_LIMB.get())));}
 @SubscribeEvent public static void commands(RegisterCommandsEvent e){
 var root=Commands.literal("promise");
 root.then(Commands.literal("veinMining").then(Commands.argument("enabled",com.mojang.brigadier.arguments.BoolArgumentType.bool()).executes(c->{var p=c.getSource().getPlayerOrException();var s=PromiseState.settings(p);PromiseState.miningMode(s,com.mojang.brigadier.arguments.BoolArgumentType.getBool(c,"enabled")?3:1);PromiseState.set(p,s);return 1;})));
 root.then(Commands.literal("mining").executes(c->{var p=c.getSource().getPlayerOrException();var s=PromiseState.settings(p);PromiseState.miningMode(s,s.getBoolean("mining")?0:1);PromiseState.set(p,s);p.sendSystemMessage(Component.literal("Mining: "+s.getBoolean("mining")));return 1;}));
 root.then(Commands.literal("combat").then(Commands.argument("mode",IntegerArgumentType.integer(0,4)).executes(c->{var p=c.getSource().getPlayerOrException();var s=PromiseState.settings(p);s.putInt("combat",IntegerArgumentType.getInteger(c,"mode"));PromiseState.set(p,s);return 1;})));
 for(String key:List.of("left","right","above","below","depth"))root.then(Commands.literal(key).then(Commands.argument("value",IntegerArgumentType.integer(key.equals("depth")?1:0,100000)).executes(c->{var p=c.getSource().getPlayerOrException();var s=PromiseState.settings(p);int value=IntegerArgumentType.getInteger(c,"value");s.putInt(key,value);if(!PromiseState.shapeValid(p,s))return 0;PromiseState.set(p,s);return 1;})));
 e.getDispatcher().register(Commands.literal("tota").then(root));}
 @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void mining(BlockEvent.BreakEvent e){if(com.devaxo.templeoftheaxolotl.entity.NoodleHarvestContext.active()||com.devaxo.templeoftheaxolotl.combat.RingOreVeinMining.active()||com.devaxo.templeoftheaxolotl.loot.WorldLoot.ringActive()||e.isCanceled()||!(e.getPlayer() instanceof ServerPlayer p)||ACTIVE.contains(p)||!enabled(p)||!PromiseState.settings(p).getBoolean("mining")||p.isCreative())return;
 var s=PromiseState.settings(p);
 if(s.getBoolean("veinMining")){
     if(!veinMatches(e.getState().getBlock(),e.getState()))return;
     var job=new Job(p.level(),p.getMainHandItem().copy(),new LinkedHashMap<>(),e.getState().getBlock(),new HashSet<>(),e.getPos().immutable(),p.position().add(0,1,0),PromiseUpgrade.reach(p),PromiseUpgrade.overdrive(p)==4&&s.getBoolean("limitbreaker")?Integer.MAX_VALUE:PromiseState.budget(p),new int[]{1});
     job.visited().add(e.getPos().immutable());
     enqueueVein(p,job,e.getPos());JOBS.put(p,job);return;
 }
 if(!PromiseState.shapeValid(p,s))return;
 shapeOre(p,e.getPos(),e.getState());
 int l=s.getInt("left"),r=s.getInt("right"),u=s.getInt("above"),d=s.getInt("below"),depth=Math.max(1,s.getInt("depth"));
 Direction forward=p.getDirection(),right=forward.getClockWise();
 Job job=JOBS.get(p);
 if(job==null||job.vein()!=null||job.level()!=p.level()||job.tool().getItem()!=p.getMainHandItem().getItem()){
     job=new Job(p.level(),p.getMainHandItem().copy(),new LinkedHashMap<>(),null,new HashSet<>(),null,null,0,0,new int[]{0});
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
     if(p.serverLevel().hasChunk(pos.getX()>>4,pos.getZ()>>4)&&p.serverLevel().getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.LiquidBlock&&p.serverLevel().getFluidState(pos).isSource())pending.putFirst(pos,expires);else pending.put(pos,expires);
 }}
 private static int veinGroup(net.minecraft.world.level.block.Block b){
     var s=b.defaultBlockState();String id=BuiltInRegistries.BLOCK.getKey(b).getPath();
     if(s.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","promise_flora")))||s.is(net.minecraft.tags.BlockTags.SMALL_FLOWERS)||s.is(net.minecraft.tags.BlockTags.TALL_FLOWERS))return 1;
     if(b instanceof net.minecraft.world.level.block.CropBlock||b instanceof net.minecraft.world.level.block.SweetBerryBushBlock||s.is(net.minecraft.world.level.block.Blocks.MELON)||s.is(net.minecraft.world.level.block.Blocks.PUMPKIN))return 4;
     return 0;
 }
 private static boolean veinMatches(net.minecraft.world.level.block.Block seed,net.minecraft.world.level.block.state.BlockState s){
     int group=veinGroup(seed);if(group==0)return s.is(seed);if(veinGroup(s.getBlock())!=group)return false;
     if(group!=4)return true;
     if(s.getBlock() instanceof net.minecraft.world.level.block.CropBlock crop)return crop.isMaxAge(s);
     if(s.getBlock() instanceof net.minecraft.world.level.block.SweetBerryBushBlock)return s.getValue(net.minecraft.world.level.block.SweetBerryBushBlock.AGE)==3;
     return true;
 }
 private static void enqueueVein(ServerPlayer p,Job job,BlockPos from){
     for(int dx=-1;dx<=1;dx++)for(int dy=-1;dy<=1;dy++)for(int dz=-1;dz<=1;dz++){
         if(dx==0&&dy==0&&dz==0)continue;BlockPos next=from.offset(dx,dy,dz).immutable();
         if((job.budget()!=Integer.MAX_VALUE&&(job.blocks().size()>=MAX_PENDING||job.visited().size()>=Math.min(MAX_PENDING,Math.max(job.budget()*8,256))))||job.used()[0]>=job.budget())break;
         if(!veinReach(p,job,next) || !p.serverLevel().hasChunk(next.getX()>>4,next.getZ()>>4)
             || !veinMatches(job.vein(),p.serverLevel().getBlockState(next)) || !job.visited().add(next))continue;
         job.blocks().put(next,Integer.MAX_VALUE);
     }
 }
 private static boolean veinReach(ServerPlayer p,Job job,BlockPos pos){
     if(job.budget()!=Integer.MAX_VALUE)return PromiseAnchorPlanner.inCube(job.origin(),Vec3.atCenterOf(pos),job.reach())&&reach(p,Vec3.atCenterOf(pos));
     return Math.abs(pos.getX()+.5-job.origin().x)<=job.reach()&&Math.abs(pos.getZ()+.5-job.origin().z)<=job.reach()&&pos.getY()>=p.level().getMinBuildHeight()&&pos.getY()<p.level().getMaxBuildHeight();
 }
 private static boolean reach(ServerPlayer p,Vec3 target){return PromiseAnchorPlanner.inCube(p.position().add(0,1,0),target,PromiseUpgrade.reach(p));}
 private static void preserve(ServerPlayer p,Runnable action){ItemStack tool=p.getMainHandItem();int slot=p.getInventory().selected;ACTIVE.add(p);try{p.getInventory().setItem(slot,tool.copy());action.run();}finally{p.getInventory().setItem(slot,tool);ACTIVE.remove(p);payExperience(p);}}
 private static boolean valid(ServerPlayer p,LivingEntity t){return t!=null&&t!=p&&t.isAlive()&&!com.devaxo.templeoftheaxolotl.underworld.UnderworldSpectres.ghost(t)&&t.level()==p.level()&&!(t instanceof com.devaxo.templeoftheaxolotl.entity.AxoCthuluEntity)&&!(t instanceof Player)&&!(t instanceof TamableAnimal a&&a.isTame())&&!(t instanceof WaifuAxoluthuEntity)&&!p.isAlliedTo(t)&&reach(p,t.position());}
 // Reserve combat chains only when they are actually hunting or retaliating.
 // A combat toggle with no enemy nearby should not strand two idle limbs.
 private static boolean automaticTarget(ServerPlayer p,LivingEntity t,int mode){if(!valid(p,t)||!p.hasLineOfSight(t))return false;if(mode==4){var s=PromiseState.settings(p);String id=BuiltInRegistries.ENTITY_TYPE.getKey(t.getType()).toString();var list=s.getList("entityFilter",net.minecraft.nbt.Tag.TAG_STRING);boolean contains=false;for(int i=0;i<list.size();i++)if(list.getString(i).equals(id)){contains=true;break;}return s.getBoolean("whitelist")==contains;}
  if(t.getType()==net.minecraft.world.entity.EntityType.BAT||t.getType()==net.minecraft.world.entity.EntityType.TROPICAL_FISH)return true;
  if(t instanceof net.minecraft.world.entity.NeutralMob)return mode==3||t instanceof net.minecraft.world.entity.Mob m&&m.getTarget()==p;
  return t instanceof Enemy;
 }
 private static boolean combatEngaged(ServerPlayer p){int mode=PromiseState.settings(p).getInt("combat");return mode!=0&&(p.tickCount-LAST_COMBAT.getOrDefault(p,-10000)<4||combatTarget(p,mode)!=null);}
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
             &&successes<available.size()&&(job.vein()==null||job.used()[0]<job.budget())){
         var first=pending.entrySet().iterator().next();
         BlockPos b=first.getKey();int expires=first.getValue();
         pending.remove(b);
         if(p.tickCount>=expires)continue;
         var level=p.serverLevel();
         if(!level.hasChunk(b.getX()>>4,b.getZ()>>4)||!(job.vein()!=null?veinReach(p,job,b):reach(p,Vec3.atCenterOf(b)))){
             if(job.vein()==null)pending.put(b,expires); // Shaped mining retains its retry window.
             continue;
         }
         if(!level.mayInteract(p,b))continue;
         var state=level.getBlockState(b);
         if(job.vein()==null && state.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock){boolean cleared;ACTIVE.add(p);try{cleared=!net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(level,b,state,p)).isCanceled()&&level.setBlock(b,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),3);}finally{ACTIVE.remove(p);payExperience(p);}if(cleared){pulse(p,Vec3.atCenterOf(b),available.get(successes),true);successes++;}continue;}
         String id=BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
         if(state.isAir()||(job.vein()!=null&&!veinMatches(job.vein(),state))||state.getDestroySpeed(level,b)<0||id.contains("bedrock")
             || !canDrop(p,job,state))continue;
         boolean[] broken={false};
         if(autoJob(p,job))mineWithVirtualTool(p,job,b,broken);else preserve(p,()->broken[0]=p.gameMode.destroyBlock(b));
         if(broken[0]){
             if(job.vein()!=null){job.used()[0]++;if(job.used()[0]>=job.budget())pending.clear();else enqueueVein(p,job,b);}
             if(job.vein()==null)shapeOre(p,b,state);
             pulse(p,Vec3.atCenterOf(b),available.get(successes),true);
             successes++;
         }
         // Failed protected/unclearable targets are terminal, rather than retried
         // repeatedly and spamming cancelable block-break events for 10 seconds.
     }
 }
 // Keep the original auto/retaliate targeting modes for both primary and helper arms.
 private static LivingEntity combatTarget(ServerPlayer p,int mode){
     if(mode<1)return null;var t=p.tickCount-p.getLastHurtMobTimestamp()<100?p.getLastHurtMob():null;if(valid(p,t))return t;
     if(mode<2)return null;
     return p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(PromiseUpgrade.reach(p)),a->automaticTarget(p,a,mode)).stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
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
         if(target.invulnerableTime>0 && mode>=2){
             target=p.level().getEntitiesOfClass(LivingEntity.class,
                     p.getBoundingBox().inflate(PromiseUpgrade.reach(p)),
                     a->a!=primary && a.invulnerableTime<=0 && automaticTarget(p,a,mode))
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
         JOBS.remove(p);SHAPED_ORES.remove(p);PULSES.remove(p);NEXT.remove(p);LAST_COMBAT.remove(p);AUTO.remove(p);ORE_SCAN.remove(p);
         LAST_MINING_ARM_COMBAT.remove(p);LAST_MINING_ASSIST.remove(p);
         return;
     }
     var s=PromiseState.settings(p);
     Job j=JOBS.get(p);
     if(j!=null){
         if(j.level()!=p.level()||!s.getBoolean("mining")||p.isCreative()
             ||j.tool().getItem()!=p.getMainHandItem().getItem()||(j.vein()!=null)!=s.getBoolean("veinMining")||j.vein()!=null&&j.budget()==Integer.MAX_VALUE&&!s.getBoolean("limitbreaker"))JOBS.remove(p);
         else if(j.vein()!=null&&(!p.serverLevel().hasChunk(j.seed().getX()>>4,j.seed().getZ()>>4)||p.serverLevel().getBlockState(j.seed()).is(j.vein())))JOBS.remove(p);
         else{
             mineCached(p,j); // Mining happens first, reserving arms 1/5 when busy.
             if(j.blocks().isEmpty())JOBS.remove(p);
         }
     }
     if(!JOBS.containsKey(p))mineShapeOres(p);
     automatic(p);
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
         if(weapon)preserve(p,()->attackWithPromise(p,target));
         else innateAttack(p,target);
         pulseCombat(p,target.getBoundingBox().getCenter());
     }
     // Idle mining limbs can land extra innate strikes, but may never steal
     // a current mining stroke or attached locomotion tentacle.
     miningArmCombatAssist(p,target,mode,interval);
 }
}
