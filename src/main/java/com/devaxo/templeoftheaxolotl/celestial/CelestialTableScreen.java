package com.devaxo.templeoftheaxolotl.celestial;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Side-by-side vanilla crafting and explicit, server-validated uncrafting. */
public final class CelestialTableScreen extends AbstractContainerScreen<CelestialTableMenu> {
    private static final net.minecraft.resources.ResourceLocation COSMIC_BACKGROUND =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/gui/celestial_table_background.png");
    private Button undo;
    public CelestialTableScreen(CelestialTableMenu menu,Inventory inventory,Component title){
        super(menu,inventory,title);
        imageWidth=278;imageHeight=244;titleLabelX=15;titleLabelY=10;inventoryLabelX=59;inventoryLabelY=134;
    }
    @Override protected void init(){
        super.init();
        undo=addRenderableWidget(Button.builder(Component.literal("Uncraft (500 XP)"),button -> {
            if(minecraft!=null && minecraft.gameMode!=null)
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);
        }).bounds(leftPos+145,topPos+109,116,20)
             .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Item requires >75% remaining durability"))).build());
    }
    @Override protected void containerTick(){
        super.containerTick();
        if(undo!=null)undo.active=menu.hasReversePreview();
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY){
        int x=leftPos,y=topPos;
        g.blit(COSMIC_BACKGROUND,x,y,0,0,imageWidth,imageHeight,imageWidth,imageHeight);
        g.drawString(font,"Celestial Table",x+15,y+15,0xffd9f8ff,false);
        g.drawString(font,"3x3 Crafting",x+27,y+35,0xffbfeefa,false);
        g.drawString(font,"Uncraft  >  Refund",x+148,y+35,0xffbfeefa,false);
        for(int i=0;i<9;i++)slotFrame(g,x+28+(i%3)*18,y+48+(i/3)*18,0xff66bece);
        slotFrame(g,x+105,y+66,0xffcbba77);
        slotFrame(g,x+151,y+48,0xffcbba77);
        for(int i=0;i<9;i++)slotFrame(g,x+198+(i%3)*18,y+48+(i/3)*18,0xff66bece);
        g.drawString(font,"→",x+86,y+70,0xffa7ffff,false);
        g.drawString(font,"→",x+177,y+54,0xffa7ffff,false);
        g.drawString(font,"Durability >75%",x+148,y+94,0xff9bc8da,false);
        g.drawString(font,"Inventory",x+59,y+134,0xffbfeefa,false);
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)slotFrame(g,x+59+c*18,y+148+r*18,0xff3e7a91);
        for(int c=0;c<9;c++)slotFrame(g,x+59+c*18,y+206,0xff3e7a91);
    }
    private static void slotFrame(GuiGraphics g,int x,int y,int border){
        g.fill(x-1,y-1,x+17,y+17,border);
        g.fill(x,y,x+16,y+16,0xff123047);
    }
    @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY){}
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        renderBackground(g,mouseX,mouseY,partial);
        super.render(g,mouseX,mouseY,partial);
        renderTooltip(g,mouseX,mouseY);
    }
}
