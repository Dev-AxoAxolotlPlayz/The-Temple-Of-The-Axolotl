package com.devaxo.templeoftheaxolotl.grave;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
/** Dimension-local server-only record; item stacks retain their full component encoding. */
public final class GraveLedger extends SavedData {
 private final Map<Long,CompoundTag> records=new HashMap<>();
 public static GraveLedger get(ServerLevel level){return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(GraveLedger::new,GraveLedger::load),"tota_pearlescent_graves_v1");}
 public static GraveLedger load(CompoundTag tag,HolderLookup.Provider registries){var ledger=new GraveLedger();var list=tag.getList("graves",Tag.TAG_COMPOUND);for(int i=0;i<list.size();i++){var record=list.getCompound(i);if(record.hasUUID("id")&&record.hasUUID("owner"))ledger.records.put(record.getLong("pos"),record);}return ledger;}
 @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider registries){var list=new ListTag();for(var value:records.values())list.add(value.copy());tag.put("graves",list);return tag;}
 public CompoundTag at(BlockPos pos){return records.get(pos.asLong());}
 public void add(BlockPos pos,CompoundTag record){records.put(pos.asLong(),record);setDirty();}
 public void remove(BlockPos pos){records.remove(pos.asLong());setDirty();}
 public Collection<CompoundTag> all(){return List.copyOf(records.values());}
 public Collection<CompoundTag> owned(UUID owner){return records.values().stream().filter(v->v.getUUID("owner").equals(owner)).toList();}
}
