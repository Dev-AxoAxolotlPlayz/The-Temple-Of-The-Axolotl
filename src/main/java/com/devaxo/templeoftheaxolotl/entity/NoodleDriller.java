package com.devaxo.templeoftheaxolotl.entity;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import com.devaxo.templeoftheaxolotl.loot.NoodleLootDelivery;
public final class NoodleDriller {
 private static boolean loaded(ServerLevel l,BlockPos p){return l.hasChunk(p.getX()>>4,p.getZ()>>4)&&l.getWorldBorder().isWithinBounds(p);}
 private static boolean ore(BlockState s){String id=BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();return id.endsWith("_ore")||id.matches("raw_.*_block")||s.is(Blocks.ANCIENT_DEBRIS);}
 private static boolean ray(ServerLevel l,net.minecraft.world.entity.Entity e,BlockPos p,boolean fov){var start=e.getEyePosition();var target=Vec3.atCenterOf(p);if(fov&&target.subtract(start).normalize().dot(e.getLookAngle())<.55)return false;return l.clip(new ClipContext(start,target,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,e)).getBlockPos().equals(p);}
 public static int tick(AbyssalAxolotlEntity a,ServerPlayer owner,ServerLevel l,int cursor){
  if(!NoodleProgression.survival(owner)||a.distanceToSqr(owner)>144||owner.level()!=l||com.devaxo.templeoftheaxolotl.loot.WorldLoot.temple(owner))return cursor;
  boolean work=a.hasInnate("angelic"),ghost=a.hasInnate("ghost"),lucky=a.hasInnate("prospector");
  int fortune=work?(lucky?5:4):(lucky?3:0);
  var center=a.blockPosition();int span=13,total=span*span*span;
  for(int n=0;n<96;n++){int i=(cursor+n)%total;var pos=center.offset(i%span-6,(i/span)%span-6,i/(span*span)-6);if(!loaded(l,pos)||pos.distSqr(center)>36)continue;var state=l.getBlockState(pos);if(!ore(state)||!ghost&&!ray(l,a,pos,false)&&!ray(l,owner,pos,true))continue;
   String oreId=BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
   var tool=new ItemStack(oreId.equals("temple_of_the_axolotl:axolite_ore")||oreId.equals("temple_of_the_axolotl:deepslate_axolite_ore")?com.devaxo.templeoftheaxolotl.item.ModItems.AXOLITE_PICKAXE_TIER_3.get():Items.NETHERITE_PICKAXE);
   if(fortune>0)l.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.FORTUNE).ifPresent(h->tool.enchant(h,fortune));
   // Bounded same-block vein traversal; no forced loads, no block entities, respect normal break protection.
   var pending=new ArrayDeque<BlockPos>();var seen=new HashSet<BlockPos>();pending.add(pos);int broken=0;
   while(!pending.isEmpty()&&seen.size()<128&&broken<16){var q=pending.remove();if(!seen.add(q)||!loaded(l,q)||q.distSqr(center)>36)continue;var s=l.getBlockState(q);if(!s.is(state.getBlock())||l.getBlockEntity(q)!=null||!tool.isCorrectToolForDrops(s)||(!ghost&&!ray(l,a,q,false)&&!ray(l,owner,q,true))||s.getDestroySpeed(l,q)<0||!l.mayInteract(owner,q)||NoodleHarvestContext.cancelled(l,q,s,owner))continue;
    var drops=Block.getDrops(s,l,q,null,a,tool);if(!l.destroyBlock(q,false,a))continue;broken++;for(var drop:drops){if(work){var input=new SingleRecipeInput(drop.copyWithCount(1));var recipe=l.getRecipeManager().getRecipeFor(RecipeType.SMELTING,input,l);if(recipe.isPresent()){var out=recipe.get().value().assemble(input,l.registryAccess());if(!out.isEmpty()){int count=out.getCount()*drop.getCount();while(count>0){int amount=Math.min(count,out.getMaxStackSize());NoodleLootDelivery.deliver(l,a.getOwnerUUID(),out.copyWithCount(amount));count-=amount;}continue;}}}NoodleLootDelivery.deliver(l,a.getOwnerUUID(),drop);}
    a.showDrillBeam(q);
    a.awardNoodleXp(2);for(var dir:Direction.values())pending.add(q.relative(dir));
   }return (i+1)%total;
  }
  if(work&&a.tickCount%40==0){for(int dy:new int[]{0,1,2,3}){var pos=center.above(dy);if(!loaded(l,pos)||!l.isEmptyBlock(pos)||l.getMaxLocalRawBrightness(pos)>4||!l.mayInteract(owner,pos))continue;var lantern=Blocks.LANTERN.defaultBlockState();if(lantern.canSurvive(l,pos)){l.setBlock(pos,lantern,3);break;}lantern=lantern.setValue(LanternBlock.HANGING,true);if(lantern.canSurvive(l,pos)){l.setBlock(pos,lantern,3);break;}}}
  return (cursor+96)%total;
 }
}
