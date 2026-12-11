package com.devaxo.templeoftheaxolotl.workstation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
public final class DungeonFoodBarrelScreen extends AbstractContainerScreen<DungeonFoodBarrelMenu> {
 private static final ResourceLocation BG=ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");
 public DungeonFoodBarrelScreen(DungeonFoodBarrelMenu m,Inventory i,Component title){super(m,i,title);imageHeight=166;inventoryLabelY=72;}
 @Override protected void init(){super.init();addRenderableWidget(Button.builder(Component.literal("Send to Pantry"),b->{if(minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);}).bounds(leftPos+imageWidth-98,topPos-19,98,18).build());}
 @Override protected void renderLabels(GuiGraphics g,int x,int y){g.drawString(font,title,titleLabelX,titleLabelY,0xFFB7F7FF,false);g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0xFFB7F7FF,false);}
 @Override protected void renderBg(GuiGraphics g,float pt,int mx,int my){g.blit(BG,leftPos,topPos,0,0,imageWidth,71);g.blit(BG,leftPos,topPos+71,0,126,imageWidth,96);}
 @Override public void render(GuiGraphics g,int x,int y,float pt){super.render(g,x,y,pt);renderTooltip(g,x,y);}
}
