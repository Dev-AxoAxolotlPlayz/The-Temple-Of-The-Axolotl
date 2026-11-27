package com.devaxo.templeoftheaxolotl.network;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Per-player server snapshot of the nine pocket inventories and their reserved icons. */
public record CelestialQuickPocketsStatePayload(CompoundTag state) implements CustomPacketPayload {
    public static final Type<CelestialQuickPocketsStatePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "celestial_pockets_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CelestialQuickPocketsStatePayload> CODEC = StreamCodec.of(
            (buf, value) -> buf.writeNbt(value.state()),
            buf -> new CelestialQuickPocketsStatePayload(buf.readNbt()));
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (packet, context) -> context.enqueueWork(() ->
                com.devaxo.templeoftheaxolotl.client.CelestialRadialWheel.receivePockets(packet.state())));
    }
}
