package com.devaxo.templeoftheaxolotl.network;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import com.devaxo.templeoftheaxolotl.compass.AxoliteCompassNavigation;
public final class AxoliteCompassPayload {
 public record Request(int source,boolean open,boolean biome,String key) implements CustomPacketPayload {
  public static final Type<Request> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","axolite_compass_request"));
  public static final StreamCodec<RegistryFriendlyByteBuf,Request> CODEC=StreamCodec.of((b,v)->{b.writeInt(v.source());b.writeBoolean(v.open());b.writeBoolean(v.biome());b.writeUtf(v.key(),256);},b->new Request(b.readInt(),b.readBoolean(),b.readBoolean(),b.readUtf(256)));
  public Type<? extends CustomPacketPayload> type(){return TYPE;}
 }
 public record Open(CompoundTag data) implements CustomPacketPayload {
  public static final Type<Open> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","axolite_compass_open"));
  public static final StreamCodec<RegistryFriendlyByteBuf,Open> CODEC=StreamCodec.of((b,v)->b.writeNbt(v.data()),b->new Open(b.readNbt()));
  public Type<? extends CustomPacketPayload> type(){return TYPE;}
 }
 public static void register(RegisterPayloadHandlersEvent e){var r=e.registrar("1");r.playToServer(Request.TYPE,Request.CODEC,(v,c)->c.enqueueWork(()->{if(c.player() instanceof ServerPlayer p){if(v.open())AxoliteCompassNavigation.open(p,v.source());else AxoliteCompassNavigation.locate(p,v.source(),v.biome(),v.key());}}));r.playToClient(Open.TYPE,Open.CODEC,(v,c)->c.enqueueWork(()->com.devaxo.templeoftheaxolotl.client.AxoliteCompassScreen.open(v.data())));}
}
