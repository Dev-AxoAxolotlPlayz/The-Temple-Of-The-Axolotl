package com.devaxo.templeoftheaxolotl.palace;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Small, explicit four-slot equipment screen with an atomic swap control. */
public final class CelestialArmorDisplayScreen extends AbstractContainerScreen<CelestialArmorDisplayMenu> {
 public CelestialArmorDisplayScreen(CelestialArmorDisplayMenu menu,Inventory inventory,Component title){
   super(menu,inventory,title);imageWidth=176;imageHeight=166;titleLabelX=8;titleLabelY=7;inventoryLabelX=8;inventoryLabelY=73;
 }
 @Override protected void init(){super.init();addRenderableWidget(Button.builder(Component.literal("Swap Full Set"),b->{
   if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);
 }).bounds(leftPos+38,topPos+57,100,20).build());}
 private void frame(GuiGraphics g,int x,int y){g.fill(x-1,y-1,x+17,y+17,0xffad9b6e);g.fill(x,y,x+16,y+16,0xff13283b);}
 @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY){
   g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff10283c);
   g.fill(leftPos+2,topPos+2,leftPos+imageWidth-2,topPos+imageHeight-2,0xff265267);
   for(int i=0;i<4;i++)frame(g,leftPos+52+i*25,topPos+35);
   for(int row=0;row<3;row++)for(int col=0;col<9;col++)frame(g,leftPos+8+col*18,topPos+84+row*18);
   for(int col=0;col<9;col++)frame(g,leftPos+8+col*18,topPos+142);
 }
 @Override protected void renderLabels(GuiGraphics g,int mx,int my){g.drawString(font,title,8,7,0xffddf8ff,false);}
 @Override public void render(GuiGraphics g,int mx,int my,float partial){renderBackground(g,mx,my,partial);super.render(g,mx,my,partial);renderTooltip(g,mx,my);}
}
