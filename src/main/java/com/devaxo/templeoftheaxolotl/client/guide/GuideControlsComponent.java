package com.devaxo.templeoftheaxolotl.client.guide;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import vazkii.patchouli.api.*;
import java.util.function.UnaryOperator;
import com.devaxo.templeoftheaxolotl.client.*;
import com.devaxo.templeoftheaxolotl.network.AccessibilityStatePayload;
public final class GuideControlsComponent implements ICustomComponent {
 public String mode="accessibility";
 private transient int x,y,page;
 private transient Button[] buttons;
 private static AccessibilityStatePayload state=new AccessibilityStatePayload(true,false);
 public static void receive(AccessibilityStatePayload value){state=value;}
 public static boolean operator(){var p=Minecraft.getInstance().player;return p!=null&&p.hasPermissions(2);}
 @Override public void onVariablesAvailable(UnaryOperator<IVariable> lookup,HolderLookup.Provider provider){}
 @Override public void build(int x,int y,int page){this.x=x;this.y=y;this.page=page;}
 private static final String[] NAMES={"Physical Drops","Celestial Waters","Celestial Skies","First-Person Model"};
 private String buttonLabel(int i){return value(i)?"I — On":"O — Off";}
 private boolean value(int i){return switch(i){case 0->state.physical();case 1->CelestialWaterMode.enabled();case 2->CelestialAuroraMode.enabled();default->FirstPersonModelMode.enabled();};}
 private void toggle(int i){var mc=Minecraft.getInstance();if(mc.player==null)return;boolean v=!value(i);
  switch(i){case 0->mc.player.connection.sendCommand("tota accessibility dropPhysicalItems "+v);case 1->CelestialWaterMode.set(v);case 2->CelestialAuroraMode.set(v);case 3->FirstPersonModelMode.set(v);}}
 @Override public void onDisplayed(IComponentRenderContext ctx){
  if(mode.equals("quests")){buttons=new Button[]{Button.builder(Component.literal("Open Progression"),b->{var p=Minecraft.getInstance().player;if(p!=null)p.connection.sendCommand("tota quests");}).bounds(x,y+15,110,22).build()};ctx.addWidget(buttons[0],page);return;}
  if(mode.equals("debug")){buttons=new Button[]{Button.builder(Component.literal("Open DEBUG"),b->{var mc=Minecraft.getInstance();if(operator())mc.setScreen(new GuideDebugScreen(mc.screen));}).bounds(x,y+15,110,22).build()};ctx.addWidget(buttons[0],page);return;}
  buttons=new Button[5];for(int i=0;i<4;i++){final int index=i;buttons[i]=Button.builder(Component.literal(buttonLabel(i)),b->toggle(index)).bounds(x,y+i*30+14,110,14).build();ctx.addWidget(buttons[i],page);}
  buttons[4]=Button.builder(Component.literal("Back to categories"),b->PatchouliAPI.get().openBookGUI(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","axolotls_field_guide"))).bounds(x,y+134,110,14).build();ctx.addWidget(buttons[4],page);
  var p=Minecraft.getInstance().player;if(p!=null)p.connection.sendCommand("tota accessibility dropPhysicalItems");
 }
 @Override public void render(GuiGraphics g,IComponentRenderContext ctx,float tick,int mx,int my){var font=Minecraft.getInstance().font;if(mode.equals("quests"))return;if(mode.equals("debug")){if(buttons!=null)buttons[0].active=operator();if(!operator())g.drawString(font,"Operator only",x,y,ctx.getTextColor(),false);return;}
  for(int i=0;i<NAMES.length;i++){g.drawString(font,NAMES[i],x,y+i*30,ctx.getTextColor(),false);if(buttons!=null)buttons[i].setMessage(Component.literal(buttonLabel(i)));}}
}
