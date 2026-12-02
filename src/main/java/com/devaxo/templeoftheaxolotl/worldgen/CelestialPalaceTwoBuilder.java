package com.devaxo.templeoftheaxolotl.worldgen;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.cosmic.CosmicFloraBlocks;
import com.devaxo.templeoftheaxolotl.cosmic.CosmicRealmEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Remixed Celestial Palace Two: original central dome and six thrones, newly built walled courtyards.
 * The front of this fixed-orientation test palace faces south (+Z).
 * Placing Seed Two marks a safe spot 14 blocks in FRONT of the footprint,
 * not the palace centre; one 32^3 section places per tick from front to rear.
 */
public final class CelestialPalaceTwoBuilder {
    public static final int WIDTH = 185, HEIGHT = 100, LENGTH = 187;
    public static final int SEED_CENTER_X = 92, SEED_FRONT_Z = 201;
    private static final String[] PIECES = {
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x02_z05_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x02_z05_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x03_z05_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x03_z05_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x01_z05_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x01_z05_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x04_z05_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x04_z05_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x00_z05_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x00_z05_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x00_z05_y02",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x00_z05_y03",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x05_z05_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x05_z05_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x05_z05_y02",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x05_z05_y03",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x02_z04_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x02_z04_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x03_z04_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x03_z04_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x01_z04_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x01_z04_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x04_z04_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x04_z04_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x00_z04_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x00_z04_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x00_z04_y02",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x05_z04_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x05_z04_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x05_z04_y02",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x02_z03_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x02_z03_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x02_z03_y02",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x03_z03_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x03_z03_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x03_z03_y02",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x01_z03_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x01_z03_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x01_z03_y02",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x04_z03_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x04_z03_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x00_z03_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x05_z03_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x02_z02_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x02_z02_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x02_z02_y02",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x02_z02_y03",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x03_z02_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x03_z02_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x03_z02_y02",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x01_z02_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x01_z02_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x01_z02_y02",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x04_z02_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x04_z02_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x00_z02_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x05_z02_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x02_z01_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x02_z01_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x02_z01_y02",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x03_z01_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x03_z01_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x03_z01_y02",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x01_z01_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x01_z01_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x04_z01_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x04_z01_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x00_z01_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x05_z01_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x02_z00_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x02_z00_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x03_z00_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x03_z00_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x01_z00_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x01_z00_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x04_z00_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x04_z00_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x00_z00_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x00_z00_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x00_z00_y02",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x00_z00_y03",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x05_z00_y00",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x05_z00_y01",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x05_z00_y02",
            "temple_of_the_axolotl:celestial_palace_two_odd/piece_x05_z00_y03"
    };
    private static final List<Job> JOBS = new ArrayList<>();
    private CelestialPalaceTwoBuilder() {}

    private record Placed(BlockPos start, Vec3i size) {}
    private static final class Job {
        final ServerLevel level;
        final BlockPos origin;
        final BlockPos seedPos;
        final UUID requester;
        final List<Placed> placed = new ArrayList<>();
        int cursor = 0;
        int repairs = 0;
        Job(ServerLevel level, BlockPos origin, BlockPos seedPos, ServerPlayer owner) {
            this.level = level;
            this.origin = origin;
            this.seedPos = seedPos.immutable();
            this.requester = owner == null ? null : owner.getUUID();
        }
    }

    /** Existing placement API: preserve compatibility with any other call sites. */
    public static boolean begin(ServerLevel level, BlockPos seedPos) {
        return begin(level, seedPos, null);
    }

    /** Called by block placement and on-demand right-click. Gives players visible status. */
    public static boolean begin(ServerLevel level, BlockPos seedPos, ServerPlayer requester) {
        BlockPos origin = seedPos.offset(-SEED_CENTER_X, 0, -SEED_FRONT_Z);
        Job active = activeFor(level);
        if (active != null) {
            String stage = active.cursor < PIECES.length
                    ? active.cursor + "/" + PIECES.length + " sections"
                    : "connecting blocks (" + active.repairs + "/" + active.placed.size() + ")";
            reply(requester, "Seed Two is already constructing at " + active.seedPos.toShortString()
                    + ": " + stage + ". Right-click to check again.", ChatFormatting.YELLOW);
            return false;
        }
        if (origin.getY() < level.getMinBuildHeight()
                || origin.getY() + HEIGHT > level.getMaxBuildHeight()) {
            String problem = "Need " + HEIGHT + " blocks of vertical space from seed Y=" + seedPos.getY();
            TempleOfTheAxolotl.LOGGER.warn("Celestial Palace Two refused: {} at {}", problem, seedPos);
            reply(requester, "Seed Two cannot start: " + problem, ChatFormatting.RED);
            return false;
        }
        // Check the first section before queuing; an absent overlay no longer fails invisibly on the next tick.
        ResourceLocation first = ResourceLocation.parse(PIECES[0]);
        try {
            if (level.getStructureManager().get(first).isEmpty()) {
                String problem = "Missing structure " + first + ". Reinstall the Odd-Axis overlay.";
                TempleOfTheAxolotl.LOGGER.error("Celestial Palace Two refused: {}", problem);
                reply(requester, "Seed Two cannot start: " + problem, ChatFormatting.RED);
                return false;
            }
        } catch (Exception ex) {
            TempleOfTheAxolotl.LOGGER.error("Celestial Palace Two cannot load first structure at {}", seedPos, ex);
            reply(requester, "Seed Two cannot load its first structure; see latest.log.", ChatFormatting.RED);
            return false;
        }
        JOBS.add(new Job(level, origin, seedPos, requester));
        TempleOfTheAxolotl.LOGGER.info("Celestial Palace Two construction: origin={} seed={} dimension={} sections={}",
                origin, seedPos, level.dimension().location(), PIECES.length);
        reply(requester, "Seed Two accepted! Building " + PIECES.length
                + " sections from the front entrance. Do not remove/reuse this seed until complete.",
                ChatFormatting.AQUA);
        return true;
    }

    /** A creative-mode emergency reset for a job started at THIS seed, not another player's seed. */
    public static void cancel(ServerLevel level, BlockPos seedPos, ServerPlayer requester) {
        Job active = activeFor(level);
        if (active == null) {
            reply(requester, "No Seed Two construction is active. Right-click to start one.", ChatFormatting.YELLOW);
            return;
        }
        if (!active.level.dimension().equals(level.dimension()) || !active.seedPos.equals(seedPos)) {
            reply(requester, "Active Seed Two is at " + active.seedPos.toShortString()
                    + ". Cancel from THAT seed instead.", ChatFormatting.YELLOW);
            return;
        }
        if (!requester.isCreative() && !requester.hasPermissions(2)) {
            reply(requester, "Only a Creative player or operator can cancel a build.", ChatFormatting.RED);
            return;
        }
        JOBS.remove(active);
        TempleOfTheAxolotl.LOGGER.warn("Celestial Palace Two build cancelled at seed {} after {}/{} sections by {}",
                seedPos, active.cursor, PIECES.length, requester.getGameProfile().getName());
        reply(requester, "Seed Two stopped at " + active.cursor + "/" + PIECES.length
                + " sections. Already placed blocks remain. Right-click to build again.", ChatFormatting.YELLOW);
    }

    private static Job activeFor(ServerLevel level) {
        for (Job job : JOBS) if (job.level.getServer() == level.getServer()) return job;
        return null;
    }

    private static void reply(ServerPlayer requester, String message, ChatFormatting colour) {
        if (requester != null) requester.displayClientMessage(
                Component.literal("[Palace Seed Two] " + message).withStyle(colour), false);
    }

    private static void progress(Job job, String message, boolean actionBar, ChatFormatting colour) {
        if (job.requester == null) return;
        ServerPlayer requester = job.level.getServer().getPlayerList().getPlayer(job.requester);
        if (requester != null) requester.displayClientMessage(
                Component.literal("[Palace Seed Two] " + message).withStyle(colour), actionBar);
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        Iterator<Job> it = JOBS.iterator();
        while (it.hasNext()) {
            Job job = it.next();
            if (job.level.getServer() != event.getServer()) continue;
            try {
                if (job.cursor < PIECES.length) {
                    placeNext(job);
                } else if (job.repairs < job.placed.size()) {
                    Placed p = job.placed.get(job.repairs++);
                    fixConnections(job.level, p.start(), p.size());
                } else {
                    TempleOfTheAxolotl.LOGGER.info("Celestial Palace Two complete at {} ({} sections)",
                            job.origin, job.cursor);
                    progress(job, "Construction complete! " + job.cursor + " sections placed.",
                            false, ChatFormatting.GREEN);
                    it.remove();
                }
            } catch (Exception ex) {
                TempleOfTheAxolotl.LOGGER.error("Celestial Palace Two stopped safely after "
                        + job.cursor + " sections at " + job.origin, ex);
                progress(job, "Construction stopped at section " + (job.cursor + 1) + "/" + PIECES.length
                        + ": " + ex.getClass().getSimpleName() + ". See latest.log.",
                        false, ChatFormatting.RED);
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void shutdown(ServerStoppedEvent event) {
        JOBS.removeIf(job -> job.level.getServer() == event.getServer());
    }

    private static void placeNext(Job job) {
        String name = PIECES[job.cursor];
        // Marker-free NBT sections: position is obtained from trusted generated section IDs.
        String file = name.substring(name.lastIndexOf('/') + 1);
        // Exact filename pattern: xNN_zNN_yNN (negative indices are impossible).
        String[] fields = file.split("_");
        int ix = Integer.parseInt(fields[1].substring(1));
        int iz = Integer.parseInt(fields[2].substring(1));
        int iy = Integer.parseInt(fields[3].substring(1));
        BlockPos at = job.origin.offset(ix * 32, iy * 32, iz * 32);
        ResourceLocation id = ResourceLocation.parse(name);
        StructureTemplate template = job.level.getStructureManager().get(id)
                .orElseThrow(() -> new IllegalStateException("Missing Palace Two NBT: " + id));
        Vec3i size = template.getSize();
        if (size.getX() < 1 || size.getY() < 1 || size.getZ() < 1
                || size.getX() > 32 || size.getY() > 32 || size.getZ() > 32) {
            throw new IllegalStateException("Invalid Palace Two NBT size: " + id + " " + size);
        }
        BlockPos max = at.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1);
        if (at.getX() < job.origin.getX() || at.getZ() < job.origin.getZ()
                || at.getY() < job.origin.getY()
                || max.getX() >= job.origin.getX() + WIDTH
                || max.getY() >= job.origin.getY() + HEIGHT
                || max.getZ() >= job.origin.getZ() + LENGTH) {
            throw new IllegalStateException("Palace Two piece outside bounds: " + id + " " + at);
        }

        for (int cx = at.getX() >> 4; cx <= max.getX() >> 4; cx++) {
            for (int cz = at.getZ() >> 4; cz <= max.getZ() >> 4; cz++) {
                job.level.getChunk(cx, cz);
            }
        }
        // Same Realm foundation behavior as the legacy builder, but over the smaller footprint.
        if (iy == 0 && job.level.dimension().equals(CosmicRealmEvents.REALM)) {
            BlockState support = CosmicFloraBlocks.get("cosmic_sandstone").get().defaultBlockState();
            for (int x = at.getX(); x <= max.getX(); x++) for (int z = at.getZ(); z <= max.getZ(); z++) {
                for (int y = at.getY()-1; y >= at.getY()-12 && y >= job.level.getMinBuildHeight(); y--) {
                    BlockPos below = new BlockPos(x, y, z);
                    if (!job.level.getBlockState(below).isAir()) break;
                    job.level.setBlock(below, support, Block.UPDATE_ALL);
                }
            }
        }
        StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true);
        if (!template.placeInWorld(job.level, at, at, settings, job.level.random, Block.UPDATE_ALL)) {
            throw new IllegalStateException("Palace Two section placement failed: " + id);
        }
        job.cursor++;
        job.placed.add(new Placed(at, size));
        if (job.cursor % 16 == 0 || job.cursor == PIECES.length) {
            TempleOfTheAxolotl.LOGGER.info("Celestial Palace Two unfolding: {}/{}", job.cursor, PIECES.length);
            progress(job, "Unfolding " + job.cursor + "/" + PIECES.length + " sections",
                    true, ChatFormatting.AQUA);
        }
    }

    private static void fixConnections(ServerLevel level, BlockPos start, Vec3i size) {
        BlockPos low = start.offset(-1, -1, -1);
        BlockPos high = start.offset(size.getX(), size.getY(), size.getZ());
        for (BlockPos pos : BlockPos.betweenClosed(low, high)) {
            if (pos.getY() < level.getMinBuildHeight() || pos.getY() >= level.getMaxBuildHeight()) continue;
            if (!level.getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) continue;
            BlockState state = level.getBlockState(pos);
            Block block = state.getBlock();
            if (!(block instanceof WallBlock || block instanceof StairBlock
                    || block instanceof IronBarsBlock || block instanceof FenceBlock)) continue;
            BlockState corrected = Block.updateFromNeighbourShapes(state, level, pos);
            if (corrected != state) level.setBlock(pos, corrected, Block.UPDATE_ALL);
            else state.updateNeighbourShapes(level, pos, Block.UPDATE_ALL);
        }
    }
}
