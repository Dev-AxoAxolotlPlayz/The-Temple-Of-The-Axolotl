package com.devaxo.templeoftheaxolotl.furnace;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
public class OowooFurnaceBlock extends BaseEntityBlock {
 public static final MapCodec<OowooFurnaceBlock> CODEC=simpleCodec(OowooFurnaceBlock::new);
 public static final DirectionProperty FACING=HorizontalDirectionalBlock.FACING;
 public OowooFurnaceBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH));}
 @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
 @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
 @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new OowooFurnaceEntity(pos,state);}
 @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
  if(!level.isClientSide && player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof OowooFurnaceEntity be)sp.openMenu(be,buf->{buf.writeBlockPos(pos);buf.writeBoolean(false);});
  return InteractionResult.sidedSuccess(level.isClientSide);
 }
 @Override @Nullable public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return level.isClientSide?null:createTickerHelper(type,FurnaceRegistries.FURNACE.get(),OowooFurnaceEntity::tick);}
 @Override public void setPlacedBy(Level l,BlockPos pos,BlockState state,net.minecraft.world.entity.LivingEntity placer,net.minecraft.world.item.ItemStack stack){super.setPlacedBy(l,pos,state,placer,stack);if(!l.isClientSide&&l.getBlockEntity(pos) instanceof OowooFurnaceEntity be)be.setUpgrade(com.devaxo.templeoftheaxolotl.workstation.MachineUpgrade.tier(stack));}
 @Override protected void onRemove(BlockState old,Level level,BlockPos pos,BlockState next,boolean moving){
  if(!old.is(next.getBlock()) && level instanceof net.minecraft.server.level.ServerLevel server && level.getBlockEntity(pos) instanceof OowooFurnaceEntity be){Containers.dropContents(server,pos,be.items());be.dropStoredExperience(server);}
  super.onRemove(old,level,pos,next,moving);
 }
}
