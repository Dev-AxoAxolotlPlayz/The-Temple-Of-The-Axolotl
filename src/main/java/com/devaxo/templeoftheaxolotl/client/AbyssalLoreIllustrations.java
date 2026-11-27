package com.devaxo.templeoftheaxolotl.client;

import net.minecraft.resources.ResourceLocation;

/** One lore ID -> one HD shell portrait and its habitat; never bypass discovery checks. */
public final class AbyssalLoreIllustrations {
    private AbyssalLoreIllustrations() {}
    public record Art(ResourceLocation texture, int texturePixels, String habitat) {}
    public static Art forId(int id) {
        return switch (id) {
            case 0 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/axoleviathan_spawn_egg.png"), 1254, "LOWER ABYSS  |  Y <= 55");
            case 1 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/axokraken_spawn_egg.png"), 1254, "UPPER ABYSS  |  Y >= 114");
            case 2 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/waifu_axoluthu_spawn_egg.png"), 1254, "SUMMONED COMPANION");
            case 3 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/abyssal_axolotl_spawn_egg.png"), 1024, "BOTH WATER LAYERS");
            case 4 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/merolotl_spawn_egg.png"), 1254, "UPPER VILLAGES  |  Y ~ 119");
            case 5 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/gui/abyssal_field_guide/watergate.png"), 512, "GATEWAY / CROSSING");
            case 6 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/gui/abyssal_field_guide/merolotl_ruins.png"), 512, "MEROLOTL RUINS / OVERWORLD");
            case 7 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/gui/abyssal_field_guide/merolotl_villages.png"), 512, "UPPER ABYSS | Y ~ 119");
            case 8 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/gui/abyssal_field_guide/abyssal_plateaus.png"), 512, "PLATEAUS | Y 111-118");
            case 9 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/gui/abyssal_field_guide/abyssal_coral_shelves.png"), 512, "CORAL SHELVES | Y 111-118");
            case 10 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/gui/abyssal_field_guide/abyssal_kelp_seas.png"), 512, "KELP SEAS | UPPER & DEEP");
            case 11 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/gui/abyssal_field_guide/abyssal_ravines.png"), 512, "RAVINES | BELOW Y 101");
            case 12 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/gui/abyssal_field_guide/abyssal_seafloor.png"), 512, "SEAFLOOR | BELOW Y 101");
            case 13 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/gui/abyssal_field_guide/abyssal_sandbars.png"), 512, "SANDBARS | UPPER & DEEP");
            case 15 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/axocthulu_spawn_egg.png"), 1024, "ELDRITCH WATERS ARENA");
            case 16 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/axobloop_spawn_egg.png"), 1024, "LOWER ABYSS  |  BELOW Y 101");
            case 17 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/axomeg_spawn_egg.png"), 1024, "DEEP ABYSS  |  MAINLY Y <= 100");
            case 18 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/abyssal_anglerfish_spawn_egg.png"), 1024, "LOWER ABYSS  |  BELOW Y 101");
            case 19 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/abyssal_jellyfish_spawn_egg.png"), 1024, "UPPER ABYSS  |  Y >= 111");
            case 20 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/ghostfish_spawn_egg.png"), 1024, "LOWER ABYSS  |  BELOW Y 101");
            case 21 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/barrel_amphipod_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y 20 TO 95");
            case 22 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/bigfin_squid_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y -25 TO 90");
            case 23 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/cetus_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y 15 TO 160");
            case 24 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/deep_sea_lizardfish_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y -45 TO 55");
            case 25 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/giant_basket_star_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y 30 TO 130");
            case 26 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/giant_isopod_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y -40 TO 80");
            case 27 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/giant_oarfish_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y 110 TO 185");
            case 28 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/glowing_sucker_octopus_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y 20 TO 100");
            case 29 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/jormungandr_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y 40 TO 180");
            case 30 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/leedsichthys_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y 100 TO 195");
            case 31 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/lusca_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y -50 TO 110");
            case 32 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/pacific_blackdragon_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y -10 TO 95");
            case 33 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/pacific_viperfish_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y 20 TO 100");
            case 34 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/sawtooth_eel_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y 30 TO 125");
            case 35 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/seven_arm_octopus_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y 0 TO 95");
            case 36 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/supergiant_amphipod_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y -50 TO 55");
            case 37 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/vampire_squid_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y 20 TO 100");
            case 38 -> new Art(ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/item/yeti_crab_spawn_egg.png"), 1254, "ABYSS HABITAT  |  Y -45 TO 70");
            default -> null;
        };
    }
    public static String habitat(int id) {
        Art art = forId(id);
        if (art != null) return art.habitat();
        return switch (id) {
            case 5 -> "GATEWAY / CROSSING";
            case 6 -> "MEROLOTL RUINS / OVERWORLD";
            case 7 -> "UPPER ABYSS  |  NEAR Y 119";
            case 8 -> "PLATEAUS / UPPER SHELVES Y 111-118";
            case 9 -> "CORAL / SHELF CROWNS Y 111-118";
            case 10 -> "KELP / DEEP AND UPPER SHELVES";
            case 11 -> "DEEP RAVINES / BELOW Y 101";
            case 12 -> "LOWER SEAFLOOR / BELOW Y 101";
            case 13 -> "SANDBARS / UPPER AND LOWER";
            case 14 -> "THERMOCLINE / Y 101-110";
            default -> "DISCOVERED ABYSSAL RECORD";
        };
    }
}
