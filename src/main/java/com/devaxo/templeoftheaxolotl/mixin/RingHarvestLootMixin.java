package com.devaxo.templeoftheaxolotl.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(net.minecraft.world.level.block.Block.class)
public abstract class RingHarvestLootMixin {
 @Inject(method="popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V",at=@At("HEAD"),cancellable=true,require=0)
 private static void tota$bundleRingHarvest(Level level,BlockPos pos,ItemStack stack,CallbackInfo ci){if(com.devaxo.templeoftheaxolotl.loot.WorldLoot.captureRing(level,pos,stack))ci.cancel();}
}
