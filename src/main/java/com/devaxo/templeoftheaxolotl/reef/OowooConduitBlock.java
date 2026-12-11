package com.devaxo.templeoftheaxolotl.reef;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionResult;
import org.jetbrains.annotations.Nullable;
public final class OowooConduitBlock extends BaseEntityBlock {
 public static final BooleanProperty ACTIVE=BooleanProperty.create("active"), DOCKED=BooleanProperty.create("docked"), TANK=BooleanProperty.create("tank");
 public static final IntegerProperty PART=IntegerProperty.create("part",0,11);
 public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
 public static final MapCodec<OowooConduitBlock> CODEC=simpleCodec(OowooConduitBlock::new);
 public OowooConduitBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(ACTIVE,false).setValue(DOCKED,false).setValue(TANK,false).setValue(PART,0));}
 @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState>b){b.add(FACING,ACTIVE,DOCKED,TANK,PART);}
 public static BlockPos offset(int i){return new BlockPos(i%2,i/4,(i/2)%2);}
 public static BlockPos root(BlockPos p,BlockState s){return s.getBlock() instanceof OowooConduitBlock&&s.getValue(TANK)?p.subtract(offset(s.getValue(PART))):p;}
 public static boolean canExpand(Level l,BlockPos p){for(int i=1;i<12;i++){var q=p.offset(offset(i));if(q.getY()>=l.getMaxBuildHeight()||!l.getWorldBorder().isWithinBounds(q)||!l.hasChunk(q.getX()>>4,q.getZ()>>4)||!l.getBlockState(q).isAir()||!l.getEntities(null,new net.minecraft.world.phys.AABB(q)).isEmpty())return false;}return true;}
 public static boolean expand(Level l,BlockPos p,BlockState s){if(!canExpand(l,p))return false;l.setBlock(p,s.setValue(TANK,true).setValue(PART,0),3);for(int i=1;i<12;i++)l.setBlock(p.offset(offset(i)),s.setValue(TANK,true).setValue(PART,i),3);return true;}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){return canExpand(c.getLevel(),c.getClickedPos())?defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite()).setValue(TANK,true):null;}
 @Override public void setPlacedBy(Level l,BlockPos p,BlockState s,LivingEntity e,ItemStack stack){super.setPlacedBy(l,p,s,e,stack);if(!l.isClientSide&&!expand(l,p,s))l.setBlock(p,s.setValue(TANK,false),3);}
 @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){var root=root(p,s);if(player instanceof net.minecraft.server.level.ServerPlayer owner&&l.getBlockEntity(root) instanceof OowooConduitBlockEntity c)owner.openMenu(new net.minecraft.world.SimpleMenuProvider((id,inv,who)->new OowooConduitMenu(id,inv,c,owner),net.minecraft.network.chat.Component.literal("OowoO Conduit")),buf->buf.writeBlockPos(root));return InteractionResult.sidedSuccess(l.isClientSide);}
 @Override public RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return getCollisionShape(s,l,p,c);}
 @Override public VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){if(!s.getValue(TANK))return s.getValue(DOCKED)?Block.box(0,0,0,16,3,16):Shapes.block();int i=s.getValue(PART),x=i%2,z=i/2%2,y=i/4;VoxelShape shell=Shapes.or(Block.box(x==0?0:14,0,0,x==0?2:16,16,16),Block.box(0,0,z==0?0:14,16,16,z==0?2:16));if(y==0)shell=Shapes.or(shell,Block.box(0,0,0,16,3,16));if(y==2)shell=Shapes.or(shell,Block.box(0,14,0,16,16,16));return shell;}
 @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState s,BlockEntityType<T> t){return l.isClientSide||s.getValue(PART)!=0?null:createTickerHelper(t,ReefBlockEntities.CONDUIT.get(),OowooConduitBlockEntity::serverTick);}
 @Override @Nullable public BlockEntity newBlockEntity(BlockPos p,BlockState s){return s.getValue(PART)==0?new OowooConduitBlockEntity(p,s):null;}
 private static boolean loaded(Level l,BlockPos p){return l.hasChunk(p.getX()>>4,p.getZ()>>4);}
 @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moved){super.onPlace(s,l,p,old,moved);if(!l.isClientSide&&s.getValue(TANK))l.scheduleTick(p,this,40);}
 @Override protected void tick(BlockState s,net.minecraft.server.level.ServerLevel l,BlockPos p,net.minecraft.util.RandomSource rng){
  if(!s.getValue(TANK))return;BlockPos r=root(p,s);if(loaded(l,r)){
   BlockState rs=l.getBlockState(r);
   if(!rs.is(this)||!rs.getValue(TANK)||rs.getValue(PART)!=0){l.setBlock(p,Blocks.AIR.defaultBlockState(),3);return;}
   if(s.getValue(PART)==0)for(int i=1;i<12;i++){var q=r.offset(offset(i));if(!loaded(l,q))continue;var part=l.getBlockState(q);if(!part.is(this)||!part.getValue(TANK)||part.getValue(PART)!=i){l.destroyBlock(r,true);return;}}
  }
  l.scheduleTick(p,this,40);
 }
 private static final ThreadLocal<Boolean> dismantling=ThreadLocal.withInitial(()->false);
 private static final ThreadLocal<Boolean> creativeBreak=ThreadLocal.withInitial(()->false);
 @Override public BlockState playerWillDestroy(Level l,BlockPos p,BlockState s,Player player){
  if(!l.isClientSide&&s.getValue(TANK)&&s.getValue(PART)!=0&&player.isCreative()){
   var r=root(p,s);if(loaded(l,r)&&l.getBlockState(r).is(this)){creativeBreak.set(true);try{l.destroyBlock(r,false);}finally{creativeBreak.set(false);}}
  }return super.playerWillDestroy(l,p,s,player);
 }
 @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){
  if(!s.is(next.getBlock())&&!l.isClientSide&&!dismantling.get()){
   BlockPos root=root(p,s);dismantling.set(true);try{
    if(loaded(l,root)&&l.getBlockEntity(root) instanceof OowooConduitBlockEntity c)c.releaseOnBreak();
    if(s.getValue(TANK)){for(int i=1;i<12;i++){var q=root.offset(offset(i));if(!q.equals(p)&&l.hasChunk(q.getX()>>4,q.getZ()>>4)){var part=l.getBlockState(q);if(part.is(this)&&part.getValue(TANK)&&part.getValue(PART)==i)l.setBlock(q,Blocks.AIR.defaultBlockState(),3);}}
    if(!root.equals(p)&&loaded(l,root)&&l.getBlockState(root).is(this))l.destroyBlock(root,!creativeBreak.get());}
   }finally{dismantling.set(false);}
  }super.onRemove(s,l,p,next,moving);
 }
}