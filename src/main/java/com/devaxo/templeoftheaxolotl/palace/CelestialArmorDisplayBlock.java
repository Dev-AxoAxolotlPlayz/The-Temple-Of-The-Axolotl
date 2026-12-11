package com.devaxo.templeoftheaxolotl.palace;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
public final class CelestialArmorDisplayBlock extends BaseEntityBlock {
 public static final MapCodec<CelestialArmorDisplayBlock> CODEC=simpleCodec(CelestialArmorDisplayBlock::new);
 public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
 public static final BooleanProperty UPPER=BooleanProperty.create("upper"), FULL=BooleanProperty.create("full"), GLASS=BooleanProperty.create("glass"), POWERED=BlockStateProperties.POWERED;
 public CelestialArmorDisplayBlock(BlockBehaviour.Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(UPPER,false).setValue(FULL,false).setValue(GLASS,false).setValue(POWERED,false));}
 @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState>b){b.add(FACING,UPPER,FULL,GLASS,POWERED);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite()).setValue(POWERED,c.getLevel().hasNeighborSignal(c.getClickedPos()));}
 @Override public BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
 @Override public BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(FACING)));}
 @Override public RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return s.getValue(UPPER)?null:new CelestialArmorDisplayEntity(p,s);}
 private static BlockPos root(BlockPos p,BlockState s){return s.getValue(UPPER)?p.below():p;}
 private static boolean ownedUpper(Level l,BlockPos p){var s=l.getBlockState(p.above());return s.is(PalaceArmory.BLOCK.get())&&s.getValue(UPPER);}
 public static boolean setMode(Level l,BlockPos p,boolean full,boolean glass){var s=l.getBlockState(p);if(!s.is(PalaceArmory.BLOCK.get())||s.getValue(UPPER))return false;boolean upper=full||glass;
  if(upper&&!ownedUpper(l,p)&&(!l.getBlockState(p.above()).isAir()||p.getY()+1>=l.getMaxBuildHeight()||!l.getWorldBorder().isWithinBounds(p.above())))return false;
  // Prevent expansion trapping a player or mob above the display.
  if(upper&&!ownedUpper(l,p)&&!l.getEntities(null,new net.minecraft.world.phys.AABB(p.above())).isEmpty())return false;
  var next=s.setValue(FULL,full).setValue(GLASS,glass);l.setBlock(p,next,3);if(upper)l.setBlock(p.above(),next.setValue(UPPER,true),3);else if(ownedUpper(l,p))l.setBlock(p.above(),Blocks.AIR.defaultBlockState(),3);return true;}
 @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){var r=root(p,s);if(player instanceof ServerPlayer server&&l.getBlockEntity(r) instanceof CelestialArmorDisplayEntity){var state=l.getBlockState(r);if(player.isShiftKeyDown()){if(!setMode(l,r,state.getValue(FULL),!state.getValue(GLASS)))server.displayClientMessage(Component.literal("Clear space above the display."),true);}else server.openMenu(new SimpleMenuProvider((id,inv,who)->new CelestialArmorDisplayMenu(id,inv,ContainerLevelAccess.create(l,r),r),Component.translatable("container.temple_of_the_axolotl.celestial_armor_display")),b->b.writeBlockPos(r));}return InteractionResult.sidedSuccess(l.isClientSide);}
 @Override protected void neighborChanged(BlockState s,Level l,BlockPos p,Block b,BlockPos from,boolean moving){if(l.isClientSide)return;BlockPos r=root(p,s);var state=l.getBlockState(r);if(!state.is(this)||state.getValue(UPPER))return;boolean powered=l.hasNeighborSignal(r)||(ownedUpper(l,r)&&l.hasNeighborSignal(r.above()));if(powered==state.getValue(POWERED))return;l.setBlock(r,state.setValue(POWERED,powered),2);if(powered)setMode(l,r,!state.getValue(FULL),state.getValue(GLASS));}
 @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return Shapes.block();}
 @Override public VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return s.getValue(GLASS)?Shapes.block():Block.box(1,0,1,15,16,15);}
 @Override public BlockState playerWillDestroy(Level l,BlockPos p,BlockState s,Player player){if(!l.isClientSide&&s.getValue(UPPER)&&player.isCreative()&&l.getBlockState(p.below()).is(this))l.destroyBlock(p.below(),false);return super.playerWillDestroy(l,p,s,player);}
 private static final ThreadLocal<Boolean> cleaning=ThreadLocal.withInitial(()->false);
 @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moved){if(!s.is(next.getBlock())&&!l.isClientSide&&!cleaning.get()){
   if(s.getValue(UPPER)){var root=p.below();var base=l.getBlockState(root);if(base.is(this)&&!base.getValue(UPPER)&&(base.getValue(FULL)||base.getValue(GLASS))){ // Manual shrink already cleared flags, so only genuine damage reaches here.
    l.destroyBlock(root,true);
   }}else {cleaning.set(true);try{if(l.getBlockEntity(p) instanceof CelestialArmorDisplayEntity be)Containers.dropContents(l,p,be.inventory());if(ownedUpper(l,p))l.setBlock(p.above(),Blocks.AIR.defaultBlockState(),3);}finally{cleaning.set(false);}}
  }super.onRemove(s,l,p,next,moved);}
}