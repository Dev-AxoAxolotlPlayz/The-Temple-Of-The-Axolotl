package com.devaxo.templeoftheaxolotl.mixin;
import com.devaxo.templeoftheaxolotl.underworld.UnderworldSpectres;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(MoveControl.class)
public abstract class SpectreMoveControlMixin {
 @Shadow @Final protected Mob mob;
 @Inject(method="setWantedPosition",at=@At("HEAD"),cancellable=true)
 private void tota$rejectForeignRegion(double x,double y,double z,double speed,CallbackInfo ci){if(!UnderworldSpectres.permits(mob,x,z)){mob.getNavigation().stop();ci.cancel();}}
}
