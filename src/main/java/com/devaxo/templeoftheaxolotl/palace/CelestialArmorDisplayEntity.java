package com.devaxo.templeoftheaxolotl.palace;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Four persistent armor slots; tile data syncs on every inventory change. Never ticks. */
public final class CelestialArmorDisplayEntity extends BlockEntity {
 private int rotation;
 public int rotation(){return rotation;}
 public void setRotation(int n){rotation=Math.max(-90,Math.min(90,Math.abs(n)<=2?0:n));sync();}
 private final SimpleContainer inventory=new SimpleContainer(4){
   @Override public void setChanged(){super.setChanged();CelestialArmorDisplayEntity.this.sync();}
 };
 public CelestialArmorDisplayEntity(BlockPos pos,BlockState state){super(PalaceArmory.ENTITY.get(),pos,state);}
 public SimpleContainer inventory(){return inventory;}
 public ItemStack getArmor(int slot){return inventory.getItem(slot);}
 public void sync(){setChanged();if(level instanceof ServerLevel server)server.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);}
 @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider provider){super.saveAdditional(tag,provider);
    NonNullList<ItemStack> items=NonNullList.withSize(4,ItemStack.EMPTY);
    for(int i=0;i<4;i++)items.set(i,inventory.getItem(i));
    ContainerHelper.saveAllItems(tag,items,provider);tag.putInt("DisplayRotation",rotation);
 }
 @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider provider){super.loadAdditional(tag,provider);
    NonNullList<ItemStack> items=NonNullList.withSize(4,ItemStack.EMPTY);
    ContainerHelper.loadAllItems(tag,items,provider);rotation=Math.max(-90,Math.min(90,tag.getInt("DisplayRotation")));
    for(int i=0;i<4;i++)inventory.setItem(i,items.get(i));
 }
 @Override public CompoundTag getUpdateTag(HolderLookup.Provider provider){return saveWithoutMetadata(provider);}
 @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
}
