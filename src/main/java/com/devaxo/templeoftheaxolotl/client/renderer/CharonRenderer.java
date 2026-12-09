package com.devaxo.templeoftheaxolotl.client.renderer;
import com.devaxo.templeoftheaxolotl.underworld.CharonEntity;
import com.devaxo.templeoftheaxolotl.client.model.CharonModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
public final class CharonRenderer extends GeoEntityRenderer<CharonEntity> {
 public CharonRenderer(EntityRendererProvider.Context c){super(c,new CharonModel());addRenderLayer(new software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer<>(this));}
}
