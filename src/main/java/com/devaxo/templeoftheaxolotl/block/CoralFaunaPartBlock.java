package com.devaxo.templeoftheaxolotl.block;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
/** Invisible non-colliding waterlogged occupancy parts for tall coral fauna. */
public final class CoralFaunaPartBlock extends Block implements SimpleWaterloggedBlock {
    public static final MapCodec<CoralFaunaPartBlock> CODEC=simpleCodec(CoralFaunaPartBlock::new);
    public static final IntegerProperty OX=IntegerProperty.create("offset_x",0,1);
    public static final IntegerProperty OY=IntegerProperty.create("offset_y",0,2);
    public static final IntegerProperty OZ=IntegerProperty.create("offset_z",0,1);
    public static final BooleanProperty WATERLOGGED=BlockStateProperties.WATERLOGGED;
    public CoralFaunaPartBlock(Properties p){super(p);registerDefaultState(stateDefinition.any()
      .setValue(OX,0).setValue(OY,0).setValue(OZ,0).setValue(WATERLOGGED,true));}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(OX,OY,OZ,WATERLOGGED);}
    @Override public BlockState playerWillDestroy(Level level,BlockPos pos,BlockState state,Player player){
        if(!level.isClientSide){
            BlockPos base=pos.offset(-state.getValue(OX),-state.getValue(OY),-state.getValue(OZ));
            if(level.getBlockState(base).getBlock() instanceof CoralFaunaBlock)
                level.destroyBlock(base,!player.isCreative());
        }
        return super.playerWillDestroy(level,pos,state,player);
    }
    @Override protected FluidState getFluidState(BlockState state){return state.getValue(WATERLOGGED)?Fluids.WATER.getSource(false):super.getFluidState(state);}
    @Override protected BlockState updateShape(BlockState state,Direction dir,BlockState next,LevelAccessor level,BlockPos pos,BlockPos other){
        if(state.getValue(WATERLOGGED))level.scheduleTick(pos,Fluids.WATER,Fluids.WATER.getTickDelay(level));
        return super.updateShape(state,dir,next,level,pos,other);
    }
}
