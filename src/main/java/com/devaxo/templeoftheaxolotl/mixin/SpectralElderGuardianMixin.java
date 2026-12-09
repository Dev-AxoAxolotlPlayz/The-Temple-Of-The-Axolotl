package com.devaxo.templeoftheaxolotl.mixin;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.devaxo.templeoftheaxolotl.underworld.UnderworldSpectres;
@Mixin(ElderGuardian.class)
public abstract class SpectralElderGuardianMixin extends Guardian {
 protected SpectralElderGuardianMixin(EntityType<? extends Guardian> type,Level level){super(type,level);}
 @Inject(method="customServerAiStep",at=@At("HEAD"),cancellable=true)
 private void tota$noSpectralFatigue(CallbackInfo ci){if(UnderworldSpectres.spectral(this)){super.customServerAiStep();ci.cancel();}}
}
