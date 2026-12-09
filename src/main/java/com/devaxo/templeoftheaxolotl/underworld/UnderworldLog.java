package com.devaxo.templeoftheaxolotl.underworld;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.ItemAbilities;
public final class UnderworldLog extends RotatedPillarBlock {
 private final String family;private final boolean wood;
 public UnderworldLog(String family,boolean wood,Properties p){super(p);this.family=family;this.wood=wood;}
 @Override public BlockState getToolModifiedState(BlockState state,UseOnContext ctx,ItemAbility ability,boolean simulate){if(ability==ItemAbilities.AXE_STRIP)return UnderworldBlocks.get("stripped_"+family+(wood?"_wood":"_log")).defaultBlockState().setValue(AXIS,state.getValue(AXIS));return super.getToolModifiedState(state,ctx,ability,simulate);}
}
