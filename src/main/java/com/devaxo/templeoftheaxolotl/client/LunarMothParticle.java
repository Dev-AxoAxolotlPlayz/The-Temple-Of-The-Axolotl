package com.devaxo.templeoftheaxolotl.client;
import com.devaxo.templeoftheaxolotl.cosmic.CosmicParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;

/** Sparse ambient animated sprites. Entirely client side; no entity or lighting work. */
public final class LunarMothParticle extends TextureSheetParticle {
    private final SpriteSet frames;
    private final double phase;
    private final double driftX,driftZ;
    private LunarMothParticle(ClientLevel level,double x,double y,double z,SpriteSet frames){
        super(level,x,y,z);this.frames=frames;this.phase=random.nextDouble()*Math.PI*2;
        driftX=(random.nextDouble()-.5)*.021;driftZ=(random.nextDouble()-.5)*.021;
        this.lifetime=80+random.nextInt(80);this.quadSize=.075f+random.nextFloat()*.045f;
        this.hasPhysics=false;this.gravity=0;this.friction=1;
        float[][] palette={{.87f,.80f,1f},{.76f,.97f,1f},{1f,.91f,.61f},{.93f,.94f,1f}};
        float[] c=palette[random.nextInt(palette.length)];setColor(c[0],c[1],c[2]);setSprite(frames.get(0,3));
    }
    @Override public ParticleRenderType getRenderType(){return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;}
    @Override public void tick(){
        xd=driftX+.014*Math.sin(age*.13+phase);zd=driftZ+.014*Math.cos(age*.13+phase);yd=.008*Math.sin(age*.23+phase);
        super.tick();setSprite(frames.get((age/2)%4,3));setAlpha(Math.min(1f,Math.min(age/8f,(lifetime-age)/15f)));
    }
    public static void register(RegisterParticleProvidersEvent e){e.registerSpriteSet(CosmicParticles.LUNAR_MOTH.get(),sprites->(type,l,x,y,z,dx,dy,dz)->new LunarMothParticle(l,x,y,z,sprites));}
    public static final class Ambient {
        private int ticks;
        @SubscribeEvent public void tick(ClientTickEvent.Post event){
            Minecraft mc=Minecraft.getInstance();if(mc.isPaused()||mc.level==null||mc.player==null||++ticks%14!=0)return;
            if(!mc.level.dimension().equals(com.devaxo.templeoftheaxolotl.cosmic.CosmicRealmEvents.REALM))return;
            var r=mc.level.random;BlockPos center=mc.player.blockPosition();
            int x=center.getX()+r.nextInt(35)-17,z=center.getZ()+r.nextInt(35)-17;
            if(!mc.level.getChunkSource().hasChunk(x>>4,z>>4))return;
            int y=mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z)+1+r.nextInt(4);
            BlockPos at=new BlockPos(x,y,z);
            if(Math.abs(y-center.getY())>18||!mc.level.getBlockState(at).isAir())return;
            mc.level.addParticle(CosmicParticles.LUNAR_MOTH.get(),x+.5,y+.25,z+.5,0,0,0);
        }
    }
}
