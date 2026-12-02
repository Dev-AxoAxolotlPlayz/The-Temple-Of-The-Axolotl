package com.devaxo.templeoftheaxolotl.cosmic;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;

/** Bounded, reproducible small azalea and spreading cherry growth. Never force-loads chunks. */
public final class CosmicTrees {
    private CosmicTrees() {}
    public static boolean grow(ServerLevel world,BlockPos root,boolean lunar,RandomSource r) {
        int height=lunar? 5+r.nextInt(3) : 7+r.nextInt(4);
        int radius=lunar? 3 : 4;
        if(root.getY()+height+4>=world.getMaxBuildHeight()) return false;
        // Check the whole growth footprint without loading/generating missing chunks.
        // LevelReader.hasChunksAt is deprecated in 1.21.1; ChunkSource.hasChunk is not.
        int minChunkX = (root.getX() - radius - 2) >> 4;
        int maxChunkX = (root.getX() + radius + 2) >> 4;
        int minChunkZ = (root.getZ() - radius - 2) >> 4;
        int maxChunkZ = (root.getZ() + radius + 2) >> 4;
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!world.getChunkSource().hasChunk(cx, cz)) return false;
            }
        }
        for(int dy=0;dy<height+3;dy++) for(int dx=-radius;dx<=radius;dx++) for(int dz=-radius;dz<=radius;dz++) {
            if(dy < height-2 && (dx!=0 || dz!=0)) continue;
            if(dx*dx+dz*dz > (radius+1)*(radius+1)) continue;
            BlockState st=world.getBlockState(root.offset(dx,dy,dz));
            if(!st.isAir() && !st.is(Blocks.SHORT_GRASS) && !st.is(Blocks.TALL_GRASS)
                    && !st.is(Blocks.SNOW) && !st.is(CosmicFloraBlocks.get(lunar?"lunawood_sapling":"star_speckled_blossom_sapling").get())) return false;
        }
        String family=lunar?"lunawood":"star_speckled_blossom";
        BlockState log=CosmicFloraBlocks.get(family+"_log").get().defaultBlockState();
        BlockState leaves=CosmicFloraBlocks.get(family+"_leaves").get().defaultBlockState()
                .setValue(LeavesBlock.PERSISTENT,false).setValue(LeavesBlock.DISTANCE,1);
        for(int y=0;y<height;y++) world.setBlock(root.above(y),log,3);
        if(!lunar) {
            // Loose cherry silhouette with swept side boughs.
            for(Direction d: Direction.Plane.HORIZONTAL) {
                int reach=2+r.nextInt(2);
                int y=height-3+r.nextInt(2);
                for(int a=1;a<=reach;a++) {
                    BlockPos branch=root.above(y+a/2).relative(d,a);
                    world.setBlock(branch,log.setValue(RotatedPillarBlock.AXIS,d.getAxis()),3);
                }
                sphere(world,root.above(y+reach/2).relative(d,reach),2,leaves,r);
            }
            sphere(world,root.above(height),4,leaves,r);
        } else {
            sphere(world,root.above(height),3,leaves,r);
            sphere(world,root.above(height-1),2,leaves,r);
        }
        return true;
    }
    private static void sphere(ServerLevel world,BlockPos c,int radius,BlockState leaf,RandomSource r){
        for(int x=-radius;x<=radius;x++) for(int y=-2;y<=2;y++) for(int z=-radius;z<=radius;z++) {
            double d=(x*x+z*z)/(double)(radius*radius)+y*y/6.25;
            if(d>1.05 || (d>.78 && r.nextFloat()<.28)) continue;
            BlockPos p=c.offset(x,y,z);
            if(world.getBlockState(p).isAir() || world.getBlockState(p).is(Blocks.SHORT_GRASS))
                world.setBlock(p,leaf,3);
        }
    }
}
