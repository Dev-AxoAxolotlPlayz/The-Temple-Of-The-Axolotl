package com.devaxo.templeoftheaxolotl.abyss;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** All waterloggable states emitted by Abyss worldgen are submerged. */
public final class AbyssWorldgenWaterlogging {
    private AbyssWorldgenWaterlogging() { }
    public static BlockState wet(BlockState state) {
        return state.hasProperty(BlockStateProperties.WATERLOGGED)
                ? state.setValue(BlockStateProperties.WATERLOGGED, true) : state;
    }
}
