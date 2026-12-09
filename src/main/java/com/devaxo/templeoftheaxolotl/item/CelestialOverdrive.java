package com.devaxo.templeoftheaxolotl.item;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.event.StarryOowooShield;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

/** Four permanent, item-persistent ascensions. Separate from Promise's Kraken Limb upgrades. */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID)
public final class CelestialOverdrive {
    private CelestialOverdrive() {}
    private static final String KEY = "tota_celestial_overdrive";
    public static final int MAX = 4;
    public static final int ABYSSAL_XP = 10_000;
    public static final int ELDRITCH_XP = 20_000;

    public static int level(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        return Math.max(0, Math.min(MAX, stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getInt(KEY)));
    }

    public static boolean eligible(ItemStack stack) {
        return stack.is(ModItems.COSMIC_TRIDENT.get())
                || stack.is(ModItems.AXOLITE_TRIDENT.get())
                || stack.is(ModItems.RING_OF_THE_ONE.get())
                || stack.is(ModItems.AXOLUTHUS_PROMISE.get())
                || (AxolitePlating.armor(stack) && AxolitePlating.plated(stack));
    }

    public static boolean ingredient(ItemStack stack) {
        return stack.is(ModItems.HEART_OF_THE_ABYSS.get()) || stack.is(ModItems.EYE_OF_THE_ABYSS.get());
    }

    /** Exact cost, or zero for an invalid or finished operation. */
    public static int upgradeCost(ItemStack left, ItemStack right) {
        if (!eligible(left) || level(left) >= MAX) return 0;
        int stage = level(left);
        if (stage < 3 && right.is(ModItems.HEART_OF_THE_ABYSS.get())) return ABYSSAL_XP;
        if (stage == 3 && right.is(ModItems.EYE_OF_THE_ABYSS.get())) return ELDRITCH_XP;
        return 0;
    }

    public static ItemStack upgrade(ItemStack stack) {
        ItemStack upgraded = stack.copyWithCount(1);
        if (!eligible(stack) || level(stack) >= MAX) return ItemStack.EMPTY;
        CompoundTag tag = upgraded.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putInt(KEY, level(stack) + 1);
        upgraded.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        // All other components (enchantments, name, damage, existing upgrade flags, shield charge) survive.
        return upgraded;
    }

    /** Thrown velocity (blocks per tick) for Axolite-family player tridents.
     *  Stage 0 is the original 2.5f launch speed. Riptide's player propulsion
     *  is intentionally independent of this projectile-only bonus.
     */
    public static float tridentFlightSpeed(ItemStack stack) {
        return 2.5F + (stack.is(ModItems.COSMIC_TRIDENT.get())
                || stack.is(ModItems.AXOLITE_TRIDENT.get()) ? level(stack) * 0.5F : 0F);
    }

    public static String name(int stage) {
        return switch (stage) {
            case 1 -> "Abyssal I";
            case 2 -> "Abyssal II";
            case 3 -> "Abyssal III";
            case 4 -> "Eldritch";
            default -> "Unascended";
        };
    }

    public static int color(int stage) {
        return switch (stage) {
            case 1 -> 0x4DDFEE;
            case 2 -> 0x46D5BD;
            case 3 -> 0x9895FF;
            case 4 -> 0xD18BFF;
            default -> 0xAAAAAA;
        };
    }

    /** Same raw-point-from-zero calculation already used by Promise's upgrade system. */
    public static int experiencePoints(Player p) {
        int l = p.experienceLevel;
        long base = l <= 16 ? (long) l*l + 6L*l
                : l <= 31 ? (5L*l*l - 81L*l + 720L)/2L
                : (9L*l*l - 325L*l + 4440L)/2L;
        return (int)Math.min(Integer.MAX_VALUE, base + Math.round(p.experienceProgress * p.getXpNeededForNextLevel()));
    }

    private static AttributeModifier bonus(String key, double value) {
        return new AttributeModifier(ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID,
                "overdrive_" + key), value, AttributeModifier.Operation.ADD_VALUE);
    }

    @SubscribeEvent
    public static void attributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if(AxoliteCondition.broken(stack))return;
        int stage = level(stack);
        if(stack.is(ModItems.RING_OF_THE_ONE.get())){int u=com.devaxo.templeoftheaxolotl.promise.PromiseUpgrade.level(stack);if(u>0){event.addModifier(Attributes.ENTITY_INTERACTION_RANGE,bonus("ring_upgrade_entity",u),EquipmentSlotGroup.MAINHAND);event.addModifier(Attributes.BLOCK_INTERACTION_RANGE,bonus("ring_upgrade_block",u),EquipmentSlotGroup.MAINHAND);}}
        if (stage == 0 || !eligible(stack)) return;
        if (stack.is(ModItems.COSMIC_TRIDENT.get()) || stack.is(ModItems.AXOLITE_TRIDENT.get())) {
            event.addModifier(Attributes.ATTACK_SPEED, bonus("trident_speed", stage * 0.5), EquipmentSlotGroup.MAINHAND);
        } else if (stack.is(ModItems.RING_OF_THE_ONE.get())) {
            event.addModifier(Attributes.ENTITY_INTERACTION_RANGE, bonus("ring_range", stage * 2.0), EquipmentSlotGroup.MAINHAND);
            event.addModifier(Attributes.ATTACK_DAMAGE, bonus("ring_damage", stage), EquipmentSlotGroup.MAINHAND);
        } else if (AxolitePlating.armor(stack) && AxolitePlating.plated(stack)) {
            // Distinct IDs per piece: mixed stages stack correctly across all four slots.
            String piece = stack.is(ModItems.AXOLOTL_ABSOLUTE.get()) ? "helmet"
                    : stack.is(ModItems.AXOLOTL_CHESTPLATE.get()) ? "chestplate"
                    : stack.is(ModItems.AXOLOTL_LEGGINGS.get()) ? "leggings" : "boots";
            EquipmentSlotGroup slot = switch (piece) {
                case "helmet" -> EquipmentSlotGroup.HEAD;
                case "chestplate" -> EquipmentSlotGroup.CHEST;
                case "leggings" -> EquipmentSlotGroup.LEGS;
                default -> EquipmentSlotGroup.FEET;
            };
            event.addModifier(Attributes.MAX_HEALTH, bonus("health_" + piece, stage * 5.0), slot);
        }
        // Promise's combat, reach, excavation and locomotion are module-driven, not hand-held.
        // They are applied by its existing PromiseActions/PromiseLocomotion systems instead.
    }
}
