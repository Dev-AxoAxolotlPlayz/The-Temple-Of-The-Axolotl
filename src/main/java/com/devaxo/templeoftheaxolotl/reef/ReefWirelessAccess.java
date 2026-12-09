package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.compass.TempleHudModules;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.List;
import java.util.UUID;
import java.util.ArrayList;

/** Revalidates owner, seated power, actual loading and Homing on every wireless operation. */
public final class ReefWirelessAccess {
    private ReefWirelessAccess() {}
    public static OowooConduitBlockEntity verified(ServerPlayer player, UUID frequency) {
        if (player == null || com.devaxo.templeoftheaxolotl.grave.LimboRecovery.active(player) || frequency == null || !TempleHudModules.getSlot(player,13).is(ModItems.OOWOO_WIRELESS_NETWORKING.get())) return null;
        var registry = ReefFrequencyRegistry.get(player.serverLevel());
        if (!registry.canAccess(frequency, player.getUUID())) return null;
        var anchor = registry.anchor(frequency);
        if (anchor == null) return null;
        ServerLevel level = player.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, anchor.dimension()));
        if (level == null || !level.getChunkSource().hasChunk(anchor.pos().getX() >> 4, anchor.pos().getZ() >> 4)) return null;
        if (!(level.getBlockEntity(anchor.pos()) instanceof OowooConduitBlockEntity conduit)) return null;
        if (!conduit.isPowered() || !frequency.equals(conduit.activeFrequencyId()) || !player.getUUID().equals(conduit.activeOwnerId())) return null;
        if (level != player.serverLevel() && !conduit.activeNoodleHasHoming()) return null;
        return conduit;
    }
    public static int deposit(ServerPlayer player, UUID frequency, ItemStack stack) {
        var conduit = verified(player, frequency);
        if (conduit == null || stack.isEmpty()) return 0;
        return ReefFrequencyStorage.get(player.serverLevel()).insertValidated(frequency, stack);
    }
}
