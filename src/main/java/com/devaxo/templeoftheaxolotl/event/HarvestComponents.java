package com.devaxo.templeoftheaxolotl.event;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import com.devaxo.templeoftheaxolotl.item.ModItems;
public final class HarvestComponents {
 public static class Defaults {
  public static void setup(ModifyDefaultComponentsEvent e){e.modify(ModItems.RING_OF_THE_ONE.get(),b->b.set(DataComponents.TOOL,Items.NETHERITE_PICKAXE.getDefaultInstance().get(DataComponents.TOOL)));}
 }
 @EventBusSubscriber(modid="temple_of_the_axolotl")
 public static class Migration {
  public static boolean migrate(ItemStack s){if(s.is(ModItems.RING_OF_THE_ONE.get())||ModItems.isAxolitePickaxe(s)){var expected=s.getItem().getDefaultInstance().get(DataComponents.TOOL);if(expected!=null&&!expected.equals(s.get(DataComponents.TOOL))){s.set(DataComponents.TOOL,expected);return true;}}return false;}
  @SubscribeEvent public static void entity(net.neoforged.neoforge.event.tick.EntityTickEvent.Post e){var entity=e.getEntity();if(entity.level().isClientSide||entity.tickCount%40!=0)return;if(entity instanceof net.minecraft.world.entity.item.ItemEntity item)migrate(item.getItem());else if(entity instanceof net.minecraft.world.entity.LivingEntity living&&!(living instanceof ServerPlayer)){for(var slot:net.minecraft.world.entity.EquipmentSlot.values())migrate(living.getItemBySlot(slot));}}
  @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||p.tickCount%40!=0)return;for(int i=0;i<p.getInventory().getContainerSize();i++){var s=p.getInventory().getItem(i);if(migrate(s))p.getInventory().setChanged();}if(p.containerMenu!=p.inventoryMenu)for(var slot:p.containerMenu.slots)if(migrate(slot.getItem()))slot.setChanged();}
 }
}
