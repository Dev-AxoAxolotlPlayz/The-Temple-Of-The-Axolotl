package com.devaxo.templeoftheaxolotl.client.renderer;

import com.devaxo.templeoftheaxolotl.client.model.AxolotlAllfatherModel;
import com.devaxo.templeoftheaxolotl.entity.AxolotlAllfatherEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;
import org.joml.Vector3f;

/** Four beams originate from the model's actual animated crystal-horn transforms. */
public final class AxolotlAllfatherRenderer extends GeoEntityRenderer<AxolotlAllfatherEntity> {
    private final Vec3[] hornPoints=new Vec3[4];
    private boolean captureLaserAnchors;
    private static final String[] HORNS={"Horns","Horns2","Horns3","Horns4"};
    public AxolotlAllfatherRenderer(EntityRendererProvider.Context context){
        super(context,new AxolotlAllfatherModel());
        addRenderLayer(new BlockAndItemGeoLayer<AxolotlAllfatherEntity>(this){
            @Override protected ItemStack getStackForBone(GeoBone bone,AxolotlAllfatherEntity entity){
                return "weapon_anchor".equals(bone.getName()) ? entity.getItemBySlot(EquipmentSlot.MAINHAND) : ItemStack.EMPTY;
            }
            @Override protected ItemDisplayContext getTransformTypeForStack(GeoBone bone,ItemStack stack,AxolotlAllfatherEntity entity){
                return ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
            }
        });
    }
    @Override public void preRender(PoseStack pose, AxolotlAllfatherEntity entity,
            software.bernie.geckolib.cache.object.BakedGeoModel model, MultiBufferSource buffers,
            com.mojang.blaze3d.vertex.VertexConsumer vertices, boolean rerender,
            float partialTick, int light, int overlay, int colour) {
        // Apply the 0.8 visual scale once; secondary item layers must not
        // accidentally double-scale the GeoEntityRenderer root pose.
        if (!rerender) pose.scale(AxolotlAllfatherEntity.MODEL_SCALE,
                AxolotlAllfatherEntity.MODEL_SCALE, AxolotlAllfatherEntity.MODEL_SCALE);
        super.preRender(pose, entity, model, buffers, vertices, rerender,
                partialTick, light, overlay, colour);
    }

    @Override public void render(AxolotlAllfatherEntity entity,float yaw,float tick,PoseStack pose,
            MultiBufferSource buffers,int packedLight){
        java.util.Arrays.fill(hornPoints,null);
        var target=entity.activeLaserTarget();
        // Idle/walking Allfather does not need four animated horn-matrix captures.
        captureLaserAnchors = target != null;
        super.render(entity,yaw,tick,pose,buffers,packedLight);
        if(target==null)return;
        Vec3 rel=target.getPosition(tick).add(0,target.getBbHeight()*.5,0).subtract(entity.getPosition(tick));
        Vector3f endpoint=pose.last().pose().transformPosition(new Vector3f((float)rel.x,(float)rel.y,(float)rel.z));
        Vec3 to=new Vec3(endpoint.x,endpoint.y,endpoint.z);
        for(int i=0;i<4;i++) {
            Vec3 from=hornPoints[i];if(from==null)continue;
            Vec3 tangent=to.subtract(from).normalize().add(new Vec3((i&1)==0?.38:-.38,.24,(i&2)==0?.32:-.32));
            com.devaxo.templeoftheaxolotl.client.PromiseWearableRender.coloredBeam(
                    buffers,from,to,tangent,true,.68,85,230,255);
        }
    }

    /** All bones, including the central gemstone, now use a single non-blended pass. */
    @Override public RenderType getRenderType(AxolotlAllfatherEntity entity,
            net.minecraft.resources.ResourceLocation texture, MultiBufferSource buffers, float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override public void renderRecursively(PoseStack pose,AxolotlAllfatherEntity entity,GeoBone bone,
            net.minecraft.client.renderer.RenderType type,MultiBufferSource buffers,
            com.mojang.blaze3d.vertex.VertexConsumer vertices,boolean rerender,
            float partial,int light,int overlay,int colour) {
        if(!rerender && captureLaserAnchors)for(int i=0;i<4;i++)if(HORNS[i].equals(bone.getName())){
            pose.pushPose();
            software.bernie.geckolib.util.RenderUtil.prepMatrixForBone(pose,bone);
            software.bernie.geckolib.util.RenderUtil.translateToPivotPoint(pose,bone);
            Vector3f tip=pose.last().pose().transformPosition(new Vector3f(0,.20f,0));
            hornPoints[i]=new Vec3(tip.x,tip.y,tip.z);
            pose.popPose();break;
        }
        super.renderRecursively(pose, entity, bone, type, buffers, vertices,
                rerender, partial, light, overlay, colour);
    }
    @Override public boolean shouldShowName(AxolotlAllfatherEntity entity){return entity.hasCustomName()||super.shouldShowName(entity);}
}
