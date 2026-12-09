package com.devaxo.templeoftheaxolotl.entity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import com.devaxo.templeoftheaxolotl.loot.NoodleLootDelivery;
public final class NoodleGardening {
 public static BlockPos find(ServerPlayer p){BlockPos best=null;double dist=25;var l=p.serverLevel();for(var q:BlockPos.betweenClosed(p.blockPosition().offset(-4,-2,-4),p.blockPosition().offset(4,2,4))){if(!l.hasChunk(q.getX()>>4,q.getZ()>>4)||!l.getBlockState(q).is(Blocks.COMPOSTER))continue;double d=q.distSqr(p.blockPosition());if(d<dist){best=q.immutable();dist=d;}}return best;}
 private static boolean farmland(BlockState s){return s.getBlock() instanceof FarmBlock||s.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c","farmlands")))||s.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","noodle_farmland")));}
 public static int tick(AbyssalAxolotlEntity a,ServerLevel l,BlockPos home,int cursor){
  if(!l.hasChunk(home.getX()>>4,home.getZ()>>4))return cursor;
  if(!l.getBlockState(home).is(Blocks.COMPOSTER)){a.cancelJob();return 0;}
  if(a.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(home))>36){a.setOrderedToSit(false);a.getNavigation().moveTo(home.getX()+.5,home.getY()+1,home.getZ()+.5,1);return cursor;}
  a.setOrderedToSit(true);a.getNavigation().stop();
  for(int n=0;n<81;n++){int i=(cursor+n)%81;BlockPos pos=home.offset(i%9-4,0,i/9-4);if(!l.hasChunk(pos.getX()>>4,pos.getZ()>>4))continue;
   // Composter and crop may be placed at either ground or farmland height.
   if(farmland(l.getBlockState(pos)))pos=pos.above();
   var state=l.getBlockState(pos);if(!farmland(l.getBlockState(pos.below())))continue;
   if(state.getBlock() instanceof com.devaxo.templeoftheaxolotl.underworld.DawnberryBush bush){
    int next=(i+1)%81;int age=state.getValue(SweetBerryBushBlock.AGE);
    if(age==3){if(a.getOwner() instanceof ServerPlayer owner&&NoodleHarvestContext.cancelled(l,pos,state,owner))return next;if(l.setBlock(pos,state.setValue(SweetBerryBushBlock.AGE,1),3)){NoodleLootDelivery.deliver(l,a.getOwnerUUID(),new ItemStack(com.devaxo.templeoftheaxolotl.underworld.UnderworldBlocks.DAWNBERRY.get(),2+l.random.nextInt(2)));a.awardNoodleXp(5);}}
    else if(a.noodleXp()>=2&&bush.isValidBonemealTarget(l,pos,state)&&a.spendNoodleXp(2))bush.performBonemeal(l,l.random,pos,state);return next;
   }
   if(!(state.getBlock() instanceof CropBlock crop)){
    if(!state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","noodle_age_crops"))))continue;
    int next=(i+1)%81;var age=state.getProperties().stream().filter(p->p instanceof net.minecraft.world.level.block.state.properties.IntegerProperty&&(p.getName().equals("age")||p.getName().equals("growth"))).map(p->(net.minecraft.world.level.block.state.properties.IntegerProperty)p).findFirst().orElse(null);
    if(age==null)continue;int min=java.util.Collections.min(age.getPossibleValues()),max=java.util.Collections.max(age.getPossibleValues());
    if(state.getValue(age)==max){if(a.getOwner() instanceof ServerPlayer owner&&NoodleHarvestContext.cancelled(l,pos,state,owner))return next;var drops=Block.getDrops(state,l,pos,l.getBlockEntity(pos),a,ItemStack.EMPTY);var seed=state.getCloneItemStack(new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos),net.minecraft.core.Direction.UP,pos,false),l,pos,a.getOwner() instanceof net.minecraft.world.entity.player.Player ownerPlayer?ownerPlayer:null);var reserve=drops.stream().filter(d->!seed.isEmpty()&&ItemStack.isSameItemSameComponents(d,seed)).findFirst().orElse(null);if(reserve!=null&&l.setBlock(pos,state.setValue(age,min),3)){reserve.shrink(1);for(var d:drops)if(!d.isEmpty())NoodleLootDelivery.deliver(l,a.getOwnerUUID(),d);a.awardNoodleXp(5);}}
    else if(a.noodleXp()>=2&&state.getBlock() instanceof BonemealableBlock grow&&grow.isValidBonemealTarget(l,pos,state)){if(a.spendNoodleXp(2)&&grow.isBonemealSuccess(l,l.random,pos,state))grow.performBonemeal(l,l.random,pos,state);}return next;
   }
   int next=(i+1)%81;
   if(crop.isMaxAge(state)){
    if(a.getOwner() instanceof ServerPlayer owner&&NoodleHarvestContext.cancelled(l,pos,state,owner))return next;
    var drops=Block.getDrops(state,l,pos,l.getBlockEntity(pos),a,ItemStack.EMPTY);
    var seed=state.getCloneItemStack(new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos),net.minecraft.core.Direction.UP,pos,false),l,pos,a.getOwner() instanceof net.minecraft.world.entity.player.Player ownerPlayer?ownerPlayer:null); // reserve the actual planting item
    var reserve=drops.stream().filter(d->!seed.isEmpty()&&ItemStack.isSameItemSameComponents(d,seed)).findFirst().orElse(null);
    if(reserve==null)return next;
    if(l.setBlock(pos,crop.getStateForAge(0),3)){reserve.shrink(1);for(var drop:drops)if(!drop.isEmpty())NoodleLootDelivery.deliver(l,a.getOwnerUUID(),drop);a.awardNoodleXp(5);}
   }else if(a.noodleXp()>=2&&crop.isValidBonemealTarget(l,pos,state)){
    if(a.spendNoodleXp(2)&&crop.isBonemealSuccess(l,l.random,pos,state))crop.performBonemeal(l,l.random,pos,state);
   }return next;
  }return (cursor+1)%81;
 }
}
