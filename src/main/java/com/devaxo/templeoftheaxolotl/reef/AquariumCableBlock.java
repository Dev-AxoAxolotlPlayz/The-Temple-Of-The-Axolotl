package com.devaxo.templeoftheaxolotl.reef;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** Solid 16x16 aquarium sections. Visual sides merge; collision never shrinks. */
public final class AquariumCableBlock extends BaseEntityBlock {
    public static final MapCodec<AquariumCableBlock> CODEC = simpleCodec(AquariumCableBlock::new);
    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty WEST = BooleanProperty.create("west");
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final BooleanProperty OVERLOADED = BooleanProperty.create("overloaded");
    private static final VoxelShape FULL = Block.box(0,0,0,16,16,16);
    public AquariumCableBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(NORTH,false).setValue(SOUTH,false)
            .setValue(EAST,false).setValue(WEST,false).setValue(UP,false).setValue(DOWN,false)
            .setValue(ACTIVE,false).setValue(OVERLOADED,false));
    }
    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) {
        builder.add(NORTH,SOUTH,EAST,WEST,UP,DOWN,ACTIVE,OVERLOADED);
    }
    public static BooleanProperty face(Direction d) { return switch(d) {
        case NORTH -> NORTH; case SOUTH -> SOUTH; case EAST -> EAST;
        case WEST -> WEST; case UP -> UP; case DOWN -> DOWN;
    }; }
    private static boolean cable(LevelAccessor level,BlockPos pos) {
        return AquariumBlock.connectable(level.getBlockState(pos));
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState state=defaultBlockState();
        for(Direction d:Direction.values()) state=state.setValue(face(d),cable(ctx.getLevel(),ctx.getClickedPos().relative(d)));
        return state;
    }
    @Override protected BlockState updateShape(BlockState state,Direction direction,BlockState neighbor,
            LevelAccessor level,BlockPos pos,BlockPos neighborPos) {
        return state.setValue(face(direction),AquariumBlock.connectable(neighbor));
    }
    @Override protected boolean skipRendering(BlockState state,BlockState neighbor,Direction side) {
        return AquariumBlock.connectable(neighbor) || super.skipRendering(state,neighbor,side);
    }
    @Override public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T>
            getTicker(net.minecraft.world.level.Level level,BlockState state,
                      net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        if(level.isClientSide)return null;
        return createTickerHelper(type,ReefBlockEntities.AQUARIUM_CABLE.get(),
            (l,p,st,e)->{
                if(l.getGameTime()%60L != Math.floorMod(p.asLong(),60L))return;
                if(!st.getValue(ACTIVE) && !st.getValue(OVERLOADED))return;
                if(!(l instanceof net.minecraft.server.level.ServerLevel server))return;
                boolean powered=false, overloaded=false;
                for(BlockPos c:OowooAquariumNetwork.controllersForCable(server,p)){
                    if(server.getBlockEntity(c) instanceof OowooConduitBlockEntity source){
                        if(source.isPowered()) powered=true;
                        if(source.isOverloaded()) overloaded=true;
                    }
                }
                if(!powered && !overloaded){
                    l.setBlock(p,st.setValue(ACTIVE,false).setValue(OVERLOADED,false),3);
                    e.setHopDistance(0);
                }
            });
    }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,
            net.minecraft.world.phys.shapes.CollisionContext context) {return FULL;}
    @Override public VoxelShape getCollisionShape(BlockState state,BlockGetter level,BlockPos pos,
            net.minecraft.world.phys.shapes.CollisionContext context) {return FULL;}
    @Override @Nullable public BlockEntity newBlockEntity(BlockPos pos,BlockState state) {
        return new AquariumCableBlockEntity(pos,state);
    }
}
