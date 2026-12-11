package com.devaxo.templeoftheaxolotl.client;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import com.devaxo.templeoftheaxolotl.network.CelestialRadialActionPayload;
import java.util.*;
public final class EquipmentToggleScreen extends Screen {
 private final boolean armor;private int flags,x,y;private final List<String> labels=new ArrayList<>();
 public EquipmentToggleScreen(boolean armor){super(Component.literal(armor?"Armor Toggles":"Equipment Toggles"));this.armor=armor;}
 private boolean bit(int b){return (flags&(1<<b))!=0;}
 private void send(int action){PacketDistributor.sendToServer(new CelestialRadialActionPayload(action));}
 @Override protected void init(){flags=CelestialRadialWheel.toggleFlags();x=(width-290)/2;y=(height-190)/2;labels.clear();if(armor){if(bit(10))slider("Night Vision",bit(0)?1:0,1,0);if(bit(11))slider("Conduit Power",bit(1)?1:0,1,1);if(bit(20))slider("Hellbound",bit(21)?1:0,1,14);if(bit(26))slider("Gluttonous: "+new String[]{"Off","Ignore Health","Keep Saturation Full","Minimal Waste","Minimal Waste Until Hurt"}[Math.min(4,(flags>>>27)&7)],Math.min(4,(flags>>>27)&7),4,19);}else{if(bit(12)){slider("Mode: Combat / Mining",bit(2)?1:0,1,2);if(bit(25))slider("Treecapitator: Off / On / Lumber Chaining",(flags>>23)&3,2,16);slider("Sustainable Farming",bit(17)?1:0,1,10);}else if(bit(14)){slider("Mode: Loyalty / Riptide",bit(15)?1:0,1,9);if(!bit(15))slider("Homing",bit(22)?1:0,1,15);}}}
 private void slider(String label,int v,int max,int action){int dy=labels.size()*40;labels.add(label);addRenderableWidget(new AbstractSliderButton(x+12,y+42+dy,266,18,Component.empty(),v/(double)max){private int last=v;private void choose(double mx){value=Math.max(0,Math.min(max,(int)((mx-getX())*(max+1)/getWidth())))/(double)max;applyValue();updateMessage();}@Override public void onClick(double mx,double my){choose(mx);}@Override protected void onDrag(double mx,double my,double dx,double dy){choose(mx);}@Override public void renderWidget(GuiGraphics g,int mx,int my,float partial){int a=getX(),b=getY(),ww=getWidth(),hh=getHeight();g.fill(a,b,a+ww,b+hh,0xFF29313A);g.renderOutline(a,b,ww,hh,0xFF05090C);int selected=(int)Math.round(value*max);for(int i=0;i<=max;i++){int left=a+i*ww/(max+1),right=a+(i+1)*ww/(max+1);if(i==selected){g.fill(left+1,b+1,right-1,b+hh-1,0xFF647E89);g.renderOutline(left+1,b+1,right-left-2,hh-2,0xFF91D1D5);}String text=i==0?"O":max==1?"I":Integer.toString(i);g.drawCenteredString(font,text,(left+right)/2,b+(hh-8)/2,i==selected?0xFFFFFFFF:0xFFB3BBC0);}}@Override protected void updateMessage(){setMessage(Component.empty());}@Override protected void applyValue(){int next=(int)Math.round(value*max);value=next/(double)max;if(next!=last){last=next;send(max>=2?action+next:action);}}});}
 @Override public void tick(){if(CelestialRadialWheel.toggleFlags()!=flags){clearWidgets();init();}if(minecraft.player!=null&&minecraft.player.tickCount%20==0)send(-1);}
 @Override public void render(GuiGraphics g,int mx,int my,float partial){g.fill(x,y,x+290,y+190,0xEE162C3D);g.renderOutline(x,y,290,190,0xFF75C2C9);g.drawCenteredString(font,title,width/2,y+10,0xFFE3F8FA);for(int i=0;i<labels.size();i++)g.drawString(font,labels.get(i),x+12,y+30+i*40,0xFFE3F8FA);if(labels.isEmpty())g.drawCenteredString(font,"No valid toggles available.",width/2,y+85,0xFFB3BBC0);super.render(g,mx,my,partial);}
 @Override public boolean isPauseScreen(){return false;}
}
