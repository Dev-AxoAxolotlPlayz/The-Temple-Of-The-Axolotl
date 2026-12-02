package com.devaxo.templeoftheaxolotl.cosmic;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.Direction;

/** Worldgen-scoped moon craters, impact-glass/ore deposits, cherry and azalea style groves,
 * and two-block pearlescent flowers. Runs in biome decoration, never server tick.
 */
public final class CosmicLandscapeFeature extends Feature<NoneFeatureConfiguration> {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, TempleOfTheAxolotl.MODID);
    public static final DeferredHolder<Feature<?>,Feature<NoneFeatureConfiguration>> COSMIC_LANDSCAPE =
            FEATURES.register("cosmic_landscape", () -> new CosmicLandscapeFeature());
    private CosmicLandscapeFeature() { super(NoneFeatureConfiguration.CODEC); }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel world = ctx.level();
        long seed=world.getSeed() ^ 0x4C55A2ED108L;
        int startX = Math.floorDiv(ctx.origin().getX(), 16) * 16;
        int startZ = Math.floorDiv(ctx.origin().getZ(), 16) * 16;
        RandomSource r=RandomSource.create(mix(seed ^ ((long)startX*341873128712L) ^ ((long)startZ*132897987541L)));
        double phaseX=(mix(seed)&65535L)/131.0,phaseZ=(mix(seed^5317)&65535L)/131.0;
        // The 0,0 arrival area is intentionally untouched and safe.
        if (Math.abs(startX) < 64 && Math.abs(startZ) < 64) return false;
        // Gently undulating lunar surface, applied independently per column.
        // Adjacent chunks sample the same continuous height function so hills
        // have no artificial chunk boundaries. The 0,0 arrival area stays flat.
        sculptLunarTerrain(world,startX,startZ,phaseX,phaseZ);
        boolean crater=false;
        if (r.nextInt(4)==0) {
            crater=true;
            int x=startX+8, z=startZ+8;
            int radius=3+r.nextInt(5), depth=1+r.nextInt(4);
            // Every write stays within this feature's center chunk; no neighbor force loads.
            for (int dx=-radius;dx<=radius;dx++)for(int dz=-radius;dz<=radius;dz++) {
                int xx=x+dx,zz=z+dz;
                if (xx < startX || xx >= startX+16 || zz < startZ || zz >= startZ+16)continue;
                double dist = (dx*dx+dz*dz)/(double)(radius*radius);
                if(dist>1)continue;
                if(dist>.70){
                    int surface=world.getHeight(Heightmap.Types.WORLD_SURFACE_WG,xx,zz);
                    if(world.getBlockState(new BlockPos(xx,surface,zz)).isAir())world.setBlock(new BlockPos(xx,surface,zz),CosmicFloraBlocks.COSMIC_SAND.get().defaultBlockState(),2);
                    continue;
                }
                int original=world.getHeight(Heightmap.Types.WORLD_SURFACE_WG,xx,zz)-1;
                int cut=Math.max(1,(int)Math.round((1.0-dist)*depth));
                for(int dy=0;dy<cut;dy++){
                    world.setBlock(new BlockPos(xx,original-dy,zz),Blocks.AIR.defaultBlockState(),2);
                }
                world.setBlock(new BlockPos(xx,original-cut,zz),CosmicFloraBlocks.COSMIC_SAND.get().defaultBlockState(),2);
                if(r.nextInt(33)==0)world.setBlock(new BlockPos(xx,original-cut+1,zz),Blocks.GLASS.defaultBlockState(),2);
            }
            if(r.nextInt(5)==0){
                BlockState ore = switch(r.nextInt(3)) {
                    case 0 -> ModBlocks.AXOLITE_ORE.get().defaultBlockState();
                    case 1 -> Blocks.DIAMOND_ORE.defaultBlockState();
                    default -> Blocks.EMERALD_ORE.defaultBlockState();
                };
                int yy=world.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z)-2;
                for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)
                    for(int dy=-1;dy<=1;dy++)if(dx*dx+dy*dy+dz*dz<=2)
                        world.setBlock(new BlockPos(x+dx,yy+dy,z+dz),ore,2);
            }
        }
        // Broad, continuous seed-specific ecological regions, independent of chunk order.
        double region=Math.sin((startX+phaseX)*.014)*Math.cos((startZ+phaseZ)*.016)
                +.30*Math.sin((startX+phaseX)*.037+(startZ+phaseZ)*.023);
        int zone=region<-.53?0:region<-.10?1:region<.28?2:region<.65?3:4;
        if(crater&&zone!=0)zone=2;
        // 0 silent wastes; 1 meadows; 2 crater gardens; 3 lunar groves; 4 blossom woodland.
        int trees=(zone==3||zone==4)?3:zone==1?9:14;
        if(zone!=0&&r.nextInt(trees)==0){
            int x=startX+6+r.nextInt(4),z=startZ+6+r.nextInt(4);
            int y=world.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z);
            grow(world,new BlockPos(x,y,z),zone==3||(zone!=4&&r.nextBoolean()),r);
        }
        // Patchy coverage, including intentionally open lunar sand between clusters.
        int attempts=zone==0?2:zone==1?58:zone==2?49:zone==3?41:36;
        for(int i=0;i<attempts;i++){
            int x=startX+1+r.nextInt(14),z=startZ+1+r.nextInt(14);
            int y=world.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z);
            BlockPos at=new BlockPos(x,y,z);
            if(!world.getBlockState(at).isAir()||!world.getBlockState(at.below()).is(CosmicFloraBlocks.COSMIC_SAND.get()))continue;
            int roll=r.nextInt(100);
            if(zone==0&&roll>15)continue;
            if((zone==2||zone==3)&&roll<18){
                // Moss islands convert the natural sand surface. Keep other plants off moss until approved.
                world.setBlock(at.below(),CosmicFloraBlocks.COSMIC_MOSS.get().defaultBlockState(),2);
                if(r.nextBoolean())world.setBlock(at,CosmicFloraBlocks.COSMIC_MOSS_CARPET.get().defaultBlockState(),2);
            }else if((zone==2||zone==3)&&roll<36){
                int size=zone==2?1+r.nextInt(3):1;
                int width=size==3?2:1;boolean clear=true;
                for(int dx=0;dx<width;dx++)for(int dz=0;dz<width;dz++){
                    BlockPos p=at.offset(dx,0,dz);
                    if(!world.getBlockState(p.below()).is(CosmicFloraBlocks.COSMIC_SAND.get()))clear=false;
                    for(int dy=0;dy<=size;dy++)if(!world.getBlockState(p.above(dy)).isAir())clear=false;
                }
                if(clear)world.setBlock(at,(size==1?CosmicFloraBlocks.SMALL_LUNAR_CORAL:size==2?CosmicFloraBlocks.MEDIUM_LUNAR_CORAL:CosmicFloraBlocks.LARGE_LUNAR_CORAL).get().defaultBlockState(),2);
            }else if((zone==3||zone==2)&&roll<49){
                int height=1+r.nextInt(5);int space=0;
                while(space<height&&world.getBlockState(at.above(space)).isAir())space++;
                for(int n=0;n<space;n++)world.setBlock(at.above(n),n==space-1?CosmicFloraBlocks.ASTRAL_VINES.get().defaultBlockState().setValue(net.minecraft.world.level.block.GrowingPlantHeadBlock.AGE,r.nextInt(17)):CosmicFloraBlocks.ASTRAL_VINES_PLANT.get().defaultBlockState(),2);
            }else if(roll<60){
                world.setBlock(at,CosmicFloraBlocks.LUNAR_BLOSSOM.get().defaultBlockState(),2);
                world.scheduleTick(at,CosmicFloraBlocks.LUNAR_BLOSSOM.get(),20);
            }else if(roll<70&&world.getBlockState(at.above()).isAir()){
                net.minecraft.world.level.block.DoublePlantBlock.placeAt(world,CosmicFloraBlocks.PEARLESCENT_HIBISCUS.get().defaultBlockState(),at,2);
            }else if(roll<83){
                world.setBlock(at,(zone==2?CosmicFloraBlocks.ASTRAL_FERN:CosmicFloraBlocks.STARDUST_GRASS).get().defaultBlockState(),2);
            }else if(roll<92&&world.getBlockState(at.above()).isAir()){
                net.minecraft.world.level.block.DoublePlantBlock.placeAt(world,CosmicFloraBlocks.TALL_STARDUST_GRASS.get().defaultBlockState(),at,2);
            }else world.setBlock(at,(zone==2||zone==3?CosmicFloraBlocks.MOONCAP:CosmicFloraBlocks.STARDUST_GRASS).get().defaultBlockState(),2);
        }
        return true;
    }

    /** Persistent deterministic low-frequency elevations; no loaded-neighbor accesses. */
    private static long mix(long h){h=(h^(h>>>30))*0xbf58476d1ce4e5b9L;h=(h^(h>>>27))*0x94d049bb133111ebL;return h^(h>>>31);}
    private static void sculptLunarTerrain(WorldGenLevel world,int baseX,int baseZ,double phaseX,double phaseZ) {
        BlockState sandstone=CosmicFloraBlocks.get("cosmic_sandstone").get().defaultBlockState();
        BlockState sand=CosmicFloraBlocks.COSMIC_SAND.get().defaultBlockState();
        for(int lx=0;lx<16;lx++)for(int lz=0;lz<16;lz++) {
            int x=baseX+lx,z=baseZ+lz;
            double sx=x+phaseX,sz=z+phaseZ;
            double broad=11.0*Math.sin(sx*.011)*Math.cos(sz*.013);
            double hills=5.0*Math.cos(sx*.027+sz*.019)+3.6*Math.sin(sz*.036-sx*.021);
            double ripples=1.5*Math.sin(sx*.09+sz*.11);
            // Flat platform safety ring then a continuous terrain ramp outwards.
            double away=Math.max(Math.abs(x),Math.abs(z));
            double fade=Math.min(1.0,Math.max(0.0,(away-64.0)/64.0));
            int change=(int)Math.round((broad+hills+ripples)*fade);
            if(change==0)continue;
            int y=world.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z)-1;
            if(y<=world.getMinBuildHeight()+32 || y>=world.getMaxBuildHeight()-32)continue;
            if(change>0) {
                for(int t=1;t<=change;t++) world.setBlock(new BlockPos(x,y+t,z),
                        t==change?sand:sandstone,2);
                world.setBlock(new BlockPos(x,y,z),sandstone,2);
            } else {
                int target=y+change;
                for(int t=y;t>target;t++)world.setBlock(new BlockPos(x,t,z),Blocks.AIR.defaultBlockState(),2);
                world.setBlock(new BlockPos(x,target,z),sand,2);
            }
        }
    }

    private static void grow(WorldGenLevel world,BlockPos root,boolean moon,RandomSource r) {
        if (!world.getBlockState(root.below()).is(CosmicFloraBlocks.COSMIC_SAND.get()))return;
        String kind=moon ? "lunawood" : "star_speckled_blossom";
        int height=moon?5+r.nextInt(3):7+r.nextInt(4);
        BlockState log=CosmicFloraBlocks.get(kind+"_log").get().defaultBlockState();
        BlockState leaves=CosmicFloraBlocks.get(kind+"_leaves").get().defaultBlockState()
                .setValue(LeavesBlock.PERSISTENT,false);
        for(int i=0;i<height+2;i++)if(!world.getBlockState(root.above(i)).isAir())return;
        for(int i=0;i<height;i++)world.setBlock(root.above(i),log,2);
        if(!moon)for(Direction d:Direction.Plane.HORIZONTAL){
            int reach=1+r.nextInt(3), by=height-3+r.nextInt(2);
            for(int t=1;t<=reach;t++) {
                BlockPos branch=root.above(by+t/2).relative(d,t);
                if(world.getBlockState(branch).isAir())world.setBlock(branch,log.setValue(RotatedPillarBlock.AXIS,d.getAxis()),2);
            }
            canopy(world,root.above(by+1).relative(d,reach),2,leaves,r);
        }
        canopy(world,root.above(height),moon?3:4,leaves,r);
    }
    private static void canopy(WorldGenLevel world,BlockPos center,int radius,BlockState leaves,RandomSource r){
        for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++)for(int y=-2;y<=2;y++) {
            double d=(x*x+z*z)/(double)(radius*radius)+(y*y)/6.25;
            if(d>1 || (d>.8 && r.nextInt(3)==0))continue;
            BlockPos pos=center.offset(x,y,z);
            if(world.getBlockState(pos).isAir())world.setBlock(pos,leaves,2);
        }
    }
}
