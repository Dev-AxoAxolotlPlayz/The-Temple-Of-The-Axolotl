package com.devaxo.templeoftheaxolotl.client;

import com.devaxo.templeoftheaxolotl.repository.CelestialRepositoryMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Eight rows of seven item variants, with authoritative bulk quantities. */
public final class CelestialRepositoryScreen extends AbstractContainerScreen<CelestialRepositoryMenu> {
    private static final ResourceLocation ABYSS = ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "textures/gui/ethereal_abyss.png");
    public CelestialRepositoryScreen(CelestialRepositoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 326;
        imageHeight = 189;
        titleLabelX = 8;
        titleLabelY = 8;
        inventoryLabelX = 155;
        inventoryLabelY = 93;
    }
    private boolean oxygenPage;
    private boolean shiftSent;
    private net.minecraft.client.gui.components.Button foodTransfer;
    private void syncShift(){boolean held=hasShiftDown();if(held!=shiftSent){shiftSent=held;click(held?26:27);}}
    @Override protected void containerTick(){super.containerTick();syncShift();if(foodTransfer!=null){foodTransfer.setMessage(Component.literal(menu.pantry()?"Foods → Repo":"Foods → Pantry"));foodTransfer.visible=!oxygenPage;}}
    @Override public boolean keyPressed(int key,int scan,int modifiers){syncShift();return super.keyPressed(key,scan,modifiers);}
    @Override public boolean keyReleased(int key,int scan,int modifiers){syncShift();return super.keyReleased(key,scan,modifiers);}

    private net.minecraft.client.gui.components.Button oxygenButton;
    private net.minecraft.client.gui.components.Button variantBackButton;
    @Override protected void init() {
        super.init();
        foodTransfer=addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal(menu.pantry()?"Foods → Repo":"Foods → Pantry"),b->click(28)).bounds(leftPos+155,topPos+79,101,14).tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Transfer all food between Pantry and Repository"))).build());
        syncShift();
        oxygenButton=addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("O2"), b -> setOxygenPage(!oxygenPage)).bounds(leftPos+133,topPos+165,21,15).build());
        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.empty(), b -> click(7))
            .bounds(leftPos+135,topPos+124,16,20).tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Deposit Inventory"))).build());
        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("F"),b->{setOxygenPage(false);click(25);}).bounds(leftPos+134,topPos+103,20,15).tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Gluttonous Pantry"))).build());
        String[] filters = {"All", "Ore", "Equipment", "Mob Drop", "Other"};
        for (int i = 0; i < filters.length; i++) {
            final int filter = i;
            addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.empty(), b -> { setOxygenPage(false); click(20 + filter); })
                .bounds(leftPos + 134, topPos + 23 + i * 16, 20, 15)
                .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(filters[i]))).build());
        }
        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("<"), b -> { setOxygenPage(false); click(8); })
            .bounds(leftPos + 133, topPos + 148, 10, 15).build());
        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal(">"), b -> { setOxygenPage(false); click(1); })
            .bounds(leftPos + 144, topPos + 148, 10, 15).build());
        variantBackButton=addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("BACK"), b -> click(9))
            .bounds(leftPos + 86, topPos + 171, 45, 15)
            .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Return to grouped storage"))).build());
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        syncShift();
        if (!oxygenPage && button == 2) {
            int sx = (int)x - leftPos - 8, sy = (int)y - topPos - 26;
            if (sx >= 0 && sx < 126 && sy >= 0 && sy < 144) {
                int col = sx / 18, row = sy / 18, slot = row * 7 + col;
                if (menu.variantCount(slot) > 1) { click(100 + slot); return true; }
            }
        }
        if(oxygenPage && x>=leftPos+5 && x<leftPos+130 && y>=topPos+23 && y<topPos+169)return true;return super.mouseClicked(x,y,button);}
    private void setOxygenPage(boolean value) { oxygenPage=value; menu.setOxygenView(value); }
    private void click(int id) {
        if (minecraft != null && minecraft.gameMode != null)
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }
    @Override protected void renderBg(GuiGraphics g, float tick, int mouseX, int mouseY) {
        g.blit(ABYSS, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);
        // Opaque label plates preserve readability against luminous ribbons.
        g.fill(leftPos + 5, topPos + 5, leftPos + 151, topPos + 21, 0xE0071024);
        g.fill(leftPos + 152, topPos + 88, leftPos + 250, topPos + 102, 0xE0071024);
        g.fill(leftPos + 5, topPos + 169, leftPos + 148, topPos + 187, 0xE0071024);
        if (!oxygenPage) for (int i = 0; i < 56; i++) {
            int x = leftPos + 7 + (i % 7) * 18;
            int y = topPos + 25 + (i / 7) * 18;
            g.fill(x, y, x + 18, y + 18, 0xFF7286B0);
            g.fill(x + 1, y + 1, x + 17, y + 17, 0xDB0B1129);
        }
        if (menu.hasCrafting()) {
            g.drawString(font, "CRAFTING", leftPos + 158, topPos + 14, 0xFFE7EAFF, false);
            for (int i = 0; i < 9; i++) slotFrame(g, 158 + (i % 3) * 18, 26 + (i / 3) * 18);
            slotFrame(g, 228, 44);
            g.drawString(font, ">", leftPos + 216, topPos + 49, 0xFFB5EAFB, false);
        }
        if (menu.hasAnvil()) {
            g.drawString(font, "ANVIL", leftPos + 272, topPos + 14, 0xFFE7EAFF, false);
            slotFrame(g, 276, 28);
            slotFrame(g, 276, 64);
            g.drawString(font, "v", leftPos + 281, topPos + 50, 0xFFB5EAFB, false);
        }
        for (int i = 0; i < 36; i++) {
            int x = leftPos + 154 + (i % 9) * 18;
            int y = topPos + (i < 27 ? 103 + (i / 9) * 18 : 161);
            g.fill(x, y, x + 18, y + 18, 0xFF7286B0);
            g.fill(x + 1, y + 1, x + 17, y + 17, 0xDB0B1129);
        }
        if (menu.hasSecondPage() || menu.showingVariants())
            g.drawString(font, (menu.showingVariants() ? "VARIANTS " : "PAGE ") + (menu.displayedPage() + 1) + "/" + menu.pageCount(), leftPos + 215, topPos + 7, 0xFFB5EAFB, false);
        if (!oxygenPage) g.drawString(font, menu.showingVariants() ? "CLICK: 1 / SHIFT: STACK" : "CLICK: EXPAND OR TAKE 1", leftPos + 8, topPos + 173, 0xFFB5EAFB, false);
    }
    private static void drawFilterIcon(GuiGraphics g, int x, int y, int filter, int color) {
        String[] rows = switch (filter) {
            case 0 -> new String[]{".###.###..",".#.#.#.#..",".###.###..","..........",".###.###..",".#.#.#.#..",".###.###..","..........",".........."};
            case 1 -> new String[]{"..######..",".#..#...#.","#..#.#...#","##########",".#.#.#..#.","..#.#..#..","...##.#...","....##....",".........."};
            case 2 -> new String[]{"##......##","#.#....#.#",".#.#..#.#.","..#.##.#..","...#..#...",".##.##.##.","..##..##..",".#..##..#.","#........#"};
            case 3 -> new String[]{".......##.","......#..#",".....##..#","....#..##.","...#..#...",".##..#....","#..##.....","#..#......",".##......."};
            default -> new String[]{"....##....","..##..##..","##......##","#.##..##.#","#...##...#","#...##...#","#...##...#",".##.##.##.","...####..."};
        };
        for (int r=0; r<rows.length; r++) for (int c=0; c<rows[r].length(); c++)
            if (rows[r].charAt(c)=='#') g.fill(x+c,y+r,x+c+1,y+r+1,color);
    }
    private void slotFrame(GuiGraphics g, int x, int y) {
        g.fill(leftPos + x - 1, topPos + y - 1, leftPos + x + 17, topPos + y + 17, 0xFF7286B0);
        g.fill(leftPos + x, topPos + y, leftPos + x + 16, topPos + y + 16, 0xDB0B1129);
    }
    @Override protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        String name = menu.pantry()?"Gluttonous Pantry":switch (menu.tier()) {
            case 5 -> "Netherite Repository";
            case 4 -> "Diamond Repository";
            case 3 -> "Gold Repository";
            case 2 -> "Iron Repository";
            default -> "Celestial Repository";
        };
        if(!menu.pantry()&&menu.upgradeLevel()>0)name+=" U"+menu.upgradeLevel();
        g.drawString(font, name, 78 - font.width(name) / 2, 9, 0xFFFFFFFF, true);
        if(!menu.pantry()&&menu.upgradeLevel()>0)g.drawString(font,"+"+(menu.upgradeLevel()*9)+" slots",158,5,0xFFB7F7FF,false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFFE9E5FF, true);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float partialTick) {
        renderBackground(g, mx, my, partialTick);
        var nav=com.devaxo.templeoftheaxolotl.compass.TempleNavigationClient.current();
        oxygenButton.visible=nav.oxygenTier()>0;
        if(!oxygenButton.visible) setOxygenPage(false);
        menu.setOxygenView(oxygenPage);
        variantBackButton.visible = !oxygenPage && menu.showingVariants();
        super.render(g, mx, my, partialTick);
        ModuleIcons.glyph(g,leftPos+135,topPos+126, "arrow");
        for (int i = 0; i < 5; i++) {
            int x = leftPos + 134, y = topPos + 23 + i * 16;
            boolean selected = !oxygenPage && !menu.pantry() && menu.activeFilter() == i;
            if (selected) {
                g.fill(x+1,y+1,x+19,y+14,0xFF275367);
                g.fill(x+1,y+1,x+19,y+2,0xFF50E9EF);
                g.fill(x+1,y+13,x+19,y+14,0xFF50E9EF);
            }
            drawFilterIcon(g, x+5, y+2, i, selected ? 0xFF50E9EF : 0xFFE0F4FF);
        }
        if(oxygenPage){
            g.fill(leftPos+5,topPos+23,leftPos+133,topPos+169,0xFF101C32);
            g.drawString(font,"OXYGEN TANK",leftPos+28,topPos+32,0xFFB5EAFB,false);
            int x=leftPos+52,y=topPos+48,pct=nav.oxygenPercent();
            g.fill(x,y,x+32,y+80,0xFF8CB6C8);g.fill(x+2,y+2,x+30,y+78,0xFF101C32);
            int fill=Math.round(76*pct/100f);if(fill>0)g.fill(x+2,y+78-fill,x+30,y+78,0xFF0054EE);
            String label=pct+"%";g.drawString(font,label,x+16-font.width(label)/2,y+88,0xFF5BF5FF,false);
            return;
        }
        g.flush();
        for (int i = 0; i < 56; i++) {
            int count = menu.quantity(i);
            if (count <= 0) continue;
            int x = leftPos + 8 + (i % 7) * 18;
            int y = topPos + 26 + (i / 7) * 18;
            String label = com.devaxo.templeoftheaxolotl.repository.CompactQuantity.format(count);
            g.pose().pushPose();
            g.pose().translate(x + 17, y + 13, 500);
            float countScale=Math.min(.57f,15f/Math.max(1,font.width(label)));g.pose().scale(countScale, countScale, 1);
            g.drawString(font, label, -font.width(label), 0, 0xFFFFFFFF, true);
            g.pose().popPose();
            if (menu.variantCount(i) > 1)
                g.drawString(font, "+", x + 1, y + 1, 0xFF50E9EF, true);
        }
        renderTooltip(g, mx, my);
    }
}
