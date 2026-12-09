package com.devaxo.templeoftheaxolotl.client;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids;
@EventBusSubscriber(modid="temple_of_the_axolotl",value=Dist.CLIENT)
public final class UnderworldWaterAmbience {
 @SubscribeEvent public static void tick(ClientTickEvent.Post e){var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null||mc.isPaused()||mc.level.getGameTime()%2!=0)return;var l=mc.level;var p=mc.player;var r=l.random;for(int i=0;i<36;i++){int dx=r.nextInt(41)-20,dz=r.nextInt(41)-20;int x=p.blockPosition().getX()+dx,z=p.blockPosition().getZ()+dz;int y=p.blockPosition().getY()+r.nextInt(13)-6;var q=new BlockPos(x,y,z);if(!l.hasChunk(x>>4,z>>4))continue;var f=l.getFluidState(q);boolean styx=f.is(Pre07Fluids.STYX.get())||f.is(Pre07Fluids.STYX_FLOWING.get());if(!styx||!l.getFluidState(q.above()).isEmpty()||!l.getBlockState(q.above()).isAir())continue;double h=y+f.getHeight(l,q)+.01;double px=x+r.nextDouble(),pz=z+r.nextDouble();l.addParticle(new DustParticleOptions(new org.joml.Vector3f(.4f,.42f,.55f),.42f),px,h,pz,0,0,.03);}}
}
