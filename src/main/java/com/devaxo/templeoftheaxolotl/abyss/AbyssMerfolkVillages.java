package com.devaxo.templeoftheaxolotl.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ServerLevel;
import com.devaxo.templeoftheaxolotl.entity.ModEntities;
import com.devaxo.templeoftheaxolotl.entity.MerolotlEntity;
import java.util.function.BiConsumer;

/** Deterministic, chunk-local underwater merfolk archipelagos.
 * Called after the Abyss terrain painter, before its completed-chunk marker is set.
 * Each island is entirely within one chunk; no cross-chunk write or chunk load.
 */
public final class AbyssMerfolkVillages {
    private AbyssMerfolkVillages() {}
    private static final int CELL = 24;
    private static double random(int x, int z, long salt) {
        long n = ((long)x * 341873128712L) ^ ((long)z * 132897987541L) ^ salt;
        n ^= n >>> 33; n *= 0xff51afd7ed558ccdL;
        n ^= n >>> 33; n *= 0xc4ceb9fe1a85ec53L;
        n ^= n >>> 33;
        return ((n >>> 11) & ((1L << 53)-1)) / (double)(1L << 53);
    }
    private static int anchorX(int cellX,int cellZ) { return cellX*CELL + 9 + (int)(random(cellX,cellZ,72002)*5); }
    private static int anchorZ(int cellX,int cellZ) { return cellZ*CELL + 9 + (int)(random(cellX,cellZ,72003)*5); }
    /** Deterministic whimsical Atlantis variant; existing Merolotl ruins retain their identity. */
    private static boolean atlanteanVillage(int sx,int sz){
        return random(Math.floorDiv(sx,CELL),Math.floorDiv(sz,CELL),73314)<.38;
    }
    private static int villageCount(int cellX, int cellZ) {
        return 5 + (int)(random(cellX, cellZ, 72020) * 6);
    }
    // Larger settlements occupy wider archipelagos; all islands stay inside the cell.
    private static int islandStep(int count) {
        return 2; // Keep neighboring village chunks within 32 blocks; house count still varies.
    }
    /** 5-10 islands, one per selected chunk, with a guaranteed central hall. */
    private static boolean occupied(int cellX,int cellZ,int dx,int dz) {
        if (Math.abs(dx)>2 || Math.abs(dz)>2) return false;
        if (dx==0 && dz==0) return true;
        int count=villageCount(cellX,cellZ);
        int rank=0;
        double value=random(cellX*17+dx,cellZ*19+dz,72021);
        for(int a=-2;a<=2;a++) for(int b=-2;b<=2;b++) {
            if(a==0 && b==0) continue;
            if(random(cellX*17+a,cellZ*19+b,72021)<value) rank++;
        }
        return rank<count-1;
    }
    private static boolean isVillageChunk(ChunkPos cp) {
        int cx=Math.floorDiv(cp.x,CELL),cz=Math.floorDiv(cp.z,CELL);
        if(random(cx,cz,72001)>.55) return false;
        if(Math.abs(cp.x)<7 && Math.abs(cp.z)<7) return false;
        int count=villageCount(cx,cz);
        int step=islandStep(count);
        int dx=cp.x-anchorX(cx,cz), dz=cp.z-anchorZ(cx,cz);
        if (dx%step!=0 || dz%step!=0) return false;
        return occupied(cx,cz,dx/step,dz/step);
    }
    private static boolean selectedLoreHouse(ChunkPos cp) {
        int cx = Math.floorDiv(cp.x, CELL), cz = Math.floorDiv(cp.z, CELL);
        if (random(cx, cz, 73100) >= .35) return false;
        int step = islandStep(villageCount(cx, cz));
        int ax = anchorX(cx, cz), az = anchorZ(cx, cz);
        double best = Double.POSITIVE_INFINITY;
        int chosenX = Integer.MIN_VALUE, chosenZ = Integer.MIN_VALUE;
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            if (dx == 0 && dz == 0) continue; // Choose a house, not the central hall.
            if (!occupied(cx, cz, dx, dz)) continue;
            int x = ax + dx * step, z = az + dz * step;
            double score = random(x, z, 73101);
            if (score < best) { best = score; chosenX = x; chosenZ = z; }
        }
        return cp.x == chosenX && cp.z == chosenZ;
    }
    public static void paint(LevelChunk chunk, ChunkPos cp) {
        if(!isVillageChunk(cp))return;
        int cx=Math.floorDiv(cp.x,CELL),cz=Math.floorDiv(cp.z,CELL);
        boolean central=cp.x==anchorX(cx,cz)&&cp.z==anchorZ(cx,cz);
        int x=cp.getMinBlockX()+8,z=cp.getMinBlockZ()+8;
        int y=145+(int)(random(cp.x,cp.z,72006)*17);
        buildIsland((pos,state)->chunk.setBlockState(pos,state,false),x,y,z,central,cp.x,cp.z);
        // One possible lore block per village, in a deterministic eligible house.
        if (selectedLoreHouse(cp)) {
            chunk.setBlockState(new BlockPos(x, y + 1, z),
                    com.devaxo.templeoftheaxolotl.registry.ModBlocks.ABYSSAL_LORE_BLOCK.get()
                    .defaultBlockState().setValue(
                    com.devaxo.templeoftheaxolotl.lore.AbyssalLoreBlock.FACING,
                    Direction.NORTH), false);
        }
    }
    private static void put(BiConsumer<BlockPos,BlockState> writer,int x,int y,int z,BlockState state) {
        writer.accept(new BlockPos(x,y,z),AbyssWorldgenWaterlogging.wet(state));
    }
    private static void buildIsland(BiConsumer<BlockPos,BlockState> writer,int x,int y,int z,boolean central,int seedX,int seedZ) {
        buildIsland(writer,x,y,z,central,seedX,seedZ,null,true);
    }
    /** Shared architecture for registered worldgen; no chunk-loading or server-level casts. */
    public static void paintWorldgenIsland(BiConsumer<BlockPos,BlockState> writer,
            int x,int y,int z,boolean central,int sx,int sz,boolean atlantean,boolean ruined) {
        BiConsumer<BlockPos,BlockState> output = ruined ? (pos,state) -> {
            boolean fragile=state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE)
                    && !state.is(Blocks.CHEST) && !state.is(Blocks.SEA_LANTERN);
            boolean broken=fragile && pos.getY()>y
                    && random(pos.getX(),pos.getZ(),pos.getY()*1009L+72089)<.33;
            writer.accept(pos,AbyssWorldgenWaterlogging.wet(broken?Blocks.WATER.defaultBlockState():state));
        } : writer;
        buildIsland(output,x,y,z,central,sx,sz,atlantean,!ruined);
    }
    private static int houseHalf(boolean central,int sx,int sz,boolean atlantean){
        if(central)return 3;
        if(!atlantean)return 2;
        double r=random(sx,sz,73614);
        return r<.34?2:r<.72?3:4;
    }
    private static void buildIsland(BiConsumer<BlockPos,BlockState> writer,int x,int y,int z,
                                   boolean central,int seedX,int seedZ,Boolean forcedAtlantean,boolean includeAltar) {
        boolean atlantean=forcedAtlantean==null?atlanteanVillage(seedX,seedZ):forcedAtlantean.booleanValue();
        int half=houseHalf(central,seedX,seedZ,atlantean);
        int radius=central?9:atlantean?half==2?7:half==3?10:13:6;
        // Larger houses get wider and deeper organically tapered island bases,
        // not oversized roofs hanging over tiny fixed-radius rocks.
        // Round, noisy rock underside with an organically tapered tip.
        for(int ox=-radius;ox<=radius;ox++) for(int oz=-radius;oz<=radius;oz++) {
            double r=Math.sqrt(ox*ox+oz*oz);
            double edge=radius-.55 + (random(x+ox,z+oz,72007)-.5)*1.2;
            if(r>edge) continue;
            int lower=y-3-(int)Math.min(12,Math.max(0,(radius-r)*1.1));
            int upper=y-1;
            for(int h=lower;h<=upper;h++) {
                double narrowing = Math.max(0, (lower+2-h)*.24);
                if(r+narrowing>edge) continue;
                BlockState rock = random(x+ox+h,z+oz,72008)<.20
                    ? Blocks.PRISMARINE.defaultBlockState()
                    : random(x+ox+h,z+oz,72009)<.35
                        ? Blocks.ANDESITE.defaultBlockState():Blocks.STONE.defaultBlockState();
                put(writer,x+ox,h,z+oz,rock);
            }
            put(writer,x+ox,y,z+oz,
                    random(x+ox,z+oz,72010)<.25 ? Blocks.PRISMARINE.defaultBlockState()
                    : Blocks.DARK_PRISMARINE.defaultBlockState());
        }
        // Compact, open-water dwelling. No dry interior, doors or obstructed swimming entry.
        int roofBase=3+(atlantean && !central?half-1:0);
        // Weighted building types: cottages common; smithies and storehouses repeat freely.
        int building = buildingType(central, seedX, seedZ);
        BlockState wall = atlantean
                ? (central ? com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks.get("polished_emerald").defaultBlockState()
                   : building==2 ? Blocks.PINK_TERRACOTTA.defaultBlockState()
                   : building==1 ? Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState()
                   : Blocks.CYAN_TERRACOTTA.defaultBlockState())
                : central ? Blocks.PRISMARINE_BRICKS.defaultBlockState()
                : building == 1 ? Blocks.PRISMARINE_BRICKS.defaultBlockState()
                : building == 2 ? Blocks.CUT_SANDSTONE.defaultBlockState()
                : random(seedX,seedZ,72011)<.5 ? Blocks.CUT_SANDSTONE.defaultBlockState()
                : Blocks.PRISMARINE.defaultBlockState();
        for(int ox=-half;ox<=half;ox++) for(int oz=-half;oz<=half;oz++) {
            boolean rim=Math.abs(ox)==half || Math.abs(oz)==half;
            if(!rim) continue;
            for(int h=1;h<=roofBase;h++) {
                // Wide, three-block-high swim entrance on the south face.
                if(oz==half && Math.abs(ox)<=1) continue;
                // Open windows on other sides.
                if(h==2 && ((ox==0 && Math.abs(oz)==half) || (oz==0 && Math.abs(ox)==half))) continue;
                put(writer,x+ox,y+h,z+oz,
                    atlantean && !central && Math.abs(ox)==half && Math.abs(oz)==half
                        ? Blocks.STRIPPED_WARPED_STEM.defaultBlockState() : wall);
            }
        }
        // Two robust roof styles from the approved village planning: gabled
        // ridges or stepped flat-block pyramids. NO stairs or stair rotations.
        // Both variants use only slab and full-block architecture.
        int roofStyle=(int)(random(seedX,seedZ,72031)*2);
        BlockState trim=atlantean ? com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks.get("polished_emerald_bricks").defaultBlockState()
                : Blocks.DARK_PRISMARINE.defaultBlockState();
        BlockState slab=(atlantean ? com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks.get("polished_emerald_bricks_slab")
                : Blocks.PRISMARINE_BRICK_SLAB).defaultBlockState();
        if(slab.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED))
            slab=slab.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED,true);
        int roofY=y+roofBase+1;
        if (central) {
            for(int ox=-half-1;ox<=half+1;ox++)for(int oz=-half-1;oz<=half+1;oz++){
                if(Math.abs(ox)==half+1 && Math.abs(oz)==half+1)continue;
                put(writer,x+ox,roofY,z+oz,Math.abs(ox)==half+1 || Math.abs(oz)==half+1?slab:trim);
            }
            for(int ox=-half;ox<=half;ox++)for(int oz=-half;oz<=half;oz++)
                put(writer,x+ox,roofY+1,z+oz,trim);
            put(writer,x,roofY+2,z,Blocks.SEA_LANTERN.defaultBlockState());
        } else if(roofStyle==0) {
            // Original Axoluthu roofing grammar, used for BOTH Atlantean and
            // ordinary Merolotl village residences: each MIRRORED slope rises
            // one block per course, with bottom-slab, block, block repeating.
            // Fill beneath every top course so no roof row floats in the water.
            boolean ridgeNorthSouth=random(seedX,seedZ,72034)<.5;
            int eave=half+1;
            for(int parallel=-eave;parallel<=eave;parallel++)
                for(int across=-eave;across<=eave;across++) {
                    int rise=eave-Math.abs(across);
                    int ox=ridgeNorthSouth?across:parallel;
                    int oz=ridgeNorthSouth?parallel:across;
                    for(int fill=0;fill<rise;fill++)
                        put(writer,x+ox,roofY+fill,z+oz,trim);
                    put(writer,x+ox,roofY+rise,z+oz,(rise%3==0)?slab:trim);
                }
        } else {
            // Slab eave around connected FULL-BLOCK pyramid tiers, not floating
            // unsupported perimeter rings. Every surface is waterlogged as needed.
            int eave=half+1;
            for(int layer=0;layer<=eave;layer++) {
                int tierRadius=eave-layer;
                for(int ox=-tierRadius;ox<=tierRadius;ox++)for(int oz=-tierRadius;oz<=tierRadius;oz++) {
                    boolean perimeter=Math.abs(ox)==tierRadius||Math.abs(oz)==tierRadius;
                    put(writer,x+ox,roofY+layer,z+oz,layer==0&&perimeter?slab:trim);
                }
            }
            put(writer,x,roofY+eave+1,z,Blocks.SEA_LANTERN.defaultBlockState());
        }
        // Chest alcoves inside the rear wall; loot is attached after terrain painting.
        BlockState inwardChest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
        put(writer,x-half+1,y+1,z-half+1,inwardChest);
        if(central || building == 1 || building == 2 || random(seedX,seedZ,72032)<.35)
            put(writer,x+half-1,y+1,z-half+1,inwardChest);
        // Functional decoration makes the specialty houses recognizable.
        if (building == 1) {
            put(writer,x,y+1,z-half+1,Blocks.SMITHING_TABLE.defaultBlockState());
        } else if (building == 2) {
            put(writer,x,y+1,z-half+1,jobState(Blocks.BARREL, Direction.SOUTH));
        }
        put(writer,x-half,y+2,z-half,Blocks.SEA_LANTERN.defaultBlockState());
        put(writer,x+half,y+2,z-half,Blocks.SEA_LANTERN.defaultBlockState());
        if(atlantean){
            // Whimsical shell-market ornamentation, glowing lanterns, and garden planters.
            // Existing open-water doors and loot alcoves remain accessible.
            put(writer,x-half-2,y,z,Blocks.PRISMARINE_BRICKS.defaultBlockState());
            put(writer,x-half-2,y+1,z,Blocks.BRAIN_CORAL_BLOCK.defaultBlockState());
            put(writer,x+half+2,y,z,Blocks.PRISMARINE_BRICKS.defaultBlockState());
            put(writer,x+half+2,y+1,z,Blocks.BUBBLE_CORAL_BLOCK.defaultBlockState());
            put(writer,x,y+7,z,Blocks.SEA_LANTERN.defaultBlockState());

            // Every residential district has a real vanilla job site/POI.
            if(building==0)put(writer,x,y+1,z-half+1,Blocks.COMPOSTER.defaultBlockState());
            else if(building==3)put(writer,x,y+1,z-half+1,jobState(Blocks.LECTERN, Direction.SOUTH));
            // One workstation per resident: previous village houses generated a
            // single POI but could spawn two merchants, stranding the second.
            put(writer,x-1,y+1,z+1,jobState(jobBlock(building),Direction.NORTH));
            // A valid two-block vanilla bed, so village residents can claim a home.
            put(writer,x+1,y+1,z,Blocks.CYAN_BED.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.BedBlock.FACING,Direction.SOUTH)
                    .setValue(net.minecraft.world.level.block.BedBlock.PART,
                            net.minecraft.world.level.block.state.properties.BedPart.FOOT));
            put(writer,x+1,y+1,z+1,Blocks.CYAN_BED.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.BedBlock.FACING,Direction.SOUTH)
                    .setValue(net.minecraft.world.level.block.BedBlock.PART,
                            net.minecraft.world.level.block.state.properties.BedPart.HEAD));
        }
        // Village identity: elevated radius-2 Pearl Altar over the center pavilion,
        // surrounded by side sea-lantern pillars. Ruined variant omits this altar entirely.
        if (central && includeAltar) {
            BlockState pedestal = com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks.get(
                    atlantean ? "polished_emerald_bricks" : "polished_pearl_bricks").defaultBlockState();
            BlockState pearl = com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks.get("pearl").defaultBlockState();
            for(int dx=-3;dx<=3;dx++)for(int dz=-3;dz<=3;dz++){
                if(dx*dx+dz*dz<=12)put(writer,x+dx,y+7,z+dz,pedestal);
            }
            put(writer,x,y+8,z,pedestal);
            for (int dx=-2;dx<=2;dx++)for(int dy=-2;dy<=2;dy++)for(int dz=-2;dz<=2;dz++) {
                if(dx*dx+dy*dy+dz*dz<=4)put(writer,x+dx,y+11+dy,z+dz,pearl);
            }
            for (int dx : new int[]{-4,4}) {
                put(writer,x+dx,y+7,z,pedestal);
                for(int h=8;h<=12;h++)
                    put(writer,x+dx,y+h,z,Blocks.SEA_LANTERN.defaultBlockState());
                put(writer,x+dx,y+13,z,pedestal);
            }
        }
        // Small illuminated coral garden, kept away from the entry.
        put(writer,x-half-1,y+1,z,Blocks.SEA_PICKLE.defaultBlockState());
        put(writer,x+half+1,y+1,z,Blocks.SEA_PICKLE.defaultBlockState());
    }
    /** Barrel and lectern fronts face the room center, including secondary job sites. */
    private static BlockState jobState(net.minecraft.world.level.block.Block block,Direction inward) {
        return inwardFacing(block.defaultBlockState(),inward);
    }
    // Existing workstations keep their other state (e.g. a lectern's HAS_BOOK).
    private static BlockState inwardFacing(BlockState state,Direction inward) {
        if (state.getBlock() instanceof net.minecraft.world.level.block.BarrelBlock)
            return state.setValue(net.minecraft.world.level.block.BarrelBlock.FACING,inward);
        if (state.getBlock() instanceof net.minecraft.world.level.block.LecternBlock)
            return state.setValue(net.minecraft.world.level.block.LecternBlock.FACING,inward);
        return state;
    }
    private static net.minecraft.world.level.block.Block jobBlock(int building) {
        return switch(building){
            case 1 -> Blocks.SMITHING_TABLE;
            case 2 -> Blocks.BARREL;
            case 3 -> Blocks.LECTERN;
            default -> Blocks.COMPOSTER;
        };
    }

    /**
     * Register the actual placed POIs (the painter writes straight into LevelChunk),
     * and repair an older one-workstation house without replacing player blocks.
     * Only a known house whose original workstation still exists is repaired.
     */
    private static void ensureAtlanteanJobs(ServerLevel level,int x,int y,int z,boolean central,int sx,int sz){
        // The structure registry selects the settlement type; do not randomize it again.
        int half=houseHalf(central,sx,sz,true);
        int building=buildingType(central,sx,sz);
        var block=jobBlock(building);
        BlockPos primary=new BlockPos(x,y+1,z-half+1);
        BlockPos secondary=new BlockPos(x-1,y+1,z+1);
        // If the primary site has been altered, leave this house alone.
        if(!level.getBlockState(primary).is(block))return;
        // Fix existing generated workstation orientation, not just future houses.
        BlockState oldPrimary=level.getBlockState(primary);
        BlockState primaryCorrect=inwardFacing(oldPrimary,Direction.SOUTH);
        if (!oldPrimary.equals(primaryCorrect))
            level.setBlock(primary,primaryCorrect,3);
        if(level.getBlockState(secondary).is(Blocks.WATER))
            level.setBlock(secondary,jobState(block,Direction.NORTH),3);
        else if(level.getBlockState(secondary).is(block)) {
            BlockState oldSecondary=level.getBlockState(secondary);
            BlockState secondaryCorrect=inwardFacing(oldSecondary,Direction.NORTH);
            if(!oldSecondary.equals(secondaryCorrect))level.setBlock(secondary,secondaryCorrect,3);
        }
        registerPoi(level,primary);
        if(level.getBlockState(secondary).is(block))registerPoi(level,secondary);
    }
    private static void registerPoi(ServerLevel level,BlockPos pos){
        var manager=level.getPoiManager();
        if(manager.getType(pos).isPresent())return;
        net.minecraft.world.entity.ai.village.poi.PoiTypes.forState(level.getBlockState(pos))
                .ifPresent(poi->manager.add(pos,poi));
    }
    /** Registered villages are initialized directly; no legacy-chunk repair path. */
    public static void repairNearbyJobs(ServerLevel level, BlockPos citizen) {
        // Deliberately no legacy migration: new-world structure starts own their POIs.
    }
    // 0: residence, 1: smithy, 2: storehouse, 3: gathering hall.
    private static int buildingType(boolean central, int sx, int sz) {
        if (central) return 3;
        double roll = random(sx, sz, 72040);
        return roll < .58 ? 0 : roll < .80 ? 1 : roll < .94 ? 2 : 0;
    }
    /** Spawn residents and initialize loot after each island is painted. */
    /** New registered pieces stamp a tiny marker below each island, not a chunk-load trigger. */
    public static void populate(ServerLevel level, ChunkPos cp) {
        int x=cp.getMinBlockX()+8,z=cp.getMinBlockZ()+8;
        for(int y=145;y<=161;y++){
            BlockPos mark=new BlockPos(x,y-13,z);
            BlockState marker=level.getBlockState(mark);
            boolean atlantis=marker.is(com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks.get("polished_emerald"))
                    ||marker.is(com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks.get("polished_emerald_bricks"));
            boolean merfolk=marker.is(com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks.get("pearl"))
                    ||marker.is(com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks.get("polished_pearl"));
            if(!atlantis && !merfolk)continue;
            boolean central=marker.is(com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks.get("polished_emerald_bricks"))
                    ||marker.is(com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks.get("polished_pearl"));
            BlockPos done=mark.east();
            if(level.getBlockState(done).is(Blocks.CHISELED_QUARTZ_BLOCK))return;
            // Set this sentinel first, so a failed/retried tick never duplicates mobs or loot.
            level.setBlock(done,Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState(),3);
            placeLoot(level,x,y,z,central,cp.x,cp.z,atlantis);
            if(atlantis){
                ensureAtlanteanJobs(level,x,y,z,central,cp.x,cp.z);
                spawnAtlanteans(level,x+.5,y+2,z+.5,central,cp.x,cp.z);
            } else {
                spawnResidents(level,x+.5,y+2,z+.5,cp.x,cp.z);
                if(central)spawnVillageGuardians(level,x+.5,z+.5,cp.x,cp.z);
            }
            return;
        }
    }
    private static void placeLoot(ServerLevel level,int x,int y,int z,boolean central,int sx,int sz,boolean atlantean) {
        int half=houseHalf(central,sx,sz,atlantean);
        setLoot(level,new BlockPos(x-half+1,y+1,z-half+1),sx,sz,0);
        if(central || buildingType(central,sx,sz)==1 || buildingType(central,sx,sz)==2 || random(sx,sz,72032)<.35)
            setLoot(level,new BlockPos(x+half-1,y+1,z-half+1),sx,sz,1);
    }
    private static void setLoot(ServerLevel level,BlockPos pos,int sx,int sz,int slot) {
        BlockEntity entity=level.getBlockEntity(pos);
        if(entity instanceof RandomizableContainerBlockEntity container) {
            // Smithies have better odds; ordinary houses remain mostly T3.
            boolean smithy = buildingType(false,sx,sz)==1;
            boolean rare=random(sx+slot*71,sz,72033)<(smithy ? .30 : .16);
            ResourceLocation id=ResourceLocation.fromNamespaceAndPath(
                "temple_of_the_axolotl",rare?"chests/merfolk_village_t4":"chests/merfolk_village_t3");
            ResourceKey<LootTable> key=ResourceKey.create(Registries.LOOT_TABLE,id);
            container.setLootTable(key,level.getRandom().nextLong());
            container.setChanged();
        }
    }
    private static void spawnAtlanteans(ServerLevel level,double x,double y,double z,boolean central,int sx,int sz){
        int count=1+(random(sx,sz,73421)<.65?1:0);
        int building=buildingType(central,sx,sz);
        net.minecraft.world.entity.npc.VillagerProfession profession=switch(building){
            case 1 -> net.minecraft.world.entity.npc.VillagerProfession.TOOLSMITH;
            case 2 -> net.minecraft.world.entity.npc.VillagerProfession.FISHERMAN;
            case 3 -> net.minecraft.world.entity.npc.VillagerProfession.LIBRARIAN;
            default -> net.minecraft.world.entity.npc.VillagerProfession.FARMER;
        };
        int half=houseHalf(central,sx,sz,true);
        // Generated houses now provide two separate POIs; bind each merchant to
        // their own ticket and brain memory, without aquatic pathfinding casts.
        BlockPos primary=BlockPos.containing(x-.5,y-1,z-.5).offset(0,0,-half+1);
        BlockPos secondary=BlockPos.containing(x-.5,y-1,z-.5).offset(-1,0,1);
        registerPoi(level,primary);
        registerPoi(level,secondary);
        for(int i=0;i<count;i++){
            var citizen=ModEntities.ATLANTEAN_MEROLOTL.get().create(level);
            if(citizen==null)continue;
            citizen.moveTo(x+(i==0?0:1.2),y,z,0,0);
            // Permanent profession: no unusable underwater ground-path POI tickets.
            citizen.forceTradeJob(building);
            citizen.setPersistenceRequired();
            level.addFreshEntity(citizen);
            // Trade refresh is clock-based; no workstation interaction required.
        }
    }
    private static void spawnResidents(ServerLevel level, double x, double y, double z, int sx, int sz) {
        int count = 1 + (random(sx, sz, 72401) < .5 ? 1 : 0);
        for (int i = 0; i < count; i++) spawnResident(level, x + (i == 0 ? 0 : 1.2), y, z);
    }
    private static void spawnVillageGuardians(ServerLevel level, double x, double z, int sx, int sz) {
        int count = 1 + (random(sx, sz, 72402) < .5 ? 1 : 0);
        int centerY = 119; // Open water above the Y=101..110 thermocline layer.
        for (int i = 0; i < count; i++) {
            var guardian = ModEntities.AXOKRAKEN.get().create(level);
            if (guardian == null) continue;
            double gx = x + (i == 0 ? -5 : 5), gz = z + (i == 0 ? 5 : -5);
            guardian.moveTo(gx, centerY + i * 2, gz, 0, 0);
            guardian.setNeighborhoodHome(new BlockPos((int)x, centerY, (int)z), 38);
            level.addFreshEntity(guardian);
        }
    }
    private static void spawnResident(ServerLevel level,double x,double y,double z) {
        MerolotlEntity merfolk=ModEntities.MEROLOTL.get().create(level);
        if(merfolk==null)return;
        merfolk.moveTo(x,y,z,0,0);
        merfolk.setVillageHome(new BlockPos((int)Math.floor(x), (int)Math.floor(y), (int)Math.floor(z)), 38);
        level.addFreshEntity(merfolk);
    }
    /** Ruined variant of the existing island, preserving containers and a central landmark. */
    public static void ruinedIsland(ServerLevel level, int x, int y, int z, boolean central, int sx, int sz) {
        buildIsland((pos,state)->{
            boolean fragile = state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE)
                    && !state.is(Blocks.CHEST) && !state.is(Blocks.SEA_LANTERN);
            boolean ruin = fragile && pos.getY() > y && random(pos.getX(),pos.getZ(),pos.getY()*1009L+72089)<.33;
            level.setBlock(pos, ruin ? Blocks.WATER.defaultBlockState() : state, 3);
        },x,y,z,central,sx,sz,null,false);
        placeLoot(level,x,y,z,central,sx,sz,atlanteanVillage(sx,sz));
    }
    /** Development preview: generates the SAME island/house geometry as natural villages. */
    public static int preview(ServerLevel level, BlockPos center, long seed) {
        java.util.Random rng=new java.util.Random(seed);
        int count=5+rng.nextInt(6);
        // Compact, airy archipelago: larger villages grow, but no isolated outlier.
        // Keep island centers at least 20 blocks apart (island radius <= 6).
        int baseRadius = count <= 6 ? 26 : count <= 8 ? 36 : 46;
        java.util.List<BlockPos> placed = new java.util.ArrayList<>();
        for(int i=0;i<count;i++) {
            int x=center.getX(), z=center.getZ();
            if(i>0) {
                double angle=2*Math.PI*(i-1)/(count-1) + (rng.nextDouble()-.5)*.65;
                int distance=baseRadius-6+rng.nextInt(13);
                x+=(int)Math.round(Math.cos(angle)*distance);
                z+=(int)Math.round(Math.sin(angle)*distance);
                // Resolve rare collisions from the randomized angles.
                for(int attempt=0;attempt<12;attempt++) {
                    boolean collision=false;
                    for(BlockPos other:placed) {
                        int dx=x-other.getX(), dz=z-other.getZ();
                        if(dx*dx+dz*dz<20*20) { collision=true; break; }
                    }
                    if(!collision) break;
                    x+=(int)Math.round(Math.cos(angle)*8);
                    z+=(int)Math.round(Math.sin(angle)*8);
                }
            }
            int y=center.getY()+(i==0?0:rng.nextInt(13)-6);
            placed.add(new BlockPos(x,y,z));
            boolean central=i==0;
            int sx=rng.nextInt(),sz=rng.nextInt();
            buildIsland((pos,state)->level.setBlock(pos,state,3),x,y,z,central,sx,sz);
            placeLoot(level,x,y,z,central,sx,sz,atlanteanVillage(sx,sz));
            if(atlanteanVillage(sx,sz))ensureAtlanteanJobs(level,x,y,z,central,sx,sz);
            if(atlanteanVillage(sx,sz))spawnAtlanteans(level,x+.5,y+2,z+.5,central,sx,sz);
            else spawnResidents(level,x+.5,y+2,z+.5,sx,sz);
        }
        if(!atlanteanVillage((int)seed,(int)(seed>>>32)))
            spawnVillageGuardians(level,center.getX()+.5,center.getZ()+.5,(int)seed,(int)(seed>>>32));
        return count;
    }

}
