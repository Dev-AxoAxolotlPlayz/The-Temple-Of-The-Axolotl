package com.devaxo.templeoftheaxolotl.network;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public record ThermalHudPayload(int state) implements CustomPacketPayload{
 public static final Type<ThermalHudPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","thermal_hud"));
 public static final StreamCodec<RegistryFriendlyByteBuf,ThermalHudPayload> CODEC=StreamCodec.of((b,v)->b.writeVarInt(v.state),b->new ThermalHudPayload(b.readVarInt()));
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 @SubscribeEvent public static void register(RegisterPayloadHandlersEvent e){e.registrar("1").playToClient(TYPE,CODEC,(v,c)->c.enqueueWork(()->com.devaxo.templeoftheaxolotl.client.CelestialVitalsHud.thermal=v.state));}
}
