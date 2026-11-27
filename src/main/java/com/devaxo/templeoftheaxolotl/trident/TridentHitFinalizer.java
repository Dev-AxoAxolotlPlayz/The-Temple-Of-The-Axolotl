package com.devaxo.templeoftheaxolotl.trident;

import net.minecraft.world.entity.projectile.ThrownTrident;

/** Expose the one-time cargo/XP payout and throw reset to the real block-impact mixin. */
public interface TridentHitFinalizer {
    void tota$finishOnImpact(ThrownTrident trident);
}
