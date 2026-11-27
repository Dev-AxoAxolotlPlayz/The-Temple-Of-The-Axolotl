package com.devaxo.templeoftheaxolotl.entity;

import com.devaxo.templeoftheaxolotl.abyss.AbyssTrialEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import java.util.Comparator;

/** Shared Axoleviathan/Megolotl prey selection policy. */
final class OceanPredatorTargeting {
    private OceanPredatorTargeting() {}
    static Entity acquire(PathfinderMob mob, Entity prey) {
        if (!(mob.level() instanceof ServerLevel server)) return null;
        if (EldritchSwimGoal.active(mob)) return EldritchSwimGoal.nearest(server, mob);
        if (mob.level().dimension() != AbyssTrialEvents.ABYSS) return null;
        var subs = server.getEntitiesOfClass(Shorkolotl100Entity.class, mob.getBoundingBox().inflate(20),
                sub -> sub.isAlive() && !sub.getPassengers().isEmpty());
        if (!subs.isEmpty()) return subs.stream().min(Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);
        if (prey instanceof Shorkolotl100Entity && prey.isAlive() && mob.distanceToSqr(prey) < 128 * 128) return prey;
        return server.getEntitiesOfClass(Player.class, mob.getBoundingBox().inflate(80),
                player -> player.isAlive() && !player.isCreative() && !player.isSpectator()
                        && (player.isInWater() || player.getVehicle() instanceof Boat))
                .stream().min(Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);
    }
}
