package com.devaxo.templeoftheaxolotl.abyss;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.*;

/** Disc-activated alternate Red Watergate. No structure/chunk-load side effects. */
public final class WatergateRageEvents {
    private final Map<UUID, Long> travelCooldown = new HashMap<>();
    private long lastTick;

    @SubscribeEvent public void tick(ServerTickEvent.Post e) {
        if (e.getServer().overworld().getGameTime() - lastTick < 5) return;
        lastTick = e.getServer().overworld().getGameTime();
        var overworld = e.getServer().overworld();
        Set<BlockPos> visited = new HashSet<>();
        // Dimension travel removes a player from overworld.players(). Iterate a snapshot
        // so portal entry cannot modify the list being iterated (especially in multiplayer).
        List<ServerPlayer> playersSnapshot = List.copyOf(overworld.players());
        for (ServerPlayer player : playersSnapshot) {
            if (player.level() != overworld) continue;
            BlockPos center = player.blockPosition();
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-6, -4, -6), center.offset(6, 4, 6))) {
                BlockState state = overworld.getBlockState(pos);
                if (!state.is(ModBlocks.ABYSSAL_WATERGATE.get())) continue;
                if (!(overworld.getBlockEntity(pos) instanceof WatergateEntity gate)) continue;
                Direction facing = state.getValue(WatergateBlock.FACING);
                BlockPos musicPos = pos.relative(facing, 2);
                var jukebox = overworld.getBlockEntity(musicPos) instanceof JukeboxBlockEntity found ? found : null;
                boolean rage = jukebox != null && jukebox.getSongPlayer().isPlaying()
                        && jukebox.getTheItem().is(ModItems.DISC_RAGE.get());
                // The Cosmic Seas controller exclusively manages cyan mode.
                if (!rage && !gate.rageMode()) continue;
                if (visited.add(pos.immutable())) {
                    boolean first = gate.tickVisuals(rage ? 2 : 0, rage, overworld.getGameTime());
                    boolean active = rage && gate.isPortalLit();
                    if (state.getValue(WatergateBlock.READY) != active)
                        overworld.setBlock(pos, state.setValue(WatergateBlock.READY, active), 3);
                    if (first) {
                        ServerPlayer initiator = overworld.getNearestPlayer(musicPos.getX()+.5,
                                musicPos.getY()+.5, musicPos.getZ()+.5, 8, false) instanceof ServerPlayer nearest ? nearest : null;
                        if (initiator != null && !initiator.isSpectator()) {
                            var advancement = initiator.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(
                                    TempleOfTheAxolotl.MODID, "abyss/oops_wrong_disc"));
                            if (advancement != null) initiator.getAdvancements().award(advancement, "activated");
                        }
                        for (ServerPlayer nearby : playersSnapshot) {
                            if (nearby.level() == overworld
                                    && nearby.distanceToSqr(pos.getX()+.5,pos.getY()+1.5,pos.getZ()+.5) <= 24*24)
                                PacketDistributor.sendToPlayer(nearby,
                                        new com.devaxo.templeoftheaxolotl.network.WatergateRumblePayload(55));
                        }
                        overworld.playSound(null, pos, net.minecraft.sounds.SoundEvents.WARDEN_SONIC_BOOM,
                                net.minecraft.sounds.SoundSource.AMBIENT, .7f, .5f);
                    }
                }
                if (rage && !gate.isPortalLit())
                    player.displayClientMessage(Component.literal("The music stirs something that should have remained forgotten..."), true);
                boolean standingInPortal = insidePortal(player, pos, facing);
                var travelData = player.getPersistentData();
                // Extraction at a nearby bed/world spawn must never bounce back into the arena.
                // Unlock only after stepping away from the Watergate plane.
                if (travelData.getBoolean(com.devaxo.templeoftheaxolotl.world.EldritchEncounter.REENTRY_LOCK)
                        && !standingInPortal) travelData.remove(com.devaxo.templeoftheaxolotl.world.EldritchEncounter.REENTRY_LOCK);
                if (rage && gate.isPortalLit() && standingInPortal
                        && !travelData.getBoolean(com.devaxo.templeoftheaxolotl.world.EldritchEncounter.REENTRY_LOCK)
                        && travelCooldown.getOrDefault(player.getUUID(),0L) <= overworld.getGameTime()) {
                    travelCooldown.put(player.getUUID(), overworld.getGameTime()+100);
                    ModBlocks.ELDRITCH_WATERS_PORTAL.get().activate(overworld, player);
                }
                break;
            }
        }
    }
    private static boolean insidePortal(ServerPlayer player, BlockPos pos, Direction facing) {
        double dx=player.getX()-(pos.getX()+.5), dz=player.getZ()-(pos.getZ()+.5);
        double lateral=facing.getAxis()==Direction.Axis.Z?dx:dz;
        double depth=facing.getAxis()==Direction.Axis.Z?dz:dx;
        return Math.abs(lateral)<=1.5 && Math.abs(depth)<=.22
            && player.getBoundingBox().maxY>pos.getY() && player.getBoundingBox().minY<pos.getY()+4;
    }
}
