package com.devaxo.templeoftheaxolotl.compass;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.*;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.network.AxoliteCompassPayload;
import net.neoforged.neoforge.network.PacketDistributor;

/** Per-stack destinations; actual search and upgrade checks are server authoritative. */
public final class AxoliteCompassNavigation {
 public static final int MODULE=-1, OFFHAND=-2, AUTO=-3;
 private static final String TARGET="tota_navigation_target";
 private static final Map<ServerPlayer,Long> NEXT=new WeakHashMap<>();
 public static boolean isCompass(ItemStack s){return s.is(ModItems.TEMPLE_SEEKER.get());}
 public static ItemStack stack(ServerPlayer p,int slot){return slot==MODULE?TempleHudModules.getSlot(p,0):slot==OFFHAND?p.getOffhandItem():slot>=0&&slot<36?p.getInventory().getItem(slot):ItemStack.EMPTY;}
 private static int choose(ServerPlayer p){if(isCompass(stack(p,MODULE)))return MODULE;if(isCompass(stack(p,OFFHAND)))return OFFHAND;for(int i=0;i<36;i++)if(isCompass(stack(p,i)))return i;return AUTO;}
 public static boolean modern(ItemStack s){return s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().contains(TARGET);}
 public static String label(ItemStack s){return s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getString(TARGET);}
 public static void open(ServerPlayer p,int source){if(source==AUTO)source=choose(p);var s=stack(p,source);if(!isCompass(s))return;var data=new CompoundTag();data.putInt("source",source);data.putBoolean("upgraded",TempleSeekerItem.upgraded(s));data.putString("selected",label(s));data.putBoolean("biome",s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getBoolean("tota_navigation_biome"));var structures=new net.minecraft.nbt.ListTag();for(String key:List.of("@Home","@Active Shallows Portal","@Active Temple Portal","@Unclaimed Lore Block"))structures.add(net.minecraft.nbt.StringTag.valueOf(key));p.registryAccess().registryOrThrow(Registries.STRUCTURE).keySet().stream().map(Object::toString).sorted().forEach(k->structures.add(net.minecraft.nbt.StringTag.valueOf(k)));data.put("structures",structures);var biomes=new net.minecraft.nbt.ListTag();if(TempleSeekerItem.upgraded(s))p.registryAccess().registryOrThrow(Registries.BIOME).keySet().stream().map(Object::toString).sorted().forEach(k->biomes.add(net.minecraft.nbt.StringTag.valueOf(k)));data.put("biomes",biomes);PacketDistributor.sendToPlayer(p,new AxoliteCompassPayload.Open(data));}
 public static void locate(ServerPlayer p,int source,boolean biome,String key){var stack=stack(p,source);if(!isCompass(stack)||biome&&!TempleSeekerItem.upgraded(stack)||p.isSpectator())return;long now=p.serverLevel().getGameTime();if(NEXT.getOrDefault(p,-1L)>now)return;NEXT.put(p,now+100);var level=p.serverLevel();BlockPos result=null;
  if(!biome&&key.startsWith("@")){if(!List.of("@Home","@Active Shallows Portal","@Active Temple Portal","@Unclaimed Lore Block").contains(key))return;if(key.equals("@Home")){home(p,stack);if(source==MODULE)TempleHudModules.storeSlot(p,0,stack);else p.getInventory().setChanged();return;}result=SpecialDestinationSearch.find(p,key);}
  else {var id=ResourceLocation.tryParse(key);if(id==null)return;if(biome){var target=ResourceKey.create(Registries.BIOME,id);if(level.registryAccess().registryOrThrow(Registries.BIOME).getHolder(target).isEmpty())return;var found=level.findClosestBiome3d(h->h.is(target),p.blockPosition(),6400,32,64);if(found!=null)result=found.getFirst();}
  else{var holder=level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(ResourceKey.create(Registries.STRUCTURE,id));if(holder.isEmpty())return;var found=level.getChunkSource().getGenerator().findNearestMapStructure(level,HolderSet.direct(holder.get()),p.blockPosition(),64,false);if(found!=null)result=found.getFirst();}}
  if(result==null){p.displayClientMessage(Component.literal("No matching destination in search range."),true);return;}
  var data=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();data.putString(TARGET,key);data.putBoolean("tota_navigation_biome",biome);stack.set(DataComponents.CUSTOM_DATA,CustomData.of(data));stack.set(DataComponents.LODESTONE_TRACKER,new LodestoneTracker(Optional.of(GlobalPos.of(level.dimension(),result)),false));if(source==MODULE)TempleHudModules.storeSlot(p,0,stack);else p.getInventory().setChanged();p.displayClientMessage(Component.literal("Axolite Compass destination set."),true);
 }
 private static boolean matches(BlockState s,String key){return switch(key){case "@Active Shallows Portal"->s.is(ModBlocks.SHALLOWS_PORTAL.get());case "@Active Temple Portal"->s.is(ModBlocks.TEMPLE_PORTAL.get());case "@Unclaimed Lore Block"->s.is(ModBlocks.LORE_BLOCK.get())||s.is(ModBlocks.ABYSSAL_LORE_BLOCK.get());default->false;};}
 public static void home(ServerPlayer p,ItemStack stack){
  var level=p.serverLevel();var dimension=level.dimension();BlockPos pos=null;
  var overworld=p.getServer().overworld();var spawn=p.getRespawnDimension().equals(net.minecraft.world.level.Level.OVERWORLD)&&p.getRespawnPosition()!=null?p.getRespawnPosition():overworld.getSharedSpawnPos();
  if(dimension.equals(net.minecraft.world.level.Level.OVERWORLD))pos=spawn;
  else if(dimension.equals(net.minecraft.world.level.Level.NETHER))pos=new BlockPos(Math.floorDiv(spawn.getX(),8),spawn.getY(),Math.floorDiv(spawn.getZ(),8));
  else if(dimension.equals(com.devaxo.templeoftheaxolotl.cosmic.CosmicRealmEvents.REALM))pos=new BlockPos(0,p.getBlockY(),0);
  else if(dimension.equals(net.minecraft.world.level.Level.END))pos=new BlockPos(0,level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,0,0),0);
  var current=stack.get(DataComponents.LODESTONE_TRACKER);var desired=pos==null?Optional.<GlobalPos>empty():Optional.of(GlobalPos.of(dimension,pos));if(label(stack).equals("@Home")&&(current==null?desired.isEmpty():current.target().equals(desired)))return;
  var tag=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();tag.putString(TARGET,"@Home");tag.putBoolean("tota_navigation_biome",false);stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
  if(pos==null)stack.remove(DataComponents.LODESTONE_TRACKER);else stack.set(DataComponents.LODESTONE_TRACKER,new LodestoneTracker(Optional.of(GlobalPos.of(dimension,pos)),false));
 }
 public static void validate(ServerPlayer p,ItemStack stack){if(!isCompass(stack))return;var key=label(stack);if(key.isEmpty()||key.equals("@Home")){home(p,stack);return;}
  var tracker=stack.get(DataComponents.LODESTONE_TRACKER);var target=tracker==null?null:tracker.target().orElse(null);if(target==null){home(p,stack);return;}if(!target.dimension().equals(p.level().dimension()))return;
  var pos=target.pos();var l=p.serverLevel();boolean special=key.equals("@Active Temple Portal")||key.equals("@Active Shallows Portal")||key.equals("@Unclaimed Lore Block");
  if((special&&l.hasChunk(pos.getX()>>4,pos.getZ()>>4)&&!matches(l.getBlockState(pos),key))||(key.equals("@Active Temple Portal")&&l.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)&&TemplePortalRegistry.get(l).isConsumedExact(pos))||pos.distToCenterSqr(p.getX(),p.getY(),p.getZ())<=25){home(p,stack);}
 }
}
