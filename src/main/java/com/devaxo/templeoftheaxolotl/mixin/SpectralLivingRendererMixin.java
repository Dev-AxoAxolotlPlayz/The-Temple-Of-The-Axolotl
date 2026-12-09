package com.devaxo.templeoftheaxolotl.mixin;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import com.devaxo.templeoftheaxolotl.client.SpectralVisuals;
@Mixin(LivingEntityRenderer.class)
public abstract class SpectralLivingRendererMixin extends EntityRenderer<LivingEntity> {
 protected SpectralLivingRendererMixin(EntityRendererProvider.Context context){super(context);}
 @Inject(method="getRenderType",at=@At("HEAD"),cancellable=true,require=0)
 private void tota$spectralLayer(LivingEntity e,boolean body,boolean translucent,boolean glowing,CallbackInfoReturnable<RenderType> cir){if(SpectralVisuals.ghost(e)&&!(e instanceof com.devaxo.templeoftheaxolotl.entity.AbyssalAxolotlEntity)){cir.setReturnValue(RenderType.entityTranslucent(SpectralVisuals.texture(e,getTextureLocation(e))));}}
 @Unique private boolean tota$ghost;
 @Inject(method="render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",at=@At("HEAD"),require=0)
 private void tota$begin(LivingEntity e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light,CallbackInfo ci){tota$ghost=SpectralVisuals.ghost(e)&&!(e instanceof com.devaxo.templeoftheaxolotl.entity.AbyssalAxolotlEntity);tota$fullbright=tota$ghost&&!(e instanceof com.devaxo.templeoftheaxolotl.entity.AbyssalAxolotlEntity);}
 @Unique private boolean tota$fullbright;
 @ModifyArg(method="render",at=@At(value="INVOKE",target="Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"),index=2,require=0)
 private int tota$light(int light){return tota$fullbright?0xF000F0:light;}
 @ModifyArg(method="render",at=@At(value="INVOKE",target="Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"),index=4,require=0)
 private int tota$alpha(int color){return tota$ghost?(color&0x00ffffff)|0x55000000:color;}
}
