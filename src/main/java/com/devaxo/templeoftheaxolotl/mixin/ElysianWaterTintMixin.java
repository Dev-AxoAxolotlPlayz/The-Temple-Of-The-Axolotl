package com.devaxo.templeoftheaxolotl.mixin;

import com.devaxo.templeoftheaxolotl.client.ElysianWaterVisual;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LiquidBlockRenderer.class)
public abstract class ElysianWaterTintMixin {
    @Redirect(method="tesselate",at=@At(value="INVOKE",target="Lnet/neoforged/neoforge/client/extensions/common/IClientFluidTypeExtensions;getTintColor(Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;)I",remap=false))
    private int tota$elysianTint(IClientFluidTypeExtensions extension,FluidState fluid,BlockAndTintGetter level,BlockPos pos){
        // Gold/blue colors and 140/255 alpha are already baked into the sprites; do not multiply alpha twice.
        return ElysianWaterVisual.applies(pos,fluid)?0xFFFFFFFF:extension.getTintColor(fluid,level,pos);
    }
}
