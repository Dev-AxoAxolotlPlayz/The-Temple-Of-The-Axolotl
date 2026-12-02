package com.devaxo.templeoftheaxolotl.grave;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
public record GraveLocatorPayload(String dimension,List<BlockPos> locations) implements CustomPacketPayload {
 public static final Type<GraveLocatorPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","grave_locator"));
 public static final StreamCodec<RegistryFriendlyByteBuf,GraveLocatorPayload> CODEC=StreamCodec.of((b,p)->{b.writeUtf(p.dimension);b.writeVarInt(p.locations.size());for(var pos:p.locations)b.writeBlockPos(pos);},b->{String dim=b.readUtf();int n=b.readVarInt();if(n<0||n>128)throw new IllegalArgumentException("Invalid grave locator count");var list=new ArrayList<BlockPos>();for(int i=0;i<n;i++)list.add(b.readBlockPos());return new GraveLocatorPayload(dim,List.copyOf(list));});
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void register(RegisterPayloadHandlersEvent e){e.registrar("1").playToClient(TYPE,CODEC,(p,c)->c.enqueueWork(()->com.devaxo.templeoftheaxolotl.client.GraveBeamRenderer.receive(p)));}
}
