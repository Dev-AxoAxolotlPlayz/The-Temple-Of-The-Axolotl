package com.devaxo.templeoftheaxolotl.workstation;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;
public final class KelpDriveEntity extends BlockEntity implements MenuProvider {
 public static final int SIDE=27,SIZE=54;
 private int upgrade;public int upgrade(){return upgrade;}public void setUpgrade(int n){upgrade=MachineUpgrade.clamp(n);setChanged();}
 public void restoreSettings(ItemStack s){setUpgrade(MachineUpgrade.tier(s));var n=s.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag();if(n.contains("MachineDirect"))direct=n.getBoolean("MachineDirect");if(n.contains("MachinePush"))push=n.getBoolean("MachinePush");if(n.contains("MachinePull"))pull=n.getBoolean("MachinePull");setChanged();}
 private int multiplier(){return MachineUpgrade.multiplier(true,upgrade);}
 private void addXp(double n){if(n>0){smeltingXp+=n*(level!=null&&level.random.nextInt(100)<Math.max(0,upgrade-3)*10?2:1);setChanged();}}
 private final MachineInventory items=new MachineInventory(SIZE,this::multiplier,-1){@Override public void setChanged(){super.setChanged();KelpDriveEntity.this.setChanged();}};
 private boolean push=true,pull=true,direct=false;private double smeltingXp;
 private int outputCursor;
 public int storedXp(){return (int)Math.min(Integer.MAX_VALUE,Math.floor(smeltingXp));}
 public void claimXp(net.minecraft.server.level.ServerPlayer p){int n=storedXp();if(n>0){smeltingXp-=n;p.giveExperiencePoints(n);setChanged();}}
 private void collectXp(AbstractFurnaceBlockEntity f){var counts=((com.devaxo.templeoftheaxolotl.mixin.FurnaceRecipeXpAccessor)f).tota$recipesUsed();for(var entry:counts.object2IntEntrySet()){var recipe=level.getRecipeManager().byKey(entry.getKey());if(recipe.isPresent()&&recipe.get().value() instanceof AbstractCookingRecipe cooking)addXp((double)cooking.getExperience()*entry.getIntValue());}counts.clear();setChanged();}
 public KelpDriveEntity(BlockPos p,BlockState s){super(Workstations.DRIVE_ENTITY.get(),p,s);}
 public Container items(){return items;}
 private final net.neoforged.neoforge.items.IItemHandler automation=new net.neoforged.neoforge.items.IItemHandler(){
  public int getSlots(){return SIZE;}
  private void check(int slot){if(slot<0||slot>=SIZE)throw new IndexOutOfBoundsException(slot);}
  public ItemStack getStackInSlot(int slot){check(slot);return items.getItem(slot).copy();}
  public int getSlotLimit(int slot){check(slot);return 64*multiplier();}
  public boolean isItemValid(int slot,ItemStack stack){check(slot);return slot<SIDE;}
  public ItemStack insertItem(int slot,ItemStack stack,boolean simulate){check(slot);if(slot>=SIDE||stack.isEmpty())return stack;int moved=depositNetwork(stack,simulate);if(moved>0)stack=stack.copyWithCount(stack.getCount()-moved);if(stack.isEmpty())return ItemStack.EMPTY;var old=items.getItem(slot);if(!old.isEmpty()&&!ItemStack.isSameItemSameComponents(old,stack))return stack;int n=Math.min(stack.getCount(),stack.getMaxStackSize()*multiplier()-old.getCount());if(n<=0)return stack;if(!simulate)items.setItem(slot,stack.copyWithCount(old.getCount()+n));return stack.copyWithCount(stack.getCount()-n);}
  public ItemStack extractItem(int slot,int amount,boolean simulate){check(slot);if(slot<SIDE||amount<=0)return ItemStack.EMPTY;var old=items.getItem(slot);int n=Math.min(Math.min(amount,old.getMaxStackSize()),old.getCount());if(n<=0)return ItemStack.EMPTY;return simulate?old.copyWithCount(n):items.removeItem(slot,n);}
 };
 public net.neoforged.neoforge.items.IItemHandler automation(){return automation;}public boolean push(){return push;}public boolean pull(){return pull;}public boolean direct(){return direct;}
 public int depositNetwork(ItemStack stack){return depositNetwork(stack,false);}
 private int depositNetwork(ItemStack stack,boolean simulate){
  if(!direct||stack.isEmpty()||!(level instanceof net.minecraft.server.level.ServerLevel server))return 0;
  var frequency=com.devaxo.templeoftheaxolotl.reef.ReefAutomation.frequency(server,worldPosition);
  if(frequency==null)return 0;
  return simulate?com.devaxo.templeoftheaxolotl.reef.ReefFrequencyStorage.get(server).simulateInsert(frequency,stack.copyWithCount(1),stack.getCount()):com.devaxo.templeoftheaxolotl.reef.ReefAutomation.deposit(server,frequency,stack);
 }
 // Retry buffered outputs, not ingredients (which must remain available to the furnace).
 // Bounded round robin prevents a rejected item from blocking other slots.
 private void flushNetworkOutputs(net.minecraft.server.level.ServerLevel server){
  if(!direct)return;
  boolean pending=false;for(int i=SIDE;i<SIZE;i++)if(!items.getItem(i).isEmpty()){pending=true;break;}
  if(!pending)return;
  var frequency=com.devaxo.templeoftheaxolotl.reef.ReefAutomation.frequency(server,worldPosition);
  if(frequency==null)return;
  for(int checked=0,attempts=0;checked<SIDE&&attempts<4;checked++){
   int slot=SIDE+outputCursor;outputCursor=(outputCursor+1)%SIDE;
   var stack=items.getItem(slot);if(stack.isEmpty())continue;attempts++;
   int moved=com.devaxo.templeoftheaxolotl.reef.ReefAutomation.deposit(server,frequency,stack);
   if(moved>0)items.removeItem(slot,moved);
  }
 }
 public void toggle(int id){if(id==0)push=!push;else if(id==1)pull=!pull;else if(id==3)direct=!direct;setChanged();}
 private static ItemStack[] copyOutput(Container c){ItemStack[] arr=new ItemStack[SIDE];for(int i=0;i<SIDE;i++)arr[i]=c.getItem(SIDE+i).copy();return arr;}
 private boolean insert(ItemStack[] slots,ItemStack stack){var remaining=stack.copy();for(int pass=0;pass<2;pass++)for(int i=0;i<slots.length&&!remaining.isEmpty();i++){var s=slots[i];if(pass==0&&!s.isEmpty()&&ItemStack.isSameItemSameComponents(s,remaining)){int n=Math.min(remaining.getCount(),s.getMaxStackSize()*multiplier()-s.getCount());if(n>0){s.grow(n);remaining.shrink(n);}}else if(pass==1&&s.isEmpty()){int n=Math.min(remaining.getCount(),remaining.getMaxStackSize()*multiplier());slots[i]=remaining.copyWithCount(n);remaining.shrink(n);}}return remaining.isEmpty();}
 public boolean fits(Collection<ItemStack> outputs){var slots=copyOutput(items);for(var stack:outputs)if(!insert(slots,stack))return false;return true;}
 public int acceptCount(ItemStack output){int network=depositNetwork(output);var remaining=output.copyWithCount(output.getCount()-network);if(remaining.isEmpty())return network;var slots=copyOutput(items);int before=java.util.Arrays.stream(slots).mapToInt(ItemStack::getCount).sum();insert(slots,remaining);int after=java.util.Arrays.stream(slots).mapToInt(ItemStack::getCount).sum();for(int i=0;i<SIDE;i++)items.setItem(SIDE+i,slots[i]);return network+after-before;}
 public boolean accept(ItemStack output){var slots=copyOutput(items);if(!insert(slots,output))return false;int moved=depositNetwork(output);if(moved>0){slots=copyOutput(items);insert(slots,output.copyWithCount(output.getCount()-moved));}for(int i=0;i<SIDE;i++)items.setItem(SIDE+i,slots[i]);return true;}
 private static boolean validRecipe(Level l,RecipeType<? extends AbstractCookingRecipe> type,ItemStack s){return l.getRecipeManager().getRecipeFor(type,new SingleRecipeInput(s.copyWithCount(1)),l).isPresent();}
 public static void tick(Level l,BlockPos p,BlockState state,KelpDriveEntity be){if(l.isClientSide||l.getGameTime()%8!=0)return;
  if(l instanceof net.minecraft.server.level.ServerLevel server)be.flushNetworkOutputs(server);
  var below=l.getBlockEntity(p.below());
  if(below instanceof AbstractFurnaceBlockEntity furnace&&(l.getBlockState(p.below()).is(Blocks.FURNACE)||l.getBlockState(p.below()).is(Blocks.BLAST_FURNACE)||l.getBlockState(p.below()).is(Blocks.SMOKER))){
   if(be.pull){var out=furnace.getItem(2);if(!out.isEmpty()){int n=be.acceptCount(out);if(n>0){out.shrink(n);if(out.isEmpty()){furnace.setItem(2,ItemStack.EMPTY);be.collectXp(furnace);}furnace.setChanged();}}}
   if(be.push){RecipeType<? extends AbstractCookingRecipe> type=l.getBlockState(p.below()).is(Blocks.BLAST_FURNACE)?RecipeType.BLASTING:l.getBlockState(p.below()).is(Blocks.SMOKER)?RecipeType.SMOKING:RecipeType.SMELTING;
    var current=furnace.getItem(0);for(int i=0;i<SIDE;i++){var source=be.items.getItem(i);if(source.isEmpty()||!validRecipe(l,type,source)||!furnace.canPlaceItem(0,source))continue;if(!current.isEmpty()&&(!ItemStack.isSameItemSameComponents(current,source)||current.getCount()>=current.getMaxStackSize()))continue;var next=current.isEmpty()?source.copyWithCount(1):current.copyWithCount(current.getCount()+1);furnace.setItem(0,next);be.items.removeItem(i,1);furnace.setChanged();break;}}
  }
  if(below instanceof com.devaxo.templeoftheaxolotl.furnace.OowooFurnaceEntity machine){
   var inv=machine.items();boolean pulled=false;
   if(be.pull){for(int i=machine.OUTPUT;i<machine.SLOTS;i++){var out=inv.getItem(i);if(!out.isEmpty()){int n=be.acceptCount(out);if(n>0){out.shrink(n);if(out.isEmpty())inv.setItem(i,ItemStack.EMPTY);else inv.setChanged();pulled=true;}}}if(pulled){be.addXp(machine.drainStoredXp());be.setChanged();}}
   if(be.push&&machine.progress()==0){for(int i=0;i<SIDE;i++){var source=be.items.getItem(i);if(source.isEmpty()||!machine.accepts(l,source,machine.blasting()))continue;for(int slot=0;slot<machine.FUEL;slot++){var old=inv.getItem(slot);if(!old.isEmpty()&&!ItemStack.isSameItemSameComponents(old,source))continue;int n=Math.min(source.getCount(),Math.min(machine.batchSize(),source.getMaxStackSize())-old.getCount());if(n<=0)continue;inv.setItem(slot,source.copyWithCount(old.getCount()+n));be.items.removeItem(i,n);break;}}}
  }
  if(be.push&&l.getBlockEntity(p.above()) instanceof CampfireBlockEntity campfire&&(l.getBlockState(p.above()).is(Blocks.CAMPFIRE)||l.getBlockState(p.above()).is(Blocks.SOUL_CAMPFIRE))){for(int i=0;i<SIDE;i++){var source=be.items.getItem(i);if(source.isEmpty())continue;var recipe=campfire.getCookableRecipe(source);if(recipe.isEmpty())continue;var one=source.copyWithCount(1);if(campfire.placeFood(null,one,recipe.get().value().getCookingTime()))be.items.removeItem(i,1);break;}}
 }
 @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider reg){super.saveAdditional(t,reg);t.putDouble("SmeltingXP",smeltingXp);t.putBoolean("Push",push);t.putBoolean("Pull",pull);t.putBoolean("Direct",direct);t.putInt("Upgrade",upgrade);items.saveBulk(t,reg);}
 @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider reg){super.loadAdditional(t,reg);smeltingXp=Math.max(0,t.getDouble("SmeltingXP"));push=!t.contains("Push")||t.getBoolean("Push");pull=!t.contains("Pull")||t.getBoolean("Pull");direct=t.getBoolean("Direct");upgrade=MachineUpgrade.clamp(t.getInt("Upgrade"));items.loadBulk(t,reg);}
 @Override public Component getDisplayName(){return Component.literal("KelpDrive Chest"+(upgrade>0?" U"+upgrade:""));}
 @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player p){return new KelpDriveMenu(id,inv,worldPosition,items);}
}