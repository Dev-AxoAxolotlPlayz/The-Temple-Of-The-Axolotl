package com.devaxo.templeoftheaxolotl.underworld;
import java.util.UUID;import net.minecraft.nbt.CompoundTag;import net.minecraft.network.RegistryFriendlyByteBuf;import net.minecraft.network.codec.StreamCodec;import net.minecraft.network.protocol.common.custom.CustomPacketPayload;import net.minecraft.resources.ResourceLocation;import net.minecraft.server.level.ServerPlayer;import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
public final class DamnedCoinPayload {
 public record Open(long nonce,CompoundTag roster) implements CustomPacketPayload {
  public static final Type<Open> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","damned_coin_open"));
  public static final StreamCodec<RegistryFriendlyByteBuf,Open> CODEC=StreamCodec.of((b,p)->{b.writeLong(p.nonce);b.writeNbt(p.roster);},b->new Open(b.readLong(),b.readNbt()));
  public Type<? extends CustomPacketPayload> type(){return TYPE;}
 }
 public record Choose(long nonce,UUID id) implements CustomPacketPayload {
  public static final Type<Choose> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","damned_coin_choose"));
  public static final StreamCodec<RegistryFriendlyByteBuf,Choose> CODEC=StreamCodec.of((b,p)->{b.writeLong(p.nonce);b.writeUUID(p.id);},b->new Choose(b.readLong(),b.readUUID()));
  public Type<? extends CustomPacketPayload> type(){return TYPE;}
 }
 public static void register(RegisterPayloadHandlersEvent e){var r=e.registrar("1");r.playToClient(Open.TYPE,Open.CODEC,(p,c)->c.enqueueWork(()->com.devaxo.templeoftheaxolotl.client.DamnedCoinScreen.open(p)));r.playToServer(Choose.TYPE,Choose.CODEC,(p,c)->c.enqueueWork(()->{if(c.player() instanceof ServerPlayer s)DamnedGoldCoin.choose(s,p.nonce,p.id);}));}
}
