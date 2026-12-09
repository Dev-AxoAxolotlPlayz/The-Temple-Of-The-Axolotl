package com.devaxo.templeoftheaxolotl.event;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class TreasureEnchantmentTrades {
 @SubscribeEvent public static void trades(VillagerTradesEvent e){if(e.getType()!=VillagerProfession.LIBRARIAN)return;for(int tier=3;tier<=5;tier++)add(e,tier,"blessing_of_the_seas",24);add(e,5,"kelp_wrap",32);}
 private static void add(VillagerTradesEvent e,int tier,String name,int price){e.getTrades().get(tier).add((trader,random)->{var h=trader.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(ResourceKey.create(Registries.ENCHANTMENT,ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",name))).orElse(null);if(h==null)return null;int level=name.equals("kelp_wrap")?1+random.nextInt(h.value().getMaxLevel()):1;var book=new ItemStack(Items.ENCHANTED_BOOK);var enchantments=new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);enchantments.set(h,level);book.set(DataComponents.STORED_ENCHANTMENTS,enchantments.toImmutable());return new MerchantOffer(new ItemCost(Items.EMERALD,Math.min(64,price+(level-1)*6)),Optional.of(new ItemCost(Items.BOOK)),book,12,15,.2f);});}
}
