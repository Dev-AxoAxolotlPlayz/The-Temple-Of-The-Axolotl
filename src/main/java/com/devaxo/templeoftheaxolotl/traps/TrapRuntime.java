
package com.devaxo.templeoftheaxolotl.traps;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Trap runtime independent of maze templates. Floor transitions are assigned by maze code. */
public final class TrapRuntime {
    private TrapRuntime() {}

    private static final Map<UUID, State> STATES = new HashMap<>();

    /** Developer reset: forget per-player trap activation/cooldown state. */
    public static void resetDev(ServerPlayer player) {
        STATES.remove(player.getUUID());
    }

    private static final class State {
        BlockPos curse, spike;
        long curseReady, spikeReady, teleportReady, warningAt;
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        // Any departure from the Temple must clear its curse and scheduled apparition.
        // This also handles teleports/commands, disconnect-return and nonstandard exits.
        if (player.serverLevel().dimension() != com.devaxo.templeoftheaxolotl.maze.TempleDimensionManager.TEMPLE_DIMENSION) {
            STATES.remove(player.getUUID());
            if (TempleProgress.curse(player)>0 || TempleProgress.state(player)!=0 ||
                    player.hasEffect(com.devaxo.templeoftheaxolotl.effect.ModEffects.RNGESUS_CURSE))
                TempleProgress.finishRun(player);
            return;
        }
        if (player.isCreative() || player.isSpectator()) return;

        ServerLevel level = player.serverLevel();
        State s = STATES.computeIfAbsent(player.getUUID(), k -> new State());
        long now = level.getGameTime();
        // Only a successful RNGesus curse warp schedules the apparition.
        if (s.warningAt > 0 && now >= s.warningAt) {
            s.warningAt = 0;
            if (level.dimension() == com.devaxo.templeoftheaxolotl.maze.TempleDimensionManager.TEMPLE_DIMENSION
                    && TempleProgress.curse(player) > 0) {
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                        new com.devaxo.templeoftheaxolotl.network.WrathWarningPayload());
            }
        }

        // Restore persistent temple effect markers once per second.
        if (now % 20 == 0) {
            TempleProgress.refresh(player);
        }

        BlockPos feet = player.blockPosition();
        BlockPos beneath = feet.below();
        boolean standingOnTop = player.getY() >= beneath.getY() + 0.98
                && player.getY() < beneath.getY() + 1.35;

        // CORAL SPIKE TRAP
        BlockPos spike = standingOnTop
                && level.getBlockState(beneath).is(ModTrapBlocks.SPIKE_TRAP.get())
                ? beneath : null;

        if (spike == null) {
            s.spike = null;
        } else if (!spike.equals(s.spike) && now >= s.spikeReady) {
            s.spike = spike;
            s.spikeReady = now + 60;
            player.hurt(level.damageSources().magic(), 6.0F);
        }

        // BURN TRAP (legacy SNEAK_TRAP registry ID)
        for(int dy=1;dy<=3;dy++){
            BlockPos trap=feet.below(dy);
            if(level.getBlockState(trap).is(ModTrapBlocks.SNEAK_TRAP.get())){
                if(com.devaxo.templeoftheaxolotl.underworld.UnderworldHellfire.burst(level,trap.above(),20))level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,trap.getX()+.5,trap.getY()+1.8,trap.getZ()+.5,3,.3,.4,.3,.02);
                break;
            }
        }

        // RNGESUS CURSE TRAP
        BlockPos nearest = null;
        double nearestSq = 4.0;
        BlockPos center = player.blockPosition();

        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos at = center.offset(dx, dy, dz);

                    if (!level.hasChunk(at.getX() >> 4, at.getZ() >> 4)
                            || !level.getBlockState(at).is(ModTrapBlocks.RNGESUS_TRAP.get())
                            || level.getBlockState(at).getValue(RngesusTrapBlock.CONSUMED)) {
                        continue;
                    }

                    double dd = player.position().distanceToSqr(
                            at.getX() + 0.5,
                            at.getY() + 0.5,
                            at.getZ() + 0.5
                    );

                    if (dd <= nearestSq) {
                        nearestSq = dd;
                        nearest = at;
                    }
                }
            }
        }

        if (nearest == null) {
            s.curse = null;
        } else if (!nearest.equals(s.curse)
                && now >= s.curseReady
                && now >= s.teleportReady) {

            s.curse = nearest;
            s.curseReady = now + 60;

            // Preserve the existing activation roll; successful traps become one-shot.
            if (level.random.nextFloat() < 0.05F) {
                int percent=10+level.random.nextInt(41);
                var items=com.devaxo.templeoftheaxolotl.loot.DungeonRewardInventory.read(player);
                for(var stack:items) if(!stack.isEmpty()) stack.shrink(Math.min(Math.max(0,stack.getCount()-1),(stack.getCount()*percent+99)/100));
                com.devaxo.templeoftheaxolotl.loot.DungeonRewardInventory.write(player,items);
                level.setBlock(nearest,level.getBlockState(nearest).setValue(RngesusTrapBlock.CONSUMED,true),3);
                player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(net.minecraft.network.chat.Component.literal("He Demanded Tribute of "+percent+"%")));
            }
        }
    }
}
