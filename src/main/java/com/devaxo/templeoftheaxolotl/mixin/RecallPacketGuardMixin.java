package com.devaxo.templeoftheaxolotl.mixin;
import com.devaxo.templeoftheaxolotl.promise.PromiseRecall;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class RecallPacketGuardMixin {
 @Shadow public ServerPlayer player;
 @Inject(method={"handleMovePlayer","handlePlayerAction","handleUseItem","handleUseItemOn","handleInteract","handleContainerClick","handleContainerButtonClick","handleSetCarriedItem","handleAnimate","handlePlayerCommand","handleSetCreativeModeSlot"},at=@At("HEAD"),cancellable=true,require=0)
 private void tota$recallLock(CallbackInfo ci){if(PromiseRecall.active(player))ci.cancel();}
}
