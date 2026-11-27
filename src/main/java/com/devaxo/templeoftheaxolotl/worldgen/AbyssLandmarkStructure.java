package com.devaxo.templeoftheaxolotl.worldgen;
import com.devaxo.templeoftheaxolotl.abyss.AbyssTerrainEvents;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import java.util.Optional;
/** Registered, compass-discoverable landmarks with real blocks and loot pieces. */
public final class AbyssLandmarkStructure extends Structure {
    public static final MapCodec<AbyssLandmarkStructure> GALLEON_CODEC=simpleCodec(s->new AbyssLandmarkStructure(s,0));
    public static final MapCodec<AbyssLandmarkStructure> SUBMARINE_CODEC=simpleCodec(s->new AbyssLandmarkStructure(s,1));
    public static final MapCodec<AbyssLandmarkStructure> TREEDOME_CODEC=simpleCodec(s->new AbyssLandmarkStructure(s,2));
    private final int kind;
    public AbyssLandmarkStructure(StructureSettings settings,int kind){super(settings);this.kind=kind;}
    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext context){
        int x=context.chunkPos().getMinBlockX()+8,z=context.chunkPos().getMinBlockZ()+8;
        int theme=kind==1?AbyssTerrainEvents.biomeIndex(x,z):AbyssTerrainEvents.upperBiomeIndex(x,z);
        // Submarine wrecks may spawn throughout the LOWER Abyss, rather than
        // failing almost every ravine candidate due to narrow Y/biome gates.
        if(kind!=1 && theme!=(kind==0?1:8))return Optional.empty();
        int y=(kind==1?AbyssTerrainEvents.floor(x,z):AbyssTerrainEvents.upperSeafloorTop(x,z))+(kind==2?0:1);
        if(kind==2){
            if(y<113 || y>148)return Optional.empty();
            for(int dx=-12;dx<=12;dx+=4)for(int dz=-12;dz<=12;dz+=4){
                if(dx*dx+dz*dz>136)continue;
                if(AbyssTerrainEvents.upperBiomeIndex(x+dx,z+dz)!=8
                   ||Math.abs(AbyssTerrainEvents.upperSeafloorTop(x+dx,z+dz)-y)>3)return Optional.empty();
            }
        } else if(kind==1) {
            if(y<-61 || y>95)return Optional.empty();
        } else if(y<40 || y>162)return Optional.empty();
        BlockPos center=new BlockPos(x,y,z);
        return Optional.of(new GenerationStub(center,builder->builder.addPiece(new AbyssLandmarkPiece(center,kind))));
    }
    @Override public StructureType<?> type(){return switch(kind){
        case 0->AbyssLandmarkRegistries.GALLEON.get();
        case 1->AbyssLandmarkRegistries.SUBMARINE.get();
        default->AbyssLandmarkRegistries.TREEDOME.get();
    };}
}
