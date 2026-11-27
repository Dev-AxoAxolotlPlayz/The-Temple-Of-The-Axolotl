package com.devaxo.templeoftheaxolotl.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;

/** Incremental 256x256 underwater encounter perimeter; never fills the arena volume. */
public final class EldritchArenaBuilder {
    private EldritchArenaBuilder() {}
    private static final String PROGRESS = "TotaArenaPerimeterProgress";
    private static final int MIN = -128, MAX = 127;
    private static final int SIDE = MAX - MIN + 1;
    private static final int TOTAL = SIDE * 4;

    public static void tick(ServerLevel level, Entity boss) {
        if (!level.dimension().location().getPath().equals("eldritch_waters")) return;
        var tag = boss.getPersistentData();
        int progress = tag.getInt(PROGRESS);
        if (progress >= TOTAL) {
            decorate(level, boss);
            return;
        }
        // Four boundary columns per tick: no 180,000-block burst on portal entry.
        int end = Math.min(TOTAL, progress + 4);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = progress; i < end; i++) {
            int side = i / SIDE, offset = i % SIDE;
            int x = side == 0 ? MIN + offset : side == 1 ? MAX : side == 2 ? MAX - offset : MIN;
            int z = side == 0 ? MIN : side == 1 ? MIN + offset : side == 2 ? MAX : MAX - offset;
            // The dimension's flat generator supplies the bedrock base and water.
            // Keep walls above the seabed and below the water surface (Y=89).
            for (int y = level.getMinBuildHeight() + 1; y <= 89; y++) {
                pos.set(x, y, z);
                if (!level.getBlockState(pos).is(Blocks.BEDROCK))
                    level.setBlock(pos, Blocks.BEDROCK.defaultBlockState(), 2);
            }
        }
        tag.putInt(PROGRESS, end);
    }
    private static final String DECOR_PROGRESS = "TotaArenaDecorProgressV1";
    /** Deterministic, restart-safe underwater ritual plaza and scattered monuments.
     * Its central foundation is below the portal spawn at Y=12, and all work is
     * capped at 96 block writes per boss tick. No random cross-chunk decoration.
     */
    private static void decorate(ServerLevel level, Entity boss) {
        int index = boss.getPersistentData().getInt(DECOR_PROGRESS);
        java.util.List<Decoration> work = layout(level.getMinBuildHeight() + 5);
        if (index >= work.size()) return;
        int end = Math.min(work.size(), index + 96);
        for (int i=index;i<end;i++) {
            Decoration piece = work.get(i);
            BlockPos at = piece.pos();
            // Never overwrite player chests/portal blocks if someone has already
            // used this arena, or destroy existing builds with every restart.
            var existing = level.getBlockState(at);
            if (existing.is(Blocks.WATER) || existing.is(Blocks.STONE)
                    || existing.is(Blocks.DEEPSLATE) || existing.is(Blocks.GRAVEL)
                    || existing.is(Blocks.AIR))
                level.setBlock(at, piece.state(), 2);
        }
        boss.getPersistentData().putInt(DECOR_PROGRESS, end);
    }
    private record Decoration(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) { }
    private static java.util.List<Decoration> layout(int seabedY) {
        java.util.List<Decoration> work = new java.util.ArrayList<>();
        // Broken ring altar, concentric inlaid lines, and four occult star arms.
        for (int x=-18;x<=18;x++)for (int z=-18;z<=18;z++) {
            double r=Math.sqrt(x*x+z*z);
            if (r>17.5 || r<2.5) continue;
            boolean ring = Math.abs(r-16)<.75 || Math.abs(r-10)<.65;
            boolean arms = (Math.abs(x)<=1 || Math.abs(z)<=1) && r>=6 && r<=17;
            if (!ring && !arms && ((x+z)%7!=0 || r>11)) continue;
            var material = ring ? Blocks.POLISHED_BLACKSTONE_BRICKS :
                    arms ? Blocks.CRYING_OBSIDIAN : Blocks.CRACKED_DEEPSLATE_BRICKS;
            work.add(new Decoration(new BlockPos(x,seabedY,z), material.defaultBlockState()));
        }
        // Broken obelisks and lower, decorative 'tentacle' ruins occupy a few
        // low-floor pockets instead of blocking the entire swim volume.
        for(int n=0;n<12;n++) {
            double a=2*Math.PI*n/12.0;
            int cx=(int)Math.round(Math.cos(a)*(n%2==0?49:82));
            int cz=(int)Math.round(Math.sin(a)*(n%2==0?49:82));
            int height=6+n%5;
            for(int y=0;y<height;y++) {
                int shift=(y>=3?((n%3)-1)*(y/4):0);
                var material = y==height-1 ? Blocks.SEA_LANTERN :
                        y%4==0 ? Blocks.CHISELED_POLISHED_BLACKSTONE :
                        y%3==0 ? Blocks.CRYING_OBSIDIAN : Blocks.POLISHED_BLACKSTONE_BRICKS;
                work.add(new Decoration(new BlockPos(cx+shift,seabedY+y,cz), material.defaultBlockState()));
            }
            // Detached arch fragment beside each obelisk, suggestive of
            // curled eldritch limbs without spawning extra combat entities.
            int sign=n%2==0?1:-1;
            for(int i=0;i<5;i++) {
                int x=cx+sign*(i+2),y=seabedY+2+i+(i>2?-(i-2)*2:0);
                work.add(new Decoration(new BlockPos(x,y,cz+sign*(i/3)),
                        (i==4?Blocks.CRYING_OBSIDIAN:Blocks.DEEPSLATE_BRICKS).defaultBlockState()));
            }
        }
        // Entrance-facing broken arches frame the distant ruins.
        for(int z:new int[]{-96,96})for(int x:new int[]{-36,36}) {
            for(int y=0;y<12;y++)for(int dx:new int[]{-4,4}) {
                if (y>9 && (x+z)%3==0) continue;
                work.add(new Decoration(new BlockPos(x+dx,seabedY+y,z),
                        (y%5==0?Blocks.CRACKED_DEEPSLATE_BRICKS:Blocks.DEEPSLATE_BRICKS).defaultBlockState()));
            }
            for(int dx=-4;dx<=4;dx++) {
                if((dx+z)%4==0)continue;
                work.add(new Decoration(new BlockPos(x+dx,seabedY+11,z),
                        Blocks.DEEPSLATE_BRICKS.defaultBlockState()));
            }
        }
        // Expanded drowned TEMPLE, deliberately outside the central combat lanes.
        // New pieces append after the original progress range, so an existing
        // arena finishes these without rebuilding the beloved crosshair plaza.
        for (int direction=0;direction<4;direction++) {
            double angle=direction*Math.PI/2.0;
            int dx=(int)Math.round(Math.cos(angle)*66);
            int dz=(int)Math.round(Math.sin(angle)*66);
            // Axial processional paths with chipped paving and parallel columns.
            for(int r=27;r<85;r++) for(int side=-2;side<=2;side++) {
                int x=(int)Math.round(Math.cos(angle)*r-Math.sin(angle)*side);
                int z=(int)Math.round(Math.sin(angle)*r+Math.cos(angle)*side);
                if(r%9==0 && side==0)continue; // collapsed stones
                var paving=(r+side)%7==0?Blocks.CRYING_OBSIDIAN:Blocks.POLISHED_BLACKSTONE_BRICKS;
                work.add(new Decoration(new BlockPos(x,seabedY,z),paving.defaultBlockState()));
            }
            // Monumental broken entrance columns and lintels, with visibly
            // different damage on each gate rather than identical trees.
            for(int side:new int[]{-1,1}) {
                int x=dx+(int)Math.round(-Math.sin(angle)*side*7);
                int z=dz+(int)Math.round(Math.cos(angle)*side*7);
                int height=12+((direction+side+4)%4)*2;
                for(int y=0;y<height;y++)for(int ox=-1;ox<=1;ox++)for(int oz=-1;oz<=1;oz++) {
                    if(y>height-3 && (ox==1&&oz==-1||ox==-1&&oz==1))continue;
                    var stone=y%4==0?Blocks.CHISELED_POLISHED_BLACKSTONE:y%5==0?Blocks.CRYING_OBSIDIAN:Blocks.POLISHED_BLACKSTONE_BRICKS;
                    work.add(new Decoration(new BlockPos(x+ox,seabedY+y,z+oz),stone.defaultBlockState()));
                }
            }
            for(int span=-6;span<=6;span++) {
                if((span+direction)%5==0)continue; // fallen bridge gaps
                int x=dx+(int)Math.round(-Math.sin(angle)*span);
                int z=dz+(int)Math.round(Math.cos(angle)*span);
                work.add(new Decoration(new BlockPos(x,seabedY+15+Math.abs(span)/3,z),
                        (span%3==0?Blocks.CRYING_OBSIDIAN:Blocks.DEEPSLATE_BRICKS).defaultBlockState()));
            }
        }
        // Eight partially collapsed shrine walls at diagonal sectors; each has
        // a stepped altar, runic stripes and enough gaps for swimming through.
        for(int n=0;n<8;n++) {
            double a=2*Math.PI*(n+.5)/8.0;
            int cx=(int)Math.round(Math.cos(a)*94);
            int cz=(int)Math.round(Math.sin(a)*94);
            for(int ix=-6;ix<=6;ix++)for(int iz=-4;iz<=4;iz++) {
                boolean border=(Math.abs(ix)==6||Math.abs(iz)==4);
                if(!border && !(Math.abs(ix)<3&&Math.abs(iz)<2))continue;
                if(border && ((ix*7+iz*5+n)%11==0))continue;
                work.add(new Decoration(new BlockPos(cx+ix,seabedY,cz+iz),
                        (border?Blocks.CRACKED_DEEPSLATE_BRICKS:Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState()));
                if(border) {
                    int h=2+Math.floorMod(ix*7+iz*11+n,5);
                    for(int y=1;y<=h;y++) {
                        if((ix*3+iz*5+y+n)%9==0)continue;
                        work.add(new Decoration(new BlockPos(cx+ix,seabedY+y,cz+iz),
                                (y==h&&y%2==0?Blocks.CRYING_OBSIDIAN:Blocks.DEEPSLATE_BRICKS).defaultBlockState()));
                    }
                }
            }
            // Star core on each collapsed shrine floor, well below player height.
            work.add(new Decoration(new BlockPos(cx,seabedY+1,cz),Blocks.CRYING_OBSIDIAN.defaultBlockState()));
        }
        return work;
    }

}
