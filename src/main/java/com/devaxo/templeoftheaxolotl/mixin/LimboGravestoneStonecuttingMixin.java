package com.devaxo.templeoftheaxolotl.mixin;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(SingleItemRecipe.class)
public abstract class LimboGravestoneStonecuttingMixin {
 @Inject(method="assemble(Lnet/minecraft/world/item/crafting/SingleRecipeInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;",at=@At("RETURN"))
 private void tota$copyGrave(SingleRecipeInput input,HolderLookup.Provider registries,CallbackInfoReturnable<ItemStack> ci){var out=ci.getReturnValue();var in=input.getItem(0);if(out.is(ModItems.CRACKED_LIMBO_GRAVE.get())&&in.is(ModItems.SEALED_LIMBO_GRAVE.get())&&in.has(DataComponents.CUSTOM_DATA))out.set(DataComponents.CUSTOM_DATA,in.get(DataComponents.CUSTOM_DATA));}
}
