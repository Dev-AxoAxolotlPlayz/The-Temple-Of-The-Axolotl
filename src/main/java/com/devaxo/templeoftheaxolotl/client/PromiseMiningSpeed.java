package com.devaxo.templeoftheaxolotl.client;
@net.neoforged.fml.common.EventBusSubscriber(modid="temple_of_the_axolotl",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class PromiseMiningSpeed {
 @net.neoforged.bus.api.SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
 public static void mining(net.neoforged.neoforge.event.entity.player.PlayerEvent.BreakSpeed e) {
  var p=net.minecraft.client.Minecraft.getInstance().player;
  if(p==null||e.getEntity()!=p||p.onGround()||p.isSwimming())return;
  var s=PromiseVisualState.get(p.getUUID());
  if(s.equipped()&&s.mobility()&&s.contacts().stream().anyMatch(c->c.face()>=0&&s.locomotionArm(c.arm())))e.setNewSpeed(e.getNewSpeed()*5f);
 }
}
