package com.devaxo.templeoftheaxolotl.underworld;
import java.util.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.world.entity.LivingEntity;
import com.devaxo.templeoftheaxolotl.grave.LimboRecovery;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public record SpectralVisualPayload(Map<Integer,UUID> ids) implements CustomPacketPayload {
 public static final UUID NONE=new UUID(0,0);
 public static final Type<SpectralVisualPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","spectral_visual"));
 public static final StreamCodec<RegistryFriendlyByteBuf,SpectralVisualPayload> CODEC=StreamCodec.of((b,p)->{b.writeVarInt(p.ids.size());for(var e:p.ids.entrySet()){b.writeVarInt(e.getKey());b.writeUUID(e.getValue());}},b->{int n=b.readVarInt();if(n<0||n>512)throw new IllegalArgumentException("spectral visual count");Map<Integer,UUID> out=new HashMap<>();for(int i=0;i<n;i++)out.put(b.readVarInt(),b.readUUID());return new SpectralVisualPayload(out);});
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void register(RegisterPayloadHandlersEvent e){e.registrar("1").playToClient(TYPE,CODEC,(p,c)->c.enqueueWork(()->com.devaxo.templeoftheaxolotl.client.SpectralVisuals.receive(p)));}
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||p.tickCount%20!=0)return;Map<Integer,UUID> out=new HashMap<>();for(var m:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(80),m->UnderworldSpectres.ghost(m)||DamnedMerchant.merchant(m)||m.getPersistentData().getBoolean("tota_forgotten_ghost"))){if(out.size()>=512)break;var n=m.getPersistentData();if(n.hasUUID(UnderworldSpectres.SANCTUARY)&&!n.getBoolean("tota_elysium_fallen"))continue;out.put(m.getId(),n.hasUUID(UnderworldSpectres.FRAGMENT)?n.getUUID("tota_soul_owner"):NONE);}PacketDistributor.sendToPlayer(p,new SpectralVisualPayload(out));}
}
