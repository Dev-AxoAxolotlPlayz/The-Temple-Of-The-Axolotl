package com.devaxo.templeoftheaxolotl.grave;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
/** Overworld drop queue, independent of the player and dimension chunk loading. */
public final class LimboDrops extends SavedData {
 private final List<CompoundTag> pending=new ArrayList<>();
 public static LimboDrops get(ServerLevel l){return l.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(LimboDrops::new,LimboDrops::load),"tota_limbo_pending_drops");}
 public static LimboDrops load(CompoundTag n,HolderLookup.Provider r){var out=new LimboDrops();var list=n.getList("pending",Tag.TAG_COMPOUND);for(int i=0;i<list.size();i++)out.pending.add(list.getCompound(i));return out;}
 @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider r){var list=new ListTag();for(var record:pending)list.add(record.copy());n.put("pending",list);return n;}
 public void enqueue(BlockPos pos,ListTag stacks,int xp){var n=new CompoundTag();n.putLong("pos",pos.asLong());n.put("items",stacks.copy());n.putInt("xp",xp);pending.add(n);setDirty();}
 public void tick(ServerLevel world){for(var it=pending.iterator();it.hasNext();){var n=it.next();var pos=BlockPos.of(n.getLong("pos"));if(!world.hasChunk(pos.getX()>>4,pos.getZ()>>4))continue;var items=n.getList("items",Tag.TAG_COMPOUND);var remaining=new ListTag();for(int i=0;i<items.size();i++){var raw=items.getCompound(i);var stack=ItemStack.parseOptional(world.registryAccess(),raw);if(stack.isEmpty()){remaining.add(raw.copy());continue;}var drop=new ItemEntity(world,pos.getX()+.5,pos.getY()+.25,pos.getZ()+.5,stack);drop.setDefaultPickUpDelay();if(!world.addFreshEntity(drop))remaining.add(raw.copy());}n.put("items",remaining);if(n.getInt("xp")>0){ExperienceOrb.award(world,Vec3.atCenterOf(pos),n.getInt("xp"));n.putInt("xp",0);}if(remaining.isEmpty())it.remove();setDirty();}}
}
