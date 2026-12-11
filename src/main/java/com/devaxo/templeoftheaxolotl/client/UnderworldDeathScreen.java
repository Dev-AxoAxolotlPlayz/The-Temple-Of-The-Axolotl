package com.devaxo.templeoftheaxolotl.client;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Full viewport artwork and button hitboxes share the same normalized coordinates. */
public final class UnderworldDeathScreen extends Screen {
    private final boolean retry;private int age;private boolean done;
    private static final ResourceLocation FIRST=ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","textures/gui/underworld_first_death.png"),RETRY=ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl","textures/gui/underworld_retry_death.png");
    UnderworldDeathScreen(boolean retry){super(Component.literal(retry?"A piece of you got left behind. Try Again":"Welcome to the Underworld"));this.retry=retry;}
    private record Art(int x,int y,int w,int h){boolean hit(double mx,double my,double x1,double y1,double x2,double y2){return mx>=x+w*x1&&mx<x+w*x2&&my>=y+h*y1&&my<y+h*y2;}}
    private static Art layout(int w,int h,boolean retry){int tw=retry?1931:1672,th=retry?1086:941;double scale=Math.min(w/(double)tw,h/(double)th);int dw=Math.max(1,(int)Math.round(tw*scale)),dh=Math.max(1,(int)Math.round(th*scale));return new Art((w-dw)/2,(h-dh)/2,dw,dh);}
    private static void region(GuiGraphics g,ResourceLocation tex,int x,int y,int w,int h,int u,int v,int sw,int sh,int tw,int th){if(w<=0||h<=0)return;g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(w/(float)sw,h/(float)sh,1);g.blit(tex,0,0,u,v,sw,sh,tw,th);g.pose().popPose();}
    static void artwork(GuiGraphics g,boolean retry,int w,int h){
        var a=layout(w,h,retry);int tw=retry?1931:1672,th=retry?1086:941;var tex=retry?RETRY:FIRST;
        g.fill(0,0,w,h,0xff080b18);
        // Stretch only the outermost scenery strips to cover unusual window aspect ratios; the main composition never stretches or crops.
        region(g,tex,0,a.y,a.x,a.h,0,0,1,th,tw,th);
        region(g,tex,a.x+a.w,a.y,w-a.x-a.w,a.h,tw-1,0,1,th,tw,th);
        region(g,tex,0,0,w,a.y,0,0,tw,1,tw,th);
        region(g,tex,0,a.y+a.h,w,h-a.y-a.h,0,th-1,tw,1,tw,th);
        region(g,tex,a.x,a.y,a.w,a.h,0,0,tw,th,tw,th);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public boolean shouldCloseOnEsc(){return false;}
    @Override public void tick(){if(retry&&++age>=60)finish();}
    private void finish(){if(done)return;done=true;LimboAtmosphere.finish();minecraft.setScreen(null);}
    private void menu(){if(done)return;done=true;if(minecraft.level!=null)minecraft.level.disconnect();minecraft.disconnect(new TitleScreen());}
    @Override public boolean mouseClicked(double x,double y,int button){if(retry||button!=0)return false;var a=layout(width,height,false);if(a.hit(x,y,.386,.706,.741,.823)){finish();return true;}if(a.hit(x,y,.418,.838,.711,.922)){menu();return true;}return false;}
    @Override public boolean keyPressed(int key,int scan,int modifiers){if(!retry&&(key==257||key==335||key==32)){finish();return true;}return super.keyPressed(key,scan,modifiers);}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){artwork(g,retry,width,height);if(!retry){var a=layout(width,height,false);if(a.hit(mx,my,.386,.706,.741,.823))highlight(g,a,.386,.706,.741,.823);else if(a.hit(mx,my,.418,.838,.711,.922))highlight(g,a,.418,.838,.711,.922);}}
    private static void highlight(GuiGraphics g,Art a,double x1,double y1,double x2,double y2){g.fill(a.x+(int)(a.w*x1),a.y+(int)(a.h*y1),a.x+(int)(a.w*x2),a.y+(int)(a.h*y2),0x1676eaff);}
}
