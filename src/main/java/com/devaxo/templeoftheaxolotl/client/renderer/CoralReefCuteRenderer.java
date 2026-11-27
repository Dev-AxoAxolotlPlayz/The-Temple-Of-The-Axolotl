package com.devaxo.templeoftheaxolotl.client.renderer;
import com.devaxo.templeoftheaxolotl.reef.CoralReefBlockEntity;
import com.devaxo.templeoftheaxolotl.client.model.CoralReefCuteModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
public final class CoralReefCuteRenderer extends GeoBlockRenderer<CoralReefBlockEntity> {
 public CoralReefCuteRenderer(BlockEntityRendererProvider.Context ctx){super(new CoralReefCuteModel());addRenderLayer(new AutoGlowingGeoLayer<>(this));}
 @Override public boolean shouldRenderOffScreen(CoralReefBlockEntity e){return true;}
 @Override public AABB getRenderBoundingBox(CoralReefBlockEntity e){return new AABB(e.getBlockPos()).inflate(1,0,1).expandTowards(0,2.5,0);}
}
