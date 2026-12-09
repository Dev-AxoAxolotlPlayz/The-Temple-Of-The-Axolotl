package com.devaxo.templeoftheaxolotl.mixin;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.cosmic.CosmicOxygenUpgrade;
@Mixin(ShapedRecipe.class)
public abstract class U8ArmorRecipeMixin {
 @Inject(method="matches(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/world/level/Level;)Z",at=@At("RETURN"),cancellable=true)
 private void tota$requireU8(CraftingInput input,Level level,CallbackInfoReturnable<Boolean> ci){
  if(!ci.getReturnValue())return;
  var output=((ShapedRecipe)(Object)this).getResultItem(level.registryAccess());
  var expected=output.is(ModItems.AXOLOTL_ABSOLUTE.get())?ModItems.AXOLITE_HELMET.get():output.is(ModItems.AXOLOTL_BOOTS.get())?ModItems.AXOLITE_BOOTS.get():output.is(ModItems.AXOLOTL_CHESTPLATE.get())?ModItems.AXOLITE_CHESTPLATE.get():output.is(ModItems.AXOLOTL_LEGGINGS.get())?ModItems.AXOLITE_LEGGINGS.get():null;
  if(expected==null)return;
  for(var stack:input.items())if(stack.is(expected)&&CosmicOxygenUpgrade.tier(stack)!=8){ci.setReturnValue(false);return;}
 }
 @Inject(method="assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;",at=@At("RETURN"))
 private void tota$inherit(CraftingInput input,HolderLookup.Provider provider,CallbackInfoReturnable<ItemStack> ci){
  var output=ci.getReturnValue();
  var expected=output.is(ModItems.AXOLOTL_ABSOLUTE.get())?ModItems.AXOLITE_HELMET.get():output.is(ModItems.AXOLOTL_BOOTS.get())?ModItems.AXOLITE_BOOTS.get():output.is(ModItems.AXOLOTL_CHESTPLATE.get())?ModItems.AXOLITE_CHESTPLATE.get():output.is(ModItems.AXOLOTL_LEGGINGS.get())?ModItems.AXOLITE_LEGGINGS.get():null;
  if(expected==null)return;
  for(var stack:input.items())if(stack.is(expected)&&CosmicOxygenUpgrade.tier(stack)==8){var ench=stack.get(DataComponents.ENCHANTMENTS);if(ench!=null){var merged=new net.minecraft.world.item.enchantment.ItemEnchantments.Mutable(output.getOrDefault(DataComponents.ENCHANTMENTS,net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY));for(var entry:ench.entrySet())merged.set(entry.getKey(),Math.max(entry.getIntValue(),merged.getLevel(entry.getKey())));output.set(DataComponents.ENCHANTMENTS,merged.toImmutable());}return;}
 }
}
