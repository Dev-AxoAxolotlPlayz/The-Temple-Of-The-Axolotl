package com.devaxo.templeoftheaxolotl.reef;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.network.chat.Component;
public final class OowooPrinterBlock extends Block {
 public OowooPrinterBlock(Properties p){super(p);}
 @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
  if(player instanceof ServerPlayer p){if(!OowooPrinterMenu.powered(p,pos))p.sendSystemMessage(Component.literal("Printer requires an owned, powered Reef.IO channel."));else p.openMenu(new SimpleMenuProvider((id,inv,who)->new OowooPrinterMenu(id,inv,p,pos),Component.literal("OowoO Printer")),buf->buf.writeBlockPos(pos));}
  return InteractionResult.sidedSuccess(level.isClientSide);
 }
}
