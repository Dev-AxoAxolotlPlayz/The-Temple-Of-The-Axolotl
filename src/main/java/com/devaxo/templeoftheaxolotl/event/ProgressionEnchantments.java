package com.devaxo.templeoftheaxolotl.event;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import com.devaxo.templeoftheaxolotl.mixin.AxoliteArrowStackAccessor;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class ProgressionEnchantments {
 private static final EquipmentSlot[] ARMOR={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
 private static final ResourceLocation HEALTH=ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","tsunami_health");
 private static final ThreadLocal<Boolean> TRANSFER=new ThreadLocal<>(),ALCHEMY=new ThreadLocal<>();
 public static void transfer(net.minecraft.world.entity.player.Player p,int xp){var previous=TRANSFER.get();TRANSFER.set(true);try{p.giveExperiencePoints(xp);}finally{if(previous==null)TRANSFER.remove();else TRANSFER.set(previous);}}
 public static int level(LivingEntity p,ItemStack s,String path){var h=p.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(ResourceKey.create(Registries.ENCHANTMENT,ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",path))).orElse(null);return h==null?0:s.getEnchantmentLevel(h);}
 private static int total(LivingEntity p,String path){int n=0;for(var slot:ARMOR){var s=p.getItemBySlot(slot);if(!com.devaxo.templeoftheaxolotl.item.AxoliteCondition.broken(s))n+=level(p,s,path);}return n;}
 @SubscribeEvent public static void xp(PlayerXpEvent.XpChange e){if(e.getAmount()<=0||Boolean.TRUE.equals(TRANSFER.get())||!(e.getEntity() instanceof ServerPlayer p))return;int n=total(p,"kelp_wrap");if(n>0)e.setAmount((int)Math.min(Integer.MAX_VALUE,((long)e.getAmount()*(20+n)+19)/20));}
 @SubscribeEvent public static void health(PlayerTickEvent.Post e){if(e.getEntity() instanceof ServerPlayer p)refreshHealth(p);}
 public static void refreshHealth(ServerPlayer p){var attr=p.getAttribute(Attributes.MAX_HEALTH);if(attr==null)return;double amount=2*total(p,"tsunami");var old=attr.getModifier(HEALTH);if(old!=null&&old.amount()==amount||old==null&&amount==0)return;if(old!=null)attr.removeModifier(HEALTH);if(amount>0)attr.addTransientModifier(new AttributeModifier(HEALTH,amount,AttributeModifier.Operation.ADD_VALUE));if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());}
 @SubscribeEvent public static void attack(LivingDamageEvent.Post e){if(e.getNewDamage()<=0||Boolean.TRUE.equals(ALCHEMY.get())||!(e.getSource().getEntity() instanceof LivingEntity attacker)||attacker.level().isClientSide()||e.getEntity()==attacker)return;ItemStack weapon=com.devaxo.templeoftheaxolotl.combat.SiphonEvents.secondaryWeapon(attacker);var direct=e.getSource().getDirectEntity();if(weapon.isEmpty()&&attacker instanceof ServerPlayer p&&e.getSource().is(ResourceKey.create(Registries.DAMAGE_TYPE,ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","promise_innate"))))weapon=com.devaxo.templeoftheaxolotl.compass.TempleHudModules.getSlot(p,com.devaxo.templeoftheaxolotl.promise.PromiseState.SLOT);if(weapon.isEmpty()){if(direct instanceof net.minecraft.world.entity.projectile.ThrownTrident trident)weapon=((AxoliteArrowStackAccessor)trident).tota$pickupStack();else if(direct instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow){var fired=arrow.getWeaponItem();if(fired!=null)weapon=fired;}else if(direct==attacker)weapon=attacker.getMainHandItem();}if(weapon.isEmpty())return;int level=level(attacker,weapon,"alchemical");if(level<=0||attacker.getRandom().nextFloat()>=level*.05f)return;var possible=net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.holders().filter(h->h.value().getCategory()==MobEffectCategory.HARMFUL&&h.unwrapKey().map(k->k.location().getNamespace().equals("minecraft")||k.location().toString().equals("temple_of_the_axolotl:shell_shocked")).orElse(false)).toList();if(possible.isEmpty())return;Holder<MobEffect> effect=possible.get(attacker.getRandom().nextInt(possible.size()));var target=e.getEntity();if(target instanceof net.minecraft.world.entity.TamableAnimal pet && pet.isTame() || target instanceof com.devaxo.templeoftheaxolotl.entity.WaifuAxoluthuEntity || target instanceof com.devaxo.templeoftheaxolotl.entity.BossWrathEntity || target instanceof com.devaxo.templeoftheaxolotl.entity.AxoCthuluEntity || target instanceof com.devaxo.templeoftheaxolotl.entity.AxoleviathanEntity || target.getType()==net.minecraft.world.entity.EntityType.WITHER || target.getType()==net.minecraft.world.entity.EntityType.ENDER_DRAGON)return;var old=target.getEffect(effect);int amplifier=Math.min(level-1,old==null?0:old.getAmplifier()+1);if(old!=null&&old.getAmplifier()>amplifier)return;ALCHEMY.set(true);try{if(!net.neoforged.neoforge.common.CommonHooks.canMobEffectBeApplied(target,new MobEffectInstance(effect,100,amplifier),attacker))return;if(effect.value().isInstantenous())effect.value().applyInstantenousEffect(attacker,attacker,target,amplifier,1);else target.addEffect(new MobEffectInstance(effect,100,amplifier),attacker);}finally{ALCHEMY.remove();}}
}
