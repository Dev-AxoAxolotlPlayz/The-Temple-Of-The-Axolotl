package com.devaxo.templeoftheaxolotl.underworld;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import com.devaxo.templeoftheaxolotl.grave.LimboRecovery;
/** AxoVinci: persistent, bounded restoration of canonical natural trees. */
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class UnderworldRestoration extends SavedData {
 private final Map<Long,Long> due=new LinkedHashMap<>();
 private static UnderworldRestoration get(ServerLevel l){return l.getDataStorage().computeIfAbsent(new SavedData.Factory<>(UnderworldRestoration::new,UnderworldRestoration::load),"tota_underworld_axovinci_v2");}
 private static UnderworldRestoration load(CompoundTag t,HolderLookup.Provider p){var d=new UnderworldRestoration();for(var key:t.getAllKeys())try{d.due.put(Long.parseLong(key),t.getLong(key));}catch(NumberFormatException ignored){}return d;}
 @Override public CompoundTag save(CompoundTag t,HolderLookup.Provider p){due.forEach((k,v)->t.putLong(Long.toString(k),v));return t;}
 @SubscribeEvent public static void tick(ServerTickEvent.Post e){var l=e.getServer().getLevel(LimboRecovery.DIMENSION);if(l==null||l.players().isEmpty()||com.devaxo.templeoftheaxolotl.guide.DeveloperDimensionReset.underworldPending(e.getServer()))return;
  if(l.getGameTime()%10!=0)return;
  // Strict global burst budget, even on multiplayer servers. Actual flame blocks rise above the rim.
  int columns=0, pairsBudget=24;
  for(var player:l.players()){if(UnderworldGeography.region(player.getX(),player.getZ())!=3)continue;for(int n=0;n<12&&columns<4&&pairsBudget>0;n++){int x=player.blockPosition().getX()+l.random.nextInt(81)-40,z=player.blockPosition().getZ()+l.random.nextInt(81)-40;if(!UnderworldGeography.pit(x,z)||!l.getChunkSource().hasChunk(x>>4,z>>4)||l.random.nextInt(4)!=0)continue;int h=UnderworldGeography.surface(x,z),natural=1+Math.floorMod(UnderworldGeography.hash(x,z),3),base=h+1+natural*2;int pairs=Math.min(pairsBudget,4+l.random.nextInt(5)),hold=16+l.random.nextInt(14);columns++;
   for(int i=0;i<pairs&&pairsBudget>0;i++){var pos=new BlockPos(x,base+i*2,z);if(!UnderworldHellfire.burst(l,pos,hold+(pairs-i)*2))break;pairsBudget--;l.sendParticles(ParticleTypes.FLAME,x+.5,pos.getY()+.8,z+.5,3,.3,.4,.3,.02);}
  }}
 }
}
