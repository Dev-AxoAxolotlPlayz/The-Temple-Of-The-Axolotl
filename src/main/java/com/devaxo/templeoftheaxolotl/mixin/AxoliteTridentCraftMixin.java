package com.devaxo.templeoftheaxolotl.mixin;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ShapedRecipe.class)
public abstract class AxoliteTridentCraftMixin {
 @Inject(method="assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;",at=@At("RETURN"))
 private void tota$blessing(CraftingInput input,HolderLookup.Provider registries,CallbackInfoReturnable<ItemStack> cir){if(cir.getReturnValue().is(com.devaxo.templeoftheaxolotl.item.ModItems.AXOLITE_TRIDENT.get()))com.devaxo.templeoftheaxolotl.event.BlessingOfTheSeasEvents.apply(cir.getReturnValue(),registries);}
}
