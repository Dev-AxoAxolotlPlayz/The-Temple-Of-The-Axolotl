package com.devaxo.templeoftheaxolotl.network;
import com.devaxo.templeoftheaxolotl.promise.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public record PromiseEntityFilterPayload(String id,boolean include) implements CustomPacketPayload {
 public static final Type<PromiseEntityFilterPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","promise_entity_filter"));
 public static final StreamCodec<RegistryFriendlyByteBuf,PromiseEntityFilterPayload> CODEC=StreamCodec.of((b,v)->{b.writeUtf(v.id,256);b.writeBoolean(v.include);},b->new PromiseEntityFilterPayload(b.readUtf(256),b.readBoolean()));
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 @SubscribeEvent public static void register(RegisterPayloadHandlersEvent e){e.registrar("1").playToServer(TYPE,CODEC,(v,c)->c.enqueueWork(()->{if(!(c.player() instanceof ServerPlayer p)||!PromiseState.installed(p)||PromiseRecall.active(p))return;var s=PromiseState.settings(p);if(s.getInt("combat")!=4)return;var key=ResourceLocation.tryParse(v.id);if(key==null||!BuiltInRegistries.ENTITY_TYPE.containsKey(key))return;var list=s.getList("entityFilter",Tag.TAG_STRING);for(int i=list.size()-1;i>=0;i--)if(list.getString(i).equals(key.toString()))list.remove(i);if(v.include)list.add(StringTag.valueOf(key.toString()));s.put("entityFilter",list);PromiseState.set(p,s);PromiseDashboardPayload.send(p,false);}));}
}
