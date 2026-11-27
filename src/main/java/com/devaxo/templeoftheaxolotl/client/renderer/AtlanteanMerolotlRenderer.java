package com.devaxo.templeoftheaxolotl.client.renderer;
import com.devaxo.templeoftheaxolotl.entity.AtlanteanMerolotlEntity;
import com.devaxo.templeoftheaxolotl.client.model.AtlanteanMerolotlModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
public class AtlanteanMerolotlRenderer extends GeoEntityRenderer<AtlanteanMerolotlEntity> {
    public AtlanteanMerolotlRenderer(EntityRendererProvider.Context context) {
        super(context, new AtlanteanMerolotlModel());
        addRenderLayer(new software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer<>(this));
        // GeoEntityRenderer does not provide vanilla LivingEntityRenderer equipment layers.
        // Attach naturally spawned handheld gear to the animated right-arm bone.
        addRenderLayer(new software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer<AtlanteanMerolotlEntity>(this) {
            @Override protected net.minecraft.world.item.ItemStack getStackForBone(
                    software.bernie.geckolib.cache.object.GeoBone bone, AtlanteanMerolotlEntity merolotl) {
                return "right_arm".equals(bone.getName())
                        ? merolotl.getMainHandItem() : net.minecraft.world.item.ItemStack.EMPTY;
            }
        });
    }
    // Yaw-independent bounds cover the scaled model even when its center is offscreen.
    @Override
    public boolean shouldRender(AtlanteanMerolotlEntity entity, Frustum frustum,
                                double camX, double camY, double camZ) {
        double horizontal = Math.max(2.0, entity.getBbWidth() * 2.0 * 1.5);
        double vertical = Math.max(2.0, entity.getBbHeight() * 2.0);
        AABB visualBounds = entity.getBoundingBox().inflate(horizontal, vertical, horizontal);
        return frustum.isVisible(visualBounds);
    }
}
