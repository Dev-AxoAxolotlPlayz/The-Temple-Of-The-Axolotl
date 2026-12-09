package com.devaxo.templeoftheaxolotl.event;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.FluidTags;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import com.devaxo.templeoftheaxolotl.underworld.UnderworldBlocks;
@EventBusSubscriber(modid="temple_of_the_axolotl") public final class HellboundEvents {
 private static final String OFF="tota_hellbound_disabled";
 public static int level(Player p){var boots=p.getItemBySlot(EquipmentSlot.FEET);if(com.devaxo.templeoftheaxolotl.item.AxoliteCondition.broken(boots))return 0;return Math.min(7,ProgressionEnchantments.level(p,boots,"hellbound"));}
 public static boolean enabled(Player p){return level(p)>0&&!p.getPersistentData().getBoolean(OFF);}
 public static void toggle(ServerPlayer p){if(level(p)>0)p.getPersistentData().putBoolean(OFF,enabled(p));}
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||p.isSpectator()||!enabled(p)||p.tickCount%5!=0)return;var l=p.serverLevel();int r=level(p)+2;double sphere=r/2.0;var center=p.blockPosition();
  for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){var q=center.offset(x,-1,z);if(x*x+z*z>r*r||!l.hasChunk(q.getX()>>4,q.getZ()>>4)||!l.mayInteract(p,q)||!l.getBlockState(q.above()).isAir())continue;var f=l.getFluidState(q);if(l.getBlockState(q).is(Blocks.LAVA)&&f.isSource())l.setBlock(q,UnderworldBlocks.FRACTURED_OBSIDIAN.get().defaultBlockState(),3);}
  int a=(int)Math.ceil(sphere);var c=p.getBoundingBox().getCenter();for(int x=-a;x<=a;x++)for(int y=-a;y<=a;y++)for(int z=-a;z<=a;z++){var q=center.offset(x,y,z);if(net.minecraft.world.phys.Vec3.atCenterOf(q).distanceToSqr(c)>sphere*sphere||!l.hasChunk(q.getX()>>4,q.getZ()>>4)||!l.mayInteract(p,q))continue;var f=l.getFluidState(q);if(l.getBlockState(q).is(Blocks.LAVA)&&f.is(FluidTags.LAVA)&&!f.isSource())l.setBlock(q,Blocks.AIR.defaultBlockState(),3);}
 }
}
