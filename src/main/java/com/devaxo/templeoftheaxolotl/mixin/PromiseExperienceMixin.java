package com.devaxo.templeoftheaxolotl.mixin;
import com.devaxo.templeoftheaxolotl.promise.PromiseActions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ExperienceOrb.class)
public abstract class PromiseExperienceMixin {

 @Inject(method="award",at=@At("HEAD"),cancellable=true)
 private static void tota$promiseXP(ServerLevel l,Vec3 pos,int amount,CallbackInfo ci){var p=PromiseActions.experienceOwner(l);if(p==null||amount<=0)return;PromiseActions.queueExperience(p,amount);ci.cancel();}
}
