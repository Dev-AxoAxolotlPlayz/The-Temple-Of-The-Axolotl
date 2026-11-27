package com.devaxo.templeoftheaxolotl.client.renderer;
import com.devaxo.templeoftheaxolotl.reef.DivineClusterBlockEntity;
import com.devaxo.templeoftheaxolotl.client.model.DivineClusterCuteModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
public final class DivineClusterCuteRenderer extends GeoBlockRenderer<DivineClusterBlockEntity> {
 public DivineClusterCuteRenderer(BlockEntityRendererProvider.Context ctx){super(new DivineClusterCuteModel());addRenderLayer(new AutoGlowingGeoLayer<>(this));}
}
