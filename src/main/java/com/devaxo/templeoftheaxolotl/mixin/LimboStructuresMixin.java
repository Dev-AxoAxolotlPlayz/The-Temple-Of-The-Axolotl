package com.devaxo.templeoftheaxolotl.mixin;
import net.minecraft.world.level.*;
import net.minecraft.server.level.WorldGenRegion;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(StructureManager.class)
public abstract class LimboStructuresMixin {
 @Shadow @Final private LevelAccessor level;
 @Inject(method="shouldGenerateStructures",at=@At("HEAD"),cancellable=true)
 private void tota$noLimboStructures(CallbackInfoReturnable<Boolean> c){if(level instanceof Level l&&com.devaxo.templeoftheaxolotl.grave.LimboRecovery.isLimbo(l)||level instanceof WorldGenRegion r&&net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","limbo").equals(r.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DIMENSION_TYPE).getKey(r.dimensionType())))c.setReturnValue(false);}
}
