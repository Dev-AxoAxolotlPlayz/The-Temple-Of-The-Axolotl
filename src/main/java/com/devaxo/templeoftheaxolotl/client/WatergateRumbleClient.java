package com.devaxo.templeoftheaxolotl.client;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Short, gentle local-first rumble. Disable in config for motion sensitivity. */
@EventBusSubscriber(modid=TempleOfTheAxolotl.MODID, value=Dist.CLIENT)
public final class WatergateRumbleClient {
    private static int remaining, total;
    private static long ticks;
    public static void start(int duration){
        if (!com.devaxo.templeoftheaxolotl.Config.WATERGATE_CAMERA_SHAKE.get()) return;
        remaining=total=Math.min(80,Math.max(0,duration));ticks=0;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(Minecraft.getInstance().level==null) {remaining=0;return;}
        if(remaining>0)remaining--;
        ticks++;
    }
    @SubscribeEvent public static void angles(ViewportEvent.ComputeCameraAngles event){
        if(remaining<=0 || total<=0 || !com.devaxo.templeoftheaxolotl.Config.WATERGATE_CAMERA_SHAKE.get())return;
        float time=ticks;
        float strength=(float)Math.sin(Math.PI*remaining/(float)total);
        float amplitude=.32f*strength;
        event.setPitch(event.getPitch()+(float)Math.sin(time*.9f)*amplitude);
        event.setYaw(event.getYaw()+(float)Math.sin(time*.66f)*amplitude*.65f);
    }
}
