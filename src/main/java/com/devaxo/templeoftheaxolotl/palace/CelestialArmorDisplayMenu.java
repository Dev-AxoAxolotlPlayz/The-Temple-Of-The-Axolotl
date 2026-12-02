package com.devaxo.templeoftheaxolotl.palace;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.SimpleContainer;

/** Four exactly typed slots and atomic server-side armor swap (no loss or duplication). */
public final class CelestialArmorDisplayMenu extends AbstractContainerMenu {
 private static final EquipmentSlot[] EQUIP={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
 private final ContainerLevelAccess access;
 private final BlockPos pos;
 private final Container items;
 public CelestialArmorDisplayMenu(int id,Inventory player,BlockPos pos){this(id,player,ContainerLevelAccess.create(player.player.level(),pos),pos);}
 public CelestialArmorDisplayMenu(int id,Inventory player,ContainerLevelAccess access,BlockPos pos){
   super(PalaceArmory.MENU.get(),id);this.access=access;this.pos=pos;
   this.items=player.player.level().getBlockEntity(pos) instanceof CelestialArmorDisplayEntity be ? be.inventory():new SimpleContainer(4);
   for(int i=0;i<4;i++){
     final int idx=i;
     addSlot(new Slot(items,i,52+i*25,35){
       @Override public boolean mayPlace(ItemStack stack){return stack.getItem() instanceof ArmorItem armor && armor.getEquipmentSlot()==EQUIP[idx];}
       @Override public int getMaxStackSize(){return 1;}
     });
   }
   for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(player,9+row*9+col,8+col*18,84+row*18));
   for(int col=0;col<9;col++)addSlot(new Slot(player,col,8+col*18,142));
 }
 @Override public boolean stillValid(Player p){return stillValid(access,p,PalaceArmory.BLOCK.get());}
 @Override public boolean clickMenuButton(Player player,int id){
   if(id!=0||player.level().isClientSide||!stillValid(player))return false;
   if(!(player.level().getBlockEntity(pos) instanceof CelestialArmorDisplayEntity be))return false;
   // Validate all item types before changing either inventory.
   for(int i=0;i<4;i++){
     ItemStack fromPlayer=player.getItemBySlot(EQUIP[i]);
     if(!fromPlayer.isEmpty()&&!(fromPlayer.getItem() instanceof ArmorItem armor&&armor.getEquipmentSlot()==EQUIP[i]))return false;
   }
   ItemStack[] display=new ItemStack[4],wearing=new ItemStack[4];
   for(int i=0;i<4;i++){display[i]=be.getArmor(i).copy();wearing[i]=player.getItemBySlot(EQUIP[i]).copy();}
   for(int i=0;i<4;i++){player.setItemSlot(EQUIP[i],display[i]);be.inventory().setItem(i,wearing[i]);}
   be.sync();broadcastChanges();return true;
 }
 @Override public ItemStack quickMoveStack(Player player,int idx){
   if(idx<0||idx>=slots.size())return ItemStack.EMPTY;
   Slot slot=slots.get(idx);if(!slot.hasItem())return ItemStack.EMPTY;
   ItemStack stack=slot.getItem(),saved=stack.copy();
   if(idx<4){if(!moveItemStackTo(stack,4,40,true))return ItemStack.EMPTY;}
   else{
     if(!(stack.getItem() instanceof ArmorItem armor))return ItemStack.EMPTY;
     int target=-1;for(int i=0;i<4;i++)if(EQUIP[i]==armor.getEquipmentSlot()){target=i;break;}
     if(target<0||!moveItemStackTo(stack,target,target+1,false))return ItemStack.EMPTY;
   }
   if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
   if(stack.getCount()==saved.getCount())return ItemStack.EMPTY;
   slot.onTake(player,stack);return saved;
 }
}
