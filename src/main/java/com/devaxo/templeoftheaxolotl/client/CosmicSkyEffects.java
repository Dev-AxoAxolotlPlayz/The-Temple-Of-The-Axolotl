package com.devaxo.templeoftheaxolotl.client;
import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import org.joml.Matrix4f;
/** Black void sky while the existing sky-pass hook renders stars, sun and planet. */
public final class CosmicSkyEffects extends DimensionSpecialEffects {
    private CosmicSkyEffects(){super(Float.NaN,true,DimensionSpecialEffects.SkyType.END,false,false);}
    public static void register(RegisterDimensionSpecialEffectsEvent e){
        e.register(ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID,"realm_of_the_cosmic"),new CosmicSkyEffects());
    }
    @Override public Vec3 getBrightnessDependentFogColor(Vec3 old,float brightness){return new Vec3(.025,.035,.072);}
    @Override public boolean isFoggyAt(int x,int y){return false;}
    @Override public boolean renderClouds(ClientLevel level,int ticks,float partialTick,PoseStack stack,double cx,double cy,double cz,Matrix4f view,Matrix4f projection){return true;}
}
