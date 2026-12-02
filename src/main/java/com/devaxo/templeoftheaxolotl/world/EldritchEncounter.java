package com.devaxo.templeoftheaxolotl.world;
import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import com.devaxo.templeoftheaxolotl.block.EldritchWatersPortalBlock;
import com.devaxo.templeoftheaxolotl.entity.*;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class EldritchEncounter extends SavedData {
    private UUID boss;
    private int bossChunkX=0, bossChunkZ=9;
    private long clearedAt = -1;
    // Persisted deadline: a 10-second post-victory phase, independent of entity lifetime.
    private long extractAt = -1;
    private static final String PENDING = "TotaEldritchPendingExtraction";
    public static final String REENTRY_LOCK = "TotaEldritchRequiresPortalExit";
    public static EldritchEncounter get(ServerLevel level) { return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(EldritchEncounter::new,EldritchEncounter::load),"tota_eldritch_encounter"); }
    private static EldritchEncounter load(CompoundTag t, HolderLookup.Provider p) { var s=new EldritchEncounter(); if(t.hasUUID("Boss")) s.boss=t.getUUID("Boss"); if(t.contains("BossChunkX")){s.bossChunkX=t.getInt("BossChunkX");s.bossChunkZ=t.getInt("BossChunkZ");} if(t.contains("ClearedAt")) s.clearedAt=t.getLong("ClearedAt"); if(t.contains("ExtractAt")) s.extractAt=t.getLong("ExtractAt"); return s; }
    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider p) { if(boss!=null)t.putUUID("Boss",boss); t.putInt("BossChunkX",bossChunkX);t.putInt("BossChunkZ",bossChunkZ);t.putLong("ClearedAt",clearedAt); t.putLong("ExtractAt",extractAt); return t; }
    public boolean owns(UUID id) { return id.equals(boss); }
    public boolean active() { return boss!=null; }
    public boolean closing() { return extractAt >= 0; }
    public static boolean arena(ServerLevel s) { return s.dimension().equals(EldritchWatersPortalBlock.DIMENSION); }
    public static List<net.minecraft.server.level.ServerPlayer> participants(ServerLevel s) { return s.players().stream().filter(p->p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&Math.abs(p.getX())<128&&Math.abs(p.getZ())<128).toList(); }
    public static void ensure(ServerLevel s) { var state=get(s); if(state.active() || state.closing())return; for(Entity e:s.getAllEntities()) if(e instanceof AxoCthuluEntity b && b.isAlive()){ state.boss=b.getUUID();state.bossChunkX=b.chunkPosition().x;state.bossChunkZ=b.chunkPosition().z;state.setDirty();return; } var b=ModEntities.AXOCTHULU.get().create(s); if(b!=null){ b.moveTo(.5,2,80.5,180,0); s.getChunk(b.chunkPosition().x,b.chunkPosition().z); if(s.addFreshEntity(b)){b.beginEncounter();state.boss=b.getUUID();state.bossChunkX=b.chunkPosition().x;state.bossChunkZ=b.chunkPosition().z;state.setDirty();} } }
    @SubscribeEvent public static void join(EntityJoinLevelEvent e) { if(!(e.getLevel() instanceof ServerLevel s)||!arena(s)||e.getEntity() instanceof Player)return; var state=get(s); Entity entity=e.getEntity(); if(entity instanceof AxoCthuluEntity b){ if(state.closing()){e.setCanceled(true);return;} if(state.active()&&!state.owns(b.getUUID())){e.setCanceled(true);return;} if(!state.active() && state.clearedAt>=0 && e.loadedFromDisk()){e.setCanceled(true);return;} state.boss=b.getUUID();state.bossChunkX=b.chunkPosition().x;state.bossChunkZ=b.chunkPosition().z;state.setDirty(); } else if(entity.getPersistentData().hasUUID("EldritchOwner")&&!state.owns(entity.getPersistentData().getUUID("EldritchOwner"))) e.setCanceled(true); }
    @SubscribeEvent public static void keepBossTicking(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel s) || !arena(s) || s.getGameTime()%20!=0 || s.players().stream().noneMatch(p->p.isAlive()&&!p.isSpectator())) return;
        var state=get(s); if (!state.active()) return;
        if (s.getEntity(state.boss) instanceof AxoCthuluEntity b) {
            var pos=b.chunkPosition();
            if(state.bossChunkX!=pos.x || state.bossChunkZ!=pos.z) {state.bossChunkX=pos.x;state.bossChunkZ=pos.z;state.setDirty();}
        }
        s.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.POST_TELEPORT,new net.minecraft.world.level.ChunkPos(state.bossChunkX,state.bossChunkZ),2,0);
    }
    @SubscribeEvent public static void death(LivingDeathEvent e) { if(!(e.getEntity().level() instanceof ServerLevel s)||!arena(s))return; var state=get(s); Entity entity=e.getEntity(); if(state.boss!=null && s.getEntity(state.boss) instanceof AxoCthuluEntity b) b.forgetSummon(entity.getUUID()); }
    /** Admin removal is not encounter success: clear the active boss without awarding victory. */
    public void administrativeRemove(UUID id) {
        if (owns(id)) { boss = null; setDirty(); }
    }
    /** Boss kill begins an idempotent ten-second closing sequence; never spawn waves during it. */
    public void complete(UUID id, ServerLevel s) {
        if (!owns(id) || closing()) return;
        boss = null;
        clearedAt = s.getGameTime();
        extractAt = s.getGameTime() + 200;
        setDirty();
        for (ServerPlayer player : List.copyOf(s.players())) {
            player.getPersistentData().putBoolean(PENDING, true);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                    new com.devaxo.templeoftheaxolotl.network.EldritchMusicStatePayload(true));
            player.displayClientMessage(Component.literal("AxoCthulu has fallen. Extracting in 10 seconds..."), false);
        }
    }

    /** Overworld bed respawn if currently valid, otherwise a safe Overworld world-spawn position. */
    public static boolean extract(ServerPlayer player) {
        ServerLevel arena = player.serverLevel();
        if (!arena(arena)) return false;
        ServerLevel home = player.server.overworld();
        BlockPos safe = null;
        BlockPos bed = player.getRespawnPosition();
        if (bed != null && player.getRespawnDimension().equals(Level.OVERWORLD)
                && home.getBlockState(bed).is(BlockTags.BEDS)) {
            safe = safeStandNear(home, bed, 2);
        }
        if (safe == null) {
            BlockPos spawn = home.getSharedSpawnPos();
            safe = safeStandNear(home, spawn, 12);
            if (safe == null)
                safe = safeStandNear(home, home.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn), 12);
        }
        if (safe == null) {
            player.sendSystemMessage(Component.literal("Eldritch extraction delayed: no safe Overworld spawn location found."));
            return false;
        }
        boolean ok = player.teleportTo(home, safe.getX() + .5, safe.getY(), safe.getZ() + .5,
                Set.of(), player.getYRot(), player.getXRot());
        if (ok) {
            var data = player.getPersistentData();
            data.remove(PENDING);
            data.putBoolean(REENTRY_LOCK, true);
            data.remove("TotaEldritchReturnDimension");
            data.remove("TotaEldritchReturnX");
            data.remove("TotaEldritchReturnY");
            data.remove("TotaEldritchReturnZ");
        }
        return ok;
    }

    private static BlockPos safeStandNear(ServerLevel world, BlockPos anchor, int radius) {
        for (int r = 0; r <= radius; r++)
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                for (int dy = -3; dy <= 3; dy++) {
                    BlockPos feet = anchor.offset(dx, dy, dz);
                    if (feet.getY() <= world.getMinBuildHeight()+1 || feet.getY() >= world.getMaxBuildHeight()-2) continue;
                    var below = world.getBlockState(feet.below());
                    if (!below.isFaceSturdy(world, feet.below(), Direction.UP)) continue;
                    if (!world.getBlockState(feet).getCollisionShape(world, feet).isEmpty()) continue;
                    if (!world.getBlockState(feet.above()).getCollisionShape(world, feet.above()).isEmpty()) continue;
                    if (!world.getFluidState(feet).isEmpty() || !world.getFluidState(feet.above()).isEmpty()) continue;
                    if (below.is(Blocks.MAGMA_BLOCK) || below.is(Blocks.CAMPFIRE) || below.is(Blocks.SOUL_CAMPFIRE)) continue;
                    return feet;
                }
            }
        return null;
    }

    @SubscribeEvent public static void closingTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel s) || !arena(s)) return;
        var state = get(s);
        // Every second, sync the saved arena state to anyone here. This also
        // covers late joiners/reconnects and renewed fights after an old victory.
        if (s.getGameTime() % 20 == 0 && !s.players().isEmpty()) {
            boolean silenced = state.closing() || (state.clearedAt >= 0 && !state.active());
            for (ServerPlayer player : List.copyOf(s.players())) {
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                        new com.devaxo.templeoftheaxolotl.network.EldritchMusicStatePayload(silenced));
            }
        }
        // Reconnecting during/after the countdown must never strand someone inside the cleared arena.
        if (!state.closing()) {
            if (state.clearedAt >= 0 && !state.active())
                for (ServerPlayer player : List.copyOf(s.players())) extract(player);
            else for (ServerPlayer player : List.copyOf(s.players()))
                if (player.getPersistentData().getBoolean(PENDING)) extract(player);
            return;
        }
        long remaining = state.extractAt - s.getGameTime();
        if (remaining > 0) {
            if (remaining % 20 == 0)
                for (ServerPlayer player : List.copyOf(s.players())) {
                    player.getPersistentData().putBoolean(PENDING, true);
                    player.displayClientMessage(Component.literal("Extraction in " + (remaining / 20) + "s"), true);
                }
            return;
        }
        for (ServerPlayer player : List.copyOf(s.players())) extract(player);
        // If any players could not be moved, keep retrying instead of clearing beneath them.
        if (!s.players().isEmpty()) return;
        var leftover = new ArrayList<Entity>();
        for (Entity entity : s.getAllEntities()) if (!(entity instanceof Player)) leftover.add(entity);
        for (Entity entity : leftover) entity.discard();
        state.boss = null;
        state.extractAt = -1;
        state.setDirty();
    }

    @SubscribeEvent public static void commands(RegisterCommandsEvent e){com.devaxo.templeoftheaxolotl.guide.DevCommands.register(e,Commands.literal("tota_dev").requires(src->src.hasPermission(2)).then(Commands.literal("eldritchwaters").then(Commands.literal("clearentities").executes(ctx->{var s=ctx.getSource().getServer().getLevel(EldritchWatersPortalBlock.DIMENSION);if(s==null)return 0;var state=get(s);var list=new ArrayList<Entity>();for(Entity entity:s.getAllEntities())if(!(entity instanceof Player))list.add(entity);for(Entity entity:list)entity.discard();state.boss=null;state.clearedAt=s.getGameTime();state.extractAt=-1;state.setDirty();for(ServerPlayer player:List.copyOf(s.players())) extract(player);int count=list.size();ctx.getSource().sendSuccess(()->Component.literal("Eldritch Waters: cleared "+count+" loaded non-player entities; old bosses rejected on reload."),true);return count;}))));}
}
