package com.devaxo.templeoftheaxolotl.entity;

import net.minecraft.world.entity.MobCategory;

/** Species rules for the new Abyss wildlife. All depths are local Y coordinates. */
public enum AbyssBestiarySpecies {
    BARREL_AMPHIPOD("barrel_amphipod", 20, 95, 8, 4, true, Disposition.PASSIVE, 5D, 0D, 0.21D, 0.75F, 0.5F, MobCategory.WATER_AMBIENT),
    BIGFIN_SQUID("bigfin_squid", -25, 90, 2, 1, false, Disposition.PASSIVE, 18D, 0D, 0.17D, 2.0F, 3.5F, MobCategory.WATER_AMBIENT),
    CETUS("cetus", 15, 160, 1, 1, false, Disposition.NEUTRAL, 110D, 12D, 0.18D, 3.5F, 2.5F, MobCategory.WATER_CREATURE),
    DEEP_SEA_LIZARDFISH("deep_sea_lizardfish", -45, 55, 5, 2, false, Disposition.HUNTER, 25D, 5D, 0.22D, 1.35F, 0.7F, MobCategory.WATER_AMBIENT),
    GIANT_BASKET_STAR("giant_basket_star", 30, 130, 6, 2, false, Disposition.PASSIVE, 10D, 0D, 0.06D, 1.8F, 0.65F, MobCategory.WATER_AMBIENT),
    GIANT_ISOPOD("giant_isopod", -40, 80, 7, 3, true, Disposition.NEUTRAL, 18D, 2D, 0.16D, 1.25F, 0.7F, MobCategory.WATER_AMBIENT),
    GIANT_OARFISH("giant_oarfish", 110, 185, 3, 1, false, Disposition.PASSIVE, 30D, 0D, 0.23D, 1.1F, 1.8F, MobCategory.WATER_CREATURE),
    GLOWING_SUCKER_OCTOPUS("glowing_sucker_octopus", 20, 100, 4, 2, false, Disposition.NEUTRAL, 20D, 4D, 0.22D, 1.6F, 1.5F, MobCategory.WATER_AMBIENT),
    JORMUNGANDR("jormungandr", 40, 180, 1, 1, false, Disposition.HUNTER, 150D, 15D, 0.22D, 3.3F, 2.5F, MobCategory.WATER_CREATURE),
    LEEDSICHTHYS("leedsichthys", 100, 195, 1, 1, false, Disposition.PASSIVE, 85D, 0D, 0.19D, 3.6F, 2.9F, MobCategory.WATER_CREATURE),
    LUSCA("lusca", -50, 110, 1, 1, false, Disposition.TERRITORIAL, 95D, 11D, 0.18D, 3.5F, 2.7F, MobCategory.WATER_CREATURE),
    PACIFIC_BLACKDRAGON("pacific_blackdragon", -10, 95, 5, 2, false, Disposition.HUNTER, 17D, 4D, 0.26D, 0.85F, 0.7F, MobCategory.WATER_AMBIENT),
    PACIFIC_VIPERFISH("pacific_viperfish", 20, 100, 5, 2, false, Disposition.HUNTER, 18D, 4D, 0.27D, 0.85F, 0.75F, MobCategory.WATER_AMBIENT),
    SAWTOOTH_EEL("sawtooth_eel", 30, 195, 7, 3, false, Disposition.TERRITORIAL, 15D, 3D, 0.2D, 0.7F, 0.55F, MobCategory.WATER_AMBIENT),
    SEVEN_ARM_OCTOPUS("seven_arm_octopus", 0, 95, 3, 2, false, Disposition.TERRITORIAL, 28D, 5D, 0.2D, 2.1F, 1.8F, MobCategory.WATER_AMBIENT),
    SUPERGIANT_AMPHIPOD("supergiant_amphipod", -50, 55, 4, 2, true, Disposition.NEUTRAL, 22D, 3D, 0.18D, 1.3F, 0.8F, MobCategory.WATER_AMBIENT),
    VAMPIRE_SQUID("vampire_squid", 20, 100, 5, 2, false, Disposition.PASSIVE, 15D, 0D, 0.21D, 1.2F, 1.3F, MobCategory.WATER_AMBIENT),
    YETI_CRAB("yeti_crab", -45, 70, 7, 3, true, Disposition.TERRITORIAL, 18D, 4D, 0.16D, 1.35F, 0.7F, MobCategory.WATER_AMBIENT);

    /** Wildlife temperament: passive, retaliatory, defended territory, or active predator. */
    public enum Disposition { PASSIVE, NEUTRAL, TERRITORIAL, HUNTER }

    public final String id;
    public final int minY, maxY, weight, nearbyCap;
    public final boolean bottomWalker;
    public final Disposition disposition;
    public final double health, attack, speed;
    public final float width, height;
    public final MobCategory category;

    AbyssBestiarySpecies(String id, int minY, int maxY, int weight, int nearbyCap,
            boolean bottomWalker, Disposition disposition, double health, double attack,
            double speed, float width, float height, MobCategory category) {
        this.id = id;
        this.minY = minY;
        this.maxY = maxY;
        this.weight = weight;
        this.nearbyCap = nearbyCap;
        this.bottomWalker = bottomWalker;
        this.disposition = disposition;
        this.health = health;
        this.attack = attack;
        this.speed = speed;
        this.width = width;
        this.height = height;
        this.category = category;
    }
    /** Exact requested visual scale; retained separately from the combat/collision hitbox. */
    public float visualScale() {
        return switch (this) {
            case BARREL_AMPHIPOD -> 1.6F;
            case BIGFIN_SQUID -> 7.0F;
            case CETUS -> 5.6F;
            case DEEP_SEA_LIZARDFISH -> 2.5F;
            case GIANT_BASKET_STAR -> 2.2F;
            case GIANT_ISOPOD -> 2.0F;
            case GIANT_OARFISH -> 3.5F;
            case GLOWING_SUCKER_OCTOPUS -> 0.75F;
            case JORMUNGANDR -> 4.25F;
            case LEEDSICHTHYS -> 8.0F;
            case LUSCA -> 3.8F;
            case PACIFIC_BLACKDRAGON -> 2.3F;
            case PACIFIC_VIPERFISH -> 2.3F;
            case SAWTOOTH_EEL -> 2.1F;
            case SEVEN_ARM_OCTOPUS -> 0.8F;
            case SUPERGIANT_AMPHIPOD -> 2.0F;
            case VAMPIRE_SQUID -> 2.5F;
            case YETI_CRAB -> 2.2F;
        };
    }
    /** Large wildlife is targetable at its head, except explicitly requested body-hitbox species. */
    public boolean headOnlyHitbox() {
        return visualScale() > 2.0F && this != VAMPIRE_SQUID && this != YETI_CRAB;
    }
    public float hitboxWidth() {
        return switch (this) {
            case BIGFIN_SQUID -> 2.2F;
            case CETUS -> 2.3F;
            case DEEP_SEA_LIZARDFISH -> 0.85F;
            case GIANT_BASKET_STAR -> 0.9F;
            case GIANT_OARFISH -> 0.98F;
            case JORMUNGANDR -> 2.0F;
            case LEEDSICHTHYS -> 2.5F;
            case LUSCA -> 2.2F;
            case PACIFIC_BLACKDRAGON -> 0.85F;
            case PACIFIC_VIPERFISH -> 0.8F;
            case SAWTOOTH_EEL -> 0.75F;
            case BARREL_AMPHIPOD -> 1.65F;
            case GLOWING_SUCKER_OCTOPUS -> 1.35F;
            case GIANT_ISOPOD -> 2.9F;
            case SEVEN_ARM_OCTOPUS -> 1.85F;
            case SUPERGIANT_AMPHIPOD -> 3.0F;
            case VAMPIRE_SQUID -> 3.2F;
            case YETI_CRAB -> 3.5F;
        };
    }
    public float hitboxHeight() {
        return switch (this) {
            case BIGFIN_SQUID -> 2.0F;
            case CETUS -> 1.8F;
            case DEEP_SEA_LIZARDFISH -> 0.75F;
            case GIANT_BASKET_STAR -> 0.56F;
            case GIANT_OARFISH -> 0.9F;
            case JORMUNGANDR -> 1.6F;
            case LEEDSICHTHYS -> 2.0F;
            case LUSCA -> 1.8F;
            case PACIFIC_BLACKDRAGON -> 0.7F;
            case PACIFIC_VIPERFISH -> 0.73F;
            case SAWTOOTH_EEL -> 0.6F;
            case BARREL_AMPHIPOD -> 1.65F;
            case GLOWING_SUCKER_OCTOPUS -> 1.4F;
            case GIANT_ISOPOD -> 2.0F;
            case SEVEN_ARM_OCTOPUS -> 1.7F;
            case SUPERGIANT_AMPHIPOD -> 2.0F;
            case VAMPIRE_SQUID -> 3.1F;
            case YETI_CRAB -> 2.0F;
        };
    }
    /** Main head bone position in authored Blockbench units (sixteenths of a block). */
    public float headPivotY() {
        return switch (this) {
            case BIGFIN_SQUID -> 9F;
            case CETUS -> 21F;
            case DEEP_SEA_LIZARDFISH -> 12F;
            case GIANT_BASKET_STAR -> 12F;
            case GIANT_OARFISH -> 17F;
            case JORMUNGANDR -> 18F;
            case LEEDSICHTHYS -> 18F;
            case LUSCA -> 23F;
            case PACIFIC_BLACKDRAGON -> 16F;
            case PACIFIC_VIPERFISH -> 16F;
            case SAWTOOTH_EEL -> 15F;
            default -> 12F;
        };
    }
    public float headPivotZ() {
        return switch (this) {
            case BIGFIN_SQUID -> -6F;
            // Skull center is around Z -28 to -30 in cetus.geo.json;
            // -19 was its joint pivot and left the hitbox near a pectoral fin.
            case CETUS -> -30F;
            case DEEP_SEA_LIZARDFISH -> -25F;
            case GIANT_BASKET_STAR -> 0F;
            case GIANT_OARFISH -> -26F;
            case JORMUNGANDR -> -36F;
            case LEEDSICHTHYS -> -13F;
            case LUSCA -> -23F;
            case PACIFIC_BLACKDRAGON -> -17F;
            case PACIFIC_VIPERFISH -> -11F;
            case SAWTOOTH_EEL -> -14F;
            default -> 0F;
        };
    }

}
