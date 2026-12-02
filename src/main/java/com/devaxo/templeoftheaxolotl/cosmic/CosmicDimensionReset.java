package com.devaxo.templeoftheaxolotl.cosmic;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** Destructive developer-only Realm of the Cosmic reset. Does NOT touch the
 * Temple, Origin, Abyss, or Overworld; requires stop/restart for safety. */
public final class CosmicDimensionReset {
    private CosmicDimensionReset() {}
    private static final String MARKER = "tota_cosmic_wipe.pending";
    private static Path marker(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve(MARKER);
    }
    private static BlockPos safeLanding(ServerLevel world) {
        BlockPos spawn=world.getSharedSpawnPos();
        for(int radius=0;radius<=16;radius++)for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++) {
            if(Math.max(Math.abs(x),Math.abs(z))!=radius)continue;
            BlockPos feet=world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,spawn.offset(x,0,z));
            BlockPos floor=feet.below();
            if(feet.getY()<=world.getMinBuildHeight()+1 || feet.getY()>=world.getMaxBuildHeight()-2)continue;
            if(!world.getBlockState(floor).isFaceSturdy(world,floor,Direction.UP))continue;
            if(!world.getBlockState(feet).getCollisionShape(world,feet).isEmpty())continue;
            if(!world.getBlockState(feet.above()).getCollisionShape(world,feet.above()).isEmpty())continue;
            if(!world.getFluidState(feet).isEmpty()||!world.getFluidState(feet.above()).isEmpty())continue;
            return feet;
        }
        return null;
    }
    public static int request(CommandSourceStack source) {
        if(!source.hasPermission(2))return 0;
        MinecraftServer server=source.getServer();
        ServerLevel cosmic=server.getLevel(CosmicRealmEvents.REALM);
        if(cosmic==null){source.sendFailure(Component.literal("Realm of the Cosmic is unavailable."));return 0;}
        ServerLevel home=server.overworld();
        BlockPos spawn=safeLanding(home);
        if(spawn==null){source.sendFailure(Component.literal("Cosmic reset cancelled: no safe Overworld landing."));return 0;}
        for(ServerPlayer player:List.copyOf(cosmic.players())) {
            if(!player.teleportTo(home,spawn.getX()+.5,spawn.getY(),spawn.getZ()+.5,
                    Set.of(),player.getYRot(),player.getXRot())) {
                source.sendFailure(Component.literal("Cosmic reset cancelled: player evacuation failed."));return 0;
            }
        }
        if(!cosmic.players().isEmpty()) {
            source.sendFailure(Component.literal("Cosmic reset cancelled: players remain in the realm."));return 0;
        }
        try {
            Files.writeString(marker(server),"Realm of the Cosmic only\n",
                    StandardOpenOption.CREATE,StandardOpenOption.TRUNCATE_EXISTING);
        } catch(IOException ex) {
            TempleOfTheAxolotl.LOGGER.error("Cosmic reset marker failed",ex);
            source.sendFailure(Component.literal("Could not queue Cosmic reset: "+ex.getMessage()));return 0;
        }
        source.sendSuccess(()->Component.literal("Cosmic reset queued. STOP the server/close the world, "
                +"then restart. Only Realm of the Cosmic is regenerated; ALL cosmic builds and palace there will be erased."),true);
        return 1;
    }
    @SubscribeEvent public static void stopped(ServerStoppedEvent event) {
        Path root=event.getServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        Path requested=root.resolve(MARKER);
        if(!Files.isRegularFile(requested))return;
        Path target=root.resolve("dimensions").resolve(TempleOfTheAxolotl.MODID)
                .resolve("realm_of_the_cosmic").normalize();
        if(!target.startsWith(root)||target.equals(root)) {
            TempleOfTheAxolotl.LOGGER.error("Refused unsafe Cosmic wipe path {}",target);return;
        }
        try {
            if(Files.exists(target)) try(var walk=Files.walk(target)) {
                for(Path part:walk.sorted(Comparator.reverseOrder()).toList())Files.delete(part);
            }
            Files.deleteIfExists(requested);
            TempleOfTheAxolotl.LOGGER.warn("Realm of the Cosmic reset complete: {}; Temple preserved.",target);
        } catch(IOException ex) {
            TempleOfTheAxolotl.LOGGER.error("Cosmic reset unsuccessful; marker retained",ex);
        }
    }
}
