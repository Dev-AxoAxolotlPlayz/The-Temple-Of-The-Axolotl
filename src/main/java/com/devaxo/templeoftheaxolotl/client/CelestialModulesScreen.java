package com.devaxo.templeoftheaxolotl.client;

import com.devaxo.templeoftheaxolotl.compass.CelestialModulesMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Compact vertical module rack with the player inventory beside it. */
public class CelestialModulesScreen extends AbstractContainerScreen<CelestialModulesMenu> {
    private static final net.minecraft.resources.ResourceLocation ABYSS = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/gui/ethereal_abyss.png");

    public CelestialModulesScreen(CelestialModulesMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 270;
        imageHeight = 188;
        titleLabelX = 300; // Suppress vanilla title; custom title is rendered in the control area.
        titleLabelY = 8;
        inventoryLabelX = 101;
        inventoryLabelY = 93;
    }
    @Override protected void init() {
        super.init();
        if (this instanceof ClucklesControlsScreen) return;
        // 18px icon controls: Previous, Play/Pause, Next, Shuffle, Repeat and Magnet.
        addIcon("|<", 15, 108, 25, "Previous disc");
        addIcon(menu.paused() || menu.playing() < 0 ? ">" : "||", 10, 128, 25, "Play / Pause");
        addIcon(">|", 13, 148, 25, "Next disc");
        addIcon("S", 11, 176, 25, "Shuffle on / off");
        addIcon("R", 12, 196, 25, "Repeat: off / all / one");
        addIcon("", 14, 168, 71, "Magnet on / off");
        addIcon("⛏", 16, 228, 48, "Mining mode: on / off");
        addIcon("F", 25, 208, 48, "Sustainable Farming: preserve bamboo and sugarcane roots (held Ring)");
        refillButton=addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.empty(), b -> clickControl(27)).bounds(leftPos+168,topPos+48,18,18).build());
        repositoryRouteButton=addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.empty(),
                b -> clickControl(26)).bounds(leftPos+188,topPos+48,18,18).build());
        tridentButton = addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.empty(), b -> clickControl(24)).bounds(leftPos+248,topPos+48,18,18).build());
        addIcon("", 17, 248, 71, "Helmet Night Vision: on / off");
        addIcon("", 18, 228, 71, "Helmet Conduit Power: on / off");
        addIcon("G", 19, 208, 71, "Abyssal Gills: pressure protection up to 75% (on / off)");
        addIcon("L", 23, 188, 71, "Abyssal Lantern: cyan light on / off");
    }
    private net.minecraft.client.gui.components.Button tridentButton;
    private net.minecraft.client.gui.components.Button repositoryRouteButton,refillButton;
    protected void addIcon(String glyph, int id, int x, int y, String tooltip) {
        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.empty(), b -> clickControl(id))
                .bounds(leftPos + x, topPos + y, 18, 18)
                .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(tooltip))).build());
    }
    protected void addControl(String name, int id, int x, int y, int width) {
        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal(name), b -> clickControl(id))
                .bounds(leftPos + x, topPos + y, width, 17).build());
    }
    protected void clickControl(int id) {
        if (minecraft != null && minecraft.gameMode != null)
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }
    @Override protected void renderBg(GuiGraphics g, float tick, int mouseX, int mouseY) {
        g.blit(ABYSS, leftPos, topPos, 0, 0, imageWidth, imageHeight, 326, 189);

        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0x700C1725);
        g.fill(leftPos + 37, topPos + 3, leftPos + 96, topPos + 184, 0xC0253A55);
        g.renderOutline(leftPos + 37, topPos + 3, 59, 181, 0xFF6CACC4);
        for (int i = 0; i < 9; i++) {
            int y = topPos + 16 + i * 18;
            g.fill(leftPos + 44, y, leftPos + 62, y + 18, 0xFF7796B5);
            g.fill(leftPos + 45, y + 1, leftPos + 61, y + 17, 0xFF14243A);
        }
        for (int i = 0; i < 9; i++) {
            int sy = topPos + 16 + i * 18;
            g.fill(leftPos + 63, sy, leftPos + 81, sy + 18, 0xFF7796B5);
            g.fill(leftPos + 64, sy + 1, leftPos + 80, sy + 17, 0xFF14243A);
        }
        if (menu.jukeboxInstalled()) {
            g.fill(leftPos + 10, topPos + 3, leftPos + 37, topPos + 184, 0xB0253A55);
            for (int i = 0; i < 9; i++) {
                int y = topPos + 16 + i * 18;
                g.fill(leftPos + 18, y, leftPos + 36, y + 18, 0xFFD4B776);
                g.fill(leftPos + 19, y + 1, leftPos + 35, y + 17, 0xFF14243A);
            }
        }
        g.fill(leftPos + 99, topPos + 3, leftPos + 267, topPos + 93, 0xE00B1528);
        g.renderOutline(leftPos + 99, topPos + 3, 168, 90, 0xFF6CACC4);
        // Four rightmost module slots are dedicated to the book shortcuts.

        // The last four module slots are book shortcuts; mark their actual
        // slot positions instead of placing a long label over the controls.
        for (int i = 0; i < 4; i++) {
            int sy = topPos + 16 + (5 + i) * 18;
            g.renderOutline(leftPos + 63, sy, 18, 18, 0xFF70E7D6);
        }
        // Draw controls as icon-only, with illuminated state indicated by a colored outline.
        if (menu.jukeboxInstalled()) {
            g.drawString(font, "JUKEBOX", leftPos + 108, topPos + 8, 0xFFB6F6FF, false);
            String current = menu.playing() < 0 ? "None" : "Slot " + (menu.playing() + 1);
            String next = menu.nextUp() == -2 ? "Random" : menu.nextUp() < 0 ? "None" : "Slot " + (menu.nextUp() + 1);
            g.drawString(font, "Now: " + current + (menu.paused() ? " II" : ""), leftPos + 108, topPos + 54, 0xFFE9E5FF, false);
            g.drawString(font, "Next: " + next, leftPos + 108, topPos + 69, 0xFFE9E5FF, false);
            if (menu.shuffle()) g.renderOutline(leftPos + 175, topPos + 24, 20, 20, 0xFF68F4CA);
            if (menu.repeat() != 0) g.renderOutline(leftPos + 195, topPos + 24, 20, 20, 0xFF68F4CA);
            if (menu.repeat() == 2) g.drawString(font, "1", leftPos + 207, topPos + 34, 0xFFFFFF8C, true);
        } else {
            g.drawString(font, "CELESTIAL MODULES", leftPos + 108, topPos + 8, 0xFFB6F6FF, false);
        }
        AbyssalLanternVisuals.updateModule(menu.lanternEnabled());
        // Custom pixel-art icons, avoiding missing Unicode glyphs in Minecraft's font.
        if (menu.sustainable()) g.renderOutline(leftPos + 207, topPos + 47, 20, 20, 0xFF68F4CA);
        if(menu.repositoryRefill())g.renderOutline(leftPos+167,topPos+47,20,20,0xFF68F4CA);
        if(menu.magnetMode()==0)g.renderOutline(leftPos+187,topPos+47,20,20,0xFF68F4CA);
        else if(menu.magnetMode()==1)g.renderOutline(leftPos+187,topPos+47,20,20,0xFF83C6FF);
        if (menu.miningMode()) g.renderOutline(leftPos + 227, topPos + 47, 20, 20, 0xFF68F4CA);
        if (menu.lanternEnabled()) g.renderOutline(leftPos + 187, topPos + 70, 20, 20, 0xFF68F4CA);
        if (menu.abyssalGillsEnabled()) g.renderOutline(leftPos + 207, topPos + 70, 20, 20, 0xFF68F4CA);
        if (menu.helmetConduitEnabled()) g.renderOutline(leftPos + 227, topPos + 70, 20, 20, 0xFF68F4CA);
        if (menu.helmetNightVisionEnabled()) g.renderOutline(leftPos + 247, topPos + 70, 20, 20, 0xFF68F4CA);
        if (menu.magnetMode() != 2) g.renderOutline(leftPos + 167, topPos + 70, 20, 20, 0xFF68F4CA);
        for (int i = 0; i < 36; i++) {
            int x = leftPos + 100 + (i % 9) * 18;
            int y = topPos + (i < 27 ? 103 + (i / 9) * 18 : 161);
            g.fill(x, y, x + 18, y + 18, 0xFF71849B);
            g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF182538);
        }
    }
    private static void drawMagnet(GuiGraphics g, int x, int y) {
        int c = 0xFFE2B8FF;
        g.fill(x+5,y+4,x+8,y+13,c); g.fill(x+11,y+4,x+14,y+13,c);
        g.fill(x+7,y+11,x+12,y+14,c);
        g.fill(x+5,y+4,x+8,y+7,0xFFFF7474); g.fill(x+11,y+4,x+14,y+7,0xFF8CE9FF);
    }
    private static void drawMoon(GuiGraphics g, int x, int y) {
        // A 12x12 pixel crescent, cut out with the button's own face shade.
        int moon = 0xFFE6E8FF;
        int face = 0xFF686868;
        for (int dy = 3; dy <= 14; dy++) for (int dx = 3; dx <= 14; dx++) {
            int xx = dx - 8, yy = dy - 8;
            if (xx * xx + yy * yy <= 33 && (dx - 11) * (dx - 11) + (dy - 5) * (dy - 5) > 25)
                g.fill(x + dx, y + dy, x + dx + 1, y + dy + 1, moon);
        }
    }
    private static void drawFish(GuiGraphics g, int x, int y) {
        int c=0xFF8CEFFF;
        g.fill(x+5,y+7,x+13,y+12,c);
        g.fill(x+3,y+5,x+6,y+14,c);
        g.fill(x+11,y+8,x+15,y+11,0xFFBFFAFF);
        g.fill(x+10,y+8,x+12,y+10,0xFF14243A);
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (button == 1 && menu.jukeboxInstalled()) {
            for (int i = 0; i < 9; i++) {
                int x = leftPos + 18, y = topPos + 16 + i * 18;
                if (mx >= x && mx < x + 18 && my >= y && my < y + 18) {
                    if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, i);
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }
    @Override protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        // The custom panel renders its own heading. Never draw the inherited
        // menu title (which previously appeared outside the panel).
        g.drawString(font, this.playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFFFFFFFF, false);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float tick) {
        if(refillButton!=null){refillButton.active=com.devaxo.templeoftheaxolotl.repository.RepositoryUpgrade.level(menu.getSlot(3).getItem())==8;refillButton.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(refillButton.active?"Auto-Refill: "+(menu.repositoryRefill()?"ON":"OFF"):"Requires Repository U8")));}
        if(repositoryRouteButton!=null){
            net.minecraft.world.item.ItemStack repository=menu.getSlot(3).getItem();
            boolean equipped=com.devaxo.templeoftheaxolotl.compass.TempleHudModules.accepts(3,repository);
            repositoryRouteButton.active=equipped;
            repositoryRouteButton.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(
                    !equipped?"Equip a Repository module to select pickup routing":
                    menu.magnetMode()==1?"Pickup: Inventory (click for direct Repository)":
                    "Pickup: Direct Repository (click for inventory)")));
        }
        if (tridentButton != null) {
            tridentButton.active = menu.tridentMode() != 0;
            
            tridentButton.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(menu.tridentMode()==0?"Hold an Axolite Trident":menu.tridentMode()==2?"Riptide X — switch to Loyalty V + Homing":"Loyalty V + Homing — switch to Riptide X")));
        }
        renderBackground(g, mx, my, tick);
        super.render(g, mx, my, tick);
        // Draw icon silhouettes AFTER buttons so the button faces cannot cover them.
        if (!(this instanceof ClucklesControlsScreen)) {
            ModuleIcons.glyph(g,leftPos+109,topPos+26,"prev");
            ModuleIcons.glyph(g,leftPos+129,topPos+26,menu.paused()||menu.playing()<0?"play":"pause");
            ModuleIcons.glyph(g,leftPos+149,topPos+26,"next");
            ModuleIcons.glyph(g,leftPos+177,topPos+26,"shuffle");
            ModuleIcons.glyph(g,leftPos+197,topPos+26,"repeat");
            if(refillButton!=null){int x=leftPos+168,y=topPos+48,c=refillButton.active?(menu.repositoryRefill()?0xFF8FF8E1:0xFFC6CFDC):0xFF727783;
              if(menu.repositoryRefill())g.renderOutline(x,y,18,18,c);g.fill(x+4,y+4,x+13,y+6,c);g.fill(x+11,y+3,x+14,y+8,c);g.fill(x+4,y+12,x+13,y+14,c);g.fill(x+3,y+10,x+6,y+15,c);g.fill(x+4,y+5,x+6,y+9,c);g.fill(x+12,y+9,x+14,y+13,c);}
            // Real equipped module icon (Celestial / Iron / Gold / Diamond / Netherite),
            // never a hard-coded texture that misidentifies the installed tier.
            net.minecraft.world.item.ItemStack repository=menu.getSlot(3).getItem();
            if(!repository.isEmpty())g.renderFakeItem(repository,leftPos+189,topPos+49);
            int[][] icons={{168,71,3},{228,48,2},{208,48,10},{248,48,9},{248,71,0},{228,71,1},{208,71,11},{188,71,8}};
            for(int[] icon:icons) ModuleIcons.item(g,leftPos+icon[0]+1,topPos+icon[1]+1,icon[2]);
        }
        renderTooltip(g, mx, my);
    }
}
