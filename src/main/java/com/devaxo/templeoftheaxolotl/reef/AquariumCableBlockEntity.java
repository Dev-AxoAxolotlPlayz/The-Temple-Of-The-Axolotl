package com.devaxo.templeoftheaxolotl.reef;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Distance from powered conduit is synced for continuous travelling border pulses. */
public final class AquariumCableBlockEntity extends BlockEntity {
    private int hopDistance;
    public AquariumCableBlockEntity(BlockPos pos,BlockState state) {
        super(ReefBlockEntities.AQUARIUM_CABLE.get(),pos,state);
    }
    public int hopDistance(){return hopDistance;}
    public void setHopDistance(int distance){
        if(hopDistance==distance)return;
        hopDistance=Math.max(0,Math.min(8192,distance));setChanged();
        if(level!=null && !level.isClientSide)
            level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider registries){
        super.saveAdditional(tag,registries);tag.putInt("OowooDistance",hopDistance);
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider registries){
        super.loadAdditional(tag,registries);hopDistance=tag.getInt("OowooDistance");
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {return saveWithoutMetadata(registries);}
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
}
