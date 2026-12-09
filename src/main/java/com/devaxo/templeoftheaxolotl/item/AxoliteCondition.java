package com.devaxo.templeoftheaxolotl.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Broken-Elytra rule for Axolite gear: retain one point of durability; disable
 * tool/weapon modifiers and bonus powers while broken. Repairing re-enables
 * the original item-defined components without deleting names/enchantments.
 */
@EventBusSubscriber(modid = "temple_of_the_axolotl")
public final class AxoliteCondition {
    private static final String MARKER = "TotaAxoliteBrokenDisabled";
    private AxoliteCondition() {}
    public static boolean managed(ItemStack stack) {
        return stack.is(ModItems.AXOLITE_HELMET.get())
                || stack.is(ModItems.AXOLITE_CHESTPLATE.get())
                || stack.is(ModItems.AXOLITE_LEGGINGS.get())
                || stack.is(ModItems.AXOLITE_BOOTS.get())
                || stack.is(ModItems.AXOLITE_SWORD.get())
                || stack.is(ModItems.AXOLITE_AXE.get())
                || stack.is(ModItems.AXOLITE_SHOVEL.get())
                || stack.is(ModItems.AXOLITE_HOE.get())
                || ModItems.isAxolitePickaxe(stack)
                || stack.is(ModItems.AXOLITE_TRIDENT.get());
    }
    public static boolean broken(ItemStack stack) {
        return managed(stack) && stack.isDamageableItem()
                && stack.getDamageValue() >= stack.getMaxDamage() - 1;
    }
    private static void reconcile(ItemStack stack) {
        if (!managed(stack)) return;
        boolean broken = broken(stack);
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        boolean suppressed = tag.getBoolean(MARKER);
        if (broken == suppressed) return;
        // Original stock components are safe for currently registered Axolite
        // equipment. Other components (enchantments, names, lore) are untouched.
        ItemStack clean = new ItemStack(stack.getItem());
        if (broken) {
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
            stack.remove(DataComponents.TOOL);
        } else {
            var attributes = clean.get(DataComponents.ATTRIBUTE_MODIFIERS);
            if (attributes == null) stack.remove(DataComponents.ATTRIBUTE_MODIFIERS);
            else stack.set(DataComponents.ATTRIBUTE_MODIFIERS, attributes);
            var tool = clean.get(DataComponents.TOOL);
            if (tool == null) stack.remove(DataComponents.TOOL);
            else stack.set(DataComponents.TOOL, tool);
        }
        if (broken) tag.putBoolean(MARKER, true);
        else tag.remove(MARKER);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
    @SubscribeEvent public static void playerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if(player.tickCount%100==0&&player.level().dimension().equals(net.minecraft.world.level.Level.NETHER)&&!player.isCreative()&&!player.isSpectator()){
            var seen=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<ItemStack,Boolean>());
            for(var slot:net.minecraft.world.entity.EquipmentSlot.values()){var stack=player.getItemBySlot(slot);if(!seen.add(stack)||!managed(stack)||!stack.isDamageableItem()||broken(stack))continue;
                if(com.devaxo.templeoftheaxolotl.event.ProgressionEnchantments.level(player,stack,"gillfrost")>0&&player.getRandom().nextInt(5)==0)continue;
                stack.setDamageValue(Math.min(stack.getMaxDamage()-1,stack.getDamageValue()+1));
            }
        }
        if (player.tickCount % 5 != 0) return;
        var inv = player.getInventory();
        for (int i=0; i<inv.getContainerSize(); i++) reconcile(inv.getItem(i));
        // Equipment and both hands can be presented independently by other mods.
        for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) reconcile(player.getItemBySlot(slot));
    }
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST) public static void mining(PlayerEvent.BreakSpeed event) {
        if (broken(event.getEntity().getMainHandItem()))
            event.setNewSpeed(Math.min(1.0F, event.getNewSpeed()));
    }
}
