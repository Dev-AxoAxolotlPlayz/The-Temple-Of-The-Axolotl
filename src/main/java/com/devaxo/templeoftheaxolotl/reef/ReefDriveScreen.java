package com.devaxo.templeoftheaxolotl.reef;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Two-socket celestial-style Drive GUI with live, authenticated drive status from the server. */
public final class ReefDriveScreen extends AbstractContainerScreen<ReefDriveMenu> {
    private static final ResourceLocation PANEL = ResourceLocation.fromNamespaceAndPath(
            "temple_of_the_axolotl", "textures/gui/coral_drive_console.png");
    private static final ResourceLocation REEF = ResourceLocation.fromNamespaceAndPath(
            "temple_of_the_axolotl", "textures/gui/coral_drive_center.png");
    private static final String[] STATES = {
            "Unused socket", "Drive installed: space available", "Unique-item limit reached: byte space available",
            "Drive full", "Locked: another Noodle owner's drive"
    };
    private static final int[] COLORS = {
            0xFF9CA6B2, 0xFF42BEFB, 0xFFECC852, 0xFFF16274, 0xFFB879EA
    };
    public ReefDriveScreen(ReefDriveMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 210;
        this.imageHeight = 218;
        this.titleLabelX = 0;
        this.titleLabelY = 10;
        this.inventoryLabelX = 25;
        this.inventoryLabelY = 120;
    }
    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int frame = (int)((System.currentTimeMillis()/360L)%4);
        graphics.blit(PANEL, leftPos, topPos, 0, frame*218, 210, 218, 210, 872);
        int reefFrame = (int)((System.currentTimeMillis()/150L)%8);
        graphics.blit(REEF,leftPos+75,topPos+21,0,reefFrame*88,62,88,62,704);
        for (int i=0;i<2;i++) {
            int x=leftPos+(i==0?48:164)-3;
            int y=topPos+65-3;
            int status=Math.max(0,Math.min(4,menu.status(i)));
            int color=COLORS[status];
            graphics.fill(x,y,x+22,y+2,color);
            graphics.fill(x,y+20,x+22,y+22,color);
            graphics.fill(x,y,x+2,y+22,color);
            graphics.fill(x+20,y,x+22,y+22,color);
        }
    }
    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, "Reef.IO", (imageWidth - font.width("Reef.IO")) / 2, titleLabelY, 0xFFB7F7FF, false);
        graphics.drawString(font, "Inventory", inventoryLabelX, inventoryLabelY, 0xFFB7F7FF, false);
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        for (int i=0;i<2;i++) {
            int x=leftPos+(i==0?48:164)-3;
            int y=topPos+65-3;
            if (mouseX>=x && mouseX<x+22 && mouseY>=y && mouseY<y+22) {
                int status=Math.max(0,Math.min(4,menu.status(i)));
                if (menu.slots.get(i).getItem().isEmpty())
                    graphics.renderTooltip(font,Component.literal(STATES[status]),mouseX,mouseY);
                break;
            }
        }
    }
}
