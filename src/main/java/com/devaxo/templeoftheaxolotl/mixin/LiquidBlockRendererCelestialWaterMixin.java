package com.devaxo.templeoftheaxolotl.mixin;

import com.devaxo.templeoftheaxolotl.client.CelestialWaterMode;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/**
 * Cheap celestial-water identifier, not a wave-geometry hook.
 *
 * The translucent shader needs to distinguish water from glass and other
 * translucent faces. A reserved vertex-alpha byte (251) identifies water;
 * the fragment shader restores the intended translucency independently.
 * This does not scan the seabed, alter vertices, or change physics.
 */
@Mixin(LiquidBlockRenderer.class)
public abstract class LiquidBlockRendererCelestialWaterMixin {
    private static final String VERTEX =
        "Lnet/minecraft/client/renderer/block/LiquidBlockRenderer;vertex(Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFFFFFFI)V";

    @ModifyArgs(method = "tesselate", at = @At(value = "INVOKE", target = VERTEX), require = 0)
    private void tota$markCelestialWater(Args args, BlockAndTintGetter level, BlockPos pos,
                                          VertexConsumer buffer, BlockState state, FluidState fluid) {
        if (!CelestialWaterMode.enabled() || !fluid.is(FluidTags.WATER)) return;
        // LiquidBlockRenderer.vertex(..., r, g, b, alpha, u, v, light).
        // Alpha is index 7 (not V texture coordinate index 9).
        args.set(7, 251.0f / 255.0f);
    }
}
