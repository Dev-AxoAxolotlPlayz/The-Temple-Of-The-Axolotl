package com.devaxo.templeoftheaxolotl.client.renderer;

import com.devaxo.templeoftheaxolotl.brewing.CosmicBrewingEntity;
import com.devaxo.templeoftheaxolotl.client.model.CosmicBrewingModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * Base texture uses binary alpha, so the ordinary stand should render with a
 * depth-writing cutout pass. The separate glow layer is restored, but it now
 * relies on a sparse glowmask texture instead of a copied full-texture mask.
 */
public class CosmicBrewingRenderer extends GeoBlockRenderer<CosmicBrewingEntity> {
    public CosmicBrewingRenderer(BlockEntityRendererProvider.Context context) {
        super(new CosmicBrewingModel());
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public RenderType getRenderType(CosmicBrewingEntity block, ResourceLocation texture,
                                    MultiBufferSource buffers, float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
