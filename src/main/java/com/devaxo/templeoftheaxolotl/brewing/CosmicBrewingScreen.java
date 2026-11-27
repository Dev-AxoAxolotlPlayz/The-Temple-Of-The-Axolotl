package com.devaxo.templeoftheaxolotl.brewing;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Filters form a separate rail, with independent whitelist/blacklist modes. */
public final class CosmicBrewingScreen extends AbstractContainerScreen<CosmicBrewingMenu> {
    private static final net.minecraft.resources.ResourceLocation COSMIC_BACKGROUND =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                    "temple_of_the_axolotl", "textures/gui/cosmic_brewing_background.png");
    private Button modulesButton, discsButton, moduleModeButton, discModeButton;

    public CosmicBrewingScreen(CosmicBrewingMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth=320;
        imageHeight=296;
        inventoryLabelX=77;
        inventoryLabelY=201;
    }

    private void send(int action){
        if(minecraft!=null && minecraft.gameMode!=null)
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,action);
    }

    @Override protected void init(){
        super.init();
        moduleModeButton=addRenderableWidget(Button.builder(Component.literal("Whitelist"), b->send(3))
            .bounds(leftPos+11,topPos+69,89,17).build());
        modulesButton=addRenderableWidget(Button.builder(Component.literal("Modules OFF"), b->send(1))
            .bounds(leftPos+11,topPos+88,89,17).build());
        discModeButton=addRenderableWidget(Button.builder(Component.literal("Whitelist"), b->send(4))
            .bounds(leftPos+11,topPos+140,89,17).build());
        discsButton=addRenderableWidget(Button.builder(Component.literal("CDs OFF"), b->send(2))
            .bounds(leftPos+11,topPos+159,89,17).build());
        addRenderableWidget(Button.builder(Component.literal("Withdraw Ichor"), b->send(0))
            .bounds(leftPos+204,topPos+178,106,18).build());
    }

    @Override protected void containerTick(){
        super.containerTick();
        if(modulesButton!=null)
            modulesButton.setMessage(Component.literal(menu.autoModules()?"Modules ON":"Modules OFF"));
        if(discsButton!=null)
            discsButton.setMessage(Component.literal(menu.autoDiscs()?"CDs ON":"CDs OFF"));
        if(moduleModeButton!=null)
            moduleModeButton.setMessage(Component.literal(menu.moduleWhitelist()?"Whitelist":"Blacklist"));
        if(discModeButton!=null)
            discModeButton.setMessage(Component.literal(menu.discWhitelist()?"Whitelist":"Blacklist"));
    }

    private void slotFrame(GuiGraphics g,int px,int py){
        int x=leftPos+px,y=topPos+py;
        g.fill(x-2,y-2,x+18,y+18,0xff9c8aa9);
        g.fill(x,y,x+16,y+16,0xff172b47);
    }

    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        int x=leftPos,y=topPos;
        g.blit(COSMIC_BACKGROUND,x,y,0,0,imageWidth,imageHeight,imageWidth,imageHeight);
        // Preserve the gold/framed cosmic background while keeping all control
        // zones readable. Translucent panels leave the starfield visible.
        g.fill(x+5,y+5,x+315,y+198,0xcc19152c);
        g.fill(x+8,y+8,x+312,y+30,0xdd302044);
        g.drawString(font,"Cosmic Brewing Stand",x+104,y+14,0xffffd69b,false);

        // Left rail: two completely independent categories, with distinct mode and
        // enable controls. Slots are identical to the server container coordinates.
        g.fill(x+7,y+33,x+103,y+193,0xdb183249);
        g.drawString(font,"Module filters",x+12,y+36,0xffc6f7ff,false);
        g.drawString(font,"CD filters",x+12,y+107,0xffc6f7ff,false);
        for(int f=0;f<8;f++)
            slotFrame(g,12+(f%4)*18,49+(f/4)*70);

        // Main station slots. Labels and charge readouts don't cover slots.
        g.fill(x+106,y+33,x+313,y+198,0xdd25203d);
        g.drawString(font,"Shard",x+124,y+38,0xffffdaa5,false);
        g.drawString(font,"Water",x+241,y+38,0xffffdaa5,false);
        g.drawString(font,"Input",x+124,y+88,0xffffdaa5,false);
        g.drawString(font,"Output",x+239,y+88,0xffffdaa5,false);
        g.drawString(font,"Heat",x+241,y+135,0xffffdaa5,false);
        g.drawString(font,"Bucket",x+276,y+135,0xffffdaa5,false);
        for(int[] slot:new int[][] {{128,53},{244,53},{128,103},{244,103},{244,151},{280,151}})
            slotFrame(g,slot[0],slot[1]);

        g.drawString(font,"Ichor: "+menu.ichor()+"/16000",x+111,y+135,0xffe9c6ff,false);
        g.fill(x+111,y+151,x+228,y+161,0xff090b18);
        g.fill(x+112,y+152,x+112+(115*Math.min(16000,menu.ichor())/16000),y+160,0xff8749cc);
        g.drawString(font,"Target 8000 mB",x+111,y+165,0xffc9b8e4,false);
        g.drawString(font,"Heat: "+menu.heat(),x+111,y+179,0xffffd69b,false);
        g.drawString(font,"W: "+menu.water()+"  C: "+menu.catalyst(),x+111,y+190,0xffc6f7ff,false);

        g.drawString(font,"Inventory",x+77,y+201,0xffcab8d5,false);
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)
            inventoryFrame(g,77+c*18,211+r*18);
        for(int c=0;c<9;c++)
            inventoryFrame(g,77+c*18,269);
    }

    private void inventoryFrame(GuiGraphics g,int x,int y){
        g.fill(leftPos+x-1,topPos+y-1,leftPos+x+17,topPos+y+17,0xff70617e);
        g.fill(leftPos+x,topPos+y,leftPos+x+16,topPos+y+16,0xff28243b);
    }

    @Override protected void renderLabels(GuiGraphics g,int mx,int my){}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g,mx,my,partial);
        super.render(g,mx,my,partial);
        renderTooltip(g,mx,my);
    }
}
