package com.devaxo.templeoftheaxolotl.mixin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.devaxo.templeoftheaxolotl.client.SpectralVisuals;
@Mixin(RenderLayer.class)
public abstract class SpectralRenderLayerMixin {
 @Inject(method="renderColoredCutoutModel",at=@At("HEAD"),cancellable=true,require=0)
 private static <T extends LivingEntity> void tota$ghostLayer(EntityModel<T> model,ResourceLocation texture,PoseStack pose,MultiBufferSource buffers,int light,T entity,int color,CallbackInfo ci){
  if(!SpectralVisuals.ghost(entity)||entity instanceof com.devaxo.templeoftheaxolotl.entity.AbyssalAxolotlEntity)return;
  // Missing optional profession layers must not paint a magenta fallback over the base villager.
  if(net.minecraft.client.Minecraft.getInstance().getResourceManager().getResource(texture).isEmpty()){ci.cancel();return;}
  int spectralLight=entity instanceof com.devaxo.templeoftheaxolotl.entity.AbyssalAxolotlEntity?light:0xF000F0;
  model.renderToBuffer(pose,buffers.getBuffer(RenderType.entityTranslucent(texture)),spectralLight,LivingEntityRenderer.getOverlayCoords(entity,0), (color&0xFFFFFF)|0x55000000);ci.cancel();
 }
}
