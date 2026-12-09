package com.devaxo.templeoftheaxolotl.reef;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class CelestialGrindstoneMenu extends AbstractContainerMenu {
    private final CelestialGrindstoneEntity machine;
    private final BlockPos position;
    private final BlockPos remoteDashboard;
    private final ContainerData data;
    public CelestialGrindstoneMenu(int id,Inventory inv,BlockPos position){
        this(id,inv,inv.player.level().getBlockEntity(position) instanceof CelestialGrindstoneEntity e?e:null,position,null);
    }
    public CelestialGrindstoneMenu(int id,Inventory inv,CelestialGrindstoneEntity machine){
        this(id,inv,machine,machine.getBlockPos(),null);
    }
    public CelestialGrindstoneMenu(int id,Inventory inv,CelestialGrindstoneEntity machine,BlockPos dashboard){
        this(id,inv,machine,machine.getBlockPos(),dashboard);
    }
    private CelestialGrindstoneMenu(int id,Inventory inv,CelestialGrindstoneEntity machine,BlockPos pos,BlockPos remote){
        super(ReefDashboardMenuTypes.GRINDSTONE.get(),id);
        this.machine=machine;this.position=pos.immutable();this.remoteDashboard=remote;
        var inventory=machine==null?new SimpleContainer(12):machine.items;
        addSlot(new Slot(inventory,0,40,50){
            @Override public boolean mayPlace(ItemStack stack){return !stack.isEmpty();}
        });
        addSlot(new Slot(inventory,1,69,50){
            @Override public boolean mayPlace(ItemStack stack){return stack.is(Items.BOOK)||stack.isDamageableItem();}
        });
        addSlot(new Slot(inventory,2,133,50){
            @Override public boolean mayPlace(ItemStack stack){return false;}
        });
        for(int i=3;i<12;i++){
            int index=i;
            addSlot(new Slot(inventory,index,181+(i-3)%3*18,43+(i-3)/3*18){
                @Override public int getMaxStackSize(){return 1;}
            });
        }
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)
            addSlot(new Slot(inv,9+row*9+col,40+col*18,147+row*18));
        for(int col=0;col<9;col++)addSlot(new Slot(inv,col,40+col*18,205));
        this.data=machine==null || inv.player.level().isClientSide?new SimpleContainerData(4):new ContainerData(){
            @Override public int get(int index){return switch(index){
                case 0->machine.storedExperience()&0xffff;
                case 1->(machine.storedExperience()>>>16)&0xffff;
                case 2->machine.automation()?1:0;
                case 3->machine.whitelist()?1:0;
                default->0;
            };}
            @Override public void set(int index,int value){}
            @Override public int getCount(){return 4;}
        };
        addDataSlots(data);
    }
    public int xpAmount(){return (data.get(0)&0xffff)|((data.get(1)&0xffff)<<16);}
    public boolean automation(){return data.get(2)!=0;}
    public boolean whitelist(){return data.get(3)!=0;}
    @Override public boolean clickMenuButton(Player player,int id){
        if(machine==null || !(player instanceof ServerPlayer) || !stillValid(player))return false;
        switch(id){
            case 0->machine.setAutomation(!machine.automation());
            case 1->machine.setWhitelist(!machine.whitelist());
            case 2->{
                int value=machine.takeExperience();
                if(value>0)com.devaxo.templeoftheaxolotl.event.ProgressionEnchantments.transfer(player,value);
            }
            default->{return false;}
        }
        broadcastChanges();return true;
    }
    @Override public boolean stillValid(Player player){
        if(player.level().getBlockEntity(position)!=machine)return false;
        if(remoteDashboard!=null && player instanceof ServerPlayer server)
            return server.distanceToSqr(remoteDashboard.getX()+.5,remoteDashboard.getY()+.5,remoteDashboard.getZ()+.5)<=64
                && ReefDashboardNetwork.canUseWorkstation(server,remoteDashboard,position,
                    ReefDashboardNetwork.WorkstationKind.CELESTIAL_GRINDSTONE);
        return player.distanceToSqr(position.getX()+.5,position.getY()+.5,position.getZ()+.5)<=64;
    }
    @Override public ItemStack quickMoveStack(Player player,int index){
        if(index<0 || index>=slots.size())return ItemStack.EMPTY;
        Slot slot=slots.get(index);
        if(!slot.hasItem())return ItemStack.EMPTY;
        ItemStack original=slot.getItem(),copy=original.copy();
        if(index<12){
            if(!moveItemStackTo(original,12,48,true))return ItemStack.EMPTY;
        }else if(!moveItemStackTo(original,original.is(Items.BOOK)?1:0,2,false)){
            return ItemStack.EMPTY;
        }
        if(original.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        return copy;
    }
}
