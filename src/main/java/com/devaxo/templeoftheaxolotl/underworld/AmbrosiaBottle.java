package com.devaxo.templeoftheaxolotl.underworld;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
public final class AmbrosiaBottle extends Item {
 public AmbrosiaBottle(Properties p){super(p);}
 @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){return ItemUtils.startUsingInstantly(level,player,hand);}
 @Override public int getUseDuration(ItemStack s,LivingEntity e){return 32;}
 @Override public UseAnim getUseAnimation(ItemStack s){return UseAnim.DRINK;}
 @Override public ItemStack finishUsingItem(ItemStack s,Level l,LivingEntity e){if(!(e instanceof Player p))return s;if(!l.isClientSide)e.addEffect(new MobEffectInstance(MobEffects.HEAL,1,1));return ItemUtils.createFilledResult(s,p,new ItemStack(Items.GLASS_BOTTLE),false);}
}
