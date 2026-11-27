package com.devaxo.templeoftheaxolotl.entity;

import net.minecraft.world.entity.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import java.util.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

/** First-stage AxoCthulu: free-floating aquatic boss model, no encounter AI yet. */
public class AxoCthuluEntity extends PathfinderMob implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private Vec3 swimTarget;
    private int targetTicks;
    // 0..3 mob waves; 4 = crimson transition; 5 = final battle.
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> SYNC_STAGE =
            net.minecraft.network.syncher.SynchedEntityData.defineId(AxoCthuluEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.INT);
    // Late-join clients read the actual server cinematic progress, not a local timer.
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> SYNC_WAVE_MOB_COUNT =
            net.minecraft.network.syncher.SynchedEntityData.defineId(AxoCthuluEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.INT);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> SYNC_SHIELD_READY =
            net.minecraft.network.syncher.SynchedEntityData.defineId(AxoCthuluEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    // Server-authoritative instant cavitation strike; short client-side afterimage.
    private static final net.minecraft.network.syncher.EntityDataAccessor<Float> SYNC_CAVITATION_X =
            net.minecraft.network.syncher.SynchedEntityData.defineId(AxoCthuluEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.FLOAT);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Float> SYNC_CAVITATION_Y =
            net.minecraft.network.syncher.SynchedEntityData.defineId(AxoCthuluEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.FLOAT);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Float> SYNC_CAVITATION_Z =
            net.minecraft.network.syncher.SynchedEntityData.defineId(AxoCthuluEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.FLOAT);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> SYNC_CAVITATION_BURST =
            net.minecraft.network.syncher.SynchedEntityData.defineId(AxoCthuluEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.INT);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> SYNC_AWAKENING_TICKS =
            net.minecraft.network.syncher.SynchedEntityData.defineId(AxoCthuluEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.INT);
    @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SYNC_STAGE, 0);
        builder.define(SYNC_AWAKENING_TICKS, 0);
        builder.define(SYNC_WAVE_MOB_COUNT, 0);
        builder.define(SYNC_SHIELD_READY, false);
        builder.define(SYNC_CAVITATION_X, 0.0f);
        builder.define(SYNC_CAVITATION_Y, 0.0f);
        builder.define(SYNC_CAVITATION_Z, 0.0f);
        builder.define(SYNC_CAVITATION_BURST, 0);
    }
    private int encounterStage;
    // Each of the four shield phases still requires all 20 roster kills, but
    // no more than ten living wave mobs are present at the same time.
    private static final int MOB_WAVE_TOTAL = 20;
    private static final int ACTIVE_WAVE_CAP = 10;
    private int waveSpawned; // total successfully spawned this phase; persisted across refills
    private int waveStep; // 0 fill first ten, 1 replenish/clear mobs, 4 spawn tentacles, 2 clear tentacles, 3 shield strike
    private int awakeningTicks;
    private final Set<UUID> summoned = new HashSet<>();
    public void forgetSummon(UUID id) { summoned.remove(id); overgrowth.remove(id); if (id.equals(phaseGuard)) phaseGuard = null; }
    // Deliberately no ServerBossEvent. The client renders one entity-UUID-bound
    // boss overlay from the actual tracked AxoCthulu entity and synced health.
    // Sending a second vanilla BossEvent here was the original duplicate HUD bug.

    private boolean encounterStarted;
    private int encounterCooldown;
    // Final-phase laser: 40 ticks warning, then one server-authoritative hit.
    private int laserCooldown = 100;
    private int laserCharge;
    // Separate telegraphed close-range pressure attack; never during Awakening.
    private int crimsonPulseCooldown = 180;
    private int crimsonPulseCharge;
    private UUID laserTarget;
    private int overgrowthCooldown = 180;
    private final Set<UUID> overgrowth = new HashSet<>();
    // Phase V vulnerability is gated ONLY by the single add left at the last hit.
    // Shield-ring tentacles and offensive overgrowth never gate boss health.
    private UUID phaseGuard;
    private int arenaAttackCooldown = 110;
    private int arenaAttackCharge;
    private int arenaAttackKind;
    private int cavitationBurstTicks;
    private Vec3 arenaAttackAim = Vec3.ZERO;
    private int seaMineCooldown = 160;
    private final java.util.List<Vec3> seaMines = new java.util.ArrayList<>();
    private static final double MINE_BLAST_RADIUS = 2.0;
    private static final float MINE_DAMAGE_HP = 25.0f;
    // Exact 36 HP magic damage inherited from the removed Orbital Depth Charge.
    private static final float CAVITATION_MAGIC_DAMAGE_HP = 36.0f;


    /** Multiplayer-safe HUD data: this is the boss's one tracked entity. */
    public int getHudRemainingMobs() { return entityData.get(SYNC_WAVE_MOB_COUNT); }
    public boolean isShieldStrikeReady() { return entityData.get(SYNC_SHIELD_READY); }
    public int cavitationBurstTicks() { return entityData.get(SYNC_CAVITATION_BURST); }
    public Vec3 cavitationBurstPosition() { return new Vec3(entityData.get(SYNC_CAVITATION_X),
            entityData.get(SYNC_CAVITATION_Y), entityData.get(SYNC_CAVITATION_Z)); }
    private void updateHudData(ServerLevel server) {
        int mobs=0;
        if (encounterStage < 4) {
            for (UUID id:summoned) {
                Entity e=server.getEntity(id);
                // An unloaded enemy still occupies a slot and still counts.
                if(e==null || (e.isAlive() && !(e instanceof AttackTentacleEntity))) mobs++;
            }
            // Show the complete remaining roster, not merely the ten visible enemies.
            if(waveStep==0 || waveStep==1)
                mobs+=Math.max(0,MOB_WAVE_TOTAL-waveSpawned);
        } else if(encounterStage==5 && phaseGuard!=null) mobs=1;
        if(entityData.get(SYNC_WAVE_MOB_COUNT)!=mobs) entityData.set(SYNC_WAVE_MOB_COUNT,mobs);
        boolean ready=encounterStage<4 && waveStep==3;
        if(entityData.get(SYNC_SHIELD_READY)!=ready) entityData.set(SYNC_SHIELD_READY,ready);
    }
    public int getEncounterStage() { return entityData.get(SYNC_STAGE); }
    public int getAwakeningTicks() { return entityData.get(SYNC_AWAKENING_TICKS); }
    public int getWaveStep() { return waveStep; }
    public void beginEncounter() {
        if (!level().isClientSide && !encounterStarted) {
            encounterStarted = true;
            encounterStage = 0;
            waveStep = 0;
            encounterCooldown = 20;
        }
    }
    private boolean cosmicHit(DamageSource source) {
        Entity direct = source.getDirectEntity();
        if (direct instanceof net.minecraft.world.entity.projectile.ThrownTrident thrown) {
            return ((com.devaxo.templeoftheaxolotl.mixin.AxoliteArrowStackAccessor) thrown)
                    .tota$pickupStack().is(com.devaxo.templeoftheaxolotl.item.ModItems.COSMIC_TRIDENT.get());
        }
        return source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)
                && !com.devaxo.templeoftheaxolotl.combat.SiphonEvents.isSecondaryDamage()
                && direct instanceof net.minecraft.world.entity.player.Player player
                && player.getMainHandItem().is(com.devaxo.templeoftheaxolotl.item.ModItems.COSMIC_TRIDENT.get());
    }
    @Override public boolean hurt(DamageSource source, float amount) {
        // Administrative /kill uses GENERIC_KILL in 1.21.1. Never treat it as
        // a legitimate Cosmic-Trident victory or grant an Eye of the Abyss.
        if (source.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL)) {
            if (!level().isClientSide) {
                eyeRewarded = true;
                if (level() instanceof ServerLevel server) {
                    if (com.devaxo.templeoftheaxolotl.world.EldritchEncounter.arena(server))
                        com.devaxo.templeoftheaxolotl.world.EldritchEncounter.get(server).administrativeRemove(getUUID());
                    for (UUID id : summoned) { Entity entity = server.getEntity(id); if (entity != null) entity.discard(); }
                    for (UUID id : overgrowth) { Entity entity = server.getEntity(id); if (entity != null) entity.discard(); }
                    summoned.clear(); overgrowth.clear(); seaMines.clear();discardAllMines(server);
                }
                discard();
            }
            return true;
        }
        if (!cosmicHit(source)) return false;
        if (encounterStage < 4) {
            return strikeShield(source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.ThrownTrident thrown
                    ? ((com.devaxo.templeoftheaxolotl.mixin.AxoliteArrowStackAccessor) thrown).tota$pickupStack()
                    : ((net.minecraft.world.entity.player.Player)source.getDirectEntity()).getMainHandItem());
        }
        if (encounterStage != 5 || phaseGuard != null) return false;
        // Damage is applied before an add is summoned. Never reapply or fake
        // hits while immunity is active; the guard is not a tentacle.
        boolean damaged = super.hurt(source, Math.min(24.0F, amount));
        if (damaged && isAlive() && level() instanceof ServerLevel server)
            beginGuardCycle(server);
        return damaged;
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("EldritchStarted", encounterStarted);
        tag.putBoolean("EldritchEyeRewarded", eyeRewarded);
        tag.putInt("EldritchStage", encounterStage);
        tag.putInt("EldritchStep", waveStep);
        tag.putInt("EldritchWaveSpawned", waveSpawned);
        tag.putInt("EldritchPoolVersion", 1);
        tag.putInt("EldritchAwakening", awakeningTicks);
        tag.putUUID("EldritchInstance", getUUID());
        tag.putInt("EldritchCooldown", encounterCooldown);
        tag.putInt("EldritchLaserCooldown", laserCooldown);
        tag.putInt("EldritchLaserCharge", laserCharge);
        tag.putInt("EldritchPulseCooldown", crimsonPulseCooldown);
        tag.putInt("EldritchPulseCharge", crimsonPulseCharge);
        tag.putInt("EldritchOvergrowthCooldown", overgrowthCooldown);
        if (phaseGuard != null) tag.putUUID("EldritchPhaseGuard", phaseGuard);
        tag.putInt("EldritchArenaAttackCooldown", arenaAttackCooldown);
        tag.putInt("EldritchArenaAttackCharge", arenaAttackCharge);
        tag.putInt("EldritchArenaAttackKind", arenaAttackKind);
        tag.putDouble("EldritchAttackX", arenaAttackAim.x);
        tag.putDouble("EldritchAttackY", arenaAttackAim.y);
        tag.putDouble("EldritchAttackZ", arenaAttackAim.z);
        tag.putInt("EldritchMineCooldown", seaMineCooldown);
        net.minecraft.nbt.ListTag mineData = new net.minecraft.nbt.ListTag();
        for (Vec3 at : seaMines) { CompoundTag m = new CompoundTag();
            m.putDouble("X", at.x); m.putDouble("Y", at.y); m.putDouble("Z", at.z);
            mineData.add(m); }
        tag.put("EldritchSeaMines", mineData);
        if (laserTarget != null) tag.putUUID("EldritchLaserTarget", laserTarget);
        net.minecraft.nbt.ListTag growthIds = new net.minecraft.nbt.ListTag();
        for (UUID id : overgrowth) { CompoundTag e = new CompoundTag(); e.putUUID("Id", id); growthIds.add(e); }
        tag.put("EldritchOvergrowth", growthIds);
        net.minecraft.nbt.ListTag ids = new net.minecraft.nbt.ListTag();
        for (UUID uuid : summoned) { CompoundTag entry = new CompoundTag(); entry.putUUID("Id", uuid); ids.add(entry); }
        tag.put("EldritchSummons", ids);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        encounterStarted = tag.getBoolean("EldritchStarted");
        eyeRewarded = tag.getBoolean("EldritchEyeRewarded");
        encounterStage = tag.getInt("EldritchStage");
        entityData.set(SYNC_STAGE, encounterStage);
        waveStep = tag.getInt("EldritchStep");
        waveSpawned = tag.getInt("EldritchWaveSpawned");
        // Pre-pool saves reset this counter to zero immediately after spawning
        // all twenty enemies. Do not enqueue twenty extra mobs on load.
        if (tag.getInt("EldritchPoolVersion") < 1 && encounterStage < 4
                && waveStep == 1 && tag.contains("EldritchWaveSpawned"))
            waveSpawned = MOB_WAVE_TOTAL;
        awakeningTicks = tag.getInt("EldritchAwakening");
        entityData.set(SYNC_AWAKENING_TICKS, encounterStage == 4 ? Math.max(0, awakeningTicks) : 0);
        encounterCooldown = tag.getInt("EldritchCooldown");
        laserCooldown = tag.contains("EldritchLaserCooldown") ? tag.getInt("EldritchLaserCooldown") : 100;
        laserCharge = tag.getInt("EldritchLaserCharge");
        crimsonPulseCooldown = tag.contains("EldritchPulseCooldown") ? tag.getInt("EldritchPulseCooldown") : 180;
        crimsonPulseCharge = tag.getInt("EldritchPulseCharge");
        overgrowthCooldown = tag.contains("EldritchOvergrowthCooldown") ? tag.getInt("EldritchOvergrowthCooldown") : 180;
        phaseGuard = tag.hasUUID("EldritchPhaseGuard") ? tag.getUUID("EldritchPhaseGuard") : null;
        arenaAttackCooldown = tag.contains("EldritchArenaAttackCooldown") ? tag.getInt("EldritchArenaAttackCooldown") : 110;
        arenaAttackCharge = tag.getInt("EldritchArenaAttackCharge");
        arenaAttackKind = tag.getInt("EldritchArenaAttackKind");
        arenaAttackAim = new Vec3(tag.getDouble("EldritchAttackX"),tag.getDouble("EldritchAttackY"),tag.getDouble("EldritchAttackZ"));
        // A pre-patch saved orbital telegraph is obsolete; cancel it rather
        // than unexpectedly applying chunk damage after loading an older save.
        if (arenaAttackKind==3 && arenaAttackCharge>0) {
            arenaAttackCharge=0;
            arenaAttackCooldown=Math.max(arenaAttackCooldown,40);
        }
        seaMineCooldown = tag.contains("EldritchMineCooldown") ? tag.getInt("EldritchMineCooldown") : 160;
        seaMines.clear();
        var savedMines = tag.getList("EldritchSeaMines",10);
        for(int i=0;i<savedMines.size();i++){ var mine=savedMines.getCompound(i);
            seaMines.add(new Vec3(mine.getDouble("X"),mine.getDouble("Y"),mine.getDouble("Z"))); }
        laserTarget = tag.hasUUID("EldritchLaserTarget") ? tag.getUUID("EldritchLaserTarget") : null;
        overgrowth.clear();
        var growthIds = tag.getList("EldritchOvergrowth", 10);
        for (int i = 0; i < growthIds.size(); i++) {
            CompoundTag entry = growthIds.getCompound(i);
            if (entry.hasUUID("Id")) overgrowth.add(entry.getUUID("Id"));
        }
        if (encounterStage == 5) {
            var maxHealth = getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth != null) maxHealth.setBaseValue(240.0D);
        }
        summoned.clear();
        var ids = tag.getList("EldritchSummons", 10);
        for (int i = 0; i < ids.size(); i++) { CompoundTag entry = ids.getCompound(i); if (entry.hasUUID("Id")) summoned.add(entry.getUUID("Id")); }
        if (!tag.contains("EldritchWaveSpawned") && encounterStage<4 && waveStep==1 && summoned.isEmpty()) waveStep=0;
    }
    // Award the Eye exactly once, only for a legitimate completed final-phase kill.
    private boolean eyeRewarded;
    private void awardEye(DamageSource source) {
        if (eyeRewarded || encounterStage != 5 || !(level() instanceof ServerLevel server)) return;
        net.minecraft.world.entity.player.Player winner = source.getEntity() instanceof net.minecraft.world.entity.player.Player p ? p : null;
        if (!(winner instanceof net.minecraft.server.level.ServerPlayer player)) return;
        eyeRewarded = true;
        net.minecraft.world.item.ItemStack reward = new net.minecraft.world.item.ItemStack(
                com.devaxo.templeoftheaxolotl.item.ModItems.EYE_OF_THE_ABYSS.get());
        if (!player.getInventory().add(reward)) player.drop(reward, false);
        // Dominion records the victory; one copy per successful encounter.
        net.minecraft.world.item.ItemStack anthem = new net.minecraft.world.item.ItemStack(
                com.devaxo.templeoftheaxolotl.item.ModItems.DISC_DOMINION.get());
        if (!player.getInventory().add(anthem)) player.drop(anthem, false);
        server.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                getX(), getY(), getZ(), 120, 3.0, 3.0, 3.0, 0.15);
    }
    @Override public void die(DamageSource source) {
        if (level() instanceof ServerLevel s && com.devaxo.templeoftheaxolotl.world.EldritchEncounter.arena(s)) {
            if(com.devaxo.templeoftheaxolotl.world.EldritchEncounter.get(s).owns(getUUID())) { awardEye(source); com.devaxo.templeoftheaxolotl.world.EldritchEncounter.get(s).complete(getUUID(),s); }
        } else awardEye(source);
        if (level() instanceof ServerLevel server) {
            for (UUID id : summoned) {
                Entity add = server.getEntity(id);
                if (add != null && add.isAlive()) add.discard();
            }
            summoned.clear();
            for (UUID id : overgrowth) {
                Entity add = server.getEntity(id);
                if (add != null) add.discard();
            }
            overgrowth.clear();
            seaMines.clear();
            discardAllMines(server);
            phaseGuard = null;
        }
        super.die(source);
    }

    /**
     * Distribute each twenty-mob phase roster across the active pool
     * instead of grouping species at the start or end of the queue.
     * The ordering is deterministic, including across save/reload.
     */
    private static int waveMobKind(int[] counts, int slot) {
        int[] used = new int[counts.length];
        int chosen = 0;
        for (int step = 0; step <= slot; step++) {
            long highest = Long.MIN_VALUE;
            for (int kind = 0; kind < counts.length; kind++) {
                if (used[kind] >= counts[kind]) continue;
                long due = (long) counts[kind] * (step + 1) - (long) used[kind] * MOB_WAVE_TOTAL;
                if (due > highest) { highest = due; chosen = kind; }
            }
            used[chosen]++;
        }
        return chosen;
    }

    /**
     * Spawn a single wave mob per tick into a maximum ten-mob active pool.
     * Dead mobs free one slot, and the queue refills until all twenty roster
     * members have appeared. Tentacle shield waves retain their original size.
     * Spawn positions remain deterministic per wave and roster slot.
     */
    private record WaveEntry(EntityType<?> type, int count, double multiplier) {}

    /** Boss-only scaling; ordinary wildlife is unaffected.
     * Minimum 60 HP is applied BEFORE the listed wave multiplier.
     * SCALE changes both physical dimensions and vanilla/GeckoLib model size.
     */
    private static void applyWaveAttributes(Entity entity, double multiplier) {
        // Merolotls explicitly keep their existing health, size, and damage.
        if (entity instanceof MerolotlEntity) return;
        if (!(entity instanceof LivingEntity creature)) return;
        var health = creature.getAttribute(Attributes.MAX_HEALTH);
        var attack = creature.getAttribute(Attributes.ATTACK_DAMAGE);
        var scale = creature.getAttribute(Attributes.SCALE);

        // Axoleviathan's wave variant keeps the requested 75% nerf
        // against its wild 1024-HP / 20-attack baseline.
        // Phase V guards retain their established stats.
        boolean leviathan = entity instanceof AxoleviathanEntity;
        if (health != null) {
            double baseHp = leviathan ? 1024.0D * 0.25D : health.getBaseValue();
            health.setBaseValue(Math.max(60.0D, baseHp) * multiplier);
        }
        if (attack != null) {
            double baseDamage = leviathan ? 20.0D * 0.25D : attack.getBaseValue();
            // Wild Leedsichthys is passive (zero damage); boss-owned
            // Leedsichthys uses the existing 8 HP contact-damage baseline.
            if (entity instanceof AbyssBestiaryEntity beast
                    && beast.species() == AbyssBestiarySpecies.LEEDSICHTHYS) baseDamage = 8.0D;
            attack.setBaseValue(baseDamage * multiplier);
        }
        if (scale != null) scale.setBaseValue(scale.getBaseValue() * multiplier);
        entity.getPersistentData().putDouble("EldritchWaveMultiplier", multiplier);
        creature.setHealth(creature.getMaxHealth());
        creature.refreshDimensions();
    }

    private boolean spawnWave(ServerLevel server, boolean tentacles) {
        int wave = encounterStage;
        // 20 kills per phase, ten simultaneous summons maximum.
        // No Megolotls: their first arrival caused the longstanding Phase II hitch.
        // Each entry defines its own HP / physical size / damage multiplier.
        WaveEntry[] roster = switch (wave) {
            case 0 -> new WaveEntry[]{
                    new WaveEntry(ModEntities.MEROLOTL.get(), 16, 1.00D),
                    new WaveEntry(ModEntities.LUSCA.get(), 1, 1.00D),
                    new WaveEntry(ModEntities.CETUS.get(), 1, 1.00D),
                    new WaveEntry(ModEntities.JORMUNGANDR.get(), 1, 1.00D),
                    new WaveEntry(ModEntities.LEEDSICHTHYS.get(), 1, 1.00D)
            };
            case 1 -> new WaveEntry[]{
                    new WaveEntry(ModEntities.MEROLOTL.get(), 12, 1.00D),
                    new WaveEntry(ModEntities.LUSCA.get(), 1, 1.30D),
                    new WaveEntry(ModEntities.JORMUNGANDR.get(), 1, 2.50D),
                    new WaveEntry(ModEntities.LEEDSICHTHYS.get(), 2, 2.00D),
                    new WaveEntry(ModEntities.CETUS.get(), 1, 1.30D),
                    new WaveEntry(ModEntities.AXOKRAKEN.get(), 1, 1.00D),
                    new WaveEntry(ModEntities.AXOLEVIATHAN.get(), 1, 1.00D),
                    new WaveEntry(ModEntities.PACIFIC_VIPERFISH.get(), 1, 2.00D)
            };
            case 2 -> new WaveEntry[]{
                    new WaveEntry(ModEntities.MEROLOTL.get(), 9, 1.00D),
                    new WaveEntry(ModEntities.LUSCA.get(), 1, 1.70D),
                    new WaveEntry(ModEntities.JORMUNGANDR.get(), 1, 2.70D),
                    new WaveEntry(ModEntities.LEEDSICHTHYS.get(), 2, 2.50D),
                    new WaveEntry(ModEntities.CETUS.get(), 1, 2.00D),
                    new WaveEntry(ModEntities.AXOKRAKEN.get(), 1, 1.00D),
                    new WaveEntry(ModEntities.AXOLEVIATHAN.get(), 1, 1.00D),
                    new WaveEntry(ModEntities.PACIFIC_VIPERFISH.get(), 2, 2.00D),
                    new WaveEntry(ModEntities.DEEP_SEA_LIZARDFISH.get(), 2, 2.30D)
            };
            default -> new WaveEntry[]{
                    new WaveEntry(ModEntities.MEROLOTL.get(), 2, 1.00D),
                    new WaveEntry(ModEntities.LUSCA.get(), 1, 1.70D),
                    new WaveEntry(ModEntities.JORMUNGANDR.get(), 1, 2.70D),
                    new WaveEntry(ModEntities.LEEDSICHTHYS.get(), 2, 2.50D),
                    new WaveEntry(ModEntities.CETUS.get(), 2, 2.00D),
                    new WaveEntry(ModEntities.AXOKRAKEN.get(), 2, 1.00D),
                    new WaveEntry(ModEntities.AXOLEVIATHAN.get(), 3, 1.00D),
                    new WaveEntry(ModEntities.PACIFIC_VIPERFISH.get(), 2, 2.00D),
                    new WaveEntry(ModEntities.DEEP_SEA_LIZARDFISH.get(), 2, 2.30D),
                    new WaveEntry(ModEntities.YETI_CRAB.get(), 2, 2.50D),
                    new WaveEntry(ModEntities.PACIFIC_BLACKDRAGON.get(), 1, 3.00D)
            };
        };
        int[] counts = java.util.Arrays.stream(roster).mapToInt(WaveEntry::count).toArray();
        int total = tentacles ? wave + 1 : MOB_WAVE_TOTAL;
        if (!tentacles && summoned.size() >= ACTIVE_WAVE_CAP)
            return waveSpawned >= total;
        int end = Math.min(total, waveSpawned + (tentacles ? 2 : 1));
        for (int i = waveSpawned; i < end; i++) {
            Entity entity;
            if (tentacles) {
                AttackTentacleEntity tentacle = ModEntities.ATTACK_TENTACLE.get().create(server);
                if (tentacle == null) { encounterCooldown = 20; return false; }
                tentacle.setEncounterOwner(getUUID());
                entity = tentacle;
            } else {
                int kind = waveMobKind(counts, i);
                WaveEntry entry = roster[kind];
                entity = entry.type().create(server);
                if (entity == null) { encounterCooldown = 20; return false; }
                if (entity instanceof AxoleviathanEntity leviathan) leviathan.setEldritchVariant(true);
                applyWaveAttributes(entity, entry.multiplier());
            }
            double sx, sz;
            if (tentacles) {
                // Do not move stationary shield tentacles to the arena's edges.
                double angle = Math.PI * 2 * i / total;
                sx = getX() + Math.cos(angle) * 18;
                sz = getZ() + Math.sin(angle) * 18;
            } else {
                // Permute the slots so mixed-species rosters do not cluster by type.
                int slot = (i * 7 + wave * 3) % 20;
                int column = slot % 5, row = slot / 5;
                java.util.Random rng = new java.util.Random(getUUID().getMostSignificantBits()
                        ^ getUUID().getLeastSignificantBits()
                        ^ (long) wave * 0x9E3779B97F4A7C15L
                        ^ (long) slot * 0xD1B54A32D192ED03L);
                sx = -112.0 + (column + .5) * (224.0 / 5.0) + (rng.nextDouble() - .5) * 16.0;
                sz = -112.0 + (row + .5) * (224.0 / 4.0) + (rng.nextDouble() - .5) * 20.0;
            }
            double sy = getY() - 3;
            if (com.devaxo.templeoftheaxolotl.world.EldritchEncounter.arena(server)) {
                sx = Mth.clamp(sx, -115.0, 114.0);
                sz = Mth.clamp(sz, -115.0, 114.0);
                sy = Mth.clamp(sy, -50.0, 14.0);
            }
            entity.moveTo(sx, sy, sz, random.nextFloat() * 360, 0);
            entity.getPersistentData().putUUID("EldritchOwner", getUUID());
            if (entity instanceof Mob mob) mob.setPersistenceRequired();
            // Do NOT issue a POST_TELEPORT region ticket for every mob: that kept
            // hundreds of distant chunks ticking simultaneously and caused lag.
            // Arena spawn cells are deterministic. Do not synchronously generate
            // an unloaded chunk while ticking the boss: that freezes both client
            // and integrated server during the first Phase II monster wave.
            if (!server.getChunkSource().hasChunk(entity.chunkPosition().x, entity.chunkPosition().z)) {
                encounterCooldown = 5;
                return false;
            }
            if (!server.addFreshEntity(entity)) { encounterCooldown = 20; return false; }
            summoned.add(entity.getUUID());
            waveSpawned++;
        }
        return waveSpawned >= total;
    }
    private void tickEncounter(ServerLevel server) {
        if (!encounterStarted) return;
        if (encounterStage == 4) {
            if (awakeningTicks % 10 == 0) {
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.DRAGON_BREATH,
                        getX(), getY(), getZ(), 18, 7, 5, 7, 0.03);
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL,
                        getX(), getY(), getZ(), 10, 4, 4, 4, 0.08);
            }
            if (--awakeningTicks <= 0) {
                entityData.set(SYNC_AWAKENING_TICKS, 0);
                encounterStage = 5;
                entityData.set(SYNC_STAGE, encounterStage);
                var maxHealth = getAttribute(Attributes.MAX_HEALTH);
                if (maxHealth != null) maxHealth.setBaseValue(240.0D);
                setHealth(getMaxHealth());
            } else {
                entityData.set(SYNC_AWAKENING_TICKS, awakeningTicks);
            }
            return;
        }
        if (encounterStage == 5) { tickFinalBattle(server); return; }
        if (encounterStage > 5) return;
        if (encounterCooldown-- > 0) return;
        if (waveStep == 0) {
            // Start with at most ten active mobs; keep the total-spawned counter.
            if (summoned.size() < ACTIVE_WAVE_CAP && waveSpawned < MOB_WAVE_TOTAL)
                spawnWave(server, false);
            if (summoned.size() >= ACTIVE_WAVE_CAP || waveSpawned >= MOB_WAVE_TOTAL)
                waveStep = 1;
            return;
        }
        if (waveStep == 4) {
            if (spawnWave(server, true)) { waveStep = 2; waveSpawned = 0; }
            return;
        }
        if (waveStep == 1 || waveStep == 2) {
            // An unloaded mob is still assigned a pool slot; only death frees it.
            summoned.removeIf(id -> { Entity e = server.getEntity(id); return e != null && !e.isAlive(); });
            if (waveStep == 1) {
                // Refill one open slot on the next tick, without ever exceeding ten.
                if (waveSpawned < MOB_WAVE_TOTAL) {
                    if (summoned.size() < ACTIVE_WAVE_CAP) spawnWave(server, false);
                    return;
                }
                // Progress only after the last queued enemy has actually died.
                if (!summoned.isEmpty()) return;
                waveStep = 4;
                waveSpawned = 0;
            } else if (summoned.isEmpty()) {
                waveStep = 3;
            }
        }
    }
    /** The laser and independent overgrowth run only on the logical server. */
    private void tickFinalBattle(ServerLevel server) {
        var players = server.getEntitiesOfClass(net.minecraft.server.level.ServerPlayer.class,
                getBoundingBox().inflate(80), p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
        if (players.isEmpty()) return;

        // Overgrowth is separate from the four shield-wave tentacle rosters.
        overgrowth.removeIf(id -> {
            Entity e = server.getEntity(id);
            return e != null && !e.isAlive();
        });
        if (--overgrowthCooldown <= 0) {
            // Limit final-phase growth to four active tentacles, and never exceed
            // twenty tracked encounter adds across both collections.
            if (overgrowth.size() < 4 && overgrowth.size() + summoned.size() < 20) {
                AttackTentacleEntity tentacle = ModEntities.ATTACK_TENTACLE.get().create(server);
                if (tentacle != null) {
                    tentacle.setEncounterOwner(getUUID());
                    tentacle.getPersistentData().putUUID("EldritchOwner",getUUID());
                    double angle = random.nextDouble() * Math.PI * 2;
                    tentacle.moveTo(getX() + Math.cos(angle) * 16, getY() - 3,
                            getZ() + Math.sin(angle) * 16, random.nextFloat() * 360, 0);
                    if (server.addFreshEntity(tentacle)) overgrowth.add(tentacle.getUUID());
                }
            }
            overgrowthCooldown = 180;
        }

        // Actual offensive attacks in ALL waves and Phase V are centralized
        // in tickArenaHazards so the first four phases are not passive.

    }


    /** After a valid Phase V trident strike, leave exactly one guard at the old
     * position and relocate the boss. Only THIS guard's death unlocks the next
     * damage window; offensive tentacles are never part of the immunity test.
     */
    private void beginGuardCycle(ServerLevel server) {
        Entity guardian = switch (random.nextInt(3)) {
            case 0 -> ModEntities.AXOLEVIATHAN.get().create(server);
            case 1 -> ModEntities.JORMUNGANDR.get().create(server);
            default -> ModEntities.AXOKRAKEN.get().create(server);
        };
        if (guardian == null) return;
        if (guardian instanceof AxoleviathanEntity leviathan) leviathan.setEldritchVariant(true);
        guardian.moveTo(getX(), getY(), getZ(), random.nextFloat()*360,0);
        guardian.getPersistentData().putUUID("EldritchOwner",getUUID());
        if (guardian instanceof Mob mob) mob.setPersistenceRequired();
        if (!server.addFreshEntity(guardian)) return;
        phaseGuard = guardian.getUUID();
        summoned.add(phaseGuard);
        // Move far enough that the next attack requires hunting the boss, but
        // always remain within the usable, water-filled inner 256x256 arena.
        Vec3 original = position();
        for (int i=0;i<24;i++) {
            double x = -103 + random.nextDouble()*206;
            double z = -103 + random.nextDouble()*206;
            double y = -39 + random.nextDouble()*49;
            Vec3 at = new Vec3(x,y,z);
            if (at.distanceToSqr(original) < 35*35) continue;
            BlockPos block=BlockPos.containing(at);
            if (!server.getFluidState(block).is(net.minecraft.tags.FluidTags.WATER))continue;
            if (!server.noCollision(this,getBoundingBox().move(at.subtract(position()))))continue;
            teleportTo(x,y,z);
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.DRAGON_BREATH,
                original.x,original.y,original.z,80,2,2,2,.09);
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL,
                x,y,z,85,2,2,2,.08);
            swimTarget=null;
            break;
        }
    }

    private java.util.List<net.minecraft.server.level.ServerPlayer> arenaPlayers(ServerLevel server) {
        return server.players().stream().filter(p -> p.isAlive() && !p.isCreative()
                && !p.isSpectator() && Math.abs(p.getX()) < 128 && Math.abs(p.getZ()) < 128)
                .toList();
    }
    private static double segmentDistSq(Vec3 p,Vec3 a,Vec3 b) {
        Vec3 ab=b.subtract(a); double length=ab.lengthSqr();
        if(length<1e-8)return p.distanceToSqr(a);
        double t=Mth.clamp(p.subtract(a).dot(ab)/length,0.0,1.0);
        return p.distanceToSqr(a.add(ab.scale(t)));
    }
    /** Player-only 25-HP sea mines: high-speed swept AABB collision and
     * two-block-radius chain detonation. No nonplayer can trigger or be hurt.
     */
    private void spawnVisibleMine(ServerLevel server, Vec3 at) {
        var existing=server.getEntitiesOfClass(EldritchSeaMineEntity.class,
                new net.minecraft.world.phys.AABB(at,at).inflate(.45),
                mine -> getUUID().equals(mine.boss()));
        if(!existing.isEmpty())return;
        EldritchSeaMineEntity mine=ModEntities.ELDRITCH_SEA_MINE.get().create(server);
        if(mine==null)return;
        mine.setBoss(getUUID());
        mine.moveTo(at.x,at.y-.5,at.z,0,0); // Entity origin is below model center.
        mine.setNoGravity(true);
        server.addFreshEntity(mine);
    }
    private void discardVisibleMine(ServerLevel server, Vec3 at) {
        for(var mine:server.getEntitiesOfClass(EldritchSeaMineEntity.class,
                new net.minecraft.world.phys.AABB(at,at).inflate(1.5),
                e->getUUID().equals(e.boss())))mine.discard();
    }
    private void discardAllMines(ServerLevel server){
        // Removing entities mutates the server entity map, so never discard
        // while iterating getAllEntities(). Snapshot this boss's mines first.
        java.util.List<EldritchSeaMineEntity> ownedMines = new java.util.ArrayList<>();
        for (Entity e : server.getAllEntities()) {
            if (e instanceof EldritchSeaMineEntity mine && getUUID().equals(mine.boss())) {
                ownedMines.add(mine);
            }
        }
        for (EldritchSeaMineEntity mine : ownedMines) mine.discard();
    }
    private void explodeSeaMines(ServerLevel server,Vec3 first,
            java.util.List<net.minecraft.server.level.ServerPlayer> players) {
        java.util.ArrayDeque<Vec3> queue=new java.util.ArrayDeque<>();
        queue.add(first);
        int safety=0;
        while(!queue.isEmpty() && safety++<128) {
            Vec3 at=queue.removeFirst();
            // A mine is removed before damaging a player or triggering neighbors,
            // preventing duplicate detonation even in a tight mine cluster.
            if(!seaMines.remove(at))continue;
            discardVisibleMine(server,at);
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION,
                    at.x,at.y,at.z,6,0.75,0.75,0.75,0);
            server.sendParticles(new net.minecraft.core.particles.DustParticleOptions(
                    new org.joml.Vector3f(.94f,.08f,.16f),2.0f),
                    at.x,at.y,at.z,65,1.2,1.2,1.2,.01);
            for (var player:players) if(player.position().distanceToSqr(at)<=MINE_BLAST_RADIUS*MINE_BLAST_RADIUS)
                player.hurt(damageSources().magic(),MINE_DAMAGE_HP);
            for(Vec3 neighbor:java.util.List.copyOf(seaMines))
                if(neighbor.distanceToSqr(at)<=MINE_BLAST_RADIUS*MINE_BLAST_RADIUS)
                    queue.add(neighbor);
        }
    }
    private void tickArenaHazards(ServerLevel server) {
        var players=arenaPlayers(server);
        if(cavitationBurstTicks>0) {
            cavitationBurstTicks--;
            entityData.set(SYNC_CAVITATION_BURST, cavitationBurstTicks);
        }
        if(players.isEmpty())return;
        if (phaseGuard != null) {
            Entity guard=server.getEntity(phaseGuard);
            if (guard!=null && !guard.isAlive())phaseGuard=null;
        }
        // Persistent hazards throughout shield waves AND the final battle.
        if(--seaMineCooldown<=0){
            if(seaMines.size()<30) {
                var target=players.get(random.nextInt(players.size()));
                for(int tries=0;tries<12;tries++){
                    double theta=random.nextDouble()*Math.PI*2;
                    double range=7+random.nextDouble()*18;
                    Vec3 at=target.position().add(Math.cos(theta)*range,
                            (random.nextDouble()-.5)*8+1.0,Math.sin(theta)*range);
                    if(Math.abs(at.x)>110 || Math.abs(at.z)>110 || at.y < -48 || at.y>20)continue;
                    if(!server.getFluidState(BlockPos.containing(at)).is(net.minecraft.tags.FluidTags.WATER))continue;
                    if(seaMines.stream().anyMatch(other->other.distanceToSqr(at)<4.0))continue;
                    seaMines.add(at);
                    spawnVisibleMine(server,at);
                    break;
                }
            }
            seaMineCooldown=105+random.nextInt(115);
        }
        if(tickCount%40==0){
            // Repair missing visual entities after chunk unload/reload or server restart.
            for(Vec3 at:seaMines)if(server.getChunkSource().hasChunk(
                    net.minecraft.util.Mth.floor(at.x)>>4,net.minecraft.util.Mth.floor(at.z)>>4))
                spawnVisibleMine(server,at);
        }
        if(tickCount%8==0){
            for(Vec3 mine:seaMines){
                server.sendParticles(new net.minecraft.core.particles.DustParticleOptions(
                        new org.joml.Vector3f(.88f,.05f,.12f),1.65f),
                        mine.x,mine.y,mine.z,9,.34,.34,.34,.005);
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME,
                        mine.x,mine.y+.18,mine.z,2,.15,.1,.15,.002);
            }
        }
        // Track swept movement from the previous to current player coordinates;
        // Riptide grazing the corner still counts even if player moves past
        // between discrete proximity tests.
        for(Vec3 mine:java.util.List.copyOf(seaMines)){
            var box=new net.minecraft.world.phys.AABB(
                    mine.x-.55,mine.y-.55,mine.z-.55,mine.x+.55,mine.y+.55,mine.z+.55).inflate(.36);
            boolean triggered=false;
            for(var player:players){
                Vec3 before=new Vec3(player.xo,player.yo,player.zo);
                Vec3 now=player.position();
                if(box.contains(before)||box.contains(now)||box.clip(before,now).isPresent()){
                    triggered=true;break;
                }
            }
            if(triggered)explodeSeaMines(server,mine,players);
        }
        // Pick one of four distinct telegraphed attacks. All stages participate;
        // Phase V uses slightly faster pacing while the boss hunts by teleport.
        if(arenaAttackCharge>0){
            int left=--arenaAttackCharge;
            if(left%5==0)drawAttackWarning(server,left);
            if(left==0){
                resolveArenaAttack(server,players);
                arenaAttackCooldown=(encounterStage==5?90:155)+random.nextInt(110);
            }
        }else if(--arenaAttackCooldown<=0){
            var target=players.get(random.nextInt(players.size()));
            arenaAttackKind=random.nextInt(4); // shockwave, rupture, crushing wave, cavitation
            if(arenaAttackKind==3){
                // A mantis-shrimp-like cavitation implosion has NO chunk telegraph:
                // it snaps directly onto one living target, damaging immediately.
                detonateCavitation(server,target);
                arenaAttackCooldown=(encounterStage==5?90:155)+random.nextInt(110);
            }else{
                arenaAttackAim=arenaAttackKind==0 ? position() : target.position();
                arenaAttackCharge=40;
            }
        }
    }
    private void drawAttackWarning(ServerLevel server,int left){
        double radius=switch(arenaAttackKind){case 0->13;case 1->4;case 2->6;default->3;};
        int count=24;
        var dust=new net.minecraft.core.particles.DustParticleOptions(
                new org.joml.Vector3f(.95f,.06f,.15f),1.4f);
        for(int i=0;i<count;i++){
            double angle=i*2.0*Math.PI/count;
            Vec3 at=arenaAttackAim.add(Math.cos(angle)*radius,0.2,Math.sin(angle)*radius);
            server.sendParticles(dust,at.x,at.y,at.z,1,0,0,0,0);
        }

    }
    private void resolveArenaAttack(ServerLevel server,
            java.util.List<net.minecraft.server.level.ServerPlayer> players){
        Vec3 center=arenaAttackAim;
        int kind=arenaAttackKind;
        for(var player:players){
            Vec3 where=player.position();
            boolean hit=switch(kind){
                case 0 -> where.distanceToSqr(center)<=13*13; // radial shockwave
                case 1 -> where.distanceToSqr(center)<=4*4;   // localized rupture
                case 2 -> segmentDistSq(where,position(),center)<=6*6; // sweeping depths
                default -> false; // cavitation is an immediate targeted attack, not queued here
            };
            if(hit)player.hurt(damageSources().magic(),kind==0?10:kind==1?12:13);
        }
        server.sendParticles(net.minecraft.core.particles.ParticleTypes.DRAGON_BREATH,
                center.x,center.y,center.z,85,kind==0?10:5,3,kind==0?10:5,.06);
    }

    /** The old orbital chunk strike is completely replaced with a direct,
     *  instant implosion. Damage happens on the server during attack selection;
     *  the brief visual afterimage is independently synchronized to clients.
     */
    private void detonateCavitation(ServerLevel server,
                                   net.minecraft.server.level.ServerPlayer target) {
        if(!target.isAlive())return;
        Vec3 at=target.getBoundingBox().getCenter();
        entityData.set(SYNC_CAVITATION_X,(float)at.x);
        entityData.set(SYNC_CAVITATION_Y,(float)at.y);
        entityData.set(SYNC_CAVITATION_Z,(float)at.z);
        cavitationBurstTicks=12;
        entityData.set(SYNC_CAVITATION_BURST,cavitationBurstTicks);
        // Same damage type and exact damage as the old orbital strike.
        target.hurt(damageSources().magic(), CAVITATION_MAGIC_DAMAGE_HP);
        // Geometry-based bubble, not a particle storm: the single synchronized
        // burst renders a three-dimensional translucent shell on each client.
        // No vanilla BUBBLE/BUBBLE_POP/SONIC_BOOM particles are spawned here.
        server.playSound(null,at.x,at.y,at.z,
                net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE,
                net.minecraft.sounds.SoundSource.HOSTILE,1.0f,1.5f);
    }

    /** Shield can only be advanced by the registered Cosmic Trident. */
    public boolean strikeShield(net.minecraft.world.item.ItemStack weapon) {
        if (!encounterStarted || encounterStage >= 4 || waveStep != 3) return false;
        if (!net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(weapon.getItem()).getPath().equals("cosmic_trident")) return false;
        summoned.clear();
        encounterStage++;
        entityData.set(SYNC_STAGE, encounterStage);
        waveStep = 0;
        encounterCooldown = 40;
        if (encounterStage == 4) {
            // Crimson_Awakening animation is 11 seconds (220 game ticks).
            awakeningTicks = 220;
            entityData.set(SYNC_AWAKENING_TICKS, awakeningTicks);
        }
        return true;
    }


    public AxoCthuluEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 240.0)
                .add(Attributes.MOVEMENT_SPEED, 0.20)
                .add(Attributes.FOLLOW_RANGE, 96.0)
                .add(Attributes.ARMOR, 30.0)
                .add(Attributes.ARMOR_TOUGHNESS, 20.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override protected void registerGoals() { /* Encounter AI comes later. */ }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean canDrownInFluidType(net.neoforged.neoforge.fluids.FluidType fluidType) { return false; }
    @Override protected int decreaseAirSupply(int air) { return air; }
    @Override protected int increaseAirSupply(int air) { return getMaxAirSupply(); }
    @Override public boolean isPushable() { return false; }
    @Override public void knockback(double strength, double x, double z) { }
    @Override public void push(double x, double y, double z) { }

    @Override public void tick() {
        setNoGravity(true);
        super.tick();
        if (level().isClientSide) return;
        if (level() instanceof ServerLevel server) {
            if(com.devaxo.templeoftheaxolotl.world.EldritchEncounter.arena(server)) {
                if(!com.devaxo.templeoftheaxolotl.world.EldritchEncounter.get(server).owns(getUUID())) { discard(); return; }
                com.devaxo.templeoftheaxolotl.world.EldritchArenaBuilder.tick(server, this);
                if(server.players().stream().noneMatch(p -> p.isAlive() && !p.isSpectator())) {setDeltaMovement(Vec3.ZERO);return;}
            }
            // Begin only when a Survival participant approaches the boss in Eldritch Waters.
            if (!encounterStarted && server.dimension().location().getPath().equals("eldritch_waters")
                    && !server.players().stream().noneMatch(p -> p.isAlive() && !p.isSpectator())) {
                beginEncounter();
            }
            tickEncounter(server);
            updateHudData(server);
            if (encounterStarted && encounterStage != 4 && isAlive()) tickArenaHazards(server);
        }
        // Fully three-dimensional, water-only wandering. Never choose a waypoint
        // outside water or through solid terrain; no gravity/buoyancy correction.
        if (encounterStage == 4) {
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        if (isInWater()) {
            if (--targetTicks <= 0 || swimTarget == null || position().distanceToSqr(swimTarget) < 3.0) {
                swimTarget = null;
                for (int i = 0; i < 12; i++) {
                    // Gradually favor the lower water column around the ritual seabed,
                    // rather than wandering perpetually near the arena's surface.
                    double seabedCruise = level().getMinBuildHeight() + 18.0;
                    double diveBias = Mth.clamp((seabedCruise - getY()) * 0.22, -12.0, 4.0);
                    Vec3 candidate = position().add((random.nextDouble() - 0.5) * 20,
                            (random.nextDouble() - 0.5) * 10 + diveBias,
                            (random.nextDouble() - 0.5) * 20);
                    net.minecraft.core.BlockPos at = net.minecraft.core.BlockPos.containing(candidate);
                    if (level().getFluidState(at).is(net.minecraft.tags.FluidTags.WATER)
                            && level().noCollision(this, getBoundingBox().move(candidate.subtract(position())))) {
                        swimTarget = candidate;
                        break;
                    }
                }
                targetTicks = 60 + random.nextInt(80);
            }
            Vec3 desired = swimTarget == null ? Vec3.ZERO : swimTarget.subtract(position()).normalize().scale(0.09);
            setDeltaMovement(getDeltaMovement().lerp(desired, 0.045));
            Vec3 velocity = getDeltaMovement();
            if (velocity.horizontalDistanceSqr() > 0.00001) {
                setYRot((float)(Mth.atan2(velocity.z, velocity.x) * 180.0 / Math.PI) - 90.0F);
                yBodyRot = getYRot();
            }
        } else {
            swimTarget = null;
            setDeltaMovement(Vec3.ZERO);
        }
    }

    @Override public void travel(Vec3 input) {
        // Apply velocity in all three axes; never use vanilla land gravity or water sinking.
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().scale(0.96));
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "tentacles", 0, state -> {
            if (getEncounterStage() == 4) {
                state.setAnimation(RawAnimation.begin().thenPlayAndHold("Crimson_Awakening"));
                return PlayState.CONTINUE;
            }
            state.setAnimation(RawAnimation.begin().thenLoop("Tentacles_Idle"));
            return PlayState.CONTINUE;
        }));
        controllers.add(new AnimationController<>(this, "shields", 0, state -> {
            state.setAnimation(RawAnimation.begin().thenLoop("Shield_Rings"));
            return PlayState.CONTINUE;
        }));
        controllers.add(new AnimationController<>(this, "eye", 0, state -> {
            state.setAnimation(RawAnimation.begin().thenLoop("Eye_Look_Around"));
            return PlayState.CONTINUE;
        }));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
