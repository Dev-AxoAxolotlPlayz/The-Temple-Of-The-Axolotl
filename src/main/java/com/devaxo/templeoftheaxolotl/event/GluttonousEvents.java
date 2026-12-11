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
 public static int level(ServerPlayer p){var h=p.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(KEY).orElse(null);return h==null?0:p.getItemBySlot(EquipmentSlot.CHEST).getEnchantmentLevel(h);}
 private static boolean food(ServerPlayer p,ItemStack s){if(s.isEmpty())return false;var f=s.getFoodProperties(p);if(f==null||f.nutrition()<=0)return false;
  String id=BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();if(id.startsWith("raw_")||id.startsWith("uncooked_")||(id.endsWith("_fillet")&&!id.startsWith("cooked_")&&!id.equals("seaweed_wrapped_fillet"))||java.util.Set.of("beef","porkchop","chicken","rabbit","mutton","cod","salmon","tropical_fish","pufferfish","rotten_flesh","spider_eye","poisonous_potato").contains(id))return false;
  return f.effects().stream().noneMatch(effect->effect.effect().getEffect().value().getCategory()==MobEffectCategory.HARMFUL);
 }
 private static void consume(ServerPlayer p,ItemStack stack,int level){ItemStack remainder=stack.copyWithCount(1).finishUsingItem(p.level(),p);if(!remainder.isEmpty()){com.devaxo.templeoftheaxolotl.loot.WorldLoot.transfer(p,remainder,1,false);remainder.shrink(com.devaxo.templeoftheaxolotl.loot.WorldLoot.insertCache(p,remainder));if(!remainder.isEmpty())p.drop(remainder,false);}
  if(level>=2&&p.getRandom().nextFloat()<.10f){p.getFoodData().eat(2,0);p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,60,1));}}
 @SubscribeEvent public static void hunger(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable e){if(e.getEntity() instanceof ServerPlayer p&&level(p)>=2&&e.getEffectInstance().getEffect().equals(MobEffects.HUNGER))e.setResult(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result.DO_NOT_APPLY);}
 @SubscribeEvent public static void clone(net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone e){if(e.getOriginal().getPersistentData().contains("tota_gluttonous_mode"))e.getEntity().getPersistentData().putInt("tota_gluttonous_mode",e.getOriginal().getPersistentData().getInt("tota_gluttonous_mode"));}
 public static int mode(ServerPlayer p){return p.getPersistentData().contains("tota_gluttonous_mode")?Math.max(0,Math.min(4,p.getPersistentData().getInt("tota_gluttonous_mode"))):4;}
 public static void setMode(ServerPlayer p,int mode){if(level(p)>0&&mode>=0&&mode<=4)p.getPersistentData().putInt("tota_gluttonous_mode",mode);}
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator()||!p.isAlive())return;int level=level(p);if(level==0)return;
  if(level>=2&&p.hasEffect(MobEffects.HUNGER))p.removeEffect(MobEffects.HUNGER);if(mode(p)==0||p.tickCount%20!=0||p.isUsingItem())return;boolean healing=p.getHealth()<p.getMaxHealth();int mode=mode(p);if(mode==4&&healing&&RelogHealthEvents.restoring(p))return;boolean prioritize=mode==2||(mode==4&&healing);if(!prioritize&&!p.getFoodData().needsFood())return;
  var pantry=com.devaxo.templeoftheaxolotl.repository.GluttonousPantry.read(p);int best=-1;float score=-Float.MAX_VALUE;int missing=20-p.getFoodData().getFoodLevel();
  for(int i=0;i<pantry.length;i++){var entry=pantry[i];if(entry==null||!food(p,entry.sample()))continue;var f=entry.sample().getFoodProperties(p);if(missing<=0&&p.getFoodData().getSaturationLevel()>=20)continue;float sat=p.getFoodData().getSaturationLevel();float usefulH=Math.min(missing,f.nutrition());float usefulS=Math.min(f.saturation(),Math.max(0,p.getFoodData().getFoodLevel()+usefulH-sat));if(usefulH<=0&&usefulS<=0)continue;float wasteH=f.nutrition()-usefulH,wasteS=f.saturation()-usefulS;float candidate=prioritize?usefulS*10+usefulH-wasteH*.01f:mode==1?usefulH+usefulS:-wasteH*10-wasteS;if(candidate>score){score=candidate;best=i;}}
  if(best>=0){var bite=com.devaxo.templeoftheaxolotl.repository.GluttonousPantry.take(p,best,1);if(!bite.isEmpty())consume(p,bite,level);}
 }
}
