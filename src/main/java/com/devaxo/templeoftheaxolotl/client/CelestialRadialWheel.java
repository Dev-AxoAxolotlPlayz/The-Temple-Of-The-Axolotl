package com.devaxo.templeoftheaxolotl.client;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.compass.CelestialQuickPockets;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.network.CelestialQuickPocketsActionPayload;
import com.devaxo.templeoftheaxolotl.network.CelestialRadialActionPayload;
import com.devaxo.templeoftheaxolotl.network.InventoryStorageOpenPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Persistent C-key wheel: dynamic outer modules, three GUI shortcuts, nine quickswap pockets. */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID, value = Dist.CLIENT)
public final class CelestialRadialWheel extends Screen {
    public static final KeyMapping OPEN = new KeyMapping("key.temple_of_the_axolotl.celestial_radial", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C, "key.categories.temple_of_the_axolotl");
    private static final String[] NAMES = {"Armor Toggles", "Conduit Power", "Equipment Toggles", "Magnet", "Diary", "Field Guide", "Book of Axoluthu", "Companion Registry", "Abyssal Lantern", "Trident Mode", "Sustainable Farming", "Axoluthu's Promise", "Reef.IO Wireless"};
    // From 12 o'clock, clockwise: the top of the inner ring is reserved for three GUI shortcuts.
    private static final double[] POCKET_DEGREES = {-70, -100, -125, -155, 180, 155, 125, 100, 70};
    private static final String[] GUI_NAMES = {"Repository", "Lootbag", "HUD"};
    private static final int OUTER_RADIUS = 100, INNER_RADIUS = 54;
    private static int moduleFlags;
    private static CompoundTag pocketData = new CompoundTag();
    private static boolean snapshotReceived;

    private int selectedOuter = -1, selectedPocket = -1, selectedGui = -1;
    private boolean hoveringLock, hoveringCancel, hoveringReturnAll;

    public static void receiveState(int flags) { moduleFlags = flags; }
    public static int toggleFlags(){return moduleFlags;}
    public static void receivePockets(CompoundTag state) {
        pocketData = state == null ? new CompoundTag() : state.copy();
        snapshotReceived = true;
    }
    private CelestialRadialWheel() { super(Component.literal("Celestial Wheel")); }
    public static final class Registration {
        public static void register(RegisterKeyMappingsEvent event) { event.register(OPEN); }
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.tickCount % 20 == 0)
            PacketDistributor.sendToServer(new com.devaxo.templeoftheaxolotl.network.TridentFovPayload(mc.options.fov().get()));
        if (mc.player != null && mc.screen == null && OPEN.consumeClick()) {
            pocketData = new CompoundTag();
            snapshotReceived = false;
            mc.setScreen(new CelestialRadialWheel());
            PacketDistributor.sendToServer(new CelestialRadialActionPayload(-1));
            PacketDistributor.sendToServer(new CelestialQuickPocketsActionPayload(-1, -1));
        }
    }
    @Override public boolean isPauseScreen() { return false; }

    /** Only actual equipped actions are rendered. Existing action IDs remain unchanged. */
    private static List<Integer> activeActions() {
        List<Integer> result = new ArrayList<>();
        if((moduleFlags&((1<<10)|(1<<11)|(1<<20)|(1<<26)))!=0)result.add(0);result.add(2);if((moduleFlags&(1<<13))!=0)result.add(3);
        for (int i = 4; i <= 7; i++) if ((moduleFlags & (1 << i)) != 0) result.add(i);
        if ((moduleFlags & 512) != 0) result.add(8);
        
        
        if ((moduleFlags & (1 << 18)) != 0) result.add(11);
        if ((moduleFlags & (1 << 19)) != 0) result.add(12);
        return result;
    }

    private static int pocketX(int center, int index) {
        return center + (int)Math.round(Math.sin(Math.toRadians(POCKET_DEGREES[index])) * INNER_RADIUS);
    }
    private static int pocketY(int center, int index) {
        return center - (int)Math.round(Math.cos(Math.toRadians(POCKET_DEGREES[index])) * INNER_RADIUS);
    }
    private static boolean within(double x, double y, int cx, int cy, int radius) {
        return Math.abs(x - cx) <= radius && Math.abs(y - cy) <= radius;
    }

    private static CompoundTag pocket(int index) {
        ListTag slots = pocketData.getList("Pockets", 10);
        return index >= 0 && index < slots.size() ? slots.getCompound(index) : new CompoundTag();
    }
    private static ItemStack decode(CompoundTag tag) {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null || tag.isEmpty() ? ItemStack.EMPTY : ItemStack.parseOptional(mc.level.registryAccess(), tag);
    }
    private static int heldAt(int pocket) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return -1;
        int[] homes = pocketData.getIntArray("Homes");
        for (int i = 0; i < Math.min(9, homes.length); i++)
            if (homes[i] == pocket + 1 && !mc.player.getInventory().getItem(i).isEmpty()) return i;
        return -1;
    }
    private static int amount(CompoundTag pocket) {
        int total = 0;
        ListTag slots = pocket.getList("Stacks", 10);
        for (int i = 0; i < slots.size(); i++) total += decode(slots.getCompound(i)).getCount();
        return total;
    }
    private static ItemStack iconItem(int index) {
        CompoundTag slot = pocket(index);
        ListTag stacks = slot.getList("Stacks", 10);
        if (!stacks.isEmpty()) return decode(stacks.getCompound(stacks.size() - 1));
        return decode(slot.getCompound("Template"));
    }

    private static boolean compassAvailable(){var mc=Minecraft.getInstance();return com.devaxo.templeoftheaxolotl.compass.TempleNavigationClient.current().heading().equals("AXOLITE NAVIGATION")&&com.devaxo.templeoftheaxolotl.compass.TempleNavigationClient.current().equipped()||mc.player!=null&&(mc.player.getOffhandItem().is(ModItems.TEMPLE_SEEKER.get())||mc.player.getInventory().items.stream().anyMatch(s->s.is(ModItems.TEMPLE_SEEKER.get())));}
    private void updateHover(double mx, double my) {
        int cx = width / 2, cy = height / 2;
        selectedOuter = -1; selectedPocket = -1; selectedGui = -1;
        hoveringCancel = within(mx, my, cx, cy, 18);
        hoveringLock = within(mx, my, cx, cy + 31, 10);
        // Bottom-right inside the panel, outside both the 54px pocket ring
        // and the 100px outer-action ring. Never hijack saved-slot clicks.
        hoveringReturnAll = within(mx, my, cx + 103, cy + 113, 11);
        if (hoveringCancel || hoveringLock || hoveringReturnAll) return;
        for (int i = 0; i < 3; i++) {
            if (within(mx, my, cx + (i - 1) * 27, cy - (i == 1 ? 61 : 49), 11)) { selectedGui = i; return; }
        }
        for (int i = 0; i < 9; i++) {
            if (within(mx, my, pocketX(cx,i), pocketY(cy,i), 10)) { selectedPocket = i; return; }
        }
        List<Integer> actions = activeActions();
        int count = actions.size();
        for (int position = 0; position < count; position++) {
            double angle = position * Math.PI * 2 / count;
            int x = cx + (int)Math.round(Math.sin(angle) * OUTER_RADIUS);
            int y = cy - (int)Math.round(Math.cos(angle) * OUTER_RADIUS);
            if (within(mx, my, x, y, 16)) { selectedOuter = actions.get(position); return; }
        }
    }

    private static boolean active(int index) {
        if (index == 10) return (moduleFlags & (1 << 17)) != 0;
        return index == 9 || index == 11 || index == 12 || (moduleFlags & (1 << index)) != 0;
    }
    private static void drawLock(GuiGraphics g, int x, int y, boolean locked) {
        int color = locked ? 0xFF64ECCD : 0xFFB1BCCB;
        // Pixel padlock, drawn without external textures or font glyph dependencies.
        g.fill(x - 5, y - 2, x + 5, y + 6, 0xFF152B39);
        g.renderOutline(x - 5, y - 2, 10, 8, color);
        g.fill(x - 3, y - 8, x + 3, y - 6, color);
        g.fill(x - 4, y - 7, x - 2, y - 2, color);
        g.fill(x + 2, y - 7, x + 4, y - 2, color);
        if (!locked) g.fill(x + 2, y - 6, x + 5, y - 2, 0xFF152B39);
        g.fill(x - 1, y + 1, x + 1, y + 4, color);
    }

    // In MC 1.21.1 Screen.render() calls renderBackground() again when rendering widgets.
    // Our wheel draws its geometry before super.render(), so permit only the first
    // background/blur pass per frame; keep buttons and tooltips above a sharp panel.
    private boolean backgroundDrawnThisFrame;

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
        if (backgroundDrawnThisFrame) return;
        backgroundDrawnThisFrame = true;
        super.renderBackground(g, mx, my, partial);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        backgroundDrawnThisFrame = false;
        renderBackground(g, mx, my, partial);
        int cx = width / 2, cy = height / 2;
        updateHover(mx, my);
        g.fill(cx - 143, cy - 143, cx + 143, cy + 143, 0x650E243B);
        List<Integer> actions = activeActions();
        for (int position = 0; position < actions.size(); position++) {
            int index = actions.get(position);
            double angle = position * Math.PI * 2 / actions.size();
            int x = cx + (int)Math.round(Math.sin(angle) * OUTER_RADIUS);
            int y = cy - (int)Math.round(Math.cos(angle) * OUTER_RADIUS);
            g.fill(x - 16, y - 16, x + 16, y + 16, selectedOuter == index ? 0xDD287F9E : 0xBB1D354F);
            g.renderOutline(x - 16, y - 16, 32, 32, active(index) ? 0xFF6CF1CB : 0xFF5D8199);
            ModuleIcons.item(g, x - 8, y - 8, index == 11 ? 12 : index == 12 ? 13 : index);
        }

        // Repository, Lootbag, HUD: actual GUI buttons, not pockets or decorative filters.
        for (int i = 0; i < 3; i++) {
            int x = cx + (i - 1) * 27, y = cy - (i == 1 ? 61 : 49);
            g.fill(x - 11, y - 11, x + 11, y + 11, selectedGui == i ? 0xEE386B86 : 0xEE2E3847);
            g.renderOutline(x - 11, y - 11, 22, 22, 0xFFB6BDC8);
            ItemStack stack = switch (i) {
                case 0 -> new ItemStack(ModItems.CELESTIAL_REPOSITORY.get());
                case 1 -> new ItemStack(ModItems.TEMPLE_LOOTBAG.get());
                default -> new ItemStack(ModItems.TEMPLE_SEEKER.get());
            };
            g.renderFakeItem(stack, x - 8, y - 8);
        }

        for (int i = 0; i < 9; i++) {
            int x = pocketX(cx, i), y = pocketY(cy, i);
            CompoundTag slot = pocket(i);
            ItemStack icon = iconItem(i);
            int count = amount(slot);
            boolean reserved = !icon.isEmpty() && count == 0;
            g.fill(x - 10, y - 10, x + 10, y + 10, selectedPocket == i ? 0xFF4D6E85 : 0xFF77797F);
            g.fill(x - 8, y - 8, x + 8, y + 8, reserved ? 0xBB23313C : 0xFF303744);
            if (!icon.isEmpty()) {
                g.renderFakeItem(icon, x - 8, y - 8);
                g.flush(); g.pose().pushPose(); g.pose().translate(0,0,500);
                if (count > 0) {
                    String label = Integer.toString(count);
                    g.drawString(font, label, x + 10 - font.width(label), y + 3, 0xFFFFFFFF, true);
                } else if (heldAt(i) >= 0) {
                    g.drawString(font, "*", x + 6, y + 3, 0xFF88FFF1, true);
                }
                g.pose().popPose(); g.flush();
            }
        }

        g.fill(cx - 27, cy - 17, cx + 27, cy + 17, hoveringCancel ? 0xEE255879 : 0xEE142638);
        ModuleIcons.glyph(g, cx - 8, cy - 8, "cancel");
        g.fill(cx-12,cy-42,cx+12,cy-20,0xDD203F51);
        g.renderOutline(cx-12,cy-42,24,22,0xFF74E5D4);
        g.renderFakeItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WRITABLE_BOOK),cx-8,cy-39);
        boolean locked = pocketData.getBoolean("Locked");
        g.fill(cx - 12, cy + 20, cx + 12, cy + 42, hoveringLock ? 0xDD355B74 : 0xBB1B303D);
        drawLock(g, cx, cy + 30, locked);
        // One-click return: only saved pocket matches when locked; empty pockets
        // may receive unsaved hotbar items while unlocked.
        int returnX = cx + 103, returnY = cy + 113;
        g.fill(returnX - 12, returnY - 11, returnX + 12, returnY + 11,
                hoveringReturnAll ? 0xEE347D8B : 0xDD203F51);
        g.renderOutline(returnX - 12, returnY - 11, 24, 22, 0xFF74E5D4);
        g.drawCenteredString(font, "ALL", returnX, returnY - 4, 0xFFFFFFFF);
        if(RecallClient.ready&&RecallClient.cooldown==0&&!RecallClient.active()){g.fill(cx-115,cy-124,cx-91,cy-102,0xDD203F51);g.renderOutline(cx-115,cy-124,24,22,0xFF74E5D4);for(int h=0;h<6;h++)g.fill(cx-104-h,cy-121+h,cx-101+h,cy-120+h,0xFFB9F5FF);g.fill(cx-109,cy-115,cx-96,cy-106,0xFFB9F5FF);g.fill(cx-104,cy-111,cx-100,cy-106,0xFF203F51);}
        if(compassAvailable()){g.fill(cx-115,cy+102,cx-91,cy+124,0xDD203F51);g.renderOutline(cx-115,cy+102,24,22,0xFF74E5D4);g.renderFakeItem(new ItemStack(ModItems.TEMPLE_SEEKER.get()),cx-111,cy+105);}
        super.render(g, mx, my, partial);

        if(RecallClient.ready&&RecallClient.cooldown==0&&!RecallClient.active()&&mx>=cx-115&&mx<cx-91&&my>=cy-124&&my<cy-102){g.renderTooltip(font,Component.literal("Call of the Seas"),mx,my);}
        else if (mx>=cx-12&&mx<cx+12&&my>=cy-42&&my<cy-20) {
            g.renderTooltip(font, Component.literal("Open Quest Menu"),mx,my);
        } else if (selectedOuter >= 0) {
            boolean on = (moduleFlags & (1 << (selectedOuter == 10 ? 17 : selectedOuter))) != 0;
            String status = selectedOuter==0||selectedOuter==2 ? "OPEN" : selectedOuter == 9 ? ((moduleFlags & (1 << 15)) != 0 ? "Riptide X" : "Loyalty V")
                    : selectedOuter < 4 || selectedOuter == 8 || selectedOuter == 10 ? (on ? "ON" : "OFF") : "READY";
            g.renderTooltip(font, Component.literal(NAMES[selectedOuter] + ": " + status), mx, my);
        } else if (selectedGui >= 0) {
            g.renderTooltip(font, Component.literal("Open " + GUI_NAMES[selectedGui]), mx, my);
        } else if (hoveringCancel) {
            g.renderTooltip(font, Component.literal("Close wheel"), mx, my);
        } else if (hoveringLock) {
            g.renderTooltip(font, Component.literal(locked ? "LOCKED - click to edit pockets" : "UNLOCKED - click to protect assignments"), mx, my);
        } else if (hoveringReturnAll) {
            g.renderTooltip(font, Component.literal(locked
                    ? "Return all hotbar items to matching saved pockets"
                    : "Return hotbar to saved pockets (empty pockets accept new items)"), mx, my);
        } else if (selectedPocket >= 0) {
            ItemStack stack = iconItem(selectedPocket);
            String title = "Pocket " + (selectedPocket + 1) + (stack.isEmpty() ? " (empty)" : ": " + stack.getHoverName().getString());
            int count = amount(pocket(selectedPocket));
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(Component.literal(title + (count > 0 ? " x" + count : heldAt(selectedPocket) >= 0 ? " (in hand)" : "")));
            tooltip.add(Component.literal(locked ? "Left: swap | Right: return saved item" : "Left: swap | Right: store | Shift+Right: withdraw"));
            if (!locked) tooltip.add(Component.literal("Middle / Shift+Left: clear (returns stored items)"));
            g.renderTooltip(font, tooltip, java.util.Optional.empty(), mx, my);
        } else if (!snapshotReceived) {
            g.drawCenteredString(font, "Loading quick pockets...", cx, cy + 73, 0xFFB8EFFF);
        }
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        updateHover(mouseX, mouseY);
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            if (mouseX>=width/2-12&&mouseX<width/2+12&&mouseY>=height/2-42&&mouseY<height/2-20) { PacketDistributor.sendToServer(new InventoryStorageOpenPayload(3)); return true; }
            if(RecallClient.ready&&RecallClient.cooldown==0&&!RecallClient.active()&&within(mouseX,mouseY,width/2-103,height/2-113,11)){PacketDistributor.sendToServer(new CelestialRadialActionPayload(13));onClose();return true;}
            if(compassAvailable()&&within(mouseX,mouseY,width/2-103,height/2+113,11)){PacketDistributor.sendToServer(new com.devaxo.templeoftheaxolotl.network.AxoliteCompassPayload.Request(-3,true,false,""));return true;}
            if (hoveringCancel) { onClose(); return true; }
            if (hoveringLock) {
                PacketDistributor.sendToServer(new CelestialQuickPocketsActionPayload(CelestialQuickPockets.TOGGLE_LOCK, -1));
                return true;
            }
            if (hoveringReturnAll) {
                PacketDistributor.sendToServer(new CelestialQuickPocketsActionPayload(CelestialQuickPockets.RETURN_ALL, -1));
                return true;
            }
            if (selectedGui >= 0) {
                PacketDistributor.sendToServer(new InventoryStorageOpenPayload(selectedGui));
                return true;
            }
            if (selectedPocket >= 0) {
                int operation = Screen.hasShiftDown() ? CelestialQuickPockets.CLEAR : CelestialQuickPockets.SWAP;
                PacketDistributor.sendToServer(new CelestialQuickPocketsActionPayload(operation, selectedPocket));
                return true;
            }
            if (selectedOuter >= 0) {
                if(selectedOuter==0||selectedOuter==2){minecraft.setScreen(new EquipmentToggleScreen(selectedOuter==0));return true;}
                PacketDistributor.sendToServer(new CelestialRadialActionPayload(selectedOuter));
                // Deliberately DO NOT close on toggle; opened book/dashboard screens replace the wheel themselves.
                return true;
            }
            return true;
        }
        if (selectedPocket >= 0 && button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            int operation = Screen.hasShiftDown() ? CelestialQuickPockets.WITHDRAW : CelestialQuickPockets.DEPOSIT;
            PacketDistributor.sendToServer(new CelestialQuickPocketsActionPayload(operation, selectedPocket));
            return true;
        }
        if (selectedPocket >= 0 && button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
            PacketDistributor.sendToServer(new CelestialQuickPocketsActionPayload(CelestialQuickPockets.CLEAR, selectedPocket));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE || key == OPEN.getKey().getValue()) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }
}
