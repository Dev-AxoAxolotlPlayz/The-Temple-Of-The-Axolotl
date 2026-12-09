package com.devaxo.templeoftheaxolotl.traps;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
public class RngesusTrapBlock extends Block {
 public static final BooleanProperty CONSUMED=BooleanProperty.create("consumed");
 public RngesusTrapBlock(BlockBehaviour.Properties properties){super(properties);registerDefaultState(stateDefinition.any().setValue(CONSUMED,false));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(CONSUMED);}
}
