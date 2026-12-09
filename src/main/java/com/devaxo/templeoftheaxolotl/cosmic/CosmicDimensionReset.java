package com.devaxo.templeoftheaxolotl.cosmic;
import net.minecraft.commands.CommandSourceStack;
import com.devaxo.templeoftheaxolotl.guide.DeveloperDimensionReset;
/** Compatibility entry point for the shared shutdown-safe dimension reset service. */
public final class CosmicDimensionReset {
 public static int request(CommandSourceStack source){return DeveloperDimensionReset.cosmic(source);}
 private CosmicDimensionReset(){}
}
