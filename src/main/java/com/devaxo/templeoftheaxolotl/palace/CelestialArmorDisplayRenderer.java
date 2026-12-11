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
 private net.minecraft.world.entity.decoration.ArmorStand display;
 private final HumanoidModel<LivingEntity> outer;
 private final HumanoidModel<LivingEntity> inner;
 public CelestialArmorDisplayRenderer(BlockEntityRendererProvider.Context ctx){
   mannequin=new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER));
   outer=new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
   inner=new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));
 }
 @Override public void render(CelestialArmorDisplayEntity be,float partial,PoseStack pose,MultiBufferSource buffer,int light,int overlay){
   BlockState state=be.getBlockState();
   float size=state.getValue(CelestialArmorDisplayBlock.FULL)?.77f:.36f;
   boolean empty=true;for(int i=0;i<4;i++)if(!be.getArmor(i).isEmpty())empty=false;
   if(empty){pose.pushPose();pose.translate(.5,.25+1.82*size,.5);pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-state.getValue(CelestialArmorDisplayBlock.FACING).toYRot()-be.rotation()));pose.scale(-size,-size,size);mannequin.setAllVisible(true);mannequin.renderToBuffer(pose,buffer.getBuffer(RenderType.entityCutoutNoCull(STONE)),light,OverlayTexture.NO_OVERLAY,0xffffffff);pose.popPose();return;}
   if(be.getLevel()==null)return;
   if(display==null||display.level()!=be.getLevel()){
     display=new net.minecraft.world.entity.decoration.ArmorStand(be.getLevel(),0,0,0);
     display.setInvisible(true);display.setNoGravity(true);
   }
   for(int i=0;i<4;i++){
     EquipmentSlot slot=switch(i){case 0->EquipmentSlot.HEAD;case 1->EquipmentSlot.CHEST;case 2->EquipmentSlot.LEGS;default->EquipmentSlot.FEET;};
     ItemStack stack=be.getArmor(i);if(!ItemStack.matches(display.getItemBySlot(slot),stack))display.setItemSlot(slot,stack.copy());
   }
   float yaw=state.getValue(CelestialArmorDisplayBlock.FACING).toYRot()+be.rotation();
   display.setYRot(yaw);display.yRotO=yaw;display.yBodyRot=yaw;display.yBodyRotO=yaw;display.yHeadRot=yaw;display.yHeadRotO=yaw;
   pose.pushPose();pose.translate(.5,.22,.5);pose.scale(size,size,size);
   net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().render(display,0,0,0,yaw,partial,pose,buffer,light);
   pose.popPose();
 }
 @Override public net.minecraft.world.phys.AABB getRenderBoundingBox(CelestialArmorDisplayEntity be){return new net.minecraft.world.phys.AABB(be.getBlockPos()).expandTowards(0,1,0);}
 @Override public boolean shouldRenderOffScreen(CelestialArmorDisplayEntity be){return false;}
}
