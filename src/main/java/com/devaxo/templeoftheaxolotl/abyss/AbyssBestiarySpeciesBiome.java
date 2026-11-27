package com.devaxo.templeoftheaxolotl.abyss;

import com.devaxo.templeoftheaxolotl.entity.AbyssBestiarySpecies;
import java.util.Set;

/** Canonical habitat for both biome JSON natural spawns and the supplemental spawner. */
public final class AbyssBestiarySpeciesBiome {
    private AbyssBestiarySpeciesBiome() {}
    public static boolean allowed(AbyssBestiarySpecies species, String biome) {
        return habitats(species).contains(biome);
    }
    public static Set<String> habitats(AbyssBestiarySpecies species) {
        return switch (species) {
            case BARREL_AMPHIPOD -> Set.of("abyssal_seafloor", "abyssal_sandbars", "abyssal_plateaus");
            case BIGFIN_SQUID -> Set.of("abyssal_ravines", "abyssal_seafloor");
            case CETUS -> Set.of("abyssal_ravines", "abyssal_plateaus", "coral_bloom_isles", "atlantis_gardens");
            case DEEP_SEA_LIZARDFISH -> Set.of("abyssal_seafloor", "abyssal_ravines", "abyssal_sandbars");
            case GIANT_BASKET_STAR -> Set.of("abyssal_coral_shelves", "abyssal_plateaus", "coral_bloom_isles", "atlantis_gardens", "bubble_groves");
            case GIANT_ISOPOD -> Set.of("abyssal_seafloor", "abyssal_plateaus", "abyssal_sandbars");
            case GIANT_OARFISH -> Set.of("abyssal_sandbars", "abyssal_kelp_seas", "abyssal_plateaus", "coral_bloom_isles", "jellyfish_fields", "bubble_groves");
            case GLOWING_SUCKER_OCTOPUS -> Set.of("abyssal_coral_shelves", "abyssal_ravines", "abyssal_kelp_seas");
            case JORMUNGANDR -> Set.of("abyssal_ravines", "abyssal_plateaus");
            case LEEDSICHTHYS -> Set.of("abyssal_seafloor", "abyssal_sandbars", "abyssal_plateaus", "coral_bloom_isles", "bubble_groves");
            case LUSCA -> Set.of("abyssal_ravines", "abyssal_seafloor");
            case PACIFIC_BLACKDRAGON -> Set.of("abyssal_ravines", "abyssal_seafloor");
            case PACIFIC_VIPERFISH -> Set.of("abyssal_ravines", "abyssal_seafloor");
            case SAWTOOTH_EEL -> Set.of("abyssal_kelp_seas", "bubble_groves");
            case SEVEN_ARM_OCTOPUS -> Set.of("abyssal_ravines", "abyssal_coral_shelves");
            case SUPERGIANT_AMPHIPOD -> Set.of("abyssal_seafloor", "abyssal_ravines");
            case VAMPIRE_SQUID -> Set.of("abyssal_ravines", "abyssal_seafloor", "abyssal_plateaus");
            case YETI_CRAB -> Set.of("abyssal_ravines", "abyssal_plateaus");
        };
    }
}
