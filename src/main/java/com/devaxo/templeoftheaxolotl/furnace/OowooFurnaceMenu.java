package com.devaxo.templeoftheaxolotl.furnace;
import com.devaxo.templeoftheaxolotl.reef.ReefDashboardNetwork;
import com.devaxo.templeoftheaxolotl.workstation.*;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
public final class OowooFurnaceMenu extends AbstractContainerMenu {
 private final boolean blasting;private final Container contents;private final BlockPos pos,dashboard;private final OowooFurnaceEntity furnace;private final ContainerData data;
 public OowooFurnaceMenu(int id,Inventory inv,BlockPos pos,BlockPos dash,boolean blasting){this(id,inv,new MachineInventory(37,()->3,9),pos,dash,blasting);}
 public OowooFurnaceMenu(int id,Inventory inv,Container c,BlockPos pos,BlockPos dash,boolean blasting){super(blasting?FurnaceRegistries.BLAST_MENU.get():FurnaceRegistries.MENU.get(),id);this.blasting=blasting;contents=c;this.pos=pos;dashboard=dash;furnace=inv.player.level().getBlockEntity(pos) instanceof OowooFurnaceEntity f?f:null;
 data=new ContainerData(){final int[] values=new int[5];public int get(int i){if(furnace!=null&&!inv.player.level().isClientSide)return switch(i){case 0->furnace.progress();case 1->furnace.duration();case 2->Math.min(32767,furnace.credits());case 4->furnace.upgrade();default->furnace.powered()?1:0;};return values[i];}public void set(int i,int v){values[i]=v;}public int getCount(){return 5;}};addDataSlots(data);c.startOpen(inv.player);
 for(int i=0;i<9;i++)addSlot(new MachineSlot(c,i,8+i%3*18,24+i/3*18,()->MachineUpgrade.multiplier(false,data.get(4))){@Override public boolean mayPlace(ItemStack s){return OowooFurnaceEntity.accepts(inv.player.level(),s,blasting);}});
 addSlot(new Slot(c,9,26,84){@Override public boolean mayPlace(ItemStack s){return s.getBurnTime(OowooFurnaceEntity.recipeType(blasting))>0;}});
 for(int i=0;i<27;i++)addSlot(new MachineSlot(c,10+i,82+i%9*18,24+i/9*18,()->MachineUpgrade.multiplier(false,data.get(4))){@Override public boolean mayPlace(ItemStack s){return false;}@Override public void onTake(Player p,ItemStack s){super.onTake(p,s);if(furnace!=null)furnace.award(p);}});
 for(int y=0;y<3;y++)for(int x=0;x<9;x++)addSlot(new Slot(inv,x+y*9+9,46+x*18,124+y*18));for(int x=0;x<9;x++)addSlot(new Slot(inv,x,46+x*18,182));}
 public int progress(){return data.get(0);}public int duration(){return data.get(1);}public int credits(){return data.get(2);}public boolean powered(){return data.get(3)!=0;}
 @Override public boolean stillValid(Player p){if(p.level().isClientSide)return true;if(!(p instanceof ServerPlayer sp)||furnace==null||furnace.isRemoved())return false;return dashboard!=null?ReefDashboardNetwork.canUseWorkstation(sp,dashboard,pos,(blasting?ReefDashboardNetwork.WorkstationKind.OOWOO_BLAST_FURNACE:ReefDashboardNetwork.WorkstationKind.OOWOO_FURNACE)):AbstractContainerMenu.stillValid(ContainerLevelAccess.create(p.level(),pos),p,blasting?ModBlocks.OOWOO_BLAST_FURNACE.get():ModBlocks.OOWOO_FURNACE.get());}
 @Override public void clicked(int i,int button,ClickType type,Player p){if(i>=0&&i<37){var slot=slots.get(i);var item=slot.getItem();if(item.getCount()>item.getMaxStackSize()&&type!=ClickType.QUICK_MOVE){if(type==ClickType.PICKUP&&getCarried().isEmpty()){var taken=slot.remove(button==1?Math.min(item.getMaxStackSize(),(item.getCount()+1)/2):item.getMaxStackSize());setCarried(taken);slot.onTake(p,taken);}else if(type==ClickType.PICKUP&&slot.mayPlace(getCarried())&&ItemStack.isSameItemSameComponents(item,getCarried())){int n=Math.min(button==1?1:getCarried().getCount(),Math.max(0,slot.getMaxStackSize(item)-item.getCount()));item.grow(n);getCarried().shrink(n);slot.setChanged();}return;}}super.clicked(i,button,type,p);}
 @Override public ItemStack quickMoveStack(Player p,int index){if(index<0||index>=slots.size())return ItemStack.EMPTY;Slot slot=slots.get(index);if(!slot.hasItem())return ItemStack.EMPTY;ItemStack s=slot.getItem(),copy=s.copy();if(index<37){if(!moveItemStackTo(s,37,73,true))return ItemStack.EMPTY;}else if(OowooFurnaceEntity.accepts(p.level(),s,blasting)){if(!moveItemStackTo(s,0,9,false))return ItemStack.EMPTY;}else if(s.getBurnTime(OowooFurnaceEntity.recipeType(blasting))>0){if(!moveItemStackTo(s,9,10,false))return ItemStack.EMPTY;}else return ItemStack.EMPTY;if(s.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();slot.onTake(p,s);return copy;}
 @Override public void removed(Player p){super.removed(p);contents.stopOpen(p);}
}
