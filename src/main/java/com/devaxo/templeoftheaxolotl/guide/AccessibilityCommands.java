package com.devaxo.templeoftheaxolotl.guide;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.brigadier.arguments.BoolArgumentType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import com.devaxo.templeoftheaxolotl.loot.WorldLoot;
import com.devaxo.templeoftheaxolotl.network.AccessibilityStatePayload;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class AccessibilityCommands {
 private static final Map<ServerPlayer,AccessibilityStatePayload> LAST=new WeakHashMap<>();
 @SubscribeEvent public static void commands(RegisterCommandsEvent e){e.getDispatcher().register(Commands.literal("tota").then(Commands.literal("accessibility")
  .then(Commands.literal("dropPhysicalItems").executes(c->{var p=c.getSource().getPlayerOrException();sync(p,true);p.sendSystemMessage(Component.literal("Physical drops: "+WorldLoot.physical(p)));return 1;})
  .then(Commands.argument("enabled",BoolArgumentType.bool()).executes(c->{var p=c.getSource().getPlayerOrException();boolean value=BoolArgumentType.getBool(c,"enabled");p.getPersistentData().putBoolean(WorldLoot.PHYSICAL,value);sync(p,true);p.sendSystemMessage(Component.literal("Physical drops: "+value));return 1;})))));}
 public static void sync(ServerPlayer p,boolean force){var state=new AccessibilityStatePayload(WorldLoot.physical(p),p.hasPermissions(2));if(force||!state.equals(LAST.get(p))){LAST.put(p,state);PacketDistributor.sendToPlayer(p,state);}
  var adv=p.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","internal/debug_guide"));
  if(adv!=null){boolean awarded=p.getAdvancements().getOrStartProgress(adv).isDone();if(state.operator()&&!awarded)p.getAdvancements().award(adv,"operator");else if(!state.operator()&&awarded)p.getAdvancements().revoke(adv,"operator");}
 }
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(e.getEntity() instanceof ServerPlayer p&&p.tickCount%20==0)sync(p,false);}
}
