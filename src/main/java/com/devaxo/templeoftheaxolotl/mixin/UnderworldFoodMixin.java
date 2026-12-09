package com.devaxo.templeoftheaxolotl.mixin;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(FoodData.class)
public abstract class UnderworldFoodMixin {
 @Inject(method="tick",at=@At("HEAD"),cancellable=true)
 private void tota$noNaturalRegeneration(Player player,CallbackInfo ci){if(player instanceof ServerPlayer p&&com.devaxo.templeoftheaxolotl.grave.LimboRecovery.active(p))ci.cancel();}
}
