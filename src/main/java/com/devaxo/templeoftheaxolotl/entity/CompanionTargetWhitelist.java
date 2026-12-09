package com.devaxo.templeoftheaxolotl.entity;

import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

/** One authoritative target whitelist for Noodles, Above All, and redeemed Wrath. */
public final class CompanionTargetWhitelist {
    private CompanionTargetWhitelist() { }

    /** Protected and trident-only entities are NEVER companion attack targets. */
    public static boolean protectedTarget(LivingEntity candidate) {
        // The boss and its tentacles can only be damaged through their trident rules.
        // Do not chase them, especially during Crimson Awakening.
        return candidate instanceof AxoCthuluEntity || candidate instanceof AttackTentacleEntity;
    }

    public static boolean valid(TamableAnimal companion, LivingEntity candidate) {
        if (candidate == null || !candidate.isAlive() || candidate == companion
                || candidate == companion.getOwner() || protectedTarget(candidate)) return false;
        if (com.devaxo.templeoftheaxolotl.underworld.UnderworldSpectres.ghost(candidate)) return companion instanceof AbyssalAxolotlEntity noodle && noodle.isSpectral() && candidate.getPersistentData().getBoolean(com.devaxo.templeoftheaxolotl.underworld.UnderworldSpectres.GHOST) && candidate.getPersistentData().getInt(com.devaxo.templeoftheaxolotl.underworld.UnderworldSpectres.REGION)>0;
        if (candidate instanceof TamableAnimal pet && pet.isTame()) return false;
        if (candidate instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
        return !companion.isAlliedTo(candidate) && companion.canAttack(candidate);
    }

    /** Nearby automatic hostility; angry neutral mobs must be angry at this owner. */
    public static boolean auto(TamableAnimal companion, LivingEntity candidate, LivingEntity owner) {
        if (owner == null || !valid(companion, candidate)) return false;
        if (com.devaxo.templeoftheaxolotl.underworld.UnderworldSpectres.ghost(candidate)) return true;
        if (candidate instanceof NeutralMob neutral) return neutral.isAngryAt(owner);
        return candidate instanceof Enemy
                || candidate instanceof AxoleviathanEntity
                || candidate.getType().is(EntityTypeTags.AXOLOTL_ALWAYS_HOSTILES)
                || candidate.getType().is(EntityTypeTags.AXOLOTL_HUNT_TARGETS)
                // Eldritch Waves are registered by boss ownership, rather than vanilla monster tags.
                || candidate.getPersistentData().hasUUID("EldritchOwner");
    }

    /** Above All/Wrath use the same eligibility list with a 16-block guard radius. */
    public static boolean royalAuto(TamableAnimal companion, LivingEntity candidate) {
        if (!companion.isTame() || companion.isOrderedToSit() || companion.isVehicle()) return false;
        LivingEntity owner = companion.getOwner();
        return owner != null && owner.isAlive()
                && companion.distanceToSqr(candidate) <= 256.0D
                && candidate.distanceToSqr(owner) <= 256.0D
                && auto(companion, candidate, owner);
    }
}
