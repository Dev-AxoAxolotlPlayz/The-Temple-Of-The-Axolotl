package com.devaxo.templeoftheaxolotl.workstation;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.network.chat.Component;
public final class CelestialEnchanterBlock extends Block {
 public CelestialEnchanterBlock(Properties p){super(p);}
 @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){if(player instanceof ServerPlayer sp)sp.openMenu(new SimpleMenuProvider((id,inv,viewer)->new CelestialEnchanterMenu(id,inv,p),Component.literal(s.is(Workstations.COSMIC_ENCHANTER.get())?"Cosmic Enchanter":"Celestial Enchanter")),buf->buf.writeBlockPos(p));return InteractionResult.sidedSuccess(l.isClientSide);}
}