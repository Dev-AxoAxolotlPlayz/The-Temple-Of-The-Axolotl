package com.devaxo.templeoftheaxolotl.entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class CompanionRecoveryAndTraining {
 public static boolean companion(LivingEntity e){return (e instanceof TamableAnimal a&&a.isTame()&&net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(a.getType()).getNamespace().equals("temple_of_the_axolotl"))||(e instanceof WaifuAxoluthuEntity w&&w.getBondedPlayer()!=null);}
 private static long now(LivingEntity e){return e.level().getGameTime();}
 @SubscribeEvent public static void combat(LivingDamageEvent.Post e){
  if(e.getEntity().level().isClientSide)return;
  if(companion(e.getEntity()))e.getEntity().getPersistentData().putLong("tota_last_combat",now(e.getEntity()));
  if(e.getEntity() instanceof AbyssalAxolotlEntity a && a.isTame() && e.getSource().getEntity() instanceof net.minecraft.world.entity.monster.Enemy && now(a)-a.getPersistentData().getLong("tota_defense_xp")>=40){a.awardNoodleXp(1);a.getPersistentData().putLong("tota_defense_xp",now(a));}
  if(e.getSource().getEntity() instanceof LivingEntity attacker&&companion(attacker))attacker.getPersistentData().putLong("tota_last_combat",now(attacker));
 }
 @SubscribeEvent public static void tick(EntityTickEvent.Post e){
  if(!(e.getEntity() instanceof LivingEntity pet)||pet.level().isClientSide||!pet.isAlive()||!companion(pet))return;
  if((pet.tickCount+pet.getId())%100==0 && now(pet)-pet.getPersistentData().getLong("tota_last_combat")>=200 && pet.getHealth()<pet.getMaxHealth())pet.heal(1);
 }
}
