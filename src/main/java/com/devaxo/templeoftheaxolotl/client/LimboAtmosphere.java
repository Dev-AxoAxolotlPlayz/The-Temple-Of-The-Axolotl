package com.devaxo.templeoftheaxolotl.client;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.network.PacketDistributor;
import com.devaxo.templeoftheaxolotl.grave.DeathTransitionPayload;
import static com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.*;
@EventBusSubscriber(modid="temple_of_the_axolotl",value=Dist.CLIENT)
public final class LimboAtmosphere {
 private static long transition;private static int waiting;private static boolean retry;
 public static void begin(long n,boolean again){transition=n;retry=again;waiting=0;}
 public static void finish(){if(transition!=0)PacketDistributor.sendToServer(new DeathTransitionPayload.Ack(transition));transition=0;waiting=0;}
 private static boolean here(){var mc=Minecraft.getInstance();return mc.level!=null&&mc.level.dimension().location().toString().equals("temple_of_the_axolotl:limbo");}
 private static double mist(){var mc=Minecraft.getInstance();if(!here()||mc.player==null)return 0;double z=mc.player.getZ(),x=mc.player.getX();if(z>=GATE)return 0;double d=Math.abs(Math.abs(x-center(z))-bank(z));double falloff=Math.max(0,1-d/60);double downstream=Math.max(0,Math.min(1,1-z/GATE));return falloff*(.15+.85*downstream)*Math.max(0,Math.min(1,(GATE-z)/150));}
 @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true) public static void fog(ViewportEvent.RenderFog e){double m=mist();if(m>.015){e.setNearPlaneDistance((float)(e.getNearPlaneDistance()*(1-m)));e.setFarPlaneDistance((float)Math.min(e.getFarPlaneDistance(),180-146*m));e.setCanceled(true);}}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void color(ViewportEvent.ComputeFogColor e){double m=mist();if(m>0){e.setRed((float)(e.getRed()*(1-m)+.43*m));e.setGreen((float)(e.getGreen()*(1-m)+.43*m));e.setBlue((float)(e.getBlue()*(1-m)+.48*m));}}
 private static void overlay(net.minecraft.client.gui.GuiGraphics g){if(transition==0||Minecraft.getInstance().screen instanceof UnderworldDeathScreen)return;UnderworldDeathScreen.artwork(g,retry,g.guiWidth(),g.guiHeight());}
 @SubscribeEvent public static void loading(ScreenEvent.Render.Post e){overlay(e.getGuiGraphics());}
 @SubscribeEvent public static void hud(RenderGuiEvent.Post e){overlay(e.getGuiGraphics());}
 @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){transition=0;waiting=0;}
 @SubscribeEvent public static void tick(ClientTickEvent.Post e){var mc=Minecraft.getInstance();if(transition!=0&&here()&&mc.player!=null&&mc.screen==null){mc.setScreen(new UnderworldDeathScreen(retry));}if(transition!=0&&!here()&&++waiting>1200){transition=0;waiting=0;}if(!here()||mc.player==null||mc.isPaused())return;var l=mc.level;var p=mc.player;if(region(p.getZ())==4&&l.random.nextInt(3)==0){double x=p.getX()+l.random.nextDouble()*20-10,y=p.getY()+l.random.nextDouble()*7,z=p.getZ()+l.random.nextDouble()*20-10;if(l.getBlockState(net.minecraft.core.BlockPos.containing(x,y,z)).isAir())l.addParticle(ParticleTypes.END_ROD,x,y,z,.002,.008,.002);}}
}
