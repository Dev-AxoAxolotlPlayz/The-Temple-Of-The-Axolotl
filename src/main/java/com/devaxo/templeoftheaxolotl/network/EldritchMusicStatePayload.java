package com.devaxo.templeoftheaxolotl.network;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Server-authoritative Eldritch victory status for client-local AMBIENT music. */
public record EldritchMusicStatePayload(boolean silenced) implements CustomPacketPayload {
    public static final Type<EldritchMusicStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "eldritch_music_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EldritchMusicStatePayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, EldritchMusicStatePayload::silenced,
                    EldritchMusicStatePayload::new);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, STREAM_CODEC, (packet, context) ->
                context.enqueueWork(() ->
                        com.devaxo.templeoftheaxolotl.client.DimensionMusicController
                                .receiveEldritchState(packet.silenced())));
    }
}
