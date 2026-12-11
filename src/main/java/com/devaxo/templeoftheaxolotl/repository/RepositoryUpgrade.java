package com.devaxo.templeoftheaxolotl.repository;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import com.devaxo.templeoftheaxolotl.compass.TempleHudModules;
import com.devaxo.templeoftheaxolotl.item.ModItems;
public final class RepositoryUpgrade {
 public static final String KEY="tota_repository_upgrade", REFILL="tota_repository_refill";
 public static int level(ItemStack s){return TempleHudModules.isRepository(s)?Math.max(0,Math.min(8,s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt(KEY))):0;}
 public static boolean recipe(ItemStack l,ItemStack r){return l.getCount()==1&&TempleHudModules.isRepository(l)&&level(l)<8&&r.is(ModItems.CELESTIAL_REPOSITORY.get())&&level(r)==0;}
 public static ItemStack upgrade(ItemStack s){var out=s.copyWithCount(1);int n=level(s)+1;var t=out.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();t.putInt(KEY,n);out.set(DataComponents.CUSTOM_DATA,CustomData.of(t));out.set(DataComponents.CUSTOM_NAME,Component.translatable(s.getItem().getDescriptionId()).append(" U"+n));return out;}
 public static boolean refill(ServerPlayer p){return CelestialRepository.upgrade(p)==8&&p.getPersistentData().getBoolean(REFILL);}
 public static void toggle(ServerPlayer p){if(CelestialRepository.upgrade(p)==8)p.getPersistentData().putBoolean(REFILL,!refill(p));}
}