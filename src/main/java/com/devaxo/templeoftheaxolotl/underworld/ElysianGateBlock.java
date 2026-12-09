package com.devaxo.templeoftheaxolotl.underworld;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
/** One item, coordinated per-cell collision; all cells locate their bottom-centre controller. */
public final class ElysianGateBlock extends Block implements EntityBlock {
 public static final IntegerProperty PART=IntegerProperty.create("part",0,55), STEP=IntegerProperty.create("step",0,3);
 public static final BooleanProperty OPEN=BlockStateProperties.OPEN;
 public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
 private final int width,height;
 private final java.util.Map<BlockState,VoxelShape> shapes=new java.util.concurrent.ConcurrentHashMap<>();
 public int width(){return width;}
 @Override public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos p,BlockState s){return s.getValue(PART)==width/2?new ElysianGateEntity(p,s):null;}
 @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.INVISIBLE;}
 @Override public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level l,BlockState s,net.minecraft.world.level.block.entity.BlockEntityType<T> t){return l.isClientSide&&t==UnderworldBlocks.GATE_ENTITY.get()?(world,pos,state,be)->{if(be instanceof ElysianGateEntity g)g.clientTick();}:null;}
 private boolean powered(Level l,BlockPos p,Direction f){for(int i=0;i<width*height;i++)if(l.hasNeighborSignal(cell(p,f,i)))return true;return false;}
 @Override protected void neighborChanged(BlockState s,Level l,BlockPos p,Block source,BlockPos from,boolean moved){if(!(l instanceof ServerLevel sl)||CLEANING.get())return;BlockPos q=root(p,s);var a=l.getBlockState(q);if(!a.is(this)||canonical(l,q))return;boolean power=powered(l,q,a.getValue(FACING));if(power!=a.getValue(POWERED)){l.setBlock(q,a.setValue(POWERED,power),2);setOpen(sl,q,power);}}
 public static final BooleanProperty POWERED=BlockStateProperties.POWERED;
 public void repairCanonical(ServerLevel l,BlockPos p){var a=l.getBlockState(p);if(!a.is(this))return;Direction f=Direction.NORTH;boolean open=a.getValue(OPEN);int step=a.getValue(STEP);boolean changed=false;
 for(int i=0;i<width*height;i++){var q=cell(p,f,i);if(!l.hasChunk(q.getX()>>4,q.getZ()>>4))continue;var old=l.getBlockState(q);if(old.is(this)){if(old.getValue(PART)!=i||old.getValue(FACING)!=f||old.getValue(OPEN)!=open||old.getValue(STEP)!=step){l.setBlock(q,part(f,i,open).setValue(STEP,step),2);changed=true;}}else if(old.isAir()||old.canBeReplaced()){l.setBlock(q,part(f,i,open).setValue(STEP,step),2);changed=true;}}
 for(int dx=-3;dx<=3;dx++)for(int y=8;y<=84-p.getY();y++){var q=p.offset(dx,y,0);if(l.hasChunk(q.getX()>>4,q.getZ()>>4)&&l.getBlockState(q).isAir())l.setBlock(q,UnderworldBlocks.get((p.getZ()==240?"asphodel":p.getZ()==640?"mourning":p.getZ()==1040?"tartarus":"elysian")+(q.getY()>=83?"_wall_topper":"_wall_panel")).defaultBlockState(),2);}
 if(!(l.getBlockEntity(p) instanceof ElysianGateEntity))l.setBlockEntity(new ElysianGateEntity(p,l.getBlockState(p)));
 if(changed||step!=(open?3:0))l.scheduleTick(p,this,2);
 }
 private static final ThreadLocal<Boolean> CLEANING=ThreadLocal.withInitial(()->false);
 public ElysianGateBlock(int w,int h,Properties p){super(p);width=w;height=h;registerDefaultState(defaultBlockState().setValue(FACING,Direction.NORTH).setValue(PART,w/2).setValue(STEP,0).setValue(OPEN,false).setValue(POWERED,false));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(PART,STEP,OPEN,FACING,POWERED);}
 public BlockPos cell(BlockPos root,Direction face,int part){return root.relative(face.getClockWise(),part%width-width/2).above(part/width);}
 private BlockPos root(BlockPos p,BlockState s){int i=s.getValue(PART);return p.relative(s.getValue(FACING).getClockWise(),width/2-i%width).below(i/width);}
 public BlockState part(Direction f,int i,boolean open){return defaultBlockState().setValue(FACING,f).setValue(PART,i).setValue(OPEN,open).setValue(STEP,open?3:0);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){var l=c.getLevel();var p=c.getClickedPos();Direction f=c.getHorizontalDirection().getOpposite();for(int i=0;i<width*height;i++){var q=cell(p,f,i);if(q.getY()>=l.getMaxBuildHeight()||q.getY()<l.getMinBuildHeight()||!l.getBlockState(q).canBeReplaced())return null;}return part(f,width/2,false);}
 @Override public void setPlacedBy(Level l,BlockPos p,BlockState s,LivingEntity placer,ItemStack stack){if(l.isClientSide)return;for(int i=0;i<width*height;i++){var q=cell(p,s.getValue(FACING),i);if(!q.equals(p))l.setBlock(q,part(s.getValue(FACING),i,false),3);}if(l instanceof ServerLevel sl&&powered(l,p,s.getValue(FACING))){var a=l.getBlockState(p);l.setBlock(p,a.setValue(POWERED,true),2);setOpen(sl,p,true);}}
 private boolean canonical(Level l,BlockPos p){return width==7&&com.devaxo.templeoftheaxolotl.grave.LimboRecovery.isLimbo(l)&&UnderworldGeography.canonicalGate(p);}
 @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){var q=root(p,s);if(canonical(l,q))return InteractionResult.SUCCESS;if(l instanceof ServerLevel sl){var anchor=l.getBlockState(q);if(anchor.is(this)&&!anchor.getValue(POWERED)){setOpen(sl,q,!anchor.getValue(OPEN));}}return InteractionResult.sidedSuccess(l.isClientSide);}
 public void setOpen(ServerLevel l,BlockPos root,boolean open){var s=l.getBlockState(root);if(!s.is(this))return;Direction f=s.getValue(FACING);for(int i=0;i<width*height;i++){var q=cell(root,f,i);var st=l.getBlockState(q);if(st.is(this)&&st.getValue(PART)==i&&st.getValue(FACING)==f)l.setBlock(q,st.setValue(OPEN,open),2);}l.scheduleTick(root,this,2);}
 @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){if(s.getValue(PART)!=width/2)return;int old=s.getValue(STEP),goal=s.getValue(OPEN)?3:0;if(old==goal)return;int n=old+Integer.signum(goal-old);Direction f=s.getValue(FACING);for(int i=0;i<width*height;i++){var q=cell(p,f,i);var st=l.getBlockState(q);if(st.is(this)&&st.getValue(PART)==i&&st.getValue(FACING)==f)l.setBlock(q,st.setValue(STEP,n),2);}if(n!=goal)l.scheduleTick(p,this,3);}
 private boolean horizontal(BlockState s){return s.getValue(FACING).getAxis()==Direction.Axis.X;}
 private VoxelShape shape(BlockState s){return shapes.computeIfAbsent(s,this::computeShape);}
 private VoxelShape computeShape(BlockState s){int i=s.getValue(PART),col=i%width,row=i/width;if(i>=width*height)return Shapes.empty();boolean open=s.getValue(STEP)>0;boolean top=row==height-1;boolean edge=col==0||col==width-1;boolean gap=width==7?Math.abs(col-width/2)<s.getValue(STEP):open;
  if(width==7&&(top||edge)){if(top)return Shapes.block();}
  // The large gate keeps its solid architectural edge columns, plus swept leaf collision.
  // Per-cell conservative voxel approximation of the swept thin leaf. No static cabinet/frame in 3x3 doors.
  double angle=s.getValue(STEP)*Math.PI/6,hinge=width==7?1:0,span=(width-2*hinge)/2.0;
  VoxelShape result=width==7&&edge?Shapes.block():Shapes.empty();for(int side=0;side<2;side++)for(int j=0;j<(int)(span*16);j++){double along=(j+.5)/16.0,xx=side==0?hinge+along*Math.cos(angle):width-hinge-along*Math.cos(angle),zz=.5+along*Math.sin(angle);double x0=xx-col-.12,x1=xx-col+.12;if(x1<=0||x0>=1)continue;x0=Math.max(0,x0);x1=Math.min(1,x1);double z0=zz-.12,z1=zz+.12;Direction f=s.getValue(FACING);double[] a=rotate(x0,z0,f),b=rotate(x1,z1,f);result=Shapes.or(result,Shapes.box(Math.min(a[0],b[0]),0,Math.min(a[1],b[1]),Math.max(a[0],b[0]),1,Math.max(a[1],b[1])));}
  return result.optimize();}
 private static double[] rotate(double x,double z,Direction f){return switch(f){case EAST->new double[]{1-z,x};case SOUTH->new double[]{1-x,1-z};case WEST->new double[]{z,1-x};default->new double[]{x,z};};}
 @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){var v=shape(s);return v;}
 @Override public VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return shape(s);}
 @Override public BlockState playerWillDestroy(Level l,BlockPos p,BlockState s,Player player){if(!l.isClientSide&&!player.isCreative()&&player.hasCorrectToolForDrops(s,l,p))popResource(l,p,new ItemStack(asItem()));return super.playerWillDestroy(l,p,s,player);}
 @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moved){if(!l.isClientSide&&!next.is(this)&&!CLEANING.get()){CLEANING.set(true);try{var root=root(p,s);var f=s.getValue(FACING);for(int i=0;i<width*height;i++){var q=cell(root,f,i);if(!q.equals(p)&&l.getBlockState(q).is(this)&&root(q,l.getBlockState(q)).equals(root))l.removeBlock(q,false);}}finally{CLEANING.remove();}}super.onRemove(s,l,p,next,moved);}
}
