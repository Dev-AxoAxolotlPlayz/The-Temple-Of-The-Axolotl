package com.devaxo.templeoftheaxolotl.underworld;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;
public final class UnderworldSapling extends BushBlock implements BonemealableBlock {
 private final String family;
 public UnderworldSapling(String family,Properties p){super(p);this.family=family;}
 @Override protected MapCodec<? extends BushBlock> codec(){return simpleCodec(p->new UnderworldSapling(family,p));}
 @Override protected boolean mayPlaceOn(BlockState s,BlockGetter l,BlockPos p){return s.is(net.minecraft.tags.BlockTags.DIRT)||s.is(Blocks.GRASS_BLOCK)||java.util.Arrays.stream(UnderworldBlocks.SOILS).anyMatch(id->s.is(UnderworldBlocks.get(id+"_grass"))||s.is(UnderworldBlocks.get(id+"_soil")));}
 @Override public boolean isValidBonemealTarget(LevelReader l,BlockPos p,BlockState s){return true;}
 @Override public boolean isBonemealSuccess(Level l,RandomSource r,BlockPos p,BlockState s){return r.nextFloat()<.45f;}
 @Override public void performBonemeal(ServerLevel l,RandomSource r,BlockPos p,BlockState s){grow(l,p,family,r);}
 @Override protected void randomTick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){if(l.getMaxLocalRawBrightness(p.above())>=9&&r.nextInt(7)==0)grow(l,p,family,r);}
 public static Map<BlockPos,BlockState> plan(BlockPos p,String family,RandomSource r,boolean generated){
  int h=family.equals("soulwood")?(r.nextBoolean()?7+r.nextInt(4):13+r.nextInt(6)):5+r.nextInt(6);boolean dead=family.equals("scorched"),willow=family.equals("weeping_willow"),hollow=family.equals("hollowbark_hallow");
  var log=UnderworldBlocks.get(family+"_log").defaultBlockState();Map<BlockPos,BlockState> plan=new LinkedHashMap<>();
  var leaf=dead?null:UnderworldBlocks.get(family+"_leaves").defaultBlockState().setValue(LeavesBlock.DISTANCE,1).setValue(LeavesBlock.PERSISTENT,generated);
  Direction lean=Direction.from2DDataValue(r.nextInt(4));int bend=h/2+r.nextInt(2),shift=(dead||hollow)?1+r.nextInt(2):0;BlockPos top=p;
  for(int y=0;y<h;y++){int off=y<bend?0:Math.min(shift,(y-bend)/2+1);var q=p.above(y).relative(lean,off);if(y>0&&q.getX()!=top.getX()||y>0&&q.getZ()!=top.getZ())plan.put(top.above(),log.setValue(RotatedPillarBlock.AXIS,lean.getAxis()));plan.put(q,log);top=q;}
  if(family.equals("soulwood")){
   // spruce-like tapered crown with alternating whorls, variable height and branch thickness.
   int crown=h>12?h-3:h-1;for(int y=0;y<=crown+1;y++){int yy=h-y;int rad=y==0?0:y<3?1:Math.min(h>12?4:3,1+y/3);if(y>3&&y%3==0)rad=Math.max(1,rad-1);for(int dx=-rad;dx<=rad;dx++)for(int dz=-rad;dz<=rad;dz++)if(dx*dx+dz*dz<=rad*rad+rad&&!(Math.abs(dx)==rad&&Math.abs(dz)==rad&&r.nextBoolean()))plan.putIfAbsent(p.offset(dx,yy,dz),leaf);}
  }else{
   int count=dead?2+r.nextInt(4):willow?4:3+r.nextInt(2);int rotation=r.nextInt(4);
   for(int k=0;k<count;k++){Direction d=Direction.from2DDataValue((rotation+k)%4);int reach=dead?1+r.nextInt(4):willow?3+r.nextInt(2):2+r.nextInt(3);int y=Math.max(2,h-4+r.nextInt(3));int off=y<bend?0:Math.min(shift,(y-bend)/2+1);BlockPos branch=p.above(y).relative(lean,off),tip=branch;for(int n=1;n<=reach;n++){tip=branch.relative(d,n).above(n/2);plan.put(tip,log.setValue(RotatedPillarBlock.AXIS,d.getAxis()));if(n%2==0)plan.putIfAbsent(tip.below(),log);}
    if(dead){if(r.nextBoolean())plan.put(tip.above(),log);continue;}
    int rad=hollow?1+r.nextInt(2):willow?2:2+r.nextInt(2);leafBlob(plan,tip.above(),leaf,rad,r,hollow);
   }
   if(!dead){leafBlob(plan,top.above(),leaf,willow?3:hollow?2:3,r,hollow);if(willow){var vines=UnderworldBlocks.get("willow_vines").defaultBlockState();var leaves=new ArrayList<>(plan.entrySet());for(var e:leaves){var q=e.getKey();if(!e.getValue().is(leaf.getBlock())||Math.abs(q.getX()-p.getX())+Math.abs(q.getZ()-p.getZ())<3||plan.containsKey(q.below())||r.nextInt(3)!=0)continue;int len=2+r.nextInt(3);for(int n=1;n<=len&&q.getY()-n>p.getY();n++)plan.putIfAbsent(q.below(n),vines);}}}
  }
  return plan;
 }
 private static void leafBlob(Map<BlockPos,BlockState> plan,BlockPos center,BlockState leaf,int rad,RandomSource r,boolean sparse){for(int y=-2;y<=2;y++)for(int x=-rad;x<=rad;x++)for(int z=-rad;z<=rad;z++){double d=x*x+z*z+y*y*1.8;if(d>rad*rad+1||d>rad*rad-2&&r.nextInt(sparse?2:5)==0)continue;plan.putIfAbsent(center.offset(x,y,z),leaf);}}
 public static boolean grow(ServerLevel l,BlockPos p,String family,RandomSource r){
  boolean dead=family.equals("scorched");var plan=plan(p,family,r,false);if(!l.getBlockState(p.below()).isCollisionShapeFullBlock(l,p.below()))return false;
  for(var q:plan.keySet()){if(q.getY()>=l.getMaxBuildHeight()||!l.getChunkSource().hasChunk(q.getX()>>4,q.getZ()>>4))return false;var s=l.getBlockState(q);if(!q.equals(p)&&!s.isAir()&&!s.canBeReplaced())return false;}
  for(var e:plan.entrySet())l.setBlock(e.getKey(),e.getValue(),3);
  if(dead)for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){if(Math.abs(x)==3&&Math.abs(z)==3)continue;for(int dy=1;dy>=-2;dy--){var q=p.offset(x,dy-1,z);if(!l.getChunkSource().hasChunk(q.getX()>>4,q.getZ()>>4))continue;if(l.getBlockState(q).is(Blocks.GRASS_BLOCK)){l.setBlock(q,UnderworldBlocks.get("scorched_grass").defaultBlockState(),3);break;}}}
  return true;
 }
}
