package com.devaxo.templeoftheaxolotl.cosmic;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
public final class CosmicParticles {
    public static final DeferredRegister<ParticleType<?>> TYPES=DeferredRegister.create(Registries.PARTICLE_TYPE,"temple_of_the_axolotl");
    public static final DeferredHolder<ParticleType<?>,SimpleParticleType> LUNAR_MOTH=TYPES.register("lunar_moth",()->new SimpleParticleType(false));
    private CosmicParticles(){}
}
