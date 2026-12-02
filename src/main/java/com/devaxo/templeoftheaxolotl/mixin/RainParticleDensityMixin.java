package com.devaxo.templeoftheaxolotl.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
@Mixin(net.minecraft.client.renderer.LevelRenderer.class)
public abstract class RainParticleDensityMixin {
 @ModifyConstant(method="tickRain",constant=@Constant(floatValue=100.0F),require=0)
 private float tota$reduceSplashDensity(float original){return original*.20f;}
}
