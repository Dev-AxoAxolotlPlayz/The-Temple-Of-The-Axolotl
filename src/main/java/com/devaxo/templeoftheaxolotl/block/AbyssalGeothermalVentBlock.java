package com.devaxo.templeoftheaxolotl.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.ParticleOptions;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.JsonOps;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Physical hydrothermal vent block: upper vents bubble; deep vents glow. */
public final class AbyssalGeothermalVentBlock extends Block {
    public AbyssalGeothermalVentBlock(Properties props) {super(props);}
    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!level.getFluidState(pos.above()).is(FluidTags.WATER)) return;
        boolean upper = pos.getY() >= 110;
        // The future geyser family comes from Vanilla Backport, under minecraft:.
        // Registry lookups avoid classloading ParticleTypes constants absent on 1.21.1.
        if (!upper) {
            spawnBackported(level,pos,random,"geyser",random.nextInt(8)==0);
            spawnBackported(level,pos,random,"geyser_base",random.nextInt(4)==0);
            spawnBackported(level,pos,random,"geyser_plume",true);
            spawnBackported(level,pos,random,"geyser_poof",random.nextInt(7)==0);
        } else for(int i=0;i<3;i++) {
            level.addParticle(ParticleTypes.BUBBLE,
                    pos.getX()+.25+random.nextDouble()*.5,pos.getY()+1.05+random.nextDouble()*.4,
                    pos.getZ()+.25+random.nextDouble()*.5,
                    (random.nextDouble()-.5)*.025,.035+random.nextDouble()*.055,
                    (random.nextDouble()-.5)*.025);
        }
    }
    private static final Map<String, java.util.Optional<ParticleOptions>> BACKPORT_PARTICLES =
            new ConcurrentHashMap<>();

    /** Backported Chaos Cubed geysers are parameterized particle options,
     * not necessarily SimpleParticleType. Resolve their actual registered
     * codecs once and provide the documented water_blocks payload, avoiding
     * a compile-time dependency on Vanilla Backport implementation classes.
     */
    private static java.util.Optional<ParticleOptions> resolveBackport(String id) {
        var key=ResourceLocation.withDefaultNamespace(id);
        var registered=BuiltInRegistries.PARTICLE_TYPE.getOptional(key);
        if(registered.isEmpty())return java.util.Optional.empty();
        var type=registered.get();
        if(type instanceof SimpleParticleType simple)return java.util.Optional.of(simple);
        try {
            // Reflect the codec method to accept either MapCodec or Codec
            // signatures across Vanilla Backport's supported MC revisions.
            Object model=type.getClass().getMethod("codec").invoke(type);
            JsonObject data=new JsonObject();
            data.addProperty("water_blocks",1);
            Object result=null;
            if(model instanceof MapCodec<?> mapped)
                result=mapped.codec().parse(JsonOps.INSTANCE,data).result().orElse(null);
            else if(model instanceof Codec<?> codec)
                result=codec.parse(JsonOps.INSTANCE,data).result().orElse(null);
            // Some backports name their geyser options field differently.
            // A failed decode is nonfatal and never substitutes a fake beam.
            return result instanceof ParticleOptions options ? java.util.Optional.of(options)
                    : java.util.Optional.empty();
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return java.util.Optional.empty();
        }
    }
    private static void spawnBackported(Level level,BlockPos pos,RandomSource random,String id,boolean shouldSpawn) {
        if(!shouldSpawn)return;
        var options=BACKPORT_PARTICLES.computeIfAbsent(id,AbyssalGeothermalVentBlock::resolveBackport);
        if(options.isEmpty())return;
        level.addParticle(options.get(),pos.getX()+.2+random.nextDouble()*.6,
                pos.getY()+1.05+random.nextDouble()*.25,
                pos.getZ()+.2+random.nextDouble()*.6,0,.07+random.nextDouble()*.05,0);
    }
}
