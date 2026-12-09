package com.devaxo.templeoftheaxolotl.furnace;
import com.devaxo.templeoftheaxolotl.reef.OowooAquariumNetwork;
import com.devaxo.templeoftheaxolotl.workstation.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;
public final class OowooFurnaceEntity extends BlockEntity implements MenuProvider {
 public static final int FUEL=9,OUTPUT=10,SLOTS=37;
 private int upgrade;public int upgrade(){return upgrade;}public void setUpgrade(int n){upgrade=MachineUpgrade.clamp(n);cached=null;setChanged();}public int batchSize(){return 4*MachineUpgrade.batch(upgrade);}private int multiplier(){return MachineUpgrade.multiplier(false,upgrade);}
 private final MachineInventory inventory=new MachineInventory(SLOTS,this::multiplier,FUEL){@Override public void setChanged(){super.setChanged();OowooFurnaceEntity.this.setChanged();}};
 private int credits,progress,duration;private float xp;private boolean powered;private ListTag signature=new ListTag();
 private int[] bonus=new int[0];
 private record Work(int slot,int count,ItemStack output,int time,float xp){}
 private List<Work> plan=List.of();private ListTag cached=null;private final ItemStack[] samples=new ItemStack[9];
 public OowooFurnaceEntity(BlockPos pos,BlockState state){super(FurnaceRegistries.FURNACE.get(),pos,state);}
 public boolean blasting(){return getBlockState().is(com.devaxo.templeoftheaxolotl.registry.ModBlocks.OOWOO_BLAST_FURNACE.get());}
 public static RecipeType<? extends AbstractCookingRecipe> recipeType(boolean blasting){return blasting?RecipeType.BLASTING:RecipeType.SMELTING;}

 public Container items(){return inventory;}public int progress(){return progress;}public int duration(){return duration;}public int credits(){return credits;}public boolean powered(){return powered;}
 public static boolean accepts(Level l,ItemStack s,boolean blasting){return !s.isEmpty()&&l.getRecipeManager().getRecipeFor(recipeType(blasting),new SingleRecipeInput(s.copyWithCount(1)),l).isPresent();}
 private ListTag signature(ServerLevel l){boolean unchanged=cached!=null;for(int i=0;i<9&&unchanged;i++)unchanged=ItemStack.matches(samples[i],inventory.getItem(i));if(unchanged)return cached;var list=new ListTag();for(int i=0;i<9;i++){var t=new CompoundTag();var st=inventory.getItem(i);samples[i]=st.copy();if(!st.isEmpty()){t.put("item",st.copyWithCount(1).save(l.registryAccess()));t.putInt("count",st.getCount());}list.add(t);}return list;}
 private void plan(ServerLevel l,ListTag sig){if(sig.equals(cached))return;cached=sig.copy();var work=new ArrayList<Work>();for(int i=0;i<9;i++){ItemStack st=inventory.getItem(i);if(st.isEmpty())continue;var input=new SingleRecipeInput(st.copyWithCount(1));var found=l.getRecipeManager().getRecipeFor(recipeType(blasting()),input,l);if(found.isEmpty())continue;var recipe=found.get().value();var result=recipe.assemble(input,l.registryAccess());if(result.isEmpty())continue;int n=Math.min(batchSize(),st.getCount());work.add(new Work(i,n,result.copyWithCount(result.getCount()*n),Math.max(1,recipe.getCookingTime()),recipe.getExperience()*n));}plan=List.copyOf(work);}
 private boolean insert(List<ItemStack> dest,ItemStack source){ItemStack s=source.copy();for(ItemStack t:dest){if(!s.isEmpty()&&ItemStack.isSameItemSameComponents(t,s)){int n=Math.min(s.getCount(),Math.max(0,t.getMaxStackSize()*multiplier()-t.getCount()));t.grow(n);s.shrink(n);}}for(int i=0;i<dest.size()&&!s.isEmpty();i++)if(dest.get(i).isEmpty()){int n=Math.min(s.getCount(),s.getMaxStackSize()*multiplier());dest.set(i,s.copyWithCount(n));s.shrink(n);}return s.isEmpty();}
 private List<ItemStack> outputs(){var a=new ArrayList<ItemStack>();for(int i=OUTPUT;i<SLOTS;i++)a.add(inventory.getItem(i).copy());return a;}
 private boolean burn(){var fuel=inventory.getItem(FUEL);int ticks=fuel.getBurnTime(recipeType(blasting()));if(fuel.isEmpty()||ticks<=0)return false;var remainder=fuel.getCraftingRemainingItem();boolean last=fuel.getCount()==1;if(!remainder.isEmpty()&&!last){var out=outputs();if(!insert(out,remainder))return false;for(int i=0;i<out.size();i++)inventory.setItem(OUTPUT+i,out.get(i));}inventory.removeItem(FUEL,1);if(!remainder.isEmpty()&&last)inventory.setItem(FUEL,remainder);credits+=ticks;setChanged();return true;}
 public static void tick(Level level,BlockPos pos,BlockState state,OowooFurnaceEntity f){if(level instanceof ServerLevel l)f.run(l);}
 private void run(ServerLevel l){if(l.getGameTime()%10==0)powered=OowooAquariumNetwork.controllerFor(l,worldPosition)!=null;var sig=signature(l);plan(l,sig);if(!sig.equals(signature)){signature=sig.copy();progress=0;bonus=new int[0];setChanged();}if(plan.isEmpty()){if(progress!=0){progress=0;setChanged();}duration=0;return;}
  int longest=0,cost=0;for(var w:plan){longest=Math.max(longest,w.time());cost+=w.time()*w.count();}duration=Math.max(1,(int)Math.ceil(((longest+2)/3)*100.0/(100+Math.min(upgrade,3)*10)));cost=Math.max(1,Math.min(1600,(cost+1)/2));
  if(bonus.length!=plan.size()){bonus=new int[plan.size()];for(int i=0;i<plan.size();i++)for(int n=0;n<plan.get(i).count();n++){int roll=l.random.nextInt(100);if(upgrade==8&&roll<10)bonus[i]+=2;else if(roll<(upgrade==8?35:25))bonus[i]++;}setChanged();}
  var out=outputs();if(!insertPlan(out))return;
  if(!powered&&credits<cost){if(!burn()||credits<cost)return;out=outputs();if(!insertPlan(out))return;}
  if(++progress<duration){setChanged();return;}if(!powered)credits-=cost;for(var w:plan){inventory.removeItem(w.slot(),w.count());xp+=w.xp();}for(int i=0;i<out.size();i++)inventory.setItem(OUTPUT+i,out.get(i));progress=0;bonus=new int[0];signature=signature(l);cached=null;setChanged();
 }
 private boolean insertPlan(List<ItemStack> out){for(int i=0;i<plan.size();i++){var w=plan.get(i);if(!insert(out,w.output().copyWithCount(w.output().getCount()+w.output().getCount()/w.count()*bonus[i])))return false;}return true;}
 public float drainStoredXp(){float amount=xp;xp=0;setChanged();return amount;}
 public void award(Player p){if(p instanceof ServerPlayer sp&&xp>0){int amount=(int)xp;if(sp.getRandom().nextFloat()<xp-amount)amount++;if(amount>0)ExperienceOrb.award(sp.serverLevel(),sp.position(),amount);xp=0;setChanged();}}
 public void dropStoredExperience(ServerLevel server){if(xp<=0)return;int amount=(int)xp;if(server.random.nextFloat()<xp-amount)amount++;xp=0;setChanged();if(amount>0)ExperienceOrb.award(server,net.minecraft.world.phys.Vec3.atCenterOf(worldPosition),amount);}
 @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider r){super.saveAdditional(t,r);t.putIntArray("bonus",bonus);t.putInt("credits",credits);t.putInt("progress",progress);t.putInt("duration",duration);t.putFloat("xp",xp);t.put("signature",signature);t.putInt("Upgrade",upgrade);inventory.saveBulk(t,r);}
 @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider r){super.loadAdditional(t,r);bonus=t.getIntArray("bonus");credits=t.getInt("credits");progress=t.getInt("progress");duration=t.getInt("duration");xp=t.getFloat("xp");signature=t.getList("signature",Tag.TAG_COMPOUND);upgrade=MachineUpgrade.clamp(t.getInt("Upgrade"));inventory.loadBulk(t,r);cached=null;}
 @Override public Component getDisplayName(){return Component.literal((blasting()?"OowoO Blast Furnace":"OowoO Furnace")+(upgrade>0?" U"+upgrade:""));}
 @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player p){return new OowooFurnaceMenu(id,inv,inventory,worldPosition,null,blasting());}
 public void openRemote(ServerPlayer p,BlockPos dash){p.openMenu(new SimpleMenuProvider((id,inv,pl)->new OowooFurnaceMenu(id,inv,inventory,worldPosition,dash,blasting()),getDisplayName()),buf->{buf.writeBlockPos(worldPosition);buf.writeBoolean(true);buf.writeBlockPos(dash);});}
}
