package com.devaxo.templeoftheaxolotl.workstation;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class AnemoneExporterScreen extends AbstractContainerScreen<AnemoneExporterMenu>{
    public AnemoneExporterScreen(AnemoneExporterMenu m,Inventory i,Component t){super(m,i,t);imageWidth=176;imageHeight=168;inventoryLabelY=74;}
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff243044);g.renderOutline(leftPos,topPos,imageWidth,imageHeight,0xffb987c9);
        g.drawString(font,"9 ghost filters",leftPos+8,topPos+25,0xffe3b6ef,false);g.drawString(font,"Right-click to clear",leftPos+8,topPos+59,0xffb9dce0,false);
        int index=0;for(var slot:menu.slots){int x=leftPos+slot.x,y=topPos+slot.y;g.fill(x-1,y-1,x+17,y+17,0xff101a2d);g.fill(x,y,x+16,y+16,index++<9?0xff795886:0xff526776);}
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){g.drawString(font,title,titleLabelX,titleLabelY,0xFFB7F7FF,false);g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0xFFB7F7FF,false);}
    @Override public void render(GuiGraphics g,int x,int y,float partial){super.render(g,x,y,partial);renderTooltip(g,x,y);}
}
