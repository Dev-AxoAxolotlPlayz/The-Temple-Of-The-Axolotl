package com.devaxo.templeoftheaxolotl.workstation;
import java.util.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class CelestialEnchanterScreen extends AbstractContainerScreen<CelestialEnchanterMenu>{
 private int scroll;private final List<Integer> visible=new ArrayList<>();private Button minus,plus,apply;
 public CelestialEnchanterScreen(CelestialEnchanterMenu m,Inventory i,Component t){super(m,i,t);imageWidth=290;imageHeight=219;inventoryLabelX=64;inventoryLabelY=125;}
 private void send(int id){if(minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
 @Override protected void init(){super.init();minus=addRenderableWidget(Button.builder(Component.literal("-"),b->send(0)).bounds(leftPos+12,topPos+54,19,18).build());plus=addRenderableWidget(Button.builder(Component.literal("+"),b->send(1)).bounds(leftPos+33,topPos+54,19,18).build());apply=addRenderableWidget(Button.builder(Component.literal("Enchant"),b->send(2)).bounds(leftPos+209,topPos+96,73,18).build());addRenderableWidget(Button.builder(Component.literal("Reset"),b->send(3)).bounds(leftPos+8,topPos+96,52,18).build());}
 private void rebuild(){visible.clear();for(int i=0;i<menu.choices().size();i++)if(menu.visible(i))visible.add(i);scroll=Math.max(0,Math.min(scroll,Math.max(0,visible.size()-6)));}
 @Override protected void containerTick(){super.containerTick();rebuild();boolean enabled=!menu.input().isEmpty()&&menu.selected()<menu.choices().size()&&menu.available(menu.selected());minus.active=enabled;plus.active=enabled;apply.active=menu.getSlot(1).hasItem();}
 @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){rebuild();int x=leftPos,y=topPos;g.fill(x,y,x+imageWidth,y+imageHeight,menu.cosmic()?0xff3a2c16:0xff19213b);g.fill(x+3,y+3,x+imageWidth-3,y+imageHeight-3,menu.cosmic()?0xff695331:0xff304665);for(var s:menu.slots){int sx=x+s.x,sy=y+s.y;g.fill(sx-1,sy-1,sx+17,sy+17,0xff101b2f);g.fill(sx,sy,sx+16,sy+16,0xff58788b);}g.drawString(font,"Input",x+8,y+19,0xffa4f7ec,false);g.drawString(font,"Preview",x+240,y+19,0xffa4f7ec,false);g.fill(x+60,y+20,x+231,y+92,0xff142536);for(int n=0;n<6&&scroll+n<visible.size();n++){int i=visible.get(scroll+n),yy=y+21+12*n;boolean select=menu.selected()==i;g.fill(x+61,yy,x+230,yy+11,!menu.available(i)?0xff192126:select?0xff357e7f:0xff243d50);var h=menu.choices().get(i);String label=Enchantment.getFullname(h,Math.max(1,menu.target(i))).getString();if(menu.target(i)==0)label=h.value().description().getString()+" 0";g.drawString(font,font.plainSubstrByWidth(label,162),x+64,yy+1,menu.available(i)?0xffefffff:0xff68747d,false);}g.drawString(font,"XP: "+menu.cost(),x+66,y+103,0xffa4f7ec,false);}
 @Override public boolean mouseClicked(double x,double y,int button){if(button==0&&x>=leftPos+60&&x<leftPos+231&&y>=topPos+21&&y<topPos+93){int n=scroll+(int)(y-topPos-21)/12;if(n<visible.size()){if(menu.available(visible.get(n)))send(10+visible.get(n));return true;}}return super.mouseClicked(x,y,button);}
 @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){if(x>=leftPos+60&&x<leftPos+231&&y>=topPos+20&&y<topPos+93){scroll=Math.max(0,Math.min(Math.max(0,visible.size()-6),scroll-(int)Math.signum(vertical)));return true;}return super.mouseScrolled(x,y,horizontal,vertical);}
 @Override public void render(GuiGraphics g,int mx,int my,float partial){super.render(g,mx,my,partial);renderTooltip(g,mx,my);}

 @Override protected void renderLabels(GuiGraphics g,int mx,int my){
    g.drawString(font,title,titleLabelX,titleLabelY,0xFFB7F7FF,false);
    g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0xFFB7F7FF,false);
 }
}