package com.devaxo.templeoftheaxolotl.worldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.chunk.ChunkGenerator;
import com.devaxo.templeoftheaxolotl.abyss.AbyssTerrainEvents;
/** Real discoverable structure piece, not a decorative /locate marker. */
public final class AbyssLandmarkPiece extends StructurePiece {
    private final BlockPos center;
    private final int kind; // 0 galleon, 1 submarine, 2 Sandy-style tree dome
    public AbyssLandmarkPiece(BlockPos center,int kind) {
        super(AbyssLandmarkRegistries.PIECE.get(),0,
          new BoundingBox(center.getX()-(kind==0?26:kind==1?12:13),center.getY()-4,
                  center.getZ()-(kind==0?26:kind==1?12:13),
                  center.getX()+(kind==0?26:kind==1?12:13),center.getY()+(kind==0?32:kind==1?9:20),
                  center.getZ()+(kind==0?26:kind==1?12:13)));
        this.center=center;this.kind=kind;
    }
    public AbyssLandmarkPiece(CompoundTag tag) {
        super(AbyssLandmarkRegistries.PIECE.get(),tag);
        center=NbtUtils.readBlockPos(tag,"Center").orElse(BlockPos.ZERO);
        kind=tag.getInt("Kind");
    }
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context,CompoundTag tag) {
        tag.put("Center",NbtUtils.writeBlockPos(center));tag.putInt("Kind",kind);
    }
    private static double h(int x,int z,long seed) {return AbyssTerrainEvents.hash(x,z,seed);}
    private static int top(int x,int z) {return AbyssTerrainEvents.upperSeafloorTop(x,z);}
    private static void put(WorldGenLevel level,BoundingBox clip,int x,int y,int z,BlockState state) {
        BlockPos pos=new BlockPos(x,y,z);
        if(clip.isInside(pos))level.setBlock(pos,com.devaxo.templeoftheaxolotl.abyss.AbyssWorldgenWaterlogging.wet(state),2);
    }
    private static void water(WorldGenLevel level,BoundingBox clip,int x,int y,int z,BlockState state) {
        BlockPos pos=new BlockPos(x,y,z);
        if(clip.isInside(pos) && (level.getBlockState(pos).is(Blocks.WATER) || level.getBlockState(pos).isAir()))
            level.setBlock(pos,com.devaxo.templeoftheaxolotl.abyss.AbyssWorldgenWaterlogging.wet(state),2);
    }
    private static void loot(WorldGenLevel level,BoundingBox clip,int x,int y,int z,String table,long seed) {
        BlockPos pos=new BlockPos(x,y,z);
        if(!clip.isInside(pos))return;
        if(!level.getBlockState(pos).is(Blocks.WATER) && !level.getBlockState(pos).isAir())return;
        level.setBlock(pos,Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,true),2);
        if(level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity chest)
            chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE,
                ResourceLocation.fromNamespaceAndPath("minecraft","chests/"+table)),
                (long)(h(x,z,seed)*Long.MAX_VALUE));
    }
    @Override public void postProcess(WorldGenLevel level,StructureManager manager,ChunkGenerator generator,
             RandomSource random,BoundingBox clip,ChunkPos chunkPos,BlockPos pivot) {
        int x=center.getX(),y=center.getY(),z=center.getZ();
        if(kind==0)galleon(level,clip,x,y,z);
        else if(kind==1)submarine(level,clip,x,y,z);
        else dome(level,clip,x,y,z);
        long seed=level.getSeed()^center.asLong()^0x6c6f726541627973L;
        if(kind==2||new java.util.Random(seed).nextDouble()<.40){BlockPos lore=kind==2?center.offset(1,2,0):kind==0?center.offset(0,7,2):center.offset(-3,1,0);if(clip.isInside(lore)&&!level.getBlockState(lore).is(com.devaxo.templeoftheaxolotl.registry.ModBlocks.BROKEN_ABYSSAL_LORE_BLOCK.get()))level.setBlock(lore,com.devaxo.templeoftheaxolotl.registry.ModBlocks.ABYSSAL_LORE_BLOCK.get().defaultBlockState(),2);}

    }
    private static void galleon(WorldGenLevel level,BoundingBox clip,int x,int y,int z) {
        boolean rotate=h(x,z,409)>.5;
        for(int u=-18;u<=18;u++){
            double taper=Math.max(.05,1.0-Math.pow(u/19.0,2));
            int beam=(int)Math.round(2.0+5.0*Math.sqrt(taper));
            for(int v=-beam;v<=beam;v++){
                int wx=x+(rotate?v:u),wz=z+(rotate?u:v);
                if(h(wx,wz,410)<.035)continue; // subtle damaged hull panels
                boolean rail=Math.abs(v)>=beam-1;
                // Deepened curved bottom hull, raised forecastle and sterncastle.
                for(int layer=1;layer<=5;layer++){
                    int hullBeam=Math.max(1,beam-(5-layer)/2);
                    if(Math.abs(v)>hullBeam)continue;
                    boolean hullEdge=Math.abs(v)>=hullBeam-1;
                    if(layer==1 || hullEdge || (u%5==0 && layer==3))
                        water(level,clip,wx,y+layer,wz,
                                layer==1?Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState():
                                u%4==0?Blocks.SPRUCE_LOG.defaultBlockState():Blocks.DARK_OAK_PLANKS.defaultBlockState());
                }
                if(Math.abs(v)<=beam-1)
                    water(level,clip,wx,y+6,wz,Blocks.SPRUCE_PLANKS.defaultBlockState());
                if(rail){
                    water(level,clip,wx,y+6,wz,Blocks.DARK_OAK_PLANKS.defaultBlockState());
                    if(u%3==0)water(level,clip,wx,y+7,wz,Blocks.DARK_OAK_FENCE.defaultBlockState());
                }
                if((u<-10||u>12) && Math.abs(v)<=Math.max(1,beam-2)){
                    water(level,clip,wx,y+9,wz,Blocks.SPRUCE_PLANKS.defaultBlockState());
                    if(u%4==0 && rail)water(level,clip,wx,y+10,wz,Blocks.DARK_OAK_FENCE.defaultBlockState());
                }
            }
        }
        for(int u:new int[]{-11,0,11}){
            int tall=u==0?26:21;
            for(int dy=7;dy<=tall;dy++){
                int wx=x+(rotate?0:u),wz=z+(rotate?u:0);
                water(level,clip,wx,y+dy,wz,Blocks.SPRUCE_LOG.defaultBlockState());
            }
            for(int cross:new int[]{12,18}){
                if(cross>=tall)continue;
                for(int v=-6;v<=6;v++){
                    int wx=x+(rotate?v:u),wz=z+(rotate?u:v);
                    water(level,clip,wx,y+cross,wz,Blocks.DARK_OAK_FENCE.defaultBlockState());
                }
                // Tattered, partially torn sails in a recognisable vertical sheet.
                for(int dy=cross-4;dy<cross;dy++)for(int v=-5;v<=5;v++){
                    if(h(x+u*3+v,z+dy*13,416)<.24)continue;
                    if(Math.abs(v)>5-(cross-dy)/3)continue;
                    int wx=x+(rotate?v:u),wz=z+(rotate?u:v);
                    water(level,clip,wx,y+dy,wz,
                            h(wx+dy,wz,417)<.15?Blocks.LIGHT_GRAY_WOOL.defaultBlockState():Blocks.WHITE_WOOL.defaultBlockState());
                }
            }
        }
        for(int i=0;i<18;i++){
            int gx=x+(int)(h(x+i,z,421)*47)-23,gz=z+(int)(h(x,z+i,422)*23)-11;
            if(h(gx,gz,423)<.23)water(level,clip,gx,top(gx,gz)+1,gz,
                (h(gx,gz,424)<.55?Blocks.RAW_GOLD_BLOCK:Blocks.GOLD_BLOCK).defaultBlockState());
        }
        loot(level,clip,x+(rotate?1:3),y+7,z+(rotate?3:1),"shipwreck_treasure",425);
        loot(level,clip,x+(rotate?-2:-12),y+7,z+(rotate?-12:-2),"shipwreck_supply",426);
    
    }
    private static void submarine(WorldGenLevel level,BoundingBox clip,int x,int y,int z) {
        for(int dx=-9;dx<=9;dx++)for(int dy=0;dy<=5;dy++)for(int dz=-3;dz<=3;dz++) {
            double e=dy-2.5;
            if(dz*dz+e*e>11)continue;
            if(Math.abs(dx)>7 && (dz*dz+e*e>6))continue;
            if(h(x+dx*3+dy,z+dz,433)<.18)continue; // fractured hull and missing panels
            BlockState st=dy==2 && Math.abs(dz)==3?Blocks.TINTED_GLASS.defaultBlockState()
                    :h(x+dx,z+dz+dy,434)<.12?Blocks.OXIDIZED_COPPER.defaultBlockState()
                    :Blocks.POLISHED_DEEPSLATE.defaultBlockState();
            if(dz*dz+e*e>=5 || dy==0)water(level,clip,x+dx,y+dy,z+dz,st);
        }
        for(int dx=-9;dx<=9;dx++)if(dx%4==0)
            water(level,clip,x+dx,y+3,z+3,Blocks.IRON_BARS.defaultBlockState());
        loot(level,clip,x+1,y+1,z,"shipwreck_treasure",437);
    
    }
    private static void dome(WorldGenLevel level,BoundingBox clip,int x,int y,int z) {
        int R=12,H=15;
        // The dome remains air-filled and enclosed; all writes are chunk clipped.
        for(int dx=-R;dx<=R;dx++)for(int dz=-R;dz<=R;dz++){
            int rr=dx*dx+dz*dz;if(rr>R*R)continue;
            int wx=x+dx,wz=z+dz, floor=top(wx,wz);
            for(int fy=floor+1;fy<=y+1;fy++)
                put(level,clip,wx,fy,wz,fy==y+1?Blocks.GRASS_BLOCK.defaultBlockState():Blocks.STONE_BRICKS.defaultBlockState());
            double radial=Math.sqrt(rr)/(double)R;
            int rim=(int)Math.round(H*Math.sqrt(Math.max(0,1-radial*radial)));
            for(int dy=2;dy<=rim+2;dy++){
                boolean shell=dy>=rim+1 || (rr>=R*R-2*R && dy<=4);
                put(level,clip,wx,y+dy,wz,(shell?Blocks.GLASS:Blocks.AIR).defaultBlockState());
            }
        }
        for(int dy=2;dy<=10;dy++)put(level,clip,x,y+dy,z,Blocks.OAK_LOG.defaultBlockState());
        for(int dx=-5;dx<=5;dx++)for(int dz=-5;dz<=5;dz++)for(int dy=7;dy<=13;dy++){
            double d=dx*dx+dz*dz+Math.pow((dy-10)*1.1,2);
            if(d<=28 && h(x+dx,z+dz+dy,932)>=.09)
                put(level,clip,x+dx,y+dy,z+dz,Blocks.OAK_LEAVES.defaultBlockState()
                  .setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT,true));
        }
        for(int dx=-9;dx<=9;dx++)for(int dz=-9;dz<=9;dz++){
            if(dx*dx+dz*dz>80 || dx*dx+dz*dz<18)continue;
            if(h(x+dx,z+dz,933)<.10)
                put(level,clip,x+dx,y+2,z+dz,h(x+dx,z+dz,934)<.5?
                  Blocks.DANDELION.defaultBlockState():Blocks.POPPY.defaultBlockState());
        }
        BlockPos reward=new BlockPos(x+1,y+3,z);
        if(clip.isInside(reward)){level.setBlock(reward,Blocks.CHEST.defaultBlockState(),2);
            if(level.getBlockEntity(reward) instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity chest)
                chest.setLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","chests/treedome_watergate")),level.getSeed()^reward.asLong());}

    }
}
