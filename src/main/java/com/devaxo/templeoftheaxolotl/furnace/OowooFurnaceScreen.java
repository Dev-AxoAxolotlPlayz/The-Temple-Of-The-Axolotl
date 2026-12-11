package com.devaxo.templeoftheaxolotl.furnace;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class OowooFurnaceScreen extends AbstractContainerScreen<OowooFurnaceMenu>{
 public OowooFurnaceScreen(OowooFurnaceMenu m,Inventory i,Component t){super(m,i,t);imageWidth=254;imageHeight=206;inventoryLabelX=46;inventoryLabelY=112;}
 private void slot(GuiGraphics g,int x,int y){g.fill(x-1,y-1,x+17,y+17,0xFF08191F);g.fill(x,y,x+16,y+16,0xFF406471);}
 @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){int x=leftPos,y=topPos;g.fill(x,y,x+254,y+206,0xFF10262F);g.fill(x+4,y+4,x+250,y+202,0xFF264652);for(int i=0;i<9;i++)slot(g,x+8+i%3*18,y+24+i/3*18);slot(g,x+26,y+84);for(int i=0;i<27;i++)slot(g,x+82+i%9*18,y+24+i/9*18);for(int j=0;j<3;j++)for(int i=0;i<9;i++)slot(g,x+46+i*18,y+124+j*18);for(int i=0;i<9;i++)slot(g,x+46+i*18,y+182);g.drawString(font,menu.powered()?"OowoO network power":"Fuel: "+menu.credits()+" units",x+82,y+84,0xB6F4F2,false);g.fill(x+82,y+98,x+242,y+104,0xFF142830);int w=menu.duration()>0?Math.min(160,160*menu.progress()/menu.duration()):0;g.fill(x+82,y+98,x+82+w,y+104,0xFF6DD9CC);}
 @Override public void render(GuiGraphics g,int mx,int my,float partial){super.render(g,mx,my,partial);renderTooltip(g,mx,my);}

 @Override protected void renderLabels(GuiGraphics g,int mx,int my){
    g.drawString(font,title,titleLabelX,titleLabelY,0xFFB7F7FF,false);
    g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0xFFB7F7FF,false);
 }
}
