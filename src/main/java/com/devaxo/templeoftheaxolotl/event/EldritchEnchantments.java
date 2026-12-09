package com.devaxo.templeoftheaxolotl.event;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import com.devaxo.templeoftheaxolotl.item.CelestialOverdrive;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class EldritchEnchantments {
 @SubscribeEvent public static void gameplay(GetEnchantmentLevelEvent e){if(CelestialOverdrive.level(e.getStack())!=4)return;var raw=e.getStack().getOrDefault(DataComponents.ENCHANTMENTS,ItemEnchantments.EMPTY);for(var entry:raw.entrySet())if(entry.getIntValue()>0&&e.isTargetting(entry.getKey()))e.getEnchantments().set(entry.getKey(),Math.max(e.getEnchantments().getLevel(entry.getKey()),entry.getIntValue()+1));}
 @SubscribeEvent public static void tooltip(ItemTooltipEvent e){if(CelestialOverdrive.level(e.getItemStack())!=4)return;var raw=e.getItemStack().getOrDefault(DataComponents.ENCHANTMENTS,ItemEnchantments.EMPTY);for(var entry:raw.entrySet()){var name=Enchantment.getFullname(entry.getKey(),entry.getIntValue()).getString();for(int i=1;i<e.getToolTip().size();i++){var line=e.getToolTip().get(i);if(line.getString().equals(name)){e.getToolTip().set(i,line.copy().append(Component.literal(" (+1)").withStyle(s->s.withColor(CelestialOverdrive.color(4)))));break;}}}}
}
