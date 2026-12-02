package com.devaxo.templeoftheaxolotl.cosmic;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import java.util.Set;

/** Permanent, structure-generated return anchor. Has NO BlockItem, crafting recipe or drops. */
public final class CosmicExtractionAnchorBlock extends Block {
    public static final MapCodec<CosmicExtractionAnchorBlock> CODEC = simpleCodec(CosmicExtractionAnchorBlock::new);
    public CosmicExtractionAnchorBlock(BlockBehaviour.Properties properties) {super(properties);}
    @Override protected MapCodec<? extends Block> codec() {return CODEC;}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,
                                                          Player player,BlockHitResult hit) {
        if(level.isClientSide)return InteractionResult.SUCCESS;
        if(!(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel server))return InteractionResult.SUCCESS;
        if(!server.dimension().equals(CosmicRealmEvents.REALM))return InteractionResult.SUCCESS;
        ServerLevel home=server.getServer().overworld();
        BlockPos safe=null;
        BlockPos bed=serverPlayer.getRespawnPosition();
        if(bed!=null && serverPlayer.getRespawnDimension().equals(Level.OVERWORLD)
                && home.getBlockState(bed).is(net.minecraft.tags.BlockTags.BEDS))safe=near(home,bed,2);
        if(safe==null)safe=near(home,home.getSharedSpawnPos(),16);
        if(safe==null)safe=near(home,home.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                home.getSharedSpawnPos()),16);
        if(safe==null){serverPlayer.sendSystemMessage(Component.literal("Cosmic extraction failed: no safe Overworld landing."));return InteractionResult.SUCCESS;}
        serverPlayer.teleportTo(home,safe.getX()+.5,safe.getY(),safe.getZ()+.5,
                Set.of(),serverPlayer.getYRot(),serverPlayer.getXRot());
        return InteractionResult.SUCCESS;
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level level,
                                                         BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit) {
        useWithoutItem(state,level,pos,player,hit);return ItemInteractionResult.SUCCESS;
    }
    private static BlockPos near(ServerLevel level,BlockPos center,int radius) {
        for(int r=0;r<=radius;r++)for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++) {
            if(Math.max(Math.abs(dx),Math.abs(dz))!=r)continue;
            for(int dy=-3;dy<=3;dy++) {
                BlockPos pos=center.offset(dx,dy,dz);
                if(pos.getY()<=level.getMinBuildHeight()+1||pos.getY()>=level.getMaxBuildHeight()-2)continue;
                BlockPos below=pos.below();
                if(!level.getBlockState(below).isFaceSturdy(level,below,Direction.UP))continue;
                if(!level.getBlockState(pos).getCollisionShape(level,pos).isEmpty())continue;
                if(!level.getBlockState(pos.above()).getCollisionShape(level,pos.above()).isEmpty())continue;
                if(!level.getFluidState(pos).isEmpty()||!level.getFluidState(pos.above()).isEmpty())continue;
                if(level.getBlockState(below).is(Blocks.MAGMA_BLOCK)||level.getBlockState(below).is(Blocks.CAMPFIRE))continue;
                return pos;
            }
        }
        return null;
    }
}
