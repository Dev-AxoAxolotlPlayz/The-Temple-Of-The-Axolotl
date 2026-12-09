package com.devaxo.templeoftheaxolotl.client;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.network.PacketDistributor;
import com.devaxo.templeoftheaxolotl.network.AxoliteCompassPayload;
public final class AxoliteCompassScreen extends Screen {
 private final CompoundTag data;private final Screen parent;private boolean biome;private int offset;private String selected="";private EditBox search;
 private final List<String> structures,biomes;
 private AxoliteCompassScreen(CompoundTag d,Screen parent){super(Component.literal("Axolite Compass"));this.data=d;this.parent=parent;structures=read(d,"structures");biomes=read(d,"biomes");selected=d.getString("selected");biome=d.getBoolean("biome")&&d.getBoolean("upgraded");}
 private static List<String> read(CompoundTag d,String key){var list=d.getList(key,8);var out=new ArrayList<String>();for(int i=0;i<list.size();i++)out.add(list.getString(i));return out;}
 public static void open(CompoundTag d){var mc=Minecraft.getInstance();mc.setScreen(new AxoliteCompassScreen(d,mc.screen));}
 @Override protected void init(){int x=width/2-110,y=height/2-87;search=new EditBox(font,x,y+24,220,18,Component.literal("Search"));search.setResponder(s->offset=0);addRenderableWidget(search);addRenderableWidget(Button.builder(Component.literal("Structures"),b->{biome=false;offset=0;search.setValue("");}).bounds(x,y,108,20).build());if(data.getBoolean("upgraded"))addRenderableWidget(Button.builder(Component.literal("Biomes"),b->{biome=true;offset=0;search.setValue("");}).bounds(x+112,y,108,20).build());addRenderableWidget(Button.builder(Component.literal("Locate"),b->{if(!selected.isEmpty()&&entries().contains(selected)){PacketDistributor.sendToServer(new AxoliteCompassPayload.Request(data.getInt("source"),false,biome,selected));onClose();}}).bounds(x,y+151,108,20).build());addRenderableWidget(Button.builder(Component.literal("Back"),b->onClose()).bounds(x+112,y+151,108,20).build());}
 private List<String> entries(){String q=search==null?"":search.getValue().toLowerCase(Locale.ROOT);return (biome?biomes:structures).stream().filter(s->display(s).toLowerCase(Locale.ROOT).contains(q)||s.toLowerCase(Locale.ROOT).contains(q)).toList();}
 private static String display(String s){return s.startsWith("@")?s.substring(1):s.replace('_',' ');}
 private boolean backgroundDrawn;
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float partial){if(backgroundDrawn)return;backgroundDrawn=true;super.renderBackground(g,mx,my,partial);}
 @Override public void render(GuiGraphics g,int mx,int my,float partial){backgroundDrawn=false;renderBackground(g,mx,my,partial);int x=width/2-110,y=height/2-87;g.fill(x-5,y-20,x+225,y+176,0xF0112330);g.drawCenteredString(font,"Axolite Compass",width/2,y-14,0xFF58DCC2);var items=entries();offset=Math.max(0,Math.min(offset,Math.max(0,items.size()-7)));for(int i=0;i<7&&offset+i<items.size();i++){String key=items.get(offset+i);int row=y+45+i*14;g.fill(x,row,x+220,row+13,key.equals(selected)?0xFF28685B:0xFF20394A);g.drawString(font,font.plainSubstrByWidth(display(key),214),x+3,row+2,0xFFE0F5EF,false);}super.render(g,mx,my,partial);}
 @Override public boolean mouseClicked(double mx,double my,int button){int x=width/2-110,y=height/2-42;int index=(int)((my-y)/14);var items=entries();if(button==0&&mx>=x&&mx<x+220&&my>=y&&index>=0&&index<7&&offset+index<items.size()){selected=items.get(offset+index);return true;}return super.mouseClicked(mx,my,button);}
 @Override public boolean mouseScrolled(double mx,double my,double dx,double dy){offset=Math.max(0,Math.min(Math.max(0,entries().size()-7),offset-(int)Math.signum(dy)));return true;}
 @Override public void onClose(){Minecraft.getInstance().setScreen(parent);}
 @Override public boolean isPauseScreen(){return false;}
}
