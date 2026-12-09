package com.devaxo.templeoftheaxolotl.workstation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.server.level.ServerPlayer;
import com.devaxo.templeoftheaxolotl.repository.GluttonousPantry;
public final class DungeonFoodBarrelMenu extends ChestMenu {
 private final BlockPos pos;private final Container barrel;
 public DungeonFoodBarrelMenu(int id,Inventory inv,BlockPos pos,Container barrel){super(Workstations.FOOD_BARREL_MENU.get(),id,inv,barrel,3);this.pos=pos;this.barrel=barrel;}
 @Override public boolean stillValid(Player p){return p.level().isClientSide||p.level().getBlockEntity(pos)==barrel&&barrel.stillValid(p);}
 @Override public boolean clickMenuButton(Player p,int id){if(id!=0||!(p instanceof ServerPlayer sp)||!stillValid(p))return false;for(int i=0;i<barrel.getContainerSize();i++){var item=barrel.getItem(i);int moved=GluttonousPantry.insert(sp,-1,item);if(moved>0){item.shrink(moved);if(item.isEmpty())barrel.setItem(i,net.minecraft.world.item.ItemStack.EMPTY);}}barrel.setChanged();broadcastChanges();return true;}
}
