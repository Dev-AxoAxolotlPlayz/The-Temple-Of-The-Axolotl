package com.devaxo.templeoftheaxolotl.combat;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Explicit whitelist: never use generic hardness or replaceability as permission. */
final class RingVegetation {
    private RingVegetation() {}
    static boolean preservedBase(ServerPlayer p,BlockPos pos,BlockState state) {
        return RingMiningMode.sustainable(p) && column(state.getBlock())
                && !sameColumn(state.getBlock(),p.serverLevel().getBlockState(pos.below()).getBlock());
    }
    private static boolean kelp(Block b){return b==Blocks.KELP||b==Blocks.KELP_PLANT;}
    private static boolean column(Block b){return kelp(b)||b==Blocks.BAMBOO||b==Blocks.SUGAR_CANE;}
    private static boolean sameColumn(Block a,Block b){return a==b||kelp(a)&&kelp(b);}
    static void clear(ServerPlayer player, BlockPos pos) {
        var level=player.serverLevel();
        if(!level.hasChunk(pos.getX()>>4,pos.getZ()>>4))return;
        BlockState state=level.getBlockState(pos);
        Block b=state.getBlock();
        if(b instanceof net.minecraft.world.level.block.CropBlock crop&&RingMiningMode.sustainable(player)){if(!crop.isMaxAge(state))return;if(remove(player,pos))level.setBlock(pos,crop.defaultBlockState(),3);return;}
        if(b==Blocks.NETHER_WART&&RingMiningMode.sustainable(player)){var age=net.minecraft.world.level.block.NetherWartBlock.AGE;if(state.getValue(age)<3)return;if(remove(player,pos))level.setBlock(pos,b.defaultBlockState(),3);return;}
        if (column(b)) {
            BlockPos base=pos;
            for(int i=0;i<256 && sameColumn(b,level.getBlockState(base.below()).getBlock());i++) base=base.below();
            // Top down prevents the rest of the column from becoming unattributed
            // scheduled-tick drops after its support disappears.
            BlockPos top=base;
            for(int i=0;i<256&&top.getY()+1<level.getMaxBuildHeight()&&sameColumn(b,level.getBlockState(top.above()).getBlock());i++)top=top.above();
            int bottom=base.getY()+(RingMiningMode.sustainable(player)?1:0);
            for(BlockPos cursor=top;cursor.getY()>=bottom;cursor=cursor.below()){
                if(!sameColumn(b,level.getBlockState(cursor).getBlock())||!remove(player,cursor))break;
            }
            if(kelp(b)&&RingMiningMode.sustainable(player)&&level.getBlockState(base).is(Blocks.KELP_PLANT))level.setBlock(base,Blocks.KELP.defaultBlockState(),3);
        } else if (target(state)) {
            if (state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF)) {
                if(state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF)==net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER) pos=pos.below();
            }
            remove(player,pos);
        }
    }
    static boolean target(BlockState state) {
        Block b=state.getBlock();
        String id=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b).getPath();
        if(id.contains("pumpkin_stem")||id.contains("melon_stem"))return false;
        return b instanceof net.minecraft.world.level.block.CropBlock||state.is(Blocks.COBWEB)||state.is(net.minecraft.tags.BlockTags.SMALL_FLOWERS)||state.is(net.minecraft.tags.BlockTags.TALL_FLOWERS)||state.is(net.minecraft.tags.BlockTags.FLOWERS)
            || java.util.Set.of("crimson_roots","warped_roots","nether_sprouts","crimson_fungus","warped_fungus","nether_wart","short_grass","tall_grass","fern","large_fern","azalea","flowering_azalea","cave_vines","cave_vines_plant","sweet_berry_bush","vine","weeping_vines","weeping_vines_plant","twisting_vines","twisting_vines_plant","scaffolding","bamboo_sapling","bamboo","sugar_cane","short_dry_grass","tall_dry_grass","dead_bush","dry_bush","seagrass","tall_seagrass","seaweed","tall_seaweed","kelp","kelp_plant","cactus","melon","pumpkin","carved_pumpkin","jack_o_lantern").contains(id);
    }
    static boolean remove(ServerPlayer player,BlockPos pos) {
        var level=player.serverLevel();
        if (!level.getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4) || !level.getWorldBorder().isWithinBounds(pos) || !player.mayInteract(level,pos)
                || !player.mayUseItemAt(pos,net.minecraft.core.Direction.UP,player.getMainHandItem()) || player.isSpectator() || player.getAbilities().mayBuild==false) return false;
        var state=level.getBlockState(pos);
        if (state.isAir() || state.getDestroySpeed(level,pos)<0) return false;
        boolean[] removed={false};
        com.devaxo.templeoftheaxolotl.loot.WorldLoot.ringHarvest(player,()->{
            if (NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level,pos,state,player)).isCanceled()) return;
            if (level.getBlockState(pos)!=state) return;
            var blockEntity=level.getBlockEntity(pos);
            removed[0]=kelp(state.getBlock())?level.setBlock(pos,state.getFluidState().createLegacyBlock(),3):level.destroyBlock(pos,false,player);
            if(removed[0]&&!player.isCreative())Block.dropResources(state,level,pos,blockEntity,player,player.getMainHandItem());
        });return removed[0];
    }
}
