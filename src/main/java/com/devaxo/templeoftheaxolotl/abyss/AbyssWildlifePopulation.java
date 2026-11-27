package com.devaxo.templeoftheaxolotl.abyss;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.List;
import java.util.Set;

/**
 * Local, limited wildlife restocking for the Abyss' unusually tall water column.
 *
 * Vanilla tropical fish spawning expects ordinary ocean heights, and our world
 * generates as one flat biome before chunks receive their actual Abyss biome.
 * Natural biome spawners are retained; this code supplements them in ALREADY
 * loaded/painted water near an exploring player. No chunks are force-loaded.
 *
 * No persistent population ledger: wild mobs distance-despawn normally, while
 * bonded Noodles and special named/persistent creatures remain protected.
 */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID)
public final class AbyssWildlifePopulation {
    private AbyssWildlifePopulation() {}

    private static final int CHECK_INTERVAL = 100; // 5 seconds
    private static final int VIEW_RADIUS = 64;
    private static final int SEA_SURFACE = 200;
    private static final int THERMO_BOTTOM = 101;
    private static final int THERMO_TOP = 110;
    private static final Set<String> BIOMES = Set.of(
            "abyssal_seafloor", "abyssal_sandbars", "abyssal_ravines",
            "abyssal_plateaus", "abyssal_coral_shelves", "abyssal_kelp_seas",
            "jellyfish_fields", "coral_bloom_isles", "bubble_groves", "atlantis_gardens");

    private static final class Counts {
        int tropical, noodle, dolphin, jelly, ghost, angler;
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        ServerLevel abyss = event.getServer().getLevel(AbyssTrialEvents.ABYSS);
        if (abyss == null || abyss.players().isEmpty() || abyss.getGameTime() % CHECK_INTERVAL != 0) return;
        for (ServerPlayer player : abyss.players()) {
            if (!player.isAlive() || player.isSpectator()) continue;
            Counts counts = nearby(abyss, player);
            // The brighter shallows stay busy without overwhelming the native fauna.
            if (counts.tropical < 16 && abyss.random.nextFloat() < 0.85F) {
                int group = Math.min(16 - counts.tropical, 2 + abyss.random.nextInt(3));
                school(abyss, player, group);
            }
            if (counts.noodle < 3 && abyss.random.nextFloat() < 0.175F)
                place(abyss, player, ModEntities.ABYSSAL_AXOLOTL.get(), 65, 180, false, 5);
            if (counts.dolphin < 3 && abyss.random.nextFloat() < 0.13F)
                place(abyss, player, EntityType.DOLPHIN, 190, 195, true, 5);
            // The deeper region should not be empty simply because WATER_AMBIENT
            // is busy or its very large custom entities fail random placement.
            boolean jellyFields = abyss.getBiome(player.blockPosition()).unwrapKey()
                    .map(key -> key.location().getPath().equals("jellyfish_fields")).orElse(false);
            if (counts.jelly < (jellyFields ? 9 : 4) && player.getY() > 107
                    && abyss.random.nextFloat() < (jellyFields ? 0.78F : 0.24F))
                place(abyss, player, ModEntities.ABYSSAL_JELLYFISH.get(), 115, 180, false, 9);
            if (counts.ghost < 3 && player.getY() < 130 && abyss.random.nextFloat() < 0.28F)
                place(abyss, player, ModEntities.GHOSTFISH.get(), 30, 97, false, 8);
            if (counts.angler < 2 && player.getY() < 115 && abyss.random.nextFloat() < 0.10F)
                place(abyss, player, ModEntities.ABYSSAL_ANGLER.get(), 35, 97, false, 8);
        }
    }

    private static Counts nearby(ServerLevel level, ServerPlayer player) {
        Counts counts = new Counts();
        AABB region = player.getBoundingBox().inflate(VIEW_RADIUS);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, region, LivingEntity::isAlive);
        for (LivingEntity e : entities) {
            EntityType<?> type = e.getType();
            if (type == EntityType.TROPICAL_FISH) counts.tropical++;
            else if (type == EntityType.DOLPHIN) counts.dolphin++;
            else if (type == ModEntities.ABYSSAL_AXOLOTL.get()) counts.noodle++;
            else if (type == ModEntities.ABYSSAL_JELLYFISH.get()) counts.jelly++;
            else if (type == ModEntities.GHOSTFISH.get()) counts.ghost++;
            else if (type == ModEntities.ABYSSAL_ANGLER.get()) counts.angler++;
        }
        return counts;
    }

    private static void school(ServerLevel level, ServerPlayer player, int count) {
        BlockPos center = find(level, player, 116, 197, false, 7);
        if (center == null) return;
        SpawnGroupData group = null;
        for (int i = 0; i < count; i++) {
            BlockPos pos = center.offset(level.random.nextInt(5) - 2,
                    level.random.nextInt(3) - 1, level.random.nextInt(5) - 2);
            if (!usable(level, pos, false)) continue;
            Mob fish = EntityType.TROPICAL_FISH.create(level);
            if (fish == null) return;
            fish.moveTo(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5,
                    level.random.nextFloat() * 360F, 0);
            if (!level.noCollision(fish)) { fish.discard(); continue; }
            group = EventHooks.finalizeMobSpawn(fish, level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, group);
            level.addFreshEntity(fish);
        }
    }

    private static void place(ServerLevel level, ServerPlayer player, EntityType<? extends Mob> type,
                              int minY, int maxY, boolean surface, int tries) {
        BlockPos pos = find(level, player, minY, maxY, surface, tries);
        if (pos == null) return;
        Mob mob = type.create(level);
        if (mob == null) return;
        mob.moveTo(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5,
                level.random.nextFloat() * 360F, 0);
        if (!level.noCollision(mob)) { mob.discard(); return; }
        EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null);
        level.addFreshEntity(mob);
    }

    private static BlockPos find(ServerLevel level, ServerPlayer player,
                                 int minY, int maxY, boolean surface, int attempts) {
        for (int i = 0; i < attempts; i++) {
            double angle = level.random.nextDouble() * Math.PI * 2;
            int radius = 19 + level.random.nextInt(29);
            int x = player.blockPosition().getX() + (int)Math.round(Math.cos(angle) * radius);
            int z = player.blockPosition().getZ() + (int)Math.round(Math.sin(angle) * radius);
            int y;
            if (surface) y = 190 + level.random.nextInt(6);
            else {
                // Remain near the player's depth: putting every fish at the seafloor
                // is precisely what made the 160-block ocean look empty.
                int low = Math.max(minY, (int)Math.floor(player.getY()) - 22);
                int high = Math.min(maxY, (int)Math.floor(player.getY()) + 12);
                if (low > high) { low = minY; high = Math.min(maxY, minY + 30); }
                y = low + level.random.nextInt(high - low + 1);
                // Water at 101..110 is a non-vanilla thermocline fluid.
                if (y >= THERMO_BOTTOM && y <= THERMO_TOP) continue;
            }
            BlockPos pos = new BlockPos(x, y, z);
            if (usable(level, pos, surface)) return pos;
        }
        return null;
    }

    private static boolean usable(ServerLevel level, BlockPos pos, boolean surface) {
        int x = pos.getX(), z = pos.getZ();
        if (!level.getChunkSource().hasChunk(x >> 4, z >> 4)) return false;
        // Never stock unfinished flat chunks: the terrain painter would erase mobs' habitat.
        BlockPos painted = new BlockPos(x & ~15, -63, z & ~15);
        if (!level.getBlockState(painted).is(Blocks.OBSIDIAN)) return false;
        boolean validBiome = level.getBiome(pos).unwrapKey()
                .map(k -> k.location().getNamespace().equals(TempleOfTheAxolotl.MODID)
                        && BIOMES.contains(k.location().getPath())).orElse(false);
        if (!validBiome || pos.getY() >= SEA_SURFACE) return false;
        if (!level.getFluidState(pos).is(FluidTags.WATER)
                || !level.getFluidState(pos.above()).is(FluidTags.WATER)) return false;
        if (surface) {
            // Dolphins need air. Only stock them where the actual sea surface
            // is open and reachable; never into the deep thermocline.
            BlockPos air = new BlockPos(x, SEA_SURFACE + 1, z);
            if (!level.getBlockState(air).isAir()) return false;
            for (int y = pos.getY() + 2; y <= SEA_SURFACE; y++)
                if (!level.getFluidState(new BlockPos(x, y, z)).is(FluidTags.WATER)) return false;
        }
        return true;
    }
}
