package com.devaxo.templeoftheaxolotl.event;

import com.devaxo.templeoftheaxolotl.maze.TempleDimensionManager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Shared pressure depth scale for the Overworld, Ethereal Abyss and Origin Temple.
 * The Temple uses the Abyss' Y=200 to Y=0 depth scale.
 * Submersion checks remain in the calling event handlers.
 */
public final class TemplePressureScale {
    private TemplePressureScale() {}

    public static boolean exempt(Level level) { return level.dimension().equals(com.devaxo.templeoftheaxolotl.block.EldritchWatersPortalBlock.DIMENSION); }

    public static boolean usesAbyssScale(Level level) {
        // Keep the established 6.6 behavior for other non-Overworld dimensions,
        // including the Ethereal Abyss, while explicitly supporting the Temple.
        return level.dimension().equals(TempleDimensionManager.TEMPLE_DIMENSION)
                || !level.dimension().equals(Level.OVERWORLD);
    }

    public static double surface(Level level) {
        return usesAbyssScale(level) ? 200.0 : 62.0;
    }

    public static double depthRange(Level level) {
        return usesAbyssScale(level) ? 200.0 : 92.0;
    }

    public static double pressure(Player player) {
        Level level = player.level();
        if (exempt(level)) return 0;
        if (level.dimension().equals(Level.OVERWORLD)) {
            // A wet biome alone is not sufficient: a sealed aquifer below an ocean
            // is not part of the exposed water column. Scan only the current column.
            var eye = net.minecraft.core.BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
            if (!level.getBiome(eye).is(net.minecraft.tags.BiomeTags.IS_OCEAN)) return 0;
            int sea = level instanceof net.minecraft.server.level.ServerLevel server
                    ? server.getChunkSource().getGenerator().getSeaLevel() : 63;
            var cursor = eye.mutable();
            for (int y = eye.getY(); y < sea; y++) {
                cursor.setY(y);
                if (!level.getFluidState(cursor).is(net.minecraft.tags.FluidTags.WATER)) return 0;
            }
            return Math.max(0.0, Math.min(100.0, (sea - player.getEyeY()) * 100.0 / 92.0));
        }
        String dimension = level.dimension().location().toString();
        if (!dimension.equals("temple_of_the_axolotl:ethereal_abyss")
                && !level.dimension().equals(TempleDimensionManager.TEMPLE_DIMENSION)
                && !level.dimension().equals(com.devaxo.templeoftheaxolotl.maze.OriginTempleState.DIMENSION)
                && !level.dimension().equals(com.devaxo.templeoftheaxolotl.maze.ShallowsExpedition.DIMENSION)) return 0;
        return Math.max(0.0, Math.min(100.0,
                (surface(level) - player.getEyeY()) * 100.0 / depthRange(level)));
    }
}
