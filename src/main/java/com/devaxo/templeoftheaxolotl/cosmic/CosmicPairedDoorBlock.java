package com.devaxo.templeoftheaxolotl.cosmic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;

/** Vanilla wood-door physics with synchronized player-operated double-door pairs. */
public final class CosmicPairedDoorBlock extends DoorBlock {
    public CosmicPairedDoorBlock(BlockSetType type,BlockBehaviour.Properties properties) {super(type,properties);}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,
                                                           Player player,BlockHitResult hit) {
        InteractionResult result=super.useWithoutItem(state,level,pos,player,hit);
        if(level.isClientSide)return result;
        BlockPos bottom=state.getValue(HALF)==DoubleBlockHalf.LOWER?pos:pos.below();
        BlockState main=level.getBlockState(bottom);
        if(!main.is(this))return result;
        Direction facing=main.getValue(FACING);
        boolean open=main.getValue(OPEN);
        for(Direction side:new Direction[]{facing.getClockWise(),facing.getCounterClockWise()}) {
            BlockPos nearby=bottom.relative(side);
            BlockState twin=level.getBlockState(nearby);
            if(!twin.is(this)||twin.getValue(HALF)!=DoubleBlockHalf.LOWER
                    ||twin.getValue(FACING)!=facing||twin.getValue(HINGE)==main.getValue(HINGE)
                    ||twin.getValue(POWERED))continue;
            BlockState upper=level.getBlockState(nearby.above());
            if(!upper.is(this)||upper.getValue(HALF)!=DoubleBlockHalf.UPPER)continue;
            if(twin.getValue(OPEN)!=open) {
                level.setBlock(nearby,twin.setValue(OPEN,open),3);
                level.setBlock(nearby.above(),upper.setValue(OPEN,open),3);
            }
            break;
        }
        return result;
    }
}
