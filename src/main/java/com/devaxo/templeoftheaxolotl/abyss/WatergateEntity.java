package com.devaxo.templeoftheaxolotl.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class WatergateEntity extends BlockEntity implements GeoBlockEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int awakeningStage;
    private int chunkProgress;
    /** 0=inactive, 1=Ethereal Abyss cyan, 2=Eldritch Waters red, 3=Cosmic Moon. */
    private int portalMode;
    private int visiblePairs;
    private boolean everRageAwakened;
    private boolean everActivated;
    private long sequenceStarted;
    private int sequenceStartPairs;
    private int sequenceTargetPairs;
    private int sequenceTicks = 80;
    private boolean sequencePending;
    public int portalMode() { return portalMode; }
    public boolean rageMode() { return portalMode == 2; }
    public int visiblePairs() { return visiblePairs; }
    public boolean everRageAwakened() { return everRageAwakened; }
    public boolean isPortalLit() { return visiblePairs == 5 && !sequencePending; }
    /** Returns true precisely when this particular Watergate first starts Rage. */
    public boolean tickVisuals(int requestedMode, boolean canOpen, long gameTime) {
        requestedMode = Math.max(0, Math.min(4, requestedMode));
        boolean firstRage = requestedMode == 2 && canOpen && !everRageAwakened;
        int desired = canOpen ? 5 : 0;
        if (requestedMode != 0 && portalMode != requestedMode) {
            portalMode = requestedMode;
            sequencePending = false;
            visiblePairs = 0;
            sequenceTargetPairs = 0;
        }
        if (firstRage) everRageAwakened = true;
        if (desired != sequenceTargetPairs || (!sequencePending && desired != visiblePairs)) {
            sequenceStartPairs = visiblePairs;
            sequenceTargetPairs = desired;
            sequenceStarted = gameTime;
            sequenceTicks = firstRage ? 100 : 80;
            // The first abyss activation is already staged by its chunk-progress renderer;
            // do not make completed terrain wait through an extra 4 seconds.
            if (requestedMode == 1 && !everActivated && desired == 5) {
                visiblePairs = 5;
                sequencePending = false;
            } else sequencePending = desired != visiblePairs;
        }
        if (sequencePending) {
            float amount = Math.min(1f, Math.max(0f, (gameTime - sequenceStarted) / (float)sequenceTicks));
            visiblePairs = Math.max(0, Math.min(5, sequenceStartPairs + Math.round((sequenceTargetPairs-sequenceStartPairs)*amount)));
            if (amount >= 1f) {
                visiblePairs = sequenceTargetPairs;
                sequencePending = false;
                if (visiblePairs == 0 && requestedMode == 0) portalMode = 0;
            }
        }
        if (desired == 5 && visiblePairs == 5) everActivated = true;
        if (desired == 0 && visiblePairs == 0 && !sequencePending) portalMode = 0;
        setChanged();
        Level level = getLevel();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        return firstRage;
    }


    public int getAwakeningStage() { return awakeningStage; }
    public int getChunkProgress() { return chunkProgress; }

    public void setProgress(int stage, int progress) {
        stage = Math.max(0, Math.min(14, stage));
        progress &= 255;
        if (awakeningStage == stage && chunkProgress == progress) return;
        awakeningStage = stage;
        chunkProgress = progress;
        setChanged();
        Level level = getLevel();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("AwakeningStage", awakeningStage);
        tag.putInt("ChunkProgress", chunkProgress);
        tag.putInt("PortalMode", portalMode);
        tag.putInt("VisiblePairs", visiblePairs);
        tag.putBoolean("EverRageAwakened", everRageAwakened);
        tag.putBoolean("EverActivated", everActivated);
        tag.putLong("SequenceStarted", sequenceStarted);
        tag.putInt("SequenceStartPairs", sequenceStartPairs);
        tag.putInt("SequenceTargetPairs", sequenceTargetPairs);
        tag.putInt("SequenceTicks", sequenceTicks);
        tag.putBoolean("SequencePending", sequencePending);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        awakeningStage = Math.max(0, Math.min(14, tag.getInt("AwakeningStage")));
        chunkProgress = tag.getInt("ChunkProgress") & 255;
        portalMode = Math.max(0, Math.min(4, tag.getInt("PortalMode")));
        visiblePairs = Math.max(0, Math.min(5, tag.getInt("VisiblePairs")));
        everRageAwakened = tag.getBoolean("EverRageAwakened");
        everActivated = tag.getBoolean("EverActivated");
        sequenceStarted = tag.getLong("SequenceStarted");
        sequenceStartPairs = tag.getInt("SequenceStartPairs");
        sequenceTargetPairs = tag.getInt("SequenceTargetPairs");
        sequenceTicks = Math.max(1, tag.getInt("SequenceTicks"));
        sequencePending = tag.getBoolean("SequencePending");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public WatergateEntity(BlockPos pos, BlockState state) { super(WatergateEntities.WATERGATE.get(), pos, state); }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) { }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
