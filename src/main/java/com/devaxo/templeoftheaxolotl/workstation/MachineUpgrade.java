package com.devaxo.templeoftheaxolotl.workstation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import com.devaxo.templeoftheaxolotl.furnace.OowooFurnaceEntity;
@EventBusSubscriber(modid="temple_of_the_axolotl") public final class MachineUpgrade {
 public static final String KEY="tota_machine_upgrade";
 public static int clamp(int tier){return Math.max(0,Math.min(8,tier));}
 public static boolean kelp(ItemStack s){return s.is(Workstations.DRIVE_ITEM.get());}
 public static boolean machine(ItemStack s){return kelp(s)||s.is(ModBlocks.OOWOO_FURNACE.get().asItem())||s.is(ModBlocks.OOWOO_BLAST_FURNACE.get().asItem());}
 public static int tier(ItemStack s){return clamp(s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt(KEY));}
 public static boolean recipe(ItemStack l,ItemStack r){return l.getCount()==1&&machine(l)&&tier(l)<8&&r.is(Items.NETHERITE_BLOCK);}
 public static ItemStack upgrade(ItemStack s){var out=s.copyWithCount(1);setTier(out,tier(s)+1);return out;}
 public static void setTier(ItemStack s,int t){t=clamp(t);if(t==0)return;var n=s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();n.putInt(KEY,t);s.set(DataComponents.CUSTOM_DATA,CustomData.of(n));s.set(DataComponents.CUSTOM_NAME,Component.translatable(s.getItem().getDescriptionId()).append(" U"+t));}
 public static int multiplier(boolean kelp,int t){return kelp?1+Math.min(t,3):1+Math.max(0,Math.min(2,t-3));}
 public static int batch(int t){return 1+Math.max(0,Math.min(2,t-5));}
 @SubscribeEvent public static void drops(BlockDropsEvent e){var be=e.getBlockEntity();int t=be instanceof KelpDriveEntity k?k.upgrade():be instanceof OowooFurnaceEntity f?f.upgrade():0;if(t==0&&!(be instanceof KelpDriveEntity))return;for(var drop:e.getDrops()){var stack=drop.getItem();if(!machine(stack)||!e.getState().is(((BlockItem)stack.getItem()).getBlock()))continue;setTier(stack,t);if(be instanceof KelpDriveEntity k){var n=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();n.putBoolean("MachineDirect",k.direct());n.putBoolean("MachinePush",k.push());n.putBoolean("MachinePull",k.pull());stack.set(DataComponents.CUSTOM_DATA,CustomData.of(n));}}}
 @SubscribeEvent public static void tooltip(ItemTooltipEvent e){var s=e.getItemStack();if(!machine(s))return;int t=tier(s);if(t==0)return;boolean k=kelp(s);e.getToolTip().add(Component.literal("Slot capacity: "+multiplier(k,t)+" stacks"));if(k)e.getToolTip().add(Component.literal("Double XP chance: "+Math.max(0,t-3)*10+"%"));else{e.getToolTip().add(Component.literal("Processing speed: "+(100+Math.min(t,3)*10)+"%"));e.getToolTip().add(Component.literal("Batches: "+batch(t)+" | Triple output: "+(t==8?10:0)+"%"));}}
}
