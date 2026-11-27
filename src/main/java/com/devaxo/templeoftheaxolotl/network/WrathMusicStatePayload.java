package com.devaxo.templeoftheaxolotl.network;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Server-to-client active Wrath battle flag (Fallen, Origin, or hostile Second Fall). */
public record WrathMusicStatePayload(boolean active) implements CustomPacketPayload {
    public static final Type<WrathMusicStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "wrath_music_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, WrathMusicStatePayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, WrathMusicStatePayload::active, WrathMusicStatePayload::new);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, STREAM_CODEC, (packet, context) ->
                context.enqueueWork(() ->
                    com.devaxo.templeoftheaxolotl.client.DimensionMusicController.receiveWrathState(packet.active())));
    }
}
