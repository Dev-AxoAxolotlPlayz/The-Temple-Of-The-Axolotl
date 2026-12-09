package com.devaxo.templeoftheaxolotl.mixin;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(GameRenderer.class) public interface LimboPostEffectInvoker {@Invoker("loadEffect") void tota$loadLimboEffect(ResourceLocation id);}
