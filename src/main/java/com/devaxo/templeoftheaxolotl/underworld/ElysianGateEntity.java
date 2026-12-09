package com.devaxo.templeoftheaxolotl.underworld;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
public final class ElysianGateEntity extends BlockEntity {
 public float previousAngle,angle;private boolean initialized;
 public ElysianGateEntity(BlockPos p,BlockState s){super(UnderworldBlocks.GATE_ENTITY.get(),p,s);angle=previousAngle=s.getValue(ElysianGateBlock.STEP)*30F;}
 public void clientTick(){float target=getBlockState().getValue(ElysianGateBlock.STEP)*30F;if(!initialized){initialized=true;angle=previousAngle=target;}previousAngle=angle;angle+=Math.max(-10F,Math.min(10F,target-angle));}
}
