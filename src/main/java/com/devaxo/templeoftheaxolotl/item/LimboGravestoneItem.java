package com.devaxo.templeoftheaxolotl.item;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import com.devaxo.templeoftheaxolotl.compass.TempleHudModules;
public final class LimboGravestoneItem extends Item {
 public LimboGravestoneItem(Properties p){super(p.stacksTo(1).fireResistant());}
 public static ItemStack pack(ServerPlayer p,ListTag entries){var result=new ItemStack(ModItems.SEALED_LIMBO_GRAVE.get());var n=new CompoundTag();n.putUUID("owner",p.getUUID());n.put("items",entries.copy());result.set(DataComponents.CUSTOM_DATA,CustomData.of(n));return result;}
 @Override public InteractionResultHolder<ItemStack> use(Level level,Player user,InteractionHand hand){var held=user.getItemInHand(hand);if(!held.is(ModItems.CRACKED_LIMBO_GRAVE.get()))return InteractionResultHolder.pass(held);if(!(user instanceof ServerPlayer p))return InteractionResultHolder.sidedSuccess(held,level.isClientSide);if(com.devaxo.templeoftheaxolotl.grave.LimboRecovery.active(p))return InteractionResultHolder.fail(held);var tag=held.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();if(!tag.hasUUID("owner")||!tag.getUUID("owner").equals(p.getUUID()))return InteractionResultHolder.fail(held);
  var entries=tag.getList("items",Tag.TAG_COMPOUND);var left=new ListTag();for(int i=0;i<entries.size();i++){var entry=entries.getCompound(i).copy();boolean indexed=entry.contains("stack",Tag.TAG_COMPOUND);var stack=ItemStack.parseOptional(p.registryAccess(),indexed?entry.getCompound("stack"):entry);if(stack.isEmpty())continue;int slot=indexed?entry.getInt("slot"):-1;
   if(indexed&&entry.getBoolean("module")&&slot>=0&&slot<18&&TempleHudModules.getSlot(p,slot).isEmpty()){TempleHudModules.storeSlot(p,slot,stack);continue;}
   if(indexed&&!entry.getBoolean("module")&&slot>=0&&slot<p.getInventory().getContainerSize()&&p.getInventory().getItem(slot).isEmpty()){p.getInventory().setItem(slot,stack);continue;}
   p.getInventory().add(stack);if(!stack.isEmpty()){if(indexed){entry.put("stack",stack.save(p.registryAccess()));left.add(entry);}else left.add(stack.save(p.registryAccess()));}
  }
  if(left.isEmpty())held.shrink(1);else{tag.put("items",left);held.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));}p.getInventory().setChanged();p.displayClientMessage(Component.literal(left.isEmpty()?"Your confiscated equipment has returned.":"Free inventory space to recover the remaining equipment."),true);return InteractionResultHolder.success(held);
 }
}
