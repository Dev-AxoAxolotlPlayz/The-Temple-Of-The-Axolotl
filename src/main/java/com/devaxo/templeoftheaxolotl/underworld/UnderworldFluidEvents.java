package com.devaxo.templeoftheaxolotl.underworld;
import com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class UnderworldFluidEvents {
 @SubscribeEvent public static void bottle(PlayerInteractEvent.RightClickItem e){
  if(!e.getItemStack().is(Items.GLASS_BOTTLE))return;var p=e.getEntity();var from=p.getEyePosition();var to=from.add(p.getViewVector(1).scale(p.blockInteractionRange()));var l=p.level();var hit=l.clip(new ClipContext(from,to,ClipContext.Block.OUTLINE,ClipContext.Fluid.SOURCE_ONLY,p));
  if(hit.getType()!=HitResult.Type.BLOCK||!l.getFluidState(hit.getBlockPos()).is(Pre07Fluids.AMBROSIA.get()))return;
  if(!l.isClientSide){p.setItemInHand(e.getHand(),ItemUtils.createFilledResult(e.getItemStack(),p,new ItemStack(Pre07Fluids.AMBROSIA_BOTTLE.get()),false));}
  e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
 }
 @SubscribeEvent public static void nativeSpawn(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||!com.devaxo.templeoftheaxolotl.grave.LimboRecovery.isLimbo(p.level())||p.tickCount%200!=0||p.isSpectator())return;var l=p.serverLevel();if(l.getEntitiesOfClass(com.devaxo.templeoftheaxolotl.entity.AbyssalAxolotlEntity.class,p.getBoundingBox().inflate(40),a->a.isSpectral()&&!a.isTame()).size()>=3)return;for(int i=0;i<12;i++){var q=p.blockPosition().offset(l.random.nextInt(49)-24,l.random.nextInt(9)-4,l.random.nextInt(49)-24);if(!l.getChunkSource().hasChunk(q.getX()>>4,q.getZ()>>4)||!l.getFluidState(q).is(Pre07Fluids.STYX.get()))continue;var a=com.devaxo.templeoftheaxolotl.entity.ModEntities.SPECTROLOTL.get().create(l);if(a==null)return;a.setSpectral(true);a.moveTo(q.getX()+.5,q.getY()+.5,q.getZ()+.5,0,0);l.addFreshEntity(a);return;}}
 @SubscribeEvent public static void freeze(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator()||UnderworldJourney.riding(p)||p.tickCount%2!=0)return;var pos=BlockPos.containing(p.getEyePosition());var f=p.level().getFluidState(pos);if((f.is(Pre07Fluids.STYX.get())||f.is(Pre07Fluids.STYX_FLOWING.get()))&&p.getEyeY()<pos.getY()+f.getHeight(p.level(),pos))p.hurt(new net.minecraft.world.damagesource.DamageSource(p.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","styx_freezing")))),1f);}
}
