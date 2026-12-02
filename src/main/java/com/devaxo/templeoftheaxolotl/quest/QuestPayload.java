package com.devaxo.templeoftheaxolotl.quest;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.server.level.ServerPlayer;
public record QuestPayload(long bits,boolean open) implements CustomPacketPayload {
 public static final Type<QuestPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","quest_state"));
 public static final StreamCodec<RegistryFriendlyByteBuf,QuestPayload> CODEC=StreamCodec.of((b,p)->{b.writeLong(p.bits);b.writeBoolean(p.open);},b->new QuestPayload(b.readLong(),b.readBoolean()));
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void register(RegisterPayloadHandlersEvent e){e.registrar("1").playToClient(TYPE,CODEC,(p,c)->c.enqueueWork(()->com.devaxo.templeoftheaxolotl.client.QuestScreen.receive(p)));}
}
