package com.devaxo.templeoftheaxolotl.cosmic;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Persistence for the unique Celestial Palace; once per realm/world seed. */
public final class CosmicPalaceState extends SavedData {
    private boolean started;
    public static CosmicPalaceState get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(CosmicPalaceState::new, CosmicPalaceState::load),
                "tota_cosmic_palace_v1");
    }
    public static CosmicPalaceState load(CompoundTag tag, HolderLookup.Provider lookup) {
        var result = new CosmicPalaceState();
        result.started = tag.getBoolean("Started");
        return result;
    }
    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putBoolean("Started", started);
        return tag;
    }
    public boolean started() { return started; }
    public void markStarted() { started=true;setDirty(); }
}
