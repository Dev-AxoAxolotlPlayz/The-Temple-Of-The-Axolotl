package com.devaxo.templeoftheaxolotl.event;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import com.devaxo.templeoftheaxolotl.repository.CelestialRepository;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class GluttonousEvents {
 private static final ResourceKey<Enchantment> KEY=ResourceKey.create(Registries.ENCHANTMENT,ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","gluttonous"));
 private static int level(ServerPlayer p){var h=p.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(KEY).orElse(null);return h==null?0:p.getItemBySlot(EquipmentSlot.CHEST).getEnchantmentLevel(h);}
 private static boolean food(ServerPlayer p,ItemStack s){if(s.isEmpty())return false;var f=s.getFoodProperties(p);if(f==null||f.nutrition()<=0)return false;
  String id=BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();if(id.startsWith("raw_")||id.startsWith("uncooked_")||(id.endsWith("_fillet")&&!id.startsWith("cooked_"))||java.util.Set.of("beef","porkchop","chicken","rabbit","mutton","cod","salmon","tropical_fish","pufferfish","rotten_flesh","spider_eye","poisonous_potato").contains(id))return false;
  return f.effects().stream().noneMatch(effect->effect.effect().getEffect().value().getCategory()==MobEffectCategory.HARMFUL);
 }
 private static void consume(ServerPlayer p,ItemStack stack,int level){ItemStack remainder=stack.copyWithCount(1).finishUsingItem(p.level(),p);if(!remainder.isEmpty()){com.devaxo.templeoftheaxolotl.loot.WorldLoot.transfer(p,remainder,1,false);remainder.shrink(com.devaxo.templeoftheaxolotl.loot.WorldLoot.insertCache(p,remainder));if(!remainder.isEmpty())p.drop(remainder,false);}
  if(level>=2&&p.getRandom().nextFloat()<.10f){p.getFoodData().eat(2,0);p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,60,1));}}
 @SubscribeEvent public static void hunger(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable e){if(e.getEntity() instanceof ServerPlayer p&&level(p)>=2&&e.getEffectInstance().getEffect().equals(MobEffects.HUNGER))e.setResult(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result.DO_NOT_APPLY);}
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator()||!p.isAlive())return;int level=level(p);if(level==0)return;
  if(level>=2&&p.hasEffect(MobEffects.HUNGER))p.removeEffect(MobEffects.HUNGER);if(p.tickCount%20!=0||p.isUsingItem())return;boolean healing=p.getHealth()<p.getMaxHealth();if(healing&&RelogHealthEvents.restoring(p))return;if(!healing&&!p.getFoodData().needsFood())return;
  var pantry=com.devaxo.templeoftheaxolotl.repository.GluttonousPantry.read(p);int best=-1;float score=-Float.MAX_VALUE;int missing=20-p.getFoodData().getFoodLevel();
  for(int i=0;i<pantry.length;i++){var entry=pantry[i];if(entry==null||!food(p,entry.sample()))continue;var f=entry.sample().getFoodProperties(p);if(missing<=0&&p.getFoodData().getSaturationLevel()>=20)continue;float candidate=healing?f.saturation():-Math.max(0,f.nutrition()-missing);if(candidate>score){score=candidate;best=i;}}
  if(best>=0){var bite=com.devaxo.templeoftheaxolotl.repository.GluttonousPantry.take(p,best,1);if(!bite.isEmpty())consume(p,bite,level);}
 }
}
