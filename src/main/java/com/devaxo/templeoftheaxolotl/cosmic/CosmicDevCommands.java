package com.devaxo.templeoftheaxolotl.cosmic;

import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import java.util.Set;

/** Creative-world development aids for the first Realm of the Cosmic end-to-end test. */
public final class CosmicDevCommands {
    private CosmicDevCommands() {}
    public static void register(RegisterCommandsEvent event) {
        com.devaxo.templeoftheaxolotl.guide.DevCommands.register(event,Commands.literal("cosmic")
            .requires(source -> source.hasPermission(2))
            .then(Commands.literal("where")
                .executes(ctx -> {
                    var source=ctx.getSource();
                    ServerLevel realm=source.getServer().getLevel(CosmicRealmEvents.REALM);
                    if(realm==null){source.sendFailure(Component.literal("Realm of the Cosmic is not registered."));return 0;}
                    BlockPos p=CosmicRealmEvents.palaceCenter(realm);
                    source.sendSuccess(() -> Component.literal("Realm palace seed position: " +p.toShortString()),false);
                    return 1;
                }))
            .then(Commands.literal("enter")
                .executes(ctx -> {
                    var source=ctx.getSource();
                    var player=source.getPlayerOrException();
                    ServerLevel realm=source.getServer().getLevel(CosmicRealmEvents.REALM);
                    if(realm==null){source.sendFailure(Component.literal("Realm of the Cosmic is not registered."));return 0;}
                    if(com.devaxo.templeoftheaxolotl.guide.DeveloperDimensionReset.cosmicPending(source.getServer())){source.sendFailure(Component.literal("Cosmic reset pending; restart the world."));return 0;}
                    CosmicRealmEvents.makeSafeArrival(realm);
                    player.teleportTo(realm,0.5,36.0,0.5,Set.of(),player.getYRot(),player.getXRot());
                    source.sendSuccess(() -> Component.literal("Arrived in the Realm of the Cosmic."),false);
                    return 1;
                }))
            .then(Commands.literal("reset")
                .executes(ctx -> CosmicDimensionReset.request(ctx.getSource()))
                .then(Commands.literal("confirm")
                    .executes(ctx -> CosmicDimensionReset.request(ctx.getSource()))))
            .then(Commands.literal("palace")
                .executes(ctx -> {
                    var source=ctx.getSource();
                    var player=source.getPlayerOrException();
                    ServerLevel realm=source.getServer().getLevel(CosmicRealmEvents.REALM);
                    if(realm==null){source.sendFailure(Component.literal("Realm of the Cosmic is not registered."));return 0;}
                    if(com.devaxo.templeoftheaxolotl.guide.DeveloperDimensionReset.cosmicPending(source.getServer())){source.sendFailure(Component.literal("Cosmic reset pending; restart the world."));return 0;}
                    BlockPos p=CosmicRealmEvents.palaceCenter(realm);
                    // Avoid potentially embedded floors/ceilings; intended for Creative test mode.
                    player.teleportTo(realm,p.getX()+.5,p.getY()+50,p.getZ()+.5,Set.of(),player.getYRot(),player.getXRot());
                    source.sendSuccess(() -> Component.literal("Palace inspection above "+p.toShortString()+" (Creative flight recommended)."),false);
                    return 1;
                })));
    }
}
