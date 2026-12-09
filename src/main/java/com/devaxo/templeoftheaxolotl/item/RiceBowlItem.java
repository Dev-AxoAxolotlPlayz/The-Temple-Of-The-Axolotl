package com.devaxo.templeoftheaxolotl.item;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import com.devaxo.templeoftheaxolotl.loot.NoodleLootDelivery;
public final class RiceBowlItem extends Item {
 public RiceBowlItem(Properties p){super(p);}
 @Override public ItemStack finishUsingItem(ItemStack stack,Level level,LivingEntity entity){boolean creative=entity instanceof net.minecraft.world.entity.player.Player p&&p.getAbilities().instabuild;ItemStack result=super.finishUsingItem(stack,level,entity);if(creative)return result;ItemStack bowl=new ItemStack(Items.BOWL);if(result.isEmpty())return bowl;if(entity instanceof ServerPlayer p){p.getInventory().add(bowl);if(!bowl.isEmpty())NoodleLootDelivery.deliver(p.serverLevel(),p.getUUID(),bowl);}return result;}
}
