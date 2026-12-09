package com.devaxo.templeoftheaxolotl.client.guide;
import com.devaxo.templeoftheaxolotl.client.QuestScreen;
import com.devaxo.templeoftheaxolotl.quest.QuestCatalog;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.HolderLookup;
import vazkii.patchouli.api.*;
import java.util.function.UnaryOperator;
public final class QuestStatusComponent implements ICustomComponent {
 public String quest;private transient int x,y,id,page;
 public void onVariablesAvailable(UnaryOperator<IVariable> lookup,HolderLookup.Provider provider){try{id=Integer.parseInt(quest.startsWith("#")?lookup.apply(IVariable.wrap(quest,provider)).asString():quest);}catch(Exception ex){id=-1;}}
 public void build(int x,int y,int page){this.x=x;this.y=y;this.page=page;}
 public void onDisplayed(IComponentRenderContext ctx){if(id!=-1){var btn=net.minecraft.client.gui.components.Button.builder(net.minecraft.network.chat.Component.literal("Return to quest map"),b->QuestScreen.openIndex(id<0?-1:QuestCatalog.chapter(id))).bounds(x,y+48,110,18).build();ctx.addWidget(btn,page);}}
 public void render(GuiGraphics g,IComponentRenderContext ctx,float t,int mx,int my){var f=Minecraft.getInstance().font;boolean done=id<=-2?QuestScreen.auditDone(com.devaxo.templeoftheaxolotl.quest.QuestAudit.IDS[-id-2]):QuestScreen.completedQuest(id);g.drawString(f,done?"Completed":"Not completed",x,y,ctx.getTextColor(),false);int n=0;for(var q:QuestCatalog.ALL)if(QuestScreen.completedQuest(q.id()))n++;g.fill(x,y+18,x+106,y+25,0xFFB1AC99);g.fill(x,y+18,x+106*n/QuestCatalog.ALL.length,y+25,0xFF459D7E);g.drawString(f,n+" / "+QuestCatalog.ALL.length,x,y+29,ctx.getTextColor(),false);}
}
