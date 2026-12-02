package com.devaxo.templeoftheaxolotl.guide;
import net.minecraft.commands.*;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
public final class DevCommands {
 public static LiteralArgumentBuilder<CommandSourceStack> root(){return Commands.literal("dev").requires(s->s.hasPermission(2));}
 public static void register(RegisterCommandsEvent event,LiteralArgumentBuilder<CommandSourceStack> tree){
  var dev=root();if(tree.getLiteral().equals("tota")||tree.getLiteral().equals("tota_dev")){for(var child:tree.getArguments())dev.then(child);}else dev.then(tree);
  event.getDispatcher().register(Commands.literal("tota").then(dev));
 }
 public static void registerAxoluthu(RegisterCommandsEvent event,LiteralArgumentBuilder<CommandSourceStack> tree){
  var publicTree=Commands.literal("axoluthu");var debugTree=Commands.literal("axoluthu");
  for(var root:tree.getArguments())for(var child:root.getChildren()){if(child.getName().equals("dev")||child.getName().equals("debug")){for(var sub:child.getChildren())debugTree.then(sub);}else publicTree.then(child);}
  event.getDispatcher().register(Commands.literal("tota").then(publicTree));register(event,debugTree);
 }
}
