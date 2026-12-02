package com.devaxo.templeoftheaxolotl.client;

import com.devaxo.templeoftheaxolotl.cosmic.CosmicFloraBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Nearby-only glints; no persistent block entities, animated atlas frames, or per-leaf tick. */
public final class CosmicLeafSparkles {
    private int ticks;
    @SubscribeEvent public void tick(ClientTickEvent.Post event) {
        Minecraft mc=Minecraft.getInstance();
        if(mc.isPaused()||mc.level==null||mc.player==null||++ticks%12!=0)return;
        var r=mc.level.random;
        BlockPos center=mc.player.blockPosition();
        for(int i=0;i<18;i++) {
            BlockPos at=center.offset(r.nextInt(49)-24,r.nextInt(25)-10,r.nextInt(49)-24);
            if(!mc.level.getChunkSource().hasChunk(at.getX() >> 4, at.getZ() >> 4))continue;
            var state=mc.level.getBlockState(at);
            if(!state.is(CosmicFloraBlocks.get("star_speckled_blossom_leaves").get()))continue;
            if(r.nextInt(3)!=0)continue;
            mc.level.addParticle(ParticleTypes.END_ROD,at.getX()+r.nextFloat(),at.getY()+r.nextFloat(),
                    at.getZ()+r.nextFloat(),0,.003,0);
        }
    }
}
