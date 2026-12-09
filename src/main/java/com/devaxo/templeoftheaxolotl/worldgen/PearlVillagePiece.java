package com.devaxo.templeoftheaxolotl.worldgen;

import com.devaxo.templeoftheaxolotl.abyss.AbyssMerfolkVillages;
import com.devaxo.templeoftheaxolotl.abyss.WatergateBlock;
import com.devaxo.templeoftheaxolotl.block.PearlEmeraldBlocks;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.ChunkPos;

/** A piece spans neighboring chunks when a large Atlantean residence needs a wider island. */
public final class PearlVillagePiece extends StructurePiece {
    private final BlockPos center;
    private final int variant;
    private final boolean central;
    public PearlVillagePiece(BlockPos center,int variant,boolean central){
        super(PearlVillagePieceTypes.VILLAGE.get(),0,
                new BoundingBox(center.getX()-15,center.getY()-24,center.getZ()-15,
                                center.getX()+15,center.getY()+20,center.getZ()+15));
        this.center=center;this.variant=variant;this.central=central;
    }
    public PearlVillagePiece(CompoundTag tag){
        super(PearlVillagePieceTypes.VILLAGE.get(),tag);
        center=NbtUtils.readBlockPos(tag,"Center").orElse(BlockPos.ZERO);
        variant=tag.getInt("Variant");central=tag.getBoolean("Central");
    }
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context,CompoundTag tag){
        tag.put("Center",NbtUtils.writeBlockPos(center));
        tag.putInt("Variant",variant);tag.putBoolean("Central",central);
    }
    @Override public void postProcess(WorldGenLevel level,StructureManager manager,ChunkGenerator generator,
            RandomSource random,BoundingBox chunkBox,ChunkPos chunkPos,BlockPos pivot){
        int x=center.getX(),y=center.getY(),z=center.getZ();
        // Each intersected chunk paints ONLY its own part of the exact same
        // deterministic structure. Do not use chunkPos as a random seed here.
        AbyssMerfolkVillages.paintWorldgenIsland((pos,state)->{
            if(chunkBox.isInside(pos))level.setBlock(pos,com.devaxo.templeoftheaxolotl.abyss.AbyssWorldgenWaterlogging.wet(state),2);
        },x,y,z,central,x>>4,z>>4,variant==1,variant==2);
        if(central&&variant!=2&&new java.util.Random(level.getSeed()^center.asLong()^0x6c6f726541627973L).nextDouble()<.40){var lore=center.above(13);if(chunkBox.isInside(lore)&&!level.getBlockState(lore).is(ModBlocks.BROKEN_ABYSSAL_LORE_BLOCK.get()))level.setBlock(lore,ModBlocks.ABYSSAL_LORE_BLOCK.get().defaultBlockState(),2);}
        if(variant==2){
            if(central){
                // Central platform and Watergate controller are the /locate position.
                BlockPos gate=center.above(10);
                for(int dx=-4;dx<=4;dx++)for(int dz=-4;dz<=4;dz++){
                    BlockPos at=gate.offset(dx,-1,dz);
                    if(dx*dx+dz*dz<=20 && chunkBox.isInside(at))
                        level.setBlock(at,Blocks.DARK_PRISMARINE.defaultBlockState(),2);
                }
                if(chunkBox.isInside(gate))level.setBlock(gate,ModBlocks.ABYSSAL_WATERGATE.get()
                        .defaultBlockState().setValue(WatergateBlock.FACING,Direction.NORTH)
                        .setValue(WatergateBlock.WATERLOGGED,true),2);
                BlockPos jukebox=gate.north(2);
                if(chunkBox.isInside(jukebox))level.setBlock(jukebox,Blocks.JUKEBOX.defaultBlockState(),2);
            }
            // Ruins are abandoned; initialize their existing chest loot, but no residents.
            int half=central?3:2;
            for(int i=0;i<2;i++){
                BlockPos chest=center.offset(i==0?-half+1:half-1,1,-half+1);
                if(!chunkBox.isInside(chest))continue;
                if(level.getBlockEntity(chest) instanceof RandomizableContainerBlockEntity container){
                    var id=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                           "temple_of_the_axolotl", "chests/merfolk_village_t3");
                    container.setLootTable(net.minecraft.resources.ResourceKey.create(
                           net.minecraft.core.registries.Registries.LOOT_TABLE,id),random.nextLong());
                }
            }
            // No resident spawn marker: this is an abandoned Overworld settlement.
        }else{
            // Marker beneath an island: server painter uses it to initialize loot and residents once.
            BlockPos marker=center.below(13);
            String id=variant==1?(central?"polished_emerald_bricks":"polished_emerald")
                    :(central?"polished_pearl":"pearl");
            if(chunkBox.isInside(marker))level.setBlock(marker,PearlEmeraldBlocks.get(id).defaultBlockState(),2);
        }
    }
}
