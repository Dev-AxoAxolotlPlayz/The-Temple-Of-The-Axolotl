package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import java.util.*;

/** Only the directly-attached workstation assembly is chunkloaded, never a whole frequency. */
public final class ReefChunkTickets {
    private ReefChunkTickets() {}
    private static final TicketController TICKETS = new TicketController(
            ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "divine_cluster"),
            // On restart remove stale tickets; they are re-established when the workstation ticks.
            (level, helper) -> { for (BlockPos owner : java.util.List.copyOf(helper.getBlockTickets().keySet())) helper.removeAllTickets(owner); });
    public static void register(RegisterTicketControllersEvent event) { event.register(TICKETS); }

    private static final Map<ServerLevel, Map<BlockPos, Set<Long>>> ACTIVE = new java.util.WeakHashMap<>();
    public static void update(ServerLevel level, OowooConduitBlockEntity conduit, boolean powered) {
        BlockPos owner = conduit.getBlockPos();
        Set<Long> wanted = new HashSet<>();
        if (powered && conduit.hasDivineCluster()) {
            wanted.add(new ChunkPos(owner).toLong());
            // Only discover loaded chunks. Never force an unbounded distant cable graph.
            for (BlockPos p : conduit.network().cables().keySet()) {
                if (wanted.size() >= 64) break;
                wanted.add(new ChunkPos(p).toLong());
            }
            for (BlockPos p : conduit.network().reefs()) {
                if (wanted.size() >= 64) break;
                wanted.add(new ChunkPos(p).toLong());
            }
            for (BlockPos p : conduit.network().workstations()) {
                if (wanted.size() >= 64) break;
                wanted.add(new ChunkPos(p).toLong());
            }
        }
        Map<BlockPos, Set<Long>> tracked = ACTIVE.computeIfAbsent(level, l -> new HashMap<>());
        Set<Long> previous = tracked.getOrDefault(owner, Set.of());
        for (long chunk : previous) if (!wanted.contains(chunk)) {
            ChunkPos cp = new ChunkPos(chunk); TICKETS.forceChunk(level, owner, cp.x, cp.z, false, true);
        }
        for (long chunk : wanted) if (!previous.contains(chunk)) {
            ChunkPos cp = new ChunkPos(chunk); TICKETS.forceChunk(level, owner, cp.x, cp.z, true, true);
        }
        if (wanted.isEmpty()) tracked.remove(owner);
        else tracked.put(owner.immutable(), wanted);
    }
    public static void release(ServerLevel level, BlockPos owner) {
        Map<BlockPos, Set<Long>> state = ACTIVE.get(level);
        if (state == null) return;
        Set<Long> chunks = state.remove(owner);
        if (chunks == null) return;
        for (long chunk : chunks) { ChunkPos cp = new ChunkPos(chunk); TICKETS.forceChunk(level, owner, cp.x, cp.z, false, true); }
    }
}
