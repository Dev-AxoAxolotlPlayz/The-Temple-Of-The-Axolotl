package com.devaxo.templeoftheaxolotl.mixin;
import net.minecraft.world.level.material.LavaFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(LavaFluid.class)
public abstract class UnderworldLavaFluidMixin {
 @Inject(method="randomTick",at=@At("HEAD"),cancellable=true,require=0)
 private void tota$noUnderworldSpread(Level l,BlockPos p,FluidState s,RandomSource r,CallbackInfo ci){if(com.devaxo.templeoftheaxolotl.grave.LimboRecovery.isLimbo(l))ci.cancel();}
}
