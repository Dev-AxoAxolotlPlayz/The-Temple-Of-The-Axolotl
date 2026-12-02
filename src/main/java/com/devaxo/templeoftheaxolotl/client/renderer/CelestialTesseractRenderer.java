package com.devaxo.templeoftheaxolotl.client.renderer;
import com.devaxo.templeoftheaxolotl.client.model.CelestialTesseractModel;
import com.devaxo.templeoftheaxolotl.item.CelestialTesseractItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.renderer.GeoItemRenderer;
public final class CelestialTesseractRenderer extends GeoItemRenderer<CelestialTesseractItem> {
    public CelestialTesseractRenderer(){super(new CelestialTesseractModel());
        addRenderLayer(new software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer<>(this));}
    @Override public void renderByItem(ItemStack item,ItemDisplayContext ctx,PoseStack pose,MultiBufferSource buffer,int light,int overlay){
        pose.pushPose();
        if(ctx==ItemDisplayContext.GUI) {pose.translate(.5,.5,.5);pose.scale(.74f,.74f,.74f);pose.translate(-.5,-.5,-.5);}
        super.renderByItem(item,ctx,pose,buffer,light,overlay);
        pose.popPose();
    }
}
