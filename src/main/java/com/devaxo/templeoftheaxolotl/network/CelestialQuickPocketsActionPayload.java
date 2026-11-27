package com.devaxo.templeoftheaxolotl.network;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.compass.CelestialQuickPockets;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The client sends only an operation and pocket number, never item stacks. */
public record CelestialQuickPocketsActionPayload(int action, int slot) implements CustomPacketPayload {
    public static final Type<CelestialQuickPocketsActionPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "celestial_pockets_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CelestialQuickPocketsActionPayload> CODEC = StreamCodec.of(
            (buf, value) -> { buf.writeVarInt(value.action()); buf.writeVarInt(value.slot()); },
            buf -> new CelestialQuickPocketsActionPayload(buf.readVarInt(), buf.readVarInt()));
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, CODEC, (packet, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                if (packet.action() == -1) CelestialQuickPockets.sync(player);
                else CelestialQuickPockets.handle(player, packet.action(), packet.slot());
            }
        }));
    }
}
