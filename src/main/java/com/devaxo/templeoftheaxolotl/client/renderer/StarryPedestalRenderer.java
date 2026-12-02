package com.devaxo.templeoftheaxolotl.client.renderer;
import com.devaxo.templeoftheaxolotl.reef.StarryPedestalEntity;
import com.devaxo.templeoftheaxolotl.client.model.CelestialWorkstationModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import java.util.Random;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
/** Renders the author's pedestal unchanged and one real (non-cached) stored item. */
public final class StarryPedestalRenderer extends GeoBlockRenderer<StarryPedestalEntity> {
    public StarryPedestalRenderer(BlockEntityRendererProvider.Context context) {
        super(new CelestialWorkstationModel<>("starry_pedestal"));
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
    @Override public AABB getRenderBoundingBox(StarryPedestalEntity entity) {
        return new AABB(entity.getBlockPos()).inflate(1.0);
    }
    @Override public void render(StarryPedestalEntity pedestal,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay) {
        super.render(pedestal,partial,pose,buffers,light,overlay);
        if(pedestal.arcActive() && pedestal.getLevel()!=null)renderChargingArcs(pedestal,partial,pose,buffers);
        ItemStack item=pedestal.held();
        if(item.isEmpty() || pedestal.getLevel()==null) return;
        pose.pushPose();
        // Uploaded crown rises to Y=18.3/16; hover above, never intersect it.
        double time=pedestal.getLevel().getGameTime()+partial;
        pose.translate(.5,1.44+.055*Math.sin(time*.08),.5);
        pose.mulPose(Axis.YP.rotationDegrees((float)time*1.2f));
        pose.scale(.66f,.66f,.66f);
        Minecraft.getInstance().getItemRenderer().renderStatic(item,ItemDisplayContext.GROUND,light,overlay,
                pose,buffers,pedestal.getLevel(),0);
        pose.popPose();
    }
    /** Nonparticle, client-only segmented lightning using our existing lightning beam pass. */
    private static void renderChargingArcs(StarryPedestalEntity pedestal,float partial,
                                           PoseStack pose,MultiBufferSource buffers) {
        double ticks=pedestal.getLevel().getGameTime()+partial;
        // Short sparks that snap between the four crown tips and the item. New
        // deterministic positions every three ticks; no server random or entity spam.
        int beat=(int)Math.floor(ticks/3.0);
        Random random=new Random(pedestal.getBlockPos().asLong() ^ (beat*0x5DEECE66DL));
        int cap=com.devaxo.templeoftheaxolotl.event.StarryOowooShield.capacity(pedestal.held());
        float progress=pedestal.isHomecomingCharging() ? pedestal.homecomingProgress()
                : cap==0?0:(float)com.devaxo.templeoftheaxolotl.event.StarryOowooShield.charge(pedestal.held())/cap;
        int arcs=2+(progress>.5f?1:0)+(progress>.86f?1:0);
        VertexConsumer draw=buffers.getBuffer(RenderType.lightning());
        Matrix4f model=pose.last().pose();
        for(int i=0;i<arcs;i++) {
            if(random.nextFloat()<.14f)continue; // intermittent electric snap
            int corner=(i+beat)&3;
            float x=(corner&1)==0?.17f:.83f;
            float z=(corner&2)==0?.17f:.83f;
            float y=1.18f;
            float tx=.5f+(random.nextFloat()-.5f)*.20f;
            float tz=.5f+(random.nextFloat()-.5f)*.20f;
            float ty=1.45f+(float)Math.sin(ticks*.08)*.055f;
            float[] old={x,y,z};
            int segments=5;
            for(int k=1;k<=segments;k++) {
                float t=k/(float)segments;
                float jitter=k==segments?0:(.10f+.06f*random.nextFloat());
                float[] next={x+(tx-x)*t+(random.nextFloat()-.5f)*jitter,
                        y+(ty-y)*t+(random.nextFloat()-.5f)*.07f,
                        z+(tz-z)*t+(random.nextFloat()-.5f)*jitter};
                drawSegment(draw,model,old,next,.009f+(i%2)*.004f,random.nextBoolean());
                old=next;
            }
        }
    }
    private static void drawSegment(VertexConsumer out,Matrix4f model,float[] a,float[] b,
                                    float width,boolean whiteCore){
        float dx=b[0]-a[0],dz=b[2]-a[2];
        float len=(float)Math.sqrt(dx*dx+dz*dz);
        float nx=len<.001f?width:-dz/len*width;
        float nz=len<.001f?0:dx/len*width;
        int r=whiteCore?208:66,g=255,bl=255,alpha=whiteCore?235:210;
        // Two crossed luminous ribbons ensure the jagged beam reads from any angle.
        point(out,model,a[0]+nx,a[1],a[2]+nz,r,g,bl,alpha);
        point(out,model,a[0]-nx,a[1],a[2]-nz,r,g,bl,alpha);
        point(out,model,b[0]-nx,b[1],b[2]-nz,r,g,bl,alpha);
        point(out,model,b[0]+nx,b[1],b[2]+nz,r,g,bl,alpha);
        point(out,model,a[0],a[1]+width,a[2],r,g,bl,alpha);
        point(out,model,a[0],a[1]-width,a[2],r,g,bl,alpha);
        point(out,model,b[0],b[1]-width,b[2],r,g,bl,alpha);
        point(out,model,b[0],b[1]+width,b[2],r,g,bl,alpha);
    }
    private static void point(VertexConsumer out,Matrix4f model,float x,float y,float z,
                              int r,int g,int b,int alpha){
        out.addVertex(model,x,y,z).setColor(r,g,b,alpha);
    }

}
