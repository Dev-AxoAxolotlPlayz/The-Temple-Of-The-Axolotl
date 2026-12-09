package com.devaxo.templeoftheaxolotl.event;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.compass.TempleHudModules;
import com.devaxo.templeoftheaxolotl.item.AxolitePlating;
import com.devaxo.templeoftheaxolotl.promise.PromiseInputState;
import com.devaxo.templeoftheaxolotl.promise.PromiseState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Smooth Promise swim sprint. Space draws directly from the module's O2 tank,
 * even while the player still has vanilla air or Conduit Power.
 * Ordinary breathing draws from the tank only AFTER vanilla air is gone.
 */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID)
public final class PromiseOxygenSwimBoost {
    public static final ResourceLocation SPEED_ID = ResourceLocation.fromNamespaceAndPath(
            TempleOfTheAxolotl.MODID, "promise_oxygen_swim_boost");

    // Normal repository breathing costs one O2 unit per underwater tick.
    // The boost pays two units on alternating ticks and three on the others:
    // exactly 2.5 O2/tick over a complete two-tick cycle.
    private PromiseOxygenSwimBoost() {}

    /** The speed modifier is the authoritative indicator for this server tick. */
    public static boolean isBoosting(ServerPlayer player) {
        return isVisuallyBoosting(player);
    }

    /** Read the synced vanilla attribute to animate remote players correctly. */
    public static boolean isVisuallyBoosting(LivingEntity player) {
        AttributeInstance swimming = player.getAttribute(NeoForgeMod.SWIM_SPEED);
        return swimming != null && swimming.hasModifier(SPEED_ID);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        AttributeInstance swimming = player.getAttribute(NeoForgeMod.SWIM_SPEED);
        boolean eligible = player.isAlive() && !player.isSpectator()
                && !player.isPassenger() && !player.getAbilities().flying && !player.isFallFlying()
                && player.isUnderWater() && player.isSwimming()
                && PromiseState.installed(player)
                && PromiseState.settings(player).getBoolean("mobility")
                && PromiseInputState.up(player);

        boolean boost = false;
        if (eligible) {
            var tank = TempleHudModules.getSlot(player, 3);
            int oxygen = AxolitePlating.oxygen(tank);
            if (oxygen > 0) {
                int cost = (player.tickCount & 1) == 0 ? 2 : 3;
                int spent=0;
                for(int i=0;i<cost;i++)
                    if(!com.devaxo.templeoftheaxolotl.cosmic.CosmicOxygenUpgrade.conserve(player,player.getRandom()))spent++;
                AxolitePlating.oxygen(tank, Math.max(0, oxygen - spent));
                TempleHudModules.storeSlot(player, 3, tank);
                boost = true;
            }
        }

        if (swimming == null) return;
        var eldritchId=ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID,"promise_eldritch_swim");
        boolean eldritch=player.isAlive()&&!player.isSpectator()&&player.isSwimming()&&PromiseState.installed(player)&&PromiseState.settings(player).getBoolean("mobility")&&com.devaxo.templeoftheaxolotl.promise.PromiseUpgrade.overdrive(player)==4;
        if(eldritch&&!swimming.hasModifier(eldritchId))swimming.addTransientModifier(new AttributeModifier(eldritchId,1.0D,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        else if(!eldritch&&swimming.hasModifier(eldritchId))swimming.removeModifier(eldritchId);
        boolean hasBoost = swimming.hasModifier(SPEED_ID);
        if (boost && !hasBoost) {
            swimming.addTransientModifier(new AttributeModifier(
                    SPEED_ID, 1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        } else if (!boost && hasBoost) {
            swimming.removeModifier(SPEED_ID);
        }
    }
}
