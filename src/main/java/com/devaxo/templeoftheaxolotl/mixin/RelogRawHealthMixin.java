package com.devaxo.templeoftheaxolotl.mixin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(LivingEntity.class)
public abstract class RelogRawHealthMixin {
 @Inject(method="readAdditionalSaveData",at=@At("RETURN"))
 private void tota$captureRawHealth(CompoundTag tag,CallbackInfo ci){if((Object)this instanceof ServerPlayer p&&tag.contains("Health"))com.devaxo.templeoftheaxolotl.event.RelogHealthEvents.capture(p,tag.getFloat("Health"));}
}
