package com.devaxo.templeoftheaxolotl.mixin;

import com.devaxo.templeoftheaxolotl.compass.TempleHudModules;
import com.devaxo.templeoftheaxolotl.event.PromiseOxygenSwimBoost;
import com.devaxo.templeoftheaxolotl.item.AxolitePlating;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The module tank starts breathing only AFTER the last vanilla air bubble is used. */
@Mixin(LivingEntity.class)
public abstract class RepositoryAirMixin {
    @Inject(method = "decreaseAirSupply", at = @At("RETURN"), cancellable = true)
    private void tota$useReserveAfterBreath(int air, CallbackInfoReturnable<Integer> cir) {
        if (!((Object) this instanceof ServerPlayer player)) return;
        if (air > 0 || cir.getReturnValue() >= air) return;

        var tank = TempleHudModules.getSlot(player, 3);
        int oxygen = AxolitePlating.oxygen(tank);
        if (oxygen <= 0) return;

        // Space boost is ALREADY spending tank O2 directly on this tick.
        // Do not charge an additional one-unit breathing cost on top of 2.5x.
        if (!PromiseOxygenSwimBoost.isBoosting(player)) {
            if (!com.devaxo.templeoftheaxolotl.cosmic.CosmicOxygenUpgrade.conserve(player, player.getRandom()))
                AxolitePlating.oxygen(tank, oxygen - 1);
            TempleHudModules.storeSlot(player, 3, tank);
        }

        // Hold the vanilla meter at zero bubbles while reserve oxygen is usable.
        // When the reserve empties, vanilla drowning resumes normally.
        cir.setReturnValue(0);
    }
}
