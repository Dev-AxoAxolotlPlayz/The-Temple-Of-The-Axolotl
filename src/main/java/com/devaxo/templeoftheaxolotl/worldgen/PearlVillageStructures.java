package com.devaxo.templeoftheaxolotl.worldgen;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** True registered vanilla structure types; /locate uses their worldgen starts. */
public final class PearlVillageStructures {
    private PearlVillageStructures(){}
    public static final DeferredRegister<StructureType<?>> STRUCTURES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE,TempleOfTheAxolotl.MODID);
    public static final DeferredHolder<StructureType<?>,StructureType<PearlVillageStructure>> MEROLOTL =
            STRUCTURES.register("merolotl_village",()->()->PearlVillageStructure.MEROLOTL_CODEC);
    public static final DeferredHolder<StructureType<?>,StructureType<PearlVillageStructure>> ATLANTEAN =
            STRUCTURES.register("atlantean_village",()->()->PearlVillageStructure.ATLANTEAN_CODEC);
    public static final DeferredHolder<StructureType<?>,StructureType<PearlVillageStructure>> RUINS =
            STRUCTURES.register("merolotl_ruins",()->()->PearlVillageStructure.RUINS_CODEC);
}
