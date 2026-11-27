package com.devaxo.templeoftheaxolotl.brewing;

import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids;
import com.devaxo.templeoftheaxolotl.reef.ReefAutomation;
import com.devaxo.templeoftheaxolotl.reef.ReefFrequencyStorage;
import net.minecraft.server.level.ServerLevel;
import java.util.UUID;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.HolderLookup;
public final class CosmicBrewingEntity extends BlockEntity implements software.bernie.geckolib.animatable.GeoBlockEntity {
 private final software.bernie.geckolib.animatable.instance.AnimatableInstanceCache animationCache = software.bernie.geckolib.util.GeckoLibUtil.createInstanceCache(this);
 @Override public void registerControllers(software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar controllers) {
  controllers.add(new software.bernie.geckolib.animation.AnimationController<>(this, "tesseract", 0, state -> state.setAndContinue(software.bernie.geckolib.animation.RawAnimation.begin().thenLoop("animation.cosmic_brewing_stand.tesseract"))));
 }
 @Override public software.bernie.geckolib.animatable.instance.AnimatableInstanceCache getAnimatableInstanceCache() {return animationCache;}
 public static final int CATALYST=0,WATER=1,INPUT=2,OUTPUT=3,HEAT=4,BUCKET=5;
 public static final int BANK_MAX=16000,HALF_RESERVE=8000,HEAT_MAX=100;
 private boolean autoModules=false,autoDiscs=false,networkInput=false;
 // Each recycling category has its own filter mode. Old saves remain whitelists.
 private boolean moduleWhitelist=true,discWhitelist=true;
 public final SimpleContainer filters=new SimpleContainer(8){@Override public void setChanged(){super.setChanged();CosmicBrewingEntity.this.setChanged();}};
 public boolean moduleAutomation(){return autoModules;}
 public boolean discAutomation(){return autoDiscs;}
 public boolean moduleWhitelist(){return moduleWhitelist;}
 public boolean discWhitelist(){return discWhitelist;}
 public void setModuleWhitelist(boolean enabled){moduleWhitelist=enabled;setChanged();}
 public void setDiscWhitelist(boolean enabled){discWhitelist=enabled;setChanged();}
 public void setModuleAutomation(boolean next){autoModules=next;setChanged();}
 public void setDiscAutomation(boolean next){autoDiscs=next;setChanged();}
 public static boolean module(ItemStack s){return s.is(ModItems.CELESTIAL_MAGNET.get())||s.is(ModItems.CELESTIAL_REPOSITORY.get())||s.is(ModItems.CELESTIAL_JUKEBOX.get())||s.is(ModItems.LOGISTICS_MAESTRO.get());}
 public static boolean disc(ItemStack s){return s.is(ModItems.DISC_COSMIC_SEAS.get())||s.is(ModItems.DISC_BENEATH_SURFACE.get())||s.is(ModItems.DISC_OUT_OF_REACH.get());}
 public boolean filterMatches(ItemStack s){
  boolean mod=module(s),cd=disc(s);
  if((mod&&!autoModules)||(cd&&!autoDiscs)||(!mod&&!cd))return false;
  int first=mod?0:4;
  boolean listed=false;
  for(int i=first;i<first+4;i++){
   if(!filters.getItem(i).isEmpty() && filters.getItem(i).is(s.getItem())){
    listed=true;
    break;
   }
  }
  // Whitelist: listed items only. Blacklist: any eligible item NOT listed.
  return mod?(moduleWhitelist==listed):(discWhitelist==listed);
 }
 private int heatCharges,catalystCharges,waterCharges,ichor;
 public final SimpleContainer items=new SimpleContainer(6){@Override public void setChanged(){super.setChanged();CosmicBrewingEntity.this.setChanged();}};
 public CosmicBrewingEntity(BlockPos pos,BlockState state){super(CosmicBrewingRegistries.ENTITY.get(),pos,state);}
 public int heat(){return heatCharges;} public int catalyst(){return catalystCharges;} public int water(){return waterCharges;} public int ichor(){return ichor;}
 private void take(int slot,int amount){items.getItem(slot).shrink(amount);items.setChanged();}
 private void emptyBucket(){ItemStack s=items.getItem(BUCKET);if(s.isEmpty())items.setItem(BUCKET,new ItemStack(Items.BUCKET));else if(s.is(Items.BUCKET)&&s.getCount()<s.getMaxStackSize())s.grow(1);else return;items.setChanged();}
 private boolean canReturnBucket(){ItemStack s=items.getItem(BUCKET);return s.isEmpty()||(s.is(Items.BUCKET)&&s.getCount()<s.getMaxStackSize());}
 /** Convert charged resources only when ichor is actually needed. */
 private void convertCharges(){
  ItemStack h=items.getItem(HEAT);
  if(heatCharges<=HEAT_MAX-10 && h.is(Items.LAVA_BUCKET) && canReturnBucket()){take(HEAT,1);emptyBucket();heatCharges+=10;}
  else if(heatCharges<HEAT_MAX && h.is(Items.MAGMA_BLOCK)&&h.getCount()>=2){take(HEAT,2);heatCharges++;}
  else if(heatCharges<=HEAT_MAX-2 && h.is(Items.SOUL_CAMPFIRE)){take(HEAT,1);heatCharges+=2;}
  else if(heatCharges<HEAT_MAX && h.is(Items.CAMPFIRE)){take(HEAT,1);heatCharges++;}
  ItemStack c=items.getItem(CATALYST);
  if(catalystCharges<=990 && c.is(ModItems.SHARD_OF_DIVINITY.get())){take(CATALYST,1);catalystCharges+=10;}
  ItemStack w=items.getItem(WATER);
  if(waterCharges<1000 && w.is(Items.WATER_BUCKET)&&canReturnBucket()){take(WATER,1);emptyBucket();waterCharges++;}
  else if(waterCharges<1000 && w.is(Items.BLUE_ICE)&&w.getCount()>=2){take(WATER,2);waterCharges++;}
 }
 private void replenishFromReef(ServerLevel server,UUID freq){
  if(ichor>=HALF_RESERVE)return;
  if(heatCharges<2 && items.getItem(HEAT).isEmpty()){
   ItemStack next=ReefAutomation.take(server,freq,s->s.is(Items.SOUL_CAMPFIRE)||s.is(Items.CAMPFIRE)||s.is(Items.LAVA_BUCKET)&&canReturnBucket(),1);
   if(next.isEmpty())next=ReefAutomation.take(server,freq,s->s.is(Items.MAGMA_BLOCK),2);
   if(!next.isEmpty())items.setItem(HEAT,next);
  }
  if(waterCharges<1 && items.getItem(WATER).isEmpty()){
   ItemStack next=ReefAutomation.take(server,freq,s->s.is(Items.WATER_BUCKET)&&canReturnBucket(),1);
   if(next.isEmpty())next=ReefAutomation.take(server,freq,s->s.is(Items.BLUE_ICE),2);
   if(!next.isEmpty())items.setItem(WATER,next);
  }
  if(catalystCharges<1 && items.getItem(CATALYST).isEmpty()){
   ItemStack next=ReefAutomation.take(server,freq,s->s.is(ModItems.SHARD_OF_DIVINITY.get()),1);
   if(!next.isEmpty())items.setItem(CATALYST,next);
  }
  convertCharges();
  while(ichor<HALF_RESERVE && heatCharges>=2 && catalystCharges>=1 && waterCharges>=1){
   heatCharges-=2;catalystCharges--;waterCharges--;ichor+=1000;
  }
 }
 private void autoPullDuplicate(ServerLevel server,UUID freq){
  if(!items.getItem(INPUT).isEmpty()||!items.getItem(OUTPUT).isEmpty())return;
  for(var entry:ReefAutomation.inventory(server,freq)){
   // Require two component-identical items, so at least one duplicate survives in storage.
   if(!filterMatches(entry.sample()))continue;
   // Count duplicates across all drive slots, not just one physical drive.
   long total=0;
   for(var same:ReefAutomation.inventory(server,freq))
    if(ItemStack.isSameItemSameComponents(same.sample(),entry.sample()))total+=same.quantity();
   if(total<2)continue;
   ItemStack taken=ReefFrequencyStorage.get(server).extract(freq,entry.sample(),1);
   if(!taken.isEmpty()){items.setItem(INPUT,taken);networkInput=true;return;}
  }
 }
 private void recycleOne(){
  ItemStack in=items.getItem(INPUT),out=items.getItem(OUTPUT);
  if(ichor<1000 || !recyclable(in) || !out.isEmpty())return;
  take(INPUT,1);ichor-=1000;networkInput=false;
  if(level.random.nextFloat()<0.1f)items.setItem(OUTPUT,new ItemStack(ModItems.SHARD_OF_DIVINITY.get()));
 }
 public void process(){
  if(!(level instanceof ServerLevel server)||server.getGameTime()%5L!=0L)return;
  UUID freq=ReefAutomation.frequency(server,worldPosition);
  if(freq!=null){
   replenishFromReef(server,freq);
   ItemStack out=items.getItem(OUTPUT);
   if(!out.isEmpty()){ReefAutomation.flush(server,freq,out);items.setChanged();}
  }else{
   // Preserve existing manual Ichor production when no network is connected.
   convertCharges();
   while(ichor<=BANK_MAX-1000 && heatCharges>=2 && catalystCharges>=1 && waterCharges>=1){heatCharges-=2;catalystCharges--;waterCharges--;ichor+=1000;}
  }
  // An already queued item may become disallowed after a filter/mode change.
  // Return it transactionally rather than consuming it, deleting it, or blocking
  // the machine forever. If storage is full, leave the item in its input slot.
  if(networkInput && freq!=null && !items.getItem(INPUT).isEmpty()
     && !filterMatches(items.getItem(INPUT))){
   ItemStack queued=items.getItem(INPUT);
   ReefAutomation.flush(server,freq,queued);
   if(queued.isEmpty()){
    items.setItem(INPUT,ItemStack.EMPTY);
    networkInput=false;
   } else items.setChanged();
  }
  // Auto-pulled items never get processed on an unpowered/disabled network.
  if(!networkInput || (freq!=null && filterMatches(items.getItem(INPUT))))recycleOne();
  if(freq!=null){
   ItemStack out=items.getItem(OUTPUT);
   if(!out.isEmpty()){ReefAutomation.flush(server,freq,out);items.setChanged();}
   if(autoModules||autoDiscs)autoPullDuplicate(server,freq);
  }
  setChanged();
 }
 public static boolean recyclable(ItemStack s){return s.is(ModItems.CELESTIAL_MAGNET.get())||s.is(ModItems.CELESTIAL_REPOSITORY.get())||s.is(ModItems.CELESTIAL_JUKEBOX.get())||s.is(ModItems.LOGISTICS_MAESTRO.get())||s.is(ModItems.DISC_COSMIC_SEAS.get())||s.is(ModItems.DISC_BENEATH_SURFACE.get())||s.is(ModItems.DISC_OUT_OF_REACH.get())||s.is(Items.ENCHANTED_BOOK);}
 public boolean withdraw(){if(ichor<1000)return false;ItemStack s=items.getItem(BUCKET);if(!s.is(Items.BUCKET))return false;
  // Requires a free inventory slot for the resulting filled bucket; handled by menu.
  return true;
 }
 public void debit(){ichor-=1000;items.getItem(BUCKET).shrink(1);items.setChanged();setChanged();}
 @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider regs){super.saveAdditional(tag,regs);tag.putInt("Heat",heatCharges);tag.putInt("Catalyst",catalystCharges);tag.putInt("Water",waterCharges);tag.putInt("Ichor",ichor);tag.putBoolean("ReefAutoModules",autoModules);tag.putBoolean("ReefAutoDiscs",autoDiscs);tag.putBoolean("ReefQueuedInput",networkInput);tag.putBoolean("ReefModuleWhitelist",moduleWhitelist);tag.putBoolean("ReefDiscWhitelist",discWhitelist);
  CompoundTag filterTag=new CompoundTag();NonNullList<ItemStack> filterStacks=NonNullList.withSize(8,ItemStack.EMPTY);
  for(int i=0;i<8;i++)filterStacks.set(i,filters.getItem(i));ContainerHelper.saveAllItems(filterTag,filterStacks,regs);tag.put("ReefFilters",filterTag);
  NonNullList<ItemStack> stacks=NonNullList.withSize(6,ItemStack.EMPTY);for(int i=0;i<6;i++)stacks.set(i,items.getItem(i));ContainerHelper.saveAllItems(tag,stacks,regs);}
 @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider regs){super.loadAdditional(tag,regs);heatCharges=tag.getInt("Heat");catalystCharges=tag.getInt("Catalyst");waterCharges=tag.getInt("Water");ichor=tag.getInt("Ichor");autoModules=tag.getBoolean("ReefAutoModules");autoDiscs=tag.getBoolean("ReefAutoDiscs");networkInput=tag.getBoolean("ReefQueuedInput");moduleWhitelist=!tag.contains("ReefModuleWhitelist")||tag.getBoolean("ReefModuleWhitelist");discWhitelist=!tag.contains("ReefDiscWhitelist")||tag.getBoolean("ReefDiscWhitelist");
  NonNullList<ItemStack> filterStacks=NonNullList.withSize(8,ItemStack.EMPTY);ContainerHelper.loadAllItems(tag.getCompound("ReefFilters"),filterStacks,regs);
  for(int i=0;i<8;i++)filters.setItem(i,filterStacks.get(i));
  NonNullList<ItemStack> stacks=NonNullList.withSize(6,ItemStack.EMPTY);ContainerHelper.loadAllItems(tag,stacks,regs);for(int i=0;i<6;i++)items.setItem(i,stacks.get(i));}
}
