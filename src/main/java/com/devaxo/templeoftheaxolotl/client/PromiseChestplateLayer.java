package com.devaxo.templeoftheaxolotl.client;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import com.mojang.blaze3d.vertex.PoseStack;

/**
 * Draw the Promise from the player's actual animated chest/body part, just like
 * a chestplate's armor render layer. It is still equipped in Celestial Modules
 * slot 12, so it does not replace or consume the vanilla chest armor slot.
 */
public final class PromiseChestplateLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public PromiseChestplateLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        PromiseWearableRender.renderChestplate(player,getParentModel(),pose,buffers,light,partialTick);
    }
}
