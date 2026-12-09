package com.devaxo.templeoftheaxolotl.event;
import com.devaxo.templeoftheaxolotl.compass.TempleHudModules;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.promise.PromiseUpgrade;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class GillUpgradeEvents {
 private static final ResourceLocation OXYGEN=id("gills_oxygen"),SUBMERGED=id("gills_submerged"),MINING=id("gills_mining");
 private static ResourceLocation id(String s){return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",s);}
 private static int tier(ServerPlayer p){var g=TempleHudModules.getSlot(p,10);return g.is(ModItems.ABYSSAL_GILLS.get())&&AbyssalGillsProtection.enabled(p)?PromiseUpgrade.level(g):0;}
 private static void set(AttributeInstance a,ResourceLocation id,double amount){if(a==null)return;var old=a.getModifier(id);if(old==null&&amount==0||old!=null&&Math.abs(old.amount()-amount)<1e-6)return;if(old!=null)a.removeModifier(id);if(amount!=0)a.addTransientModifier(new AttributeModifier(id,amount,AttributeModifier.Operation.ADD_VALUE));}
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p))return;int t=tier(p),n=t/2;boolean wet=p.isUnderWater();set(p.getAttribute(Attributes.OXYGEN_BONUS),OXYGEN,(t+1)/2);var submerged=p.getAttribute(Attributes.SUBMERGED_MINING_SPEED);double own=submerged!=null&&submerged.getModifier(SUBMERGED)!=null?submerged.getModifier(SUBMERGED).amount():0;set(submerged,SUBMERGED,n>0&&submerged!=null?Math.max(0,1-(submerged.getValue()-own)):0);set(p.getAttribute(Attributes.MINING_EFFICIENCY),MINING,wet&&n>0?n*n+1:0);}
}
