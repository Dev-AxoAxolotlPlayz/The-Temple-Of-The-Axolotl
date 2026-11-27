package com.devaxo.templeoftheaxolotl.client;

import net.minecraft.resources.ResourceLocation;

/**
 * Creature illustrations for the Abyssal Field Guide INSIDE the Book of Axoluthu.
 * The original lore IDs remain unchanged: new wildlife is indexed separately and
 * never consumes bits in the existing 32-bit discovery mask.
 */
public final class AbyssalFieldGuideCreatures {
    private AbyssalFieldGuideCreatures() {}

    public record Entry(String name, String eggTexture, int loreId, int texturePixels,
                        String notes, int minY, int maxY) {
        public boolean discovered(int loreMask) {
            return loreId < 0 || (loreMask & (1 << loreId)) != 0;
        }
        public String description() {
            return loreId >= 0 ? com.devaxo.templeoftheaxolotl.lore.AbyssalLoreText.text(loreId)
                    : notes;
        }
        public ResourceLocation portrait() {
            return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",
                    "textures/item/" + eggTexture + ".png");
        }
    }

    public static final Entry[] ENTRIES = {
        new Entry("Axoleviathan", "axoleviathan_spawn_egg", 0, 1254, "", Integer.MIN_VALUE, Integer.MAX_VALUE),
        new Entry("Axokraken", "axokraken_spawn_egg", 1, 1024, "", Integer.MIN_VALUE, Integer.MAX_VALUE),
        new Entry("Axothulu", "waifu_axoluthu_spawn_egg", 2, 1254, "", Integer.MIN_VALUE, Integer.MAX_VALUE),
        new Entry("Abyssal Axolotl", "abyssal_axolotl_spawn_egg", 3, 1024, "", Integer.MIN_VALUE, Integer.MAX_VALUE),
        new Entry("Merolotls", "merolotl_spawn_egg", 4, 1254, "", Integer.MIN_VALUE, Integer.MAX_VALUE),
        new Entry("AxoCthulu", "axocthulu_spawn_egg", 15, 1024, "", Integer.MIN_VALUE, Integer.MAX_VALUE),
        new Entry("Axobloops", "axobloop_spawn_egg", 16, 1024, "", Integer.MIN_VALUE, Integer.MAX_VALUE),
        new Entry("Megolotls", "axomeg_spawn_egg", 17, 1024, "", Integer.MIN_VALUE, Integer.MAX_VALUE),
        new Entry("Abyssal Anglers", "abyssal_anglerfish_spawn_egg", 18, 1024, "", Integer.MIN_VALUE, Integer.MAX_VALUE),
        new Entry("Abyssal Jellyfish", "abyssal_jellyfish_spawn_egg", 19, 1024, "", Integer.MIN_VALUE, Integer.MAX_VALUE),
        new Entry("Ghostfish", "ghostfish_spawn_egg", 20, 1024, "", Integer.MIN_VALUE, Integer.MAX_VALUE),
        new Entry("Barrel Amphipod", "barrel_amphipod_spawn_egg", -1, 1024, "A small, nearly transparent scavenger drifting over the deep seafloor. Its segmented legs help it pick through scattered debris.", 20, 95),
        new Entry("Bigfin Squid", "bigfin_squid_spawn_egg", -1, 1024, "A mysterious squid whose remarkably long arms trail through the dark. Its slow hovering motion can make it seem suspended in place.", -25, 90),
        new Entry("Cetus", "cetus_spawn_egg", -1, 1024, "A mythic, heavily armored ocean titan. Its broad horizontal flukes drive it with powerful vertical strokes.", 15, 160),
        new Entry("Deep-sea Lizardfish", "deep_sea_lizardfish_spawn_egg", -1, 1024, "A camouflaged bottom ambusher. It lurks among rocks and strikes with its broad, tooth-lined jaws.", -45, 55),
        new Entry("Giant Basket Star", "giant_basket_star_spawn_egg", -1, 1024, "A branching seafloor dweller that spreads its arms into the current to catch passing morsels.", 30, 130),
        new Entry("Giant Isopod", "giant_isopod_spawn_egg", -1, 1024, "A dark armored crustacean with slow, deliberate steps. It spends much of its life searching the seabed.", -40, 80),
        new Entry("Giant Oarfish", "giant_oarfish_spawn_egg", -1, 1024, "A ribbonlike giant with a rippling dorsal crest. Its body glides gracefully through the higher Abyss.", 110, 185),
        new Entry("Glowing Sucker Octopus", "glowing_sucker_octopus_spawn_egg", -1, 1024, "A cyan-lit octopus that uses its flexible arms to inspect the surrounding rocks and passing life.", 20, 100),
        new Entry("Jormungandr", "jormungandr_spawn_egg", -1, 1024, "A colossal abyssal serpent. Waves travel along its enormous body as it threads through open water.", 40, 180),
        new Entry("Leedsichthys", "leedsichthys_spawn_egg", -1, 1024, "A gigantic filter feeder of the upper waters. Its immense silhouette is intimidating, but its passage is measured.", 100, 195),
        new Entry("Lusca", "lusca_spawn_egg", -1, 1024, "A terrifying hybrid: sharklike head and upper body, with an octopus mantle and eight reaching arms behind.", -50, 110),
        new Entry("Pacific Blackdragon", "pacific_blackdragon_spawn_egg", -1, 1024, "An elusive deep-water predator dressed in darkness, lit by tiny luminous markings.", -10, 95),
        new Entry("Pacific Viperfish", "pacific_viperfish_spawn_egg", -1, 1024, "A narrow hunter armed with extremely long teeth, ready to seize prey with sudden bursts of speed.", 20, 100),
        new Entry("Sawtooth Eel", "sawtooth_eel_spawn_egg", -1, 1024, "A quick-moving, eel-shaped predator whose jagged mouth gives the creature its fearsome name.", 30, 125),
        new Entry("Seven-Arm Octopus", "seven_arm_octopus_spawn_egg", -1, 1024, "A shadowy cephalopod with unusually long arms and a compact, muscular body.", 0, 95),
        new Entry("Supergiant Amphipod", "supergiant_amphipod_spawn_egg", -1, 1024, "A large sandy-colored bottom scavenger. Layered armor and jointed legs make it a persistent crawler.", -50, 55),
        new Entry("Vampire Squid", "vampire_squid_spawn_egg", -1, 1024, "A wine-red squid whose arms can stretch a dark webbed cloak when startled. Usually its arms stay clearly visible.", 20, 100),
        new Entry("Yeti Crab", "yeti_crab_spawn_egg", -1, 1024, "A pale crab inhabiting rocky deep-water terrain. Its delicate limbs and colored bristles set it apart.", -45, 70)
    };

    public static Entry forLoreId(int loreId) {
        for (Entry entry : ENTRIES) if (entry.loreId() == loreId) return entry;
        return null;
    }
}
