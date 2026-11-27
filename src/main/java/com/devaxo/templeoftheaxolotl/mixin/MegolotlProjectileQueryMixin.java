package com.devaxo.templeoftheaxolotl.mixin;

import com.devaxo.templeoftheaxolotl.entity.MegolotlEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.function.Predicate;

@Mixin(ProjectileUtil.class)
public abstract class MegolotlProjectileQueryMixin {
    // Expand only candidate discovery, never the actual collision volume.
    @Inject(method = "getEntityHitResult(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;F)Lnet/minecraft/world/phys/EntityHitResult;", at = @At("RETURN"), cancellable = true, require = 0)
    private static void tota$largeProjectileTargets(Level level, Entity projectile, Vec3 start, Vec3 end,
            AABB search, Predicate<Entity> predicate, float margin, CallbackInfoReturnable<EntityHitResult> cir) {
        if (!(projectile instanceof Projectile)) return;
        EntityHitResult best = cir.getReturnValue();
        double nearest = best == null ? start.distanceToSqr(end) + 1e-7 : start.distanceToSqr(best.getLocation());
        for (MegolotlEntity mob : level.getEntitiesOfClass(MegolotlEntity.class, search.inflate(11, 12, 11),
                candidate -> predicate.test(candidate))) {
            AABB actual = mob.getBoundingBox().inflate(margin);
            var intersection = actual.clip(start, end);
            if (!actual.contains(start) && intersection.isEmpty()) continue;
            Vec3 hit = actual.contains(start) ? start : intersection.get();
            double distance = start.distanceToSqr(hit);
            if (distance < nearest) {
                nearest = distance;
                best = new EntityHitResult(mob, hit);
            }
        }
        if (best != cir.getReturnValue()) cir.setReturnValue(best);
    }
}
