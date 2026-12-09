package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import java.util.UUID;

/** Slot-13 wireless module server entry point. Commands are a temporary, secure UI bridge. */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID)
public final class ReefWirelessCommands {
    private ReefWirelessCommands() {}
    private static UUID firstOnline(ServerPlayer player) {
        for (var f : ReefFrequencyRegistry.get(player.serverLevel()).forOwner(player.getUUID()))
            if (ReefWirelessAccess.verified(player, f.noodleId()) != null) return f.noodleId();
        return null;
    }
    /** Server-authoritative radial-wheel entry point; no client-supplied frequency. */
    public static void openFirst(ServerPlayer player) {
        UUID frequency = firstOnline(player);
        if (frequency == null) {
            player.sendSystemMessage(Component.literal("Reef.IO: No powered, loaded frequency available. Check module slot 13 and Homing for other dimensions."));
            return;
        }
        com.devaxo.templeoftheaxolotl.quest.QuestProgress.signal(player,146);
        player.openMenu(new SimpleMenuProvider(
                (id, inv, who) -> new ReefDashboardMenu(id,inv,net.minecraft.core.BlockPos.ZERO,true),
                Component.literal("Reef.IO — Wireless Storage")),buf->buf.writeBlockPos(net.minecraft.core.BlockPos.ZERO));
    }
    @SubscribeEvent public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("tota").then(Commands.literal("reef")
                .then(Commands.literal("open").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    UUID frequency = firstOnline(player);
                    if (frequency == null) { player.sendSystemMessage(Component.literal("Equip OowoO Wireless Networking in module slot 13. A powered, loaded owned frequency is required (Homing for other dimensions).")); return 0; }
                    com.devaxo.templeoftheaxolotl.quest.QuestProgress.signal(player,146);
        player.openMenu(new SimpleMenuProvider((id, inv, who) -> new ReefDashboardMenu(id,inv,net.minecraft.core.BlockPos.ZERO,true), Component.literal("Reef.IO — Wireless Storage")),buf->buf.writeBlockPos(net.minecraft.core.BlockPos.ZERO));
                    return 1;
                }))
                .then(Commands.literal("deposit").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    UUID frequency = firstOnline(player);
                    ItemStack hand = player.getMainHandItem();
                    if (frequency == null || hand.isEmpty()) return 0;
                    int moved = ReefWirelessAccess.deposit(player, frequency, hand);
                    if (moved > 0) { hand.shrink(moved); player.sendSystemMessage(Component.literal("Reef.IO: Deposited " + moved + " items.")); }
                    return moved;
                }))
                .then(Commands.literal("list").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    for (var f : ReefFrequencyRegistry.get(player.serverLevel()).forOwner(player.getUUID()))
                        player.sendSystemMessage(Component.literal(f.displayName() + ": " + (ReefWirelessAccess.verified(player, f.noodleId()) != null ? "online" : "offline")));
                    return 1;
                }))));
    }
}
