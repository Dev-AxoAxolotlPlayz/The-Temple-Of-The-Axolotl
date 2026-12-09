package com.devaxo.templeoftheaxolotl.workstation;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import com.devaxo.templeoftheaxolotl.promise.PromiseUpgrade;
public final class CelestialEnchanterMenu extends AbstractContainerMenu {
 private final BlockPos pos;private final Player viewer; private final boolean cosmic;
 private final SimpleContainer input=new SimpleContainer(1){@Override public void setChanged(){super.setChanged();CelestialEnchanterMenu.this.slotsChanged(this);}};
 private final SimpleContainer preview=new SimpleContainer(1);
 private final List<Holder.Reference<Enchantment>> choices;
 private final int[] desired;
 private final ContainerData data;
 private int selected;private int cost;private boolean updating;
 public CelestialEnchanterMenu(int id,Inventory inv,BlockPos p){super(Workstations.ENCHANTER_MENU.get(),id);pos=p;viewer=inv.player;cosmic=viewer.level().getBlockState(pos).is(Workstations.COSMIC_ENCHANTER.get());choices=viewer.registryAccess().registryOrThrow(Registries.ENCHANTMENT).holders().sorted(Comparator.comparing(h->h.key().location().toString())).toList();desired=new int[choices.size()];Arrays.fill(desired,-1);
  data=new ContainerData(){public int getCount(){return 3+desired.length;}public int get(int i){return i==0?cost&65535:i==1?(cost>>>16)&65535:i==2?selected:desired[i-3]+1;}public void set(int i,int value){if(i==0)cost=(cost&0xffff0000)|(value&65535);else if(i==1)cost=(cost&65535)|((value&65535)<<16);else if(i==2)selected=value;else desired[i-3]=value-1;}};addDataSlots(data);
  addSlot(new Slot(input,0,12,30){@Override public int getMaxStackSize(){return 1;}@Override public boolean mayPlace(ItemStack s){return s.getCount()>0;}});
  addSlot(new Slot(preview,0,262,30){@Override public boolean mayPlace(ItemStack s){return false;}@Override public boolean mayPickup(Player p){return false;}});
  for(int i=0;i<27;i++)addSlot(new Slot(inv,9+i,64+(i%9)*18,137+(i/9)*18));for(int i=0;i<9;i++)addSlot(new Slot(inv,i,64+i*18,195));
 }
 public boolean cosmic(){return cosmic;}
 public List<Holder.Reference<Enchantment>> choices(){return choices;}public int selected(){return selected;}public int cost(){return cost;}public ItemStack input(){return input.getItem(0);}public int oldLevel(int i){return EnchantmentHelper.getEnchantmentsForCrafting(input()).getLevel(choices.get(i));}public int target(int i){return desired[i]<0?oldLevel(i):desired[i];}
 private boolean exclusive(int i){return choices.get(i).key().location().getNamespace().equals("temple_of_the_axolotl")&&Set.of("supernova","lucky_stars","event_horizon","celestial_convergence","above_alls_grace","above_all_grace","celestial_grace").contains(choices.get(i).key().location().getPath());}
 private boolean supported(int i){return oldLevel(i)>0||((cosmic||!exclusive(i))&&(input().is(Items.BOOK)||input().is(Items.ENCHANTED_BOOK)||input().supportsEnchantment(choices.get(i))));}
 public boolean visible(int i){return !input().isEmpty()&&supported(i);}
 public boolean available(int i){return visible(i)&&(target(i)>0||compatible(i,1));}
 private boolean compatible(int i,int target){if(target<=oldLevel(i)||oldLevel(i)>0)return true;for(int k=0;k<choices.size();k++)if(k!=i&&target(k)>0&&!Enchantment.areCompatible(choices.get(k),choices.get(i)))return false;return true;}
 private void refresh(){if(!(viewer instanceof net.minecraft.server.level.ServerPlayer))return;var stack=input();if(stack.isEmpty()){cost=0;preview.setItem(0,ItemStack.EMPTY);return;}var out=stack.copy();var mutable=new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(stack));long price=0;boolean changed=false;for(int i=0;i<choices.size();i++){int old=oldLevel(i),next=target(i);if(next==old)continue;changed=true;var h=choices.get(i);if(next<0||next>Math.max(old,h.value().getMaxLevel())||!supported(i)||!compatible(i,next)||(!cosmic&&exclusive(i)&&next>old)){cost=0;preview.setItem(0,ItemStack.EMPTY);return;}mutable.set(h,next);for(int l=old+1;l<=next;l++)price+=exclusive(i)?20000L:50L*Math.max(1,h.value().getAnvilCost())*l;}
  cost=(int)Math.min(Integer.MAX_VALUE,price);if(changed&&stack.is(Items.BOOK)){out=stack.transmuteCopy(Items.ENCHANTED_BOOK);}
  EnchantmentHelper.setEnchantments(out,mutable.toImmutable());if(changed&&out.is(Items.ENCHANTED_BOOK)&&mutable.toImmutable().isEmpty()){out=out.transmuteCopy(Items.BOOK);out.remove(net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS);}
  preview.setItem(0,changed?out:ItemStack.EMPTY);}
 @Override public void slotsChanged(Container c){if(updating||viewer.level().isClientSide)return;if(c==input){Arrays.fill(desired,-1);refresh();broadcastChanges();}}
 @Override public boolean clickMenuButton(Player p,int id){if(!stillValid(p)||p.level().isClientSide)return false;
  if(id>=10&&id-10<choices.size()){if(!available(id-10))return false;selected=id-10;broadcastChanges();return true;}
  if(id==0||id==1){if(selected<0||selected>=choices.size()||!visible(selected))return false;int old=oldLevel(selected),next=target(selected)+(id==0?-1:1);if(next<0||next>Math.max(old,choices.get(selected).value().getMaxLevel())||!compatible(selected,next)||(!cosmic&&exclusive(selected)&&next>old))return false;desired[selected]=next;refresh();broadcastChanges();return true;}
  if(id==2){refresh();if(preview.getItem(0).isEmpty()||!(p instanceof net.minecraft.server.level.ServerPlayer server)||!p.isCreative()&&PromiseUpgrade.xp(server)<cost)return false;var result=preview.getItem(0).copy();if(!p.isCreative())p.giveExperiencePoints(-cost);updating=true;try{input.setItem(0,result);Arrays.fill(desired,-1);refresh();}finally{updating=false;}broadcastChanges();return true;}
  if(id==3){Arrays.fill(desired,-1);refresh();broadcastChanges();return true;}return false;
 }
 @Override public boolean stillValid(Player p){return stillValid(ContainerLevelAccess.create(p.level(),pos),p,cosmic?Workstations.COSMIC_ENCHANTER.get():Workstations.ENCHANTER.get());}
 @Override public void removed(Player p){super.removed(p);if(!p.level().isClientSide)clearContainer(p,input);}
 @Override public ItemStack quickMoveStack(Player p,int i){if(i<0||i>=slots.size()||i==1)return ItemStack.EMPTY;var slot=slots.get(i);if(!slot.hasItem())return ItemStack.EMPTY;var s=slot.getItem();var copy=s.copy();if(!moveItemStackTo(s,i==0?2:0,i==0?slots.size():1,i==0))return ItemStack.EMPTY;if(s.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();slot.onTake(p,s);return copy;}
}