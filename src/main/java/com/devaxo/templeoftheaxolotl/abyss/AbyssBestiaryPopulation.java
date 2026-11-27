package com.devaxo.templeoftheaxolotl.abyss;

import com.devaxo.templeoftheaxolotl.entity.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.FluidTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Sparse supplemental wildlife spawning for the painted Abyss. All scans are
 * player-local and only touch ALREADY loaded chunks; never generate on demand.
 */
@EventBusSubscriber(modid = "temple_of_the_axolotl")
public final class AbyssBestiaryPopulation {
    private AbyssBestiaryPopulation() {}
    private static final int INTERVAL = 160;
    private static final int LOCAL_CAP = 13; // all new bestiary species combined

    private static boolean isAbyss(ServerLevel level) {
        return level.dimension().equals(AbyssTrialEvents.ABYSS);
    }

    public static boolean validSpawn(ServerLevel level, BlockPos pos, AbyssBestiarySpecies species) {
        if (!isAbyss(level) || pos.getY() < species.minY || pos.getY() > species.maxY) return false;
        if (!level.getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) return false;
        if (!level.getFluidState(pos).is(FluidTags.WATER)) return false;
        var key = level.getBiome(pos).unwrapKey();
        if (key.isEmpty() || !key.get().location().getNamespace().equals("temple_of_the_axolotl")
                || !AbyssBestiarySpeciesBiome.allowed(species, key.get().location().getPath())) return false;
        if (species.bottomWalker) {
            // Must be a true seafloor crawler, not a creature drifting 40 blocks above ground.
            if (level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() &&
                    !level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty())
                return true;
            return false;
        }
        if (!level.getFluidState(pos.above()).is(FluidTags.WATER)) return false;
        // Preserve the original thermocline barrier: these species do not spawn inside it.
        if (pos.getY() >= 101 && pos.getY() <= 110) return false;
        return true;
    }

    @SubscribeEvent public static void replenish(ServerTickEvent.Post event) {
        var level = event.getServer().getLevel(AbyssTrialEvents.ABYSS);
        if (level == null || level.players().isEmpty() || level.getGameTime() % INTERVAL != 0) return;
        for (ServerPlayer player : level.players()) {
            if (!player.isAlive() || player.isSpectator()) continue;
            AABB range = player.getBoundingBox().inflate(64);
            var neighbors = level.getEntitiesOfClass(AbyssBestiaryEntity.class, range);
            if (neighbors.size() >= LOCAL_CAP) continue;
            // At most one new creature per player per eight seconds.
            for (int attempt = 0; attempt < 8; attempt++) {
                var species = AbyssBestiarySpecies.values()[level.random.nextInt(AbyssBestiarySpecies.values().length)];
                if (level.random.nextInt(15) >= Math.min(15,species.weight)) continue;
                long already = neighbors.stream().filter(e -> e.species() == species).count();
                if (already >= species.nearbyCap) continue;
                int x = player.blockPosition().getX() + (level.random.nextBoolean() ? 1 : -1) * (25+level.random.nextInt(31));
                int z = player.blockPosition().getZ() + (level.random.nextBoolean() ? 1 : -1) * (25+level.random.nextInt(31));
                int y = species.bottomWalker ? player.blockPosition().getY() :
                        Math.max(species.minY, Math.min(species.maxY, player.blockPosition().getY()+level.random.nextInt(41)-20));
                if (!level.getChunkSource().hasChunk(x >> 4, z >> 4)) continue;
                BlockPos candidate = new BlockPos(x, y, z);
                if (species.bottomWalker) {
                    // Search downward in already-loaded blocks to find water over solid seafloor.
                    for (int n=0; n<30 && candidate.getY()>species.minY; n++,candidate=candidate.below()) {
                        if (validSpawn(level,candidate,species)) break;
                    }
                }
                if (!validSpawn(level, candidate, species)) continue;
                var type = level.registryAccess().registryOrThrow(Registries.ENTITY_TYPE).get(
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",species.id));
                if (type == null || !(type.create(level) instanceof AbyssBestiaryEntity mob)) continue;
                mob.moveTo(candidate.getX()+.5,candidate.getY()+.25,candidate.getZ()+.5,
                        level.random.nextFloat()*360,0);
                if (!level.noCollision(mob)) { mob.discard(); continue; }
                EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(candidate), MobSpawnType.NATURAL, null);
                level.addFreshEntity(mob);
                break;
            }
        }
    }
}
