package com.devaxo.templeoftheaxolotl.mixin;
import com.devaxo.templeoftheaxolotl.workstation.KelpDriveEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(CampfireBlockEntity.class)
public abstract class CampfireKelpDriveMixin {
 @Shadow @Final private int[] cookingProgress;
 @Shadow @Final private int[] cookingTime;
 @Inject(method="cookTick",at=@At("HEAD"),cancellable=true)
 private static void tota$checkCapacity(Level level,BlockPos pos,BlockState state,CampfireBlockEntity campfire,CallbackInfo ci){if(!(level.getBlockEntity(pos.below()) instanceof KelpDriveEntity drive)||!drive.pull())return;var mixin=(CampfireKelpDriveMixin)(Object)campfire;var outputs=new java.util.ArrayList<ItemStack>();for(int i=0;i<campfire.getItems().size();i++){var in=campfire.getItems().get(i);if(in.isEmpty()||mixin.cookingProgress[i]+1<mixin.cookingTime[i])continue;var input=new SingleRecipeInput(in);var recipe=level.getRecipeManager().getRecipeFor(RecipeType.CAMPFIRE_COOKING,input,level);outputs.add(recipe.map(h->h.value().assemble(input,level.registryAccess())).orElse(in));}if(!drive.fits(outputs))ci.cancel();}
 @Redirect(method="cookTick",at=@At(value="INVOKE",target="Lnet/minecraft/world/Containers;dropItemStack(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/item/ItemStack;)V"),require=0)
 private static void tota$collect(Level level,double x,double y,double z,ItemStack stack){var pos=BlockPos.containing(x,y,z);if(level.getBlockEntity(pos.below()) instanceof KelpDriveEntity drive&&drive.pull()&&drive.accept(stack))return;Containers.dropItemStack(level,x,y,z,stack);}
}