package com.devaxo.templeoftheaxolotl.client.renderer;

import com.devaxo.templeoftheaxolotl.client.model.AbyssBestiaryModel;
import com.devaxo.templeoftheaxolotl.entity.AbyssBestiaryEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Uses source PNG alpha where present; leaves species geometry at its authored scale. */
public class AbyssBestiaryRenderer extends GeoEntityRenderer<AbyssBestiaryEntity> {
    public AbyssBestiaryRenderer(EntityRendererProvider.Context context) {
        super(context, new AbyssBestiaryModel());
        addRenderLayer(new software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer<>(this));
        this.shadowRadius = 0.0F;
    }
    @Override public void preRender(PoseStack poseStack, AbyssBestiaryEntity creature,
            BakedGeoModel model, MultiBufferSource buffers, VertexConsumer vertices,
            boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        if (!isReRender) {
            var species = creature.species();
            float scale = species.visualScale();
            if (species.headOnlyHitbox()) {
                // Translate the rendered skeleton so the head's pivot sits in the
                // smaller server collision volume even after yaw/pitch transforms.
                poseStack.translate(0.0, species.hitboxHeight()*0.55 - scale*species.headPivotY()/16.0,
                        -scale*species.headPivotZ()/16.0);
            }
            poseStack.scale(scale, scale, scale);
        }
        super.preRender(poseStack, creature, model, buffers, vertices, isReRender,
                partialTick, packedLight, packedOverlay, colour);
    }
    @Override public boolean shouldRender(AbyssBestiaryEntity creature, Frustum frustum,
            double cameraX, double cameraY, double cameraZ) {
        // Giant models extend well beyond their deliberately head-sized hitboxes.
        // Eldritch wave SCALE multiplies the physical body as well as the model.
        // Include it in the oversized-model frustum bound so 2.5x/3x mobs
        // do not disappear while their geometry still intersects the view.
        double waveScale = creature.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.SCALE);
        return frustum.isVisible(creature.getBoundingBox().inflate(
                Math.max(8, creature.species().visualScale() * waveScale * 14)));
    }
    @Override public RenderType getRenderType(AbyssBestiaryEntity entity, ResourceLocation texture,
            MultiBufferSource source, float partialTick) {
        // Only species with intentionally semi-transparent body textures use blending.
        // Ordinary opaque bodies MUST use a depth-writing pass: treating giant fish
        // and serpents as translucent makes background portals/water bleed through.
        return switch (entity.species()) {
            case BARREL_AMPHIPOD, BIGFIN_SQUID, GLOWING_SUCKER_OCTOPUS,
                 VAMPIRE_SQUID -> RenderType.entityTranslucent(texture);
            default -> super.getRenderType(entity, texture, source, partialTick);
        };
    }
}
