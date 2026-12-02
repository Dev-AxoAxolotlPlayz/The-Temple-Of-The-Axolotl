package com.devaxo.templeoftheaxolotl.cosmic;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Cherry- or azalea-shaped custom trees; grows on grass, dirt, sand or cosmic sand. */
public final class CosmicSaplingBlock extends BushBlock implements BonemealableBlock {
    // Separate codecs preserve which tree a decoded sapling belongs to.
    // Same pattern as the mod's multi-variant CoralFaunaBlock codecs.
    public static final MapCodec<CosmicSaplingBlock> BLOSSOM_CODEC =
            simpleCodec(properties -> new CosmicSaplingBlock(false, properties));
    public static final MapCodec<CosmicSaplingBlock> LUNAWOOD_CODEC =
            simpleCodec(properties -> new CosmicSaplingBlock(true, properties));
    private final boolean lunar;

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return lunar ? LUNAWOOD_CODEC : BLOSSOM_CODEC;
    }
    public CosmicSaplingBlock(boolean lunar,Properties props) {super(props);this.lunar=lunar;}
    @Override protected boolean mayPlaceOn(BlockState below, BlockGetter level, BlockPos pos) {
        return below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.DIRT) || below.is(Blocks.SAND)
               
                || below.is(CosmicFloraBlocks.CELESTIAL_SAND.get())
                || below.is(CosmicFloraBlocks.COSMIC_SAND.get());
    }
    @Override public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader level,BlockPos pos,BlockState state) {return true;}
    @Override public boolean isBonemealSuccess(Level level, RandomSource random,BlockPos pos,BlockState state) {return random.nextFloat()<0.45f;}
    @Override public void performBonemeal(ServerLevel level,RandomSource random,BlockPos pos,BlockState state) {
        CosmicTrees.grow(level,pos,lunar,random);
    }
    @Override protected boolean isRandomlyTicking(BlockState state) {return true;}
    @Override protected void randomTick(BlockState state,ServerLevel level,BlockPos pos,RandomSource random) {
        if(level.getMaxLocalRawBrightness(pos.above())>=9 && random.nextInt(7)==0)
            CosmicTrees.grow(level,pos,lunar,random);
    }
}
