package com.devaxo.templeoftheaxolotl.loot;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.*;
public final class KelpWrapLootModifier extends LootModifier {
 public static final MapCodec<KelpWrapLootModifier> CODEC=RecordCodecBuilder.mapCodec(i->LootModifier.codecStart(i).apply(i,KelpWrapLootModifier::new));
 public KelpWrapLootModifier(LootItemCondition[] conditions){super(conditions);}
 @Override public MapCodec<? extends IGlobalLootModifier> codec(){return CODEC;}
 @Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot,LootContext c){if(c.getRandom().nextFloat()>=.05f)return loot;var h=c.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(ResourceKey.create(Registries.ENCHANTMENT,ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","kelp_wrap"))).orElse(null);if(h==null)return loot;var book=new ItemStack(Items.ENCHANTED_BOOK);var m=new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);// Level-30 base, book enchantability 1, vanilla-style random variation.
 int modified=Math.round(31*(1+(c.getRandom().nextFloat()+c.getRandom().nextFloat()-1)*.15f));int level=0;for(int candidate=h.value().getMaxLevel();candidate>=1;candidate--)if(modified>=h.value().getMinCost(candidate)&&modified<=h.value().getMaxCost(candidate)){level=candidate;break;}if(level==0)return loot;m.set(h,level);book.set(DataComponents.STORED_ENCHANTMENTS,m.toImmutable());loot.add(book);return loot;}
}
