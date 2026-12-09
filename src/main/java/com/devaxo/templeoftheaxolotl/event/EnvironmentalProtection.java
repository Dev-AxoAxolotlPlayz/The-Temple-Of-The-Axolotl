package com.devaxo.templeoftheaxolotl.event;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class EnvironmentalProtection {
 private static final String KEY="tota_environmental_protection";
 private static int cap(Player p,String id,int max){int n=0;for(var slot:new EquipmentSlot[]{EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET}){var stack=p.getItemBySlot(slot);if(!com.devaxo.templeoftheaxolotl.item.AxoliteCondition.broken(stack))n+=Math.min(max,ProgressionEnchantments.level(p,stack,id));}return n*20;}
 private static CompoundTag state(Player p){var root=p.getPersistentData();if(!root.contains(KEY)){var s=new CompoundTag();s.putInt("heat",cap(p,"gillfrost",5));s.putInt("pressure",cap(p,"pressurized",3));root.put(KEY,s);}return root.getCompound(KEY);}
 private static boolean fed(Player p){return p.getFoodData().getSaturationLevel()>0||p.getFoodData().getFoodLevel()>0;}
 private static boolean magma(Player p){return p.level().getBlockState(BlockPos.containing(p.getX(),p.getY()-.05,p.getZ())).is(Blocks.MAGMA_BLOCK)||p.level().getBlockState(p.blockPosition().below()).is(Blocks.MAGMA_BLOCK);}
 private static boolean hot(Player p){if(p.isInLava()||p.isOnFire())return true;var b=p.getBoundingBox().inflate(.02);for(var q:BlockPos.betweenClosed(BlockPos.containing(b.minX,b.minY,b.minZ),BlockPos.containing(b.maxX,b.maxY,b.maxZ))){var s=p.level().getBlockState(q);if(s.is(BlockTags.FIRE)||s.is(com.devaxo.templeoftheaxolotl.underworld.UnderworldBlocks.HELLFIRE.get())||s.getBlock() instanceof CampfireBlock&&s.getValue(CampfireBlock.LIT))return true;}return false;}
 private static boolean heatReady(Player p,CompoundTag s){return cap(p,"gillfrost",5)>0&&!s.getBoolean("overheated")&&s.getInt("heat")>0&&fed(p);}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void damage(LivingIncomingDamageEvent e){if(!(e.getEntity() instanceof ServerPlayer p)||cap(p,"gillfrost",5)==0)return;if(e.getSource().is(DamageTypes.HOT_FLOOR)){e.setCanceled(true);return;}if(e.getSource().is(DamageTypeTags.IS_FIRE)&&heatReady(p,state(p))){e.setCanceled(true);p.clearFire();}}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator())return;int max=cap(p,"gillfrost",5),pm=cap(p,"pressurized",3);var s=state(p);boolean burning=hot(p),thermal=burning||magma(p);int heat=Math.min(max,s.getInt("heat"));int hud=0;if(max>0){if(s.getBoolean("overheated")){hud=3;int cool=thermal?0:s.getInt("cool")+1;s.putInt("cool",cool);if(cool>=400){s.putBoolean("overheated",false);s.putInt("cool",0);hud=2;}}else if(burning&&heatReady(p,s)){hud=1;heat--;p.clearFire();int nutrition=s.getInt("nutrition")+1;if(nutrition>=40){var food=p.getFoodData();float sat=food.getSaturationLevel();if(sat>=1)food.setSaturation(sat-1);else{food.setSaturation(0);food.setFoodLevel(Math.max(0,food.getFoodLevel()-1));}nutrition=0;}s.putInt("nutrition",nutrition);if(heat<=0){s.putBoolean("overheated",true);s.putInt("cool",0);hud=3;}}else if(!thermal){heat=Math.min(max,heat+1);hud=heat<max?2:0;}else if(heat<max)hud=2;}s.putInt("heat",heat);
 int reserve=Math.min(pm,s.getInt("pressure"));double pressure=TemplePressureScale.pressure(p);boolean active=p.isUnderWater()&&pressure>=75&&reserve>0;boolean ascent=s.getBoolean("ascent");if(active){reserve--;ascent=true;}else if(p.isUnderWater()&&pressure>=75)ascent=false;s.putBoolean("pressure_active",active);s.putBoolean("ascent",ascent);s.putInt("pressure",p.isUnderWater()?reserve:pm);p.getPersistentData().put(KEY,s);if(p.tickCount%4==0||hud!=s.getInt("hud")){s.putInt("hud",hud);PacketDistributor.sendToPlayer(p,new com.devaxo.templeoftheaxolotl.network.ThermalHudPayload(hud));}}
 public static boolean pressureProtects(Player p,double pressure){return pressure>=75&&state(p).getBoolean("pressure_active")&&cap(p,"pressurized",3)>0;}
 public static boolean suppressExposure(Player p,int tier){var s=state(p);if(cap(p,"pressurized",3)==0)return false;if(s.getBoolean("pressure_active")||s.getBoolean("ascent")&&tier<3){if(tier==0)s.putBoolean("ascent",false);return true;}return false;}
 @SubscribeEvent public static void clone(PlayerEvent.Clone e){if(e.getOriginal().getPersistentData().contains(KEY))e.getEntity().getPersistentData().put(KEY,e.getOriginal().getPersistentData().get(KEY).copy());}
}
