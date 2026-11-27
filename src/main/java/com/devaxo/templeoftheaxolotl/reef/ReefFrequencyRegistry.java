package com.devaxo.templeoftheaxolotl.reef;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * V32 Reef.IO: server-owned identity directory, saved in the Overworld so
 * frequencies remain identifiable across dimensions and chunk unloads.
 *
 * This is NOT an item inventory or a power/chunk-loading implementation.
 * Call register only after independently validating the actual Noodle's
 * taming owner on the server. Never accept an owner UUID from client input.
 */
public final class ReefFrequencyRegistry extends SavedData {
    private static final String FILE = "tota_reef_frequencies_v1";
    private final Map<UUID, Frequency> frequencies = new HashMap<>();
    private final Map<UUID, Anchor> anchors = new HashMap<>();
    public record Anchor(net.minecraft.resources.ResourceLocation dimension, net.minecraft.core.BlockPos pos) {}
    public Anchor anchor(UUID noodle) { return anchors.get(noodle); }
    /** Anchors are only recorded by a live verified seated Noodle. */
    public void updateAnchor(UUID noodle, net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos) {
        if (!frequencies.containsKey(noodle)) return;
        Anchor candidate = new Anchor(level.dimension().location(), pos.immutable());
        if (!candidate.equals(anchors.get(noodle))) { anchors.put(noodle, candidate); setDirty(); }
    }


    public record Frequency(UUID noodleId, UUID ownerId, String displayName) {}

    public static ReefFrequencyRegistry get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(ReefFrequencyRegistry::new, ReefFrequencyRegistry::load), FILE);
    }

    private static ReefFrequencyRegistry load(CompoundTag tag, HolderLookup.Provider registries) {
        ReefFrequencyRegistry data = new ReefFrequencyRegistry();
        ListTag list = tag.getList("Frequencies", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (!entry.hasUUID("Noodle") || !entry.hasUUID("Owner")) continue;
            UUID noodle = entry.getUUID("Noodle");
            UUID owner = entry.getUUID("Owner");
            String name = entry.getString("Name");
            data.frequencies.putIfAbsent(noodle, new Frequency(noodle, owner, name));
            if (entry.contains("AnchorDimension", Tag.TAG_STRING) && entry.contains("AnchorPos", Tag.TAG_LONG)) {
                net.minecraft.resources.ResourceLocation dim = net.minecraft.resources.ResourceLocation.tryParse(entry.getString("AnchorDimension"));
                if (dim != null) data.anchors.put(noodle, new Anchor(dim, net.minecraft.core.BlockPos.of(entry.getLong("AnchorPos"))));
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        frequencies.values().stream().sorted(Comparator.comparing(f -> f.noodleId().toString()))
                .forEach(f -> {
                    CompoundTag entry = new CompoundTag();
                    entry.putUUID("Noodle", f.noodleId());
                    entry.putUUID("Owner", f.ownerId());
                    entry.putString("Name", f.displayName());
                    Anchor anchor = anchors.get(f.noodleId());
                    if (anchor != null) {
                        entry.putString("AnchorDimension", anchor.dimension().toString());
                        entry.putLong("AnchorPos", anchor.pos().asLong());
                    }
                    list.add(entry);
                });
        tag.put("Frequencies", list);
        return tag;
    }

    /** Only call with a server-verified tamed Noodle and its actual owner. */
    public boolean register(UUID noodleId, UUID verifiedOwnerId, String noodleName) {
        if (noodleId == null || verifiedOwnerId == null) return false;
        Frequency existing = frequencies.get(noodleId);
        if (existing != null) return existing.ownerId().equals(verifiedOwnerId);
        frequencies.put(noodleId, new Frequency(noodleId, verifiedOwnerId, safeName(noodleName)));
        setDirty();
        return true;
    }

    /** No implicit ownership transfer: existing ownership is immutable. */
    public boolean rename(UUID noodleId, UUID verifiedOwnerId, String newName) {
        Frequency old = frequencies.get(noodleId);
        if (old == null || !old.ownerId().equals(verifiedOwnerId)) return false;
        String name = safeName(newName);
        if (!old.displayName().equals(name)) {
            frequencies.put(noodleId, new Frequency(noodleId, old.ownerId(), name));
            setDirty();
        }
        return true;
    }

    public boolean canAccess(UUID noodleId, UUID playerId) {
        Frequency f = frequencies.get(noodleId);
        return f != null && playerId != null && f.ownerId().equals(playerId);
    }

    /** Never expose another owner's frequency through this listing. */
    public List<Frequency> forOwner(UUID playerId) {
        List<Frequency> result = new ArrayList<>();
        if (playerId == null) return result;
        for (Frequency f : frequencies.values()) if (f.ownerId().equals(playerId)) result.add(f);
        result.sort(Comparator.comparing(Frequency::displayName).thenComparing(f -> f.noodleId().toString()));
        return List.copyOf(result);
    }

    private static String safeName(String name) {
        if (name == null || name.isBlank()) return "Noodle";
        return name.length() > 128 ? name.substring(0, 128) : name;
    }
}
