package com.devaxo.templeoftheaxolotl.abyss;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import java.util.*;

/** Persistent, reversible, server-authoritative temporary terrain displacement. */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID)
public final class TemporaryLeviathanTerrain extends SavedData {
    private static final String FILE = "tota_leviathan_ghost_terrain";
    private static final int MAX_PENDING = 12000;
    private final Map<Long, Entry> pending = new HashMap<>();
    private record Entry(BlockState original, BlockState temporary, long expires) {}
    private final Map<Long, Long> chunkClearSince = new HashMap<>();

    public static TemporaryLeviathanTerrain get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(TemporaryLeviathanTerrain::new, TemporaryLeviathanTerrain::load), FILE);
    }
    private static TemporaryLeviathanTerrain load(CompoundTag tag, HolderLookup.Provider registries) {
        TemporaryLeviathanTerrain result = new TemporaryLeviathanTerrain();
        ListTag list = tag.getList("Entries", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag item = list.getCompound(i);
            BlockState original = NbtUtils.readBlockState(registries.lookupOrThrow(Registries.BLOCK), item.getCompound("Original"));
            BlockState temporary = item.getBoolean("Water") ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
            result.pending.put(item.getLong("Pos"), new Entry(original, temporary, item.getLong("Expires")));
        }
        CompoundTag clear = tag.getCompound("ChunkClearSince");
        for (String key : clear.getAllKeys()) {
            try { result.chunkClearSince.put(Long.parseLong(key), clear.getLong(key)); }
            catch (NumberFormatException ignored) { }
        }
        return result;
    }
    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        pending.forEach((pos, entry) -> {
            CompoundTag item = new CompoundTag();
            item.putLong("Pos", pos);
            item.put("Original", NbtUtils.writeBlockState(entry.original));
            item.putBoolean("Water", entry.temporary.is(Blocks.WATER));
            item.putLong("Expires", entry.expires);
            list.add(item);
        });
        tag.put("Entries", list);
        CompoundTag clear = new CompoundTag();
        chunkClearSince.forEach((chunk, tick) -> clear.putLong(Long.toString(chunk), tick));
        tag.put("ChunkClearSince", clear);
        return tag;
    }
    /** A 9-block-diameter sphere. A bounded budget prevents large spikes. */
    public void devourSphere(ServerLevel level, BlockPos center, int budget) {
        int changed = 0;
        long expires = level.getGameTime() + 300;
        for (int dx = -4; dx <= 4 && changed < budget; dx++)
            for (int dy = -4; dy <= 4 && changed < budget; dy++)
                for (int dz = -4; dz <= 4 && changed < budget; dz++) {
                    if (dx * dx + dy * dy + dz * dz > 20) continue; // radius ~4.5
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (!level.getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) continue;
                    BlockState original = level.getBlockState(pos);
                    var fluid = original.getFluidState();
                    if (original.is(com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids.THERMOCLINE_BLOCK.get())
                            || fluid.is(com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids.THERMOCLINE.get())
                            || fluid.is(com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids.THERMOCLINE_FLOWING.get())) continue;
                    long key = pos.asLong();
                    Entry old = pending.get(key);
                    if (old != null) continue;
                    if (pending.size() >= MAX_PENDING) return;
                    if (original.isAir() || original.hasBlockEntity() || original.getDestroySpeed(level, pos) < 0) continue;
                    if (!BuiltInRegistries.BLOCK.getKey(original.getBlock()).getNamespace().equals("minecraft")) continue;
                    if (original.getCollisionShape(level, pos).isEmpty()) continue;
                    // Preserve a flooded tunnel even when the solid block itself had no fluid state.
                    boolean flooded = level.getFluidState(pos).is(FluidTags.WATER);
                    for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
                        BlockPos adjacent = pos.relative(dir);
                        if (level.getChunkSource().hasChunk(adjacent.getX() >> 4, adjacent.getZ() >> 4)
                                && level.getFluidState(adjacent).is(FluidTags.WATER)) flooded = true;
                    }
                    BlockState temporary = flooded ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
                    if (level.setBlock(pos, temporary, 3)) {
                        pending.put(key, new Entry(original, temporary, expires));
                        changed++;
                        setDirty();
                    }
                }
    }
    @SubscribeEvent public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) get(level).restoreDue(level);
    }
    private void restoreDue(ServerLevel level) {
        if (pending.isEmpty() || level.getGameTime() % 5 != 0) return;
        int restored = 0;
        // Use both species' full AABB: merely moving the center across a border is insufficient.
        Set<Long> occupied = new HashSet<>();
        for (var entity : level.getAllEntities()) {
            if (!(entity instanceof com.devaxo.templeoftheaxolotl.entity.AxoleviathanEntity)
                    && !(entity instanceof com.devaxo.templeoftheaxolotl.entity.AxobloopEntity)) continue;
            if (!entity.isAlive()) continue;
            AABB box = entity.getBoundingBox();
            int x0 = net.minecraft.util.Mth.floor(box.minX) >> 4;
            int x1 = net.minecraft.util.Mth.floor(box.maxX) >> 4;
            int z0 = net.minecraft.util.Mth.floor(box.minZ) >> 4;
            int z1 = net.minecraft.util.Mth.floor(box.maxZ) >> 4;
            for (int x=x0; x<=x1; x++) for (int z=z0; z<=z1; z++)
                occupied.add(net.minecraft.world.level.ChunkPos.asLong(x,z));
        }
        Set<Long> tracked = new HashSet<>();
        for (long block : pending.keySet()) {
            BlockPos p = BlockPos.of(block);
            tracked.add(net.minecraft.world.level.ChunkPos.asLong(p.getX() >> 4, p.getZ() >> 4));
        }
        long now = level.getGameTime();
        for (long chunk : tracked) {
            if (occupied.contains(chunk)) {
                if (chunkClearSince.remove(chunk) != null) setDirty();
            } else if (!chunkClearSince.containsKey(chunk)) {
                chunkClearSince.put(chunk, now); setDirty();
            }
        }
        if (chunkClearSince.keySet().removeIf(chunk -> !tracked.contains(chunk))) setDirty();
        Iterator<Map.Entry<Long, Entry>> it = pending.entrySet().iterator();
        while (it.hasNext() && restored < 96) {
            Map.Entry<Long, Entry> record = it.next();
            Entry entry = record.getValue();
            BlockPos pos = BlockPos.of(record.getKey());
            long chunk = net.minecraft.world.level.ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);
            Long clearSince = chunkClearSince.get(chunk);
            if (clearSince == null || level.getGameTime() - clearSince < 300) continue;
            if (!level.getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) continue;
            if (!level.getBlockState(pos).equals(entry.temporary)) { it.remove(); setDirty(); continue; }
            if (!level.getEntities((net.minecraft.world.entity.Entity)null, new AABB(pos).inflate(0.02),
                    entity -> entity.isAlive()).isEmpty()) continue;
            if (level.setBlock(pos, entry.original, 3)) { it.remove(); restored++; setDirty(); }
        }
    }
}
