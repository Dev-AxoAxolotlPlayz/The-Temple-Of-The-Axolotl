package com.devaxo.templeoftheaxolotl.mixin;
import com.devaxo.templeoftheaxolotl.client.RecallClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Minecraft.class)
public abstract class RecallScreenGuardMixin {
 @Inject(method="setScreen",at=@At("HEAD"),cancellable=true)
 private void tota$recallScreen(Screen screen,CallbackInfo ci){if(RecallClient.active()&&(screen instanceof AbstractContainerScreen<?>||screen instanceof com.devaxo.templeoftheaxolotl.client.CelestialRadialWheel||screen instanceof com.devaxo.templeoftheaxolotl.client.PromiseDashboard))ci.cancel();}
}
