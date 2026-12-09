package com.devaxo.templeoftheaxolotl.compass;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
/** Deliberate structure-first lookup; blacklist is local to a search, never a global block index. */
public final class SpecialDestinationSearch {
 private record Candidate(BlockPos pos,Holder<Structure> structure){}
 public static BlockPos find(ServerPlayer p,String key){var level=p.serverLevel();boolean abyss=level.dimension().equals(com.devaxo.templeoftheaxolotl.abyss.AbyssTrialEvents.ABYSS);if(!abyss&&!level.dimension().equals(Level.OVERWORLD))return null;
  List<String> names=switch(key){case "@Active Temple Portal"->abyss?List.of():List.of("tota_thetemple");case "@Active Shallows Portal"->abyss?List.of():List.of("shallows_ruin");case "@Unclaimed Lore Block"->abyss?List.of("merolotl_village","atlantean_village","galleon_wreck","submarine_wreck","sandy_treedome"):List.of("tota_lore_ruins");default->List.of();};
  var registry=level.registryAccess().registryOrThrow(Registries.STRUCTURE);List<Holder<Structure>> holders=new ArrayList<>();for(String name:names)registry.getHolder(net.minecraft.resources.ResourceKey.create(Registries.STRUCTURE,ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",name))).ifPresent(holders::add);if(holders.isEmpty())return null;
  var origin=p.blockPosition();var found=new HashSet<Candidate>();var gen=level.getChunkSource().getGenerator();
  // Probe a small number of alternate origins to escape a consumed closest structure.
  for(int radius:new int[]{0,256,768,1536}){int directions=radius==0?1:8;for(int i=0;i<directions;i++){double angle=2*Math.PI*i/directions;var probe=origin.offset((int)(radius*Math.cos(angle)),0,(int)(radius*Math.sin(angle)));var nearest=gen.findNearestMapStructure(level,HolderSet.direct(holders),probe,64,false);if(nearest!=null)found.add(new Candidate(nearest.getFirst(),nearest.getSecond()));}}
  BlockPos jelly=null;if(abyss&&key.equals("@Unclaimed Lore Block"))for(var candidate:com.devaxo.templeoftheaxolotl.abyss.AbyssWorldDecorations.loreJellyfishCandidates(origin,1024)){if(!level.hasChunk(candidate.getX()>>4,candidate.getZ()>>4))continue;if(level.getBlockState(candidate).is(ModBlocks.ABYSSAL_LORE_BLOCK.get())){jelly=candidate;break;}}
  var sorted=found.stream().sorted(Comparator.comparingDouble(c->c.pos().distSqr(origin))).toList();int checks=0;
  for(var c:sorted){if(checks++>=12)break;if(key.equals("@Active Temple Portal")&&TemplePortalRegistry.get(level).isConsumed(c.pos()))continue;
   var chunk=level.getChunkAt(c.pos());var start=level.structureManager().getStartForStructure(SectionPos.of(c.pos()),c.structure().value(),chunk);if(start==null||!start.isValid())continue;var box=start.getBoundingBox();
   int minX=box.minX(),minZ=box.minZ(),maxX=box.maxX(),maxZ=box.maxZ();if((long)(maxX-minX+1)*(maxZ-minZ+1)>20000)continue;
   // Load only candidate footprint chunks. The exact block state, not a generation prediction, is authoritative.
   for(int cx=minX>>4;cx<=maxX>>4;cx++)for(int cz=minZ>>4;cz<=maxZ>>4;cz++)level.getChunk(cx,cz);
   BlockPos best=null;double distance=Double.MAX_VALUE;for(var pos:BlockPos.betweenClosed(new BlockPos(minX,Math.max(level.getMinBuildHeight(),box.minY()),minZ),new BlockPos(maxX,Math.min(level.getMaxBuildHeight()-1,box.maxY()),maxZ))){var state=level.getBlockState(pos);boolean valid=switch(key){case "@Active Temple Portal"->state.is(ModBlocks.TEMPLE_PORTAL.get())&&!TemplePortalRegistry.get(level).isConsumedExact(pos);case "@Active Shallows Portal"->state.is(ModBlocks.SHALLOWS_PORTAL.get());case "@Unclaimed Lore Block"->state.is(ModBlocks.ABYSSAL_LORE_BLOCK.get())||(!abyss&&state.is(ModBlocks.LORE_BLOCK.get()));default->false;};if(valid&&pos.distSqr(origin)<distance){best=pos.immutable();distance=pos.distSqr(origin);}}
   if(best!=null)return jelly!=null&&jelly.distSqr(origin)<best.distSqr(origin)?jelly:best;
  }return jelly;
 }
}
