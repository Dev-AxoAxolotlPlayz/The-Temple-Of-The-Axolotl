package com.devaxo.templeoftheaxolotl.cosmic;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.abyss.WatergateBlock;
import com.devaxo.templeoftheaxolotl.abyss.WatergateEntity;
import com.devaxo.templeoftheaxolotl.item.AxolitePlating;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.compass.TempleHudModules;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import com.devaxo.templeoftheaxolotl.worldgen.CelestialPalaceBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Set;

/** Out of Reach Watergate key; Moon realm arrival, oxygen atmosphere, unique palace trigger. */
public final class CosmicRealmEvents {
    public static final ResourceKey<Level> REALM = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID,"realm_of_the_cosmic"));
    private final Map<UUID,Long> cooldown = new HashMap<>();
    private final Map<UUID,Integer> oxygenTicks = new HashMap<>();
    @SubscribeEvent public void tick(ServerTickEvent.Post event) {
        long ticks=event.getServer().overworld().getGameTime();
        if(ticks%5!=0)return;
        ServerLevel overworld=event.getServer().overworld();
        ServerLevel realm=event.getServer().getLevel(REALM);
        if(realm==null)return;
        // Same physical Watergate and Jukebox key handling as Cosmic Seas/Rage.
        for(ServerPlayer player:List.copyOf(overworld.players())) {
            BlockPos center=player.blockPosition();
            if(player.isSpectator())continue;
            boolean processed=false;
            for(BlockPos pos:BlockPos.betweenClosed(center.offset(-6,-4,-6),center.offset(6,4,6))) {
                BlockState state=overworld.getBlockState(pos);
                if(!state.is(ModBlocks.ABYSSAL_WATERGATE.get()))continue;
                Direction direction=state.getValue(WatergateBlock.FACING);
                BlockPos musicPos=pos.relative(direction,2);
                var jukebox=overworld.getBlockEntity(musicPos) instanceof JukeboxBlockEntity entity ? entity : null;
                boolean playing=jukebox!=null && jukebox.getSongPlayer().isPlaying()
                        && jukebox.getTheItem().is(ModItems.DISC_OUT_OF_REACH.get());
                if(!playing && (!(overworld.getBlockEntity(pos) instanceof WatergateEntity gate) || gate.portalMode()!=3))continue;
                if(overworld.getBlockEntity(pos) instanceof WatergateEntity gate) {
                    gate.tickVisuals(playing?3:0,playing,overworld.getGameTime());
                    boolean ready=playing && gate.isPortalLit();
                    if(state.getValue(WatergateBlock.READY)!=ready)
                        overworld.setBlock(pos,state.setValue(WatergateBlock.READY,ready),3);
                    if(ready && player.level()==overworld && !player.isSpectator()
                            && cooldown.getOrDefault(player.getUUID(),0L)<=ticks
                            && insidePortal(player,pos,direction)) {
                        if(com.devaxo.templeoftheaxolotl.guide.DeveloperDimensionReset.cosmicPending(event.getServer()))continue;
                        makeSafeArrival(realm);
                        if(player.teleportTo(realm,.5,36.0,.5,Set.of(),player.getYRot(),player.getXRot())) {
                            cooldown.put(player.getUUID(),ticks+100);
                            player.displayClientMessage(Component.literal("Out of Reach opens the Realm of the Cosmic."),true);
                        }
                    }
                }
                processed=true;
                break;
            }
        }
        // Realm exploration: unlike the underwater Reserve Tank, outer-space oxygen
        // drains even when the vanilla air bar remains full.
        for(ServerPlayer player:List.copyOf(realm.players())) {
            if(player.isCreative()||player.isSpectator())continue;
            int n=oxygenTicks.merge(player.getUUID(),5,Integer::sum);
            if(n < 20)continue;
            oxygenTicks.put(player.getUUID(),n-20);
            var tank=TempleHudModules.getSlot(player,3);
            int supply=AxolitePlating.oxygen(tank);
            if(supply>0) {
                if(!CosmicOxygenUpgrade.conserve(player,realm.random)) {
                    AxolitePlating.oxygen(tank,supply-1);
                    TempleHudModules.storeSlot(player,3,tank);
                }
            } else {
                // Void has no breathable air. Damage only while O2 remains exhausted.
                player.hurt(realm.damageSources().drown(),2.0f);
            }
        }
        if(ticks%20==0) {
            BlockPos center=palaceCenter(realm);
            for(ServerPlayer player:List.copyOf(realm.players())) {
                if(player.blockPosition().distSqr(center) > 230L*230L)continue;
                var state=CosmicPalaceState.get(realm);
                if(state.started())break;
                if(CelestialPalaceBuilder.begin(realm,center)) {
                    state.markStarted();
                    TempleOfTheAxolotl.LOGGER.info("Realm of the Cosmic: unique palace begins near {}",center);
                }
                break;
            }
        }
    }
    public static BlockPos palaceCenter(ServerLevel realm) {
        long random=realm.getSeed() ^ 0x4C55A2ED108L;
        double angle=Math.floorMod(random, 100000) * (Math.PI*2 / 100000.0);
        return new BlockPos((int)Math.round(Math.cos(angle)*500),36,(int)Math.round(Math.sin(angle)*500));
    }
    private static boolean insidePortal(ServerPlayer player,BlockPos pos,Direction direction) {
        double dx=player.getX()-(pos.getX()+.5), dz=player.getZ()-(pos.getZ()+.5);
        double lat=direction.getAxis()==Direction.Axis.Z?dx:dz;
        double dep=direction.getAxis()==Direction.Axis.Z?dz:dx;
        return Math.abs(lat)<=1.5&&Math.abs(dep)<=.22&&player.getBoundingBox().maxY>pos.getY()
                && player.getBoundingBox().minY<pos.getY()+4;
    }
    public static void makeSafeArrival(ServerLevel realm) {
        // The first portal arrival prepares a small permanent moon-stone landing pad.
        // Never touches chunks outside the arrival neighborhood.
        for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++) {
            for(int y=31;y<=34;y++)realm.setBlock(new BlockPos(x,y,z),CosmicFloraBlocks.get("cosmic_sandstone").get().defaultBlockState(),3);
            for(int y=35;y<=39;y++)realm.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),3);
        }
        // Permanent, unbreakable extraction point on the original safe arrival platform.
        // Separate from the player's own respawn destination and cannot be crafted.
        realm.setBlock(new BlockPos(-3,35,0),CosmicFloraBlocks.COSMIC_EXTRACTION_ANCHOR.get().defaultBlockState(),3);
    }
}
