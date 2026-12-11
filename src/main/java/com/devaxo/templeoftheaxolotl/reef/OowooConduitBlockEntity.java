package com.devaxo.templeoftheaxolotl.reef;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import com.devaxo.templeoftheaxolotl.entity.AbyssalAxolotlEntity;
import java.util.UUID;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;

/** Physical connection scan; no simulated power, ownership or chunk tickets. */
public final class OowooConduitBlockEntity extends BlockEntity {
    private CompoundTag virtualSnapshot=new CompoundTag();
    public CompoundTag visualSnapshot(){return virtualSnapshot.copy();}
    private UUID assignedNoodle;
    private UUID assignedOwner;
    private UUID activeNoodle;
    private UUID activeOwner;
    private OowooAquariumNetwork.Graph lastGraph;
    private long graphTick=Long.MIN_VALUE;
    private boolean overloaded;
    public boolean isOverloaded(){return overloaded;}
    public OowooAquariumNetwork.Graph network() {
        if(!(level instanceof ServerLevel server))return new OowooAquariumNetwork.Graph(
                java.util.Map.of(),java.util.Set.of(),java.util.Set.of(),java.util.Set.of(),0,false);
        long now=server.getGameTime();
        if(lastGraph==null || now-graphTick>=10L || now<graphTick){
            lastGraph=OowooAquariumNetwork.fromConduit(server,worldPosition);
            graphTick=now;
        }
        return lastGraph;
    }
    private void updateNetwork(ServerLevel server){
        var graph=network();
        boolean next=graph.overloaded();
        if(next!=overloaded){overloaded=next;setChanged();}
        if(server.getGameTime()%10L!=0L)return;

        // All controllers on one cable component share one channel budget:
        // four machine channels and two Reef slots per LIVE powered conduit.
        // Elect one writer to prevent controller order from flickering cable states.
        // Unpowered Conduits and cable branches consume NO channels.
        BlockPos writer=worldPosition;
        for(BlockPos other:graph.controllers())
            if(other.asLong()<writer.asLong())writer=other;
        if(!writer.equals(worldPosition))return;

        // A conduit contributes power only while its own assigned Noodle is REALLY
        // docked. A second, empty conduit must never suppress a live Noodle elsewhere.
        // Use the shortest BFS distance from an ACTIVE source for the animated pulses.
        java.util.Map<BlockPos,Integer> nearestPoweredDistances=new java.util.HashMap<>();
        boolean anyPowered=false;
        if(!next){
            for(BlockPos controllerPos:graph.controllers()){
                if(!(server.getBlockEntity(controllerPos) instanceof OowooConduitBlockEntity source)
                        || !source.hasLiveNoodlePower())continue;
                // The writer's graph already evaluated the whole shared pool.
                // Do not use another source's potentially stale cached overload.
                var sourceGraph=source.network();
                anyPowered=true;
                for(var entry:sourceGraph.cables().entrySet())
                    nearestPoweredDistances.merge(entry.getKey(),entry.getValue(),Math::min);
            }
        }
        for(var entry:graph.cables().entrySet()){
            BlockPos p=entry.getKey();BlockState state=server.getBlockState(p);
            if(!(state.getBlock() instanceof AquariumCableBlock))continue;
            BlockState nextState=state.setValue(AquariumCableBlock.ACTIVE,anyPowered)
                    .setValue(AquariumCableBlock.OVERLOADED,next);
            if(nextState!=state)server.setBlock(p,nextState,3);
            if(server.getBlockEntity(p) instanceof AquariumCableBlockEntity cable)
                cable.setHopDistance(nearestPoweredDistances.getOrDefault(p,entry.getValue()));
        }
    }

    public UUID assignedNoodleId() { return assignedNoodle; }
    public UUID assignedOwnerId() { return assignedOwner; }
    public boolean isAssignedTo(UUID noodleId) { return noodleId != null && noodleId.equals(assignedNoodle); }
    public boolean assign(net.minecraft.server.level.ServerPlayer player, UUID noodleId) {
        if(!(level instanceof ServerLevel server)||player.distanceToSqr(worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5)>64||assignedNoodle!=null)return false;
        if(!com.devaxo.templeoftheaxolotl.entity.AbyssalCompanionRegistry.dockableNoodles(player).contains(noodleId))return false;
        if(!ReefFrequencyRegistry.get(server).register(noodleId,player.getUUID(),com.devaxo.templeoftheaxolotl.entity.AbyssalCompanionRegistry.dockingName(player,noodleId)))return false;
        CompoundTag snapshot=com.devaxo.templeoftheaxolotl.entity.AbyssalCompanionRegistry.dockVirtual(player,noodleId,server,worldPosition);
        if(snapshot==null)return false;
        assignedNoodle=noodleId;assignedOwner=player.getUUID();virtualSnapshot=snapshot;activeNoodle=noodleId;activeOwner=assignedOwner;lastGraph=null;syncVisual();
        com.devaxo.templeoftheaxolotl.entity.AbyssalCompanionRegistry.sync(player);return true;
    }
    private void syncVisual(){setChanged();if(level instanceof ServerLevel s)s.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);}
    public void releaseOnBreak(){if(!(level instanceof ServerLevel server))return;var owner=assignedOwner;var id=assignedNoodle;
        if(id!=null&&owner!=null){VirtualNoodleDocks.get(server).release(id,owner,server,worldPosition);var entity=server.getEntity(id);if(entity instanceof AbyssalAxolotlEntity a){a.getPersistentData().remove("ReefDockTarget");a.setReefSeatCollision(false);a.setOrderedToSit(false);a.noPhysics=false;}}
        assignedNoodle=null;assignedOwner=null;activeNoodle=null;activeOwner=null;virtualSnapshot=new CompoundTag();lastGraph=null;syncVisual();
        if(owner!=null&&id!=null){var p=server.getServer().getPlayerList().getPlayer(owner);if(p!=null)com.devaxo.templeoftheaxolotl.entity.AbyssalCompanionRegistry.releaseVirtual(p,id);}
    }
    /** Unmasked contribution to the shared channel pool (independent of overload). */
    public boolean hasLiveNoodlePower() { return activeNoodle != null && activeOwner != null; }
    /** Live server-only power. Never trust a saved UUID as proof of seating. */
    public boolean isPowered() { return hasLiveNoodlePower() && !overloaded; }
    public UUID activeFrequencyId() { return isPowered() ? activeNoodle : null; }
    public UUID activeOwnerId() { return isPowered() ? activeOwner : null; }
    public boolean clearAssignment(net.minecraft.server.level.ServerPlayer p){if(assignedOwner==null||!assignedOwner.equals(p.getUUID()))return false;releaseOnBreak();return true;}
    public static void serverTick(Level level,BlockPos pos,BlockState state,OowooConduitBlockEntity conduit){
        if(!(level instanceof ServerLevel server))return;
        // Convert old physical seats only with the actual owner and loaded original available. Never spawn a replacement.
        if(conduit.assignedNoodle!=null&&conduit.virtualSnapshot.isEmpty()){
            var owner=conduit.assignedOwner==null?null:server.getServer().getPlayerList().getPlayer(conduit.assignedOwner);
            if(owner!=null&&server.getEntity(conduit.assignedNoodle) instanceof AbyssalAxolotlEntity a&&a.isOwnedBy(owner)){
                var snap=com.devaxo.templeoftheaxolotl.entity.AbyssalCompanionRegistry.dockVirtual(owner,conduit.assignedNoodle,server,pos);
                if(snap!=null){conduit.virtualSnapshot=snap;conduit.syncVisual();com.devaxo.templeoftheaxolotl.entity.AbyssalCompanionRegistry.sync(owner);}
            }
        }
        if(!state.getValue(OowooConduitBlock.TANK)&&(conduit.assignedNoodle==null||!conduit.virtualSnapshot.isEmpty())&&server.getGameTime()%40==0){if(OowooConduitBlock.expand(server,pos,state))state=server.getBlockState(pos);}
        UUID nextNoodle=null,nextOwner=null;
        if(!conduit.virtualSnapshot.isEmpty()&&VirtualNoodleDocks.get(server).matches(conduit.assignedNoodle,conduit.assignedOwner,server,pos)){
            var registry=ReefFrequencyRegistry.get(server);var id=conduit.assignedNoodle;var owner=conduit.assignedOwner;
            if(registry.register(id,owner,"Noodle")){nextNoodle=id;nextOwner=owner;registry.updateAnchor(id,server,pos);}
        }else if(conduit.virtualSnapshot.isEmpty()&&conduit.assignedNoodle!=null&&server.getEntity(conduit.assignedNoodle) instanceof AbyssalAxolotlEntity a&&a.reefIsDocked()){
            // Legacy occupied stations remain functional until their owner logs in to migrate.
            if(ReefFrequencyRegistry.get(server).register(a.getUUID(),a.getOwnerUUID(),a.getName().getString())){nextNoodle=a.getUUID();nextOwner=a.getOwnerUUID();ReefFrequencyRegistry.get(server).updateAnchor(nextNoodle,server,pos);}
        }
        boolean powered = nextNoodle != null && nextOwner != null;
        // Vanilla Soul Speed soul particles; server broadcasts to nearby clients only.
        if (powered && server.getGameTime() % 8L == 0L) {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL,
                    pos.getX() + (state.getValue(OowooConduitBlock.TANK)?1:.5), pos.getY() + 1.02, pos.getZ() + (state.getValue(OowooConduitBlock.TANK)?1:.5),
                    2, 0.36, 0.15, 0.36, 0.025);
        }
        // Update live frequency before re-evaluating endpoint power.
        if (!java.util.Objects.equals(conduit.activeNoodle,nextNoodle)
                || !java.util.Objects.equals(conduit.activeOwner,nextOwner)) {
            conduit.activeNoodle=nextNoodle; conduit.activeOwner=nextOwner;
            conduit.lastGraph=null; conduit.setChanged();
        }
        if (server.getGameTime() % 10L == 0L || conduit.lastGraph==null) conduit.updateNetwork(server);
        powered = conduit.isPowered();
        if(powered && server.getGameTime()%20==0){
            var owner=server.getServer().getPlayerList().getPlayer(conduit.activeOwnerId());
            if(owner!=null){
                com.devaxo.templeoftheaxolotl.quest.QuestProgress.signal(owner,135);
                if(conduit.connectedReefCount()>0)com.devaxo.templeoftheaxolotl.quest.QuestProgress.signal(owner,137);
                if(conduit.activeNoodleHasHoming())com.devaxo.templeoftheaxolotl.quest.QuestProgress.signal(owner,147);
            }
        }
        boolean physicallyDocked = nextNoodle != null;
        if (state.getValue(OowooConduitBlock.ACTIVE) != powered
                || state.getValue(OowooConduitBlock.DOCKED) != physicallyDocked) {
            server.setBlock(pos, state.setValue(OowooConduitBlock.ACTIVE,powered)
                    .setValue(OowooConduitBlock.DOCKED,physicallyDocked),3);
        }
        if (server.getGameTime() % 20 == 0) ReefChunkTickets.update(server, conduit, powered);
        // Lightweight cyan power ripple: four particles every 4 ticks, descending from top to bottom.
        // Visual only; never loads chunks or alters the Noodle's combat goals.
        if (powered && server.getGameTime() % 4L == 0L) {
            double progress = (server.getGameTime() % 40L) / 40.0;
            double y = pos.getY() + 1.02 - progress * 0.98;
            var dust = new net.minecraft.core.particles.DustParticleOptions(
                    new org.joml.Vector3f(0.18f, 0.92f, 1.0f), 0.8f);
            for (int side = 0; side < 4; side++) {
                double x = pos.getX() + (side == 0 ? 0.06 : side == 1 ? 0.94 : 0.5);
                double z = pos.getZ() + (side == 2 ? 0.06 : side == 3 ? 0.94 : 0.5);
                server.sendParticles(dust, x, y, z, 1, 0.02, 0.015, 0.02, 0.0);
            }
        }
        if (!java.util.Objects.equals(conduit.activeNoodle, nextNoodle)
                || !java.util.Objects.equals(conduit.activeOwner, nextOwner)) {
            conduit.activeNoodle = nextNoodle;
            conduit.activeOwner = nextOwner;
            conduit.setChanged();
        }
    }

    public boolean activeNoodleHasHoming(){if(!isPowered())return false;if(!virtualSnapshot.isEmpty())return com.devaxo.templeoftheaxolotl.entity.NoodleInnates.readTraits(virtualSnapshot).contains("homing");if(level instanceof ServerLevel s&&s.getEntity(activeNoodle) instanceof AbyssalAxolotlEntity a)return com.devaxo.templeoftheaxolotl.entity.NoodleInnates.readTraits(a.saveWithoutId(new CompoundTag())).contains("homing");return false;}
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries){var n=new CompoundTag();if(!virtualSnapshot.isEmpty()){var visual=new CompoundTag();visual.putBoolean("Spectral",virtualSnapshot.getBoolean("Spectral"));n.put("VirtualNoodle",visual);}return n;}
    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket(){return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);}
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if(!virtualSnapshot.isEmpty())tag.put("VirtualNoodle",virtualSnapshot.copy());
        if (assignedNoodle != null && assignedOwner != null) {
            tag.putUUID("ReefAssignedNoodle", assignedNoodle);
            tag.putUUID("ReefAssignedOwner", assignedOwner);
        }
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        virtualSnapshot=tag.getCompound("VirtualNoodle").copy();
        assignedNoodle = tag.hasUUID("ReefAssignedNoodle") ? tag.getUUID("ReefAssignedNoodle") : null;
        assignedOwner = tag.hasUUID("ReefAssignedOwner") ? tag.getUUID("ReefAssignedOwner") : null;
        activeNoodle = null;
        activeOwner = null;
    }
    @Override public void setRemoved() {
        if (level instanceof ServerLevel server) ReefChunkTickets.release(server, getBlockPos());
        super.setRemoved();
    }

    public OowooConduitBlockEntity(BlockPos pos, BlockState state) {
        super(ReefBlockEntities.CONDUIT.get(), pos, state);
    }
    public Direction chestFace() { return getBlockState().getValue(OowooConduitBlock.FACING); }
    public BlockPos chestPosition() { return worldPosition.relative(chestFace()); }
    public boolean hasAbyssalChest(){
        if(level==null)return false;
        for(BlockPos p:network().workstations())
            if(level.getBlockEntity(p) instanceof com.devaxo.templeoftheaxolotl.block.AbyssalChestEntity)return true;
        return false;
    }
    public int connectedReefCount(){return network().reefs().size();}
    public int installedDriveEntryCapacity(){
        if(level==null)return 0;
        int total=0;
        for(BlockPos p:network().reefs())
            if(level.getBlockEntity(p) instanceof CoralReefBlockEntity reef)total+=reef.totalEntryCapacity();
        return total;
    }
    public java.util.List<ReefDriveTier> installedDriveTiers(){
        if(level==null)return java.util.List.of();
        java.util.List<ReefDriveTier> result=new java.util.ArrayList<>();
        for(BlockPos p:network().reefs()){
            if(level.getBlockEntity(p) instanceof CoralReefBlockEntity reef)
                for(int i=0;i<CoralReefBlockEntity.SOCKETS;i++){
                    ReefDriveTier tier=ReefDriveTier.of(reef.getDrive(i));
                    if(tier!=null)result.add(tier);
                }
        }
        return java.util.List.copyOf(result);
    }
    public boolean hasDivineCluster(){
        if(level==null)return false;
        for(BlockPos p:network().workstations())
            if(level.getBlockState(p).is(ModBlocks.DIVINE_CLUSTER.get()))return true;
        return false;
    }
}
