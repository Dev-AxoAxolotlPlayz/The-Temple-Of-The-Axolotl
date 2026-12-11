package com.devaxo.templeoftheaxolotl.mixin;

import com.devaxo.templeoftheaxolotl.client.ElysianWaterVisual;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.textures.FluidSpriteCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=FluidSpriteCache.class,remap=false)
public abstract class ElysianWaterSpriteMixin {
    @Inject(method="getFluidSprites",at=@At("RETURN"),cancellable=true)
    private static void tota$elysianSprites(BlockAndTintGetter level,BlockPos pos,FluidState fluid,CallbackInfoReturnable<TextureAtlasSprite[]> cir){
        if(!ElysianWaterVisual.applies(pos,fluid))return;
        var sprites=cir.getReturnValue().clone();
        sprites[0]=FluidSpriteCache.getSprite(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","block/elysian_water_still"));
        sprites[1]=FluidSpriteCache.getSprite(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","block/elysian_water_flow"));
        // Retain a distinct overlay slot so side faces do not lose their back face.
        if(sprites.length>2&&sprites[2]!=null)sprites[2]=FluidSpriteCache.getSprite(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","block/elysian_water_still"));
        cir.setReturnValue(sprites);
    }
}
