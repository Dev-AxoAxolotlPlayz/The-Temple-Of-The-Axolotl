package com.devaxo.templeoftheaxolotl.client.renderer;
import com.devaxo.templeoftheaxolotl.entity.EldritchSeaMineEntity;
import com.devaxo.templeoftheaxolotl.client.model.EldritchSeaMineModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
public final class EldritchSeaMineRenderer extends GeoEntityRenderer<EldritchSeaMineEntity> {
    public EldritchSeaMineRenderer(EntityRendererProvider.Context context){
        super(context,new EldritchSeaMineModel());
    }
}
