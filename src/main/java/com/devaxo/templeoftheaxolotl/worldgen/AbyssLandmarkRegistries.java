package com.devaxo.templeoftheaxolotl.worldgen;
import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
public final class AbyssLandmarkRegistries {
    private AbyssLandmarkRegistries(){}
    public static final DeferredRegister<StructureType<?>> STRUCTURES =
         DeferredRegister.create(Registries.STRUCTURE_TYPE,TempleOfTheAxolotl.MODID);
    public static final DeferredRegister<StructurePieceType> PIECES =
         DeferredRegister.create(Registries.STRUCTURE_PIECE,TempleOfTheAxolotl.MODID);
    public static final DeferredHolder<StructureType<?>,StructureType<AbyssLandmarkStructure>> GALLEON =
         STRUCTURES.register("galleon_wreck",()->()->AbyssLandmarkStructure.GALLEON_CODEC);
    public static final DeferredHolder<StructureType<?>,StructureType<AbyssLandmarkStructure>> SUBMARINE =
         STRUCTURES.register("submarine_wreck",()->()->AbyssLandmarkStructure.SUBMARINE_CODEC);
    public static final DeferredHolder<StructureType<?>,StructureType<AbyssLandmarkStructure>> TREEDOME =
         STRUCTURES.register("sandy_treedome",()->()->AbyssLandmarkStructure.TREEDOME_CODEC);
    public static final DeferredHolder<StructurePieceType,StructurePieceType> PIECE =
         PIECES.register("abyss_landmark_piece",()->(context,tag)->new AbyssLandmarkPiece(tag));
}
