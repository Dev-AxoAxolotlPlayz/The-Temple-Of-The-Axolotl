package com.devaxo.templeoftheaxolotl.reef;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Compact Reef.IO terminal: crafting and storage are always available, while
 * a side-mounted workstation panel opens only for a selected, powered type.
 * All storage/crafting/machine transactions remain server-authoritative.
 */
public final class ReefDashboardScreen extends AbstractContainerScreen<ReefDashboardMenu> {
    // Coordinates are menu-local. Re-centering the window requires moving only
    // the widgets; the slots already render relative to leftPos / topPos.
    private static final int CORE_WIDTH = 322;
    private static final int TAB_RAIL_WIDTH = 27;
    private static final int EXPANDED_WIDTH = 474;
    private static final int DASHBOARD_HEIGHT = 246;
    private int storageX(){return menu.wireless()?0:122;}
    private static final int MACHINE_X = CORE_WIDTH + 3;

    private EditBox searchBox;
    private Button sortButton, directionButton;
    private Button targetButton, restockButton, quickWithdrawButton, clearGridButton;
    private ChestModeSlider chestIoSlider;
    private final Button[] storageButtons = new Button[3];
    private final Button[] machineTabs = new Button[ReefDashboardNetwork.WorkstationKind.values().length];
    private final Button[] machineOpen = new Button[2];
    private Button machinePrevious, machineNext;

    private int currentSortMode = 0;
    private boolean descendingSort = false;
    private static final String[] SORT_NAMES = {"Name", "Mod", "Item Count", "Tag"};
    private String lastSentSearch = "";
    private boolean massCraftClick;

    public ReefDashboardScreen(ReefDashboardMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = menu.wireless()?202:CORE_WIDTH;
        imageHeight = DASHBOARD_HEIGHT+(menu.wireless()?28:0);
        inventoryLabelY = 157;
        titleLabelX = 130;
        titleLabelY = 22;
    }

    private void send(int action) {
        if (minecraft != null && minecraft.gameMode != null)
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action);
    }

    private static Tooltip tip(String message) {
        return Tooltip.create(Component.literal(message));
    }

    private boolean hasWorkstations() {
        for (int kind = 0; kind < machineTabs.length; kind++)
            if (menu.machineCount(kind) > 0) return true;
        return false;
    }

    private boolean panelOpen() {
        int kind = menu.machineKind();
        return kind >= 0 && kind < machineTabs.length && menu.machineCount(kind) > 0;
    }

    private void syncLayout() {
        // Reserving space only for the visible UI allows the Dashboard to remain
        // centered when collapsed, even if the user switches monitor/GUI scale.
        int wantedWidth = menu.wireless()?202:panelOpen() ? EXPANDED_WIDTH
                : hasWorkstations() ? CORE_WIDTH + TAB_RAIL_WIDTH : CORE_WIDTH;
        if (imageWidth != wantedWidth) {
            imageWidth = wantedWidth;
            leftPos = (width - imageWidth) / 2;
            topPos = (height - imageHeight) / 2;
        }
        if (searchBox != null) searchBox.setPosition(leftPos + storageX() + 8, topPos + 4);
        if (sortButton != null) sortButton.setPosition(leftPos + storageX() + 125, topPos + 4);
        if (directionButton != null) directionButton.setPosition(leftPos + storageX() + 174, topPos + 4);
        if (clearGridButton != null) clearGridButton.setPosition(leftPos + 96, topPos + 11);
        if (targetButton != null) targetButton.setPosition(leftPos + 8, topPos + 149);
        if (restockButton != null) restockButton.setPosition(leftPos + 8, topPos + 176);
        if (quickWithdrawButton != null){quickWithdrawButton.setPosition(leftPos + 8, topPos + (menu.wireless()?248:203));}
        if (chestIoSlider != null) chestIoSlider.setPosition(leftPos + 8, topPos + 226);
        if (storageButtons[0] != null) storageButtons[0].setPosition(leftPos + storageX() + 177, topPos + 39);
        if (storageButtons[1] != null) storageButtons[1].setPosition(leftPos + storageX() + 177, topPos + 121);
        if (storageButtons[2] != null) storageButtons[2].setPosition(leftPos + storageX() + 177, topPos + 59);
        if (machinePrevious != null) machinePrevious.setPosition(leftPos + 361, topPos + 166);
        if (machineNext != null) machineNext.setPosition(leftPos + 444, topPos + 166);
        for (int row = 0; row < machineOpen.length; row++)
            if (machineOpen[row] != null)
                machineOpen[row].setPosition(leftPos + 356, topPos + 44 + row * 69);
    }

    @Override protected void init() {
        super.init();
        searchBox = new EditBox(font, leftPos + storageX() + 8, topPos + 4, 113, 16,
                Component.literal("Search Reef.IO"));
        searchBox.setMaxLength(40);
        searchBox.setHint(Component.literal("Search..."));
        searchBox.setResponder(this::syncSearch);
        addRenderableWidget(searchBox);

        sortButton = addRenderableWidget(Button.builder(Component.literal("Sort"), b -> {
            send(3);
            currentSortMode = (currentSortMode + 1) % SORT_NAMES.length;
            b.setTooltip(tip("Sorting: " + SORT_NAMES[currentSortMode]));
        }).bounds(0, 0, 46, 17).build());
        sortButton.setTooltip(tip("Sorting: " + SORT_NAMES[currentSortMode]));
        directionButton = addRenderableWidget(Button.builder(Component.literal("⇅"), b -> {
            send(4);
            descendingSort = !descendingSort;
            b.setTooltip(tip("Order: " + (descendingSort ? "Descending" : "Ascending")));
        }).bounds(0, 0, 20, 17).build());
        directionButton.setTooltip(tip("Order: " + (descendingSort ? "Descending" : "Ascending")));

        // These controls occupy the intentionally empty lower-left area of
        // the compact dashboard; no extra width or permanent panel needed.
        if(!menu.wireless()){
        clearGridButton = addRenderableWidget(Button.builder(Component.literal("×"), b -> send(402))
                .bounds(0, 0, 15, 15).build());
        clearGridButton.setTooltip(tip("Clear grid: network, then inventory; keep overflow"));
        targetButton = addRenderableWidget(Button.builder(Component.empty(), b -> send(400))
                .bounds(0, 0, 102, 20).build());
        restockButton = addRenderableWidget(Button.builder(Component.empty(), b -> send(401))
                .bounds(0, 0, 102, 20).build());
        }
        quickWithdrawButton = addRenderableWidget(Button.builder(Component.literal("Withdraw page"), b -> send(403))
                .bounds(0, 0, 102, 20).build());
        quickWithdrawButton.setTooltip(tip("Withdraw this Reef.IO storage page to inventory, until full"));
        // Discrete three-position slider: INPUT (left) / OFF (center) / OUTPUT (right).
        // Direct selection is essential: selecting OFF from INPUT must never route
        // through OUTPUT and accidentally pull items out of the Reef.IO network.
        if(!menu.wireless()){
        chestIoSlider = addRenderableWidget(new ChestModeSlider());
        chestIoSlider.setTooltip(tip("Abyssal Chests: left INPUT, middle OFF, right OUTPUT. Click or drag."));

        }
        storageButtons[0] = addRenderableWidget(Button.builder(Component.literal("▲"), b -> send(0))
                .bounds(0, 0, 18, 18).build());
        storageButtons[1] = addRenderableWidget(Button.builder(Component.literal("▼"), b -> send(1))
                .bounds(0, 0, 18, 18).build());
        storageButtons[2] = addRenderableWidget(Button.builder(Component.literal("↩"), b -> send(2))
                .bounds(0, 0, 18, 58).build());

        // Create all workstation buttons, but show and place only *detected* types.
        // The selected button remains clickable, so it doubles as Collapse.
        for (var kind : ReefDashboardNetwork.WorkstationKind.values()) {
            int index = kind.ordinal();
            machineTabs[index] = addRenderableWidget(Button.builder(Component.literal(kind.symbol),
                    b -> send(300 + index)).bounds(0, 0, 21, 19).build());
        }
        machinePrevious = addRenderableWidget(Button.builder(Component.literal("<"), b -> send(310))
                .bounds(0, 0, 20, 18).build());
        machineNext = addRenderableWidget(Button.builder(Component.literal(">"), b -> send(311))
                .bounds(0, 0, 20, 18).build());
        for (int row = 0; row < machineOpen.length; row++) {
            final int selectedRow = row;
            machineOpen[row] = addRenderableWidget(Button.builder(Component.literal("Open #" + (row + 1)),
                    b -> send(320 + selectedRow)).bounds(0, 0, 103, 20).build());
        }
        updateMachineWidgets();
    }

    @Override protected void containerTick() {
        super.containerTick();
        updateMachineWidgets();
    }

    private void updateMachineWidgets() {
        syncLayout();
        if (targetButton != null) {
            targetButton.setMessage(Component.literal(menu.shiftCraftToStorage() ? "Shift → Reef.IO" : "Shift → Inventory"));
            targetButton.setTooltip(tip("Shift-click: up to 1 output stack. Ctrl+Shift-click: up to 10 output stacks to "
                    + (menu.shiftCraftToStorage() ? "Reef.IO storage" : "player inventory")
                    + ". Wait for the current bulk craft to finish before repeating."));
        }
        if (restockButton != null) {
            restockButton.setMessage(Component.literal(menu.autoRestock() ? "Auto-refill: ON" : "Auto-refill: OFF"));
            restockButton.setTooltip(tip("After crafting, refill empty ingredient slots: inventory first, then Reef.IO"));
        }
        if (chestIoSlider != null) {
            int mode = menu.chestIoMode();
            chestIoSlider.active = mode != -2;
            chestIoSlider.syncFromMenu(mode);
            chestIoSlider.setTooltip(tip(mode == -2 ? "No owned, powered Abyssal Chests connected"
                    : mode == -1 ? "Connected chests have mixed settings. Choose a position to set all."
                    : "Chest mode: " + (mode == 1 ? "INPUT" : mode == 2 ? "OUTPUT" : "OFF")
                    + ". Left INPUT (Repository → Reef), center OFF, right OUTPUT (Reef → Repository)."));
        }
        int active = menu.machineKind();
        int visibleIndex = 0;
        for (int i = 0; i < machineTabs.length; i++) {
            Button tab = machineTabs[i];
            if (tab == null) continue;
            int count = menu.machineCount(i);
            tab.visible = count > 0;
            // The active tab is deliberately still interactive: click to close.
            tab.active = tab.visible;
            if (tab.visible) {
                tab.setPosition(leftPos + MACHINE_X, topPos + 30 + visibleIndex * 20);
                tab.setTooltip(tip(ReefDashboardNetwork.WorkstationKind.values()[i].label
                        + " (" + count + ")" + (active == i ? " — click to collapse" : " — open")));
                visibleIndex++;
            }
        }
        boolean open = panelOpen();
        int count = open ? menu.machineCount(active) : 0;
        if (machinePrevious != null) {
            machinePrevious.visible = open && count > 2;
            machinePrevious.active = menu.machinePage() > 0;
        }
        if (machineNext != null) {
            machineNext.visible = open && count > 2;
            machineNext.active = (menu.machinePage() + 1) * 2 < count;
        }
        for (int row = 0; row < machineOpen.length; row++) {
            if (machineOpen[row] == null) continue;
            machineOpen[row].visible = open && active >= 3 && menu.machinePage() * 2 + row < count;
        }
    }

    /** Rebuild the authoritative server-side search on edits, paste and clear. */
    private void syncSearch(String next) {
        if (next.equals(lastSentSearch)) return;
        send(2001);
        for (int i = 0; i < next.length(); i++) {
            char ch = Character.toLowerCase(next.charAt(i));
            if (ch >= 32 && ch <= 126) send(1000 + ch);
        }
        lastSentSearch = next;
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchBox != null && searchBox.isFocused() && keyCode != 256) {
            searchBox.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override public boolean charTyped(char codePoint, int modifiers) {
        if (searchBox != null && searchBox.isFocused()) {
            searchBox.charTyped(codePoint, modifiers);
            return true;
        }
        return super.charTyped(codePoint, modifiers);
    }

    private void slotBackground(GuiGraphics g, int x, int y) {
        g.fill(leftPos + x - 1, topPos + y - 1, leftPos + x + 17, topPos + y + 17, 0xFF19384B);
        g.fill(leftPos + x, topPos + y, leftPos + x + 16, topPos + y + 16, 0xFF071A27);
    }

    @Override protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        if(menu.wireless()){g.fill(leftPos,topPos,leftPos+202,topPos+imageHeight,0xFF152F42);for(int i=0;i<90;i++){var slot=menu.slots.get(i);slotBackground(g,slot.x,slot.y);}return;}
        // Compact core is always visible, without the unused permanent right panel.
        g.fill(leftPos, topPos, leftPos + CORE_WIDTH, topPos + DASHBOARD_HEIGHT, 0xFF0B1929);
        g.fill(leftPos + 4, topPos + 8, leftPos + 112, topPos + 137, 0xFF124A61);
        g.fill(leftPos + 118, topPos + 1, leftPos + 320, topPos + 244, 0xFF152F42);
        for (int i = 0; i < 54; i++)
            slotBackground(g, 130 + (i % 9) * 18, 39 + (i / 9) * 18);
        for (int i = 0; i < 36; i++) {
            int x = 130 + (i % 9) * 18;
            int y = i < 27 ? 168 + (i / 9) * 18 : 226;
            slotBackground(g, x, y);
        }
        for (int i = 0; i < 9; i++)
            slotBackground(g, 31 + (i % 3) * 18, 32 + (i / 3) * 18);
        slotBackground(g, 49, 107);

        if (hasWorkstations()) {
            // This strip houses only the currently connected workstation tabs.
            g.fill(leftPos + CORE_WIDTH, topPos + 5,
                    leftPos + CORE_WIDTH + TAB_RAIL_WIDTH, topPos + 235, 0xFF173D54);
            int active = menu.machineKind();
            int position = 0;
            for (int i = 0; i < machineTabs.length; i++) {
                if (menu.machineCount(i) <= 0) continue;
                if (active == i) {
                    int y = 30 + position * 20;
                    g.fill(leftPos + CORE_WIDTH + 1, topPos + y - 1,
                            leftPos + CORE_WIDTH + 26, topPos + y + 20, 0xFF47C6E2);
                }
                position++;
            }
        }
        if (!panelOpen()) return;

        g.fill(leftPos + CORE_WIDTH + TAB_RAIL_WIDTH, topPos + 5,
                leftPos + EXPANDED_WIDTH - 2, topPos + 192, 0xFF734326);
        g.fill(leftPos + 353, topPos + 25,
                leftPos + EXPANDED_WIDTH - 7, topPos + 163, 0xFF2B2F3A);

        if (menu.machineKind() < 3) {
            for (int row = 0; row < 2; row++) {
                if (menu.machineCount(menu.machineKind()) <= menu.machinePage() * 2 + row) continue;
                slotBackground(g, 373, 45 + row * 69);
                slotBackground(g, 373, 68 + row * 69);
                slotBackground(g, 425, 45 + row * 69);
                int cook = menu.machineProgress(row, 1);
                int total = menu.machineProgress(row, 2);
                int pixels = total > 0 ? Math.min(34, cook * 34 / total) : 0;
                g.fill(leftPos + 397, topPos + 52 + row * 69,
                        leftPos + 397 + pixels, topPos + 57 + row * 69, 0xFF3BDBEF);
                if (menu.machineProgress(row, 0) > 0)
                    g.fill(leftPos + 395, topPos + 72 + row * 69,
                            leftPos + 401, topPos + 80 + row * 69, 0xFFF5B25B);
            }
        }
    }

    @Override protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        if(menu.wireless()){g.drawString(font,"Reef.IO Wireless",8,23,0xFFB7F7FF,false);g.drawString(font,playerInventoryTitle,8,157,0xFFB7F7FF,false);return;}
        g.drawString(font, "Crafting", 25, 14, 0xFFB7F7FF, false);
        g.drawString(font, "Craft controls", 12, 136, 0xFFB7F7FF, false);
        g.drawString(font, "Output", 16, 91, 0xFFB7F7FF, false);
        g.drawString(font, "↓", 55, 91, 0xFFB7F7FF, false);
        g.drawString(font, "Reef.IO Storage", 130, 23, 0xFFB7F7FF, false);
        g.drawString(font, playerInventoryTitle, 130, 157, 0xFFB7F7FF, false);
        if (!panelOpen()) return;

        int type = menu.machineKind();
        int count = menu.machineCount(type);
        String label = ReefDashboardNetwork.WorkstationKind.values()[type].label;
        g.drawString(font, label + " (" + count + ")", 358, 12, 0xFFFFE5C0, false);
        for (int row = 0; row < 2; row++) {
            int number = menu.machinePage() * 2 + row + 1;
            if (number > count) continue;
            g.drawString(font, "#" + number, 356, 29 + row * 69, 0xFFFFE5C0, false);
            if (type < 3) {
                g.drawString(font, "Fuel", 399, 77 + row * 69, 0xFFB7F7FF, false);
                g.drawString(font, ">", 409, 48 + row * 69, 0xFFB7F7FF, false);
            }
        }
        if (count > 2) g.drawString(font, (menu.machinePage() + 1) + "/" + ((count + 1) / 2),
                411, 171, 0xFFFFE5C0, false);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        if (mouseX >= leftPos + storageX() && mouseX < leftPos + storageX() + 197
                && mouseY >= topPos + 22 && mouseY < topPos + 151) {
            if (deltaY > 0) send(0);
            else if (deltaY < 0) send(1);
            return true;
        }
        if (panelOpen() && mouseX >= leftPos + 350 && mouseX < leftPos + EXPANDED_WIDTH
                && mouseY >= topPos + 20 && mouseY <= topPos + 191) {
            if (deltaY > 0) send(310);
            else if (deltaY < 0) send(311);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g, mouseX, mouseY, partialTick);
        super.render(g, mouseX, mouseY, partialTick);
        for(int i=0;i<45;i++){var slot=menu.slots.get(i);var st=slot.getItem();var data=st.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);if(data==null)continue;int count=data.copyTag().getInt("tota_reef_display_quantity");if(count<=0)continue;String label=com.devaxo.templeoftheaxolotl.repository.CompactQuantity.format(count);g.pose().pushPose();float scale=Math.min(.72f,15f/Math.max(1,font.width(label)));g.pose().translate(leftPos+slot.x+17,topPos+slot.y+16-8*scale,300);g.pose().scale(scale,scale,1);g.drawString(font,label,-font.width(label),0,0xFFFFFFFF,true);g.pose().popPose();}
        renderTooltip(g, mouseX, mouseY);
    }

    /**
     * Reef.IO Abyssal Chest mode selector. Unlike a cycling Button, this control
     * sends the *absolute* requested mode to the server. The thumb snaps to one
     * of three positions, so INPUT -> OFF can never transiently select OUTPUT.
     *
     * UI order: INPUT (left) / OFF (center) / OUTPUT (right).
     * Backend modes: 1 / 0 / 2; menu button IDs: 406 / 405 / 407.
     */
    private final class ChestModeSlider extends AbstractSliderButton {
        private static final int NO_PENDING = -3;
        private int displayedMode = 0;
        private int pendingMode = NO_PENDING;
        private int pendingTicks;
        private boolean dragging;

        private ChestModeSlider() {
            super(0, 0, 102, 18, Component.literal("Chest  I  OFF  O"), 0.5);
            updateMessage();
        }

        private double positionFor(int mode) {
            return mode == 1 ? 0.0 : mode == 2 ? 1.0 : 0.5;
        }

        private int modeFor(double position) {
            return position < 1.0 / 3.0 ? 1 : position > 2.0 / 3.0 ? 2 : 0;
        }

        @Override protected void updateMessage() {
            setMessage(Component.literal(switch (displayedMode) {
                case -2 -> "Chests: NONE";
                case -1 -> "Chests: MIXED";
                default -> "Chest  I  OFF  O";
            }));
        }

        @Override protected void applyValue() {
            if (!active) return;
            int chosen = modeFor(value);
            // Prevent freeform slider positions and repeated packets for one
            // segment during a mouse drag / keyboard navigation.
            value = positionFor(chosen);
            updateMessage();
            if (chosen == displayedMode) return;
            displayedMode = chosen;
            pendingMode = chosen;
            pendingTicks = 40;
            send(405 + chosen); // 405 OFF, 406 INPUT, 407 OUTPUT
        }

        /** Keep the thumb in sync with server-confirmed network/chest states. */
        private void syncFromMenu(int serverMode) {
            if (serverMode == -2) {
                pendingMode = NO_PENDING;
                displayedMode = -2;
                value = 0.5;
                updateMessage();
                return;
            }
            if (pendingMode != NO_PENDING) {
                if (serverMode == pendingMode) pendingMode = NO_PENDING;
                else if (pendingTicks-- > 0) return; // avoid stale sync snapping the thumb back
                else pendingMode = NO_PENDING;
            }
            if (dragging) return;
            displayedMode = serverMode; // -1 MIXED or 0 OFF, 1 INPUT, 2 OUTPUT
            value = positionFor(serverMode);
            updateMessage();
        }

        @Override public void onClick(double mouseX, double mouseY) {
            dragging = true;
            super.onClick(mouseX, mouseY);
        }

        @Override protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
            super.onDrag(mouseX, mouseY, dragX, dragY);
        }

        @Override public void onRelease(double mouseX, double mouseY) {
            super.onRelease(mouseX, mouseY);
            dragging = false;
        }

        @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (active && isFocused() && (keyCode == 263 || keyCode == 262)) {
                int position = displayedMode == 1 ? 0 : displayedMode == 2 ? 2 : 1;
                int next = Math.max(0, Math.min(2, position + (keyCode == 263 ? -1 : 1)));
                value = next == 0 ? 0.0 : next == 2 ? 1.0 : 0.5;
                applyValue();
                return true;
            }
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }
    @Override public boolean mouseClicked(double x,double y,int button) {
        if(searchBox!=null&&!searchBox.isMouseOver(x,y)) searchBox.setFocused(false);
        if (!menu.wireless() && button == 0 && hasShiftDown() && hasControlDown()
                && menu.getCarried().isEmpty()) {
            var output = menu.slots.get(ReefDashboardMenu.CRAFT_RESULT);
            if (x >= leftPos + output.x && x < leftPos + output.x + 16
                    && y >= topPos + output.y && y < topPos + output.y + 16) {
                massCraftClick = true;
                send(ReefDashboardMenu.MASS_CRAFT_BUTTON);
                return true; // do not also send vanilla QUICK_MOVE
            }
        }
        return super.mouseClicked(x,y,button);
    }

    @Override public boolean mouseReleased(double x, double y, int button) {
        if (button == 0 && massCraftClick) {
            massCraftClick = false;
            return true;
        }
        return super.mouseReleased(x, y, button);
    }
}
