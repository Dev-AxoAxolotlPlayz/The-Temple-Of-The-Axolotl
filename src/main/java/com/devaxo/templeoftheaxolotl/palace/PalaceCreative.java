package com.devaxo.templeoftheaxolotl.palace;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
/** The expansion adds only to the existing Creative inventory, not duplicate entries. */
public final class PalaceCreative {
 private PalaceCreative(){}
 public static void add(BuildCreativeModeTabContentsEvent event){
   if(event.getTabKey()==CreativeModeTabs.BUILDING_BLOCKS){
     for(var entry:PalaceArchitecture.CREATIVE.entrySet())
       if(!PalaceArchitecture.LEGACY_CHISELED.contains(entry.getKey()))event.accept(entry.getValue().get());
     event.accept(PalaceArmory.ITEM.get());
        event.accept(PalaceArmory.WALL_ITEM.get());
   }
 }
}
