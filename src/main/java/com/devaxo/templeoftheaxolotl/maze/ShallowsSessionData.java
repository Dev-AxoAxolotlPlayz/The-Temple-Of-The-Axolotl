package com.devaxo.templeoftheaxolotl.maze;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
public final class ShallowsSessionData extends SavedData {
 private final Set<Long> entrances=new HashSet<>();
 private long generation;public long generation(){return generation;}public boolean active(){return !entrances.isEmpty();}
 public static ShallowsSessionData get(MinecraftServer s){return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(ShallowsSessionData::new,ShallowsSessionData::load),"tota_shallows_session");}
 private static ShallowsSessionData load(CompoundTag tag,HolderLookup.Provider registries){var data=new ShallowsSessionData();data.generation=tag.getLong("generation");for(long p:tag.getLongArray("entrances"))data.entrances.add(p);return data;}
 @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider registries){tag.putLong("generation",generation);tag.putLongArray("entrances",entrances.stream().mapToLong(Long::longValue).toArray());return tag;}
 public void add(BlockPos p){if(entrances.isEmpty())generation++;if(entrances.add(p.asLong()))setDirty();}
 public void recoverLegacy(BlockPos p){if(entrances.add(p.asLong()))setDirty();}
 public Set<BlockPos> positions(){var out=new HashSet<BlockPos>();for(long p:entrances)out.add(BlockPos.of(p));return out;}
 public void clear(){entrances.clear();setDirty();}
}
