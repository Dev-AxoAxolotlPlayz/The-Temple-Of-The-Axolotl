package com.devaxo.templeoftheaxolotl.reef;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.SavedData;
public final class VirtualNoodleDocks extends SavedData {
 public record Dock(UUID owner,ResourceLocation dimension,BlockPos pos){}
 private final Map<UUID,Dock> docks=new HashMap<>();
 public static VirtualNoodleDocks get(ServerLevel l){return l.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(VirtualNoodleDocks::new,VirtualNoodleDocks::load),"tota_virtual_noodle_docks_h10");}
 public Dock find(UUID id){return docks.get(id);}
 public boolean assign(UUID id,UUID owner,ServerLevel l,BlockPos p){if(docks.containsKey(id)||docks.values().stream().anyMatch(d->d.dimension().equals(l.dimension().location())&&d.pos().equals(p)))return false;docks.put(id,new Dock(owner,l.dimension().location(),p.immutable()));setDirty();return true;}
 public boolean matches(UUID id,UUID owner,ServerLevel l,BlockPos p){return id!=null&&owner!=null&&new Dock(owner,l.dimension().location(),p).equals(docks.get(id));}
 public boolean release(UUID id,UUID owner,ServerLevel l,BlockPos p){if(!matches(id,owner,l,p))return false;docks.remove(id);setDirty();return true;}
 private static VirtualNoodleDocks load(CompoundTag t,HolderLookup.Provider r){var result=new VirtualNoodleDocks();for(var element:t.getList("Docks",Tag.TAG_COMPOUND)){var n=(CompoundTag)element;var dim=ResourceLocation.tryParse(n.getString("Dimension"));if(dim!=null&&n.hasUUID("Noodle")&&n.hasUUID("Owner"))result.docks.putIfAbsent(n.getUUID("Noodle"),new Dock(n.getUUID("Owner"),dim,BlockPos.of(n.getLong("Pos"))));}return result;}
 @Override public CompoundTag save(CompoundTag t,HolderLookup.Provider r){var list=new ListTag();docks.forEach((id,d)->{var n=new CompoundTag();n.putUUID("Noodle",id);n.putUUID("Owner",d.owner());n.putString("Dimension",d.dimension().toString());n.putLong("Pos",d.pos().asLong());list.add(n);});t.put("Docks",list);return t;}
}