package com.devaxo.templeoftheaxolotl.item;
import net.minecraft.world.item.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
public final class WorldLootBundleItem extends Item {
 public WorldLootBundleItem(Properties props){super(props.stacksTo(1));}
 @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
  var stack=player.getItemInHand(hand);
  if(player instanceof ServerPlayer p){stack=com.devaxo.templeoftheaxolotl.loot.WorldLoot.collectHeld(p,stack);player.setItemInHand(hand,stack);}
  return InteractionResultHolder.sidedSuccess(stack,level.isClientSide());
 }
}
