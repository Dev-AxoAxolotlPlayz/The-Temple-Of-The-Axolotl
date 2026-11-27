package com.devaxo.templeoftheaxolotl.client.renderer;
import com.devaxo.templeoftheaxolotl.client.model.CelestialWorkstationModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
/** The uploaded solid-geometry model with the supplied, separate emissive mask. */
public final class CelestialWorkstationRenderer<T extends BlockEntity & GeoBlockEntity> extends GeoBlockRenderer<T> {
    public CelestialWorkstationRenderer(BlockEntityRendererProvider.Context context, String name) {
        super(new CelestialWorkstationModel<>(name));
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
    @Override public AABB getRenderBoundingBox(T block) { return new AABB(block.getBlockPos()).inflate(1.0); }
}
