package com.devaxo.templeoftheaxolotl.palace;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Single stored item; no frame entity or tick needed. */
public final class CelestialWallDisplayEntity extends BlockEntity {
 private ItemStack item=ItemStack.EMPTY;
 private int rotation;
 public CelestialWallDisplayEntity(BlockPos pos,BlockState state){super(PalaceArmory.WALL_ENTITY.get(),pos,state);}
 public ItemStack item(){return item;}
 public int rotation(){return rotation;}
 public int signal(){return item.isEmpty()?0:rotation+1;}
 public boolean insert(ItemStack stack){if(!item.isEmpty()||stack.isEmpty())return false;item=stack.copyWithCount(1);rotation=0;sync();return true;}
 public void turn(){if(!item.isEmpty()){rotation=(rotation+1)&7;sync();}}
 public ItemStack take(){ItemStack result=item;item=ItemStack.EMPTY;rotation=0;sync();return result;}
 private void sync(){setChanged();if(level instanceof ServerLevel server){server.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);server.updateNeighbourForOutputSignal(worldPosition,getBlockState().getBlock());}}
 @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider provider){super.saveAdditional(tag,provider);if(!item.isEmpty())tag.put("DisplayedItem",item.save(provider));tag.putInt("Rotation",rotation);}
 @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider provider){super.loadAdditional(tag,provider);item=ItemStack.parseOptional(provider,tag.getCompound("DisplayedItem"));if(!item.isEmpty())item.setCount(1);rotation=item.isEmpty()?0:Math.floorMod(tag.getInt("Rotation"),8);}
 @Override public CompoundTag getUpdateTag(HolderLookup.Provider provider){return saveWithoutMetadata(provider);}
 @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
}
