package com.devaxo.templeoftheaxolotl.underworld;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
public final class CharonRoutePayload {
 public record Open(int current,int mask) implements CustomPacketPayload {
  public static final Type<Open> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","charon_route_open"));
  public static final StreamCodec<RegistryFriendlyByteBuf,Open> CODEC=StreamCodec.of((b,p)->{b.writeVarInt(p.current);b.writeVarInt(p.mask);},b->new Open(b.readVarInt(),b.readVarInt()));
  public Type<? extends CustomPacketPayload> type(){return TYPE;}
 }
 public record Choose(int stop) implements CustomPacketPayload {
  public static final Type<Choose> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","charon_route_choose"));
  public static final StreamCodec<RegistryFriendlyByteBuf,Choose> CODEC=StreamCodec.of((b,p)->b.writeVarInt(p.stop),b->new Choose(b.readVarInt()));
  public Type<? extends CustomPacketPayload> type(){return TYPE;}
 }
 public record Reopen() implements CustomPacketPayload {
  public static final Type<Reopen> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","charon_route_reopen"));
  public static final StreamCodec<RegistryFriendlyByteBuf,Reopen> CODEC=StreamCodec.of((b,p)->{},b->new Reopen());
  public Type<? extends CustomPacketPayload> type(){return TYPE;}
 }
 public static void register(RegisterPayloadHandlersEvent e){var r=e.registrar("1");r.playToServer(Reopen.TYPE,Reopen.CODEC,(p,c)->c.enqueueWork(()->{if(c.player() instanceof ServerPlayer s&&UnderworldJourney.riding(s))UnderworldJourney.reopen(s);}));r.playToClient(Open.TYPE,Open.CODEC,(p,c)->c.enqueueWork(()->com.devaxo.templeoftheaxolotl.client.CharonRouteScreen.open(p)));r.playToServer(Choose.TYPE,Choose.CODEC,(p,c)->c.enqueueWork(()->{if(c.player() instanceof ServerPlayer s)UnderworldJourney.choose(s,p.stop());}));}
}
