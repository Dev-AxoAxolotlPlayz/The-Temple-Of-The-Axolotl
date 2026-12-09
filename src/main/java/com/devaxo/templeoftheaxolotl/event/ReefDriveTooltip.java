package com.devaxo.templeoftheaxolotl.event;
import com.devaxo.templeoftheaxolotl.reef.*;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class ReefDriveTooltip {
 @SubscribeEvent public static void tooltip(ItemTooltipEvent e){var tier=ReefDriveTier.of(e.getItemStack());if(tier==null||e.getEntity()==null)return;long used=ReefDriveStorage.bytesUsed(e.getItemStack(),e.getEntity().registryAccess()),total=tier.byteCapacity();double pct=100.0*used/total;int n=(int)Math.min(20,Math.round(pct/5));int color=pct>=100?0xEF6666:pct>=85?0xE4B65F:0x62D8D0;e.getToolTip().add(Component.literal(String.format(java.util.Locale.ROOT,"Bytes: %,d / %,d (%.1f%%)",used,total,pct)).withStyle(s->s.withColor(color)));e.getToolTip().add(Component.literal("■".repeat(n)+"□".repeat(20-n)).withStyle(s->s.withColor(color)));e.getToolTip().add(Component.literal(String.format(java.util.Locale.ROOT,"%,d bytes free",Math.max(0,total-used))));}
}
