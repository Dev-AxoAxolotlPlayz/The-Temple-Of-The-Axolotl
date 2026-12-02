package com.devaxo.templeoftheaxolotl.client;
import com.devaxo.templeoftheaxolotl.quest.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
public final class QuestScreen extends Screen {
 private static long completed;private int chapter=0,selected=-1;
 public QuestScreen(){super(Component.literal("Temple Progression"));}
 public static void receive(QuestPayload p){completed=p.bits();if(p.open())Minecraft.getInstance().setScreen(new QuestScreen());else if(Minecraft.getInstance().screen instanceof QuestScreen s)s.rebuildWidgets();}
 private boolean done(int id){return (completed&(1L<<id))!=0;}
 @Override protected void init(){int start=QuestCatalog.START[chapter],end=QuestCatalog.START[chapter+1];int left=Math.max(8,(width-280)/2),top=56;int step=Math.min(35,Math.max(18,(height-105)/4));
  addRenderableWidget(Button.builder(Component.literal("<"),b->{chapter=(chapter+4)%5;selected=-1;rebuildWidgets();}).bounds(left,22,24,20).build());
  addRenderableWidget(Button.builder(Component.literal(">"),b->{chapter=(chapter+1)%5;selected=-1;rebuildWidgets();}).bounds(left+256,22,24,20).build());
  for(int id=start;id<end;id++){int q=id;int i=id-start;var b=Button.builder(Component.literal((done(id)?"✓ ":"")+String.format("%02d",id+1)),w->selected=q).bounds(left+28+(i%4)*60,top+(i/4)*step,44,18).build();addRenderableWidget(b);}
 }
 @Override public void render(GuiGraphics g,int mx,int my,float pt){g.fill(0,0,width,height,0xEE101827);g.drawCenteredString(font,title,width/2,5,0xFFE9D7FF);
  g.drawCenteredString(font,QuestCatalog.CHAPTERS[chapter],width/2,28,0xFFBDEFFF);
  if(chapter==4)g.drawCenteredString(font,"Further roadmap pending",width/2,70,0xFFBBBBBB);
  int start=QuestCatalog.START[chapter],end=QuestCatalog.START[chapter+1],left=Math.max(8,(width-280)/2),step=Math.min(35,Math.max(18,(height-105)/4));
  // Connections show documented chapter grouping, not unapproved prerequisite locks.
  for(int i=0;i<end-start;i++){int x=left+50+(i%4)*60,y=65+(i/4)*step;g.fill(x-24,y,x+24,y+1,0xFF4D7180);if(i>=4)g.fill(x,y-step,x+1,y,0xFF4D7180);}
  super.render(g,mx,my,pt);if(selected>=0){var q=QuestCatalog.ALL[selected];int y=height-48;g.drawCenteredString(font,q.title(),width/2,y,done(selected)?0xFF75E8A5:0xFFFFD88A);g.drawWordWrap(font,Component.literal(q.requirement()),left,y+12,280,0xFFE6ECF2);}
  g.drawCenteredString(font,Long.bitCount(completed)+" / 44 completed",width/2,height-12,0xFFBDEFFF);
 }
 @Override public boolean isPauseScreen(){return false;}
}
