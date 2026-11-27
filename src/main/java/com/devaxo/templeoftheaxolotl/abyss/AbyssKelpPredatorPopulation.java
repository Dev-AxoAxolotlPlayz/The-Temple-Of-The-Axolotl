package com.devaxo.templeoftheaxolotl.abyss;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.entity.AbyssBestiaryEntity;
import com.devaxo.templeoftheaxolotl.entity.AbyssBestiarySpecies;
import com.devaxo.templeoftheaxolotl.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import java.util.*;

/** One guaranteed Sawtooth Eel spawn attempt for each complete trio of valid
 * Kelp Seas chunks. Each 3x3 chunk macrocell is evaluated in deterministic
 * order; completed trios persist in SavedData, so a killed eel is never
 * instantly replaced merely because its chunks were reloaded.
 */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID)
public final class AbyssKelpPredatorPopulation {
    private AbyssKelpPredatorPopulation() {}
    public static final class Ledger extends SavedData {
        private final Set<String> spawned = new HashSet<>();
        static Ledger get(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(Ledger::new, Ledger::load), "tota_sawtooth_kelp_trios_v1");
        }
        private static Ledger load(CompoundTag tag, HolderLookup.Provider provider) {
            Ledger data = new Ledger();
            ListTag list = tag.getList("Spawned", Tag.TAG_STRING);
            for(int i=0;i<list.size();i++)data.spawned.add(list.getString(i));
            return data;
        }
        @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
            ListTag list = new ListTag();
            spawned.stream().sorted().forEach(s->list.add(StringTag.valueOf(s)));
            tag.put("Spawned",list);
            return tag;
        }
        boolean mark(String key) { if(!spawned.add(key))return false;setDirty();return true; }
    }
    private record Site(int cx,int cz,boolean upper) {}
    private static boolean kelp(int cx,int cz,boolean upper) {
        int x=cx*16+8,z=cz*16+8;
        return (upper ? AbyssTerrainEvents.upperBiomeIndex(x,z)
                      : AbyssTerrainEvents.biomeIndex(x,z))==5;
    }
    private static boolean spawn(ServerLevel level, Site site) {
        if(!level.getChunkSource().hasChunk(site.cx,site.cz))return false;
        int x=site.cx*16+8,z=site.cz*16+8;
        int base=site.upper ? AbyssTerrainEvents.upperSeafloorTop(x,z)
                            : AbyssTerrainEvents.floor(x,z);
        int y=site.upper ? Math.min(125,base+3) : Math.min(95,base+9);
        // Don't fabricate eels in solid rock or inside the thermocline.
        for(int dy=0;dy<=5;dy++) {
            BlockPos pos=new BlockPos(x,y+dy,z);
            if(!AbyssBestiaryPopulation.validSpawn(level,pos,AbyssBestiarySpecies.SAWTOOTH_EEL))continue;
            var eel=ModEntities.SAWTOOTH_EEL.get().create(level);
            if(eel==null)return false;
            eel.moveTo(x+.5,pos.getY()+.5,z+.5,level.random.nextFloat()*360,0);
            if(!level.noCollision(eel)){eel.discard();return false;}
            EventHooks.finalizeMobSpawn(eel,level,level.getCurrentDifficultyAt(pos),MobSpawnType.NATURAL,null);
            // Dedicated spawn guarantee: ordinary wildlife follows its own replenishment logic.
            return level.addFreshEntity(eel);
        }
        return false;
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        var level=event.getServer().getLevel(AbyssTrialEvents.ABYSS);
        if(level==null||level.players().isEmpty()||level.getGameTime()%200!=0)return;
        var ledger=Ledger.get(level);
        var visited=new HashSet<String>();
        int attempts=0;
        for(var player:level.players()) {
            if(!player.isAlive()||player.isSpectator())continue;
            int pcx=player.blockPosition().getX()>>4,pcz=player.blockPosition().getZ()>>4;
            for(int rx=Math.floorDiv(pcx-4,3);rx<=Math.floorDiv(pcx+4,3);rx++)
                for(int rz=Math.floorDiv(pcz-4,3);rz<=Math.floorDiv(pcz+4,3);rz++) {
                    for(boolean upper:new boolean[]{false,true}) {
                        String prefix=(upper?"u":"d")+rx+":"+rz+":";
                        if(!visited.add(prefix))continue;
                        var sites=new ArrayList<Site>();
                        for(int dz=0;dz<3;dz++)for(int dx=0;dx<3;dx++) {
                            int cx=rx*3+dx,cz=rz*3+dz;
                            if(kelp(cx,cz,upper))sites.add(new Site(cx,cz,upper));
                        }
                        for(int t=0;t<sites.size()/3;t++) {
                            String key=prefix+t;
                            if(ledger.spawned.contains(key))continue;
                            List<Site> trio=sites.subList(t*3,t*3+3);
                            if(trio.stream().anyMatch(s->!level.getChunkSource().hasChunk(s.cx,s.cz)))continue;
                            // Exactly one eel for each valid trio, not a 1/3 random chance.
                            boolean ok=false;
                            for(Site site:trio)if(spawn(level,site)){ok=true;break;}
                            if(ok){ledger.mark(key);attempts++;}
                            if(attempts>=3)return;
                        }
                    }
                }
        }
    }
}
