package com.devaxo.templeoftheaxolotl.underworld;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import com.devaxo.templeoftheaxolotl.grave.LimboRecovery;
public final class SouldropItem extends Item {
 public SouldropItem(Properties p){super(p);}
 @Override public ItemStack finishUsingItem(ItemStack stack,Level l,LivingEntity entity){
  if(entity instanceof ServerPlayer p&&LimboRecovery.isLimbo(l)){
   if(LimboRecovery.active(p)){
    p.heal(2F);
   }
   else p.getPersistentData().putLong(UnderworldSpectres.VEIL,l.getGameTime()+200);
  }
  return super.finishUsingItem(stack,l,entity);
 }
}
