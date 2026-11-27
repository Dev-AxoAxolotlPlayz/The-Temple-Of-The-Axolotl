package com.devaxo.templeoftheaxolotl.reef;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** Connected decorative aquarium: real bucket data, client-side fish display, no OowoO wiring. */
public final class AquariumBlock extends BaseEntityBlock {
    public static final MapCodec<AquariumBlock> CODEC = simpleCodec(AquariumBlock::new);
    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty WEST = BooleanProperty.create("west");
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    private static final VoxelShape FULL = Block.box(0,0,0,16,16,16);

    public AquariumBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(NORTH,false).setValue(SOUTH,false)
                .setValue(EAST,false).setValue(WEST,false).setValue(UP,false).setValue(DOWN,false));
    }
    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
        b.add(NORTH,SOUTH,EAST,WEST,UP,DOWN);
    }
    private static BooleanProperty face(Direction d) {return switch(d) {
        case NORTH -> NORTH; case SOUTH -> SOUTH; case EAST -> EAST;
        case WEST -> WEST; case UP -> UP; case DOWN -> DOWN;
    };}
    /** Two distinct registered blocks share the same glass-channel outer faces. */
    public static boolean connectable(BlockState state) {
        return state.getBlock() instanceof AquariumBlock || state.getBlock() instanceof AquariumCableBlock;
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState state=defaultBlockState();
        for(Direction d:Direction.values()) state=state.setValue(face(d),
                connectable(ctx.getLevel().getBlockState(ctx.getClickedPos().relative(d))));
        return state;
    }
    @Override protected BlockState updateShape(BlockState state,Direction direction,BlockState neighbor,
            LevelAccessor level,BlockPos pos,BlockPos neighborPos) {
        return state.setValue(face(direction),connectable(neighbor));
    }
    @Override protected boolean skipRendering(BlockState state,BlockState other,Direction direction) {
        return connectable(other) || super.skipRendering(state,other,direction);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level level,
            BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof AquariumBlockEntity aquarium)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        boolean fishBucket = AquariumBlockEntity.isFishBucket(stack);
        boolean emptyBucket = stack.is(Items.BUCKET);
        if (!fishBucket && !emptyBucket) return super.useItemOn(stack,state,level,pos,player,hand,hit);
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        if (fishBucket && aquarium.acceptFish(stack)) {
            // Mirror vanilla bucket semantics and preserve the original fish's item components.
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
                ItemStack empty=new ItemStack(Items.BUCKET);
                if (stack.isEmpty()) player.setItemInHand(hand,empty);
                else if (!player.getInventory().add(empty)) player.drop(empty,false);
            }
            return ItemInteractionResult.SUCCESS;
        }
        if (emptyBucket) {
            ItemStack stored=aquarium.removeFish();
            if (!stored.isEmpty()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                    if (stack.isEmpty()) player.setItemInHand(hand,stored);
                    else if (!player.getInventory().add(stored)) player.drop(stored,false);
                } else if (!player.getInventory().add(stored)) player.drop(stored,false);
                return ItemInteractionResult.SUCCESS;
            }
        }
        return ItemInteractionResult.FAIL;
    }
    @Override protected void onRemove(BlockState old,Level level,BlockPos pos,BlockState next,boolean moving) {
        if (old.getBlock()!=next.getBlock() && !level.isClientSide
                && level.getBlockEntity(pos) instanceof AquariumBlockEntity aquarium) {
            ItemStack bucket = aquarium.removeFish();
            if (!bucket.isEmpty()) Containers.dropItemStack(level,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,bucket);
        }
        super.onRemove(old,level,pos,next,moving);
    }
    @Override public RenderShape getRenderShape(BlockState state) {return RenderShape.MODEL;}
    @Override public VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext ctx){return FULL;}
    @Override public VoxelShape getCollisionShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext ctx){return FULL;}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type) {
        if(level.isClientSide)return null;
        return createTickerHelper(type,ReefBlockEntities.AQUARIUM_BLOCK.get(),AquariumBlockEntity::tick);
    }
    @Override @Nullable public BlockEntity newBlockEntity(BlockPos pos,BlockState state) {
        return new AquariumBlockEntity(pos,state);
    }
}
