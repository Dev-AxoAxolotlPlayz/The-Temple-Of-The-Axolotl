package com.devaxo.templeoftheaxolotl.reef;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class CelestialGrindstoneScreen extends AbstractContainerScreen<CelestialGrindstoneMenu> {
    private static final net.minecraft.resources.ResourceLocation COSMIC_BACKGROUND =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/gui/celestial_grindstone_background.png");
    private Button autoButton,filterButton;
    public CelestialGrindstoneScreen(CelestialGrindstoneMenu menu,Inventory inventory,Component title){
        super(menu,inventory,title);
        imageWidth=264;imageHeight=234;titleLabelX=25;titleLabelY=10;inventoryLabelX=40;inventoryLabelY=133;
    }
    private void send(int action){
        if(minecraft!=null && minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,action);
    }
    @Override protected void init(){
        super.init();
        autoButton=addRenderableWidget(Button.builder(Component.literal("Auto: OFF"), b->send(0))
                .bounds(leftPos+14,topPos+86,78,19).build());
        filterButton=addRenderableWidget(Button.builder(Component.literal("Whitelist"), b->send(1))
                .bounds(leftPos+99,topPos+86,76,19).build());
        addRenderableWidget(Button.builder(Component.literal("Collect XP"), b->send(2))
                .bounds(leftPos+14,topPos+112,101,18).build());
    }
    @Override protected void containerTick(){
        super.containerTick();
        if(autoButton!=null)autoButton.setMessage(Component.literal(menu.automation()?"Auto: ON":"Auto: OFF"));
        if(filterButton!=null)filterButton.setMessage(Component.literal(menu.whitelist()?"Whitelist":"Blacklist"));
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY){
        int x=leftPos,y=topPos;
        g.blit(COSMIC_BACKGROUND,x,y,0,0,imageWidth,imageHeight,imageWidth,imageHeight);
        g.drawString(font,"Celestial Grindstone",x+25,y+15,0xffd6fdff,false);
        for(int[] s:new int[][]{{40,50},{69,50},{133,50}}){
            g.fill(x+s[0]-2,y+s[1]-2,x+s[0]+18,y+s[1]+18,0xff6fe7f4);
            g.fill(x+s[0],y+s[1],x+s[0]+16,y+s[1]+16,0xff12384b);
        }
        g.drawString(font,"→",x+107,y+54,0xff9dffff,false);
        g.drawString(font,"Filter specimens",x+179,y+31,0xffc8faff,false);
        for(int i=0;i<9;i++){
            int xx=x+181+i%3*18,yy=y+43+i/3*18;
            g.fill(xx-1,yy-1,xx+17,yy+17,0xff4ea7bb);
            g.fill(xx,yy,xx+16,yy+16,0xff163447);
        }
        g.drawString(font,"Stored XP: "+menu.xpAmount(),x+123,y+117,0xffa3f5ca,false);
        g.drawString(font,"Inventory",x+40,y+133,0xffc6faff,false);
        for(int row=0;row<4;row++)for(int col=0;col<9;col++){
            int xx=x+40+col*18,yy=y+(row==3?205:147+row*18);
            g.fill(xx-1,yy-1,xx+17,yy+17,0xff43849a);
            g.fill(xx,yy,xx+16,yy+16,0xff123046);
        }
    }
    @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY){}
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        renderBackground(g,mouseX,mouseY,partial);
        super.render(g,mouseX,mouseY,partial);
        renderTooltip(g,mouseX,mouseY);
    }
}
