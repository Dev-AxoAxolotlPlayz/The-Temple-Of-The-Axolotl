package com.devaxo.templeoftheaxolotl.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import java.util.Optional;
import java.util.Random;

/** Registered archipelago structures with a central player-facing landmark. */
public final class PearlVillageStructure extends Structure {
    public static final MapCodec<PearlVillageStructure> MEROLOTL_CODEC = simpleCodec(s->new PearlVillageStructure(s,0));
    public static final MapCodec<PearlVillageStructure> ATLANTEAN_CODEC = simpleCodec(s->new PearlVillageStructure(s,1));
    public static final MapCodec<PearlVillageStructure> RUINS_CODEC = simpleCodec(s->new PearlVillageStructure(s,2));
    private final int variant; // 0 Merolotl, 1 Atlantean, 2 Overworld ruins
    public PearlVillageStructure(StructureSettings settings,int variant){super(settings);this.variant=variant;}
    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x=context.chunkPos().getMinBlockX()+8;
        int z=context.chunkPos().getMinBlockZ()+8;
        int y;
        if(variant==2){
            int floor=context.chunkGenerator().getFirstFreeHeight(x,z,Heightmap.Types.OCEAN_FLOOR_WG,
                    context.heightAccessor(),context.randomState());
            if(floor<15 || floor>35) return Optional.empty(); // deep, submerged ocean only
            y=floor+14; // exact Watergate controller Y
        } else {
            long hash=(long)x*341873128712L^(long)z*132897987541L^context.seed();
            y=145+(int)(Math.floorMod(hash>>>9,17));
        }
        BlockPos locator=new BlockPos(x, variant==2 ? y : y+11, z); // Ruins: Watergate. Villages: pearl sphere center.
        return Optional.of(new GenerationStub(locator,builder->{
            Random random=new Random((long)x*132897987541L^(long)z*341873128712L^0xABCD9811L^(variant==2?0L:context.seed()));
            int total=5+random.nextInt(6);
            int[][] slots={{0,0},{2,0},{-2,0},{0,2},{0,-2},{2,2},{-2,2},{2,-2},{-2,-2},{4,0}};
            for(int i=0;i<total;i++){
                int[] v=slots[i];
                int islandY=(variant==2?y-10:y)+(i==0?0:random.nextInt(7)-3);
                BlockPos center=new BlockPos(x+v[0]*16,islandY,z+v[1]*16);
                builder.addPiece(new PearlVillagePiece(center,variant,i==0));
            }
        }));
    }
    @Override public StructureType<?> type(){return switch(variant){
        case 1->PearlVillageStructures.ATLANTEAN.get();
        case 2->PearlVillageStructures.RUINS.get();
        default->PearlVillageStructures.MEROLOTL.get();
    };}
}
