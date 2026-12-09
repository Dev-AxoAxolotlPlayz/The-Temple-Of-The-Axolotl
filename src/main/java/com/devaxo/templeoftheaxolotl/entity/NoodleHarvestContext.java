package com.devaxo.templeoftheaxolotl.entity;
/** Marks owner-attributed simulated harvest events, not manual player mining. */
public final class NoodleHarvestContext {
 private static final ThreadLocal<Boolean> ACTIVE=new ThreadLocal<>();
 public static boolean active(){return Boolean.TRUE.equals(ACTIVE.get());}
 public static boolean cancelled(net.minecraft.server.level.ServerLevel level,net.minecraft.core.BlockPos pos,net.minecraft.world.level.block.state.BlockState state,net.minecraft.server.level.ServerPlayer owner){
  var previous=ACTIVE.get();ACTIVE.set(true);try{return net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(level,pos,state,owner)).isCanceled();}finally{if(previous==null)ACTIVE.remove();else ACTIVE.set(previous);}
 }
}
