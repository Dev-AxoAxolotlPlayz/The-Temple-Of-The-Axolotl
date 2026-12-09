package com.devaxo.templeoftheaxolotl.client;

import com.devaxo.templeoftheaxolotl.loot.TempleRewardMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Custom, self-drawn 54-slot reward vault. No vanilla chest inventory UI. */
public final class TempleRewardScreen extends AbstractContainerScreen<TempleRewardMenu> {
    private static final net.minecraft.resources.ResourceLocation ABYSS = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/gui/ethereal_abyss.png");

    public TempleRewardScreen(TempleRewardMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 184;
        this.inventoryLabelY = 9999; // This viewer intentionally has no player inventory.
        this.titleLabelX = 9;
        this.titleLabelY = 8;
    }
    private net.minecraft.client.gui.components.Button autoDeposit;
    @Override protected void init(){
        super.init();
        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("Temple"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);}).bounds(leftPos+7,topPos+20,80,18).build());
        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("World Cache"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,1);}).bounds(leftPos+89,topPos+20,80,18).build());
        autoDeposit=addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("Auto-deposit: OFF"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,2);}).bounds(leftPos+7,topPos+162,162,18).build());
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(menu.worldPage()&&button==0&&minecraft!=null&&minecraft.gameMode!=null){
            int col=(int)Math.floor((mx-leftPos-7)/18),row=(int)Math.floor((my-topPos-39)/18);
            if(col>=0&&col<9&&row>=0&&row<6){minecraft.gameMode.handleInventoryButtonClick(menu.containerId,(hasShiftDown()?200:100)+row*9+col);return true;}
        }
        return super.mouseClicked(mx,my,button);
    }
    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(ABYSS, leftPos, topPos, 0, 0, imageWidth, imageHeight, 326, 189);

        int left = leftPos, top = topPos;
        graphics.fill(left, top, left + imageWidth, top + imageHeight, 0x6020152E);
        graphics.fill(left + 3, top + 3, left + imageWidth - 3, top + imageHeight - 3, 0x503B2852);
        for (int i = 0; i < 54; i++) {
            int x = left + 7 + (i % 9) * 18;
            int y = top + 39 + (i / 9) * 18;
            graphics.fill(x, y, x + 18, y + 18, 0xFF8A73A4);
            graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF241A36);
        }
        graphics.drawString(font, menu.worldPage()?"UNLOCKED":"LOCKED", left + 119, top + 8, 0xFFE7D1FF, false);
        if(menu.worldPage())graphics.drawString(font,"Click: stack | Shift: fill",left+8,top+151,0xFFE7D1FF,false);
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if(autoDeposit!=null){autoDeposit.visible=menu.worldPage();autoDeposit.active=menu.worldPage();autoDeposit.setMessage(Component.literal("Auto-deposit: "+(menu.autoDeposit()?"ON":"OFF")));}
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        {
            graphics.flush();
            for(int i=0;i<54;i++){
                long n=menu.worldPage()?menu.quantity(i):menu.getSlot(i).getItem().getCount();if(n<=1)continue;
                int x=leftPos+8+(i%9)*18,y=topPos+40+(i/9)*18;
                String qty=n<1000?Long.toString(n):n<1000000?(n/1000)+"k":n<1000000000?(n/1000000)+"m":(n/1000000000)+"b";
                graphics.pose().pushPose();
                if(menu.worldPage()){float scale=Math.min(.65f,13f/Math.max(1,font.width(qty)));graphics.pose().translate(x+16-font.width(qty)*scale,y+16-8*scale,500);graphics.pose().scale(scale,scale,1);}
                else {qty=Long.toString(n);graphics.pose().translate(x+17-font.width(qty),y+9,500);}
                graphics.drawString(font,qty,0,0,0xFFFFFFFF,true);graphics.pose().popPose();
            }
            if(menu.worldPage()&&hoveredSlot!=null&&hoveredSlot.hasItem()){
                var lines=new java.util.ArrayList<net.minecraft.network.chat.Component>();
                lines.add(hoveredSlot.getItem().getHoverName());lines.add(Component.literal("Stored: "+menu.quantity(hoveredSlot.getContainerSlot())));lines.add(Component.literal("Click: stack | Shift: fill inventory"));
                graphics.renderComponentTooltip(font,lines,mouseX,mouseY);return;
            }
        }
        renderTooltip(graphics, mouseX, mouseY);
    }
}
