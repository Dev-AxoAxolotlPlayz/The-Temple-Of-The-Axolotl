package com.devaxo.templeoftheaxolotl.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Glow only the distal tentacle-tip UV islands, not the entire translucent squid. */
public final class VampireSquidRenderer extends AbyssBestiaryRenderer {
    public VampireSquidRenderer(EntityRendererProvider.Context context) {
        super(context);
        // The shared AbyssBestiaryRenderer already installs the emissive mask layer.
    }
}
