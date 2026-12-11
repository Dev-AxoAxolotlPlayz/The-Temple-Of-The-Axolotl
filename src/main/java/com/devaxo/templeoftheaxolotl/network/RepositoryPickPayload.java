package com.devaxo.templeoftheaxolotl.network;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import com.devaxo.templeoftheaxolotl.repository.CelestialRepository;
public record RepositoryPickPayload() implements CustomPacketPayload {
 public static final Type<RepositoryPickPayload> TYPE=new Type<>(ResourceLocation.parse("temple_of_the_axolotl:repository_pick"));
 public static final StreamCodec<RegistryFriendlyByteBuf,RepositoryPickPayload> CODEC=StreamCodec.unit(new RepositoryPickPayload());
 public Type<? extends CustomPacketPayload> type(){return TYPE;}
 public static void register(RegisterPayloadHandlersEvent e){e.registrar("1").playToServer(TYPE,CODEC,(packet,ctx)->ctx.enqueueWork(()->{
  if(!(ctx.player() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator()||!p.isAlive()||p.containerMenu!=p.inventoryMenu)return;
  if(!(p.pick(p.blockInteractionRange(),1,false) instanceof BlockHitResult hit)||hit.getType()!=HitResult.Type.BLOCK)return;
  var l=p.serverLevel();var pos=hit.getBlockPos();if(!l.hasChunk(pos.getX() >> 4, pos.getZ() >> 4))return;
  ItemStack item=l.getBlockState(pos).getCloneItemStack(hit,l,pos,p);if(item.isEmpty())return;
  var inv=p.getInventory();for(var s:inv.items)if(ItemStack.isSameItemSameComponents(s,item))return;
  int slot=inv.selected;for(int i=0;i<9;i++)if(inv.getItem(i).isEmpty()){slot=i;break;}
  // Do not drop or overwrite a held stack. Move it to an empty main-inventory slot if necessary.
  int move=-1;if(!inv.getItem(slot).isEmpty()){for(int i=9;i<36;i++)if(inv.getItem(i).isEmpty()){move=i;break;}if(move<0)return;}
  int n=CelestialRepository.takeMatching(p,item,item.getMaxStackSize());if(n<=0)return;
  if(move>=0)inv.setItem(move,inv.getItem(slot));inv.setItem(slot,item.copyWithCount(n));inv.selected=slot;inv.setChanged();p.inventoryMenu.broadcastChanges();p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(slot));
 }));}
}