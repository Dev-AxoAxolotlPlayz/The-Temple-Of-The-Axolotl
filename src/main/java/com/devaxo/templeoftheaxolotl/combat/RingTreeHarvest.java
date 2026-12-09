package com.devaxo.templeoftheaxolotl.combat;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class RingTreeHarvest {
 private static final ResourceKey<Enchantment> KEY=ResourceKey.create(Registries.ENCHANTMENT,ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","treecapitator"));
 private record Job(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,ArrayDeque<BlockPos> blocks){}
 private static final Map<UUID,Job> JOBS=new HashMap<>();
 private static boolean loaded(ServerPlayer p,BlockPos q){return p.serverLevel().hasChunk(q.getX()>>4,q.getZ()>>4);}
 private static boolean enabled(ServerPlayer p){var h=p.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(KEY).orElse(null);return RingMiningMode.treeMode(p.getMainHandItem())>0&&h!=null&&p.getMainHandItem().is(com.devaxo.templeoftheaxolotl.item.ModItems.RING_OF_THE_ONE.get())&&p.getMainHandItem().getEnchantmentLevel(h)>0;}
 private static boolean trunk(BlockState s){return s.is(BlockTags.LOGS)||s.is(net.minecraft.world.level.block.Blocks.CHORUS_PLANT)||s.is(net.minecraft.world.level.block.Blocks.CHORUS_FLOWER);}
 private static boolean canopy(BlockState s){return naturalLeaf(s)||s.is(net.minecraft.world.level.block.Blocks.NETHER_WART_BLOCK)||s.is(net.minecraft.world.level.block.Blocks.WARPED_WART_BLOCK)||s.is(net.minecraft.world.level.block.Blocks.SHROOMLIGHT);}
 private static boolean naturalLeaf(BlockState s){return s.is(BlockTags.LEAVES)&&(!s.hasProperty(BlockStateProperties.PERSISTENT)||!s.getValue(BlockStateProperties.PERSISTENT));}
 static boolean pending(ServerPlayer p){return JOBS.containsKey(p.getUUID());}
 static boolean target(ServerPlayer p,BlockState s){return enabled(p)&&trunk(s);}
 static boolean harvest(ServerPlayer p,BlockPos origin){if(!loaded(p,origin)||!enabled(p)||JOBS.containsKey(p.getUUID())||!trunk(p.serverLevel().getBlockState(origin)))return false;
  var world=p.serverLevel();
  if(com.devaxo.templeoftheaxolotl.grave.LimboRecovery.isLimbo(world)){
   var plan=com.devaxo.templeoftheaxolotl.underworld.UnderworldTerrain.treePlan(new net.minecraft.world.level.ChunkPos(origin));
   var expected=plan.get(origin);
   if(expected!=null&&expected.is(BlockTags.LOGS)&&world.getBlockState(origin).is(expected.getBlock())){
    var pending=new ArrayDeque<BlockPos>();for(var entry:plan.entrySet())if(!entry.getKey().equals(origin)&&world.getBlockState(entry.getKey()).is(entry.getValue().getBlock()))pending.add(entry.getKey());
    if(!RingVegetation.remove(p,origin))return false;
    if(!pending.isEmpty())JOBS.put(p.getUUID(),new Job(world.dimension(),pending));return true;
   }
  }
  var wood=world.getBlockState(origin).getBlock();Set<BlockPos> logs=new LinkedHashSet<>(),seen=new HashSet<>();ArrayDeque<BlockPos> scan=new ArrayDeque<>();scan.add(origin.immutable());seen.add(origin.immutable());
  while(!scan.isEmpty()&&logs.size()<=512){var q=scan.remove();if(!loaded(p,q)||!(world.getBlockState(q).is(wood)||(wood==net.minecraft.world.level.block.Blocks.CHORUS_PLANT||wood==net.minecraft.world.level.block.Blocks.CHORUS_FLOWER)&&trunk(world.getBlockState(q))&&!world.getBlockState(q).is(BlockTags.LOGS)))continue;logs.add(q);for(int x=-1;x<=1;x++)for(int y=-1;y<=1;y++)for(int z=-1;z<=1;z++){if(x==0&&y==0&&z==0)continue;var n=q.offset(x,y,z);if(Math.abs(n.getX()-origin.getX())<=12&&Math.abs(n.getZ()-origin.getZ())<=12&&Math.abs(n.getY()-origin.getY())<=48&&seen.add(n))scan.add(n);}}
  if(logs.size()>512)return false;
  // Natural non-persistent foliage, six-block leaf distance; never harvest player-persistent leaves.
  Set<BlockPos> leaves=new LinkedHashSet<>();ArrayDeque<BlockPos> frontier=new ArrayDeque<>(logs);Set<BlockPos> visited=new HashSet<>(logs);
  for(int distance=0;distance<6&&!frontier.isEmpty();distance++){int size=frontier.size();for(int i=0;i<size;i++){var q=frontier.remove();for(Direction dir:Direction.values()){var n=q.relative(dir);if(!visited.add(n)||!loaded(p,n)||!canopy(world.getBlockState(n)))continue;leaves.add(n);frontier.add(n);if(leaves.size()>4096)return false;}}}
  if(!RingVegetation.remove(p,origin))return false;
  ArrayDeque<BlockPos> pending=new ArrayDeque<>(leaves);logs.remove(origin);pending.addAll(logs);if(!pending.isEmpty())JOBS.put(p.getUUID(),new Job(world.dimension(),pending));return true;
 }
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p))return;Job job=JOBS.get(p.getUUID());if(job==null)return;if(!p.isAlive()||!enabled(p)||!p.level().dimension().equals(job.dimension())){JOBS.remove(p.getUUID());return;}for(int i=0;i<48&&!job.blocks().isEmpty();i++){var q=job.blocks().remove();if(!loaded(p,q))continue;var state=p.serverLevel().getBlockState(q);if(trunk(state)||canopy(state)||com.devaxo.templeoftheaxolotl.grave.LimboRecovery.isLimbo(p.level())&&com.devaxo.templeoftheaxolotl.underworld.UnderworldTerrain.treePlan(new net.minecraft.world.level.ChunkPos(q)).containsKey(q)){if(RingVegetation.remove(p,q))RingBoomerangCombat.treeBreak(p);}}if(job.blocks().isEmpty())JOBS.remove(p.getUUID());}
 @SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e){JOBS.remove(e.getEntity().getUUID());}
}
