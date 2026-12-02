package com.devaxo.templeoftheaxolotl.cosmic;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.item.context.BlockPlaceContext;

/** Growth and placement are deliberately separate. Bone meal is an explicit override. */
public final class CosmicGardenPlants {
    private CosmicGardenPlants(){}
    public static final BooleanProperty OPEN=BooleanProperty.create("open");
    private static final TagKey<Block> MOSS_REPLACEABLE=TagKey.create(Registries.BLOCK,ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","cosmic_moss_replaceable"));
    public static boolean full(BlockState state,BlockGetter level,BlockPos pos){return state.isCollisionShapeFullBlock(level,pos);}
    public static boolean night(Level level){long time=Math.floorMod(level.getDayTime(),24000L);return level.dimensionType().hasSkyLight()&&time>=13000&&time<23000;}
    public static class Plant extends BushBlock {
        public static final MapCodec<Plant> CODEC=simpleCodec(Plant::new);
        public Plant(Properties p){super(p);}
        @Override protected MapCodec<? extends BushBlock> codec(){return CODEC;}
        @Override protected boolean mayPlaceOn(BlockState s,BlockGetter level,BlockPos pos){return full(s,level,pos);}
        @Override public VoxelShape getShape(BlockState s,BlockGetter level,BlockPos pos,CollisionContext c){return box(3,0,3,13,13,13);}
    }
    public static final class Grass extends Plant implements BonemealableBlock {
        public Grass(Properties p){super(p);}
        @Override protected void randomTick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){
            if(r.nextInt(12)==0&&l.getBlockState(p.below()).is(CosmicFloraBlocks.COSMIC_SAND.get())&&isValidBonemealTarget(l,p,s))performBonemeal(l,r,p,s);
        }
        @Override public boolean isValidBonemealTarget(LevelReader l,BlockPos p,BlockState s){return l.getBlockState(p.above()).isAir();}
        @Override public boolean isBonemealSuccess(Level l,RandomSource r,BlockPos p,BlockState s){return true;}
        @Override public void performBonemeal(ServerLevel l,RandomSource r,BlockPos p,BlockState s){
            if(isValidBonemealTarget(l,p,s))DoublePlantBlock.placeAt(l,CosmicFloraBlocks.TALL_STARDUST_GRASS.get().defaultBlockState(),p,Block.UPDATE_ALL);
        }
    }
    public static final class Blossom extends Plant {
        public Blossom(Properties p){super(p);registerDefaultState(defaultBlockState().setValue(OPEN,false));}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(OPEN);}
        @Override public BlockState getStateForPlacement(BlockPlaceContext ctx){return defaultBlockState().setValue(OPEN,night(ctx.getLevel()));}
        @Override protected void onPlace(BlockState s,Level level,BlockPos p,BlockState old,boolean moved){super.onPlace(s,level,p,old,moved);if(!level.isClientSide&&!old.is(this))level.scheduleTick(p,this,20);}
        @Override protected void tick(BlockState s,ServerLevel level,BlockPos p,RandomSource r){if(s.getValue(OPEN)!=night(level))level.setBlock(p,s.setValue(OPEN,night(level)),Block.UPDATE_CLIENTS);level.scheduleTick(p,this,40);}
        @Override protected void randomTick(BlockState s,ServerLevel level,BlockPos p,RandomSource r){tick(s,level,p,r);}
    }
    public static final class BlossomPot extends FlowerPotBlock {
        public BlossomPot(Properties p){super(()->(FlowerPotBlock)Blocks.FLOWER_POT,CosmicFloraBlocks.LUNAR_BLOSSOM,p);registerDefaultState(defaultBlockState().setValue(OPEN,false));}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(OPEN);}
        @Override protected void onPlace(BlockState s,Level level,BlockPos p,BlockState old,boolean moved){super.onPlace(s,level,p,old,moved);if(!level.isClientSide&&!old.is(this))level.scheduleTick(p,this,1);}
        @Override protected void tick(BlockState s,ServerLevel level,BlockPos p,RandomSource r){if(s.getValue(OPEN)!=night(level))level.setBlock(p,s.setValue(OPEN,night(level)),Block.UPDATE_CLIENTS);level.scheduleTick(p,this,40);}
        @Override protected void randomTick(BlockState s,ServerLevel level,BlockPos p,RandomSource r){tick(s,level,p,r);}
    }
    private static boolean vine(BlockState s){return s.is(CosmicFloraBlocks.ASTRAL_VINES.get())||s.is(CosmicFloraBlocks.ASTRAL_VINES_PLANT.get());}
    private static boolean vineSupport(LevelReader l,BlockPos p){BlockPos b=p.below();BlockState s=l.getBlockState(b);return vine(s)||full(s,l,b);}
    public static final class Vine extends TwistingVinesBlock {
        public Vine(Properties p){super(p);}
        @Override protected Block getBodyBlock(){return CosmicFloraBlocks.ASTRAL_VINES_PLANT.get();}
        @Override protected boolean canSurvive(BlockState s,LevelReader l,BlockPos p){return vineSupport(l,p);}
        @Override protected void randomTick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){
            BlockPos root=p.below();while(root.getY()>l.getMinBuildHeight()&&vine(l.getBlockState(root)))root=root.below();
            if(l.getBlockState(root).is(CosmicFloraBlocks.COSMIC_SAND.get()))super.randomTick(s,l,p,r);
        }
        @Override public boolean isValidBonemealTarget(LevelReader l,BlockPos p,BlockState s){return !isMaxAge(s)&&super.isValidBonemealTarget(l,p,s);}
        @Override public void performBonemeal(ServerLevel l,RandomSource r,BlockPos p,BlockState s){if(!isMaxAge(s))super.performBonemeal(l,r,p,s);}
    }
    public static final class VineBody extends TwistingVinesPlantBlock {
        public VineBody(Properties p){super(p);}
        @Override protected GrowingPlantHeadBlock getHeadBlock(){return CosmicFloraBlocks.ASTRAL_VINES.get();}
        @Override protected boolean canSurvive(BlockState s,LevelReader l,BlockPos p){return vineSupport(l,p);}
    }
    public static final class MossCarpet extends CarpetBlock {
        public MossCarpet(Properties p){super(p);}
        @Override protected boolean canSurvive(BlockState s,LevelReader l,BlockPos p){return full(l.getBlockState(p.below()),l,p.below());}
    }
    public static final class Moss extends Block implements BonemealableBlock {
        public Moss(Properties p){super(p);}
        @Override public boolean isValidBonemealTarget(LevelReader l,BlockPos p,BlockState s){return l.getBlockState(p.above()).isAir();}
        @Override public boolean isBonemealSuccess(Level l,RandomSource r,BlockPos p,BlockState s){return true;}
        @Override public void performBonemeal(ServerLevel l,RandomSource r,BlockPos p,BlockState s){
            int radius=2+r.nextInt(2);
            for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++){
                if(x*x+z*z>radius*radius+1||r.nextInt(5)==0)continue;
                for(int dy=1;dy>=-1;dy--){
                    BlockPos q=p.offset(x,dy,z);if(!l.hasChunk(q.getX() >> 4, q.getZ() >> 4)||!l.getBlockState(q.above()).isAir())continue;
                    BlockState base=l.getBlockState(q);
                    if(!base.is(MOSS_REPLACEABLE)&&!base.is(this))continue;
                    l.setBlock(q,defaultBlockState(),Block.UPDATE_ALL);
                    if(r.nextInt(3)==0)l.setBlock(q.above(),CosmicFloraBlocks.COSMIC_MOSS_CARPET.get().defaultBlockState(),Block.UPDATE_ALL);
                    else if(r.nextInt(5)==0)l.setBlock(q.above(),(r.nextBoolean()?CosmicFloraBlocks.STARDUST_GRASS:CosmicFloraBlocks.ASTRAL_FERN).get().defaultBlockState(),Block.UPDATE_ALL);
                    break;
                }
            }
        }
    }
}
