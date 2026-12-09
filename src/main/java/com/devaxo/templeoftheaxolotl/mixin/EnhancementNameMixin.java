package com.devaxo.templeoftheaxolotl.mixin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ItemStack.class)
public abstract class EnhancementNameMixin {
 @Inject(method="getHoverName",at=@At("RETURN"),cancellable=true)
 private void tota$enhancement(CallbackInfoReturnable<Component> cir){var stack=(ItemStack)(Object)this;int n=com.devaxo.templeoftheaxolotl.cosmic.CosmicOxygenUpgrade.tier(stack);if(n==0)n=com.devaxo.templeoftheaxolotl.promise.PromiseUpgrade.level(stack);if(n<=0)return;var name=cir.getReturnValue();String suffix=" U"+n;if(!name.getString().endsWith(suffix))cir.setReturnValue(name.copy().append(suffix));}
}
