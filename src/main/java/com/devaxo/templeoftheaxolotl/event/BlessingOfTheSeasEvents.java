package com.devaxo.templeoftheaxolotl.event;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import com.devaxo.templeoftheaxolotl.item.ModItems;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class BlessingOfTheSeasEvents {
 public static final ResourceKey<Enchantment> KEY=ResourceKey.create(Registries.ENCHANTMENT,ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","blessing_of_the_seas"));
 public static void apply(ItemStack stack,HolderLookup.Provider registries){var lookup=registries.lookupOrThrow(Registries.ENCHANTMENT);var h=lookup.get(KEY).orElse(null);if(h==null||stack.isEmpty()||EnchantmentHelper.getEnchantmentsForCrafting(stack).getLevel(h)>0)return;var mutable=new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(stack));lookup.get(Enchantments.MENDING).ifPresent(m->mutable.set(m,0));mutable.set(h,Math.max(1,mutable.getLevel(h)));EnchantmentHelper.setEnchantments(stack,mutable.toImmutable());}
 private static final net.minecraft.world.entity.EquipmentSlot[] WATER={net.minecraft.world.entity.EquipmentSlot.MAINHAND,net.minecraft.world.entity.EquipmentSlot.HEAD,net.minecraft.world.entity.EquipmentSlot.CHEST,net.minecraft.world.entity.EquipmentSlot.LEGS,net.minecraft.world.entity.EquipmentSlot.FEET};
 private static final net.minecraft.world.entity.EquipmentSlot[] RAIN={net.minecraft.world.entity.EquipmentSlot.MAINHAND,net.minecraft.world.entity.EquipmentSlot.HEAD,net.minecraft.world.entity.EquipmentSlot.CHEST,net.minecraft.world.entity.EquipmentSlot.OFFHAND,net.minecraft.world.entity.EquipmentSlot.LEGS,net.minecraft.world.entity.EquipmentSlot.FEET};
 private static int interval(int level){return level>=3?50:level==2?75:100;}
 private static boolean eligible(ItemStack s,net.minecraft.core.Holder<Enchantment> h){return s.isDamaged()&&s.getEnchantmentLevel(h)>0;}
 private static void repair(ItemStack s,net.minecraft.core.Holder<Enchantment> h){s.setDamageValue(Math.max(0,s.getDamageValue()-Math.min(3,s.getEnchantmentLevel(h))));}
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p))return;boolean water=p.isUnderWater();if(!water&&!p.serverLevel().isRainingAt(p.blockPosition().above()))return;var h=p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(KEY).orElse(null);if(h==null)return;
  if(!water){for(var slot:RAIN){var s=p.getItemBySlot(slot);if(!eligible(s,h))continue;if(p.tickCount%interval(s.getEnchantmentLevel(h))==0)repair(s,h);break;}return;}
  // Each primary allocation uses its own interval. Empty/finished primary slots
  // redirect at the receiving item's interval; offhand is eligible for overflow only.
  int overflow=0;for(var slot:WATER){var s=p.getItemBySlot(slot);if(!eligible(s,h)){overflow++;continue;}if(p.tickCount%interval(s.getEnchantmentLevel(h))==0)repair(s,h);}
  for(int allocation=0;allocation<overflow;allocation++){ItemStack best=ItemStack.EMPTY;double fraction=0;for(var candidate:RAIN){var target=p.getItemBySlot(candidate);if(!eligible(target,h)||p.tickCount%interval(target.getEnchantmentLevel(h))!=0)continue;double ratio=(double)target.getDamageValue()/target.getMaxDamage();if(ratio>fraction){best=target;fraction=ratio;}}if(!best.isEmpty())repair(best,h);}
 }
}
