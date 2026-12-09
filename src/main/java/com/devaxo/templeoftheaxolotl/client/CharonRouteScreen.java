package com.devaxo.templeoftheaxolotl.client;
import com.devaxo.templeoftheaxolotl.underworld.CharonRoutePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
public final class CharonRouteScreen extends Screen {
 private static final String[] NAMES={"Shores of the Lost","Asphodel Meadows","Fields of Mourning","Tartarus","Elysium"};
 private boolean aboard(){var p=Minecraft.getInstance().player;return p!=null&&p.getVehicle() instanceof com.devaxo.templeoftheaxolotl.underworld.CharonFerryEntity;}
 private final CharonRoutePayload.Open data;private int selected=-1;private Button confirm;
 private CharonRouteScreen(CharonRoutePayload.Open data){super(Component.literal("Charon - Passage of the Styx"));this.data=data;}
 public static void open(CharonRoutePayload.Open p){Minecraft.getInstance().setScreen(new CharonRouteScreen(p));}
 @Override protected void init(){int x=width/2-136,y=height/2-79;for(int i=0;i<4;i++){for(int side=0;side<2;side++){final int n=i*2+side;var b=Button.builder(Component.literal(n==data.current()?(aboard()?"Target":"Here"):side==0?"West bank":"East bank"),button->{selected=n;confirm.active=true;confirm.setMessage(Component.literal((aboard()?"Reroute: ":"Board: ")+(n%2==0?"West":"East")));}).bounds(x+154+side*60,y+18+i*22,58,20).build();b.active=(data.mask()&(1<<n))!=0;addRenderableWidget(b);}}var island=Button.builder(Component.literal("Island dock"),b->{selected=8;confirm.active=true;confirm.setMessage(Component.literal(aboard()?"Reroute: Elysium":"Board: Elysium"));}).bounds(x+154,y+106,118,20).build();island.active=(data.mask()&256)!=0;addRenderableWidget(island);confirm=Button.builder(Component.literal(aboard()?"Change destination":"Board ferry"),b->{if(selected>=0){PacketDistributor.sendToServer(new CharonRoutePayload.Choose(selected));onClose();}}).bounds(x+72,y+133,120,20).build();confirm.active=false;addRenderableWidget(confirm);}
 @Override public void render(GuiGraphics g,int mx,int my,float partial){renderBackground(g,mx,my,partial);int x=width/2-136,y=height/2-79;g.fill(x-8,y-20,x+280,y+158,0xE0122229);g.drawCenteredString(font,title,width/2,y-13,0xFFBDEAE8);for(int i=0;i<5;i++){g.drawString(font,NAMES[i],x,y+24+i*22,selected/2==i&&selected>=0?0xFFFFD993:0xFFE6F2ED,false);}super.render(g,mx,my,partial);}
 @Override public boolean isPauseScreen(){return false;}
}
