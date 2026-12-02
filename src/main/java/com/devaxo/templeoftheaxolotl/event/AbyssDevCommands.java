package com.devaxo.templeoftheaxolotl.event;
import com.devaxo.templeoftheaxolotl.network.AbyssDevFogPayload;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.*;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class AbyssDevCommands {
    private static final Set<UUID> PRESSURE = new HashSet<>(), FOG = new HashSet<>();
    public static boolean abyss(Level level) { return level.dimension().location().toString().equals("temple_of_the_axolotl:ethereal_abyss"); }
    public static boolean pressureDisabled(ServerPlayer p) { return PRESSURE.contains(p.getUUID()) && abyss(p.level()); }
    @SubscribeEvent public static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("tota").then(Commands.literal("dev").requires(s->s.hasPermission(2)).then(Commands.literal("abyss").requires(s->s.hasPermission(2))
            .then(Commands.literal("pressure").then(Commands.literal("disable").executes(c->set(c.getSource(),true,true))).then(Commands.literal("enable").executes(c->set(c.getSource(),true,false))))
            .then(Commands.literal("fog").then(Commands.literal("disable").executes(c->set(c.getSource(),false,true))).then(Commands.literal("enable").executes(c->set(c.getSource(),false,false))))
            .then(Commands.literal("status").executes(c->status(c.getSource()))))));
    }
    private static int set(CommandSourceStack s, boolean pressure, boolean disabled) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p=s.getPlayerOrException(); Set<UUID> set=pressure?PRESSURE:FOG;
        if(disabled) set.add(p.getUUID()); else set.remove(p.getUUID());
        if(!pressure) PacketDistributor.sendToPlayer(p,new AbyssDevFogPayload(disabled));
        return status(s);
    }
    private static int status(CommandSourceStack s) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        UUID id=s.getPlayerOrException().getUUID();
        s.sendSuccess(()->Component.literal("Abyss dev: pressure damage "+(PRESSURE.contains(id)?"disabled":"enabled")+", fog "+(FOG.contains(id)?"disabled":"enabled")),false); return 1;
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e) { PRESSURE.remove(e.getEntity().getUUID()); FOG.remove(e.getEntity().getUUID()); }
}
