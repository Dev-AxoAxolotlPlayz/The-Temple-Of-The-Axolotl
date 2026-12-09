package com.devaxo.templeoftheaxolotl.client;
import com.devaxo.templeoftheaxolotl.network.RecallStatePayload;
import net.minecraft.client.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientTickEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl",value=Dist.CLIENT)
public final class RecallClient{
 private static CameraType prior;public static boolean eligible,ready;public static int cooldown;public static int elapsed=-1;
 public static boolean active(){return elapsed>=0;}
 public static void receive(RecallStatePayload v){var mc=Minecraft.getInstance();eligible=v.eligible();ready=v.ready();cooldown=v.cooldown();if(v.elapsed()>=0&&prior==null){prior=mc.options.getCameraType();mc.setScreen(null);mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);}elapsed=v.elapsed();if(!active())restore();}
 private static void restore(){if(prior!=null){Minecraft.getInstance().options.setCameraType(prior);prior=null;}elapsed=-1;}
 @SubscribeEvent public static void tick(ClientTickEvent.Pre e){var mc=Minecraft.getInstance();if(mc.player==null){restore();eligible=false;ready=false;cooldown=0;return;}if(cooldown>0)cooldown--;if(active()){mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);if(mc.screen!=null)mc.setScreen(null);KeyMapping.releaseAll();}}
}
