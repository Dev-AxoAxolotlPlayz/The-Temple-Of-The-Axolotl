package com.devaxo.templeoftheaxolotl.network;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.repository.CelestialRepositoryMenu;
import com.devaxo.templeoftheaxolotl.reef.ReefDashboardMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Shared JEI crafting-fill packet: server verifies recipe, menu, access and ingredient stock. */
public record RepositoryRecipeFillPayload(ResourceLocation recipeId, boolean maxTransfer) implements CustomPacketPayload {
    public RepositoryRecipeFillPayload(ResourceLocation recipeId){this(recipeId,false);}
    public static final Type<RepositoryRecipeFillPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, "repository_recipe_fill"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RepositoryRecipeFillPayload> STREAM_CODEC =
        StreamCodec.of((buf, packet) -> {buf.writeResourceLocation(packet.recipeId());buf.writeBoolean(packet.maxTransfer());},
                       buf -> new RepositoryRecipeFillPayload(buf.readResourceLocation(),buf.readBoolean()));
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (packet, context) ->
            context.enqueueWork(() -> {
                if (!(context.player() instanceof ServerPlayer player)) return;
                if (player.containerMenu instanceof CelestialRepositoryMenu repository) {
                    if (!repository.fillFromBulk(player, packet.recipeId(),packet.maxTransfer())) {
                        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                            "Repository: cannot fill recipe (check ingredients and empty crafting grid)."), true);
                    }
                } else if (player.containerMenu instanceof ReefDashboardMenu dashboard) {
                    if (!dashboard.fillFromNetwork(player, packet.recipeId())) {
                        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                            "Reef.IO: cannot fill recipe (check stock, connected Conduits and empty grid)."), true);
                    }
                }
            }));
    }
}
