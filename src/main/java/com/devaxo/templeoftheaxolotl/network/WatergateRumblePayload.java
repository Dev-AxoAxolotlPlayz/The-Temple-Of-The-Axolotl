package com.devaxo.templeoftheaxolotl.network;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record WatergateRumblePayload(int ticks) implements CustomPacketPayload {
    public static final Type<WatergateRumblePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "watergate_rumble"));
    public static final StreamCodec<RegistryFriendlyByteBuf, WatergateRumblePayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, WatergateRumblePayload::ticks, WatergateRumblePayload::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void register(RegisterPayloadHandlersEvent event){
        event.registrar("1").playToClient(TYPE, CODEC, (packet,ctx)->ctx.enqueueWork(()->
            com.devaxo.templeoftheaxolotl.client.WatergateRumbleClient.start(packet.ticks())));
    }
}
