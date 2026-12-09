package com.devaxo.templeoftheaxolotl.palace;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Each cell carries its relative index. No entity, timer or per-frame renderer is needed. */
public final class PalaceCanvasBlock extends Block {
    public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty COLUMN=IntegerProperty.create("column",0,4), ROW=IntegerProperty.create("row",0,2);
    private final String artwork;
    private static final ThreadLocal<Boolean> REMOVING=ThreadLocal.withInitial(()->false);
    public PalaceCanvasBlock(String artwork,Properties properties){
        super(properties);this.artwork=artwork;
        registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(COLUMN,0).setValue(ROW,0));
    }
    public int width(){return artwork.equals("moonlit_axolotl_reefscape")?5:3;}
    public String artwork(){return artwork;}
    // For a north-facing canvas the viewer's right is west. Index 0 is the visual left.
    public static Direction right(Direction face){return face.getCounterClockWise();}
    public static BlockPos origin(BlockPos at,BlockState s){return at.relative(right(s.getValue(FACING)).getOpposite(),s.getValue(COLUMN)).below(s.getValue(ROW));}
    public BlockState tile(Direction facing,int x,int y){return defaultBlockState().setValue(FACING,facing).setValue(COLUMN,x).setValue(ROW,y);}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,COLUMN,ROW);}
    @Override public VoxelShape getShape(BlockState s,BlockGetter level,BlockPos p,CollisionContext ctx){return switch(s.getValue(FACING)){
        case NORTH->box(0,0,13,16,16,16);case SOUTH->box(0,0,0,16,16,3);
        case EAST->box(0,0,0,3,16,16);default->box(13,0,0,16,16,16);};}
    @Override public VoxelShape getCollisionShape(BlockState s,BlockGetter level,BlockPos p,CollisionContext ctx){return getShape(s,level,p,ctx);}
    @Override public BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override public BlockState mirror(BlockState s,net.minecraft.world.level.block.Mirror mirror){
        if(mirror==net.minecraft.world.level.block.Mirror.NONE)return s;
        return s.setValue(FACING,mirror.mirror(s.getValue(FACING))).setValue(COLUMN,Math.max(0,width()-1-s.getValue(COLUMN)));
    }
    @Override protected void onPlace(BlockState s,Level level,BlockPos pos,BlockState previous,boolean moving){
        super.onPlace(s,level,pos,previous,moving);
        if(!level.isClientSide&&!previous.is(this))level.scheduleTick(pos,this,2);
    }
    // A backing-wall change schedules validation after the complete placement transaction.
    @Override public BlockState updateShape(BlockState s,Direction dir,BlockState neighbor,LevelAccessor level,BlockPos pos,BlockPos other){
        if(dir==s.getValue(FACING).getOpposite() && !neighbor.isFaceSturdy(level,other,s.getValue(FACING)))level.scheduleTick(pos,this,1);
        return s;
    }
    @Override protected void tick(BlockState s,ServerLevel level,BlockPos p,RandomSource random){
        Direction facing=s.getValue(FACING);BlockPos back=p.relative(facing.getOpposite());
        if(!level.getBlockState(back).isFaceSturdy(level,back,facing)){level.destroyBlock(p,true);return;}
        BlockPos root=origin(p,s);
        for(int x=0;x<width();x++)for(int y=0;y<3;y++){
            BlockPos q=root.relative(right(facing),x).above(y);
            if(!level.hasChunk(q.getX() >> 4, q.getZ() >> 4)){level.scheduleTick(p,this,40);return;}
            if(!level.getBlockState(q).equals(tile(facing,x,y))){level.removeBlock(p,false);return;}
        }
    }
    @Override protected void onRemove(BlockState s,Level level,BlockPos p,BlockState replacement,boolean moving){
        super.onRemove(s,level,p,replacement,moving);
        if(level.isClientSide || replacement.is(this) || REMOVING.get())return;
        BlockPos root=origin(p,s);Direction face=s.getValue(FACING);
        if(level instanceof ServerLevel server)GalleryProgress.removed(server,root);
        REMOVING.set(true);
        try {
            for(int x=0;x<width();x++)for(int y=0;y<3;y++){
                BlockPos q=root.relative(right(face),x).above(y);
                if(q.equals(p))continue;
                BlockState other=level.getBlockState(q);
                if(other.is(this)&&other.getValue(FACING)==face&&other.getValue(COLUMN)==x&&other.getValue(ROW)==y)
                    level.setBlock(q,Blocks.AIR.defaultBlockState(),Block.UPDATE_ALL);
            }
        }finally{REMOVING.remove();}
    }
}
