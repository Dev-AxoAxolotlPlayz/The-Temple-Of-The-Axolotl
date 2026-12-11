package com.devaxo.templeoftheaxolotl.underworld;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.util.RandomSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import com.devaxo.templeoftheaxolotl.grave.LimboRecovery;
import com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids;
import static com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.*;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class UnderworldTerrain {
 private static final Set<Long> queued=java.util.concurrent.ConcurrentHashMap.newKeySet();
 private static final Map<Long,Long> resync=new HashMap<>();
 private static int repairCursor;
 private static final Map<Long,Integer> paintProgress=new HashMap<>();
 private static final String[] BIOMES={"shores_of_the_lost","asphodel_meadows","fields_of_mourning","tartarus","elysium"};
 private static final String[][] FLORA={{"forsaken_grass_tuft","withered_bush","ghost_reed"},{"asphodel","pale_meadow_grass","tall_meadow_grass","withered_bush","ghost_reed"},{"mourning_grass","weeping_fern","sorrow_bloom","gloom_bush","wiltroot"},{"charred_brush","ash_grass","cinder_thorns","basalt_bloom","hellroot"},{"elysian_grass_tuft","tall_elysian_grass","blessed_tuft","golden_reed","soulbloom_bush","sunveil_bush","halo_shrub","elysian_lily","sunpetal","halo_blossom","softglow_bloom","gracebell","paradise_orchid","petal_carpet","soul_moss","elysian_fern","dawnberry_bush"}};
 @SubscribeEvent public static void load(ChunkEvent.Load e){if(e.getLevel() instanceof ServerLevel l&&LimboRecovery.isLimbo(l)){var cp=e.getChunk().getPos();if(chunkInside(cp.x,cp.z)){queued.add(cp.toLong());UnderworldBounds.discovered(l,cp);}}}
 private static BlockPos marker(ChunkPos cp){return new BlockPos(cp.getMinBlockX(),-63,cp.getMinBlockZ());}
 public static void ensure(ServerLevel l,BlockPos p){if(!chunkInside(p.getX()>>4,p.getZ()>>4))return;var c=l.getChunk(p.getX()>>4,p.getZ()>>4);paint(l,c);queued.remove(c.getPos().toLong());}
 public static void area(ServerLevel l,BlockPos p,int radius){for(int x=(p.getX()-radius)>>4;x<=(p.getX()+radius)>>4;x++)for(int z=(p.getZ()-radius)>>4;z<=(p.getZ()+radius)>>4;z++)ensure(l,new BlockPos(x*16,64,z*16));}
 private static ServerLevel runtimeLevel;
 private static final Map<Long,Long> nextScan=new HashMap<>(), miningUntil=new HashMap<>();
 private static final Map<Long,Integer> repairProgress=new LinkedHashMap<>();
 private static final Set<Long> repairedCorridor=new HashSet<>();
 @SubscribeEvent public static void mined(net.neoforged.neoforge.event.level.BlockEvent.BreakEvent e){if(!e.isCanceled()&&e.getLevel() instanceof ServerLevel l&&LimboRecovery.isLimbo(l)){if(wallColumn(e.getPos().getZ())){var expected=canonical(e.getPos());if(expected!=null&&!expected.isAir()&&e.getState().is(expected.getBlock())){String id=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(expected.getBlock()).getPath();if(id.endsWith("wall_topper")||id.endsWith("wall_panel")||id.endsWith("pillar")||id.endsWith("stone_bricks")){e.setCanceled(true);return;}}}miningUntil.put(new ChunkPos(e.getPos()).toLong(),l.getGameTime()+20);}}
 @SubscribeEvent public static void digging(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock e){if(e.getEntity() instanceof ServerPlayer p&&LimboRecovery.isLimbo(p.level())&&!e.isCanceled())miningUntil.put(new ChunkPos(e.getPos()).toLong(),p.level().getGameTime()+20);}
 private static boolean paused(ServerLevel l,long key){return miningUntil.getOrDefault(key,Long.MIN_VALUE)>l.getGameTime();}
 @SubscribeEvent public static void tick(ServerTickEvent.Post e){
  var l=e.getServer().getLevel(LimboRecovery.DIMENSION);if(l==null||com.devaxo.templeoftheaxolotl.guide.DeveloperDimensionReset.underworldPending(e.getServer()))return;
  if(runtimeLevel!=l){clearRuntimeQueues();runtimeLevel=l;}
  if(l.players().isEmpty())return;
  long now=l.getGameTime();var active=new HashSet<Long>();
  for(var p:l.players()){var cp=p.chunkPosition();for(int dx=-4;dx<=4;dx++)for(int dz=-4;dz<=4;dz++){
   int x=cp.x+dx,z=cp.z+dz;if(!chunkInside(x,z)||!l.hasChunk(x,z))continue;var c=l.getChunk(x,z);long key=c.getPos().toLong();
   if(!c.getBlockState(marker(c.getPos())).is(Blocks.CRYING_OBSIDIAN))queued.add(key);
   if(Math.abs(dx)<=2&&Math.abs(dz)<=2){active.add(key);nextScan.putIfAbsent(key,now+Math.floorMod(x*31+z*17,200));}
  }}
  // Initial generation first, resumable at a column boundary. A missing marker always restarts safely.
  for(int n=0;n<2;n++){Long best=null;long dist=Long.MAX_VALUE;for(long key:queued){var cp=new ChunkPos(key);if(!chunkInside(cp.x,cp.z)||!l.hasChunk(cp.x,cp.z)||paused(l,key))continue;for(var p:l.players()){var d=p.chunkPosition();long v=(long)(cp.x-d.x)*(cp.x-d.x)+(long)(cp.z-d.z)*(cp.z-d.z);if(v<dist){dist=v;best=key;}}}if(best==null||dist>100)break;queued.remove(best);var cp=new ChunkPos(best);var chunk=l.getChunk(cp.x,cp.z);if(!chunk.getBlockState(marker(cp)).is(Blocks.CRYING_OBSIDIAN)&&!paintStep(l,chunk,dist<=4?256:64))queued.add(best);}
  for(long key:active)if(nextScan.getOrDefault(key,now)<=now&&!paused(l,key))repairProgress.putIfAbsent(key,0);
  // Differential full-column scans, budgeted across ticks and deduplicated across players.
  int columns=96;for(var it=repairProgress.entrySet().iterator();it.hasNext()&&columns>0;){var job=it.next();long key=job.getKey();var cp=new ChunkPos(key);if(!active.contains(key)||!l.hasChunk(cp.x,cp.z)){it.remove();continue;}if(paused(l,key))continue;var c=l.getChunk(cp.x,cp.z);if(!c.getBlockState(marker(cp)).is(Blocks.CRYING_OBSIDIAN))continue;int start=job.getValue(),end=Math.min(256,start+Math.min(32,columns));repairColumns(l,c,start,end);columns-=end-start;if(end==256){it.remove();nextScan.put(key,now+200-8);}else job.setValue(end);}
  nextScan.keySet().retainAll(active);miningUntil.entrySet().removeIf(v->v.getValue()<=now);
  queued.removeIf(id->{var cp=new ChunkPos(id);boolean gone=!chunkInside(cp.x,cp.z)||!l.hasChunk(cp.x,cp.z);if(gone)paintProgress.remove(id);return gone;});
  int packets=0;for(var it=resync.entrySet().iterator();it.hasNext()&&packets<2;){var entry=it.next();if(entry.getValue()>now)continue;it.remove();var cp=new ChunkPos(entry.getKey());if(!l.hasChunk(cp.x,cp.z))continue;var chunk=l.getChunk(cp.x,cp.z);packets++;var packet=new net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket(chunk,l.getLightEngine(),null,null);int view=l.getServer().getPlayerList().getViewDistance();for(var p:l.players())if(Math.abs(p.chunkPosition().x-cp.x)<=view&&Math.abs(p.chunkPosition().z-cp.z)<=view)p.connection.send(packet);}
 }
 private static void repairColumns(ServerLevel l,LevelChunk c,int start,int end){var cp=c.getPos();var trees=treePlan(cp);var trials=UnderworldTrials.get(l);for(int i=start;i<end;i++){int x=cp.getMinBlockX()+i%16,z=cp.getMinBlockZ()+i/16;if(!inside(x,z))continue;
   var desired=new LinkedHashMap<BlockPos,BlockState>();column(x,z,(a,b,d,state)->desired.put(new BlockPos(a,b,d),state));
   for(var entry:trees.entrySet())if(entry.getKey().getX()==x&&entry.getKey().getZ()==z)desired.put(entry.getKey(),entry.getValue());
   for(var entry:desired.entrySet()){var p=entry.getKey();var expected=entry.getValue();var old=c.getBlockState(p);if(old.equals(expected)||old.getBlock() instanceof ElysianGateBlock||trials.protectedCell(p)||UnderworldJourney.protectedHome(l,p)||c.getBlockEntity(p)!=null)continue;
    // Do not erase player-built blocks or replace a naturally changed grass/plant with air.
    if(expected.isAir()&&!dockArea(x,z)&&!natural(old))continue;
    if(!old.isAir()&&!old.canBeReplaced()&&!natural(old)&&!wallColumn(z))continue;
    if(!expected.isAir()&&old.isAir()&&expected.isCollisionShapeFullBlock(l,p)&&!l.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,new net.minecraft.world.phys.AABB(p)).isEmpty())continue;
    l.setBlock(p,expected,2);
   }
  }}
 static boolean natural(BlockState s){return s.is(Blocks.STONE)||s.is(Blocks.BASALT)||s.is(Blocks.BLACKSTONE)||s.is(Blocks.LADDER)||s.is(Blocks.WATER)||s.is(Blocks.LAVA)||s.is(Pre07Fluids.STYX_BLOCK.get())||s.is(Pre07Fluids.ELYSIUM_BLOCK.get())||UnderworldBlocks.BY_NAME.values().stream().anyMatch(b->s.is(b.get()));}
 public static void repairNow(ServerLevel l,BlockPos p){var cp=new ChunkPos(p);if(!chunkInside(cp.x,cp.z)||paused(l,cp.toLong()))return;var c=l.getChunk(cp.x,cp.z);paint(l,c);repairColumns(l,c,0,256);}
 public static void prepareCorridor(ServerLevel l,BlockPos p){var cp=new ChunkPos(p);if(!paused(l,cp.toLong())&&repairedCorridor.add(cp.toLong()))repairNow(l,p);}
 private static void set(LevelChunk c,int x,int y,int z,BlockState s){if(!inside(x,z))return;var p=new BlockPos(x,y,z);if(c.getBlockState(p).getBlock() instanceof ElysianGateBlock||c.getBlockState(p).equals(s))return;c.setBlockState(p,s,false);}
 private static void paint(ServerLevel l,LevelChunk c){paintStep(l,c,256);}
 private static boolean paintStep(ServerLevel l,LevelChunk c,int columns){var cp=c.getPos();if(!chunkInside(cp.x,cp.z))return true;long key=cp.toLong();if(c.getBlockState(marker(cp)).is(Blocks.CRYING_OBSIDIAN)){paintProgress.remove(key);return true;}int start=paintProgress.getOrDefault(key,0);
 if(start==0){
  var registry=l.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME);
  var holders=new java.util.ArrayList<net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome>>();for(String b:BIOMES)holders.add(registry.getHolderOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",b))));
  c.fillBiomesFromNoise((qx,qy,qz,sampler)->holders.get(region(qx*4+2,qz*4+2)),l.getChunkSource().randomState().sampler());
  }
  int end=Math.min(256,start+columns);for(int index=start;index<end;index++){int x=cp.getMinBlockX()+index%16,z=cp.getMinBlockZ()+index/16;var trials=UnderworldTrials.get(l);column(x,z,(a,b,d,state)->{if(!trials.protectedCell(new BlockPos(a,b,d))&&!UnderworldJourney.protectedHome(l,new BlockPos(a,b,d)))set(c,a,b,d,state);});}
  c.setUnsaved(true);if(end<256){paintProgress.put(key,end);return false;}paintProgress.remove(key);
  for(var entry:treePlan(cp).entrySet()){var q=entry.getKey();var existing=c.getBlockState(q);if(!UnderworldTrials.get(l).protectedCell(q)&&!UnderworldJourney.protectedHome(l,q)&&(existing.isAir()||existing.canBeReplaced()||existing.getBlock() instanceof BushBlock))set(c,q.getX(),q.getY(),q.getZ(),entry.getValue());}
  c.setBlockState(marker(cp),Blocks.CRYING_OBSIDIAN.defaultBlockState(),false);c.setUnsaved(true);resync.put(cp.toLong(),l.getGameTime()+10);return true;
 }
 @FunctionalInterface private interface Sink{void set(int x,int y,int z,BlockState state);}
 private static void column(int x,int z,Sink sink){
   if(!inside(x,z))return;int r=region(x,z),h=surface(x,z);boolean wet=river(x,z),pit=pit(x,z),lava=lava(x,z),sand=sand(x,z);
   var soil=UnderworldBlocks.get(UnderworldBlocks.SOILS[r]+"_soil").defaultBlockState();var grass=UnderworldBlocks.get(UnderworldBlocks.SOILS[r]+"_grass").defaultBlockState();var sandState=UnderworldBlocks.get(UnderworldBlocks.SOILS[r]+"_sand").defaultBlockState();
   for(int y=45;y<=Math.max(h,WATER);y++){
    BlockState state=y<h-3?(r==3?Blocks.BASALT:Blocks.STONE).defaultBlockState():y<h?soil:y==h?(pit||lava?Blocks.BLACKSTONE.defaultBlockState():sand?sandState:borderRock(x,z)?(r==3?Blocks.BASALT:Blocks.STONE).defaultBlockState():grass):wet?(r==4?Pre07Fluids.ELYSIUM_BLOCK.get().defaultBlockState():Pre07Fluids.STYX_BLOCK.get().defaultBlockState()):lava&&y<=h+2?Blocks.LAVA.defaultBlockState():Blocks.AIR.defaultBlockState();sink.set(x,y,z,state);
   }
   if(trialArea(x,z))for(int y=h+1;y<=100;y++)sink.set(x,y,z,Blocks.AIR.defaultBlockState());
   if(!wet&&shore(x,z)>=0&&shore(x,z)<14&&!wallColumn(z)&&!dockArea(x,z)&&!trialArea(x,z)){for(int y=h+1;y<=76;y++)sink.set(x,y,z,Blocks.AIR.defaultBlockState());}
   if(lava){for(int y=h+1;y<=h+2;y++)sink.set(x,y,z,Blocks.LAVA.defaultBlockState());}
   else if(pit){var fire=UnderworldBlocks.HELLFIRE.get().defaultBlockState();int pairs=1+Math.floorMod(hash(x,z),3);for(int n=0;n<pairs;n++){sink.set(x,h+1+2*n,z,fire);sink.set(x,h+2+2*n,z,fire.setValue(UnderworldHellfire.HALF,net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));}}
   else if(!wet&&!sand&&!protectedArea(x,z)&&!borderRock(x,z)){
    if(flowerSite(x,z)&&Math.floorMod(hash(x,z),100)<10){var f=UnderworldBlocks.get("fire_flower").defaultBlockState();sink.set(x,h+1,z,f);sink.set(x,h+2,z,f.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF,net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));}
    else if(Math.floorMod(hash(x,z),100)<(r==4?36:r==3?4:19))sink.set(x,h+1,z,UnderworldBlocks.get(FLORA[r][Math.floorMod(hash(z,x),FLORA[r].length)]).defaultBlockState());
   }
   // Shoreline deposits, not a random underground ore field.
   if(r==4&&!wet&&!island(x,z)&&!protectedArea(x,z)&&shore(x,z)>=0&&shore(x,z)<9&&Math.floorMod(hash(x,z),100)<6)sink.set(x,h-1,z,UnderworldBlocks.get("elysian_iron_ore").defaultBlockState());
   // Finite, mineable architectural border. Pillars, inset panels and cornices.
   for(int border:BORDERS)if(Math.abs(z-border)<=1){var gate=gate(border);int dx=x-gate.getX();String prefix=border==240?"asphodel":border==640?"mourning":border==1040?"tartarus":"elysian";
    if(Math.abs(dx)>3){boolean pillar=Math.floorMod(dx,11)<=1||Math.abs(dx)<=6;int base=border==GATE?Math.min(h,WATER-6):45,top=84+(pillar?2:0);for(int y=base;y<=top;y++){if(!pillar&&z!=border&&y>WATER&&y<top-1)continue;String material=y>=top-1||y==WATER+2?"wall_topper":pillar?"pillar":y>WATER+3&&y<top-2?"wall_panel":"stone_bricks";sink.set(x,y,z,UnderworldBlocks.get(prefix+"_"+material).defaultBlockState());}}
    else if(z==border){for(int y=gate.getY()+8;y<=84;y++)sink.set(x,y,z,UnderworldBlocks.get(prefix+"_"+(y>=83?"wall_topper":"wall_panel")).defaultBlockState());var g=(ElysianGateBlock)UnderworldBlocks.get("gates_of_elysium");for(int y=0;y<8;y++)sink.set(x,gate.getY()+y,z,g.part(Direction.NORTH,y*7+dx+3,false));}}
   // Both riverbanks have a boarding stop; trial side stays canonical.
   for(int i=0;i<4;i++)for(int side:new int[]{-1,1}){var dock=dock(i,side);int offset=side*(x-dock.getX());if(Math.abs(z-dock.getZ())<=2&&offset>=-9&&offset<=3){sink.set(x,WATER+1,z,UnderworldBlocks.get(UnderworldBlocks.FAMILIES[i]+"_planks").defaultBlockState());for(int y=WATER+2;y<=WATER+3;y++)if(h<y)sink.set(x,y,z,Blocks.AIR.defaultBlockState());if(z==dock.getZ()&&offset==2)sink.set(x,WATER+2,z,Blocks.BELL.defaultBlockState().setValue(BellBlock.ATTACHMENT,net.minecraft.world.level.block.state.properties.BellAttachType.FLOOR));if(Math.abs(z-dock.getZ())==2&&offset%4==0){sink.set(x,WATER+2,z,Blocks.SPRUCE_FENCE.defaultBlockState());sink.set(x,WATER+3,z,Blocks.LANTERN.defaultBlockState());}}}
   var islandDock=dock(4);int along=z-islandDock.getZ();if(Math.abs(x-islandDock.getX())<=2&&along>=-5&&along<=12){int deck=WATER+1+Math.min(4,Math.max(0,along-1));sink.set(x,deck,z,UnderworldBlocks.get("soulwood_planks").defaultBlockState());for(int y=deck+1;y<=Math.max(h+1,deck+3);y++)sink.set(x,y,z,Blocks.AIR.defaultBlockState());}
   // Ladders are canonical, including on already-painted chunks. One fixed
   // waterward deck edge, ladder climbs past the waterline to deck height.
   for(int i=0;i<=4;i++)for(int side:new int[]{-1,1}){if(i==4&&side==1)continue;var d=dock(i,side);int sx=i==4?d.getX():d.getX()-side*9,sz=i==4?d.getZ()-5:d.getZ();int lx=i==4?sx:sx-side,lz=i==4?sz-1:sz;var face=i==4?net.minecraft.core.Direction.NORTH:side>0?net.minecraft.core.Direction.WEST:net.minecraft.core.Direction.EAST;
    if((x==sx&&z==sz)||(x==lx&&z==lz))for(int y=WATER-2;y<=WATER;y++)if(y>h)sink.set(x,y,z,(r==4?Pre07Fluids.ELYSIUM_BLOCK.get():Pre07Fluids.STYX_BLOCK.get()).defaultBlockState());
    if(x==sx&&z==sz)sink.set(x,WATER+1,z,UnderworldBlocks.get(UnderworldBlocks.FAMILIES[i]+"_planks").defaultBlockState());
    if(x==lx&&z==lz){sink.set(x,WATER+1,z,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,face));sink.set(x,WATER+2,z,Blocks.AIR.defaultBlockState());sink.set(x,WATER+3,z,Blocks.AIR.defaultBlockState());}
   }

   if(r==4&&Math.abs(z-1880)<2&&Math.abs(x-center(z))>=148&&Math.abs(x-center(z))<=150){sink.set(x,h+1,z,Pre07Fluids.AMBROSIA_BLOCK.get().defaultBlockState());}
 }
 static Map<BlockPos,BlockState> canonicalColumn(int x,int z){if(Math.abs(x-home().getX())<=8&&Math.abs(z-home().getZ())<=8)return Map.of();var states=new LinkedHashMap<BlockPos,BlockState>();column(x,z,(a,b,d,state)->states.put(new BlockPos(a,b,d),state));return states;}
 /** Exact final natural column state; does not load a chunk or mutate the world. */
 public static BlockState canonical(BlockPos p){if(p.getY()<45||Math.abs(p.getX()-home().getX())<=8&&Math.abs(p.getZ()-home().getZ())<=8)return null;BlockState[] expected={null};column(p.getX(),p.getZ(),(x,y,z,state)->{if(y==p.getY())expected[0]=state;});return expected[0];}
 public static void clearRuntimeQueues(){queued.clear();resync.clear();paintProgress.clear();nextScan.clear();miningUntil.clear();repairProgress.clear();repairedCorridor.clear();repairCursor=0;UnderworldTerrainRepairs.clearRuntime();}
 public static Map<BlockPos,BlockState> treePlan(ChunkPos cp){
  int x=cp.getMinBlockX()+7+Math.floorMod(hash(cp.x,cp.z),3),z=cp.getMinBlockZ()+7+Math.floorMod(hash(cp.z,cp.x),3),r=region(x,z),h=surface(x,z);
  if(borderRock(x,z)||!treeColumn(x,z,r)||Math.floorMod(hash(x,z),100)>=(r==4?58:r==3?25:42))return Map.of();
  var plan=UnderworldSapling.plan(new BlockPos(x,h+1,z),UnderworldBlocks.FAMILIES[r],RandomSource.create(hash(x,z)),true);
  for(var q:plan.keySet())if(!treeColumn(q.getX(),q.getZ(),r)||q.getY()<=surface(q.getX(),q.getZ())||q.getX()>>4!=cp.x||q.getZ()>>4!=cp.z)return Map.of();return plan;
 }
 // Repair river holes without overwriting player-built blocks or trial snapshots.
 private static void repairWater(ServerLevel l,LevelChunk c){var cp=c.getPos();boolean changed=false;int budget=128;for(int x=cp.getMinBlockX();x<=cp.getMaxBlockX()&&budget>0;x++)for(int z=cp.getMinBlockZ();z<=cp.getMaxBlockZ()&&budget>0;z++){if(!inside(x,z))continue;if(pit(x,z)){int h=surface(x,z),pairs=1+Math.floorMod(hash(x,z),3);var fire=UnderworldBlocks.HELLFIRE.get().defaultBlockState();for(int n=0;n<pairs;n++){for(int half=0;half<2;half++){var q=new BlockPos(x,h+1+n*2+half,z);if(budget>0&&c.getBlockState(q).isAir()){budget--;c.setBlockState(q,half==0?fire:fire.setValue(UnderworldHellfire.HALF,net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER),false);changed=true;}}}continue;}if(!river(x,z))continue;int h=surface(x,z);var fluid=region(x,z)==4?Pre07Fluids.ELYSIUM_BLOCK.get().defaultBlockState():Pre07Fluids.STYX_BLOCK.get().defaultBlockState();for(int y=h+1;y<=WATER;y++){var p=new BlockPos(x,y,z);if(budget>0&&c.getBlockState(p).isAir()){budget--;c.setBlockState(p,fluid,false);changed=true;}}}if(changed){c.setUnsaved(true);resync.put(cp.toLong(),l.getGameTime()+10);}}
 private UnderworldTerrain(){}
}
