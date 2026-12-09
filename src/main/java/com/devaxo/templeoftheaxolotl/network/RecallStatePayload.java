package com.devaxo.templeoftheaxolotl.network;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public record RecallStatePayload(boolean eligible,boolean ready,int cooldown,int elapsed) implements CustomPacketPayload{
 public static final Type<RecallStatePayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","recall_state"));
 public static final StreamCodec<RegistryFriendlyByteBuf,RecallStatePayload> CODEC=StreamCodec.of((b,v)->{b.writeBoolean(v.eligible);b.writeBoolean(v.ready);b.writeVarInt(v.cooldown);b.writeVarInt(v.elapsed);},b->new RecallStatePayload(b.readBoolean(),b.readBoolean(),b.readVarInt(),b.readVarInt()));
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 @SubscribeEvent public static void register(RegisterPayloadHandlersEvent e){e.registrar("1").playToClient(TYPE,CODEC,(v,c)->c.enqueueWork(()->com.devaxo.templeoftheaxolotl.client.RecallClient.receive(v)));}
}
