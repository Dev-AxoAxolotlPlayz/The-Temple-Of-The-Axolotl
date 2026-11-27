package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.event.StarryOowooShield;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Single-item display, with powered OowoO charging for plated Celestial armor. */
public final class StarryPedestalEntity extends BlockEntity implements software.bernie.geckolib.animatable.GeoBlockEntity {
    private final software.bernie.geckolib.animatable.instance.AnimatableInstanceCache geoCache = software.bernie.geckolib.util.GeckoLibUtil.createInstanceCache(this);
    @Override public void registerControllers(software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar controllers) { }
    @Override public software.bernie.geckolib.animatable.instance.AnimatableInstanceCache getAnimatableInstanceCache() { return geoCache; }
    /** Immediate local visual reset; the server still owns actual inventory changes. */
    public void clearClientPreview() {
        if (level != null && level.isClientSide) held = ItemStack.EMPTY;
    }

    private ItemStack held = ItemStack.EMPTY;
    private boolean arcActive;
    /** True only while a connected controller is actually charging the stored item. */
    public boolean arcActive(){return arcActive && !held.isEmpty();}
    private void setArcActive(boolean active){
        if(arcActive!=active){arcActive=active;sync();}
    }
    public StarryPedestalEntity(BlockPos pos,BlockState state){super(ReefBlockEntities.STARRY_PEDESTAL.get(),pos,state);}
    public ItemStack held(){return held.copy();}
    public boolean insert(ItemStack stack){
        if(!held.isEmpty() || stack.isEmpty())return false;
        held=stack.copyWithCount(1);setArcActive(false);sync();return true;
    }
    public ItemStack extract(){ItemStack result=held;held=ItemStack.EMPTY;setArcActive(false);sync();return result;}
    private void sync(){
        setChanged();
        if (level instanceof ServerLevel server) {
            // Send both block-entity update packets and a fresh chunk block
            // update so every tracking client invalidates the old item render.
            server.getChunkSource().blockChanged(worldPosition);
            server.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);
        }
    }
    public static void serverTick(Level level,BlockPos pos,BlockState state,StarryPedestalEntity pedestal){
        if(!(level instanceof ServerLevel server) || server.getGameTime()%2 != 0)return;
        boolean powered=!pedestal.held.isEmpty()
                && StarryOowooShield.capacity(pedestal.held)>0
                && StarryOowooShield.charge(pedestal.held)<StarryOowooShield.capacity(pedestal.held)
                && OowooAquariumNetwork.controllerFor(server,pos)!=null;
        pedestal.setArcActive(powered);
        if(powered && StarryOowooShield.recharge(pedestal.held,1)>0)pedestal.sync();
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider registries){
        super.saveAdditional(tag,registries);
        if(!held.isEmpty())tag.put("DisplayedItem",held.save(registries));
        tag.putBoolean("ArcActive",arcActive);
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider registries){
        super.loadAdditional(tag,registries);
        held=ItemStack.parseOptional(registries,tag.getCompound("DisplayedItem"));
        arcActive=tag.getBoolean("ArcActive") && !held.isEmpty();
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider provider){return saveWithoutMetadata(provider);}
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
}
