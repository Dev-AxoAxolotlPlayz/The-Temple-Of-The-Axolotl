package com.devaxo.templeoftheaxolotl.abyss;

import com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/** Chunk-clipped organic Abyss decoration and rare exploration wrecks.
 * The same world-space anchor is generated in either neighbor chunk, so
 * structures survive arbitrary painter order without cross-chunk writes.
 */
public final class AbyssWorldDecorations {
    private AbyssWorldDecorations() { }
    private static double h(int x, int z, long seed) { return AbyssTerrainEvents.hash(x, z, seed); }
    private static int top(int x, int z) { return AbyssTerrainEvents.upperSeafloorTop(x, z); }
    private static int biome(int x, int z) { return AbyssTerrainEvents.upperBiomeIndex(x, z); }
    private static boolean local(ChunkPos cp, int x, int z) {
        return (x>>4)==cp.x && (z>>4)==cp.z;
    }
    private static void setWater(LevelChunk chunk, ChunkPos cp,int x,int y,int z,BlockState state) {
        if (!local(cp,x,z) || y< -60 || y>=198) return;
        BlockPos pos=new BlockPos(x,y,z);
        if (chunk.getBlockState(pos).is(Blocks.WATER))
            chunk.setBlockState(pos,AbyssWorldgenWaterlogging.wet(state),false);
    }
    private static void setFloor(LevelChunk chunk,ChunkPos cp,int x,int y,int z,BlockState state) {
        if (!local(cp,x,z) || y< -60 || y>=198) return;
        BlockPos pos=new BlockPos(x,y,z);
        if (chunk.getBlockState(pos).is(Blocks.WATER)
                && !chunk.getBlockState(pos.below()).is(Blocks.WATER))
            chunk.setBlockState(pos,AbyssWorldgenWaterlogging.wet(state),false);
    }
    /** Layered decorative formations occupy water, not a carpet of palette cubes. */
    public static void decorateUpper(ServerLevel level,LevelChunk chunk,ChunkPos cp) {
        for(int gx=Math.floorDiv(cp.getMinBlockX()-11,18);gx<=Math.floorDiv(cp.getMaxBlockX()+11,18);gx++)
            for(int gz=Math.floorDiv(cp.getMinBlockZ()-11,18);gz<=Math.floorDiv(cp.getMaxBlockZ()+11,18);gz++) {
                int x=gx*18+2+(int)(h(gx,gz,101)*13),z=gz*18+2+(int)(h(gx,gz,102)*13);
                int b=biome(x,z), y=top(x,z);
                if(y<=110 || y>150 || h(gx,gz,103)>.87) continue;
                switch(b) {
                    case 4,7 -> {
                        // Only a few visually distinct coral flora per allowed reef
                        // neighborhood; large individuals are the cluster focal point.
                        if(h(x,z,1640)<.24) bigAnemone(chunk,cp,x,z,y+1,1);
                        reef(chunk,cp,x,z,b,true);
                    }
                    case 9 -> reef(chunk,cp,x,z,b,true); // crystal corals, NOT animated flora
                    case 6 -> jellyfishGarden(chunk,cp,x,z);
                    case 8 -> chorusLantern(chunk,cp,x,z); // Bubble Groves have no coral flora
                    default -> { }
                }
            }
        for(int gx=Math.floorDiv(cp.getMinBlockX()-7,48);gx<=Math.floorDiv(cp.getMaxBlockX()+7,48);gx++)
            for(int gz=Math.floorDiv(cp.getMinBlockZ()-7,48);gz<=Math.floorDiv(cp.getMaxBlockZ()+7,48);gz++) {
                int x=gx*48+6+(int)(h(gx,gz,151)*34),z=gz*48+6+(int)(h(gx,gz,152)*34);
                if(biome(x,z)==8) {
                    int y=top(x,z);
                    bubble(chunk,cp,x,y+3,z,3);
                    int fx=x+7+(int)(h(gx,gz,155)*7),fz=z-5+(int)(h(gx,gz,156)*7);
                    if(biome(fx,fz)==8)
                        bubble(chunk,cp,fx,top(fx,fz)+16+(int)(h(gx,gz,157)*21),fz,
                                h(gx,gz,158)<.5?1:2);
                }
            }
        // Broad, towering kelp forests belong to every actual Kelp Seas column,
        // rather than a few randomly centered clumps. Dense groves leave winding
        // natural channels; painting is deterministic per world coordinate.
        denseKelp(chunk,cp,true);
        // Sandy's Treedome is now a registered structure; no painter duplicates.
        // Sparse physical vents embedded in upper seafloor, visually distinct from
        // deeper geothermal vents (their block selects upper bubbles by Y).
        for(int gx=Math.floorDiv(cp.getMinBlockX()-1,64);gx<=Math.floorDiv(cp.getMaxBlockX()+1,64);gx++)
            for(int gz=Math.floorDiv(cp.getMinBlockZ()-1,64);gz<=Math.floorDiv(cp.getMaxBlockZ()+1,64);gz++) {
                int x=gx*64+11+(int)(h(gx,gz,201)*42),z=gz*64+11+(int)(h(gx,gz,202)*42);
                if(h(gx,gz,203)<.24 && biome(x,z)!=2)
                    setFloor(chunk,cp,x,top(x,z)+1,z,PearlEmeraldBlocks.ABYSSAL_GEOTHERMAL_VENT.get().defaultBlockState());
            }
        // Registered Galleon/Submarine structures now own their actual placement.
    }
    public static void decorateDeep(LevelChunk chunk,ChunkPos cp) {
        // Lower layer has its own submerged ecosystems.
        denseKelp(chunk,cp,false);
        // Low-depth coral shelves and kelp seas share the same structural rule.
        for(int gx=Math.floorDiv(cp.getMinBlockX()-9,24);gx<=Math.floorDiv(cp.getMaxBlockX()+9,24);gx++)
            for(int gz=Math.floorDiv(cp.getMinBlockZ()-9,24);gz<=Math.floorDiv(cp.getMaxBlockZ()+9,24);gz++) {
                int x=gx*24+4+(int)(h(gx,gz,611)*17),z=gz*24+4+(int)(h(gx,gz,612)*17);
                int b=AbyssTerrainEvents.biomeIndex(x,z);
                if(b==4) reef(chunk,cp,x,z,4,false);
            }
    }
    /** Full coral-reef geometry with amethyst as a literal palette alternative.
     * Each mound, ledge, arm and cap is deterministic and clipped per chunk.
     * Plants and fans are decorations placed AFTER the load-bearing reef geometry.
     */
    private static void reef(LevelChunk chunk,ChunkPos cp,int x,int z,int theme,boolean upper) {
        boolean crystal=theme==9;
        if(crystal){amethystCoral(chunk,cp,x,z,upper);return;}
        int radius=5+(int)(h(x,z,110)*5);
        for(int dx=-radius;dx<=radius;dx++)for(int dz=-radius;dz<=radius;dz++) {
            int bx=x+dx,bz=z+dz;
            if((upper?biome(bx,bz):AbyssTerrainEvents.biomeIndex(bx,bz))!=theme)continue;
            double spread=Math.sqrt(dx*dx+dz*dz)/(double)radius;
            double rough=(h(bx,bz,112)-.5)*.25;
            if(spread+rough>1.0)continue;
            int floor=upper?top(bx,bz):AbyssTerrainEvents.floor(bx,bz);
            if(floor< -40 || floor>165)continue;
            // Low, asymmetric rounded coral heads. The former +5-block random
            // spikes produced tall square pillars instead of natural colonies.
            // Two broad lobes and local noise produce readable coral shelves.
            int height=reefHeight(x,z,bx,bz,radius,spread);
            int tint=Math.min(4,(int)(h(Math.floorDiv(bx,3),Math.floorDiv(bz,3),116)*5));
            BlockState foundation=crystal?Blocks.AMETHYST_BLOCK.defaultBlockState():coralBlock(tint);
            for(int layer=1;layer<=height;layer++){
                if(layer==1)setFloor(chunk,cp,bx,floor+1,bz,foundation);
                else setWater(chunk,cp,bx,floor+layer,bz,foundation);
            }
        }
        // A second pass keeps attachment order independent of neighboring chunks.
        for(int dx=-radius;dx<=radius;dx++)for(int dz=-radius;dz<=radius;dz++){
            int bx=x+dx,bz=z+dz;
            if((upper?biome(bx,bz):AbyssTerrainEvents.biomeIndex(bx,bz))!=theme)continue;
            double spread=Math.sqrt(dx*dx+dz*dz)/(double)radius;
            if(spread+(h(bx,bz,112)-.5)*.25>1.0)continue;
            int floor=upper?top(bx,bz):AbyssTerrainEvents.floor(bx,bz);
            int height=reefHeight(x,z,bx,bz,radius,spread);
            int y=floor+height+1;
            int tint=Math.min(4,(int)(h(Math.floorDiv(bx,3),Math.floorDiv(bz,3),116)*5));
            double selection=h(bx,bz,117);
            if(crystal){
                if(selection<.82) {
                    BlockState bud=amethystBud((int)(h(bx,bz,118)*4),Direction.UP);
                    setWater(chunk,cp,bx,y,bz,bud);
                }
            }else if(selection<.19){
                setWater(chunk,cp,bx,y,bz,Blocks.SEA_PICKLE.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.SeaPickleBlock.PICKLES,1+(int)(h(bx,bz,119)*4))
                        .setValue(BlockStateProperties.WATERLOGGED,true));
            }else if(selection<.52){
                setWater(chunk,cp,bx,y,bz,coralPlant(tint).setValue(BlockStateProperties.WATERLOGGED,true));
            }else if(selection<.87){
                setWater(chunk,cp,bx,y,bz,coralFan(tint).setValue(BlockStateProperties.WATERLOGGED,true));
            }
            // Side wall fans face OUTWARD and only attach on the side of a known
            // structural reef column. Never create freestanding horizontal sheets.
            if(h(bx,bz,122)<.20 && height>=2){
                Direction facing=new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}[net.minecraft.util.RandomSource.create((long)bx*1759L+(long)bz*997L).nextInt(4)];
                int fx=bx+facing.getStepX(),fz=bz+facing.getStepZ();
                if(crystal){
                    setWater(chunk,cp,fx,floor+height-1,fz,amethystBud((int)(h(bx,bz,123)*4),facing));
                } else {
                    setWater(chunk,cp,fx,floor+height-1,fz,coralWallFan(tint)
                            .setValue(BlockStateProperties.HORIZONTAL_FACING,facing)
                            .setValue(BlockStateProperties.WATERLOGGED,true));
                }
            }
        }
    }
    /** Amethyst coral grows like vanilla's coral TREE/CLAW algorithms: narrow
     *  trunk, separate rising arms, bright buds on open-ended tips. Never a
     *  continuous filled mound. Pure world-coordinate deterministic geometry.
     */
    private static void amethystCoral(LevelChunk chunk,ChunkPos cp,int x,int z,boolean upper) {
        int floor=upper?top(x,z):AbyssTerrainEvents.floor(x,z);
        if(floor< -50 || floor>165)return;
        int height=3+(int)(h(x,z,110)*5);
        boolean claw=h(x,z,111)<.40;
        BlockState solid=Blocks.AMETHYST_BLOCK.defaultBlockState();
        int trunk=claw?1+(int)(h(x,z,112)*2):height;
        for(int dy=1;dy<=trunk;dy++) {
            if(dy==1)setFloor(chunk,cp,x,floor+dy,z,solid);
            else setWater(chunk,cp,x,floor+dy,z,solid);
        }
        int arms=claw?3:2+(int)(h(x,z,113)*3);
        for(int arm=0;arm<arms;arm++){
            double a=2*Math.PI*(arm+h(x,z,114)*.6)/arms;
            int vx=(int)Math.round(Math.cos(a)),vz=(int)Math.round(Math.sin(a));
            if(vx==0&&vz==0)vx=1;
            int stem=claw?1:1+(int)(h(x+arm,z,115)*(trunk-1));
            int reach=2+(int)(h(x+arm,z-arm,116)*4);
            int tipX=x,tipZ=z,tipY=floor+stem;
            for(int i=1;i<=reach;i++){
                tipX=x+vx*i;tipZ=z+vz*i;
                tipY=floor+stem+(claw?i/2:i/2);
                if((upper?biome(tipX,tipZ):AbyssTerrainEvents.biomeIndex(tipX,tipZ))!=9)break;
                setWater(chunk,cp,tipX,tipY,tipZ,solid);
                if(i>1 && h(tipX,tipZ,117)<.33)
                    setWater(chunk,cp,tipX,tipY+1,tipZ,amethystBud(1,Direction.UP));
            }
            setWater(chunk,cp,tipX,tipY+1,tipZ,
                    amethystBud(2+(int)(h(tipX,tipZ,118)*2),Direction.UP));
        }
        if(!claw)setWater(chunk,cp,x,floor+trunk+1,z,
                amethystBud(2+(int)(h(x,z,119)*2),Direction.UP));
    }

    /** Chunk-independent mound heights, not freestanding 8-block color pillars. */
    private static int reefHeight(int cx,int cz,int x,int z,int radius,double spread) {
        double lobe1=Math.max(0.0,1.0-Math.hypot(x-cx-radius*.35,z-cz+radius*.2)/(radius*.9));
        double lobe2=Math.max(0.0,1.0-Math.hypot(x-cx+radius*.25,z-cz-radius*.28)/(radius*.8));
        double shape=Math.max(Math.max(0,1-spread)*.73,Math.max(lobe1,lobe2)*.8);
        double noise=(h(Math.floorDiv(x,2),Math.floorDiv(z,2),114)-.5)*1.4;
        // Coral reef caps vary 1..4 blocks and blend with neighboring columns.
        return net.minecraft.util.Mth.clamp(1+(int)Math.round(shape*3.0+noise),1,4);
    }
    private static BlockState coralBlock(int i){return switch(i){
        case 0 -> Blocks.BRAIN_CORAL_BLOCK.defaultBlockState();
        case 1 -> Blocks.BUBBLE_CORAL_BLOCK.defaultBlockState();
        case 2 -> Blocks.FIRE_CORAL_BLOCK.defaultBlockState();
        case 3 -> Blocks.HORN_CORAL_BLOCK.defaultBlockState();
        default -> Blocks.TUBE_CORAL_BLOCK.defaultBlockState();
    };}
    private static BlockState coralPlant(int i){return switch(i){
        case 0 -> Blocks.BRAIN_CORAL.defaultBlockState();
        case 1 -> Blocks.BUBBLE_CORAL.defaultBlockState();
        case 2 -> Blocks.FIRE_CORAL.defaultBlockState();
        case 3 -> Blocks.HORN_CORAL.defaultBlockState();
        default -> Blocks.TUBE_CORAL.defaultBlockState();
    };}
    private static BlockState coralFan(int i){return switch(i){
        case 0 -> Blocks.BRAIN_CORAL_FAN.defaultBlockState();
        case 1 -> Blocks.BUBBLE_CORAL_FAN.defaultBlockState();
        case 2 -> Blocks.FIRE_CORAL_FAN.defaultBlockState();
        case 3 -> Blocks.HORN_CORAL_FAN.defaultBlockState();
        default -> Blocks.TUBE_CORAL_FAN.defaultBlockState();
    };}
    private static BlockState coralWallFan(int i){return switch(i){
        case 0 -> Blocks.BRAIN_CORAL_WALL_FAN.defaultBlockState();
        case 1 -> Blocks.BUBBLE_CORAL_WALL_FAN.defaultBlockState();
        case 2 -> Blocks.FIRE_CORAL_WALL_FAN.defaultBlockState();
        case 3 -> Blocks.HORN_CORAL_WALL_FAN.defaultBlockState();
        default -> Blocks.TUBE_CORAL_WALL_FAN.defaultBlockState();
    };}
    private static BlockState amethystBud(int size,Direction direction){
        return (switch(size){
            case 0 -> Blocks.SMALL_AMETHYST_BUD;
            case 1 -> Blocks.MEDIUM_AMETHYST_BUD;
            case 2 -> Blocks.LARGE_AMETHYST_BUD;
            default -> Blocks.AMETHYST_CLUSTER;
        }).defaultBlockState().setValue(BlockStateProperties.FACING,direction)
                .setValue(BlockStateProperties.WATERLOGGED,true);
    }
    /** Dense naturally patchy towering kelp with stable per-column height and spacing. */
    private static void denseKelp(LevelChunk chunk,ChunkPos cp,boolean upper){
        for(int x=cp.getMinBlockX();x<=cp.getMaxBlockX();x++)
            for(int z=cp.getMinBlockZ();z<=cp.getMaxBlockZ();z++){
                if((upper?biome(x,z):AbyssTerrainEvents.biomeIndex(x,z))!=5)continue;
                // About 30% fewer roots; maintain tall stalks and clear swim lanes.
                double density=(.55+.24*Math.sin(x*.041+Math.cos(z*.023)*.9)
                                  +.10*Math.cos(z*.058-x*.019))*.70;
                if(h(x,z,120)>density)continue;
                int floor=upper?top(x,z):AbyssTerrainEvents.floor(x,z);
                if(floor< -54 || floor>155)continue;
                int maxY=upper?194:99;
                int height=24+(int)(h(x,z,121)*(upper?75:44));
                int tip=Math.min(maxY,floor+height);
                if(tip-floor<5)continue;
                for(int y=floor+1;y<=tip;y++)setWater(chunk,cp,x,y,z,
                        (y==tip?Blocks.KELP:Blocks.KELP_PLANT).defaultBlockState());
            }
    }
    // Legacy sparse clusters are superseded by full-sized coral and amethyst reefs.
    private static void coralCluster(LevelChunk chunk,ChunkPos cp,int x,int z,int b){
        reef(chunk,cp,x,z,b,true);
    }
    private static void deepCoral(LevelChunk chunk,ChunkPos cp,int x,int z){
        reef(chunk,cp,x,z,4,false);
    }
    private static void chorusLantern(LevelChunk chunk,ChunkPos cp,int x,int z) {
        int floor=top(x,z),height=5+(int)(h(x,z,141)*6);
        // Full cyan stained glass has connected, aquatic-looking uninterrupted stems.
        for(int y=floor+1;y<floor+height;y++)
            setWater(chunk,cp,x,y,z,Blocks.CYAN_STAINED_GLASS.defaultBlockState());
        setWater(chunk,cp,x,floor+height,z,Blocks.SEA_LANTERN.defaultBlockState());
        for(int dir=0;dir<4;dir++) {
            if(h(x+dir,z-dir,142)<.24)continue;
            int dx=(dir==0?1:dir==1?-1:0),dz=(dir==2?1:dir==3?-1:0);
            int yy=floor+2+(int)(h(x+dir,z,143)*(height-3));
            // A connecting horizontal branch plus a rising glass twig.
            for(int n=1;n<=3;n++)setWater(chunk,cp,x+dx*n,yy,z+dz*n,Blocks.CYAN_STAINED_GLASS.defaultBlockState());
            setWater(chunk,cp,x+dx*3,yy+1,z+dz*3,Blocks.CYAN_STAINED_GLASS.defaultBlockState());
            setWater(chunk,cp,x+dx*3,yy+2,z+dz*3,Blocks.SEA_LANTERN.defaultBlockState());
        }
    }
    public static java.util.List<BlockPos> loreJellyfishCandidates(BlockPos origin,int radius){var found=new java.util.ArrayList<BlockPos>();for(int gx=Math.floorDiv(origin.getX()-radius,18);gx<=Math.floorDiv(origin.getX()+radius,18);gx++)for(int gz=Math.floorDiv(origin.getZ()-radius,18);gz<=Math.floorDiv(origin.getZ()+radius,18);gz++){int x=gx*18+2+(int)(h(gx,gz,101)*13),z=gz*18+2+(int)(h(gx,gz,102)*13),y=top(x,z);if(y>110&&y<=150&&h(gx,gz,103)<=.87&&biome(x,z)==6&&h(x,z,1637)<=.30&&h(x,z,163)>=.42&&h(x,z,774123)<.05)found.add(new BlockPos(x,y+9,z));}found.sort(java.util.Comparator.comparingDouble(b->b.distSqr(origin)));return found;}
    private static void jellyfishGarden(LevelChunk chunk,ChunkPos cp,int x,int z) {
        int y=top(x,z);
        // Sparse coral specimens, not 8 GeckoLib block entities per 18-block
        // garden. Leave open swimming lanes between discrete reef colonies.
        if(h(x,z,1637)>.30)return;
        for(int i=0;i<3;i++) {
            int bx=x+(int)(h(x+i,z,161)*13)-6,bz=z+(int)(h(x,z+i,162)*13)-6;
            if(biome(bx,bz)!=6)continue;
            bigAnemone(chunk,cp,bx,bz,top(bx,bz)+1,2+(int)(h(bx,bz,165)*2));
        }
        if(h(x,z,163)<.42)return;
        int cy=y+10;
        if(h(x,z,774123)<.05)setWater(chunk,cp,x,cy-1,z,com.devaxo.templeoftheaxolotl.registry.ModBlocks.ABYSSAL_LORE_BLOCK.get().defaultBlockState());
        // Preserve the approved translucent jellyfish bell construction.
        for(int dx=-3;dx<=3;dx++)for(int dz=-3;dz<=3;dz++) {
            int d=dx*dx+dz*dz;
            if(d>10)continue;
            BlockState st=(d<3?Blocks.PINK_WOOL:d<7?Blocks.PINK_CONCRETE:Blocks.PINK_STAINED_GLASS).defaultBlockState();
            setWater(chunk,cp,x+dx,cy,z+dz,st);
            if(d<=7)setWater(chunk,cp,x+dx,cy+1,z+dz,Blocks.PINK_STAINED_GLASS.defaultBlockState());
        }
        int count=5+(int)(h(x,z,167)*5);
        for(int n=0;n<count;n++){
            double angle=2*Math.PI*n/count+h(x+n,z-n,168)*.38;
            int ox=(int)Math.round(Math.cos(angle)*2.1);
            int oz=(int)Math.round(Math.sin(angle)*2.1);
            int len=2+(int)(h(x+n*17,z+n*13,169)*7);
            int bx=x+ox,bz=z+oz;
            for(int d=1;d<=len;d++){
                int drift=d>2?(int)Math.round(Math.sin(d*.67+angle)*Math.min(2,(d-2)*.22)):0;
                setWater(chunk,cp,bx+drift,cy-d,bz,
                    (n%3==0?Blocks.PINK_CONCRETE:Blocks.PINK_STAINED_GLASS).defaultBlockState());
                if(n%4==0 && d>3 && d%3==0)
                    setWater(chunk,cp,bx+drift,cy-d,bz+1,Blocks.PINK_WOOL.defaultBlockState());
            }
        }
    }
    private static void anemoneGarden(LevelChunk chunk,ChunkPos cp,int x,int z){
        for(int i=0;i<3;i++){
            int bx=x+(int)(h(x+i,z,183)*15)-7;
            int bz=z+(int)(h(x,z+i,184)*15)-7;
            if(biome(bx,bz)!=8)continue;
            bigAnemone(chunk,cp,bx,bz,top(bx,bz)+1,2+(int)(h(bx,bz,185)*2));
        }
    }
    private static void bigAnemone(LevelChunk chunk,ChunkPos cp,int x,int z,int y,int requestedHeight){
        // STRICT biome whitelist: Coral Shelves (4), Jellyfish Fields (6),
        // Coral Blooms (7). NEVER Bubble Groves or ravines.
        int theme=biome(x,z);
        if(theme!=4 && theme!=6 && theme!=7) return;
        int size=requestedHeight>=3?3:requestedHeight==2?2:1;
        // Mix all three real variants naturally, avoid giant-only clone groves.
        double roll=h(x,z,1854);
        if(roll<.57)size=1; else if(roll<.91)size=2;else size=3;
        int width=size==3?2:1;
        // Keep the 2x2 root clearance within one chunk. No parts are placed. All slots
        // must remain submerged and free; roots need actual supporting seafloor.
        if((x&15)+width>16 || (z&15)+width>16)return;
        for(int dx=0;dx<width;dx++)for(int dz=0;dz<width;dz++){
            if(biome(x+dx,z+dz)!=theme || top(x+dx,z+dz)!=y-1)return;
            BlockPos supportPos=new BlockPos(x+dx,y-1,z+dz);
            if(!com.devaxo.templeoftheaxolotl.block.CoralFaunaBlock.validSubstrate(chunk.getBlockState(supportPos)))return;
            for(int dy=0;dy<size;dy++){
                BlockPos pos=new BlockPos(x+dx,y+dy,z+dz);
                if(!chunk.getBlockState(pos).is(Blocks.WATER))return;
            }
        }
        // Only one GeckoLib root exists; its model carries all tentacles.
        BlockState root=(size==1?PearlEmeraldBlocks.SMALL_CORAL_FLORA.get():
                size==2?PearlEmeraldBlocks.MEDIUM_CORAL_FAUNA.get():
                        PearlEmeraldBlocks.LARGE_CORAL_FAUNA.get()).defaultBlockState()
                .setValue(BlockStateProperties.WATERLOGGED,true);
        chunk.setBlockState(new BlockPos(x,y,z),AbyssWorldgenWaterlogging.wet(root),false);
    }
    /** Rare dry glass tree biome sanctuary, only on relatively level broad groves. */
    private static void treedome(LevelChunk chunk,ChunkPos cp,int x,int z){
        if(biome(x,z)!=8)return;
        int y=top(x,z);
        if(y<113 || y>148)return;
        for(int dx=-12;dx<=12;dx+=4)for(int dz=-12;dz<=12;dz+=4){
            if(dx*dx+dz*dz>136)continue;
            if(biome(x+dx,z+dz)!=8 || Math.abs(top(x+dx,z+dz)-y)>3)return;
        }
        final int R=12,H=15;
        // Clear the interior AND seal it from seawater. Coordinates are clipped
        // to this chunk, so no forced cross-chunk updates or extra chunk loads.
        for(int dx=-R;dx<=R;dx++)for(int dz=-R;dz<=R;dz++){
            int rr=dx*dx+dz*dz;
            if(rr>R*R)continue;
            int wx=x+dx,wz=z+dz;
            if(local(cp,wx,wz)){
                int floor=top(wx,wz);
                // One contiguous, stable stone-and-grass foundation above terrain.
                for(int fy=floor+1;fy<=y+1;fy++)
                    chunk.setBlockState(new BlockPos(wx,fy,wz),
                            fy==y+1?Blocks.GRASS_BLOCK.defaultBlockState():Blocks.STONE_BRICKS.defaultBlockState(),false);
            }
            double radial=Math.sqrt(rr)/(double)R;
            int rim=(int)Math.round(H*Math.sqrt(Math.max(0,1-radial*radial)));
            for(int dy=2;dy<=rim+2;dy++){
                if(!local(cp,wx,wz))continue;
                BlockPos pos=new BlockPos(wx,y+dy,wz);
                if(pos.getY()>195)continue;
                boolean shell=dy>=rim+1 || (rr>=R*R-2*R && dy<=4);
                // Clear water only in the intended shell footprint.
                chunk.setBlockState(pos,(shell?Blocks.GLASS:Blocks.AIR).defaultBlockState(),false);
            }
        }
        // Large tree and a living, green interior. Spherical canopy fits within
        // the dome's height and leaves the inside accessible/swimmable on foot.
        for(int dy=2;dy<=10;dy++) domeInterior(chunk,cp,x,y+dy,z,Blocks.OAK_LOG.defaultBlockState());
        for(int dx=-5;dx<=5;dx++)for(int dz=-5;dz<=5;dz++)for(int dy=7;dy<=13;dy++){
            double distance=dx*dx+dz*dz+Math.pow((dy-10)*1.1,2);
            if(distance>28 || h(x+dx,z+dz+dy,932)<.09)continue;
            domeInterior(chunk,cp,x+dx,y+dy,z+dz,Blocks.OAK_LEAVES.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT,true));
        }
        for(int dx=-9;dx<=9;dx++)for(int dz=-9;dz<=9;dz++){
            if(dx*dx+dz*dz>80 || dx*dx+dz*dz<18)continue;
            if(h(x+dx,z+dz,933)<.10)
                domeInterior(chunk,cp,x+dx,y+2,z+dz,
                    h(x+dx,z+dz,934)<.5?Blocks.DANDELION.defaultBlockState():Blocks.POPPY.defaultBlockState());
        }
    }
    private static void domeInterior(LevelChunk chunk,ChunkPos cp,int x,int y,int z,BlockState state){
        if(local(cp,x,z) && y>112 && y<195)
            chunk.setBlockState(new BlockPos(x,y,z),state,false);
    }
    private static void bubble(LevelChunk chunk,ChunkPos cp,int x,int y,int z,int radius) {
        for(int dx=-radius;dx<=radius;dx++)for(int dy=-radius;dy<=radius;dy++)for(int dz=-radius;dz<=radius;dz++) {
            double d=dx*dx+dy*dy+dz*dz;
            if(d<(radius-.9)*(radius-.9) || d>radius*radius+.8)continue;
            setWater(chunk,cp,x+dx,y+dy,z+dz,Blocks.GLASS.defaultBlockState());
        }
    }
    private static void wrecks(ServerLevel level,LevelChunk chunk,ChunkPos cp) {
        for(int gx=Math.floorDiv(cp.getMinBlockX()-24,160);gx<=Math.floorDiv(cp.getMaxBlockX()+24,160);gx++)
            for(int gz=Math.floorDiv(cp.getMinBlockZ()-24,160);gz<=Math.floorDiv(cp.getMaxBlockZ()+24,160);gz++) {
                int x=gx*160+42+(int)(h(gx,gz,401)*72),z=gz*160+42+(int)(h(gx,gz,402)*72);
                boolean pirate=biome(x,z)==1,sub=biome(x,z)==2;
                if(!pirate && !sub || h(gx,gz,403)>.56)continue;
                int y=top(x,z)+1;
                if(y<110 || y>132)continue;
                if(pirate) pirateWreck(level,chunk,cp,x,y,z);
                else submarineWreck(level,chunk,cp,x,y,z);
            }
    }
    /** Full multi-deck, multi-mast 37-block wreck, with broken hull and ruined sails. */
    private static void pirateWreck(ServerLevel level,LevelChunk chunk,ChunkPos cp,int x,int y,int z) {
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
                        setWater(chunk,cp,wx,y+layer,wz,
                                layer==1?Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState():
                                u%4==0?Blocks.SPRUCE_LOG.defaultBlockState():Blocks.DARK_OAK_PLANKS.defaultBlockState());
                }
                if(Math.abs(v)<=beam-1)
                    setWater(chunk,cp,wx,y+6,wz,Blocks.SPRUCE_PLANKS.defaultBlockState());
                if(rail){
                    setWater(chunk,cp,wx,y+6,wz,Blocks.DARK_OAK_PLANKS.defaultBlockState());
                    if(u%3==0)setWater(chunk,cp,wx,y+7,wz,Blocks.DARK_OAK_FENCE.defaultBlockState());
                }
                if((u<-10||u>12) && Math.abs(v)<=Math.max(1,beam-2)){
                    setWater(chunk,cp,wx,y+9,wz,Blocks.SPRUCE_PLANKS.defaultBlockState());
                    if(u%4==0 && rail)setWater(chunk,cp,wx,y+10,wz,Blocks.DARK_OAK_FENCE.defaultBlockState());
                }
            }
        }
        for(int u:new int[]{-11,0,11}){
            int tall=u==0?26:21;
            for(int dy=7;dy<=tall;dy++){
                int wx=x+(rotate?0:u),wz=z+(rotate?u:0);
                setWater(chunk,cp,wx,y+dy,wz,Blocks.SPRUCE_LOG.defaultBlockState());
            }
            for(int cross:new int[]{12,18}){
                if(cross>=tall)continue;
                for(int v=-6;v<=6;v++){
                    int wx=x+(rotate?v:u),wz=z+(rotate?u:v);
                    setWater(chunk,cp,wx,y+cross,wz,Blocks.DARK_OAK_FENCE.defaultBlockState());
                }
                // Tattered, partially torn sails in a recognisable vertical sheet.
                for(int dy=cross-4;dy<cross;dy++)for(int v=-5;v<=5;v++){
                    if(h(x+u*3+v,z+dy*13,416)<.24)continue;
                    if(Math.abs(v)>5-(cross-dy)/3)continue;
                    int wx=x+(rotate?v:u),wz=z+(rotate?u:v);
                    setWater(chunk,cp,wx,y+dy,wz,
                            h(wx+dy,wz,417)<.15?Blocks.LIGHT_GRAY_WOOL.defaultBlockState():Blocks.WHITE_WOOL.defaultBlockState());
                }
            }
        }
        for(int i=0;i<18;i++){
            int gx=x+(int)(h(x+i,z,421)*47)-23,gz=z+(int)(h(x,z+i,422)*23)-11;
            if(h(gx,gz,423)<.23)setWater(chunk,cp,gx,top(gx,gz)+1,gz,
                (h(gx,gz,424)<.55?Blocks.RAW_GOLD_BLOCK:Blocks.GOLD_BLOCK).defaultBlockState());
        }
        lootChest(level,chunk,cp,x+(rotate?1:3),y+7,z+(rotate?3:1),"shipwreck_treasure",425);
        lootChest(level,chunk,cp,x+(rotate?-2:-12),y+7,z+(rotate?-12:-2),"shipwreck_supply",426);
    }
    private static void submarineWreck(ServerLevel level,LevelChunk chunk,ChunkPos cp,int x,int y,int z) {
        for(int dx=-9;dx<=9;dx++)for(int dy=0;dy<=5;dy++)for(int dz=-3;dz<=3;dz++) {
            double e=dy-2.5;
            if(dz*dz+e*e>11)continue;
            if(Math.abs(dx)>7 && (dz*dz+e*e>6))continue;
            if(h(x+dx*3+dy,z+dz,433)<.18)continue; // fractured hull and missing panels
            BlockState st=dy==2 && Math.abs(dz)==3?Blocks.TINTED_GLASS.defaultBlockState()
                    :h(x+dx,z+dz+dy,434)<.12?Blocks.OXIDIZED_COPPER.defaultBlockState()
                    :Blocks.POLISHED_DEEPSLATE.defaultBlockState();
            if(dz*dz+e*e>=5 || dy==0)setWater(chunk,cp,x+dx,y+dy,z+dz,st);
        }
        for(int dx=-9;dx<=9;dx++)if(dx%4==0)
            setWater(chunk,cp,x+dx,y+3,z+3,Blocks.IRON_BARS.defaultBlockState());
        lootChest(level,chunk,cp,x+1,y+1,z,"shipwreck_treasure",437);
    }
    private static void lootChest(ServerLevel level,LevelChunk chunk,ChunkPos cp,int x,int y,int z,String table,long seed) {
        if(!local(cp,x,z))return;
        BlockPos pos=new BlockPos(x,y,z);
        if(!chunk.getBlockState(pos).is(Blocks.WATER))return;
        chunk.setBlockState(pos,Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,true),false);
        if(level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity container)
            container.setLootTable(ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath("minecraft", "chests/"+table)),
                    (long)(h(x,z,seed)*Long.MAX_VALUE));
    }
}
