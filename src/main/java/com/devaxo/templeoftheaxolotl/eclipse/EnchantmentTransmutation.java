package com.devaxo.templeoftheaxolotl.eclipse;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.*;
/** Raw-XP Celestial transmutation, shared by menu and recipe displays. */
public final class EnchantmentTransmutation {
 public record Result(ItemStack output,int xp){}
 public static Result merge(ItemStack left,ItemStack right){
  if(left.isEmpty()||right.isEmpty())return new Result(ItemStack.EMPTY,0);
  var source=EnchantmentHelper.getEnchantmentsForCrafting(right);var current=EnchantmentHelper.getEnchantmentsForCrafting(left);
  if(source.isEmpty())return new Result(ItemStack.EMPTY,0);
  var mutable=new ItemEnchantments.Mutable(current);long levels=0;boolean changed=false;
  for(Holder<Enchantment> h:source.keySet().stream().sorted(java.util.Comparator.comparing(v->v.unwrapKey().map(k->k.location().toString()).orElse(""))).toList()){
   int old=mutable.getLevel(h),in=source.getLevel(h),next=Math.min(h.value().getMaxLevel()+1,old==in?in+1:Math.max(old,in));if(next<=old)continue;
   if(mutable.keySet().stream().anyMatch(other->(h.is(Enchantments.FORTUNE)&&other.is(Enchantments.SILK_TOUCH))||(h.is(Enchantments.SILK_TOUCH)&&other.is(Enchantments.FORTUNE))))continue;
   mutable.set(h,next);levels+=(long)h.value().getAnvilCost()*next;changed=true;
  }
  if(!changed)return new Result(ItemStack.EMPTY,0);
  var output=left.copyWithCount(1);EnchantmentHelper.setEnchantments(output,mutable.toImmutable());
  levels+=Math.max(0,left.getOrDefault(DataComponents.REPAIR_COST,0))+(long)Math.max(0,right.getOrDefault(DataComponents.REPAIR_COST,0));
  // Above this threshold the rounded half cost already saturates int.
  levels=Math.min(100000,Math.max(1,levels));long raw=levels<=16?levels*levels+6*levels:levels<=31?(5*levels*levels-81*levels+720)/2:(9*levels*levels-325*levels+4440)/2;
  return new Result(output,(int)Math.max(1,Math.min(Integer.MAX_VALUE,(raw+1)/2)));
 }
}
