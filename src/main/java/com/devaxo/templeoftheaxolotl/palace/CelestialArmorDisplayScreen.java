package com.devaxo.templeoftheaxolotl.palace;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Small, explicit four-slot equipment screen with an atomic swap control. */
public final class CelestialArmorDisplayScreen extends AbstractContainerScreen<CelestialArmorDisplayMenu> {
 public CelestialArmorDisplayScreen(CelestialArmorDisplayMenu menu,Inventory inventory,Component title){
   super(menu,inventory,title);imageWidth=176;imageHeight=194;titleLabelX=8;titleLabelY=7;inventoryLabelX=8;inventoryLabelY=101;
 }
 @Override protected void init(){super.init();addRenderableWidget(Button.builder(Component.literal("Swap Full Set"),b->{
   if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);
 }).bounds(leftPos+6,topPos+57,82,18).build());
 addRenderableWidget(Button.builder(Component.literal("Size"),b->send(1)).bounds(leftPos+90,topPos+57,38,18).build());
 addRenderableWidget(Button.builder(Component.literal("Glass"),b->send(2)).bounds(leftPos+130,topPos+57,40,18).build());
 addRenderableWidget(new net.minecraft.client.gui.components.AbstractSliderButton(leftPos+8,topPos+78,160,18,Component.empty(),(menu.rotation+90)/180.0){
  @Override protected void updateMessage(){int n=(int)Math.round(value*180-90);if(Math.abs(n)<=2)n=0;setMessage(Component.literal("Rotation: "+n+"°"));}
  @Override protected void applyValue(){int n=(int)Math.round(value*180-90);if(Math.abs(n)<=2){n=0;value=.5;}net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.devaxo.templeoftheaxolotl.network.ArmorDisplayRotationPayload(n));}
 });}
 private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
 private void frame(GuiGraphics g,int x,int y){g.fill(x-1,y-1,x+17,y+17,0xffad9b6e);g.fill(x,y,x+16,y+16,0xff13283b);}
 @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY){
   g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff10283c);
   g.fill(leftPos+2,topPos+2,leftPos+imageWidth-2,topPos+imageHeight-2,0xff265267);
   for(int i=0;i<4;i++)frame(g,leftPos+52+i*25,topPos+35);
   for(int row=0;row<3;row++)for(int col=0;col<9;col++)frame(g,leftPos+8+col*18,topPos+112+row*18);
   for(int col=0;col<9;col++)frame(g,leftPos+8+col*18,topPos+170);
 }
 @Override protected void renderLabels(GuiGraphics g,int mx,int my){g.drawString(font,title,8,7,0xFFB7F7FF,false);g.drawString(font,playerInventoryTitle,8,101,0xFFB7F7FF,false);}
 @Override public void render(GuiGraphics g,int mx,int my,float partial){renderBackground(g,mx,my,partial);super.render(g,mx,my,partial);renderTooltip(g,mx,my);}
}
