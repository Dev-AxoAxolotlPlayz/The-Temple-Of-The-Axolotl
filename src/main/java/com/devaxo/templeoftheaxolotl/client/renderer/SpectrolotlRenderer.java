package com.devaxo.templeoftheaxolotl.client.renderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
/** Temporary non-emissive fallback until dedicated ghost geometry is supplied. */
public final class SpectrolotlRenderer extends AbyssalAxolotlRenderer {
 public SpectrolotlRenderer(EntityRendererProvider.Context context){super(context,false);}
}
