package com.devaxo.templeoftheaxolotl.client;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
@EventBusSubscriber(modid="temple_of_the_axolotl",value=Dist.CLIENT) public final class RepositoryPickInput {
 @SubscribeEvent public static void pick(InputEvent.InteractionKeyMappingTriggered e){var mc=Minecraft.getInstance();if(!e.isPickBlock()||mc.player==null||mc.level==null||mc.screen!=null||mc.player.isCreative()||mc.player.isSpectator()||!(mc.hitResult instanceof BlockHitResult hit)||hit.getType()!=HitResult.Type.BLOCK)return;
 var item=mc.level.getBlockState(hit.getBlockPos()).getCloneItemStack(hit,mc.level,hit.getBlockPos(),mc.player);if(item.isEmpty())return;
 for(var s:mc.player.getInventory().items)if(ItemStack.isSameItemSameComponents(s,item))return;
 PacketDistributor.sendToServer(new com.devaxo.templeoftheaxolotl.network.RepositoryPickPayload());}
}