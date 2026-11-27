package com.devaxo.templeoftheaxolotl.client;
import net.minecraft.client.Minecraft;
/** Client display cache; periodically corrected by the authoritative server. */
public final class EternalGuardHudState {
    private static int remainingTicks;
    private static long receivedAt;
    private static net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;
    private EternalGuardHudState() { }
    public static void receive(int ticks) {
        Minecraft minecraft=Minecraft.getInstance();
        remainingTicks=Math.max(0,ticks);
        dimension=minecraft.level==null?null:minecraft.level.dimension();
        receivedAt=minecraft.level==null?0:minecraft.level.getGameTime();
    }
    public static int remainingSeconds() {
        Minecraft mc=Minecraft.getInstance();
        if(mc.level==null || dimension!=mc.level.dimension()) return 0;
        long elapsed=Math.max(0L,mc.level.getGameTime()-receivedAt);
        return (int)((Math.max(0L,remainingTicks-elapsed)+19L)/20L);
    }
}
