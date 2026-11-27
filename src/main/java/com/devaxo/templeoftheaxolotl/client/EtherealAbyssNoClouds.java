package com.devaxo.templeoftheaxolotl.client;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import org.joml.Matrix4f;

/** The Ethereal Abyss keeps its natural sky/daylight without Overworld cloud sheets. */
public final class EtherealAbyssNoClouds extends DimensionSpecialEffects {
    private EtherealAbyssNoClouds(){
        super(Float.NaN,true,DimensionSpecialEffects.SkyType.NORMAL,false,false);
    }
    public static void register(RegisterDimensionSpecialEffectsEvent event){
        event.register(ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID,"ethereal_abyss"),
                new EtherealAbyssNoClouds());
    }
    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color,float brightness){
        return color.multiply(brightness*.94F+.06F,brightness*.94F+.06F,brightness*.91F+.09F);
    }
    @Override
    public boolean isFoggyAt(int x,int y){return false;}
    @Override
    public boolean renderClouds(ClientLevel level,int ticks,float partialTick,PoseStack poseStack,
                                double camX,double camY,double camZ,Matrix4f modelViewMatrix,
                                Matrix4f projectionMatrix){
        return true; // suppress vanilla clouds in this dimension only
    }
}
