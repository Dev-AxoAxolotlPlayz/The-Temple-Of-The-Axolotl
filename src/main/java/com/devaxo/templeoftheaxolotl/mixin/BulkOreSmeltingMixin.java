package com.devaxo.templeoftheaxolotl.mixin;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class BulkOreSmeltingMixin {
 private static boolean tota$bulk(RecipeHolder<?> recipe){return recipe!=null&&recipe.id().getNamespace().equals("temple_of_the_axolotl")&&recipe.id().getPath().startsWith("bulk_raw_");}
 @Inject(method="canBurn",at=@At("RETURN"),cancellable=true)
 private static void tota$reserveBonus(RegistryAccess access,RecipeHolder<?> recipe,NonNullList<ItemStack> inventory,int max,AbstractFurnaceBlockEntity furnace,CallbackInfoReturnable<Boolean> cir){
  if(cir.getReturnValue()&&tota$bulk(recipe)){var out=inventory.get(2);if(!out.isEmpty()&&out.getCount()+10>Math.min(max,out.getMaxStackSize()))cir.setReturnValue(false);}
 }
 @Inject(method="burn",at=@At("RETURN"))
 private static void tota$bonus(RegistryAccess access,RecipeHolder<?> recipe,NonNullList<ItemStack> inventory,int max,AbstractFurnaceBlockEntity furnace,CallbackInfoReturnable<Boolean> cir){
  if(!cir.getReturnValue()||!tota$bulk(recipe)||furnace.getLevel()==null)return;
  var out=inventory.get(2);if(!out.isEmpty()&&out.getCount()<Math.min(max,out.getMaxStackSize())&&furnace.getLevel().getRandom().nextFloat()<.1F)out.grow(1);
 }
}
