package com.devaxo.templeoftheaxolotl.reef;
import com.devaxo.templeoftheaxolotl.compass.TempleHudModules;
import com.devaxo.templeoftheaxolotl.item.CelestialOverdrive;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import com.devaxo.templeoftheaxolotl.shipyard.ShipyardRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
/** Sample is never consumed or copied with components. Every purchase revalidates power, sample, capacity and XP. */
public final class OowooPrinterMenu extends ChestMenu {
 private static final TagKey<Item> PRINTABLE=TagKey.create(Registries.ITEM,ResourceLocation.parse("temple_of_the_axolotl:printer_printable"));
 private final ServerPlayer owner; private final BlockPos pos; private final SimpleContainer display; private ItemStack sample=ItemStack.EMPTY;
 private record Quote(int amount,int xp){}
 public OowooPrinterMenu(int id,Inventory inv,ServerPlayer p,BlockPos pos){this(id,inv,p,pos,new SimpleContainer(27));}
 private OowooPrinterMenu(int id,Inventory inv,ServerPlayer p,BlockPos pos,SimpleContainer d){super(MenuType.GENERIC_9x3,id,inv,d,3);owner=p;this.pos=pos.immutable();display=d;
  for(int i=0;i<27;i++){var old=slots.get(i);slots.set(i,new Slot(old.container,old.getContainerSlot(),old.x,old.y){@Override public boolean mayPlace(ItemStack s){return false;}@Override public boolean mayPickup(Player p){return false;}});}refresh();}
 public static boolean powered(ServerPlayer p,BlockPos pos){for(BlockPos c:OowooAquariumNetwork.controllersFor(p.serverLevel(),pos))if(p.serverLevel().getBlockEntity(c) instanceof OowooConduitBlockEntity con&&con.isPowered()&&p.getUUID().equals(con.activeOwnerId())&&con.network().contains(pos))return true;return false;}
 private static boolean eligible(ItemStack stack){if(stack.isEmpty()||!ItemStack.isSameItemSameComponents(stack,new ItemStack(stack.getItem())))return false;var id=BuiltInRegistries.ITEM.getKey(stack.getItem());if(id.getPath().contains("bedrock")||stack.isDamageableItem()||stack.getMaxStackSize()==1||stack.getItem() instanceof net.minecraft.world.item.ArmorItem||stack.getItem() instanceof net.minecraft.world.item.TieredItem||ReefDriveTier.of(stack)!=null)return false;if(!stack.is(Items.HEART_OF_THE_SEA)&&!stack.is(ModBlocks.DIVINE_CLUSTER_ITEM.get())&&com.devaxo.templeoftheaxolotl.entity.NoodleFetchRules.forbidden(stack.getItem()))return false;if(!id.getNamespace().equals("minecraft"))for(int i=0;i<18;i++)if(TempleHudModules.accepts(i,stack))return false;return true;}
 private Quote quote(int requested){if(!eligible(sample))return null;int best=Integer.MAX_VALUE,amount=0;
  for(var h:owner.serverLevel().getRecipeManager().getRecipes()){var recipe=h.value();var out=recipe.getResultItem(owner.registryAccess());if(out.isEmpty()||!ItemStack.isSameItemSameComponents(out,sample))continue;int slots=(int)recipe.getIngredients().stream().filter(i->!i.isEmpty()).count();int unit=recipe instanceof ShapedRecipe?3000:recipe instanceof ShapelessRecipe?2000:recipe instanceof StonecutterRecipe?3000:0;if(unit==0||slots==0)continue;int batches=(requested+out.getCount()-1)/out.getCount(),cost=batches*unit*slots;if(cost<best){best=cost;amount=batches*out.getCount();}}
  for(var recipe:ShipyardRecipes.all())if(recipe.output()==sample.getItem()){int slots=0;for(String row:recipe.pattern())for(char c:row.toCharArray())if(c!='.')slots++;int cost=slots*3000*requested;if(cost<best){best=cost;amount=requested;}}
  return amount==0?new Quote(requested,requested*4000):new Quote(amount,best);
 }
 private ItemStack label(Item item,String text){ItemStack s=new ItemStack(item);s.set(DataComponents.CUSTOM_NAME,Component.literal(text));return s;}
 private void refresh(){display.clearContent();display.setItem(4,label(Items.BOOK,"Click an eligible sample in your inventory (not consumed)"));if(!sample.isEmpty()){display.setItem(13,sample.copyWithCount(1));int[] requests={1,8,64};for(int i=0;i<3;i++){Quote q=quote(requests[i]);if(q!=null)display.setItem(21+i,label(Items.EXPERIENCE_BOTTLE,"Print "+q.amount()+" | "+q.xp()+" raw XP"));}}broadcastChanges();}
 @Override public boolean stillValid(Player p){return p==owner&&owner.serverLevel().getBlockState(pos).is(ModBlocks.OOWOO_PRINTER.get())&&p.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)<=64;}
 @Override public void clicked(int slot,int button,ClickType type,Player p){if(p!=owner||!stillValid(p)||type!=ClickType.PICKUP)return;if(slot>=27&&slot<slots.size()){ItemStack s=slots.get(slot).getItem();if(eligible(s)){sample=s.copyWithCount(1);refresh();}else owner.sendSystemMessage(Component.literal("This item is not printable."));return;}
  if(slot<21||slot>23||owner.isCreative()||owner.isSpectator()||!powered(owner,pos)||!eligible(sample))return;
  if(owner.getInventory().items.stream().noneMatch(s->ItemStack.isSameItemSameComponents(s,sample)))return;
  Quote q=quote(new int[]{1,8,64}[slot-21]);if(q==null||CelestialOverdrive.experiencePoints(owner)<q.xp()){owner.sendSystemMessage(Component.literal("Insufficient raw XP."));return;}
  int free=0;for(ItemStack s:owner.getInventory().items){if(s.isEmpty())free+=sample.getMaxStackSize();else if(ItemStack.isSameItemSameComponents(s,sample))free+=Math.max(0,s.getMaxStackSize()-s.getCount());}if(free<q.amount()){owner.sendSystemMessage(Component.literal("Not enough inventory space."));return;}
  owner.giveExperiencePoints(-q.xp());int left=q.amount();while(left>0){int n=Math.min(left,sample.getMaxStackSize());ItemStack result=sample.copyWithCount(n);owner.getInventory().add(result);if(!result.isEmpty())owner.drop(result,false);left-=n;}refresh();
 }
 @Override public ItemStack quickMoveStack(Player player,int index){return ItemStack.EMPTY;}
}
