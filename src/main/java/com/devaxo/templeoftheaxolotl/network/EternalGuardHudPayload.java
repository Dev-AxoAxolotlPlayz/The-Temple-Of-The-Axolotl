package com.devaxo.templeoftheaxolotl.network;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
/** Server-authored remaining cooldown, not a second ability timer. */
@EventBusSubscriber(modid="temple_of_the_axolotl")
public record EternalGuardHudPayload(int remainingTicks) implements CustomPacketPayload {
    public static final Type<EternalGuardHudPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","eternal_guard_hud"));
    public static final StreamCodec<RegistryFriendlyByteBuf,EternalGuardHudPayload> CODEC =
            StreamCodec.of((b,v)->b.writeVarInt(v.remainingTicks()), b->new EternalGuardHudPayload(b.readVarInt()));
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void send(ServerPlayer player, int ticks) {
        PacketDistributor.sendToPlayer(player,new EternalGuardHudPayload(Math.max(0,ticks)));
    }
    @SubscribeEvent public static void register(RegisterPayloadHandlersEvent e) {
        e.registrar("1").playToClient(TYPE,CODEC,
                (v,c)->c.enqueueWork(()->com.devaxo.templeoftheaxolotl.client.EternalGuardHudState.receive(v.remainingTicks())));
    }
}
