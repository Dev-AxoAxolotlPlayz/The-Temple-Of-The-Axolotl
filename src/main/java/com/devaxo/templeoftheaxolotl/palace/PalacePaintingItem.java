package com.devaxo.templeoftheaxolotl.palace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import java.util.ArrayList;

/** Atomic wall placement: click the center of the planned artwork. */
public class PalacePaintingItem extends BlockItem {
 public PalacePaintingItem(String variant,Properties props){super(PalacePaintings.CANVASES.get(variant).get(),props);}
 @Override public InteractionResult useOn(UseOnContext ctx){
   var level=ctx.getLevel();Direction face=ctx.getClickedFace();if(!face.getAxis().isHorizontal())return InteractionResult.FAIL;
   PalaceCanvasBlock canvas=(PalaceCanvasBlock)getBlock();int width=canvas.width();
   BlockPos root=ctx.getClickedPos().relative(face).relative(PalaceCanvasBlock.right(face).getOpposite(),width/2).below();
   var positions=new ArrayList<BlockPos>();
   for(int x=0;x<width;x++)for(int y=0;y<3;y++){
      BlockPos pos=root.relative(PalaceCanvasBlock.right(face),x).above(y),back=pos.relative(face.getOpposite());
      if(!level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4)||!level.hasChunk(back.getX() >> 4, back.getZ() >> 4)||level.isOutsideBuildHeight(pos)||!level.getWorldBorder().isWithinBounds(pos))return InteractionResult.FAIL;
      if(!level.getBlockState(pos).isAir()||!level.getBlockState(back).isFaceSturdy(level,back,face))return InteractionResult.FAIL;
      if(ctx.getPlayer()!=null&&(!ctx.getPlayer().mayUseItemAt(pos,face,ctx.getItemInHand())||!level.mayInteract(ctx.getPlayer(),pos)))return InteractionResult.FAIL;
      if(!level.isUnobstructed(null,canvas.getCollisionShape(canvas.tile(face,x,y),level,pos,net.minecraft.world.phys.shapes.CollisionContext.empty()).move(pos.getX(),pos.getY(),pos.getZ())))return InteractionResult.FAIL;
      positions.add(pos);
   }
   if(level.isClientSide)return InteractionResult.SUCCESS;
   // All positions validated before mutation. Only one item is consumed.
   int placed=0;
   for(int x=0;x<width;x++)for(int y=0;y<3;y++){
      if(!level.setBlock(positions.get(placed),canvas.tile(face,x,y),Block.UPDATE_ALL)){
        for(int i=0;i<placed;i++)if(level.getBlockState(positions.get(i)).is(canvas))level.setBlock(positions.get(i),Blocks.AIR.defaultBlockState(),Block.UPDATE_ALL);
        return InteractionResult.FAIL;
      }placed++;
   }
   if(level instanceof net.minecraft.server.level.ServerLevel server)GalleryProgress.placed(server,root,face,canvas.artwork());
   level.playSound(null,root,SoundEvents.PAINTING_PLACE,SoundSource.BLOCKS,1f,1f);
   if(ctx.getPlayer()==null||!ctx.getPlayer().getAbilities().instabuild)ctx.getItemInHand().shrink(1);
   return InteractionResult.CONSUME;
 }
 // Prevent the generic single-block placement path (e.g. a dispenser integration) from bypassing the footprint.
 @Override public InteractionResult place(net.minecraft.world.item.context.BlockPlaceContext ctx){return InteractionResult.FAIL;}
}
