package com.devaxo.templeoftheaxolotl.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import java.util.*;
import com.devaxo.templeoftheaxolotl.reef.VirtualNoodleDocks;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;


/** Server-authoritative companion state, stored with the owner's player data. */
public final class AbyssalCompanionRegistry {
    public static final String KEY = "tota_abyssal_companion_registry_v1";
    private AbyssalCompanionRegistry() {}
    public static boolean noodleCategory(String category){return "Abyssal".equals(category)||"Spectral".equals(category);}
    private static CompoundTag all(ServerPlayer player) { return player.getPersistentData().getCompound(KEY); }
    private static void commit(ServerPlayer player, CompoundTag all) { player.getPersistentData().put(KEY, all); }
    private static String key(UUID id) { return id.toString(); }
    public static void observe(ServerPlayer player, AbyssalAxolotlEntity axo) {
        if (!player.getUUID().equals(axo.getOwnerUUID()) || !axo.isTame() || axo.getPersistentData().getBoolean("tota_forgotten_ghost")) return;
        CompoundTag all = all(player), tag = all.getCompound(key(axo.getUUID()));
        if (tag.getString("State").equals("docked") || tag.getString("State").equals("stored") || tag.getString("State").equals("revive") || tag.getString("State").equals("pending")) return;
        tag.putString("Name", axo.getName().getString()); tag.putString("State", "active");
        tag.putBoolean("CustomNamed", axo.hasCustomName());
        CompoundTag noodleSnapshot = axo.saveWithoutId(new CompoundTag());
        copyStyledName(tag, noodleSnapshot);
        tag.putInt("NoodleXP",axo.noodleXp());tag.putInt("NoodleLevel",axo.noodleLevel());
        tag.putFloat("NoodleHealth", axo.getHealth());
        tag.putFloat("NoodleMaxHealth", axo.getMaxHealth());
        if (noodleSnapshot.contains("NoodleInnates", net.minecraft.nbt.Tag.TAG_LIST))
            tag.put("NoodleInnates", noodleSnapshot.getList("NoodleInnates", net.minecraft.nbt.Tag.TAG_STRING).copy());
        if (noodleSnapshot.contains("NoodleMedalGroups", net.minecraft.nbt.Tag.TAG_LIST))
            tag.put("NoodleMedalGroups", noodleSnapshot.getList("NoodleMedalGroups", net.minecraft.nbt.Tag.TAG_STRING).copy());
        if (noodleSnapshot.contains("NoodleInnateSlots", net.minecraft.nbt.Tag.TAG_INT))
            tag.putInt("NoodleInnateSlots", noodleSnapshot.getInt("NoodleInnateSlots"));
        tag.putString("Category", axo.isSpectral()?"Spectral":"Abyssal");
        tag.putString("EntityType", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(axo.getType()).toString());
        tag.putUUID("UUID", axo.getUUID()); all.put(key(axo.getUUID()), tag); commit(player, all);
    }
    /** Finish a deferred recall once the original entity is loaded again.
     * Also recover a companion left behind when its owner dies. Never create
     * a second copy of an entity while its old chunk is unloaded.
     */
    public static void checkLoaded(ServerPlayer player, AbyssalAxolotlEntity axo) {
        if (!player.getUUID().equals(axo.getOwnerUUID()) || !axo.isTame() || axo.getPersistentData().getBoolean("tota_forgotten_ghost")) return;
        CompoundTag all = all(player), tag = all.getCompound(key(axo.getUUID()));
        String state = tag.getString("State");
        if (state.equals("revive")) {
            // A defeated companion must not reappear from an old saved chunk.
            axo.remove(Entity.RemovalReason.DISCARDED);
            return;
        }
        if ((state.equals("stored")||state.equals("docked")) && tag.contains("Entity")) {
            // Stale loaded entity: registry is authoritative.
            axo.remove(Entity.RemovalReason.DISCARDED);
            return;
        }
        if (state.equals("pending") || (!player.isAlive() && !state.equals("stored"))) {
            tag.putUUID("UUID", axo.getUUID());
            tag.putString("Name", axo.getName().getString());
            tag.put("Entity", axo.saveWithoutId(new CompoundTag()));
            tag.putString("Category", axo.isSpectral()?"Spectral":"Abyssal");
            tag.putString("EntityType", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(axo.getType()).toString());
            tag.putString("State", "stored");
            all.put(key(axo.getUUID()), tag);
            commit(player, all);
            axo.remove(Entity.RemovalReason.DISCARDED);
            sync(player);
        }
    }
    /** Store the exact loaded companion before it can become stranded. */
    public static void recallLoaded(ServerPlayer player, AbyssalAxolotlEntity axo) {
        if (!axo.isTame() || !player.getUUID().equals(axo.getOwnerUUID()) || VirtualNoodleDocks.get(player.serverLevel()).find(axo.getUUID())!=null) return;
        CompoundTag all = all(player), tag = all.getCompound(key(axo.getUUID()));
        if ("stored".equals(tag.getString("State")) || "revive".equals(tag.getString("State"))) return;
        tag.putUUID("UUID", axo.getUUID());
        tag.putString("Name", axo.getName().getString());
        tag.put("Entity", axo.saveWithoutId(new CompoundTag()));
        tag.putString("Category", axo.isSpectral()?"Spectral":"Abyssal");
        tag.putString("EntityType", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(axo.getType()).toString());
        tag.putString("State", "stored");
        all.put(key(axo.getUUID()), tag);
        commit(player, all);
        axo.remove(Entity.RemovalReason.DISCARDED);
    }
    /** Batch recall only living loaded companions; never queues unloaded entities or undocks workers. */
    public static int recallNearby(ServerPlayer player, List<AbyssalAxolotlEntity> targets) {
        int count=0;
        for(var axo:List.copyOf(targets)) {
            if(!axo.isAlive()||!axo.isOwnedBy(player)||axo.level()!=player.level()||axo.reefIsDocked()
                    ||axo.getPersistentData().getBoolean("tota_forgotten_ghost")
                    ||axo.getPersistentData().getBoolean("tota_damned_companion")
                    ||axo.getPersistentData().getBoolean("tota_damned_return"))continue;
            recallLoaded(player,axo);
            if(axo.isRemoved())count++;
        }
        if(count>0)sync(player);
        return count;
    }

    /** Merge an authoritative death snapshot recorded while the owner was offline.
     * Never replace an already stored/revive snapshot with a stale active entry. */
    public static void applyOfflineDeath(ServerPlayer owner, CompoundTag death) {
        if (!death.hasUUID("UUID") || !owner.getUUID().equals(death.getUUID("Owner"))
                || !death.contains("Entity", net.minecraft.nbt.Tag.TAG_COMPOUND)) return;
        UUID id = death.getUUID("UUID");
        CompoundTag all = all(owner);
        CompoundTag entry = all.getCompound(key(id));
        if ("stored".equals(entry.getString("State")) || "revive".equals(entry.getString("State"))) return;
        entry.putUUID("UUID", id);
        entry.putString("Name", death.getString("Name"));
        entry.putString("Category", death.getString("Category"));
        entry.putBoolean("CustomNamed", death.getBoolean("CustomNamed"));
        entry.putBoolean("AxoluthuBond", death.getBoolean("AxoluthuBond"));
        if (death.contains("EntityType", net.minecraft.nbt.Tag.TAG_STRING))
            entry.putString("EntityType", death.getString("EntityType"));
        entry.put("Entity", death.getCompound("Entity").copy());
        copyStyledName(entry, entry.getCompound("Entity"));
        entry.putString("State", "revive");
        all.put(key(id), entry);
        commit(owner, all);
    }

    public static void defeated(ServerPlayer player, AbyssalAxolotlEntity axo) {
        if (!player.getUUID().equals(axo.getOwnerUUID())) return;
        CompoundTag all = all(player), tag = all.getCompound(key(axo.getUUID()));
        tag.putUUID("UUID", axo.getUUID()); tag.putString("Name", axo.getName().getString());
        tag.put("Entity", axo.saveWithoutId(new CompoundTag())); tag.putString("Category",axo.isSpectral()?"Spectral":"Abyssal");tag.putString("EntityType", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(axo.getType()).toString());tag.putString("State", "revive");
        copyStyledName(tag, tag.getCompound("Entity"));
        all.put(key(axo.getUUID()), tag); commit(player, all);
        sync(player);
    }
    /** Capture a dying tameable before vanilla removes it. The saved snapshot is
     * authoritative proof of death; missing/unloaded entities are NOT proof. */
    public static void defeatedPet(ServerPlayer owner, net.minecraft.world.entity.TamableAnimal pet) {
        if (!pet.isTame() || !owner.getUUID().equals(pet.getOwnerUUID())) return;
        if (!pet.hasCustomName() && !(pet instanceof AbyssalAxolotlEntity) && !(pet instanceof AxolotlAllfatherEntity)) return;
        if (pet instanceof AbyssalAxolotlEntity axo) {
            defeated(owner, axo);
            return;
        }
        CompoundTag all = all(owner);
        CompoundTag tag = all.getCompound(key(pet.getUUID()));
        tag.putUUID("UUID", pet.getUUID());
        tag.putString("Name", pet.getName().getString());
        tag.putBoolean("CustomNamed", pet.hasCustomName() || pet instanceof AxolotlAllfatherEntity);
        tag.putString("Category", companionCategory(pet));
        tag.putString("EntityType", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(pet.getType()).toString());
        tag.put("Entity", pet.saveWithoutId(new CompoundTag()));
        copyStyledName(tag, tag.getCompound("Entity"));
        tag.putString("State", "revive");
        all.put(key(pet.getUUID()), tag);
        commit(owner, all);
        sync(owner);
    }
    private static String companionCategory(net.minecraft.world.entity.TamableAnimal pet) {
        if (pet instanceof AbyssalAxolotlEntity a) return a.isSpectral()?"Spectral":"Abyssal";
        if (pet instanceof TameableWrathEntity || pet instanceof AxolotlAbsoluteEntity
                || pet instanceof AxolotlAllfatherEntity ||
                pet.getType().toString().toLowerCase(java.util.Locale.ROOT).contains("above_all")) return "Celestial";
        return "Normal";
    }

    private static void observeNamedPet(ServerPlayer owner, net.minecraft.world.entity.TamableAnimal pet) {
        if (!pet.isTame() || (!pet.hasCustomName() && !(pet instanceof AxolotlAllfatherEntity))
                || !owner.getUUID().equals(pet.getOwnerUUID()) || pet.getPersistentData().getBoolean("tota_forgotten_ghost")) return;
        if (pet instanceof AbyssalAxolotlEntity axo) { observe(owner, axo); return; }
        CompoundTag all = all(owner);
        String id = key(pet.getUUID());
        CompoundTag entry = all.getCompound(id);
        entry.putUUID("UUID", pet.getUUID());
        entry.putString("Name", pet.getName().getString());
        copyStyledName(entry, pet.saveWithoutId(new CompoundTag()));
        entry.putString("Category", companionCategory(pet));
        entry.putBoolean("CustomNamed", true);
        if (pet instanceof AxolotlAllfatherEntity) {
            var allfatherSnapshot=pet.saveWithoutId(new CompoundTag());
            for (String field : new String[]{"NoodleInnates","NoodleMedalGroups","NoodleInnateSlots"})
                if (allfatherSnapshot.contains(field)) entry.put(field,allfatherSnapshot.get(field).copy());
            entry.putFloat("NoodleHealth",pet.getHealth());
            entry.putFloat("NoodleMaxHealth",pet.getMaxHealth());
        }
        entry.putString("Dimension", pet.level().dimension().location().toString());
        entry.putInt("X", pet.blockPosition().getX());
        entry.putInt("Y", pet.blockPosition().getY());
        entry.putInt("Z", pet.blockPosition().getZ());
        entry.putString("EntityType", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(pet.getType()).toString());
        if ("revive".equals(entry.getString("State")) || "stored".equals(entry.getString("State"))) {
            // Do not erase a death or storage snapshot during roster discovery.
            return;
        }
        if ("pending".equals(entry.getString("State"))) {
            // Existing entity has finally loaded: safely teleport that same UUID.
            if (teleportNamedPet(owner, pet)) entry.putString("State", "active");
        } else entry.putString("State", "active");
        all.put(id, entry);
        commit(owner, all);
    }

    private static boolean teleportNamedPet(ServerPlayer owner, net.minecraft.world.entity.TamableAnimal pet) {
        if (!pet.isTame() || (!pet.hasCustomName() && !(pet instanceof AxolotlAllfatherEntity))
                || !owner.getUUID().equals(pet.getOwnerUUID())) return false;
        ServerLevel destination = owner.serverLevel();
        BlockPos base = owner.blockPosition();
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            BlockPos p = base.offset(dx, 0, dz);
            if (!destination.getWorldBorder().isWithinBounds(p)) continue;
            if (!destination.getBlockState(p).getCollisionShape(destination,p).isEmpty()) continue;
            if (!destination.getBlockState(p.above()).getCollisionShape(destination,p.above()).isEmpty()) continue;
            // Water-only companions must not be teleported into air.
            if (pet instanceof AbyssalAxolotlEntity && destination.getFluidState(p).isEmpty()) continue;
            if (pet.level() == destination) {
                pet.teleportTo(p.getX()+0.5, p.getY(), p.getZ()+0.5);
                return true;
            }
            // Cross-dimensional transfer through the vanilla entity mechanism.
            Entity transferred = pet.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(
                    destination, new net.minecraft.world.phys.Vec3(p.getX()+0.5,p.getY(),p.getZ()+0.5),
                    net.minecraft.world.phys.Vec3.ZERO, pet.getYRot(), pet.getXRot(),
                    net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING));
            return transferred != null;
        }
        return false;
    }

    private static void reconcileVirtualDocks(ServerPlayer p){var entries=all(p);boolean changed=false;var registry=VirtualNoodleDocks.get(p.serverLevel());for(String k:entries.getAllKeys()){var e=entries.getCompound(k);if(!e.hasUUID("UUID"))continue;var d=registry.find(e.getUUID("UUID"));if("docked".equals(e.getString("State"))&&(d==null||!d.owner().equals(p.getUUID()))){e.putString("State","stored");changed=true;}}if(changed)commit(p,entries);}
    public static void sync(ServerPlayer player) {
        reconcileVirtualDocks(player);
        // Discover owned loaded companions before sending the roster.
        for (ServerLevel level : player.server.getAllLevels())
            for (Entity entity : level.getAllEntities())
                if (entity instanceof net.minecraft.world.entity.TamableAnimal pet) observeNamedPet(player, pet);
        CompoundTag all = all(player);
        // Bonded Axoluthu is a Celestial companion even without a custom name.
        for (ServerLevel level : player.server.getAllLevels())
            for (Entity entity : level.getAllEntities())
                if (entity instanceof WaifuAxoluthuEntity axo
                        && player.getUUID().equals(axo.getBondedPlayer())) {
                    String id = key(axo.getUUID());
                    CompoundTag entry = all.getCompound(id);
                    entry.putUUID("UUID", axo.getUUID());
                    entry.putString("Name", "Axoluthu");
                    entry.putString("Category", "Celestial");
                    entry.putBoolean("CustomNamed", true); // Explicit bonded-name exception.
                    entry.putBoolean("AxoluthuBond", true);
                    if (!"stored".equals(entry.getString("State"))
                            && !"revive".equals(entry.getString("State"))
                            && !"pending".equals(entry.getString("State")))
                        entry.putString("State", "active");
                    all.put(id, entry);
                }
        commit(player, all);
        // Docking is derived from the live, powered Conduit; never trust a stored
        // registry status or an unloaded Noodle as proof of physical docking.
        CompoundTag publicEntries = publicRoster(all);
        for (String id : publicEntries.getAllKeys()) {
            UUID noodleId;
            try { noodleId = UUID.fromString(id); }
            catch (IllegalArgumentException badKey) { continue; }
            if(publicEntries.getCompound(id).getString("State").equals("revive"))publicEntries.getCompound(id).putString("RevivalAction",com.devaxo.templeoftheaxolotl.underworld.RevivalPilgrimage.action(player,noodleId));
            var dock = activeDock(player, noodleId);
            if (dock == null) continue;
            CompoundTag shown = publicEntries.getCompound(id);
            shown.putString("State","active");
            shown.putBoolean("ReefDocked", true);
            shown.putInt("DockX", dock.pos().getX());
            shown.putInt("DockY", dock.pos().getY());
            shown.putInt("DockZ", dock.pos().getZ());
            shown.putString("DockDimension", dock.level().dimension().location().toString());
        }
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                new com.devaxo.templeoftheaxolotl.network.AbyssalRosterPayload(publicEntries.toString()));
    }
    /** Copies vanilla's serialized custom-name component verbatim, never flattening
     * Celestial Anvil fonts/colors into plain strings. */
    private static void copyStyledName(CompoundTag entry, CompoundTag snapshot) {
        if (snapshot.contains("CustomName", net.minecraft.nbt.Tag.TAG_STRING))
            entry.putString("StyledName", snapshot.getString("CustomName"));
    }

    private static CompoundTag publicRoster(CompoundTag all) {
        CompoundTag view = new CompoundTag();
        for (String key : all.getAllKeys()) {
            CompoundTag original = all.getCompound(key);
            // Legacy stored noodles predate CustomNamed. Their saved custom-name
            // NBT (or a non-default historical display name) is authoritative.
            boolean named = original.getBoolean("CustomNamed");
            if (!named && ("stored".equals(original.getString("State")) ||
                    "revive".equals(original.getString("State")) || "docked".equals(original.getString("State")))) {
                CompoundTag saved = original.getCompound("Entity");
                named = saved.contains("CustomName", net.minecraft.nbt.Tag.TAG_STRING)
                        && !saved.getString("CustomName").isBlank();
                if (!named && original.getString("Category").isEmpty()) {
                    String legacyName = original.getString("Name");
                    named = !legacyName.isBlank() &&
                            !legacyName.equalsIgnoreCase("Abyssal Axolotl");
                }
            }
            if (!named && !original.getBoolean("AxoluthuBond")) continue;
            CompoundTag entry = new CompoundTag();
            entry.putBoolean("AxoluthuBond", original.getBoolean("AxoluthuBond"));
            entry.putString("Name", original.getString("Name"));
            String styledName = original.getString("StyledName");
            if (styledName.isBlank() && original.contains("Entity", net.minecraft.nbt.Tag.TAG_COMPOUND))
                styledName = original.getCompound("Entity").getString("CustomName");
            if (!styledName.isBlank()) entry.putString("StyledName", styledName);
            entry.putString("State", original.getString("State"));
            entry.putString("Category", original.getString("Category").isEmpty() ? "Abyssal" : original.getString("Category"));
            // Academy needs the entity ID to distinguish Allfather (10) from Noodle (5).
            entry.putString("EntityType", original.getString("EntityType"));
            // Academy: expose only the training/health fields needed by the client.
            // Active companions carry these on their registry entry; recalled ones
            // may have them only in their preserved entity snapshot.
            CompoundTag savedNoodle = original.getCompound("Entity");
            for (String field : new String[]{"NoodleInnates", "NoodleMedalGroups", "NoodleInnateSlots"}) {
                if (original.contains(field)) entry.put(field, original.get(field).copy());
                else if (savedNoodle.contains(field)) entry.put(field, savedNoodle.get(field).copy());
            }
            var xpSource="active".equals(original.getString("State"))?original:savedNoodle;
            entry.putInt("NoodleXP",xpSource.getInt("NoodleXP"));entry.putInt("NoodleLevel",Math.max(1,xpSource.getInt("NoodleLevel")));
            if (original.contains("NoodleHealth", net.minecraft.nbt.Tag.TAG_FLOAT))
                entry.putFloat("NoodleHealth", original.getFloat("NoodleHealth"));
            else if (savedNoodle.contains("Health", net.minecraft.nbt.Tag.TAG_FLOAT))
                entry.putFloat("NoodleHealth", savedNoodle.getFloat("Health"));
            if (original.contains("NoodleMaxHealth", net.minecraft.nbt.Tag.TAG_FLOAT))
                entry.putFloat("NoodleMaxHealth", original.getFloat("NoodleMaxHealth"));
            else if (savedNoodle.contains("NoodleMaxHealth", net.minecraft.nbt.Tag.TAG_FLOAT))
                entry.putFloat("NoodleMaxHealth", savedNoodle.getFloat("NoodleMaxHealth"));
            view.put(key, entry);
        }
        return view;
    }
    /** Preserve Axoluthu's complete NBT, including her backpack and building state. */
    /** Store a loaded, bonded Axoluthu before her owner disconnects.
     * The server keeps the complete entity snapshot, including backpack/build state.
     * This intentionally does not send a roster packet to a disconnecting client.
     */
    public static void recallAxoluthuOnLogout(ServerPlayer owner, WaifuAxoluthuEntity axo) {
        if (!owner.getUUID().equals(axo.getBondedPlayer())) return;
        CompoundTag all = all(owner);
        CompoundTag entry = all.getCompound(key(axo.getUUID()));
        String state = entry.getString("State");
        if ("stored".equals(state) || "revive".equals(state)) return;
        entry.putUUID("UUID", axo.getUUID());
        entry.putString("Name", "Axoluthu");
        entry.putString("Category", "Celestial");
        entry.putBoolean("CustomNamed", true);
        entry.putBoolean("AxoluthuBond", true);
        entry.put("Entity", axo.saveWithoutId(new CompoundTag()));
        entry.putString("State", "stored");
        all.put(key(axo.getUUID()), entry);
        commit(owner, all);
        axo.remove(Entity.RemovalReason.DISCARDED);
    }

    public static void defeatedAxoluthu(ServerPlayer owner, WaifuAxoluthuEntity axo) {
        if (!owner.getUUID().equals(axo.getBondedPlayer())) return;
        CompoundTag all = all(owner), entry = all.getCompound(key(axo.getUUID()));
        entry.putUUID("UUID", axo.getUUID());
        entry.putString("Name", axo.getName().getString());
        entry.putString("Category", "Celestial");
        entry.putBoolean("AxoluthuBond", true);
        entry.put("Entity", axo.saveWithoutId(new CompoundTag()));
        entry.putString("State", "revive");
        all.put(key(axo.getUUID()), entry); commit(owner, all); sync(owner);
    }
    public static void checkAxoluthuLoaded(ServerPlayer owner, WaifuAxoluthuEntity axo) {
        if (!owner.getUUID().equals(axo.getBondedPlayer())) return;
        CompoundTag all = all(owner), entry = all.getCompound(key(axo.getUUID()));
        String state = entry.getString("State");
        if (state.equals("revive") || state.equals("stored")) {
            axo.remove(Entity.RemovalReason.DISCARDED); return;
        }
        if (state.equals("pending")) {
            entry.put("Entity", axo.saveWithoutId(new CompoundTag()));
            entry.putString("State", "stored");
            all.put(key(axo.getUUID()), entry); commit(owner, all);
            axo.remove(Entity.RemovalReason.DISCARDED); sync(owner);
        }
    }
    private static void actionAxoluthu(ServerPlayer player, UUID id, CompoundTag all, CompoundTag entry) {
        if (!entry.getBoolean("AxoluthuBond") || !"Celestial".equals(entry.getString("Category"))) return;
        String state = entry.getString("State");
        if (state.equals("active") || state.equals("pending")) {
            for (ServerLevel level : player.server.getAllLevels()) {
                Entity entity = level.getEntity(id);
                if (entity instanceof WaifuAxoluthuEntity axo && player.getUUID().equals(axo.getBondedPlayer())) {
                    entry.put("Entity", axo.saveWithoutId(new CompoundTag()));
                    entry.putString("State", "stored");
                    all.put(key(id), entry); commit(player, all);
                    axo.remove(Entity.RemovalReason.DISCARDED); sync(player);
                    player.sendSystemMessage(Component.literal("Axoluthu safely recalled.")); return;
                }
            }
            entry.putString("State", "pending");
            all.put(key(id), entry); commit(player, all); sync(player);
            player.sendSystemMessage(Component.literal("Axoluthu recall queued until her chunk loads.")); return;
        }
        if (!state.equals("stored") && !state.equals("revive")) return;
        if(reviveInElysium(player,id,all,entry))return;
        if (state.equals("revive") && !validShrine(player)) {
            player.sendSystemMessage(Component.literal("Revival requires the Registry on a lectern beside an Abyssal Torch Moai.")); return;
        }
        if (!entry.contains("Entity", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
            player.sendSystemMessage(Component.literal("Axoluthu's saved data is missing. Entry preserved.")); return;
        }
        for (ServerLevel level : player.server.getAllLevels()) if (level.getEntity(id) != null) {
            player.sendSystemMessage(Component.literal("Axoluthu's UUID is already loaded; refusing duplicate summon.")); return;
        }
        ServerLevel level = player.serverLevel();
        BlockPos spot = player.blockPosition().offset(1, 0, 1);
        if (!level.getBlockState(spot).getCollisionShape(level, spot).isEmpty()) spot = player.blockPosition().above();
        if (!level.getBlockState(spot).getCollisionShape(level, spot).isEmpty()) {
            player.sendSystemMessage(Component.literal("No safe space to summon Axoluthu.")); return;
        }
        WaifuAxoluthuEntity axo = ModEntities.WAIFU_AXOLUTHU.get().create(level);
        if (axo == null) return;
        try { axo.load(entry.getCompound("Entity").copy()); }
        catch (RuntimeException ex) {
            TempleOfTheAxolotl.LOGGER.error("Axoluthu registry restore failed", ex);
            player.sendSystemMessage(Component.literal("Axoluthu restore failed; original snapshot preserved.")); return;
        }
        if (!player.getUUID().equals(axo.getBondedPlayer())) {
            player.sendSystemMessage(Component.literal("Saved Axoluthu owner mismatch; snapshot preserved.")); return;
        }
        axo.setUUID(id);
        axo.moveTo(spot.getX() + .5, spot.getY(), spot.getZ() + .5, player.getYRot(), 0);
        if(entry.getBoolean("ElysiumRevived"))cleanRevived(axo);
        if (!level.addFreshEntity(axo)) return;
        entry.remove("ElysiumRevived");
        // The owner-authorized Lectern + Moai summons are full-heal rituals,
        // including an injured Axoluthu summoned from storage (not just death).
        if (state.equals("revive") || validShrine(player)) axo.setHealth(axo.getMaxHealth());
        entry.putString("State", "active"); all.put(key(id), entry); commit(player, all); sync(player);
        player.sendSystemMessage(Component.literal(state.equals("revive") ? "Axoluthu revived!" : "Axoluthu summoned!"));
    }
    /** Registry-backed selection; no name-based identity and no revive bypass. */
    public static java.util.List<UUID> dockableNoodles(ServerPlayer owner) {
        reconcileVirtualDocks(owner);
        CompoundTag entries = all(owner);
        java.util.List<UUID> result = new java.util.ArrayList<>();
        for (String key : entries.getAllKeys()) {
            CompoundTag entry = entries.getCompound(key);
            if (!noodleCategory(entry.getString("Category")) || !entry.hasUUID("UUID")) continue;
            UUID id = entry.getUUID("UUID");
            if (!key.equals(id.toString())) continue;
            String state = entry.getString("State");
            if (("active".equals(state) || "stored".equals(state)) && VirtualNoodleDocks.get(owner.serverLevel()).find(id)==null) result.add(id);
        }
        result.sort(java.util.Comparator.comparing(UUID::toString));
        return result;
    }
    public static String dockingName(ServerPlayer owner, UUID id) {
        return all(owner).getCompound(key(id)).getString("Name");
    }
    public static String dockingState(ServerPlayer owner, UUID id) {
        return all(owner).getCompound(key(id)).getString("State");
    }
    public record LiveDock(ServerLevel level, BlockPos pos) {}

    /** Authoritative live Conduit seat. Independent of network power or overload. */
    public static LiveDock activeDock(ServerPlayer owner, UUID noodleId) {
        if (owner == null || noodleId == null) return null;
        var virtual=VirtualNoodleDocks.get(owner.serverLevel()).find(noodleId);
        if(virtual!=null&&virtual.owner().equals(owner.getUUID()))for(ServerLevel dim:owner.server.getAllLevels())if(dim.dimension().location().equals(virtual.dimension()))return new LiveDock(dim,virtual.pos());
        for (ServerLevel dimension : owner.server.getAllLevels()) {
            Entity entity = dimension.getEntity(noodleId);
            if (!(entity instanceof AbyssalAxolotlEntity noodle) || !noodle.isAlive()
                    || !noodle.isTame() || !owner.getUUID().equals(noodle.getOwnerUUID())
                    || !noodle.isOrderedToSit()) continue;
            CompoundTag target = noodle.getPersistentData().getCompound("ReefDockTarget");
            if (!target.contains("Pos", net.minecraft.nbt.Tag.TAG_LONG)
                    || !dimension.dimension().location().toString().equals(target.getString("Dimension"))) continue;
            BlockPos pos = BlockPos.of(target.getLong("Pos"));
            if (!dimension.getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) continue;
            if (!(dimension.getBlockEntity(pos) instanceof com.devaxo.templeoftheaxolotl.reef.OowooConduitBlockEntity conduit)
                    || !conduit.isAssignedTo(noodleId)
                    || !owner.getUUID().equals(conduit.assignedOwnerId())) continue;
            if (noodle.blockPosition().getX() == pos.getX() && noodle.blockPosition().getZ() == pos.getZ()
                    && noodle.blockPosition().getY() == pos.getY() + 1) return new LiveDock(dimension, pos);
        }
        return null;
    }
    /** Explicit owner selection. Restore only stored Noodles, never missing active entities. */
    public static CompoundTag dockVirtual(ServerPlayer owner, UUID id, ServerLevel destination, BlockPos pos) {
        reconcileVirtualDocks(owner);
        if(!dockableNoodles(owner).contains(id))return null;
        var existing=activeDock(owner,id);if(existing!=null&&(!existing.pos().equals(pos)||existing.level()!=destination))return null;
        var entries=all(owner);var entry=entries.getCompound(key(id));String state=entry.getString("State");
        AbyssalAxolotlEntity loaded=null;CompoundTag snapshot;
        if("active".equals(state)){
            for(ServerLevel l:owner.server.getAllLevels()){var entity=l.getEntity(id);if(entity==null)continue;if(!(entity instanceof AbyssalAxolotlEntity a)||!a.isAlive()||!a.isOwnedBy(owner)||l!=destination||a.isPassenger()||a.isVehicle()||a.getPersistentData().getBoolean("tota_damned_companion")||a.getPersistentData().getBoolean("tota_damned_return")||a.getPersistentData().getBoolean("tota_forgotten_ghost"))return null;loaded=a;break;}
            if(loaded==null)return null;observe(owner,loaded);entries=all(owner);entry=entries.getCompound(key(id));snapshot=loaded.saveWithoutId(new CompoundTag());
        }else if("stored".equals(state)&&entry.contains("Entity",Tag.TAG_COMPOUND)){
            for(ServerLevel l:owner.server.getAllLevels())if(l.getEntity(id)!=null)return null;snapshot=entry.getCompound("Entity").copy();
        }else return null;
        if(!snapshot.hasUUID("Owner")||!owner.getUUID().equals(snapshot.getUUID("Owner")))return null;
        if(!VirtualNoodleDocks.get(destination).assign(id,owner.getUUID(),destination,pos))return null;
        if(snapshot.contains("NeoForgeData",Tag.TAG_COMPOUND))snapshot.getCompound("NeoForgeData").remove("ReefDockTarget");
        snapshot.putBoolean("Sitting",false);snapshot.putBoolean("NoodleSitting",false);entry.put("Entity",snapshot.copy());entry.putString("State","docked");entries.put(key(id),entry);commit(owner,entries);
        if(loaded!=null)loaded.discard();return snapshot;
    }
    public static void releaseVirtual(ServerPlayer owner,UUID id){reconcileVirtualDocks(owner);sync(owner);}
    public static CompoundTag damnedRoster(ServerPlayer p){var roster=new CompoundTag();var entries=all(p);for(String k:entries.getAllKeys()){var e=entries.getCompound(k);if(!e.hasUUID("UUID")||!("Spectral".equals(e.getString("Category"))||e.getCompound("Entity").getBoolean("Spectral")))continue;var n=new CompoundTag();n.putUUID("UUID",e.getUUID("UUID"));n.putString("Name",e.getString("Name"));n.putInt("Level",Math.max(1,Math.max(e.getInt("NoodleLevel"),e.getCompound("Entity").getInt("NoodleLevel"))));boolean available="stored".equals(e.getString("State"));for(var l:p.server.getAllLevels())if(l.getEntity(e.getUUID("UUID"))!=null)available=false;n.putBoolean("Available",available);n.putString("State",e.getString("State"));roster.put(k,n);}return roster;}
    public static AbyssalAxolotlEntity summonDamned(ServerPlayer p,UUID selected){var entries=all(p);for(String k:new java.util.TreeSet<>(entries.getAllKeys())){var entry=entries.getCompound(k);if(!"stored".equals(entry.getString("State"))||!entry.hasUUID("UUID")||!("Spectral".equals(entry.getString("Category"))||entry.getCompound("Entity").getBoolean("Spectral")))continue;UUID id=entry.getUUID("UUID");if(!id.equals(selected))continue;boolean loaded=false;for(var l:p.server.getAllLevels())if(l.getEntity(id)!=null){loaded=true;break;}if(loaded)continue;var axo=ModEntities.SPECTROLOTL.get().create(p.serverLevel());if(axo==null)continue;try{axo.load(entry.getCompound("Entity").copy());}catch(RuntimeException ex){continue;}if(!axo.isTame()||!p.getUUID().equals(axo.getOwnerUUID()))continue;net.minecraft.core.BlockPos spot=null;var level=p.serverLevel();var base=p.blockPosition();for(int r=1;r<=4&&spot==null;r++)for(int dx=-r;dx<=r&&spot==null;dx++)for(int dz=-r;dz<=r&&spot==null;dz++){if(Math.max(Math.abs(dx),Math.abs(dz))!=r)continue;for(int dy=-1;dy<=2;dy++){var q=base.offset(dx,dy,dz);var floor=q.below();if(!level.hasChunk(q.getX()>>4,q.getZ()>>4)||!level.getBlockState(floor).isFaceSturdy(level,floor,net.minecraft.core.Direction.UP)||!level.getFluidState(q).isEmpty()||!level.getFluidState(q.above()).isEmpty()||level.getBlockState(q).is(com.devaxo.templeoftheaxolotl.underworld.UnderworldBlocks.HELLFIRE.get())||level.getBlockState(q.above()).is(com.devaxo.templeoftheaxolotl.underworld.UnderworldBlocks.HELLFIRE.get()))continue;axo.moveTo(q.getX()+.5,q.getY(),q.getZ()+.5,p.getYRot(),0);if(level.noCollision(axo,axo.getBoundingBox())){spot=q;break;}}}if(spot==null)continue;axo.setUUID(id);axo.setSpectral(true);axo.setOrderedToSit(false);axo.setInSittingPose(false);axo.getPersistentData().putBoolean("tota_damned_companion",true);axo.moveTo(spot.getX()+.5,spot.getY(),spot.getZ()+.5,p.getYRot(),0);if(entry.getBoolean("ElysiumRevived"))cleanRevived(axo);if(!p.serverLevel().addFreshEntity(axo))continue;entry.remove("ElysiumRevived");entry.putString("State","active");entry.putString("EntityType","temple_of_the_axolotl:spectrolotl");entries.put(k,entry);commit(p,entries);sync(p);return axo;}return null;}
    public static void action(ServerPlayer player, UUID id) {
        reconcileVirtualDocks(player);
        CompoundTag all = all(player);
        if (!all.contains(key(id), net.minecraft.nbt.Tag.TAG_COMPOUND)) {
            player.sendSystemMessage(Component.literal("Companion entry missing on server. The book may be showing an outdated roster; reopen it after reconnecting."));
            sync(player);
            return;
        }
        CompoundTag tag = all.getCompound(key(id));
        if (tag.getBoolean("AxoluthuBond")) {
            actionAxoluthu(player, id, all, tag);
            return;
        }
        if (!tag.hasUUID("UUID")) {
            // The registry key is the original UUID. Restore missing redundant metadata only;
            // never manufacture an entity or overwrite a conflicting UUID.
            tag.putUUID("UUID", id);
            all.put(key(id), tag);
            commit(player, all);
            player.sendSystemMessage(Component.literal("Repaired missing companion UUID metadata. Checking saved state..."));
        } else if (!id.equals(tag.getUUID("UUID"))) {
            player.sendSystemMessage(Component.literal("Companion registry UUID mismatch. Entry preserved; no entity spawned. Back up your world for recovery."));
            return;
        }
        // Universal pet storage uses the same owner-bound UUID as the Abyssal registry.
        // We never manufacture a replacement for an unloaded active pet.
        if (!tag.getString("Category").isEmpty() && !noodleCategory(tag.getString("Category"))) {
            actionNamedPet(player, id, all, tag);
            sync(player);
            return;
        }
        String state = tag.getString("State");
        if ("active".equals(state)||"docked".equals(state)) {
            // A docked companion's Registry action is UNDOCK, not Recall.
            // Validate the live seating, frequency and ownership via activeDock;
            // clearAssignment also re-checks the owning player server-side.
            LiveDock dock = activeDock(player, id);
            if (dock != null) {
                if (dock.level().getChunkSource().hasChunk(dock.pos().getX()>>4,dock.pos().getZ()>>4) && dock.level().getBlockEntity(dock.pos()) instanceof com.devaxo.templeoftheaxolotl.reef.OowooConduitBlockEntity conduit
                        && conduit.isAssignedTo(id) && conduit.clearAssignment(player)) {
                    player.sendSystemMessage(Component.literal("Noodle undocked from its OowoO Conduit."));
                } else {
                    player.sendSystemMessage(Component.literal("Unable to undock this Noodle. The Conduit is no longer available."));
                }
                sync(player);
                return;
            }
        }
        if (!state.equals("active") && !state.equals("pending") && !state.equals("stored") && !state.equals("revive")) {
            player.sendSystemMessage(Component.literal("Companion has unknown registry state: '" + state + "'. Entry preserved for recovery."));
            return;
        }
        if (state.equals("pending")) {
            // A queued recall can only finish once the original entity is loaded.
            // Never spawn a replacement with the same UUID while the original chunk is unloaded.
            for (ServerLevel level : player.server.getAllLevels()) {
                Entity found = level.getEntity(id);
                if (found instanceof AbyssalAxolotlEntity axo && axo.isTame()
                        && player.getUUID().equals(axo.getOwnerUUID())) {
                    recallLoaded(player, axo);
                    sync(player);
                    player.sendSystemMessage(Component.literal(axo.getName().getString() + " safely stored. Press Summon again."));
                    return;
                }
            }
            player.sendSystemMessage(Component.literal("Companion recall is queued. Its original chunk must load before summoning; no duplicate will be created."));
            return;
        }
        if (state.equals("active")) {
            for (ServerLevel level : player.server.getAllLevels()) {
                Entity e = level.getEntity(id);
                if (e instanceof AbyssalAxolotlEntity axo && axo.isTame() && player.getUUID().equals(axo.getOwnerUUID())) {
                    tag.put("Entity", axo.saveWithoutId(new CompoundTag()));
                    tag.putString("State", "stored"); all.put(key(id), tag); commit(player, all);
                    axo.remove(Entity.RemovalReason.DISCARDED);
                    player.sendSystemMessage(Component.literal(axo.getName().getString() + " recalled."));
                    sync(player); return;
                }
            }
            // Mark pending rather than treating an unloaded entity as absent.
            // The original will be saved and removed on its next server tick.
            tag.putString("State", "pending"); all.put(key(id), tag); commit(player, all);
            player.sendSystemMessage(Component.literal("Recall queued. Companion will be stored when its chunk loads."));
            sync(player);
        } else if (state.equals("stored") || state.equals("revive")) {
            if(reviveInElysium(player,id,all,tag))return;
            if (state.equals("revive") && !validShrine(player)) {
                player.sendSystemMessage(Component.literal("Need Revive: place the Abyssal Companion Registry on an Abyssal Moai lectern.")); return;
            }
            if (!tag.contains("Entity", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
                player.sendSystemMessage(Component.literal("Cannot summon: this companion's saved entity data is missing. Keep the world backup and registry entry for recovery."));
                return;
            }
            ServerLevel level = player.serverLevel();
            // Check for a duplicate across every dimension before restoring the saved UUID.
            for (ServerLevel other : player.server.getAllLevels()) if (other.getEntity(id) != null) {
                player.sendSystemMessage(Component.literal("Cannot summon: an entity with this UUID is already loaded. No duplicate was created."));
                return;
            }
            BlockPos spot = player.blockPosition().offset(1,0,1);
            if (!level.getBlockState(spot).getCollisionShape(level,spot).isEmpty()) spot = player.blockPosition().above();
            if (!level.getBlockState(spot).getCollisionShape(level,spot).isEmpty()) {
                player.sendSystemMessage(Component.literal("Cannot summon: no free space beside or above you."));
                return;
            }
            AbyssalAxolotlEntity axo = ("Spectral".equals(tag.getString("Category"))||tag.getCompound("Entity").getBoolean("Spectral")?ModEntities.SPECTROLOTL:ModEntities.ABYSSAL_AXOLOTL).get().create(level);
            if (axo == null) {
                player.sendSystemMessage(Component.literal("Cannot summon: Abyssal Axolotl entity type could not be created."));
                return;
            }
            CompoundTag saved = tag.getCompound("Entity").copy();
            // Keep original snapshot intact if deserialization fails. A saved
            // entity without its type ID may still be loaded into the known type.
            try {
                axo.load(saved);
            } catch (RuntimeException ex) {
                player.sendSystemMessage(Component.literal("[Noodle Rescue] Saved companion data could not be loaded: "
                        + ex.getClass().getSimpleName() + ". See latest.log; original data preserved."));
                com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl.LOGGER.error(
                        "Saved companion deserialization failed for {} (state={})", id, state, ex);
                return;
            }
            axo.setUUID(id); axo.moveTo(spot.getX()+0.5, spot.getY(), spot.getZ()+0.5, player.getYRot(), 0);
            if (state.equals("revive")) axo.setGuarding(false);
            if (!player.getUUID().equals(axo.getOwnerUUID()) || !axo.isTame()) {
                player.sendSystemMessage(Component.literal("Cannot summon: saved companion owner/taming data does not match. Entry preserved for recovery."));
                return;
            }
            if(tag.getBoolean("ElysiumRevived"))cleanRevived(axo);
            if (!level.addFreshEntity(axo)) {
                player.sendSystemMessage(Component.literal("Cannot summon: world rejected the entity. Entry preserved for recovery."));
                return;
            }
            // The Lectern + Moai fully heals even an injured, living Noodle
            // recalled to storage. Revival already requires a valid shrine.
            // Read/load has now recalculated legacy HP and Innate bonuses.
            if (state.equals("revive") || validShrine(player)) axo.setHealth(axo.getMaxHealth());
            tag.remove("ElysiumRevived");tag.putString("State", "active"); all.put(key(id), tag); commit(player, all);
            player.sendSystemMessage(Component.literal(axo.getName().getString() + " summoned."));
        }
        sync(player);
    }
    /** Find the original pet, loading only its last known chunk on explicit owner request. */
    private static net.minecraft.world.entity.TamableAnimal findOriginal(ServerPlayer player, UUID id, CompoundTag entry) {
        for (ServerLevel level : player.server.getAllLevels()) {
            Entity loaded = level.getEntity(id);
            if (loaded instanceof net.minecraft.world.entity.TamableAnimal pet) return pet;
            if (loaded != null) return null;
        }
        if (!entry.contains("Dimension", net.minecraft.nbt.Tag.TAG_STRING) ||
                !entry.contains("X", net.minecraft.nbt.Tag.TAG_INT) ||
                !entry.contains("Y", net.minecraft.nbt.Tag.TAG_INT) ||
                !entry.contains("Z", net.minecraft.nbt.Tag.TAG_INT)) return null;
        try {
            var dimension = net.minecraft.resources.ResourceKey.create(
                    net.minecraft.core.registries.Registries.DIMENSION,
                    net.minecraft.resources.ResourceLocation.parse(entry.getString("Dimension")));
            ServerLevel level = player.server.getLevel(dimension);
            if (level == null) return null;
            BlockPos last = new BlockPos(entry.getInt("X"), entry.getInt("Y"), entry.getInt("Z"));
            if (!level.getWorldBorder().isWithinBounds(last)) return null;
            // Explicit user action: load only the last registered chunk, never scan the world.
            level.getChunkAt(last);
            Entity found = level.getEntity(id);
            return found instanceof net.minecraft.world.entity.TamableAnimal pet ? pet : null;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public static void recallNamedOnDeath(ServerPlayer p,net.minecraft.world.entity.TamableAnimal pet){var entries=all(p);var id=pet.getUUID();var entry=entries.getCompound(key(id));if(!"active".equals(entry.getString("State")))return;entry.put("Entity",pet.saveWithoutId(new CompoundTag()));entry.putString("State","stored");entries.put(key(id),entry);commit(p,entries);pet.discard();sync(p);}
    private static void actionNamedPet(ServerPlayer player, UUID id, CompoundTag all, CompoundTag tag) {
        String state = tag.getString("State");
        if(reviveInElysium(player,id,all,tag))return;
        if (state.equals("stored") || state.equals("revive")) {
            if (state.equals("revive") && !validShrine(player)) {
                player.sendSystemMessage(Component.literal("Need Revive: place the Abyssal Companion Registry on an Abyssal Moai lectern."));
                return;
            }
            if (!tag.contains("Entity", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
                player.sendSystemMessage(Component.literal("Cannot summon: saved companion snapshot missing. Registry entry preserved."));
                return;
            }
            for (ServerLevel world : player.server.getAllLevels()) if (world.getEntity(id) != null) {
                player.sendSystemMessage(Component.literal("Cannot summon: original UUID already exists. No duplicate created."));
                return;
            }
            CompoundTag saved = tag.getCompound("Entity").copy();
            String typeName = tag.getString("EntityType");
            if (typeName.isBlank()) typeName = saved.getString("id");
            var typeKey = net.minecraft.resources.ResourceLocation.tryParse(typeName);
            if (typeKey == null || !net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(typeKey)) {
                player.sendSystemMessage(Component.literal("Cannot summon: unknown saved entity type. Snapshot preserved."));
                return;
            }
            var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(typeKey);
            if (type == null) return;
            ServerLevel level = player.serverLevel();
            net.minecraft.world.entity.TamableAnimal restored = null;
            Entity candidate = type.create(level);
            if (candidate instanceof net.minecraft.world.entity.TamableAnimal pet) restored = pet;
            if (restored == null) {
                player.sendSystemMessage(Component.literal("Cannot summon: saved entity is not a tameable pet."));
                return;
            }
            try { restored.load(saved); }
            catch (RuntimeException ex) {
                com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl.LOGGER.error("Companion restoration failed for {}", id, ex);
                player.sendSystemMessage(Component.literal("Companion restoration failed; snapshot preserved. See latest.log."));
                return;
            }
            restored.setUUID(id);
            // Heal after a successful spawn, for both stored and revived companions.
            if (!restored.isTame() || !player.getUUID().equals(restored.getOwnerUUID())) {
                player.sendSystemMessage(Component.literal("Saved companion ownership mismatch; original snapshot preserved."));
                return;
            }
            BlockPos destination = safePetSpot(player, restored);
            if (destination == null) {
                player.sendSystemMessage(Component.literal("No safe space to summon companion nearby."));
                return;
            }
            restored.moveTo(destination.getX()+0.5, destination.getY(), destination.getZ()+0.5, player.getYRot(), 0);
            if(tag.getBoolean("ElysiumRevived"))cleanRevived(restored);
            if (!level.addFreshEntity(restored)) {
                player.sendSystemMessage(Component.literal("World rejected companion; saved snapshot preserved."));
                return;
            }
            // Valid Lectern + Moai summons heal living companions too;
            // ordinary non-shrine recalls/summons keep their current health.
            if (state.equals("revive") || validShrine(player)) restored.setHealth(restored.getMaxHealth());
            tag.putString("State", "active");
            tag.remove("Entity");tag.remove("ElysiumRevived");
            tag.putString("Dimension", level.dimension().location().toString());
            tag.putInt("X", destination.getX()); tag.putInt("Y", destination.getY()); tag.putInt("Z", destination.getZ());
            all.put(key(id), tag); commit(player, all);
            player.sendSystemMessage(Component.literal(restored.getName().getString() + " summoned."));
            return;
        }
        net.minecraft.world.entity.TamableAnimal pet = findOriginal(player, id, tag);
        if (pet == null) {
            tag.putString("State", "pending"); all.put(key(id), tag); commit(player, all);
            player.sendSystemMessage(Component.literal("Original companion not found in its last registered chunk. Recall queued; no duplicate created."));
            return;
        }
        if (!pet.isTame() || !player.getUUID().equals(pet.getOwnerUUID())
                || (!pet.hasCustomName() && !(pet instanceof AxolotlAllfatherEntity))) {
            player.sendSystemMessage(Component.literal("Companion ownership/name validation failed. Entry preserved."));
            return;
        }
        // Preserve the exact original entity, including UUID and entity-specific NBT.
        CompoundTag snapshot = pet.saveWithoutId(new CompoundTag());
        tag.put("Entity", snapshot);
        tag.putString("EntityType", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(pet.getType()).toString());
        tag.putString("Name", pet.getName().getString());
        copyStyledName(tag, snapshot);
        tag.putString("State", "stored");
        all.put(key(id), tag); commit(player, all);
        pet.remove(Entity.RemovalReason.DISCARDED);
        player.sendSystemMessage(Component.literal(tag.getString("Name") + " safely stored. Press Summon to bring them back."));
    }

    private static BlockPos safePetSpot(ServerPlayer owner, net.minecraft.world.entity.TamableAnimal pet) {
        ServerLevel level = owner.serverLevel();
        BlockPos origin = owner.blockPosition();
        for (int dy = 0; dy <= 2; dy++) for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            BlockPos pos = origin.offset(dx, dy, dz);
            if (!level.getWorldBorder().isWithinBounds(pos)) continue;
            if (!level.getBlockState(pos).getCollisionShape(level,pos).isEmpty()) continue;
            if (!level.getBlockState(pos.above()).getCollisionShape(level,pos.above()).isEmpty()) continue;
            if (pet instanceof AbyssalAxolotlEntity && level.getFluidState(pos).isEmpty()) continue;
            return pos;
        }
        return null;
    }

    private static void cleanRevived(net.minecraft.world.entity.LivingEntity e){
        e.clearFire();e.setRemainingFireTicks(0);e.removeAllEffects();e.setTicksFrozen(0);e.fallDistance=0;e.setAirSupply(e.getMaxAirSupply());e.setHealth(e.getMaxHealth());e.setLastHurtByMob(null);
        if(e instanceof net.minecraft.world.entity.Mob m){m.setTarget(null);m.getNavigation().stop();}
    }
    private static boolean reviveInElysium(ServerPlayer player, UUID id, CompoundTag all, CompoundTag entry) {
        if (!"revive".equals(entry.getString("State"))) return false;
        if (!com.devaxo.templeoftheaxolotl.underworld.RevivalPilgrimage.shrineOpen(player)) {com.devaxo.templeoftheaxolotl.underworld.RevivalPilgrimage.claim(player,id);sync(player);return true;}
        if (!entry.contains("Entity", net.minecraft.nbt.Tag.TAG_COMPOUND)) {player.sendSystemMessage(Component.literal("Saved companion snapshot missing; revival refused."));return true;}
        if(!com.devaxo.templeoftheaxolotl.underworld.RevivalPilgrimage.consume(player,id)){sync(player);return true;}
        var snapshot=entry.getCompound("Entity");for(String key:new String[]{"active_effects","ActiveEffects","HurtTime","HurtByTimestamp","FallDistance","TicksFrozen","Brain","AngryAt","AngerTime"})snapshot.remove(key);snapshot.putShort("Fire",(short)0);snapshot.putShort("Air",(short)300);snapshot.putFloat("Health",Math.max(1,entry.getFloat("NoodleMaxHealth")));snapshot.putShort("DeathTime",(short)0);entry.put("Entity",snapshot);entry.putBoolean("ElysiumRevived",true);entry.putString("State","stored");all.put(key(id),entry);commit(player,all);sync(player);
        com.devaxo.templeoftheaxolotl.underworld.ElysiumSanctuary.revived(player,id);
        player.sendSystemMessage(Component.literal(entry.getString("Name")+" has been restored, and awaits your call in Elysium."));return true;
    }
    private static boolean validShrine(ServerPlayer player) {return com.devaxo.templeoftheaxolotl.underworld.RevivalPilgrimage.shrineOpen(player);}
}
