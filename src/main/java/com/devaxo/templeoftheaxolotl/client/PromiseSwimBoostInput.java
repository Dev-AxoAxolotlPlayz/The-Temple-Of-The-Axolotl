package com.devaxo.templeoftheaxolotl.client;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.event.PromiseOxygenSwimBoost;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

/** Space powers Promise's oxygen swim sprint; it must not also push the player up. */
@EventBusSubscriber(modid=TempleOfTheAxolotl.MODID,value=Dist.CLIENT)
public final class PromiseSwimBoostInput {
    private PromiseSwimBoostInput(){}
    @SubscribeEvent
    public static void update(MovementInputUpdateEvent event){
        if(!(event.getEntity() instanceof LocalPlayer player))return;
        if(player!=Minecraft.getInstance().player)return;
        if(!player.isSwimming()||!player.isUnderWater())return;
        if(!Minecraft.getInstance().options.keyJump.isDown())return;
        // Server-synced swim-speed modifier means the tank has paid for this boost.
        // Only clear the *jump* component; forward/strafe and camera pitch remain
        // normal, allowing actual directional 3D swimming without artificial lift.
        if(PromiseOxygenSwimBoost.isVisuallyBoosting(player))event.getInput().jumping=false;
    }
}
