package com.devaxo.templeoftheaxolotl.network;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
public record ArmorDisplayRotationPayload(int degrees) implements CustomPacketPayload{
 public static final Type<ArmorDisplayRotationPayload> TYPE=new Type<>(ResourceLocation.parse("temple_of_the_axolotl:armor_display_rotation"));
 public static final StreamCodec<RegistryFriendlyByteBuf,ArmorDisplayRotationPayload> CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,ArmorDisplayRotationPayload::degrees,ArmorDisplayRotationPayload::new);
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void register(RegisterPayloadHandlersEvent e){e.registrar("1").playToServer(TYPE,CODEC,(v,c)->c.enqueueWork(()->{if(c.player() instanceof net.minecraft.server.level.ServerPlayer p&&p.containerMenu instanceof com.devaxo.templeoftheaxolotl.palace.CelestialArmorDisplayMenu m&&v.degrees()>=-90&&v.degrees()<=90)m.clickMenuButton(p,190+v.degrees());}));}
}
