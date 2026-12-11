package com.devaxo.templeoftheaxolotl.reef;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
public final class ReefSelectionClientMenu extends ChestMenu {
 private final boolean printer;
 public ReefSelectionClientMenu(MenuType<?> type,int id,Inventory inv,boolean printer){super(type,id,inv,new SimpleContainer(27),3);this.printer=printer;}
 @Override public void clicked(int slot,int button,ClickType type,Player p){if(!printer&&slot>=27&&type==ClickType.PICKUP)super.clicked(slot,button,type,p);}
 @Override public ItemStack quickMoveStack(Player p,int slot){return ItemStack.EMPTY;}
}
