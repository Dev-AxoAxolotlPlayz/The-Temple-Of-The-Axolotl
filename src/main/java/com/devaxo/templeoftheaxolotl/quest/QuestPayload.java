package com.devaxo.templeoftheaxolotl.quest;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import java.util.*;
public record QuestPayload(List<Integer> completed,Set<String> auditDone,boolean open,int completedId) implements CustomPacketPayload {
 public static final Type<QuestPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","quest_state"));
 public static final StreamCodec<RegistryFriendlyByteBuf,QuestPayload> CODEC=StreamCodec.of((b,p)->{b.writeVarInt(p.completed.size());for(int id:p.completed)b.writeVarInt(id);b.writeVarInt(p.auditDone.size());for(String key:p.auditDone)b.writeUtf(key,256);b.writeBoolean(p.open);b.writeVarInt(p.completedId);},b->{int n=b.readVarInt();if(n<0||n>100000)throw new IllegalArgumentException("Quest count");var ids=new ArrayList<Integer>();for(int i=0;i<n;i++)ids.add(b.readVarInt());int a=b.readVarInt();if(a<0||a>100000)throw new IllegalArgumentException("Audit count");var audit=new HashSet<String>();for(int i=0;i<a;i++)audit.add(b.readUtf(256));return new QuestPayload(ids,audit,b.readBoolean(),b.readVarInt());});
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void register(RegisterPayloadHandlersEvent e){e.registrar("1").playToClient(TYPE,CODEC,(p,c)->c.enqueueWork(()->com.devaxo.templeoftheaxolotl.client.QuestScreen.receive(p)));}
}
