package com.devaxo.templeoftheaxolotl.client.renderer;

import com.devaxo.templeoftheaxolotl.entity.AxoCthuluEntity;
import com.devaxo.templeoftheaxolotl.client.model.AxoCthuluModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class AxoCthuluRenderer extends GeoEntityRenderer<AxoCthuluEntity> {
    public AxoCthuluRenderer(EntityRendererProvider.Context context) {
        super(context, new AxoCthuluModel());
        addRenderLayer(new software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer<>(this));
    }

    @Override public void render(AxoCthuluEntity entity, float yaw, float partialTick,
                                 PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        // Eye cube is X[-24,24], Y[87,135], Z[-11.60947,34.79053] in 16px/block.
        // Align the eye itself to the 3x3x2.9 entity hitbox, not the tentacle silhouette.
        // Scale the entire GeckoLib model, then offset the eye into the entity AABB.
        // The offset is also scaled, keeping the eye centered on the collision box.
        poseStack.scale(3.0F, 3.0F, 3.0F);
        poseStack.translate(0.0, -87.0 / 16.0, -11.59053 / 16.0);
        super.render(entity, yaw, partialTick, poseStack, buffers, light);
        poseStack.popPose();
        renderCavitationBurst(entity,partialTick,poseStack,buffers);
    }

    private static final ResourceLocation BUBBLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/entity/cavitation_shell.png");
    /**
     * Pure client-side geometry: a real translucent 3-D sphere collapses into
     * a circular impulse. Nothing is placed in the level and no particles are
     * spawned. One boss entity-data update synchronizes the event for clients.
     */
    private static void renderCavitationBurst(AxoCthuluEntity boss, float partialTick,
                                               PoseStack poseStack, MultiBufferSource buffers) {
        final int remaining = boss.cavitationBurstTicks();
        if (remaining <= 0) return;
        final float age = Math.max(0, Math.min(1, (12.0f-remaining+partialTick)/12.0f));
        final net.minecraft.world.phys.Vec3 worldCenter = boss.cavitationBurstPosition();
        final net.minecraft.world.phys.Vec3 localCenter = worldCenter.subtract(boss.position());
        // For a viewer looking straight at the shell, only its silhouette is
        // bright; the middle stays nearly clear like an air bubble underwater.
        final net.minecraft.world.phys.Vec3 camera =
                net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        final net.minecraft.world.phys.Vec3 viewing = camera.subtract(worldCenter).normalize();

        poseStack.pushPose();
        poseStack.translate(localCenter.x, localCenter.y, localCenter.z);
        final PoseStack.Pose pose = poseStack.last();
        final VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(BUBBLE_TEXTURE));

        if (age < 0.64f) {
            // The actual attack damage occurred instantly on the server. This
            // is just the afterimage of the sharply collapsing pressure bubble.
            final float t = age/0.64f;
            final float radius = 2.25f * (1.0f-t)*(1.0f-t) + 0.07f;
            final float visibility = Math.min(1f,(0.64f-age)*7f);
            final int whitePulse = (int)(20f + 115f*Math.pow(t, 4));
            renderSphere(vc,pose,viewing,radius,visibility,whitePulse);
        }
        if (age > 0.36f) {
            // A thin, expanding shock ring, also actual tessellated geometry.
            final float t = (age-0.36f)/0.64f;
            final float radius = 0.18f + t*3.0f;
            final int a = (int)(175f*(1.0f-t)*(1.0f-t));
            renderRing(vc,pose,radius,0.10f + 0.08f*t,a);
        }
        poseStack.popPose();
    }

    private static void renderSphere(VertexConsumer vc, PoseStack.Pose pose,
                                     net.minecraft.world.phys.Vec3 viewing, float radius,
                                     float visibility, int whitePulse) {
        final int latitudeSegments = 12;
        final int longitudeSegments = 28;
        for(int lat=0;lat<latitudeSegments;lat++) {
            double theta0=Math.PI*lat/latitudeSegments;
            double theta1=Math.PI*(lat+1)/latitudeSegments;
            for(int lon=0;lon<longitudeSegments;lon++) {
                double phi0=2*Math.PI*lon/longitudeSegments;
                double phi1=2*Math.PI*(lon+1)/longitudeSegments;
                net.minecraft.world.phys.Vec3 n0 = shellPoint(theta0,phi0);
                net.minecraft.world.phys.Vec3 n1 = shellPoint(theta1,phi0);
                net.minecraft.world.phys.Vec3 n2 = shellPoint(theta1,phi1);
                net.minecraft.world.phys.Vec3 n3 = shellPoint(theta0,phi1);
                bubbleVertex(vc,pose,n0,viewing,radius,0,0,visibility,whitePulse);
                bubbleVertex(vc,pose,n1,viewing,radius,0,1,visibility,whitePulse);
                bubbleVertex(vc,pose,n2,viewing,radius,1,1,visibility,whitePulse);
                bubbleVertex(vc,pose,n3,viewing,radius,1,0,visibility,whitePulse);
                // Render the inner shell as well; the sphere should stay
                // visible even when the camera enters the bubble at impact.
                bubbleVertex(vc,pose,n3,viewing,radius,1,0,visibility,whitePulse);
                bubbleVertex(vc,pose,n2,viewing,radius,1,1,visibility,whitePulse);
                bubbleVertex(vc,pose,n1,viewing,radius,0,1,visibility,whitePulse);
                bubbleVertex(vc,pose,n0,viewing,radius,0,0,visibility,whitePulse);
            }
        }
    }
    private static net.minecraft.world.phys.Vec3 shellPoint(double theta,double phi) {
        return new net.minecraft.world.phys.Vec3(
                Math.sin(theta)*Math.cos(phi), Math.cos(theta), Math.sin(theta)*Math.sin(phi));
    }
    private static void bubbleVertex(VertexConsumer vc,PoseStack.Pose pose,
                                     net.minecraft.world.phys.Vec3 normal,
                                     net.minecraft.world.phys.Vec3 viewing,
                                     float radius,float u,float v,float visibility,int pulse) {
        // Simple Fresnel-like rim: keep the bubble almost transparent front-on
        // and vivid along its curved outline. No shader or GPU refraction pass.
        double face=Math.abs(normal.dot(viewing));
        float rim=(float)Math.pow(1.0-face,2.1);
        int alpha=(int)(visibility*(12+165*rim));
        int red=Math.min(255,115+pulse);
        int green=Math.min(255,206+pulse/3);
        vc.addVertex(pose.pose(),(float)(normal.x*radius),(float)(normal.y*radius),
                        (float)(normal.z*radius))
                .setColor(red,green,255,Math.max(0,Math.min(255,alpha)))
                .setUv(u,v).setOverlay(0).setLight(0xF000F0)
                .setNormal(pose,(float)normal.x,(float)normal.y,(float)normal.z);
    }
    private static void renderRing(VertexConsumer vc,PoseStack.Pose pose,
                                   float radius,float halfWidth,int alpha) {
        if (alpha <= 0) return;
        for(int i=0;i<40;i++) {
            double a=i*Math.PI/20.0,b=(i+1)*Math.PI/20.0;
            float ax=(float)Math.cos(a),az=(float)Math.sin(a);
            float bx=(float)Math.cos(b),bz=(float)Math.sin(b);
            // Horizontal pressure wave with just a small thickness; it doesn't
            // occupy whole chunks and can't affect collision or terrain.
            quad(vc,pose,ax*(radius-halfWidth),0,az*(radius-halfWidth),
                    bx*(radius-halfWidth),0,bz*(radius-halfWidth),
                    bx*(radius+halfWidth),0,bz*(radius+halfWidth),
                    ax*(radius+halfWidth),0,az*(radius+halfWidth),
                    189,248,255,alpha);
        }
    }
    private static void quad(VertexConsumer vc,PoseStack.Pose pose,
                             float ax,float ay,float az,float bx,float by,float bz,
                             float cx,float cy,float cz,float dx,float dy,float dz,
                             int r,int g,int b,int a) {
        vertex(vc,pose,ax,ay,az,0,0,r,g,b,a);
        vertex(vc,pose,bx,by,bz,1,0,r,g,b,a);
        vertex(vc,pose,cx,cy,cz,1,1,r,g,b,a);
        vertex(vc,pose,dx,dy,dz,0,1,r,g,b,a);
        // Double-sided quad to prevent disappearing geometry at steep angles.
        vertex(vc,pose,dx,dy,dz,0,1,r,g,b,a);
        vertex(vc,pose,cx,cy,cz,1,1,r,g,b,a);
        vertex(vc,pose,bx,by,bz,1,0,r,g,b,a);
        vertex(vc,pose,ax,ay,az,0,0,r,g,b,a);
    }
    private static void vertex(VertexConsumer vc,PoseStack.Pose pose,
                               float x,float y,float z,float u,float v,
                               int r,int g,int b,int a) {
        vc.addVertex(pose.pose(),x,y,z).setColor(r,g,b,a).setUv(u,v)
          .setOverlay(0).setLight(0xF000F0).setNormal(pose,0,1,0);
    }

    @Override public boolean shouldRender(AxoCthuluEntity entity, Frustum frustum,
                                          double camX, double camY, double camZ) {
        AABB bounds = entity.getBoundingBox().inflate(180.0, 180.0, 180.0);
        return frustum.isVisible(bounds);
    }
}
