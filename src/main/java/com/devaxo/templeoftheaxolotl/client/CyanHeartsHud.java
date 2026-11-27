package com.devaxo.templeoftheaxolotl.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl",value=Dist.CLIENT)
public final class CyanHeartsHud {
    private static float reserve;
    public static void receive(float v){reserve=Math.max(0f,v);}
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){reserve=0;}
    private static final String[] HEART={"0110110","1111111","1111111","1111111","0111110","0011100","0001000"};
    @SubscribeEvent public static void render(RenderGuiEvent.Post e){
        var mc=Minecraft.getInstance();var p=mc.player;
        if(p==null || mc.options.hideGui || mc.gameMode==null || !mc.gameMode.canHurtPlayer() || reserve<=0 || !p.isAlive())return;
        var g=e.getGuiGraphics();
        // The compact health bar no longer grows extra rows with maximum HP.
        // Siphon/cyan reserve hearts live above the OowoO shield, beside absorption hearts.
        // Same hotbar-bounded left lane as the OowoO shield and absorption hearts.
        int x=g.guiWidth()/2+CelestialVitalsHud.LEFT_BAR_OFFSET;
        int shieldY=g.guiHeight()-CelestialVitalsHud.HOTBAR_TOP_OFFSET
                -CelestialVitalsHud.SHIELD_OFFSET_FROM_HOTBAR_TOP;
        int anchorY = com.devaxo.templeoftheaxolotl.event.StarryOowooShield.maximum(p) > 0
                ? shieldY : g.guiHeight()-CelestialVitalsHud.HOTBAR_TOP_OFFSET-6;
        int y=anchorY-(p.getAbsorptionAmount()>0 ? 19 : 9);
        float value=Math.min(reserve,p.getMaxHealth()*.5f);
        CelestialVitalsHud.drawBonusHearts(g,x,y,value,0xff45e5ed,0xff214853);
    }
}
