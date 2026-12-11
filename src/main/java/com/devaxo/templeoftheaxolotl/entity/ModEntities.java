
package com.devaxo.templeoftheaxolotl.entity;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {

    // New Ethereal Abyss wildlife; one entity type for each GeckoLib rig.

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(
                    Registries.ENTITY_TYPE,
                    TempleOfTheAxolotl.MODID
            );

    public static final DeferredHolder<EntityType<?>, EntityType<EldritchSeaMineEntity>> ELDRITCH_SEA_MINE =
            ENTITY_TYPES.register("eldritch_sea_mine", () -> EntityType.Builder.of(EldritchSeaMineEntity::new, MobCategory.MISC)
                    .sized(1.0F,1.0F).clientTrackingRange(20).updateInterval(1).build("eldritch_sea_mine"));
    public static final DeferredHolder<EntityType<?>, EntityType<AttackTentacleEntity>> ATTACK_TENTACLE =
            ENTITY_TYPES.register("attack_tentacle", () -> EntityType.Builder.of(AttackTentacleEntity::new, MobCategory.MONSTER)
                    .sized(1.6F, 7.5F).clientTrackingRange(24).updateInterval(1).build("attack_tentacle"));

    public static final DeferredHolder<EntityType<?>, EntityType<AxoCthuluEntity>> AXOCTHULU =
            ENTITY_TYPES.register("axocthulu", () -> EntityType.Builder.of(AxoCthuluEntity::new, MobCategory.MONSTER)
                    .sized(15.0F, 15.0F).clientTrackingRange(32).updateInterval(1).build("axocthulu"));

    public static final DeferredHolder<EntityType<?>, EntityType<WaifuAxoluthuEntity>> WAIFU_AXOLUTHU =
            ENTITY_TYPES.register("waifu_axoluthu", () -> EntityType.Builder
                    .of(WaifuAxoluthuEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F).clientTrackingRange(16).updateInterval(2)
                    .build("waifu_axoluthu"));

    public static final DeferredHolder<EntityType<?>, EntityType<MegolotlEntity>> MEGOLOTL =
            ENTITY_TYPES.register("megolotl", () -> EntityType.Builder.of(MegolotlEntity::new, MobCategory.WATER_CREATURE)
                    .sized(19.8F, 11.3F).clientTrackingRange(32).build("megolotl"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssalJellyfishEntity>> ABYSSAL_JELLYFISH =
            ENTITY_TYPES.register("abyssal_jellyfish", () -> EntityType.Builder.of(AbyssalJellyfishEntity::new, MobCategory.WATER_AMBIENT)
                    .sized(4.7F, 5.5F).clientTrackingRange(20).build("abyssal_jellyfish"));

    public static final DeferredHolder<EntityType<?>, EntityType<AxobloopEntity>> AXOBLOOP =
            ENTITY_TYPES.register("axobloop", () -> EntityType.Builder.of(AxobloopEntity::new, MobCategory.WATER_AMBIENT)
                    .sized(55.0F, 19.0F).clientTrackingRange(32).build("axobloop"));

    public static final DeferredHolder<EntityType<?>, EntityType<GhostfishEntity>> GHOSTFISH =
            ENTITY_TYPES.register("ghostfish", () -> EntityType.Builder.of(GhostfishEntity::new, MobCategory.WATER_AMBIENT)
                    .sized(10.5F, 1.8F).clientTrackingRange(20).build("ghostfish"));

    public static final DeferredHolder<EntityType<?>, EntityType<AbyssalAnglerEntity>> ABYSSAL_ANGLER =
            ENTITY_TYPES.register("abyssal_angler", () -> EntityType.Builder.of(AbyssalAnglerEntity::new, MobCategory.WATER_AMBIENT)
                    .sized(16.0F, 8.0F).clientTrackingRange(24).build("abyssal_angler"));

    public static final DeferredHolder<EntityType<?>, EntityType<AbyssalAxolotlEntity>> ABYSSAL_AXOLOTL =
            ENTITY_TYPES.register("abyssal_axolotl", () -> EntityType.Builder.of(AbyssalAxolotlEntity::new, MobCategory.CREATURE)
                    .sized(1.0f, 0.8f).clientTrackingRange(10).build("abyssal_axolotl"));

    public static final DeferredHolder<EntityType<?>,EntityType<AbyssalAxolotlEntity>> SPECTROLOTL=ENTITY_TYPES.register("spectrolotl",()->EntityType.Builder.of(AbyssalAxolotlEntity::new,MobCategory.CREATURE).sized(.448f,.36f).clientTrackingRange(10).build("spectrolotl"));
    public static final DeferredHolder<EntityType<?>,EntityType<AxoleviathanEntity>> AXOLEVIATHAN=ENTITY_TYPES.register("axoleviathan",()->EntityType.Builder.of(AxoleviathanEntity::new,MobCategory.MONSTER).sized(3f,3f).clientTrackingRange(20).build("axoleviathan"));
    public static final DeferredHolder<EntityType<?>, EntityType<Shorkolotl100Entity>> SHORKOLOTL_100 =
            ENTITY_TYPES.register("shorkolotl_100", () -> EntityType.Builder
                    .of(Shorkolotl100Entity::new, MobCategory.MISC)
                    .sized(3.3F, 2.8F).clientTrackingRange(10).updateInterval(1)
                    .build("shorkolotl_100"));

    public static final DeferredHolder<EntityType<?>, EntityType<AxokrakenEntity>> AXOKRAKEN = ENTITY_TYPES.register("axokraken", () -> EntityType.Builder.of(AxokrakenEntity::new, MobCategory.MONSTER).sized(3.0F, 2.5F).clientTrackingRange(20).build("axokraken"));

    public static final DeferredHolder<EntityType<?>,EntityType<AtlanteanMerolotlEntity>> ATLANTEAN_MEROLOTL =
            ENTITY_TYPES.register("atlantean_merolotl", () -> EntityType.Builder.of(
                    AtlanteanMerolotlEntity::new,MobCategory.CREATURE)
                    .sized(.6f,1.95f).clientTrackingRange(16).build("atlantean_merolotl"));

    public static final DeferredHolder<EntityType<?>, EntityType<MerolotlEntity>> MEROLOTL = ENTITY_TYPES.register(
            "merolotl", () -> EntityType.Builder.of(MerolotlEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.95F).build("merolotl")
    );

    public static final DeferredHolder<EntityType<?>, EntityType<AxolotlAbsoluteEntity>>
            AXOLOTL_ABSOLUTE = ENTITY_TYPES.register(
            "axolotl_above_all",
            () -> EntityType.Builder.of(
                    AxolotlAbsoluteEntity::new,
                    MobCategory.CREATURE
            ).sized(1.3F, 1.25F).build("axolotl_above_all")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<AxolotlAllfatherEntity>> AXOLOTL_ALLFATHER =
            ENTITY_TYPES.register("axolotl_allfather", () -> EntityType.Builder.of(
                    AxolotlAllfatherEntity::new, MobCategory.CREATURE)
                    .sized(AxolotlAllfatherEntity.BODY_HITBOX_WIDTH, AxolotlAllfatherEntity.HEAD_HITBOX_HEIGHT)
                    .clientTrackingRange(20).updateInterval(1)
                    .build("axolotl_allfather"));
    public static final DeferredHolder<EntityType<?>, EntityType<ClucklesEntity>> CLUCKLES = ENTITY_TYPES.register(
        "cluckles", () -> EntityType.Builder.of(ClucklesEntity::new, MobCategory.CREATURE).sized(0.65F, 0.95F).build("cluckles")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<BossWrathEntity>> BOSS_WRATH = ENTITY_TYPES.register(
        "boss_wrath", () -> EntityType.Builder.of(BossWrathEntity::new, MobCategory.MONSTER)
                .sized(3.0F, 1.5F).fireImmune().build("boss_wrath")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<WrathHeadHitbox>> WRATH_HEAD_HITBOX = ENTITY_TYPES.register(
        "wrath_head_hitbox", () -> EntityType.Builder.of(WrathHeadHitbox::new, MobCategory.MISC)
                .sized(3.0F, 2.5F).clientTrackingRange(8).updateInterval(1).build("wrath_head_hitbox")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<TameableWrathEntity>> TAMEABLE_WRATH = ENTITY_TYPES.register(
        "tameable_wrath", () -> EntityType.Builder.of(TameableWrathEntity::new, MobCategory.CREATURE).sized(1.3F, 1.25F).build("tameable_wrath")
    );


    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> BARREL_AMPHIPOD =
            ENTITY_TYPES.register("barrel_amphipod", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.BARREL_AMPHIPOD),
                            AbyssBestiarySpecies.BARREL_AMPHIPOD.category)
                    .sized(AbyssBestiarySpecies.BARREL_AMPHIPOD.hitboxWidth(), AbyssBestiarySpecies.BARREL_AMPHIPOD.hitboxHeight())
                    .clientTrackingRange(24).build("barrel_amphipod"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> BIGFIN_SQUID =
            ENTITY_TYPES.register("bigfin_squid", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.BIGFIN_SQUID),
                            AbyssBestiarySpecies.BIGFIN_SQUID.category)
                    .sized(AbyssBestiarySpecies.BIGFIN_SQUID.hitboxWidth(), AbyssBestiarySpecies.BIGFIN_SQUID.hitboxHeight())
                    .clientTrackingRange(24).build("bigfin_squid"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> CETUS =
            ENTITY_TYPES.register("cetus", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.CETUS),
                            AbyssBestiarySpecies.CETUS.category)
                    .sized(AbyssBestiarySpecies.CETUS.hitboxWidth(), AbyssBestiarySpecies.CETUS.hitboxHeight())
                    .clientTrackingRange(24).build("cetus"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> DEEP_SEA_LIZARDFISH =
            ENTITY_TYPES.register("deep_sea_lizardfish", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.DEEP_SEA_LIZARDFISH),
                            AbyssBestiarySpecies.DEEP_SEA_LIZARDFISH.category)
                    .sized(AbyssBestiarySpecies.DEEP_SEA_LIZARDFISH.hitboxWidth(), AbyssBestiarySpecies.DEEP_SEA_LIZARDFISH.hitboxHeight())
                    .clientTrackingRange(24).build("deep_sea_lizardfish"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> GIANT_BASKET_STAR =
            ENTITY_TYPES.register("giant_basket_star", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.GIANT_BASKET_STAR),
                            AbyssBestiarySpecies.GIANT_BASKET_STAR.category)
                    .sized(AbyssBestiarySpecies.GIANT_BASKET_STAR.hitboxWidth(), AbyssBestiarySpecies.GIANT_BASKET_STAR.hitboxHeight())
                    .clientTrackingRange(24).build("giant_basket_star"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> GIANT_ISOPOD =
            ENTITY_TYPES.register("giant_isopod", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.GIANT_ISOPOD),
                            AbyssBestiarySpecies.GIANT_ISOPOD.category)
                    .sized(AbyssBestiarySpecies.GIANT_ISOPOD.hitboxWidth(), AbyssBestiarySpecies.GIANT_ISOPOD.hitboxHeight())
                    .clientTrackingRange(24).build("giant_isopod"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> GIANT_OARFISH =
            ENTITY_TYPES.register("giant_oarfish", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.GIANT_OARFISH),
                            AbyssBestiarySpecies.GIANT_OARFISH.category)
                    .sized(AbyssBestiarySpecies.GIANT_OARFISH.hitboxWidth(), AbyssBestiarySpecies.GIANT_OARFISH.hitboxHeight())
                    .clientTrackingRange(24).build("giant_oarfish"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> GLOWING_SUCKER_OCTOPUS =
            ENTITY_TYPES.register("glowing_sucker_octopus", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.GLOWING_SUCKER_OCTOPUS),
                            AbyssBestiarySpecies.GLOWING_SUCKER_OCTOPUS.category)
                    .sized(AbyssBestiarySpecies.GLOWING_SUCKER_OCTOPUS.hitboxWidth(), AbyssBestiarySpecies.GLOWING_SUCKER_OCTOPUS.hitboxHeight())
                    .clientTrackingRange(24).build("glowing_sucker_octopus"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> JORMUNGANDR =
            ENTITY_TYPES.register("jormungandr", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.JORMUNGANDR),
                            AbyssBestiarySpecies.JORMUNGANDR.category)
                    .sized(AbyssBestiarySpecies.JORMUNGANDR.hitboxWidth(), AbyssBestiarySpecies.JORMUNGANDR.hitboxHeight())
                    .clientTrackingRange(24).build("jormungandr"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> LEEDSICHTHYS =
            ENTITY_TYPES.register("leedsichthys", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.LEEDSICHTHYS),
                            AbyssBestiarySpecies.LEEDSICHTHYS.category)
                    .sized(AbyssBestiarySpecies.LEEDSICHTHYS.hitboxWidth(), AbyssBestiarySpecies.LEEDSICHTHYS.hitboxHeight())
                    .clientTrackingRange(24).build("leedsichthys"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> LUSCA =
            ENTITY_TYPES.register("lusca", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.LUSCA),
                            AbyssBestiarySpecies.LUSCA.category)
                    .sized(AbyssBestiarySpecies.LUSCA.hitboxWidth(), AbyssBestiarySpecies.LUSCA.hitboxHeight())
                    .clientTrackingRange(24).build("lusca"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> PACIFIC_BLACKDRAGON =
            ENTITY_TYPES.register("pacific_blackdragon", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.PACIFIC_BLACKDRAGON),
                            AbyssBestiarySpecies.PACIFIC_BLACKDRAGON.category)
                    .sized(AbyssBestiarySpecies.PACIFIC_BLACKDRAGON.hitboxWidth(), AbyssBestiarySpecies.PACIFIC_BLACKDRAGON.hitboxHeight())
                    .clientTrackingRange(24).build("pacific_blackdragon"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> PACIFIC_VIPERFISH =
            ENTITY_TYPES.register("pacific_viperfish", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.PACIFIC_VIPERFISH),
                            AbyssBestiarySpecies.PACIFIC_VIPERFISH.category)
                    .sized(AbyssBestiarySpecies.PACIFIC_VIPERFISH.hitboxWidth(), AbyssBestiarySpecies.PACIFIC_VIPERFISH.hitboxHeight())
                    .clientTrackingRange(24).build("pacific_viperfish"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> SAWTOOTH_EEL =
            ENTITY_TYPES.register("sawtooth_eel", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.SAWTOOTH_EEL),
                            AbyssBestiarySpecies.SAWTOOTH_EEL.category)
                    .sized(AbyssBestiarySpecies.SAWTOOTH_EEL.hitboxWidth(), AbyssBestiarySpecies.SAWTOOTH_EEL.hitboxHeight())
                    .clientTrackingRange(24).build("sawtooth_eel"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> SEVEN_ARM_OCTOPUS =
            ENTITY_TYPES.register("seven_arm_octopus", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.SEVEN_ARM_OCTOPUS),
                            AbyssBestiarySpecies.SEVEN_ARM_OCTOPUS.category)
                    .sized(AbyssBestiarySpecies.SEVEN_ARM_OCTOPUS.hitboxWidth(), AbyssBestiarySpecies.SEVEN_ARM_OCTOPUS.hitboxHeight())
                    .clientTrackingRange(24).build("seven_arm_octopus"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> SUPERGIANT_AMPHIPOD =
            ENTITY_TYPES.register("supergiant_amphipod", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.SUPERGIANT_AMPHIPOD),
                            AbyssBestiarySpecies.SUPERGIANT_AMPHIPOD.category)
                    .sized(AbyssBestiarySpecies.SUPERGIANT_AMPHIPOD.hitboxWidth(), AbyssBestiarySpecies.SUPERGIANT_AMPHIPOD.hitboxHeight())
                    .clientTrackingRange(24).build("supergiant_amphipod"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> VAMPIRE_SQUID =
            ENTITY_TYPES.register("vampire_squid", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.VAMPIRE_SQUID),
                            AbyssBestiarySpecies.VAMPIRE_SQUID.category)
                    .sized(AbyssBestiarySpecies.VAMPIRE_SQUID.hitboxWidth(), AbyssBestiarySpecies.VAMPIRE_SQUID.hitboxHeight())
                    .clientTrackingRange(24).build("vampire_squid"));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssBestiaryEntity>> YETI_CRAB =
            ENTITY_TYPES.register("yeti_crab", () -> EntityType.Builder
                    .<AbyssBestiaryEntity>of((type, level) -> new AbyssBestiaryEntity(type, level, AbyssBestiarySpecies.YETI_CRAB),
                            AbyssBestiarySpecies.YETI_CRAB.category)
                    .sized(AbyssBestiarySpecies.YETI_CRAB.hitboxWidth(), AbyssBestiarySpecies.YETI_CRAB.hitboxHeight())
                    .clientTrackingRange(24).build("yeti_crab"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.devaxo.templeoftheaxolotl.underworld.CharonEntity>> CHARON=ENTITY_TYPES.register("charon",()->EntityType.Builder.of(com.devaxo.templeoftheaxolotl.underworld.CharonEntity::new,MobCategory.MISC).sized(1.1F,4.0F).clientTrackingRange(12).noSave().build("charon"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.devaxo.templeoftheaxolotl.underworld.CharonFerryEntity>> CHARON_FERRY=ENTITY_TYPES.register("charon_ferry",()->EntityType.Builder.of(com.devaxo.templeoftheaxolotl.underworld.CharonFerryEntity::new,MobCategory.MISC).sized(2.2F,.8F).clientTrackingRange(12).updateInterval(1).noSave().build("charon_ferry"));
}

