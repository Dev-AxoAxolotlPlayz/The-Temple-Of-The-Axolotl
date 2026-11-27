package com.devaxo.templeoftheaxolotl.event;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.entity.AbyssalAnglerEntity;
import com.devaxo.templeoftheaxolotl.entity.AbyssalJellyfishEntity;
import com.devaxo.templeoftheaxolotl.entity.GhostfishEntity;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/** Reef.IO wildlife drops, independent of vanilla loot-table rerolls. */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID)
public final class ReefAquaticDropsEvents {
    private static final float[] LUCKY_REROLLS = {0.50F, 0.25F, 0.10F};
    private static final ResourceKey<Enchantment> LUCKY_STARS = ResourceKey.create(
            Registries.ENCHANTMENT,
            ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "lucky_stars"));

    private static int lootingLevel(LivingEntity victim, net.minecraft.world.damagesource.DamageSource source) {
        if (!(source.getEntity() instanceof LivingEntity killer)) return 0;
        ItemStack weapon = killer.getMainHandItem();
        var holder = victim.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolder(Enchantments.LOOTING).orElse(null);
        return holder == null ? 0 : weapon.getEnchantmentLevel(holder);
    }

    private static boolean luckyStars(LivingEntity victim, net.minecraft.world.damagesource.DamageSource source) {
        if (!(source.getEntity() instanceof ServerPlayer player)) return false;
        ItemStack weapon = player.getMainHandItem();
        if (!weapon.is(ModItems.RING_OF_THE_ONE.get())) return false;
        Holder<Enchantment> holder = victim.level().registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT).getHolder(LUCKY_STARS).orElse(null);
        return holder != null && weapon.getEnchantmentLevel(holder) > 0;
    }

    private static boolean rareSuccess(ServerLevel level, boolean lucky) {
        // One original 10% roll. Lucky Stars provides up to three independently
        // gated additional 10% chances, never additional item quantities.
        if (level.random.nextFloat() < 0.10F) return true;
        if (lucky) {
            for (float activation : LUCKY_REROLLS) {
                if (level.random.nextFloat() < activation
                        && level.random.nextFloat() < 0.10F) return true;
            }
        }
        return false;
    }

    private static void add(LivingDropsEvent event, LivingEntity victim, Item item, int count) {
        if (count <= 0) return;
        event.getDrops().add(new ItemEntity(victim.level(), victim.getX(), victim.getY(),
                victim.getZ(), new ItemStack(item, count)));
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel level)) return;
        int looting = lootingLevel(victim, event.getSource());
        boolean lucky = luckyStars(victim, event.getSource());

        if (victim instanceof AbyssalJellyfishEntity) {
            // 70% one, 25% two, 5% three before Looting. Looting only
            // moves probability toward the larger counts, never above three.
            float roll = level.random.nextFloat();
            float threeChance = Math.min(0.25F, 0.05F + 0.025F * looting);
            float twoChance = Math.min(0.55F, 0.25F + 0.05F * looting);
            int stingers = roll < threeChance ? 3 : roll < threeChance + twoChance ? 2 : 1;
            add(event, victim, ModItems.JELLYFISH_STINGER.get(), stingers);
            if (rareSuccess(level, lucky)) add(event, victim, ModItems.JELLY_MEMBRANE.get(), 1);
        } else if (victim instanceof GhostfishEntity) {
            // The existing LuckyStarsEvents handler handles extra complete
            // loot-table rolls; this baseline scale drop is always present.
            // Looting improves the chance of the second scale.
            int scales = 1 + (level.random.nextFloat() < Math.min(1.0F, 0.5F + 0.1F * looting) ? 1 : 0);
            if (lucky) {
                for (float activation : LUCKY_REROLLS) {
                    if (level.random.nextFloat() < activation) {
                        scales += 1 + (level.random.nextBoolean() ? 1 : 0);
                    }
                }
            }
            add(event, victim, ModItems.GHOSTFISH_SCALE.get(), scales);
        } else if (victim instanceof AbyssalAnglerEntity) {
            if (rareSuccess(level, lucky)) add(event, victim, ModItems.ANGLER_BULB.get(), 1);
        }
    }
}
