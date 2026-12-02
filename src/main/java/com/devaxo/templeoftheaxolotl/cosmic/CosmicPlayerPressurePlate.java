package com.devaxo.templeoftheaxolotl.cosmic;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.phys.AABB;

/** Star-Speckled and Lunawood plates are deliberately player-only. */
public final class CosmicPlayerPressurePlate extends PressurePlateBlock {
    public CosmicPlayerPressurePlate(BlockSetType material,BlockBehaviour.Properties properties) {
        super(material,properties);
    }
    @Override protected int getSignalStrength(Level level,BlockPos pos) {
        AABB area=new AABB(pos.getX()+0.125D,pos.getY(),pos.getZ()+0.125D,
                pos.getX()+0.875D,pos.getY()+0.5D,pos.getZ()+0.875D);
        return level.getEntitiesOfClass(Player.class,area,p->!p.isSpectator()).isEmpty()?0:15;
    }
}
