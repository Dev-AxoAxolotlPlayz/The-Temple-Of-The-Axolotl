package com.devaxo.templeoftheaxolotl.palace;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Cull a boundary only when the same glass material fully covers that face. */
public final class PalaceGlassShapes {
    private PalaceGlassShapes() {}
    private static String material(BlockState s) {
        var id = BuiltInRegistries.BLOCK.getKey(s.getBlock());
        if (id.getNamespace().equals("temple_of_the_axolotl"))
            return PalaceArchitecture.GLASS_MATERIALS.getOrDefault(id.getPath(), id.toString());
        return id.toString();
    }
    private static boolean covered(BlockState state, BlockState other, Direction face) {
        if (!material(state).equals(material(other))) return false;
        VoxelShape a = Shapes.getFaceShape(state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO), face);
        VoxelShape b = Shapes.getFaceShape(other.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO), face.getOpposite());
        return !a.isEmpty() && !Shapes.joinIsNotEmpty(a, b, BooleanOp.ONLY_FIRST);
    }
    public static final class GlassSlab extends SlabBlock {
        public GlassSlab(Properties p){super(p);}
        @Override public boolean skipRendering(BlockState a, BlockState b, Direction face){return covered(a,b,face)||super.skipRendering(a,b,face);}
    }
    public static final class GlassStairs extends StairBlock {
        public GlassStairs(BlockState parent,Properties p){super(parent,p);}
        @Override public boolean skipRendering(BlockState a, BlockState b, Direction face){return covered(a,b,face)||super.skipRendering(a,b,face);}
    }
    public static final class GlassVerticalSlab extends PalaceShapeBlocks.VerticalSlab {
        public GlassVerticalSlab(Properties p){super(p);}
        @Override public boolean skipRendering(BlockState a, BlockState b, Direction face){return covered(a,b,face)||super.skipRendering(a,b,face);}
    }
    public static final class GlassVerticalStairs extends PalaceShapeBlocks.VerticalStairs {
        public GlassVerticalStairs(Properties p){super(p);}
        @Override public boolean skipRendering(BlockState a, BlockState b, Direction face){return covered(a,b,face)||super.skipRendering(a,b,face);}
    }
}
