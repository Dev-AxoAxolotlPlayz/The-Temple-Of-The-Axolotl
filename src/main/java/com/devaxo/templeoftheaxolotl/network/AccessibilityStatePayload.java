package com.devaxo.templeoftheaxolotl.network;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
public record AccessibilityStatePayload(boolean physical,boolean operator) implements CustomPacketPayload {
 public static final Type<AccessibilityStatePayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","accessibility_state"));
 public static final StreamCodec<RegistryFriendlyByteBuf,AccessibilityStatePayload> CODEC=StreamCodec.of((b,v)->{b.writeBoolean(v.physical);b.writeBoolean(v.operator);},b->new AccessibilityStatePayload(b.readBoolean(),b.readBoolean()));
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void register(RegisterPayloadHandlersEvent e){e.registrar("1").playToClient(TYPE,CODEC,(v,c)->c.enqueueWork(()->com.devaxo.templeoftheaxolotl.client.guide.GuideControlsComponent.receive(v)));}
}
