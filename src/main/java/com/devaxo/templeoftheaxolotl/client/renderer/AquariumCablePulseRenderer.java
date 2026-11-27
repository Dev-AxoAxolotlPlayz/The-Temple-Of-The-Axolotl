package com.devaxo.templeoftheaxolotl.client.renderer;

import com.devaxo.templeoftheaxolotl.reef.AquariumCableBlock;
import com.devaxo.templeoftheaxolotl.reef.AquariumCableBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;

/** Full-bright travelling cyan sparks follow the exposed solid edges of aquarium cables. */
public final class AquariumCablePulseRenderer implements BlockEntityRenderer<AquariumCableBlockEntity> {
    public AquariumCablePulseRenderer(BlockEntityRendererProvider.Context context){}
    @Override public void render(AquariumCableBlockEntity tile,float partialTick,PoseStack pose,
                                 MultiBufferSource buffers,int packedLight,int overlay){
        if(tile.getLevel()==null)return;
        BlockState state=tile.getBlockState();
        if(!state.hasProperty(AquariumCableBlock.ACTIVE) || !state.getValue(AquariumCableBlock.ACTIVE)
                || state.getValue(AquariumCableBlock.OVERLOADED))return;
        float time=(tile.getLevel().getGameTime()+partialTick)/36f-tile.hopDistance()*.19f;
        float t=time-(float)Math.floor(time);
        float half=.0675f;
        VertexConsumer buffer=buffers.getBuffer(RenderType.lightning());
        Matrix4f mat=pose.last().pose();
        // Each connected face removes its shared edge from the model. Match this
        // exact condition so pulses never draw through invisible internal frames.
        for(int axis=0;axis<3;axis++)for(int a=0;a<2;a++)for(int b=0;b<2;b++){
            int[] others=new int[2];int idx=0;
            for(int j=0;j<3;j++)if(j!=axis)others[idx++]=j;
            Direction d0=face(others[0],a),d1=face(others[1],b);
            if(state.getValue(AquariumCableBlock.face(d0))
                    ||state.getValue(AquariumCableBlock.face(d1)))continue;
            float[] p=new float[]{.03f,.03f,.03f};
            p[axis]=.10f+t*.80f;
            p[others[0]]=a==0?.03f:.97f;
            p[others[1]]=b==0?.03f:.97f;
            // Short quad moving along the length of the frame. The light is
            // additive and independent of the local darkness of the aquarium.
            int v0=axis,v1=others[0];
            float x=p[0],y=p[1],z=p[2];
            float[] q0=new float[]{x,y,z},q1=q0.clone(),q2=q0.clone(),q3=q0.clone();
            q0[v0]-=half;q1[v0]+=half;q2[v0]+=half;q3[v0]-=half;
            q0[v1]-=.013f;q1[v1]-=.013f;q2[v1]+=.013f;q3[v1]+=.013f;
            vertex(buffer,mat,q0,220);vertex(buffer,mat,q1,220);
            vertex(buffer,mat,q2,220);vertex(buffer,mat,q3,220);
        }
    }
    private static Direction face(int axis,int side){return switch(axis){
        case 0->side==0?Direction.WEST:Direction.EAST;
        case 1->side==0?Direction.DOWN:Direction.UP;
        default->side==0?Direction.NORTH:Direction.SOUTH;
    };}
    private static void vertex(VertexConsumer vc,Matrix4f mat,float[] p,int alpha){
        vc.addVertex(mat,p[0],p[1],p[2]).setColor(104,255,255,alpha);
    }
}
