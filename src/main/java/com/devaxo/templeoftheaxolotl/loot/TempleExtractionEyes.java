package com.devaxo.templeoftheaxolotl.loot;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import com.devaxo.templeoftheaxolotl.maze.TempleDimensionManager;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class TempleExtractionEyes extends SavedData {
 private final Set<Long> eyes=new HashSet<>();
 private static TempleExtractionEyes get(ServerLevel l){return l.getDataStorage().computeIfAbsent(new SavedData.Factory<>(TempleExtractionEyes::new,TempleExtractionEyes::load),"tota_extraction_eyes");}
 private static TempleExtractionEyes load(CompoundTag tag,HolderLookup.Provider r){var s=new TempleExtractionEyes();for(long pos:tag.getLongArray("eyes"))s.eyes.add(pos);return s;}
 @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider r){tag.putLongArray("eyes",eyes.stream().mapToLong(Long::longValue).toArray());return tag;}
 public static void clear(ServerLevel l){var s=get(l);s.eyes.clear();s.setDirty();}
 public static void register(ServerLevel l,BlockPos pos){if(!l.dimension().equals(TempleDimensionManager.TEMPLE_DIMENSION))return;var s=get(l);s.eyes.add(pos.asLong());s.setDirty();}
 @SubscribeEvent public static void click(PlayerInteractEvent.RightClickBlock e){if(!(e.getEntity() instanceof ServerPlayer p)||!p.serverLevel().dimension().equals(TempleDimensionManager.TEMPLE_DIMENSION))return;var l=p.serverLevel();var state=l.getBlockState(e.getPos());if(!state.is(Blocks.REDSTONE_LAMP)||!state.getValue(BlockStateProperties.LIT)||!get(l).eyes.contains(e.getPos().asLong()))return;
 if(!com.devaxo.templeoftheaxolotl.loot.WorldLoot.temple(p))return;
 e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);DungeonRewardDevCommands.successfulExtraction(p,false);
 }
}
