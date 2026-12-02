package com.devaxo.templeoftheaxolotl.cosmic;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import java.util.*;

/** Lunar emission in all dimensions follows the eight-phase Overworld calendar.
 * Only crossing into a chunk queues a relight. Remaining in a chunk never scans
 * it repeatedly, even if a new moon phase starts. Never force-loads chunks.
 */
public final class MoonPhaseLights {
    private static final int[] LEVELS = {15,12,10,7,3,7,10,12};
    private static volatile int currentLight=15;
    private static volatile int currentPhase=0;
    private final Map<UUID, Arrival> lastPlayerChunk = new HashMap<>();
    private final Map<String, Integer> appliedPhase = new HashMap<>();
    private final Set<String> queuedKeys = new HashSet<>();
    private final ArrayDeque<Work> jobs = new ArrayDeque<>();
    private record Arrival(ResourceKey<Level> dimension, long chunkKey) {}
    private record Work(ResourceKey<Level> dimension, ChunkPos pos, int phase, String key) {}
    public static int level(){return currentLight;}
    private static String key(ResourceKey<Level> dimension, ChunkPos pos) {
        return dimension.location()+":"+pos.toLong();
    }
    @SubscribeEvent public void playerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel world=player.serverLevel();
        // Phase lookup is cheap; lighting work is strictly on *chunk entry*.
        currentPhase=Math.floorMod(world.getServer().overworld().getMoonPhase(),8);
        currentLight=LEVELS[currentPhase];
        ChunkPos pos=player.chunkPosition();
        Arrival now=new Arrival(world.dimension(),pos.toLong());
        Arrival previous=lastPlayerChunk.put(player.getUUID(),now);
        if (now.equals(previous))return;
        String k=key(world.dimension(),pos);
        if (!Objects.equals(appliedPhase.get(k),currentPhase) && queuedKeys.add(k))
            jobs.add(new Work(world.dimension(),pos,currentPhase,k));
    }
    @SubscribeEvent public void serverTick(ServerTickEvent.Post event) {
        // Bounded: one currently loaded chunk per tick, only when entered.
        Work work=jobs.poll();
        if(work==null)return;
        queuedKeys.remove(work.key());
        ServerLevel world=event.getServer().getLevel(work.dimension());
        if(world==null||!world.getChunkSource().hasChunk(work.pos().x,work.pos().z))return;
        // Catch phase change between queueing and processing, not a stale saved value.
        int phase=currentPhase;
        if(Objects.equals(appliedPhase.get(work.key()),phase))return;
        LevelChunk chunk=world.getChunk(work.pos().x,work.pos().z);
        BlockPos.MutableBlockPos pos=new BlockPos.MutableBlockPos();
        int changed=0;
        for(int i=0;i<chunk.getSections().length;i++) {
            LevelChunkSection section=chunk.getSections()[i];
            if(!section.maybeHas(MoonPhaseLights::isLunawood))continue;
            int y0=world.getSectionYFromSectionIndex(i)<<4;
            for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=0;y<16;y++) {
                BlockState state=section.getBlockState(x,y,z);
                if(!isLunawood(state))continue;
                pos.set(work.pos().getMinBlockX()+x,y0+y,work.pos().getMinBlockZ()+z);
                world.getLightEngine().checkBlock(pos);
                changed++;
            }
        }
        appliedPhase.put(work.key(),phase);
        if(changed>0)TempleOfTheAxolotl.LOGGER.debug("Lunawood moon-phase relight: {} phase {} level {} blocks {}",work.key(),phase,currentLight,changed);
    }
    private static boolean isLunawood(BlockState s) {
        var id=BuiltInRegistries.BLOCK.getKey(s.getBlock());
        return id.getNamespace().equals(TempleOfTheAxolotl.MODID)
            && (id.getPath().startsWith("lunawood_") || id.getPath().startsWith("stripped_lunawood_"));
    }
    @SubscribeEvent public void chunkUnload(ChunkEvent.Unload event) {
        if(!(event.getLevel() instanceof ServerLevel world))return;
        // A newly loaded chunk may need recalculation even within the same phase.
        appliedPhase.remove(key(world.dimension(),event.getChunk().getPos()));
    }
    @SubscribeEvent public void stopped(ServerStoppedEvent event) {
        lastPlayerChunk.clear();appliedPhase.clear();jobs.clear();queuedKeys.clear();
        currentLight=15;currentPhase=0;
    }
}
