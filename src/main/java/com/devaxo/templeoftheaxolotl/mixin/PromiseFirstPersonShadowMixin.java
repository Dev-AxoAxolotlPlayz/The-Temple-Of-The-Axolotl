package com.devaxo.templeoftheaxolotl.mixin;

import com.devaxo.templeoftheaxolotl.client.PromiseVisualState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelReader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hide only the local player's ground-shadow disk during Promise's custom
 * first-person body rendering. Keep all other shadows and third-person intact. */
@Mixin(EntityRenderDispatcher.class)
public abstract class PromiseFirstPersonShadowMixin {
    @Inject(method="renderShadow",at=@At("HEAD"),cancellable=true)
    private static void tota$hidePromiseFirstPersonShadow(PoseStack pose,
            MultiBufferSource buffers,Entity entity,float opacity,float partial,
            LevelReader level,float radius,CallbackInfo ci) {
        Minecraft mc=Minecraft.getInstance();
        if(entity==mc.player && mc.player!=null && mc.options.getCameraType().isFirstPerson()
                && PromiseVisualState.get(mc.player.getUUID()).equipped()) ci.cancel();
    }
}
