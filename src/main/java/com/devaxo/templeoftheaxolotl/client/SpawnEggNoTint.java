package com.devaxo.templeoftheaxolotl.client;

import com.devaxo.templeoftheaxolotl.item.ModItems;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/** Let the authored pixel-art spawn egg PNGs show their original colors. */
public final class SpawnEggNoTint {
    private SpawnEggNoTint() {}
    public static void register(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> 0xFFFFFFFF,
                ModItems.ABYSSAL_AXOLOTL_SPAWN_EGG.get(),
                ModItems.MEROLOTL_SPAWN_EGG.get(),
                ModItems.AXOLOTL_ABSOLUTE_SPAWN_EGG.get(),
                ModItems.WAIFU_AXOLUTHU_SPAWN_EGG.get(),
                ModItems.CLUCKLES_SPAWN_EGG.get(),
                ModItems.BOSS_WRATH_SPAWN_EGG.get(),
                ModItems.TAMEABLE_WRATH_SPAWN_EGG.get(),
                ModItems.MEGOLOTL_SPAWN_EGG.get(),
                ModItems.ABYSSAL_JELLYFISH_SPAWN_EGG.get(),
                ModItems.AXOBLOOP_SPAWN_EGG.get(),
                ModItems.GHOSTFISH_SPAWN_EGG.get(),
                ModItems.ABYSSAL_ANGLER_SPAWN_EGG.get(),
                ModItems.AXOCTHULU_SPAWN_EGG.get(),
                ModItems.AXOLEVIATHAN_SPAWN_EGG.get(),
                ModItems.AXOKRAKEN_SPAWN_EGG.get(),
                ModItems.BARREL_AMPHIPOD_SPAWN_EGG.get(),
                ModItems.BIGFIN_SQUID_SPAWN_EGG.get(),
                ModItems.CETUS_SPAWN_EGG.get(),
                ModItems.DEEP_SEA_LIZARDFISH_SPAWN_EGG.get(),
                ModItems.GIANT_BASKET_STAR_SPAWN_EGG.get(),
                ModItems.GIANT_ISOPOD_SPAWN_EGG.get(),
                ModItems.GIANT_OARFISH_SPAWN_EGG.get(),
                ModItems.GLOWING_SUCKER_OCTOPUS_SPAWN_EGG.get(),
                ModItems.JORMUNGANDR_SPAWN_EGG.get(),
                ModItems.LEEDSICHTHYS_SPAWN_EGG.get(),
                ModItems.LUSCA_SPAWN_EGG.get(),
                ModItems.PACIFIC_BLACKDRAGON_SPAWN_EGG.get(),
                ModItems.PACIFIC_VIPERFISH_SPAWN_EGG.get(),
                ModItems.SAWTOOTH_EEL_SPAWN_EGG.get(),
                ModItems.SEVEN_ARM_OCTOPUS_SPAWN_EGG.get(),
                ModItems.SUPERGIANT_AMPHIPOD_SPAWN_EGG.get(),
                ModItems.VAMPIRE_SQUID_SPAWN_EGG.get(),
                ModItems.YETI_CRAB_SPAWN_EGG.get()
        );
    }
}
