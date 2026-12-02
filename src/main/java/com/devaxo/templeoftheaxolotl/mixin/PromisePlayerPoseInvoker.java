package com.devaxo.templeoftheaxolotl.mixin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
/** Pose-only access: never replay the player's mesh when the body is disabled. */
@Mixin(PlayerRenderer.class)
public interface PromisePlayerPoseInvoker {
 @Invoker("setModelProperties") void tota$prepare(AbstractClientPlayer player);
 @Invoker("setupRotations") void tota$rotations(AbstractClientPlayer player,PoseStack pose,float age,float bodyYaw,float partial,float scale);
 @Invoker("scale") void tota$scale(AbstractClientPlayer player,PoseStack pose,float partial);
}
