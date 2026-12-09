package com.devaxo.templeoftheaxolotl.underworld;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import com.devaxo.templeoftheaxolotl.grave.LimboRecovery;
/** Restore only verified canonical blocks, never player buildings or an active trial. */

public final class UnderworldTerrainRepairs extends SavedData {
 private static final Map<Long,Integer> scanColumns=new HashMap<>();
 public static void clearRuntime(){scanColumns.clear();}
 private final LinkedHashMap<Long,Long> jobs=new LinkedHashMap<>();
 private static UnderworldTerrainRepairs get(ServerLevel l){return l.getDataStorage().computeIfAbsent(new SavedData.Factory<>(UnderworldTerrainRepairs::new,UnderworldTerrainRepairs::load),"tota_underworld_terrain_repairs_v1");}
 private static UnderworldTerrainRepairs load(CompoundTag n,HolderLookup.Provider p){var d=new UnderworldTerrainRepairs();for(var k:n.getAllKeys())try{d.jobs.put(Long.parseLong(k),n.getLong(k));}catch(NumberFormatException ignored){}return d;}
 @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider p){jobs.forEach((k,v)->n.putLong(Long.toString(k),v));return n;}
 public static void broken(BlockEvent.BreakEvent e){if(e.isCanceled()||!(e.getLevel() instanceof ServerLevel l)||!LimboRecovery.isLimbo(l))return;var p=e.getPos();var expected=UnderworldTerrain.canonical(p);if(expected==null||expected.isAir()||!e.getState().is(expected.getBlock())||expected.getBlock() instanceof ElysianGateBlock)return;if(UnderworldGeography.wallColumn(p.getZ())){String id=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(expected.getBlock()).getPath();if(id.endsWith("wall_topper")||id.endsWith("wall_panel")||id.endsWith("pillar")||id.endsWith("stone_bricks")){e.setCanceled(true);return;}}var d=get(l);d.jobs.put(p.asLong(),l.getGameTime()+600);if(expected.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)){var other=expected.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.LOWER?p.above():p.below();var state=UnderworldTerrain.canonical(other);if(state!=null&&state.is(expected.getBlock()))d.jobs.put(other.asLong(),l.getGameTime()+600);}d.setDirty();}
 static void inspect(ServerLevel l,LevelChunk c){var cp=c.getPos();int index=scanColumns.getOrDefault(cp.toLong(),0);var d=get(l);var trees=UnderworldTerrain.treePlan(cp);for(int n=0;n<4;n++){int i=(index+n)%256,x=cp.getMinBlockX()+i%16,z=cp.getMinBlockZ()+i/16;for(var e:UnderworldTerrain.canonicalColumn(x,z).entrySet()){var p=e.getKey();var expected=e.getValue();if(expected.isAir()||expected.getBlock() instanceof ElysianGateBlock||trees.containsKey(p)||!c.getBlockState(p).isAir())continue;if(d.jobs.putIfAbsent(p.asLong(),l.getGameTime()+600)==null)d.setDirty();}}scanColumns.put(cp.toLong(),(index+4)%256);if(scanColumns.size()>4096)scanColumns.keySet().removeIf(k->{var q=new net.minecraft.world.level.ChunkPos(k);return !l.getChunkSource().hasChunk(q.x,q.z);});}
 public static void tick(ServerTickEvent.Post e){var l=e.getServer().getLevel(LimboRecovery.DIMENSION);if(l==null||l.players().isEmpty()||com.devaxo.templeoftheaxolotl.guide.DeveloperDimensionReset.underworldPending(e.getServer()))return;var d=get(l);int scanned=0,written=0;var it=d.jobs.entrySet().iterator();var retry=new LinkedHashMap<Long,Long>();while(it.hasNext()&&scanned++<256&&written<64){var job=it.next();long key=job.getKey(),due=job.getValue();var p=BlockPos.of(key);it.remove();if(due>l.getGameTime()||!l.getChunkSource().hasChunk(p.getX()>>4,p.getZ()>>4)){retry.put(key,due);continue;}if(UnderworldTrials.get(l).protectedCell(p)||UnderworldJourney.protectedHome(l,p))continue;var expected=UnderworldTerrain.canonical(p);if(expected==null||expected.isAir()||expected.getBlock() instanceof ElysianGateBlock)continue;var old=l.getBlockState(p);if(old.is(expected.getBlock()))continue;if(!old.isAir()||!l.getEntitiesOfClass(LivingEntity.class,new AABB(p)).isEmpty()){retry.put(key,l.getGameTime()+100);continue;}if(expected.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)&&expected.getBlock() instanceof net.minecraft.world.level.block.DoublePlantBlock){var base=expected.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.LOWER?p:p.below();var lower=UnderworldTerrain.canonical(base);var upper=UnderworldTerrain.canonical(base.above());if(lower==null||upper==null||!lower.is(expected.getBlock())||!upper.is(expected.getBlock())||!l.getBlockState(base).isAir()||!l.getBlockState(base.above()).isAir()||!l.getEntitiesOfClass(LivingEntity.class,new AABB(base).expandTowards(0,1,0)).isEmpty()||written>62){retry.put(key,l.getGameTime()+100);continue;}l.setBlock(base,lower,2);l.setBlock(base.above(),upper,3);written+=2;}else{l.setBlock(p,expected,3);written++;}}d.jobs.putAll(retry);if(scanned>0)d.setDirty();}
}
