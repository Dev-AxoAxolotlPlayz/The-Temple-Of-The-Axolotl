package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Server-authoritative, local-only physical bridge. No frequency data is merged. */
public final class ReefDashboardNetwork {
    private ReefDashboardNetwork() {}

    /** Distinct cable-connected machines consume one channel each, regardless of contacted faces. */
    public enum WorkstationKind {
        FURNACE("Furnaces", "F"), SMOKER("Smokers", "S"),
        BLAST_FURNACE("Blasting", "B"), STONECUTTER("Stonecutters", "C"),
        GRINDSTONE("Grindstones", "G"), SMITHING("Smithing Tables", "T"),
        ANVIL("Anvils", "A"), CELESTIAL_GRINDSTONE("Celestial Grindstones", "⚒"),
        COSMIC_BREWING("Cosmic Brewing", "✦"), OOWOO_FURNACE("OowoO Furnaces", "O"), OOWOO_BLAST_FURNACE("OowoO Blast Furnaces", "B");
        public final String label;
        public final String symbol;
        WorkstationKind(String label, String symbol) { this.label = label; this.symbol = symbol; }
        public boolean cooks() { return this == FURNACE || this == SMOKER || this == BLAST_FURNACE; }
        public static WorkstationKind identify(net.minecraft.world.level.block.state.BlockState block) {
            if (block.is(ModBlocks.OOWOO_FURNACE.get()))return OOWOO_FURNACE;
            if (block.is(ModBlocks.OOWOO_BLAST_FURNACE.get()))return OOWOO_BLAST_FURNACE;
            if (block.is(ModBlocks.CELESTIAL_GRINDSTONE.get()))return CELESTIAL_GRINDSTONE;
            if (block.is(com.devaxo.templeoftheaxolotl.brewing.CosmicBrewingRegistries.STAND.get()))return COSMIC_BREWING;
            if (block.is(net.minecraft.world.level.block.Blocks.FURNACE)) return FURNACE;
            if (block.is(net.minecraft.world.level.block.Blocks.SMOKER)) return SMOKER;
            if (block.is(net.minecraft.world.level.block.Blocks.BLAST_FURNACE)) return BLAST_FURNACE;
            if (block.is(net.minecraft.world.level.block.Blocks.STONECUTTER)) return STONECUTTER;
            if (block.is(net.minecraft.world.level.block.Blocks.GRINDSTONE)) return GRINDSTONE;
            if (block.is(net.minecraft.world.level.block.Blocks.SMITHING_TABLE)) return SMITHING;
            if (block.is(net.minecraft.world.level.block.Blocks.ANVIL)
                    || block.is(net.minecraft.world.level.block.Blocks.CHIPPED_ANVIL)
                    || block.is(net.minecraft.world.level.block.Blocks.DAMAGED_ANVIL)) return ANVIL;
            return null;
        }
    }
    public record Workstation(UUID frequency,BlockPos conduit,BlockPos pos,WorkstationKind kind) {}
    public record Endpoint(UUID frequency,BlockPos conduitPos,int reefs,int drives) {}
    public static List<Endpoint> connected(ServerPlayer player,BlockPos dashboard){
        if(!(player.level() instanceof ServerLevel level)
                || !level.getBlockState(dashboard).is(ModBlocks.REEF_DASHBOARD.get()))return List.of();
        List<Endpoint> result=new ArrayList<>();
        Set<UUID> seenFrequencies=new HashSet<>();
        for(BlockPos p:OowooAquariumNetwork.controllersFor(level,dashboard)){
            if(!(level.getBlockEntity(p) instanceof OowooConduitBlockEntity conduit)
                    || !conduit.isPowered() || !player.getUUID().equals(conduit.activeOwnerId())
                    || !conduit.network().workstations().contains(dashboard))continue;
            UUID id=conduit.activeFrequencyId();
            if(id==null || !ReefFrequencyRegistry.get(level).canAccess(id,player.getUUID())
                    || !seenFrequencies.add(id))continue;
            result.add(new Endpoint(id,p.immutable(),conduit.connectedReefCount(),conduit.installedDriveTiers().size()));
        }
        result.sort(Comparator.comparing(e->e.conduitPos().asLong()));
        return List.copyOf(result);
    }
    public static boolean hasPoweredConnection(ServerLevel level,BlockPos dashboard){
        if(!level.getBlockState(dashboard).is(ModBlocks.REEF_DASHBOARD.get()))return false;
        for(BlockPos p:OowooAquariumNetwork.controllersFor(level,dashboard))
            if(level.getBlockEntity(p) instanceof OowooConduitBlockEntity conduit
                    && conduit.isPowered() && conduit.network().workstations().contains(dashboard))return true;
        return false;
    }
    public static List<Workstation> workstations(ServerPlayer player,BlockPos dashboard){
        if(!(player.level() instanceof ServerLevel level))return List.of();
        Set<BlockPos> seen=new HashSet<>();List<Workstation> result=new ArrayList<>();
        for(Endpoint ep:connected(player,dashboard)){
            if(!(level.getBlockEntity(ep.conduitPos()) instanceof OowooConduitBlockEntity conduit))continue;
            for(BlockPos p:conduit.network().workstations()){
                if(!seen.add(p))continue;
                WorkstationKind kind=WorkstationKind.identify(level.getBlockState(p));
                if(kind==null)continue;
                if(kind.cooks() && !(level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity))continue;
                result.add(new Workstation(ep.frequency(),ep.conduitPos(),p.immutable(),kind));
            }
        }
        result.sort(Comparator.comparing((Workstation w)->w.kind().ordinal())
                .thenComparing(w->w.conduit().asLong()).thenComparing(w->w.pos().asLong()));
        return List.copyOf(result);
    }
    public static boolean canUseWorkstation(ServerPlayer player,BlockPos dashboard,BlockPos target,WorkstationKind kind){
        if(player==null || target==null || kind==null)return false;
        for(Workstation machine:workstations(player,dashboard))
            if(machine.pos().equals(target)&&machine.kind()==kind)return true;
        return false;
    }
    public static List<com.devaxo.templeoftheaxolotl.block.AbyssalChestEntity> connectedChests(
            ServerPlayer player,BlockPos dashboard){
        if(!(player.level() instanceof ServerLevel level))return List.of();
        Set<BlockPos> seen=new HashSet<>();
        List<com.devaxo.templeoftheaxolotl.block.AbyssalChestEntity> result=new ArrayList<>();
        for(Endpoint ep:connected(player,dashboard)){
            if(!(level.getBlockEntity(ep.conduitPos()) instanceof OowooConduitBlockEntity conduit))continue;
            for(BlockPos p:conduit.network().workstations()){
                if(!level.getChunkSource().hasChunk(p.getX() >> 4,p.getZ() >> 4))continue;
                if(!seen.add(p))continue;
                if(level.getBlockEntity(p) instanceof com.devaxo.templeoftheaxolotl.block.AbyssalChestEntity chest
                        && player.getUUID().equals(chest.owner()))result.add(chest);
            }
        }
        return List.copyOf(result);
    }
}
