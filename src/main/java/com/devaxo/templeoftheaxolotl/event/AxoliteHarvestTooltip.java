package com.devaxo.templeoftheaxolotl.event;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class AxoliteHarvestTooltip {
 @SubscribeEvent public static void tooltip(ItemTooltipEvent e) {
  if(ModItems.isAxolitePickaxe(e.getItemStack()) && e.getItemStack().getItem() instanceof net.minecraft.world.item.PickaxeItem pick) {
   var tag=pick.getTier().getIncorrectBlocksForDrops();
   String tier=tag.equals(net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL)?"Netherite":tag.equals(net.minecraft.tags.BlockTags.INCORRECT_FOR_DIAMOND_TOOL)?"Diamond":"Iron";
   e.getToolTip().add(Component.literal("Harvest Tier: "+tier).withStyle(ChatFormatting.GRAY));
   e.getToolTip().add(Component.translatable("tooltip.temple_of_the_axolotl.wraths_special_mining").withStyle(ChatFormatting.LIGHT_PURPLE));
  }
 }
}
