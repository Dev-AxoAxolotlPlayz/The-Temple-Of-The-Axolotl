package com.devaxo.templeoftheaxolotl.client;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import java.util.Random;

/** Cosmos uses the already-installed CelestialSkies render pass. No direct GL calls. */
public final class CosmicFirmament {
    private static final ResourceLocation SUN=ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID,"textures/environment/cosmic_sun_hd.png");
    private static final ResourceLocation WORLD=ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID,"textures/environment/cosmic_overworld_hd.png");
    private static final float[][] STARS=makeStars();
    private CosmicFirmament(){}
    private static float[][] makeStars(){
        float[][] result=new float[900][5];Random r=new Random(0xC0511C5EEDL);
        for(float[] p:result){
            double az=r.nextDouble()*Math.PI*2,el=(r.nextDouble()-.23)*Math.PI*.79;
            p[0]=(float)(Math.cos(az)*Math.cos(el)*100);
            p[1]=(float)(Math.sin(el)*100);
            p[2]=(float)(Math.sin(az)*Math.cos(el)*100);
            p[3]=.06f+r.nextFloat()*.11f;p[4]=.4f+r.nextFloat()*.6f;
        }
        return result;
    }
    public static void draw(Matrix4f view,float partialTick){
        Minecraft mc=Minecraft.getInstance();if(mc.level==null)return;
        Matrix4f m=new Matrix4f(view);m.m30(0).m31(0).m32(0);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();RenderSystem.disableCull();RenderSystem.depthMask(false);
        try {
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            float r=105;
            float[][] c={{-r,-r,-r},{r,-r,-r},{r,r,-r},{-r,r,-r},{-r,-r,r},{r,-r,r},{r,r,r},{-r,r,r}};
            int[][] sides={{0,1,2,3},{5,4,7,6},{4,0,3,7},{1,5,6,2},{3,2,6,7},{4,5,1,0}};
            BufferBuilder bg=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
            for(int[] face:sides)for(int idx:face){float[] p=c[idx];bg.addVertex(m,p[0],p[1],p[2]).setColor(1,2,7,255);}
            BufferUploader.drawWithShader(bg.buildOrThrow());
            double tick=mc.level.getGameTime()+partialTick;
            BufferBuilder st=Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.POSITION_COLOR);
            for(int i=0;i<STARS.length;i++){
                float[] p=STARS[i];int alpha=(int)(175+55*(.5+.5*Math.sin(tick*.012*p[4]+i*3.77)));
                float size=p[3];
                st.addVertex(m,p[0],p[1]+size,p[2]).setColor(239,245,255,alpha);
                st.addVertex(m,p[0]-size,p[1]-size,p[2]).setColor(204,227,251,alpha);
                st.addVertex(m,p[0]+size,p[1]-size,p[2]).setColor(244,239,255,alpha);
            }
            BufferUploader.drawWithShader(st.buildOrThrow());
            double day=((mc.level.getDayTime()%24000L)+partialTick)/24000.0;
            double angle=day*Math.PI*2;
            float x=(float)(Math.cos(angle)*87),y=(float)(Math.sin(angle)*87);
            if(y>-14)drawDisk(m,SUN,x,y,-25,12);
            if(-y>-17)drawDisk(m,WORLD,-x,-y,25,18);
        }finally{RenderSystem.depthMask(true);RenderSystem.enableDepthTest();RenderSystem.enableCull();RenderSystem.disableBlend();}
    }
    private static void drawDisk(Matrix4f m,ResourceLocation texture,float x,float y,float z,float radius){
        float len=(float)Math.sqrt(x*x+y*y+z*z),nx=x/len,ny=y/len,nz=z/len;
        float ux=-nz,uz=nx,ul=(float)Math.sqrt(ux*ux+uz*uz);ux/=ul;uz/=ul;
        float vx=ny*uz,vy=nz*ux-nx*uz,vz=-ny*ux;
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0,texture);
        BufferBuilder b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        vertex(b,m,x,y,z,ux,uz,vx,vy,vz,-radius,-radius,0,1);
        vertex(b,m,x,y,z,ux,uz,vx,vy,vz,radius,-radius,1,1);
        vertex(b,m,x,y,z,ux,uz,vx,vy,vz,radius,radius,1,0);
        vertex(b,m,x,y,z,ux,uz,vx,vy,vz,-radius,radius,0,0);
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
    }
    private static void vertex(BufferBuilder b,Matrix4f m,float x,float y,float z,
        float ux,float uz,float vx,float vy,float vz,float a,float c,float u,float v){
        b.addVertex(m,x+ux*a+vx*c,y+vy*c,z+uz*a+vz*c).setUv(u,v).setColor(255,255,255,255);
    }
}
