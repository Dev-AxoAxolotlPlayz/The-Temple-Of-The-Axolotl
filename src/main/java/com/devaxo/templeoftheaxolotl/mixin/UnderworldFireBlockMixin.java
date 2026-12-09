package com.devaxo.templeoftheaxolotl.mixin;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(FireBlock.class)
public abstract class UnderworldFireBlockMixin {
 @Inject(method="tick",at=@At("HEAD"),cancellable=true,require=0)
 private void tota$noUnderworldSpread(BlockState s,ServerLevel l,BlockPos p,RandomSource r,CallbackInfo ci){if(com.devaxo.templeoftheaxolotl.grave.LimboRecovery.isLimbo(l))ci.cancel();}
}
