package com.devaxo.templeoftheaxolotl.event;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class RelogHealthEvents {
 private static final String KEY="tota_saved_relog_health";
 private record Pending(float hp,int ticks){}
 private static final Map<ServerPlayer,Float> RAW=new WeakHashMap<>();private static final Map<ServerPlayer,Pending> PENDING=new WeakHashMap<>();
 public static boolean restoring(ServerPlayer p){return PENDING.containsKey(p);}
 public static void capture(ServerPlayer p,float raw){if(Float.isFinite(raw)&&raw>0)RAW.put(p,raw);}
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p&&p.isAlive()&&!com.devaxo.templeoftheaxolotl.grave.LimboRecovery.active(p)){Float raw=RAW.remove(p);float hp=raw!=null?raw:p.getPersistentData().getFloat(KEY);if(hp>0)PENDING.put(p,new Pending(hp,0));}}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||!p.isAlive())return;var pending=PENDING.get(p);if(com.devaxo.templeoftheaxolotl.grave.LimboRecovery.active(p)){PENDING.remove(p);return;}if(pending!=null){ProgressionEnchantments.refreshHealth(p);if(p.getMaxHealth()+.001>=pending.hp()||pending.ticks()>=40){p.setHealth(Math.min(pending.hp(),p.getMaxHealth()));PENDING.remove(p);}else {PENDING.put(p,new Pending(pending.hp(),pending.ticks()+1));return;}}p.getPersistentData().putFloat(KEY,p.getHealth());}
 @SubscribeEvent public static void damage(LivingDamageEvent.Post e){if(e.getEntity() instanceof ServerPlayer p&&PENDING.containsKey(p)){var old=PENDING.get(p);PENDING.put(p,new Pending(Math.max(0.01f,old.hp()-e.getNewDamage()),old.ticks()));}}
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p&&p.isAlive()){var pending=PENDING.remove(p);p.getPersistentData().putFloat(KEY,pending==null?p.getHealth():pending.hp());}}
 @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true) public static void death(LivingDeathEvent e){if(e.getEntity() instanceof ServerPlayer p){PENDING.remove(p);RAW.remove(p);p.getPersistentData().remove(KEY);}}
}
