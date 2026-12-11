package com.devaxo.templeoftheaxolotl.workstation;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;
public final class SixFaceShapes {
 public static VoxelShape oriented(Direction base,double a,double b,double start,double end){return switch(base){case DOWN->Block.box(a,start,a,b,end,b);case UP->Block.box(a,16-end,a,b,16-start,b);case NORTH->Block.box(a,a,start,b,b,end);case SOUTH->Block.box(a,a,16-end,b,b,16-start);case WEST->Block.box(start,a,a,end,b,b);case EAST->Block.box(16-end,a,a,16-start,b,b);};}
}
