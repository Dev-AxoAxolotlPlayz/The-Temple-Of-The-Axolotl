package com.devaxo.templeoftheaxolotl.worldgen;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Celestial Palace proof-of-concept: one seed block loads the first .nbt section.
 * Each section embeds a LOAD-mode structure block referencing the NEXT section.
 * We follow that marker ourselves, on the server tick, so redstone recursion and
 * dozens of nested structure loads never run within a single tick.
 *
 * This is intentionally an isolated testing overlay, NOT yet dimension worldgen.
 */
public final class CelestialPalaceBuilder {
    public static final int WIDTH = 272, HEIGHT = 100, LENGTH = 224, TILE = 32, SECTIONS = 252;
    private static final String PREFIX = TempleOfTheAxolotl.MODID + ":celestial_palace/piece_";
    private static final String FIRST = PREFIX + "x00_z00_y00";
    private static final List<Job> JOBS = new ArrayList<>();
    private CelestialPalaceBuilder() {}

    private record Placed(BlockPos start, Vec3i size) {}

    private static final class Job {
        final ServerLevel level;
        final BlockPos palaceOrigin;
        final Set<String> names = new HashSet<>();
        final List<Placed> placed = new ArrayList<>();
        BlockPos nextPos;
        String nextName;
        int cursor, repairs;
        boolean fixing;
        Job(ServerLevel level, BlockPos palaceOrigin) {
            this.level = level;
            this.palaceOrigin = palaceOrigin;
            this.nextPos = palaceOrigin;
            this.nextName = FIRST;
        }
    }

    public static boolean begin(ServerLevel level, BlockPos placedSeed) {
        BlockPos origin = placedSeed.offset(-136, 0, -112);
        if (origin.getY() < level.getMinBuildHeight()
                || origin.getY() + HEIGHT > level.getMaxBuildHeight()) {
            TempleOfTheAxolotl.LOGGER.error("Celestial Palace: need 100 vertical blocks above seed at {}", placedSeed);
            return false;
        }
        if (JOBS.stream().anyMatch(j -> j.level.getServer() == level.getServer())) {
            TempleOfTheAxolotl.LOGGER.warn("A palace construction is already active on this server: {}", origin);
            return false;
        }
        JOBS.add(new Job(level, origin));
        TempleOfTheAxolotl.LOGGER.info("Celestial Palace unfolding initiated, origin={} dimension={}",
                origin, level.dimension().location());
        return true;
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        // One section per live build per server tick. Don't generate all 252 templates at once.
        Iterator<Job> it = JOBS.iterator();
        while (it.hasNext()) {
            Job job = it.next();
            if (job.level.getServer() != event.getServer()) continue;
            try {
                if (!job.fixing) {
                    if (job.nextName == null) {
                        job.fixing = true;
                        job.repairs = 0;
                    } else {
                        placeNext(job);
                    }
                } else {
                    if (job.repairs < job.placed.size()) {
                        Placed placed = job.placed.get(job.repairs++);
                        fixConnections(job.level, placed.start(), placed.size());
                    } else {
                        TempleOfTheAxolotl.LOGGER.info(
                                "Celestial Palace complete: {} NBT sections, {} at {}",
                                job.cursor, job.level.dimension().location(), job.palaceOrigin);
                        it.remove();
                    }
                }
            } catch (Exception ex) {
                TempleOfTheAxolotl.LOGGER.error("Celestial Palace build stopped safely after "
                        + job.cursor + " sections at " + job.palaceOrigin, ex);
                it.remove();
            }
        }
    }

    /** Called on shutdown to prevent retaining level references across an integrated-server restart. */
    @SubscribeEvent
    public static void shutdown(ServerStoppedEvent event) {
        JOBS.removeIf(job -> job.level.getServer() == event.getServer());
    }

    private static void placeNext(Job job) {
        String name = job.nextName;
        BlockPos at = job.nextPos;
        if (!name.startsWith(PREFIX) || !name.matches("[a-z0-9_:/.-]+")
                || !job.names.add(name) || job.cursor >= SECTIONS) {
            throw new IllegalStateException("Refusing invalid or cyclic nested palace section: " + name);
        }
        ResourceLocation id = ResourceLocation.parse(name);
        StructureTemplate template = job.level.getStructureManager().get(id)
                .orElseThrow(() -> new IllegalStateException("Missing palace NBT: " + id));
        Vec3i size = template.getSize();
        if (size.getX() < 1 || size.getY() < 1 || size.getZ() < 1
                || size.getX() > TILE || size.getY() > TILE || size.getZ() > TILE) {
            throw new IllegalStateException("Invalid section size " + id + ": " + size);
        }
        BlockPos max = at.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1);
        // Embedded child pointers must never escape the original 272 x 224 x 100 palace volume.
        if (at.getX() < job.palaceOrigin.getX() || at.getY() < job.palaceOrigin.getY()
                || at.getZ() < job.palaceOrigin.getZ()
                || max.getX() >= job.palaceOrigin.getX() + WIDTH
                || max.getY() >= job.palaceOrigin.getY() + HEIGHT
                || max.getZ() >= job.palaceOrigin.getZ() + LENGTH) {
            throw new IllegalStateException("Escaping palace construction boundary: " + id + " at " + at);
        }

        // Force generation of touched chunks only when each slice is needed, never all chunks simultaneously.
        for (int cx = at.getX() >> 4; cx <= max.getX() >> 4; cx++) {
            for (int cz = at.getZ() >> 4; cz <= max.getZ() >> 4; cz++) {
                job.level.getChunk(cx, cz);
            }
        }
        // The Realm palace sits on a raised cosmic foundation, assembled in tile-sized
        // batches rather than terraforming 272x224 columns in a single tick.
        if (at.getY() == job.palaceOrigin.getY()
                && job.level.dimension().equals(com.devaxo.templeoftheaxolotl.cosmic.CosmicRealmEvents.REALM)) {
            BlockState support=com.devaxo.templeoftheaxolotl.cosmic.CosmicFloraBlocks
                    .get("cosmic_sandstone").get().defaultBlockState();
            for(int x=at.getX();x<=max.getX();x++)for(int z=at.getZ();z<=max.getZ();z++) {
                for(int y=at.getY()-1;y>=at.getY()-12;y--) {
                    BlockPos below=new BlockPos(x,y,z);
                    if(!job.level.getBlockState(below).isAir())break;
                    job.level.setBlock(below,support,Block.UPDATE_ALL);
                }
            }
        }
        StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true);
        if (!template.placeInWorld(job.level, at, at, settings, job.level.random, Block.UPDATE_ALL)) {
            throw new IllegalStateException("Structure placement failed: " + id);
        }

        job.cursor++;
        job.placed.add(new Placed(at, size));
        job.nextName = null;
        job.nextPos = null;

        // Read the physical LOAD-mode structure block embedded in this NBT.
        // Its relative offset/name specifies the *next* piece. Delete it after discovery.
        BlockPos found = null;
        String newName = null;
        BlockPos newOrigin = null;
        for (BlockPos p : BlockPos.betweenClosed(at, max)) {
            if (!job.level.getBlockState(p).is(Blocks.STRUCTURE_BLOCK)) continue;
            if (!(job.level.getBlockEntity(p) instanceof StructureBlockEntity marker)) continue;
            String linked = marker.getStructureName();
            if (!linked.startsWith(PREFIX)) continue;
            if (found != null) {
                throw new IllegalStateException("Multiple nested palace markers in " + name);
            }
            found = p.immutable();
            newName = linked;
            newOrigin = p.offset(marker.getStructurePos());
        }
        if (found != null) {
            job.level.setBlock(found, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            job.nextName = newName;
            job.nextPos = newOrigin;
        }
        // Childless final NBT ends the chain. An incomplete chain is an error.
        if (job.nextName == null && job.cursor != SECTIONS) {
            throw new IllegalStateException("Palace chain ended early at section " + job.cursor + ": " + name);
        }
        if (job.cursor % 32 == 0) {
            TempleOfTheAxolotl.LOGGER.info("Celestial Palace unfolding: {}/{}", job.cursor, SECTIONS);
        }
    }

    /** Post-placement neighbor re-scan for connected glass panes, pearl walls, stairs, fences. */
    private static void fixConnections(ServerLevel level, BlockPos start, Vec3i size) {
        BlockPos lo = start.offset(-1,-1,-1);
        BlockPos hi = start.offset(size.getX(), size.getY(), size.getZ());
        for (BlockPos p : BlockPos.betweenClosed(lo, hi)) {
            if (p.getY() < level.getMinBuildHeight() || p.getY() >= level.getMaxBuildHeight()) continue;
            if (!level.getChunkSource().hasChunk(p.getX() >> 4,p.getZ() >> 4)) continue;
            BlockState state = level.getBlockState(p);
            Block b = state.getBlock();
            if (!(b instanceof WallBlock || b instanceof StairBlock
                    || b instanceof IronBarsBlock || b instanceof FenceBlock)) continue;
            BlockState corrected = Block.updateFromNeighbourShapes(state, level, p);
            if (corrected != state) {
                level.setBlock(p, corrected, Block.UPDATE_ALL);
            } else {
                state.updateNeighbourShapes(level, p, Block.UPDATE_ALL);
            }
        }
    }
}
