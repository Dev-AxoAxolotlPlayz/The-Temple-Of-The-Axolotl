package com.devaxo.templeoftheaxolotl.palace;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** The visible shape, collision, and placement all use the same exact orientation. */
public final class PalaceShapeBlocks {
    private PalaceShapeBlocks() {}
    public static class VerticalSlab extends Block implements SimpleWaterloggedBlock {
        public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
        public static final BooleanProperty DOUBLE = BooleanProperty.create("double");
        public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
        public VerticalSlab(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(DOUBLE, false).setValue(WATERLOGGED, false));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) { builder.add(FACING, DOUBLE, WATERLOGGED); }
        private static final VoxelShape N = Block.box(0,0,0,16,16,8);
        private static final VoxelShape S = Block.box(0,0,8,16,16,16);
        private static final VoxelShape E = Block.box(8,0,0,16,16,16);
        private static final VoxelShape W = Block.box(0,0,0,8,16,16);
        @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            if (state.getValue(DOUBLE)) return Shapes.block();
            return switch (state.getValue(FACING)) { case NORTH -> N; case SOUTH -> S; case EAST -> E; default -> W; };
        }
        @Override public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext ctx) {return getShape(state,world,pos,ctx);}
        @Override public boolean canBeReplaced(BlockState state, BlockPlaceContext ctx) {return !state.getValue(DOUBLE) && ctx.getItemInHand().is(asItem());}
        @Nullable @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            BlockPos pos=ctx.getClickedPos();BlockState old=ctx.getLevel().getBlockState(pos);
            if(old.is(this)) return old.setValue(DOUBLE,true).setValue(WATERLOGGED,false);
            double x=ctx.getClickLocation().x-pos.getX()-0.5;double z=ctx.getClickLocation().z-pos.getZ()-0.5;
            Direction d = Math.abs(x)>Math.abs(z) ? (x>0?Direction.EAST:Direction.WEST) : (z>0?Direction.SOUTH:Direction.NORTH);
            return defaultBlockState().setValue(FACING,d).setValue(WATERLOGGED,ctx.getLevel().getFluidState(pos).getType()==Fluids.WATER);
        }
        @Override public FluidState getFluidState(BlockState state) {return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);}
        @Override public BlockState updateShape(BlockState state, Direction dir, BlockState other, LevelAccessor world, BlockPos pos, BlockPos otherPos){
            if(state.getValue(WATERLOGGED))world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));return super.updateShape(state,dir,other,world,pos,otherPos);
        }
        @Override public BlockState rotate(BlockState state, net.minecraft.world.level.block.Rotation rotation){return state.setValue(FACING,rotation.rotate(state.getValue(FACING)));}
        @Override public BlockState mirror(BlockState state,net.minecraft.world.level.block.Mirror mirror){return rotate(state,mirror.getRotation(state.getValue(FACING)));}
    }
    public static class VerticalStairs extends Block implements SimpleWaterloggedBlock {
        public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
        public static final BooleanProperty RIGHT=BooleanProperty.create("right");
        public static final EnumProperty<StairsShape> SHAPE=BlockStateProperties.STAIRS_SHAPE;
        public static final BooleanProperty WATERLOGGED=BlockStateProperties.WATERLOGGED;
        public VerticalStairs(BlockBehaviour.Properties props){super(props);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(RIGHT,false).setValue(SHAPE,StairsShape.STRAIGHT).setValue(WATERLOGGED,false));}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,RIGHT,SHAPE,WATERLOGGED);}
        @Override public VoxelShape getShape(BlockState state,BlockGetter world,BlockPos pos,CollisionContext ctx){
            boolean right=state.getValue(RIGHT);StairsShape shape=state.getValue(SHAPE);
            boolean[] q=new boolean[4];
            if(shape==StairsShape.STRAIGHT){q[0]=true;q[1]=true;q[right?3:2]=true;}
            else if(shape==StairsShape.INNER_LEFT||shape==StairsShape.INNER_RIGHT){q[0]=q[1]=q[2]=q[3]=true;}
            else q[right?1:0]=true;
            VoxelShape result=Shapes.empty();int turns=switch(state.getValue(FACING)){case EAST->1;case SOUTH->2;case WEST->3;default->0;};
            for(int i=0;i<4;i++)if(q[i]){
                int x=i%2,z=i/2;for(int j=0;j<turns;j++){int tmp=x;x=1-z;z=tmp;}
                result=Shapes.or(result,Block.box(x*8,0,z*8,(x+1)*8,16,(z+1)*8));
            }
            return result;
        }
        @Override public VoxelShape getCollisionShape(BlockState s,BlockGetter world,BlockPos p,CollisionContext c){return getShape(s,world,p,c);}
        @Nullable @Override public BlockState getStateForPlacement(BlockPlaceContext ctx){
            Direction face=ctx.getClickedFace();Direction facing=face.getAxis().isHorizontal()?face:ctx.getHorizontalDirection().getOpposite();
            BlockPos pos=ctx.getClickedPos();double x=ctx.getClickLocation().x-pos.getX()-0.5;double z=ctx.getClickLocation().z-pos.getZ()-0.5;
            boolean right= facing==Direction.NORTH?x>0:facing==Direction.SOUTH?x<0:facing==Direction.EAST?z>0:z<0;
            BlockState s=defaultBlockState().setValue(FACING,facing).setValue(RIGHT,right).setValue(WATERLOGGED,ctx.getLevel().getFluidState(pos).getType()==Fluids.WATER);
            return s.setValue(SHAPE,corner(s,ctx.getLevel(),pos));
        }
        private StairsShape corner(BlockState s,BlockGetter world,BlockPos pos){
            Direction dir=s.getValue(FACING);
            BlockState front=world.getBlockState(pos.relative(dir));
            if(front.is(this) && front.getValue(FACING).getAxis()!=dir.getAxis() && front.getValue(RIGHT)==s.getValue(RIGHT)){
                return front.getValue(FACING)==dir.getClockWise()?StairsShape.OUTER_RIGHT:StairsShape.OUTER_LEFT;
            }
            BlockState back=world.getBlockState(pos.relative(dir.getOpposite()));
            if(back.is(this)&&back.getValue(FACING).getAxis()!=dir.getAxis() && back.getValue(RIGHT)==s.getValue(RIGHT)){
                return back.getValue(FACING)==dir.getClockWise()?StairsShape.INNER_RIGHT:StairsShape.INNER_LEFT;
            }
            return StairsShape.STRAIGHT;
        }
        @Override public BlockState updateShape(BlockState s,Direction dir,BlockState other,LevelAccessor world,BlockPos p,BlockPos pOther){
            if(s.getValue(WATERLOGGED))world.scheduleTick(p,Fluids.WATER,Fluids.WATER.getTickDelay(world));
            return dir.getAxis().isHorizontal()?s.setValue(SHAPE,corner(s,world,p)):super.updateShape(s,dir,other,world,p,pOther);
        }
        @Override public FluidState getFluidState(BlockState state){return state.getValue(WATERLOGGED)?Fluids.WATER.getSource(false):super.getFluidState(state);}
        @Override public BlockState rotate(BlockState s,net.minecraft.world.level.block.Rotation rot){return s.setValue(FACING,rot.rotate(s.getValue(FACING)));}
        @Override public BlockState mirror(BlockState s,net.minecraft.world.level.block.Mirror mirror){return s.setValue(FACING,mirror.mirror(s.getValue(FACING))).setValue(RIGHT,!s.getValue(RIGHT));}
    }
}
