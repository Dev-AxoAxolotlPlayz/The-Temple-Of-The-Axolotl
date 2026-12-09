package com.devaxo.templeoftheaxolotl.compat;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.common.crafting.*;
import net.neoforged.neoforge.registries.*;
import com.devaxo.templeoftheaxolotl.cosmic.CosmicOxygenUpgrade;
import java.util.stream.Stream;
public record U8ArmorIngredient(Item item) implements ICustomIngredient {
 public static final MapCodec<U8ArmorIngredient> CODEC=RecordCodecBuilder.mapCodec(i->i.group(BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(U8ArmorIngredient::item)).apply(i,U8ArmorIngredient::new));
 public static final DeferredRegister<IngredientType<?>> TYPES=DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES,"temple_of_the_axolotl");
 public static final DeferredHolder<IngredientType<?>,IngredientType<U8ArmorIngredient>> TYPE=TYPES.register("u8_armor",()->new IngredientType<>(CODEC,ByteBufCodecs.fromCodecWithRegistries(CODEC.codec())));
 @Override public boolean test(ItemStack stack){return stack.is(item)&&CosmicOxygenUpgrade.tier(stack)==8;}
 @Override public boolean isSimple(){return false;}
 @Override public Stream<ItemStack> getItems(){ItemStack sample=new ItemStack(item);for(int i=0;i<8;i++)sample=CosmicOxygenUpgrade.upgrade(sample);return Stream.of(sample);}
 @Override public IngredientType<?> getType(){return TYPE.get();}
}
