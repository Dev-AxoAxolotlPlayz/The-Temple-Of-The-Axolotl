package com.devaxo.templeoftheaxolotl.client;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
/** Vanilla position/texture pass, no replacement shader. Native border collision is unchanged. */
public final class UnderworldVoidSky {
 private static final ResourceLocation TEX=ResourceLocation.parse("temple_of_the_axolotl:textures/environment/underworld_void.png");
 public static boolean active(){var l=Minecraft.getInstance().level;return l!=null&&l.dimension().location().equals(ResourceLocation.parse("temple_of_the_axolotl:limbo"));}
 private static void quad(Matrix4f m,float[] a,float[] c,float[] d,float[] e,float u,float v){BufferBuilder b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);vertex(b,m,a,0,0);vertex(b,m,c,u,0);vertex(b,m,d,u,v);vertex(b,m,e,0,v);BufferUploader.drawWithShader(b.buildOrThrow());}
 private static void vertex(BufferBuilder b,Matrix4f m,float[] p,float u,float v){b.addVertex(m,p[0],p[1],p[2]).setUv(u,v).setColor(255,255,255,255);}
 private static void setup(){RenderSystem.setShader(GameRenderer::getPositionTexColorShader);RenderSystem.setShaderTexture(0,TEX);RenderSystem.disableCull();RenderSystem.disableBlend();}
 public static void sky(Matrix4f view){Matrix4f m=new Matrix4f(view);m.m30(0).m31(0).m32(0);setup();RenderSystem.depthMask(false);RenderSystem.disableDepthTest();try{float s=100;float[] a={-s,-s,-s},b={s,-s,-s},c={s,s,-s},d={-s,s,-s},e={-s,-s,s},f={s,-s,s},g={s,s,s},h={-s,s,s};quad(m,a,b,c,d,1,1);quad(m,b,f,g,c,1,1);quad(m,f,e,h,g,1,1);quad(m,e,a,d,h,1,1);quad(m,d,c,g,h,1,1);quad(m,e,f,b,a,1,1);}finally{RenderSystem.enableDepthTest();RenderSystem.depthMask(true);RenderSystem.enableCull();}}
 public static void border(Camera camera){var p=camera.getPosition();var l=Minecraft.getInstance().level;if(l==null)return;var border=l.getWorldBorder();float range=512;float lo=-range,hi=range;float minX=(float)(border.getMinX()-p.x),maxX=(float)(border.getMaxX()-p.x),minZ=(float)(border.getMinZ()-p.z),maxZ=(float)(border.getMaxZ()-p.z);Matrix4f m=new Matrix4f();setup();try{for(float x:new float[]{minX,maxX})if(Math.abs(x)<range)quad(m,new float[]{x,lo,Math.max(lo,minZ)},new float[]{x,lo,Math.min(hi,maxZ)},new float[]{x,hi,Math.min(hi,maxZ)},new float[]{x,hi,Math.max(lo,minZ)},4,4);for(float z:new float[]{minZ,maxZ})if(Math.abs(z)<range)quad(m,new float[]{Math.max(lo,minX),lo,z},new float[]{Math.min(hi,maxX),lo,z},new float[]{Math.min(hi,maxX),hi,z},new float[]{Math.max(lo,minX),hi,z},4,4);}finally{RenderSystem.enableCull();}}
}
