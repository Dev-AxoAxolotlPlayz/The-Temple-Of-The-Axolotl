package com.devaxo.templeoftheaxolotl.cosmic;

import com.devaxo.templeoftheaxolotl.item.AxoliteArmorItem;
import com.devaxo.templeoftheaxolotl.item.AxolitePlating;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.promise.PromiseUpgrade;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.util.RandomSource;

/** Eight O2-conservation tiers. 2 percentage points per tier and piece; four pieces cap at 64%. */
public final class CosmicOxygenUpgrade {
    private CosmicOxygenUpgrade() {}
    private static final String NBT = "tota_cosmic_oxygen_tier";
    public static int tier(ItemStack stack) {
        return Math.max(0, Math.min(8, stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(NBT)));
    }
    /** 1=Axolite armor, 2=Celestial Axolotl, 3=Axolite-plated Celestial. */
    public static int family(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        if (stack.getItem() instanceof AxoliteArmorItem) return 1;
        if (AxolitePlating.armor(stack)) return AxolitePlating.plated(stack) ? 3 : 2;
        return 0;
    }
    private static Item reagent(int family) {
        return switch (family) {
            case 1 -> ModItems.AXOLITE_INGOT.get();
            case 2 -> ModItems.SHARD_OF_DIVINITY.get();
            case 3 -> ModItems.ORB_OF_ENVY.get();
            default -> net.minecraft.world.item.Items.AIR;
        };
    }
    public static boolean recipe(ItemStack armor, ItemStack catalyst) {
        return armor.getCount() == 1 && family(armor) != 0 && tier(armor) < 8
                && catalyst.is(reagent(family(armor)));
    }
    public static int cost(ItemStack armor, ItemStack catalyst) {
        return recipe(armor, catalyst) ? PromiseUpgrade.COST[tier(armor)] : 0;
    }
    /** Copy all components: durability, enchantments, names, trims, and all custom tags survive. */
    public static ItemStack upgrade(ItemStack original) {
        ItemStack copy = original.copyWithCount(1);
        var tag = copy.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putInt(NBT, Math.min(8, tier(original) + 1));
        copy.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return copy;
    }
    /** Single roll per 1-unit tank drain. All four armor slots contribute additively. */
    public static boolean conserve(Player player, RandomSource random) {
        int points = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack armor = player.getItemBySlot(slot);
            if (family(armor) != 0) points += tier(armor) * 2;
        }
        return points > 0 && random.nextInt(100) < Math.min(64, points);
    }
}
