package com.devaxo.templeoftheaxolotl.block;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
public final class CoralFaunaBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED=BlockStateProperties.WATERLOGGED;
    private final int size;
    private final boolean lunar;
    public boolean lunar(){return lunar;}
    public int size(){return size;}
    public static final MapCodec<CoralFaunaBlock> SMALL_CODEC=simpleCodec(p->new CoralFaunaBlock(p,1));
    public static final MapCodec<CoralFaunaBlock> MEDIUM_CODEC=simpleCodec(p->new CoralFaunaBlock(p,2));
    public static final MapCodec<CoralFaunaBlock> LARGE_CODEC=simpleCodec(p->new CoralFaunaBlock(p,3));
    public CoralFaunaBlock(Properties properties,int size){this(properties,size,false);}
    public CoralFaunaBlock(Properties properties,int size,boolean lunar){super(properties);this.size=size;this.lunar=lunar;
        registerDefaultState(stateDefinition.any().setValue(WATERLOGGED,!lunar));}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return size==1?SMALL_CODEC:size==2?MEDIUM_CODEC:LARGE_CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block,BlockState> b){b.add(WATERLOGGED);}
    @Override public RenderShape getRenderShape(BlockState state){return RenderShape.INVISIBLE;}
    @Override public @Nullable BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new CoralFaunaBlockEntity(pos,state);}
    // Only the root is a block. The full 1.5/2.5/3.5-block visual extent
    // is rendered by GeckoLib; no satellite "Coral Part" blocks can repaint
    // worldgen structures or accidentally draw missing-texture checkers.
    /** Only natural sand and actual vanilla coral *blocks* support these plants.
     *  This is shared with the worldgen placer so it cannot grow on gravel.
     */
    public static boolean validSubstrate(BlockState s) {
        return s.is(net.minecraft.world.level.block.Blocks.SAND)
                || s.is(net.minecraft.world.level.block.Blocks.RED_SAND)
                || s.is(net.minecraft.world.level.block.Blocks.BRAIN_CORAL_BLOCK)
                || s.is(net.minecraft.world.level.block.Blocks.BUBBLE_CORAL_BLOCK)
                || s.is(net.minecraft.world.level.block.Blocks.FIRE_CORAL_BLOCK)
                || s.is(net.minecraft.world.level.block.Blocks.HORN_CORAL_BLOCK)
                || s.is(net.minecraft.world.level.block.Blocks.TUBE_CORAL_BLOCK)
                || s.is(net.minecraft.world.level.block.Blocks.DEAD_BRAIN_CORAL_BLOCK)
                || s.is(net.minecraft.world.level.block.Blocks.DEAD_BUBBLE_CORAL_BLOCK)
                || s.is(net.minecraft.world.level.block.Blocks.DEAD_FIRE_CORAL_BLOCK)
                || s.is(net.minecraft.world.level.block.Blocks.DEAD_HORN_CORAL_BLOCK)
                || s.is(net.minecraft.world.level.block.Blocks.DEAD_TUBE_CORAL_BLOCK);
    }
    @Override public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockPos root=ctx.getClickedPos();
        int width=size==3?2:1;
        for(int x=0;x<width;x++)for(int z=0;z<width;z++) {
            BlockPos base=root.offset(x,0,z);
            BlockPos supportPos=base.below();
            BlockState support=ctx.getLevel().getBlockState(supportPos);
            if(lunar?!support.isCollisionShapeFullBlock(ctx.getLevel(),supportPos):!validSubstrate(support)) return null;
            // Visual-only geometry may overlap water but never solid structures.
            for(int y=0;y<size;y++) {
                if(x==0 && z==0 && y==0) continue;
                BlockState existing=ctx.getLevel().getBlockState(base.above(y));
                if(!existing.isAir() && !existing.is(net.minecraft.world.level.block.Blocks.WATER))return null;
            }
        }
        return defaultBlockState().setValue(WATERLOGGED,ctx.getLevel().getFluidState(root).getType()==Fluids.WATER);
    }
    @Override public net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(BlockState state,
            net.minecraft.world.level.BlockGetter level,BlockPos pos,
            net.minecraft.world.phys.shapes.CollisionContext context) {
        // Keep only the foot/base solid; never collide with decorative tendrils.
        return size==3?net.minecraft.world.level.block.Block.box(0,0,0,32,16,32):
                net.minecraft.world.level.block.Block.box(0,0,0,16,16,16);
    }
    @Override protected boolean canSurvive(BlockState state,net.minecraft.world.level.LevelReader level,BlockPos pos){
        if(!lunar)return super.canSurvive(state,level,pos);
        int width=size==3?2:1;
        for(int x=0;x<width;x++)for(int z=0;z<width;z++){
            BlockPos at=pos.offset(x,-1,z);if(!level.getBlockState(at).isCollisionShapeFullBlock(level,at))return false;
        }return true;
    }
    @Override protected FluidState getFluidState(BlockState state){return state.getValue(WATERLOGGED)?Fluids.WATER.getSource(false):super.getFluidState(state);}
    @Override protected BlockState updateShape(BlockState state,Direction direction,BlockState neighbor,LevelAccessor level,BlockPos pos,BlockPos neighborPos){
        if(lunar && direction==Direction.DOWN && !canSurvive(state,level,pos))return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        if(state.getValue(WATERLOGGED))level.scheduleTick(pos,Fluids.WATER,Fluids.WATER.getTickDelay(level));
        return super.updateShape(state,direction,neighbor,level,pos,neighborPos);
    }
}
