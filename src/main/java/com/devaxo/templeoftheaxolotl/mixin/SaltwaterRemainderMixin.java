package com.devaxo.templeoftheaxolotl.mixin;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(RecipeManager.class)
public abstract class SaltwaterRemainderMixin {
 @Inject(method="getRemainingItemsFor",at=@At("RETURN"))
 private <I extends RecipeInput,T extends Recipe<I>> void tota$saltwater(RecipeType<T> type,I input,Level level,CallbackInfoReturnable<NonNullList<ItemStack>> cir){
  if(!type.equals(RecipeType.CRAFTING))return;
  var match=((RecipeManager)(Object)this).getRecipeFor(type,input,level);
  if(match.isEmpty() || !match.get().id().toString().equals("temple_of_the_axolotl:saltwater_bucket"))return;
  var result=cir.getReturnValue();for(int i=0;i<input.size();i++)if(input.getItem(i).is(Items.WATER_BUCKET))result.set(i,ItemStack.EMPTY);
 }
}
