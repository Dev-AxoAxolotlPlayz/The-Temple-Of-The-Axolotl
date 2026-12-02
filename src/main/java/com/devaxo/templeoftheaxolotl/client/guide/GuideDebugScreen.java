package com.devaxo.templeoftheaxolotl.client.guide;
import java.util.*;
import com.mojang.brigadier.tree.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.network.chat.Component;
public final class GuideDebugScreen extends Screen {
 private final Screen parent;private final List<String> paths=new ArrayList<>();private int page;private EditBox arguments;
 public GuideDebugScreen(Screen parent){super(Component.literal("Temple DEBUG"));this.parent=parent;}
 private void collect(CommandNode<?> node,String path){if(node.getCommand()!=null)paths.add(path);for(var child:node.getChildren()){String name=child instanceof ArgumentCommandNode<?,?>?"<"+child.getName()+">":child.getName();collect(child,path+" "+name);}}
 @Override protected void init(){if(!GuideControlsComponent.operator()||minecraft.player==null)return;
  paths.clear();var tota=minecraft.player.connection.getCommands().getRoot().getChild("tota");var dev=tota==null?null:tota.getChild("dev");if(dev!=null)collect(dev,"tota dev");Collections.sort(paths);
  int count=Math.max(1,(height-96)/22),max=Math.max(0,(paths.size()-1)/count);page=Math.min(page,max);
  int x=(width-260)/2;arguments=new EditBox(font,x, height-49,260,20,Component.literal("Command arguments"));arguments.setMaxLength(512);addRenderableWidget(arguments);
  for(int i=0;i<count&&page*count+i<paths.size();i++){String path=paths.get(page*count+i);String label=path.substring(9);if(label.length()>43)label=label.substring(0,40)+"...";
   addRenderableWidget(Button.builder(Component.literal(label),b->{if(path.contains("<"))arguments.setValue(path);else confirm(path);}).bounds(x,28+i*22,260,20).build());}
  addRenderableWidget(Button.builder(Component.literal("Prev"),b->{page=Math.max(0,page-1);rebuildWidgets();}).bounds(x,height-74,54,20).build());
  addRenderableWidget(Button.builder(Component.literal("Next"),b->{page=Math.min(max,page+1);rebuildWidgets();}).bounds(x+58,height-74,54,20).build());
  addRenderableWidget(Button.builder(Component.literal("Run"),b->confirm(arguments.getValue())).bounds(x+116,height-74,58,20).build());
  addRenderableWidget(Button.builder(Component.literal("Back"),b->onClose()).bounds(x+178,height-74,82,20).build());
 }
 private void confirm(String command){if(!GuideControlsComponent.operator()||!command.startsWith("tota dev ")||command.contains("<")||command.contains("\n")||command.contains("\r"))return;
  minecraft.setScreen(new ConfirmScreen(ok->{if(ok&&GuideControlsComponent.operator()&&minecraft.player!=null)minecraft.player.connection.sendCommand(command);minecraft.setScreen(this);},Component.literal("Execute DEBUG action?"),Component.literal("/"+command)));
 }
 @Override public boolean isPauseScreen(){return false;}
 @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public void render(GuiGraphics g,int mx,int my,float partial){if(!GuideControlsComponent.operator()){onClose();return;}g.fill(0,0,width,height,0xE0101725);g.drawCenteredString(font,title,width/2,10,0xFFFFFFFF);super.render(g,mx,my,partial);}
}
