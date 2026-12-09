package com.devaxo.templeoftheaxolotl.client;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.event.StarryOowooShield;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Compact, normal-survival HUD. Does not hide the vanilla air, mount or hotbar layers. */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID, value = Dist.CLIENT)
public final class CelestialVitalsHud {
    private CelestialVitalsHud() {}

    // Vanilla's hotbar is 182 GUI pixels wide (center +/- 91). Keep every custom
    // element between those edges at ANY GUI scale. One row of hearts gets the
    // same 70-pixel lane as the shield bar, including its optional +N counter.
    public static final int COMPACT_BAR_WIDTH = 70;
    public static final int BONUS_HEART_LANE_WIDTH = 70;
    public static final int HOTBAR_TOP_OFFSET = 22;
    public static final int LEFT_BAR_OFFSET = -89;
    public static final int RIGHT_BAR_OFFSET = 19;
    public static final int SHIELD_OFFSET_FROM_HOTBAR_TOP = 14;
    private static final String[] HEART = {
            "0110110", "1111111", "1111111", "1111111", "0111110", "0011100", "0001000"
    };

    // Scoped to the one vanilla AIR_LEVEL layer; leave all unrelated render passes intact.
    private static boolean shiftedAirLayer;

    private static int airLayerYOffset(Player player) {
        // Vanilla bubbles would overlap the three stacked right-side bars.
        // With the armor bar hidden, only hunger+saturation need clearance.
        return player.getArmorValue() > 0 ? -13 : -5;
    }

    private static boolean visible() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.gameMode != null && mc.gameMode.canHurtPlayer()
                && !mc.options.hideGui && !mc.player.isSpectator();
    }

    @SubscribeEvent
    public static void replaceVanilla(RenderGuiLayerEvent.Pre event) {
        if (!visible()) return;
        var id = event.getName();
        // These five layers are separate in NeoForge 1.21.1. AIR_LEVEL stays vanilla.
        if (id.equals(VanillaGuiLayers.PLAYER_HEALTH)
                || id.equals(VanillaGuiLayers.ARMOR_LEVEL)
                || id.equals(VanillaGuiLayers.FOOD_LEVEL)
                || id.equals(VanillaGuiLayers.EXPERIENCE_BAR)
                || id.equals(VanillaGuiLayers.EXPERIENCE_LEVEL)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void moveAirAboveVitals(RenderGuiLayerEvent.Pre event) {
        shiftedAirLayer = false;
        if (!visible() || !event.getName().equals(VanillaGuiLayers.AIR_LEVEL)) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.player.isUnderWater()) return;
        event.getGuiGraphics().pose().pushPose();
        event.getGuiGraphics().pose().translate(0, airLayerYOffset(mc.player), 0);
        shiftedAirLayer = true;
    }

    @SubscribeEvent
    public static void restoreAirLayer(RenderGuiLayerEvent.Post event) {
        if (shiftedAirLayer && event.getName().equals(VanillaGuiLayers.AIR_LEVEL)) {
            event.getGuiGraphics().pose().popPose();
            shiftedAirLayer = false;
        }
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        int capacity = StarryOowooShield.capacity(event.getItemStack());
        if (capacity > 0) { // Preserve the shield tooltip as the first dynamic line.
            event.getToolTip().add(Component.literal("OowoO Shield: "
                    + StarryOowooShield.charge(event.getItemStack()) + " / " + capacity)
                    .withColor(0x55E5F0));
        }
        var item = event.getItemStack();
        int stage = com.devaxo.templeoftheaxolotl.item.CelestialOverdrive.level(item);
        if (stage > 0 && com.devaxo.templeoftheaxolotl.item.CelestialOverdrive.eligible(item)) {
            event.getToolTip().add(Component.literal("Celestial Overdrive: "
                    + com.devaxo.templeoftheaxolotl.item.CelestialOverdrive.name(stage))
                    .withColor(com.devaxo.templeoftheaxolotl.item.CelestialOverdrive.color(stage)));
            if (item.is(com.devaxo.templeoftheaxolotl.item.ModItems.COSMIC_TRIDENT.get())
                    || item.is(com.devaxo.templeoftheaxolotl.item.ModItems.AXOLITE_TRIDENT.get())) {
                event.getToolTip().add(Component.literal("Thrown flight speed: +"
                        + String.format(java.util.Locale.ROOT, "%.1f", stage * 0.5f)
                        + " (" + String.format(java.util.Locale.ROOT, "%.1f",
                        com.devaxo.templeoftheaxolotl.item.CelestialOverdrive.tridentFlightSpeed(item))
                        + " total)").withColor(0x79DBEC));
            }
        }
        if (com.devaxo.templeoftheaxolotl.item.CelestialOverdrive.eligible(item) && stage < 4) {
            event.getToolTip().add(Component.literal("Next ascension: "
                    + (stage == 3 ? "Eye of the Abyss + 10,000 XP (20,000 base)" : "Heart of the Abyss + 5,000 XP (10,000 base)")
                    + " + Diamond Block")
                    .withColor(0x9BAFB9));
        }
    }

    @SubscribeEvent
    public static void draw(RenderGuiEvent.Post event) {
        if (!visible()) return;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return;
        GuiGraphics g = event.getGuiGraphics();
        int cx = g.guiWidth() / 2;
        // Anchor the entire display to the TOP pixel of the vanilla hotbar.
        // Both bars and the XP dial fit strictly within its 182 GUI-pixel width.
        int hotbarTop = g.guiHeight() - HOTBAR_TOP_OFFSET;
        int width = COMPACT_BAR_WIDTH;
        int leftX = cx + LEFT_BAR_OFFSET;
        int rightX = cx + RIGHT_BAR_OFFSET;
        int shieldY = hotbarTop - SHIELD_OFFSET_FROM_HOTBAR_TOP;
        int healthY = hotbarTop - 6;
        int armorY = hotbarTop - 22;
        int saturationY = hotbarTop - 14;
        int hungerY = hotbarTop - 6;

        int maxShield = StarryOowooShield.maximum(player);
        int shield = StarryOowooShield.total(player);
        // Shield and armor bars vanish entirely when there is no contributing equipment.
        if (maxShield > 0)
            bar(g, leftX, shieldY, width, 5, ratio(shield, maxShield), 0xFF3DDCF1, false);
        bar(g, leftX, healthY, width, 5, ratio(player.getHealth(), player.getMaxHealth()), 0xFFEC303C, false);
        g.pose().pushPose();g.pose().translate(leftX+width/2.0,healthY+.1,0);g.pose().scale(.55F,.55F,1F);g.drawCenteredString(mc.font, String.format(java.util.Locale.ROOT,"%.1f / %.1f",player.getHealth(),player.getMaxHealth()),0,0,0xFFFFFFFF);g.pose().popPose();
        if (player.getArmorValue() > 0)
            bar(g, rightX, armorY, width, 5, ratio(player.getArmorValue(), 20), 0xFFB5B9C1, true);
        bar(g, rightX, saturationY, width, 5,
                ratio(player.getFoodData().getSaturationLevel(), 20), 0xFFFFB932, true);
        bar(g, rightX, hungerY, width, 5,
                ratio(player.getFoodData().getFoodLevel(), 20), 0xFFF07617, true);

        drawExperienceDial(g, mc, cx, hotbarTop - 13, player.experienceProgress, player.experienceLevel,event.getPartialTick().getGameTimeDeltaPartialTick(false));
        if(thermal!=0){int c=thermal==3?0xFFE73A39:thermal==2?0xFFFFD52F:0xFFFF8E26;String[] flame={"00100","00110","01110","11011","11111","01110"};for(int yy=0;yy<flame.length;yy++)for(int xx=0;xx<5;xx++)if(flame[yy].charAt(xx)=='1')g.fill(cx-17+xx,hotbarTop-7+yy,cx-16+xx,hotbarTop-6+yy,c);}
        // Absorption remains a set of actual heart symbols above the OowoO bar, never more health rows.
        float absorption = player.getAbsorptionAmount();
        if (absorption > 0) {
            drawBonusHearts(g, leftX, (maxShield > 0 ? shieldY : healthY) - 9,
                    absorption, 0xFFFFC84B, 0xFF8F6019);
        }
    }

    /** Shared by the existing Siphon overlay so cyan bonus hearts line up with absorption. */
    public static void drawBonusHearts(GuiGraphics g, int x, int y, float amount, int full, int dim) {
        int hearts = Math.max(0, (int)Math.ceil(amount / 2.0f));
        // Eight 7px hearts at 9px spacing exactly fit the 70px bar lane.
        // Reserve room for "+N" text instead of extending past the hotbar.
        Minecraft mc = Minecraft.getInstance();
        int visibleHearts = Math.min(8, hearts);
        while (visibleHearts > 0 && hearts > visibleHearts
                && visibleHearts * 9 + 2 + mc.font.width("+" + (hearts - visibleHearts))
                        > BONUS_HEART_LANE_WIDTH) {
            visibleHearts--;
        }
        for (int i = 0; i < visibleHearts; i++) {
            float present = amount - i * 2.0f;
            int px = x + i * 9;
            for (int row = 0; row < HEART.length; row++) {
                for (int col = 0; col < HEART[row].length(); col++) {
                    if (HEART[row].charAt(col) == '1') {
                        int color = present >= 2f || col < 4 ? full : dim;
                        g.fill(px + col, y + row, px + col + 1, y + row + 1, color);
                    }
                }
            }
        }
        if (hearts > visibleHearts) {
            String extra = "+" + (hearts - visibleHearts);
            g.drawString(mc.font, extra, x + visibleHearts * 9 + 2, y - 1, full, true);
        }
    }

    private static void bar(GuiGraphics g, int x, int y, int w, int h,
                            float progress, int color, boolean fromRight) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF17212A);
        g.fill(x, y, x + w, y + h, 0xFF30323C);
        int filled = Math.round(w * Math.max(0f, Math.min(1f, progress)));
        if (filled > 0) {
            int begin = fromRight ? x + w - filled : x;
            g.fill(begin, y, begin + filled, y + h, color);
            g.fill(begin, y, begin + filled, y + 1, 0x77FFFFFF);
        }
    }

    private static float ratio(float value, float maximum) {
        return maximum <= 0f ? 0f : Math.max(0f, Math.min(1f, value / maximum));
    }

    public static int thermal=0;
    private static com.devaxo.templeoftheaxolotl.underworld.CharonTrackingPayload charon;
    private static double trackFromX,trackFromZ; private static long trackStart;
    private static double trackFraction(){return Math.max(0,Math.min(1,(System.nanoTime()-trackStart)/250_000_000.0));}
    public static void charon(com.devaxo.templeoftheaxolotl.underworld.CharonTrackingPayload v){
        double f=trackFraction(); boolean reset=charon==null||!charon.valid()||!v.valid()||v.dock()!=charon.dock()||v.dock()||Math.hypot(v.x()-charon.x(),v.z()-charon.z())>32;
        trackFromX=reset?v.x():trackFromX+(charon.x()-trackFromX)*f;trackFromZ=reset?v.z():trackFromZ+(charon.z()-trackFromZ)*f;trackStart=System.nanoTime();charon=v;
    }
    private static boolean tracking(Minecraft mc){return charon!=null&&charon.valid()&&mc.player!=null&&mc.player.level().dimension().location().toString().equals("temple_of_the_axolotl:limbo");}
    private static void drawExperienceDial(GuiGraphics g, Minecraft mc, int cx, int cy,
                                           float progress, int level,float partial) {
        // One clockwise revolution per level, with the XP level counter above the dial.
        // Compact central XP counter; no overlap with the adjacent bar lanes.
        boolean tracking=tracking(mc);int radius = 12;
        int outer2 = radius * radius;
        int inner2 = (radius - 2) * (radius - 2);
        for (int y = -radius; y <= radius; y++) {
            for (int x = -radius; x <= radius; x++) {
                int r2 = x * x + y * y;
                if (r2 > outer2) continue;
                int color = tracking?(r2>=inner2?0xFF8C7440:0xFFCFB16C):(r2 >= inner2 ? 0xFF277E10 : 0xFF79EE15);
                g.fill(cx + x, cy + y, cx + x + 1, cy + y + 1, color);
            }
        }
        for (int tick = 0; tick < 12; tick++) {
            double angle = Math.PI * tick / 6.0;
            int px = cx + (int)Math.round(Math.sin(angle) * 10);
            int py = cy - (int)Math.round(Math.cos(angle) * 10);
            g.fill(px, py, px + 1, py + 1, 0xFF2D6E13);
        }
        double angle = Math.PI * 2.0 * Math.max(0f, Math.min(1f, progress));double distance=0;if(tracking){var pos=mc.player.getPosition(partial);double f=trackFraction(),dx=trackFromX+(charon.x()-trackFromX)*f-pos.x,dz=trackFromZ+(charon.z()-trackFromZ)*f-pos.z;distance=Math.hypot(dx,dz);angle=Math.atan2(-dx,dz)-Math.toRadians(net.minecraft.util.Mth.rotLerp(partial,mc.player.yRotO,mc.player.getYRot()));}
        int ex = cx + (int)Math.round(Math.sin(angle) * 9);
        int ey = cy - (int)Math.round(Math.cos(angle) * 9);
        pixelLine(g, cx, cy, ex, ey, 0xFF163914);
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFF163914);
        String text = tracking?Math.round(distance)+"m":Integer.toString(level);
        g.drawString(mc.font, text, cx - mc.font.width(text)/2, cy - radius - 12, tracking?0xFFE7CB83:0xFF81F327, true);
    }

    private static void pixelLine(GuiGraphics g, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0), sx = x0 < x1 ? 1 : -1;
        int dy = -Math.abs(y1 - y0), sy = y0 < y1 ? 1 : -1;
        int error = dx + dy;
        while (true) {
            g.fill(x0, y0, x0 + 1, y0 + 1, color);
            if (x0 == x1 && y0 == y1) break;
            int twice = error * 2;
            if (twice >= dy) { error += dy; x0 += sx; }
            if (twice <= dx) { error += dx; y0 += sy; }
        }
    }
}
