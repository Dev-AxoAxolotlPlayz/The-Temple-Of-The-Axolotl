package com.devaxo.templeoftheaxolotl.mixin;

import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.item.AxoliteCondition;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cosmic Trident is indestructible. The ordinary Axolite and vanilla Trident
 * Axolite gear stops at one remaining durability; ordinary vanilla tridents
 * retain vanilla durability. Covers melee, Riptide, and other item damage.
 */
@Mixin(ItemStack.class)
public abstract class CosmicTridentDurabilityMixin {
    @Inject(method = "hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V",
            at = @At("HEAD"), cancellable = true)
    private void tota$keepCosmicIntact(int amount, LivingEntity holder, EquipmentSlot slot, CallbackInfo ci) {
        ItemStack stack = (ItemStack) (Object) this;
        if (stack.is(ModItems.COSMIC_TRIDENT.get())) { ci.cancel(); return; }
        if (!AxoliteCondition.managed(stack) || amount <= 0 || !stack.isDamageableItem()) return;
        int allowed = Math.max(0, stack.getMaxDamage() - 1 - stack.getDamageValue());
        if (allowed == 0) { ci.cancel(); return; }
        if (amount > allowed) {
            // Delegate the permitted part through vanilla to retain Unbreaking
            // and repair event semantics, then protect the final durability.
            stack.hurtAndBreak(allowed, holder, slot);
            ci.cancel();
        }
    }
}
