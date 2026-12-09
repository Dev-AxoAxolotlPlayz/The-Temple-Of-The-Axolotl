package com.devaxo.templeoftheaxolotl.mixin;
import com.devaxo.templeoftheaxolotl.underworld.UnderworldSpectres;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.GoalUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Reject foreign regions inside the native random destination search, not after walking. */
@Mixin(GoalUtils.class)
public abstract class SpectreRandomPositionMixin {
 @Inject(method="isRestricted",at=@At("HEAD"),cancellable=true)
 private static void tota$regional(boolean restricted,PathfinderMob mob,BlockPos pos,CallbackInfoReturnable<Boolean> cir){if(!UnderworldSpectres.permits(mob,pos.getX()+.5,pos.getZ()+.5))cir.setReturnValue(true);}
}
