package com.devaxo.templeoftheaxolotl.workstation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class KelpDriveScreen extends AbstractContainerScreen<KelpDriveMenu>{
 private Button push,pull,xp,direct;
 public KelpDriveScreen(KelpDriveMenu m,Inventory i,Component t){super(m,i,t);imageWidth=354;imageHeight=194;inventoryLabelX=97;inventoryLabelY=100;}
 @Override protected void init(){super.init();push=button(0,8);pull=button(1,186);direct=addRenderableWidget(Button.builder(Component.literal("Output: OFF"),b->{if(minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,3);}).bounds(leftPos+150,topPos+4,106,14).build());xp=addRenderableWidget(Button.builder(Component.literal("Claim XP"),b->{if(minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,2);}).bounds(leftPos+260,topPos+4,86,14).build());}
 private Button button(int i,int x){return addRenderableWidget(Button.builder(Component.literal(""),b->{if(minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,i);}).bounds(leftPos+x,topPos+85,162,18).build());}
 @Override protected void containerTick(){super.containerTick();direct.setMessage(Component.literal("Output: "+(menu.enabled(4)?"ON":"OFF")));xp.setMessage(Component.literal("XP: "+menu.storedXp()));xp.active=menu.storedXp()>0;push.setMessage(Component.literal("Push: "+(menu.enabled(0)?"ON":"OFF")));pull.setMessage(Component.literal("Pull: "+(menu.enabled(1)?"ON":"OFF")));}
 @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xff142b31);g.fill(leftPos+3,topPos+3,leftPos+imageWidth-3,topPos+imageHeight-3,0xff38645e);g.drawString(font,"Ingredients",leftPos+8,topPos+19,0xffd1ffed,false);g.drawString(font,"Outputs",leftPos+186,topPos+19,0xffd1ffed,false);for(var slot:menu.slots){int x=leftPos+slot.x,y=topPos+slot.y;g.fill(x-1,y-1,x+17,y+17,0xff102b2c);g.fill(x,y,x+16,y+16,0xff67867c);}}
 @Override public void render(GuiGraphics g,int x,int y,float partial){super.render(g,x,y,partial);renderTooltip(g,x,y);}

 @Override protected void renderLabels(GuiGraphics g,int mx,int my){
    g.drawString(font,title,titleLabelX,titleLabelY,0xFFB7F7FF,false);
    g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0xFFB7F7FF,false);
 }
}