package com.devaxo.templeoftheaxolotl.lore;

/** Abyssal discoveries: original IDs preserved, creature habitat layers and new wildlife included. */
public final class AbyssalLoreText {
    private AbyssalLoreText() {}
    private static final String[] TEXT = {
        "Great Axoleviathans patrol the deep reaches below the thermocline, most often Y 55 and lower. Their immense shadows can vanish behind the Abyssal Plateaus long before their bodies come into view.",
        "An Axokraken guards the upper Abyss, patrolling above the thermocline (Y 114 and higher). Its towering tentacles can appear over shelf ledges and the ruins of the Merolotls.",
        "Axothulu, daughter of AxoCthulu, is a summoned companion and gifted architect rather than a common wild spawn. Her story begins with the Abyssal Egg and a bond freely made.",
        "Abyssal Axolotls are curious companions of the deep. Their Subthermal Trait lets them cross the Y 101-110 thermocline; a lucky explorer may meet them in the upper sea or far below.",
        "Merolotls inhabit the upper Abyss above the thermocline, where villages cluster near Y 119. Their traditions and trade tell the story of a society built around deep water.",
        "The Watergate joins distant waters. It is a threshold to the Abyss rather than a creature habitat; chart your arrival before venturing through the thermocline.",
        "The weathered Merolotl ruins found beyond the Abyss hint at old journeys. Some still preserve forgotten lore, though their builders now dwell in upper-water settlements.",
        "Merolotl villages appear in the upper water, with their central level near Y 119, just above the thermocline. Guarded streets, homes and trades welcome careful travelers.",
        "Abyssal Plateaus rise from the older deep seabed. Smaller new shelves now break the water above the thermocline, topping out around Y 118 and leaving open-water channels between them.",
        "Coral Shelves flourish wherever currents wash over stone. New shallow shelf crowns appear in the Y 111-118 upper tier, while older reefs still cling to the depths below.",
        "Kelp Seas stretch over ancient rock and sand. Kelp now crowns small upper shelves near Y 111-118 as well as growing in the older deep waters; submerged forests shelter smaller creatures.",
        "Abyssal Ravines carve through the lower geology beneath the thermocline, with sheer walls plunging toward the old seafloor. Keep your depth gauge handy.",
        "The Abyssal Seafloor extends through the lower world, beneath Y 101. Stone, gravel and dark sand make a home for scavengers and burrowing ambush predators.",
        "Abyssal Sandbars form shifting sediment beds near the lower seafloor. The new upper shelf painting also creates small sandy crowns near Y 111-118.",
        "The Thermocline occupies Y 101-110: ten blocks of pale liquid cloud. Subthermal natives cross it naturally; outsiders cannot simply swim through. The Shorkolotl-100 provides a safe engineered passage.",
        "AxoCthulu is the father of Axothulu. The final encounter takes place in Eldritch Waters, rather than as an ordinary wild spawn in the Abyss. Ancient legends connect him to the Cosmic Trident and Eye of the Abyss.",
        "Axobloops drift beneath the thermocline, in the darker deep-water habitats below Y 101. Their appearance is a reminder that the shadows are crowded with strange life.",
        "Megolotls are immense swimmers of the Abyss, mainly in the deeper regions below the thermocline and no higher than about Y 120. Some may also wander deep Overworld oceans.",
        "Abyssal Anglers lurk in the waters below the Y 101-110 thermocline, using dim lures to attract prey through the dark.",
        "Abyssal Jellyfish drift in the upper Abyss above Y 110, as well as some surface oceans. Their translucent bells stand out against the open upper water.",
        "Ghostfish haunt the Abyss beneath the thermocline, where low light and quiet currents make their pale outlines hard to follow.",
        "A pale, nearly translucent scavenger among gravel and sediment. It tucks itself into crevices and ambles over stones where the deep water grows still.",
        "Its long dangling arms make the Bigfin Squid look almost suspended in place. An eerie silhouette beyond the light of the upper reaches.",
        "Cetus is a great armored sea titan with a wide horizontal tail. Its slow powerful strokes carry it through both upper and lower reaches of the Abyss.",
        "A rock-colored ambush predator. It rests close to the lower seafloor and erupts from cover with a sudden, toothy bite.",
        "A many-branched star that unfurls across the current, filtering edible particles from passing water. Often found near exposed shelf edges.",
        "A heavily armored crustacean that walks slowly along the bottom, following the scent of fallen scraps. Its layered plates are built for the deep.",
        "A silver ribbon of open water, crowned by red fins. Its long body and rippling dorsal fringe make it unlike any ordinary shark.",
        "A cyan-lit octopus whose arms and sucker rows flicker in the dark. It explores rocky ledges with patient, curious movements.",
        "A legendary ocean serpent whose tremendous body travels through the water in long waves. Seeing the whole creature at once is a rare fortune.",
        "A gigantic filter feeder that cruises the upper reaches. Its sheer bulk is imposing, though it need not hunt everything that moves.",
        "A hybrid horror with a sharklike front half and an octopus rear. Its eight arms can surround unwary prey beneath the darker currents.",
        "The Blackdragon is a slender predator threaded with faint light. Its near-black scales blend into the deep until the glowing accents appear.",
        "The Viperfish carries a mouthful of needle-like teeth on a thin, powerful body. A dark-water hunter of the sudden strike.",
        "The long Sawtooth Eel slips among narrow gaps and kelp. Its jagged mouth and quick motions make even quiet water feel unsafe.",
        "An inky cephalopod that trails long arms beneath a compact mantle. It favors dark places where only a glimmer of an eye reveals its presence.",
        "An enormous bottom scavenger with sandy overlapping plates and many walking legs. Scattered stones provide both food and hiding places.",
        "Its deep-red arms remain visible in ordinary swimming, but it can spread the web between them into a defensive cloak when frightened.",
        "A pale crab that walks between abyssal stones and vents, moving its long claws through warm currents. Its bristles reveal the living world around the rocks."
    };
    public static String text(int id) { return id>=0 && id<TEXT.length ? TEXT[id] : ""; }
}
