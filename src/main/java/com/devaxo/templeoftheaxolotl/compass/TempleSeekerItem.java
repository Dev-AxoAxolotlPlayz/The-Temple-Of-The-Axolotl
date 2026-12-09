package com.devaxo.templeoftheaxolotl.compass;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class TempleSeekerItem extends CompassItem {
    public TempleSeekerItem(Properties properties) { super(properties); }

    public static boolean upgraded(ItemStack stack) { return stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getBoolean("tota_biome_search"); }
    public static boolean upgradeRecipe(ItemStack left,ItemStack right) { return left.getItem() instanceof TempleSeekerItem && left.getCount()==1 && !upgraded(left) && right.is(net.minecraft.tags.ItemTags.SAPLINGS); }
    public static ItemStack upgrade(ItemStack left) { var out=left.copy();var tag=out.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag();tag.putBoolean("tota_biome_search",true);out.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.of(tag));return out; }
    @Override public Component getName(ItemStack stack) { return upgraded(stack)?super.getName(stack).copy().withStyle(style->style.withColor(0x28C5A2)):super.getName(stack); }
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                TempleSeekerEvents.showDistance(serverPlayer);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            AxoliteCompassNavigation.open(serverPlayer,hand==InteractionHand.OFF_HAND?AxoliteCompassNavigation.OFFHAND:serverPlayer.getInventory().selected);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
