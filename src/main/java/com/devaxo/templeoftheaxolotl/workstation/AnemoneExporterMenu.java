package com.devaxo.templeoftheaxolotl.workstation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

/** Ghost filters are copied from the real cursor, never consumed or extractable. */
public final class AnemoneExporterMenu extends AbstractContainerMenu {
    private final BlockPos pos;
    public AnemoneExporterMenu(int id,Inventory inv,BlockPos p){this(id,inv,p,new SimpleContainer(9));}
    public AnemoneExporterMenu(int id,Inventory inv,BlockPos p,Container filters){
        super(Workstations.EXPORTER_MENU.get(),id);pos=p;
        for(int i=0;i<9;i++)addSlot(new Slot(filters,i,8+i*18,38){
            @Override public boolean mayPlace(ItemStack stack){return false;}
            @Override public boolean mayPickup(Player player){return false;}
            @Override public int getMaxStackSize(){return 1;}
        });
        for(int i=0;i<27;i++)addSlot(new Slot(inv,i+9,8+i%9*18,86+i/9*18));
        for(int i=0;i<9;i++)addSlot(new Slot(inv,i,8+i*18,144));
    }
    @Override public boolean stillValid(Player p){return AbstractContainerMenu.stillValid(ContainerLevelAccess.create(p.level(),pos),p,Workstations.EXPORTER.get());}
    @Override public void clicked(int slot,int button,ClickType type,Player p){
        if(slot>=0&&slot<9){if(type==ClickType.PICKUP&&stillValid(p)){slots.get(slot).set(button==1||getCarried().isEmpty()?ItemStack.EMPTY:getCarried().copyWithCount(1));if(!p.level().isClientSide)broadcastChanges();}return;}
        if(type==ClickType.PICKUP_ALL||type==ClickType.QUICK_MOVE||type==ClickType.QUICK_CRAFT)return;
        super.clicked(slot,button,type,p);
    }
    @Override public ItemStack quickMoveStack(Player p,int i){return ItemStack.EMPTY;}
}
