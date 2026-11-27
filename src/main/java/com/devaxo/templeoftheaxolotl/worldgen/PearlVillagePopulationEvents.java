package com.devaxo.templeoftheaxolotl.worldgen;

import com.devaxo.templeoftheaxolotl.abyss.AbyssMerfolkVillages;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import java.util.HashSet;
import java.util.Set;

/** One-time POI/loot/resident population when registered village pieces become loaded. */
public final class PearlVillagePopulationEvents {
    private long last;
    @SubscribeEvent public void tick(ServerTickEvent.Post event) {
        ServerLevel level=event.getServer().getLevel(com.devaxo.templeoftheaxolotl.abyss.AbyssTrialEvents.ABYSS);
        if(level==null || level.getGameTime()-last<40)return;
        last=level.getGameTime();
        Set<Long> visited=new HashSet<>();
        for(var player:level.players()){
            ChunkPos home=new ChunkPos(player.blockPosition());
            for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++){
                int x=home.x+dx,z=home.z+dz;
                if(!level.hasChunk(x,z))continue;
                ChunkPos cp=new ChunkPos(x,z);
                if(visited.add(cp.toLong())) AbyssMerfolkVillages.populate(level,cp);
            }
        }
    }
}
