package com.devaxo.templeoftheaxolotl.network;
import com.devaxo.templeoftheaxolotl.promise.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public record PromiseSettingPayload(int field,int value) implements CustomPacketPayload {
 public static final Type<PromiseSettingPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","promise_setting"));
 public static final StreamCodec<RegistryFriendlyByteBuf,PromiseSettingPayload> CODEC=StreamCodec.of((b,v)->{b.writeVarInt(v.field);b.writeVarInt(v.value);},b->new PromiseSettingPayload(b.readVarInt(),b.readVarInt()));
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 @SubscribeEvent public static void register(RegisterPayloadHandlersEvent e){e.registrar("1").playToServer(TYPE,CODEC,(v,c)->c.enqueueWork(()->{if(!(c.player() instanceof ServerPlayer p)||!PromiseState.installed(p))return;var s=PromiseState.settings(p).copy();int i=v.field(),a=v.value();String[] keys={"mobility","mining","combat","left","right","above","below","depth","suspend","veinMining","miningMode","limitbreaker","whitelist"};if(i<0||i>=keys.length||PromiseRecall.active(p))return;String k=keys[i];switch(i){case 0,8->{if(a<0||a>1)return;s.putBoolean(k,a==1);}case 1->{if(a<0||a>1)return;PromiseState.miningMode(s,a==0?0:s.getBoolean("veinMining")?3:1);}case 2->{if(a<0||a>4)return;s.putInt(k,a);}case 9->{if(a<0||a>1)return;PromiseState.miningMode(s,a==1?3:1);}case 10->{if(a<0||a>3)return;PromiseState.miningMode(s,a);}case 11->{if(a<0||a>1||PromiseUpgrade.overdrive(p)!=4||s.getInt("miningMode")!=3)return;s.putBoolean(k,a==1);}case 12->{if(a<0||a>1||s.getInt("combat")!=4)return;s.putBoolean(k,a==1);}default->{if(a<(i==7?1:0)||a>PromiseState.budget(p))return;int old=s.getInt(k);boolean wasValid=PromiseState.shapeValid(p,s);s.putInt(k,a);if(!PromiseState.shapeValid(p,s)&&(wasValid||a>=old)){PromiseDashboardPayload.send(p,false);return;}}}PromiseState.set(p,s);PromiseDashboardPayload.send(p,false);}));}
}
