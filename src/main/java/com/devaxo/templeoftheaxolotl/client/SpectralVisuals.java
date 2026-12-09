package com.devaxo.templeoftheaxolotl.client;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import com.devaxo.templeoftheaxolotl.underworld.SpectralVisualPayload;
@EventBusSubscriber(modid="temple_of_the_axolotl",value=Dist.CLIENT)
public final class SpectralVisuals {
 private static Map<Integer,UUID> ids=Map.of();
 public static void receive(SpectralVisualPayload p){ids=Map.copyOf(p.ids());}
 public static boolean ghost(LivingEntity e){return ids.containsKey(e.getId());}
 public static ResourceLocation texture(LivingEntity e,ResourceLocation fallback){var owner=ids.get(e.getId());var mc=Minecraft.getInstance();if(owner==null||owner.equals(SpectralVisualPayload.NONE)||mc.getConnection()==null)return fallback;var info=mc.getConnection().getPlayerInfo(owner);return info==null?fallback:info.getSkin().texture();}
 @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){ids=Map.of();}
}
