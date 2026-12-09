package com.devaxo.templeoftheaxolotl.compat;
import java.util.*;
/** Shared player-facing acquisition and usage descriptions. */
public final class ProgressionInfo {
 public static Map<String,String> entries(){var info=new LinkedHashMap<String,String>();
  info.put("kelpdrive_chest","Two 27-slot banks; Push ingredients and Pull outputs independently. Above furnace, blast furnace or smoker; below campfire or soul campfire. Fuel manual; external automation inserts into input and extracts from output. No Annealing Kiln.");
  info.put("celestial_enchanter","Preview chosen enchantments, including treasure and enchanted books. Pay raw XP. No new incompatibility override or level breaking here; use Celestial Anvil transmutation.");
  info.put("temple_seeker","Navigation Slot; structures and active portal/lore searches. Celestial Anvil: any sapling + Diamond Block catalyst + 1000 XP unlocks biome ribbon. HUD shows coordinates and rotating needle.");
  info.put("cosmic_essence","1% bonus roll in mineshaft chest minecart and buried treasure loot; also eligible Temple and merfolk treasure sources.");
  info.put("axoluthus_promise","U1–U8 use Kraken Limb. Vein-mining budget is limited by shaped-mining capacity. Eldritch Overdrive adds +1 effective enchantment level without altering stored levels.");
  info.put("celestial_anvil","Transmutation supports upgrade reagents, raw XP and applicable Diamond Block catalyst; level breaking and incompatibility overrides except existing Fortune/Silk Touch restriction. Oxygen and Promise/Magnet recipes do not require Diamond Block.");
  info.put("cosmic_enchanter","Upgrade Celestial Enchanter with Celestial Key + Diamond Block at Celestial Anvil for 20,000 raw XP. Six Cosmic enchantments cost 20,000 raw XP per level.");
  info.put("abyssal_gills","Jelly Membrane upgrades U1–U8: odd tiers add breathing; even tiers add underwater mining speed (+2, +5, +10, +17) and remove underwater penalty. Equipped only.");
  info.put("molten_glass_in_a_mold","Vanilla anvil: Molten Sand + Glass Mold + 1 XP level.");
  return info;}
}
