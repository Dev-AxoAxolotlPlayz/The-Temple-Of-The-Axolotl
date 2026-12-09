package com.devaxo.templeoftheaxolotl.client;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl",value=Dist.CLIENT)
public final class ScrollableTooltips {
 private static ItemStack previous=ItemStack.EMPTY,pending=ItemStack.EMPTY;
 private static Screen screen;private static int offset,max,x,y;private static boolean overflow;
 @SubscribeEvent public static void frame(ScreenEvent.Render.Pre e){if(screen!=e.getScreen()){screen=e.getScreen();previous=ItemStack.EMPTY;offset=0;}pending=ItemStack.EMPTY;overflow=false;}
 @SubscribeEvent public static void gather(RenderTooltipEvent.GatherComponents e){pending=e.getItemStack();}
 public static List<ClientTooltipComponent> window(List<ClientTooltipComponent> all,int mx,int my){
  if(pending.isEmpty()||Minecraft.getInstance().screen==null)return all;
  ItemStack stack=pending;pending=ItemStack.EMPTY;
  if(!ItemStack.matches(previous,stack)||Math.abs(mx-x)>12||Math.abs(my-y)>12)offset=0;
  previous=stack.copy();x=mx;y=my;
  int budget=Minecraft.getInstance().getWindow().getGuiScaledHeight()-24,total=0;for(var c:all)total+=c.getHeight();if(total+2<=budget){offset=0;return all;}
  int usable=Math.max(10,budget-12);int height=0;max=all.size()-1;for(int i=all.size()-1;i>=0;i--){int next=all.get(i).getHeight()+2;if(height+next>usable&&height>0)break;height+=next;max=i;}
  offset=Math.max(0,Math.min(max,offset));overflow=true;var out=new ArrayList<ClientTooltipComponent>();height=0;for(int i=offset;i<all.size();i++){var c=all.get(i);int next=c.getHeight()+2;if(height+next>usable&&!out.isEmpty())break;out.add(c);height+=next;}
  out.add(ClientTooltipComponent.create(Component.literal("Scroll tooltip "+(offset+1)+"/"+(max+1)).withColor(0x64d5c9).getVisualOrderText()));return out;
 }
 @SubscribeEvent public static void scroll(ScreenEvent.MouseScrolled.Pre e){if(!overflow||e.getScreen()!=screen||Math.abs(e.getMouseX()-x)>16||Math.abs(e.getMouseY()-y)>16)return;double delta=e.getScrollDeltaY();if(delta==0)return;offset=Math.max(0,Math.min(max,offset-(int)Math.signum(delta)));e.setCanceled(true);}
}
