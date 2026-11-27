package com.devaxo.templeoftheaxolotl.client;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.entity.AxoCthuluEntity;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** Server-stage-driven 11-second cinematic with no forced camera or movement changes. */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID, value = Dist.CLIENT)
public final class EldritchCinematicOverlay {
    private static final String DIALOGUE = "Fine.... I'll Drag You to the Depths Myself";
    private static final net.minecraft.resources.ResourceLocation BONY_BONES =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","bony_bones");
    private static final String FINAL_TITLE = "AXOCTHULU — THE UNBOUND ABYSS";
    private static java.util.UUID displayedUuid;
    private static int lastStage = -1;
    private static int finalTitleTicks;
    private EldritchCinematicOverlay() { }

    private static AxoCthuluEntity activeBoss(Minecraft mc) {
        if (mc.player == null || mc.level == null || !mc.level.dimension().location().getPath().equals("eldritch_waters")) return null;
        return mc.level.getEntitiesOfClass(AxoCthuluEntity.class,
                mc.player.getBoundingBox().inflate(512), boss -> boss.isAlive())
                .stream().min(java.util.Comparator.comparingDouble(mc.player::distanceToSqr)).orElse(null);
    }

    /**
     * Dominion remains the ONE Eldritch Waters sound stream during AxoCthulu's
     * full encounter. Stage four only ducks that same Ambient/Environment stream;
     * there is no independent boss soundtrack instance to overlap/restart.
     */
    public static float dominionCinematicGain(Minecraft mc) {
        AxoCthuluEntity boss = activeBoss(mc);
        if (boss == null || boss.getEncounterStage() != 4) return 1.0F;
        int elapsed = Math.max(0, 220 - boss.getAwakeningTicks());
        if (elapsed < 30) return 0.03F;
        return 0.03F + Math.min(1F, (elapsed - 30) / 135F) * 0.97F;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused()) return;
        AxoCthuluEntity boss = activeBoss(mc);
        if (boss == null) {
            displayedUuid = null;
            lastStage = -1;
            finalTitleTicks = 0;
            return;
        }
        // The UUID selects one existing entity, not one bar per client tick.
        // If the previous boss dies, a new entity binds a fresh HUD lifecycle.
        if(!boss.getUUID().equals(displayedUuid)) {
            displayedUuid=boss.getUUID();
            lastStage=-1;
            finalTitleTicks=0;
        }
        int stage = boss.getEncounterStage();
        if (stage != lastStage) {
            if (stage == 5 && lastStage == 4) finalTitleTicks = 110;
            lastStage = stage;
        }
        if (finalTitleTicks > 0) finalTitleTicks--;
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || mc.options.hideGui) return;
        AxoCthuluEntity boss = activeBoss(mc);
        if (boss == null) return;
        var g = event.getGuiGraphics();
        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2;
        // Only this one UUID-bound custom HUD renders AxoCthulu's status.
        // It replaces (not overlaps) the vanilla ServerBossEvent entirely.
        int bw = Math.min(252,g.guiWidth()-46);
        int left = cx-bw/2;
        int top = 19;
        int stage=boss.getEncounterStage();
        // Wider margins keep the title and progress labels clear of the frame.
        g.fill(left-13,top-13,left+bw+13,top+48,0xDB0A0610);
        g.fill(left-12,top-12,left+bw+12,top-10,0xFFE0B36B);
        g.fill(left-12,top+44,left+bw+12,top+46,0xFFE0B36B);
        g.fill(left-13,top-12,left-11,top+46,0xFFE0B36B);
        g.fill(left+bw+11,top-12,left+bw+13,top+46,0xFFE0B36B);
        g.drawCenteredString(mc.font,"AXOCTHULU  •  THE ELDRITCH FATHER",cx,top-5,0xFFFFAAAA);
        g.fill(left,top+11,left+bw,top+23,0xFF0C162A);
        if(stage==5){
            float pct=net.minecraft.util.Mth.clamp(boss.getHealth()/Math.max(1f,boss.getMaxHealth()),0f,1f);
            int fill=(int)((bw-4)*pct);
            g.fill(left+2,top+13,left+2+fill,top+21,0xFFCB3048);
            g.drawCenteredString(mc.font,(int)Math.ceil(boss.getHealth())+" / "+(int)boss.getMaxHealth()+" HP",cx,top+27,0xFFFFC7C8);
            g.drawCenteredString(mc.font,boss.getHudRemainingMobs()>0 ? "GUARD: 1  •  IMMUNE" : "GUARD: 0  •  STRIKE READY",cx,top+38,0xFFAAD8FF);
        }else{
            // Four BLUE shield rings; baby blue flashes only during the genuine
            // server-authoritative shield-strike window.
            boolean ready=boss.isShieldStrikeReady();
            int flash=(mc.level.getGameTime()/7L)%2L==0L ? 0xFF95EFFF : 0xFF266EC4;
            for(int i=0;i<4;i++){
                int l=left+2+i*(bw-4)/4;
                int rr=left+2+(i+1)*(bw-4)/4-2;
                int color=i<stage ? 0xFF1B3049 : (ready&&i==stage ? flash : 0xFF286AAE);
                g.fill(l,top+13,rr,top+21,color);
            }
            g.drawCenteredString(mc.font,stage==4?"CRIMSON AWAKENING":"WAVE "+(stage+1)+" / 4",cx,top+27,0xFFAAD8FF);
            g.drawCenteredString(mc.font,stage==4?"SHIELDS BROKEN" : "MOBS REMAINING: " + boss.getHudRemainingMobs() +
                    (ready?"  •  SHIELD READY":""),cx,top+38,ready?0xFFACEEFF:0xFFBDD8F1);
        }
        if (boss.getEncounterStage() == 4) {
            int elapsed = Math.max(0, 220 - boss.getAwakeningTicks());
            // First 20 ticks are deliberately quiet; typewriter reveal uses server progress.
            int letters = Math.min(DIALOGUE.length(), Math.max(0, (elapsed - 20) / 4));
            if (letters == 0) return;
            // Keep a fixed two-line layout while the typewriter reveals text.
            // The exact uploaded Bony Bones font is used at 2x normal scale.
            int breakAt=DIALOGUE.indexOf("to the Depths");
            String first=DIALOGUE.substring(0,Math.min(letters,breakAt)).stripTrailing();
            String second=letters>breakAt?DIALOGUE.substring(breakAt,letters):"";
            var head=net.minecraft.network.chat.Component.literal(first)
                    .withStyle(style->style.withFont(BONY_BONES));
            var tail=net.minecraft.network.chat.Component.literal(second)
                    .withStyle(style->style.withFont(BONY_BONES));
            int maxText=Math.max(mc.font.width(head),mc.font.width(tail));
            float scale=Math.min(2.0F,(g.guiWidth()-38F)/Math.max(1,maxText));
            int halfWidth=(int)(maxText*scale/2)+18;
            g.fill(cx-halfWidth,cy-36,cx+halfWidth,cy+35,0xB3150017);
            g.pose().pushPose();
            g.pose().translate(cx,cy,0);
            g.pose().scale(scale,scale,1F);
            g.drawCenteredString(mc.font,head,0,-14,0xFFFF8999);
            if(!second.isEmpty())g.drawCenteredString(mc.font,tail,0,3,0xFFFF8999);
            g.pose().popPose();
        } else if (boss.getEncounterStage() == 5 && finalTitleTicks > 0) {
            int width = mc.font.width(FINAL_TITLE);
            g.fill(cx - width / 2 - 14, cy - 23, cx + width / 2 + 14, cy + 12, 0xB3150017);
            g.drawCenteredString(mc.font, FINAL_TITLE, cx, cy - 7, 0xFFFF8A92);
        }
    }
}
