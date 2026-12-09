package com.devaxo.templeoftheaxolotl.workstation;
import net.minecraft.world.*;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl") public final class DungeonFoodBarrels {
 public static final String MARK="tota_dungeon_food_barrel";
 @SubscribeEvent public static void open(PlayerInteractEvent.RightClickBlock e){if(!(e.getEntity() instanceof ServerPlayer p)||e.getHand()!=InteractionHand.MAIN_HAND||p.isShiftKeyDown()||!(e.getLevel().getBlockEntity(e.getPos()) instanceof BarrelBlockEntity b))return;
  var n=b.saveWithoutMetadata(p.registryAccess());if(!b.getPersistentData().getBoolean(MARK)&&!n.getString("LootTable").startsWith("temple_of_the_axolotl:chests/sushi_barrel_layer_"))return;
  b.getPersistentData().putBoolean(MARK,true);b.unpackLootTable(p);b.setChanged();var pos=e.getPos();p.openMenu(new SimpleMenuProvider((id,inv,pl)->new DungeonFoodBarrelMenu(id,inv,pos,b),Component.literal("Food Barrel")),pos);e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);
 }
}
