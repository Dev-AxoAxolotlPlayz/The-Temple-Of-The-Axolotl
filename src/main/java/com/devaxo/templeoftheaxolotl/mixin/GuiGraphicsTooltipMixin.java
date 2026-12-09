package com.devaxo.templeoftheaxolotl.mixin;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import com.devaxo.templeoftheaxolotl.client.ScrollableTooltips;
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsTooltipMixin {
 @ModifyVariable(method="renderTooltipInternal",at=@At("HEAD"),argsOnly=true,ordinal=0,require=0)
 private List<ClientTooltipComponent> tota$scroll(List<ClientTooltipComponent> list,Font font,List<ClientTooltipComponent> original,int x,int y,ClientTooltipPositioner positioner){return ScrollableTooltips.window(list,x,y);}
}
