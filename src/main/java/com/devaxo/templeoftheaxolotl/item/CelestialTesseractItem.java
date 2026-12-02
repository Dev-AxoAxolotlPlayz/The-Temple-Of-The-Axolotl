package com.devaxo.templeoftheaxolotl.item;

import com.devaxo.templeoftheaxolotl.client.renderer.CelestialTesseractRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;
import java.util.function.Consumer;

/** The stolen crown tesseract, reassembled with four Eyes of the Abyss. */
public final class CelestialTesseractItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache=GeckoLibUtil.createInstanceCache(this);
    public CelestialTesseractItem(Properties props) { super(props); }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this,"orbital_crown",0,
                state -> state.setAndContinue(RawAnimation.begin().thenLoop("orbital_crown"))));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
    @Override public void createGeoRenderer(Consumer<GeoRenderProvider> consumer){
        consumer.accept(new GeoRenderProvider() {
            private CelestialTesseractRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getGeoItemRenderer(){
                if(renderer==null)renderer=new CelestialTesseractRenderer();
                return renderer;
            }
        });
    }
}
