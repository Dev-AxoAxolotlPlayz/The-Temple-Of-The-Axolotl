package com.devaxo.templeoftheaxolotl.mixin;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.quest.QuestProgress;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(SmithingMenu.class)
public abstract class QuestSmithingTakeMixin {
 @Inject(method="onTake",at=@At("HEAD"))
 private void tota$questSmithing(Player player,ItemStack result,CallbackInfo ci){
  if(!(player instanceof ServerPlayer p)||result.isEmpty())return;
  QuestProgress.craftedResult(p,result);
  if(result.is(ModItems.AXOLITE_PICKAXE.get()))QuestProgress.signal(p,31);
  if(result.is(ModItems.AXOLITE_PICKAXE_TIER_2.get()))QuestProgress.signal(p,32);
  if(result.is(ModItems.AXOLITE_PICKAXE_TIER_3.get()))QuestProgress.signal(p,33);
  ItemStack base=((SmithingMenu)(Object)this).getSlot(1).getItem();
  if((base.is(Items.IRON_HELMET)&&result.is(ModItems.AXOLITE_HELMET.get()))||(base.is(Items.IRON_CHESTPLATE)&&result.is(ModItems.AXOLITE_CHESTPLATE.get()))||(base.is(Items.IRON_LEGGINGS)&&result.is(ModItems.AXOLITE_LEGGINGS.get()))||(base.is(Items.IRON_BOOTS)&&result.is(ModItems.AXOLITE_BOOTS.get())))QuestProgress.signal(p,30);
 }
}
