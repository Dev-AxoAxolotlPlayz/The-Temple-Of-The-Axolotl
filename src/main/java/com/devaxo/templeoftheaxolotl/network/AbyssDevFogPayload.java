package com.devaxo.templeoftheaxolotl.network;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public record AbyssDevFogPayload(boolean disabled) implements CustomPacketPayload {
    public static final Type<AbyssDevFogPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","abyss_dev_fog"));
    public static final StreamCodec<RegistryFriendlyByteBuf,AbyssDevFogPayload> CODEC=StreamCodec.of((b,v)->b.writeBoolean(v.disabled()),b->new AbyssDevFogPayload(b.readBoolean()));
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    @SubscribeEvent public static void register(RegisterPayloadHandlersEvent e){e.registrar("1").playToClient(TYPE,CODEC,(v,c)->c.enqueueWork(()->com.devaxo.templeoftheaxolotl.client.CelestialUnderwaterFog.setDevDisabled(v.disabled())));}
}
