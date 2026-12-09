package com.devaxo.templeoftheaxolotl.workstation;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
public final class KelpDriveBlock extends BaseEntityBlock {
 public static final MapCodec<KelpDriveBlock> CODEC=simpleCodec(KelpDriveBlock::new);
 public KelpDriveBlock(Properties p){super(p);}
 @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
 @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new KelpDriveEntity(p,s);}
 @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){if(player instanceof ServerPlayer sp&&l.getBlockEntity(p) instanceof KelpDriveEntity be)sp.openMenu(be,p);return InteractionResult.sidedSuccess(l.isClientSide);}
 @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState s,BlockEntityType<T> t){return l.isClientSide?null:createTickerHelper(t,Workstations.DRIVE_ENTITY.get(),KelpDriveEntity::tick);}
 @Override public void setPlacedBy(Level l,BlockPos p,BlockState s,net.minecraft.world.entity.LivingEntity placer,net.minecraft.world.item.ItemStack stack){super.setPlacedBy(l,p,s,placer,stack);if(!l.isClientSide&&l.getBlockEntity(p) instanceof KelpDriveEntity drive)drive.restoreSettings(stack);if(placer instanceof ServerPlayer sp&&(l.getBlockEntity(p.below()) instanceof AbstractFurnaceBlockEntity||l.getBlockEntity(p.below()) instanceof com.devaxo.templeoftheaxolotl.furnace.OowooFurnaceEntity||l.getBlockEntity(p.above()) instanceof CampfireBlockEntity))com.devaxo.templeoftheaxolotl.quest.QuestProgress.signal(sp,57);}
 @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState n,boolean moving){if(!s.is(n.getBlock())&&l.getBlockEntity(p) instanceof KelpDriveEntity be){Containers.dropContents(l,p,be.items());if(l instanceof net.minecraft.server.level.ServerLevel server&&be.storedXp()>0)net.minecraft.world.entity.ExperienceOrb.award(server,net.minecraft.world.phys.Vec3.atCenterOf(p),be.storedXp());}super.onRemove(s,l,p,n,moving);}
}