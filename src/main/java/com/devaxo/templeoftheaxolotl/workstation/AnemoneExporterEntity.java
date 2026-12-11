package com.devaxo.templeoftheaxolotl.workstation;

import com.devaxo.templeoftheaxolotl.reef.ReefAutomation;
import com.devaxo.templeoftheaxolotl.reef.ReefFrequencyStorage;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Templates only. No filter slot contains an actual transferable item. */
public final class AnemoneExporterEntity extends BlockEntity implements MenuProvider {
    private final SimpleContainer filters=new SimpleContainer(9){@Override public void setChanged(){super.setChanged();AnemoneExporterEntity.this.setChanged();}};
    private int cursor;
    public AnemoneExporterEntity(BlockPos p,BlockState s){super(Workstations.EXPORTER_ENTITY.get(),p,s);}
    public Container filters(){return filters;}
    @Override public Component getDisplayName(){return Component.translatable("block.temple_of_the_axolotl.anemone_exporter");}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player p){return new AnemoneExporterMenu(id,inv,worldPosition,filters);}
    @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider reg){super.saveAdditional(t,reg);ListTag list=new ListTag();for(int i=0;i<9;i++){var s=filters.getItem(i);if(s.isEmpty())continue;var entry=new CompoundTag();entry.putInt("Slot",i);entry.put("Sample",s.copyWithCount(1).save(reg));list.add(entry);}t.put("Filters",list);t.putInt("Cursor",cursor);}
    @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider reg){super.loadAdditional(t,reg);filters.clearContent();for(var raw:t.getList("Filters",Tag.TAG_COMPOUND)){var n=(CompoundTag)raw;int i=n.getInt("Slot");var s=ItemStack.parseOptional(reg,n.getCompound("Sample"));if(i>=0&&i<9&&!s.isEmpty())filters.setItem(i,s.copyWithCount(1));}cursor=Math.floorMod(t.getInt("Cursor"),9);}
    static void tick(Level l,BlockPos p,BlockState state,AnemoneExporterEntity be){
        if(!(l instanceof ServerLevel server)||l.getGameTime()%8!=0)return;
        boolean any=false;for(int i=0;i<9;i++)if(!be.filters.getItem(i).isEmpty()){any=true;break;}if(!any)return;
        var target=p.relative(state.getValue(AnemoneExporterBlock.FACING));
        if(!server.hasChunk(target.getX()>>4,target.getZ()>>4)||!(server.getBlockEntity(target) instanceof KelpDriveEntity drive))return;
        var frequency=ReefAutomation.frequency(server,target);if(frequency==null)return;
        var handler=drive.automation();var storage=ReefFrequencyStorage.get(server);
        // Commit at most one stack per operation; prefer a matching input slot before an empty one.
        // The server thread owns both inventories; no callback, packet or async work intervenes.
        filtersLoop: for(int checked=0;checked<9;checked++){
            int f=be.cursor;be.cursor=(be.cursor+1)%9;ItemStack sample=be.filters.getItem(f);if(sample.isEmpty())continue;
            ItemStack batch=sample.copyWithCount(sample.getMaxStackSize());
            for(int pass=0;pass<2;pass++)for(int slot=0;slot<KelpDriveEntity.SIDE;slot++){
                var current=handler.getStackInSlot(slot);if(pass==0?current.isEmpty()||!ItemStack.isSameItemSameComponents(current,sample):!current.isEmpty())continue;
                int capacity=batch.getCount()-handler.insertItem(slot,batch,true).getCount();if(capacity<=0)continue;
                var removed=storage.extract(frequency,sample,capacity);if(removed.isEmpty())continue filtersLoop;
                // KelpDrive's synchronous input insertion was just simulated. Commit exactly the extracted amount.
                var leftover=handler.insertItem(slot,removed,false);
                if(!leftover.isEmpty()){
                    int restored=ReefAutomation.deposit(server,frequency,leftover);leftover.shrink(restored);
                    if(!leftover.isEmpty())Containers.dropItemStack(server,p.getX()+.5,p.getY()+.5,p.getZ()+.5,leftover);
                }
                be.setChanged();return;
            }
        }
    }
}
