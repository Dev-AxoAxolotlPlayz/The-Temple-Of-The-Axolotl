package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ReefBlockEntities {
    private ReefBlockEntities() {}
    public static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TempleOfTheAxolotl.MODID);
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<com.devaxo.templeoftheaxolotl.block.CoralFaunaBlockEntity>> CORAL_FAUNA =
            TYPES.register("coral_fauna",() -> BlockEntityType.Builder.of(com.devaxo.templeoftheaxolotl.block.CoralFaunaBlockEntity::new,
                    com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks.SMALL_CORAL_FLORA.get(),
                    com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks.MEDIUM_CORAL_FAUNA.get(),
                    com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks.LARGE_CORAL_FAUNA.get(),
                    com.devaxo.templeoftheaxolotl.cosmic.CosmicFloraBlocks.SMALL_LUNAR_CORAL.get(),
                    com.devaxo.templeoftheaxolotl.cosmic.CosmicFloraBlocks.MEDIUM_LUNAR_CORAL.get(),
                    com.devaxo.templeoftheaxolotl.cosmic.CosmicFloraBlocks.LARGE_LUNAR_CORAL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<com.devaxo.templeoftheaxolotl.celestial.CelestialTableEntity>> CELESTIAL_TABLE =
            TYPES.register("celestial_table", () -> BlockEntityType.Builder.of(
                    com.devaxo.templeoftheaxolotl.celestial.CelestialTableEntity::new,
                    ModBlocks.CELESTIAL_TABLE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<StarryPedestalEntity>> STARRY_PEDESTAL =
            TYPES.register("starry_pedestal", () -> BlockEntityType.Builder.of(StarryPedestalEntity::new,
                    ModBlocks.STARRY_PEDESTAL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<AquariumBlockEntity>> AQUARIUM_BLOCK =
            TYPES.register("aquarium_block", () -> BlockEntityType.Builder.of(AquariumBlockEntity::new,
                    ModBlocks.AQUARIUM_BLOCK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<AquariumCableBlockEntity>> AQUARIUM_CABLE =
            TYPES.register("aquarium_cable", () -> BlockEntityType.Builder.of(AquariumCableBlockEntity::new,ModBlocks.AQUARIUM_CABLE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<CelestialGrindstoneEntity>> CELESTIAL_GRINDSTONE =
            TYPES.register("celestial_grindstone", () -> BlockEntityType.Builder.of(CelestialGrindstoneEntity::new,ModBlocks.CELESTIAL_GRINDSTONE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OowooConduitBlockEntity>> CONDUIT = TYPES.register("oowoo_conduit", () -> BlockEntityType.Builder.of(OowooConduitBlockEntity::new, ModBlocks.OOWOO_CONDUIT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DivineClusterBlockEntity>> DIVINE_CLUSTER = TYPES.register("divine_cluster", () -> BlockEntityType.Builder.of(DivineClusterBlockEntity::new, ModBlocks.DIVINE_CLUSTER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoralReefBlockEntity>> REEF = TYPES.register("coral_reef", () -> BlockEntityType.Builder.of(CoralReefBlockEntity::new, ModBlocks.CORAL_REEF.get()).build(null));
}
