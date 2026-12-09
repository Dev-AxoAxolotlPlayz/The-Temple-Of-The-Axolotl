package com.devaxo.templeoftheaxolotl.client;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import com.devaxo.templeoftheaxolotl.underworld.*;
@EventBusSubscriber(modid="temple_of_the_axolotl",value=Dist.CLIENT)
public final class CharonMountedInput {
 @SubscribeEvent public static void movement(net.neoforged.neoforge.client.event.MovementInputUpdateEvent e){if(e.getEntity() instanceof net.minecraft.client.player.LocalPlayer p&&p.getVehicle() instanceof CharonFerryEntity)e.getInput().shiftKeyDown=false;}
 @SubscribeEvent public static void use(InputEvent.InteractionKeyMappingTriggered e){var mc=Minecraft.getInstance();if(!e.isUseItem()||mc.player==null||mc.screen!=null||!(mc.player.getVehicle() instanceof CharonFerryEntity ferry))return;if(mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult hit&&hit.getEntity() instanceof CharonEntity)return;var eye=mc.player.getEyePosition();var end=eye.add(mc.player.getLookAngle().scale(6));for(var rider:ferry.getPassengers())if(rider instanceof CharonEntity&&(rider.getBoundingBox().inflate(.25).clip(eye,end).isPresent())){e.setCanceled(true);e.setSwingHand(false);PacketDistributor.sendToServer(new CharonRoutePayload.Reopen());return;}}
}
