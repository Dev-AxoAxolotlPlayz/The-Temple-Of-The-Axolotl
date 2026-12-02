package com.devaxo.templeoftheaxolotl.palace;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Draws the worn armor mesh against a static humanoid form, never spawning an entity. */
public final class CelestialArmorDisplayRenderer implements BlockEntityRenderer<CelestialArmorDisplayEntity> {
 private static final ResourceLocation STONE=ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","textures/entity/celestial_armor_mannequin.png");
 private final HumanoidModel<LivingEntity> mannequin;
 private final HumanoidModel<LivingEntity> outer;
 private final HumanoidModel<LivingEntity> inner;
 public CelestialArmorDisplayRenderer(BlockEntityRendererProvider.Context ctx){
   mannequin=new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER));
   outer=new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
   inner=new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));
 }
 @Override public void render(CelestialArmorDisplayEntity be,float partial,PoseStack pose,MultiBufferSource buffer,int light,int overlay){
   BlockState state=be.getBlockState();
   pose.pushPose();
   pose.translate(0.5,1.67,0.5);
   pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-state.getValue(CelestialArmorDisplayBlock.FACING).toYRot()));
   pose.scale(-0.79f,-0.79f,0.79f);
   mannequin.setAllVisible(true);
   mannequin.renderToBuffer(pose,buffer.getBuffer(RenderType.entityCutoutNoCull(STONE)),light,OverlayTexture.NO_OVERLAY,0xffffffff);
   for(int i=0;i<4;i++){
     ItemStack stack=be.getArmor(i);
     EquipmentSlot slot=switch(i){case 0->EquipmentSlot.HEAD;case 1->EquipmentSlot.CHEST;case 2->EquipmentSlot.LEGS;default->EquipmentSlot.FEET;};
     if(stack.isEmpty() || !(stack.getItem() instanceof ArmorItem armor))continue;
     HumanoidModel<LivingEntity> model=slot==EquipmentSlot.LEGS?inner:outer;
     model.setAllVisible(false);
     switch(slot){
      case HEAD -> {model.head.visible=true;model.hat.visible=true;}
      case CHEST -> {model.body.visible=true;model.leftArm.visible=true;model.rightArm.visible=true;}
      case LEGS -> {model.body.visible=true;model.leftLeg.visible=true;model.rightLeg.visible=true;}
      case FEET -> {model.leftLeg.visible=true;model.rightLeg.visible=true;}
      default -> {}
     }
     for(var layer:armor.getMaterial().value().layers()){
       // Respect NeoForge armor texture overrides (including Axolite's dedicated texture).
       // Custom GeckoLib armor mesh geometry still needs an in-game renderer check.
       var tex=layer.texture(slot==EquipmentSlot.LEGS);
       try {
         ResourceLocation override=armor.getArmorTexture(stack,null,slot,layer,slot==EquipmentSlot.LEGS);
         if(override!=null)tex=override;
       } catch (RuntimeException unavailableWithoutWearer) {
         // Some third-party armor requires a living wearer. Use its normal material layer.
       }
       model.renderToBuffer(pose,buffer.getBuffer(RenderType.armorCutoutNoCull(tex)),light,OverlayTexture.NO_OVERLAY,0xffffffff);
     }
   }
   pose.popPose();
 }
 @Override public boolean shouldRenderOffScreen(CelestialArmorDisplayEntity be){return false;}
}
