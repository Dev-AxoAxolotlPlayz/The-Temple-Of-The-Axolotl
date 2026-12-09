package com.devaxo.templeoftheaxolotl.client;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import com.devaxo.templeoftheaxolotl.effect.ModEffects;
@EventBusSubscriber(modid="temple_of_the_axolotl",value=Dist.CLIENT)
public final class SpiritWalkerOverlay {
 @SubscribeEvent public static void render(RenderGuiEvent.Pre e){var mc=Minecraft.getInstance();if(mc.player==null||!mc.options.getCameraType().isFirstPerson()||!mc.player.hasEffect(ModEffects.SPIRIT_WALKER))return;var g=e.getGuiGraphics();int w=g.guiWidth(),h=g.guiHeight();g.fill(0,0,w,h,0x12b8e6ff);for(int i=0;i<20;i++){int x=i*w/100,y=i*h/100;int color=((20-i)*2<<24)|0x00dceeff;g.fillGradient(x,y,w-x,y+Math.max(1,h/100),color,0x00dceeff);g.fillGradient(x,h-y-Math.max(1,h/100),w-x,h-y,0x00dceeff,color);}}
}
