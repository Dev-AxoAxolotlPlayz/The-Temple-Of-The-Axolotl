package com.devaxo.templeoftheaxolotl.event;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.loot.WorldLoot;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.tags.BlockTags;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class SpawnerHarvestEvents {
 @SubscribeEvent(priority=EventPriority.HIGH) public static void harvest(BlockDropsEvent e){
  if(!(e.getBreaker() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator()||!p.isShiftKeyDown()||WorldLoot.temple(p)||!e.getState().is(Blocks.SPAWNER)||e.getBlockEntity()==null)return;
  ItemStack tool=e.getTool();boolean valid=tool.is(ModItems.RING_OF_THE_ONE.get())&&com.devaxo.templeoftheaxolotl.combat.RingMiningMode.isMining(p);
  if(tool.getItem() instanceof PickaxeItem pick)valid=pick.getTier().getIncorrectBlocksForDrops().equals(BlockTags.INCORRECT_FOR_IRON_TOOL)||pick.getTier().getIncorrectBlocksForDrops().equals(BlockTags.INCORRECT_FOR_DIAMOND_TOOL)||pick.getTier().getIncorrectBlocksForDrops().equals(BlockTags.INCORRECT_FOR_NETHERITE_TOOL);
  if(!valid)return;
  ItemStack spawner=new ItemStack(Items.SPAWNER);var tag=e.getBlockEntity().saveWithoutMetadata(p.registryAccess());
  BlockItem.setBlockEntityData(spawner,BlockEntityType.MOB_SPAWNER,tag);
  e.getDrops().clear();e.setDroppedExperience(0);e.getDrops().add(new ItemEntity(p.level(),e.getPos().getX()+.5,e.getPos().getY()+.5,e.getPos().getZ()+.5,spawner));
 }
}
