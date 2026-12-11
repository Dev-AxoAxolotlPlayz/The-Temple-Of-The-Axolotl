package com.devaxo.templeoftheaxolotl.grave;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
public record DeathTransitionPayload(long nonce,boolean retry) implements CustomPacketPayload {
 public static final Type<DeathTransitionPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","death_transition"));
 public static final StreamCodec<RegistryFriendlyByteBuf,DeathTransitionPayload> CODEC=StreamCodec.of((b,p)->{b.writeLong(p.nonce);b.writeBoolean(p.retry);},b->new DeathTransitionPayload(b.readLong(),b.readBoolean()));
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static final String PENDING="tota_death_transition";
 public static void send(ServerPlayer p,boolean retry){p.getPersistentData().putBoolean("tota_transition_retry",retry);long n=p.getRandom().nextLong();if(n==0)n=1;p.getPersistentData().putLong(PENDING,n);p.getPersistentData().putLong("tota_transition_started",p.server.overworld().getGameTime());PacketDistributor.sendToPlayer(p,new DeathTransitionPayload(n,p.getPersistentData().getBoolean("tota_transition_retry")));}
 public static void resume(ServerPlayer p){long n=p.getPersistentData().getLong(PENDING);if(n==0)return;if(p.server.overworld().getGameTime()-p.getPersistentData().getLong("tota_transition_started")>=1200){p.getPersistentData().remove(PENDING);return;}PacketDistributor.sendToPlayer(p,new DeathTransitionPayload(n,p.getPersistentData().getBoolean("tota_transition_retry")));}
 public static void register(RegisterPayloadHandlersEvent e){var r=e.registrar("1");r.playToClient(TYPE,CODEC,(p,c)->c.enqueueWork(()->com.devaxo.templeoftheaxolotl.client.LimboAtmosphere.begin(p.nonce,p.retry)));r.playToServer(Ack.TYPE,Ack.CODEC,(p,c)->c.enqueueWork(()->{if(c.player() instanceof ServerPlayer s&&LimboRecovery.active(s)&&LimboRecovery.isLimbo(s.level())&&s.getPersistentData().getLong(PENDING)==p.nonce)s.getPersistentData().remove(PENDING);}));}
 public record Ack(long nonce) implements CustomPacketPayload{public static final Type<Ack> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","death_transition_ack"));public static final StreamCodec<RegistryFriendlyByteBuf,Ack> CODEC=StreamCodec.of((b,p)->b.writeLong(p.nonce),b->new Ack(b.readLong()));public Type<? extends CustomPacketPayload> type(){return TYPE;}}
}
