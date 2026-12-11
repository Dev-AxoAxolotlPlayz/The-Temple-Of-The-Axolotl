package com.devaxo.templeoftheaxolotl.reef;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
public final class ReefSelectionScreen extends AbstractContainerScreen<ChestMenu>{
 public ReefSelectionScreen(ChestMenu m,Inventory i,Component t){super(m,i,t);imageWidth=176;imageHeight=168;inventoryLabelY=74;}
 @Override protected void renderBg(GuiGraphics g,float tick,int mx,int my){g.fill(leftPos,topPos,leftPos+176,topPos+168,0xff151e31);g.fill(leftPos+2,topPos+2,leftPos+174,topPos+166,0xff275266);g.renderOutline(leftPos+1,topPos+1,174,166,0xff84d1de);for(var s:menu.slots){int x=leftPos+s.x,y=topPos+s.y;g.fill(x-1,y-1,x+17,y+17,0xff83aab8);g.fill(x,y,x+16,y+16,0xff182b40);}}
 @Override protected void renderLabels(GuiGraphics g,int x,int y){g.drawString(font,title,8,6,0xFFB7F7FF,false);g.drawString(font,playerInventoryTitle,8,74,0xFFB7F7FF,false);}
 @Override public void render(GuiGraphics g,int x,int y,float t){renderBackground(g,x,y,t);super.render(g,x,y,t);renderTooltip(g,x,y);}
}