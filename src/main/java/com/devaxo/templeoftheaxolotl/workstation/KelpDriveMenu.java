package com.devaxo.templeoftheaxolotl.workstation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
public final class KelpDriveMenu extends AbstractContainerMenu {
 private final BlockPos pos;private final KelpDriveEntity drive;private final ContainerData data;
 public KelpDriveMenu(int id,Inventory inv,BlockPos p){this(id,inv,p,new MachineInventory(54,()->4,-1));}
 public KelpDriveMenu(int id,Inventory inv,BlockPos p,Container c){super(Workstations.DRIVE_MENU.get(),id);pos=p;drive=inv.player.level().getBlockEntity(p) instanceof KelpDriveEntity d?d:null;
 data=new ContainerData(){private final int[] local={1,1,0,0,0,0};public int get(int i){return drive!=null&&!inv.player.level().isClientSide?(i==5?drive.upgrade():i==4?(drive.direct()?1:0):i<2?((i==0?drive.push():drive.pull())?1:0):i==2?drive.storedXp()&65535:(drive.storedXp()>>>16)&65535):local[i];}public void set(int i,int v){local[i]=v;}public int getCount(){return 6;}};addDataSlots(data);
 for(int i=0;i<54;i++)addSlot(new MachineSlot(c,i,8+(i%27%9)*18+(i>=27?178:0),30+(i%27/9)*18,()->MachineUpgrade.multiplier(true,data.get(5))){@Override public boolean mayPlace(ItemStack stack){return getContainerSlot()<27;}});
 for(int i=0;i<27;i++)addSlot(new Slot(inv,i+9,97+(i%9)*18,112+(i/9)*18));for(int i=0;i<9;i++)addSlot(new Slot(inv,i,97+i*18,170));}
 public int storedXp(){return (data.get(2)&65535)|((data.get(3)&65535)<<16);}
 public boolean enabled(int i){return data.get(i)!=0;}
 @Override public boolean clickMenuButton(Player p,int i){if(i<0||i>3||!stillValid(p))return false;if(!p.level().isClientSide&&drive!=null){if(i==2&&p instanceof net.minecraft.server.level.ServerPlayer sp)drive.claimXp(sp);else drive.toggle(i);broadcastChanges();}return true;}
 @Override public boolean stillValid(Player p){return AbstractContainerMenu.stillValid(ContainerLevelAccess.create(p.level(),pos),p,Workstations.DRIVE.get());}
 @Override public void clicked(int i,int button,ClickType type,Player p){if(i>=0&&i<54){var slot=slots.get(i);var item=slot.getItem();if(item.getCount()>item.getMaxStackSize()&&type!=ClickType.QUICK_MOVE){if(type==ClickType.PICKUP&&getCarried().isEmpty())setCarried(slot.remove(button==1?Math.min(item.getMaxStackSize(),(item.getCount()+1)/2):item.getMaxStackSize()));else if(type==ClickType.PICKUP&&slot.mayPlace(getCarried())&&ItemStack.isSameItemSameComponents(item,getCarried())){int n=Math.min(button==1?1:getCarried().getCount(),Math.max(0,slot.getMaxStackSize(item)-item.getCount()));item.grow(n);getCarried().shrink(n);slot.setChanged();}return;}}super.clicked(i,button,type,p);}
 @Override public ItemStack quickMoveStack(Player p,int i){if(i<0||i>=slots.size())return ItemStack.EMPTY;var slot=slots.get(i);if(!slot.hasItem())return ItemStack.EMPTY;var original=slot.getItem();var copy=original.copy();if(!original.isEmpty()&&!moveItemStackTo(original,i<54?54:0,i<54?90:27,i<54))return ItemStack.EMPTY;if(original.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();slot.onTake(p,original);return copy;}
}