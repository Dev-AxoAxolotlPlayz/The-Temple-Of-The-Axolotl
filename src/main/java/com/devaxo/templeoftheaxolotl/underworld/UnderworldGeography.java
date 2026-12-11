package com.devaxo.templeoftheaxolotl.underworld;
import net.minecraft.core.BlockPos;
/** Shared canonical seed-independent landscape and placement predicates. */
public final class UnderworldGeography {
 public static final int MIN_X=-1250, MAX_X=1250, MIN_Z=0, MAX_Z=2500;
 public static boolean inside(double x,double z){return x>=MIN_X&&x<MAX_X&&z>=MIN_Z&&z<MAX_Z;}
 public static boolean chunkInside(int x,int z){return x*16<MAX_X&&x*16+15>=MIN_X&&z*16<MAX_Z&&z*16+15>=MIN_Z;}
 public static final int WATER=62,GATE=1600,LAKE=1920;
 public static final int[] BORDERS={240,640,1040,GATE};
 public static boolean wallColumn(int z){for(int b:BORDERS)if(Math.abs(z-b)<=1)return true;return false;}
 public static BlockPos gate(int border){return new BlockPos((int)Math.round(center(border)),WATER+1,border);}
 public static boolean canonicalGate(BlockPos p){for(int b:BORDERS)if(p.equals(gate(b)))return true;return false;}
 public static final int[] STOPS={80,480,880,1280,1920};
 public static int region(double z){return region(center(z),z);}
 public static int region(double x,double z){return z<240?0:z<640?1:z<1040?2:z<GATE?3:4;}
 public static double center(double z){return 18*Math.sin(z/115.0)+9*Math.sin(z/47.0);}
 public static int side(int stop){return stop%2==0?1:-1;}
 public static double bank(double z){return Math.abs(z-LAKE)<200?Math.max(23,115*Math.sqrt(Math.max(0,1-Math.pow((z-LAKE)/200,2)))):23+2*Math.sin(z/23.0);}
 public static boolean island(int x,int z){return Math.hypot(x-center(LAKE),z-LAKE)<24;}
 public static boolean river(int x,int z){return inside(x,z)&&z<LAKE+200&&Math.abs(x-center(z))<bank(z)&&!island(x,z);}
 public static double shore(int x,int z){return Math.abs(x-center(z))-bank(z);}
 public static boolean sand(int x,int z){return river(x,z)||z<LAKE+200&&!island(x,z)&&shore(x,z)<4+2*Math.sin(z/11.0+x/13.0)||island(x,z)&&Math.hypot(x-center(LAKE),z-LAKE)>20;}
 public static BlockPos dock(int i){return dock(i,side(i));}
 public static BlockPos dock(int i,int bankSide){if(i==4)return new BlockPos((int)Math.round(center(LAKE)),WATER+2,LAKE-26);int z=STOPS[i];return new BlockPos((int)Math.round(center(z))+bankSide*((int)Math.ceil(bank(z))+2),WATER+2,z);}
 public static BlockPos trial(int i){int z=STOPS[i+1];return new BlockPos((int)Math.round(center(z))+side(i+1)*125,68,z);}
 public static BlockPos home(){return new BlockPos((int)Math.round(center(LAKE)),68,LAKE);}
 public static BlockPos gate(){return new BlockPos((int)Math.round(center(GATE)),WATER+1,GATE);}
 public static boolean trialArea(int x,int z){for(int i=0;i<3;i++){var p=trial(i);if(Math.abs(x-p.getX())<=16&&Math.abs(z-p.getZ())<=16)return true;}return false;}
 public static boolean path(int x,int z){for(int i=0;i<4;i++)for(int side:new int[]{-1,1}){var d=dock(i,side);if(Math.abs(z-d.getZ())<=3&&side*(x-d.getX())>=-10&&side*(x-d.getX())<=110)return true;}return false;}
 public static boolean onDock(int x,int z){for(int i=0;i<4;i++)for(int bankSide:new int[]{-1,1}){var d=dock(i,bankSide);int off=bankSide*(x-d.getX());if(Math.abs(z-d.getZ())<=2&&off>=-9&&off<=3)return true;}var d=dock(4);return Math.abs(x-d.getX())<=2&&z>=d.getZ()-5&&z<=d.getZ()+12;}
 public static boolean dockArea(int x,int z){for(int i=0;i<4;i++)for(int side:new int[]{-1,1}){var d=dock(i,side);if(Math.abs(z-d.getZ())<=5&&Math.abs(x-d.getX())<=14)return true;}return Math.abs(x-dock(4).getX())<=5&&Math.abs(z-dock(4).getZ())<=15;}
 private static boolean nearBorder(int z){for(int b:BORDERS)if(Math.abs(z-b)<13)return true;return false;}
 public static boolean protectedArea(int x,int z){return trialArea(x,z)||path(x,z)||dockArea(x,z)||island(x,z)||wallColumn(z)||nearBorder(z);}
 private static boolean trialApproach(int x,int z){for(int i=0;i<3;i++){var p=trial(i);if(Math.max(Math.abs(x-p.getX()),Math.abs(z-p.getZ()))<=32)return true;}return false;}
 public static boolean pit(int x,int z){return region(x,z)==3&&!river(x,z)&&shore(x,z)>38&&!trialApproach(x,z)&&!protectedArea(x,z)&&Math.sin(x/18.0)*Math.cos(z/24.0)>.66;}
 public static boolean lava(int x,int z){return region(x,z)==3&&!river(x,z)&&shore(x,z)>15&&!trialApproach(x,z)&&!protectedArea(x,z)&&!pit(x,z)&&Math.sin(x/11.0+1.2)*Math.sin(z/15.0-2.5)>.84;}
 public static boolean flowerSite(int x,int z){if(region(x,z)!=3||river(x,z)||protectedArea(x,z)||pit(x,z)||lava(x,z))return false;for(int dx=-3;dx<=3;dx+=3)for(int dz=-3;dz<=3;dz+=3)if(pit(x+dx,z+dz)||lava(x+dx,z+dz))return true;return false;}
 public static boolean treeColumn(int x,int z,int r){return inside(x,z)&&region(x,z)==r&&!river(x,z)&&!sand(x,z)&&!protectedArea(x,z)&&!pit(x,z)&&!lava(x,z);}
 public static int surface(int x,int z){if(trialArea(x,z))return trial(region(x,z)-1).getY()-1;if(island(x,z)){double inland=24-Math.hypot(x-center(LAKE),z-LAKE);return Math.min(67,WATER+Math.max(0,(int)(inland/2)));}if(river(x,z))return WATER-Math.max(1,Math.min(8,(int)(-shore(x,z)*.6)));double d=shore(x,z);int h=63+(int)Math.round(Math.min(1,Math.max(0,d)/35)*(5+3*Math.sin(x/29.0)+2*Math.cos(z/41.0)));if(path(x,z)){double f=1-Math.min(1,Math.max(0,d)/28);h=(int)Math.round(h*(1-f)+64*f);}if(!protectedArea(x,z)&&region(x,z)<4&&!river(x,z)&&shore(x,z)>8){double nearest=Math.min(Math.abs(z-(240+17*Math.sin(x/38)+7*Math.sin(x/17))),Math.min(Math.abs(z-(640+17*Math.sin(x/38)+7*Math.sin(x/17))),Math.abs(z-(1040+17*Math.sin(x/38)+7*Math.sin(x/17)))));if(nearest<16)h+=(int)((1-nearest/16)*(3+2*Math.sin(x/8.0)));}for(int i=0;i<4;i++)for(int side:new int[]{-1,1}){var dock=dock(i,side);int off=side*(x-dock.getX());double dist=Math.max(Math.max(0,Math.abs(z-dock.getZ())-2),Math.max(0,Math.max(-9-off,off-3)));if(dist<8){double f=1-dist/8;f=f*f*(3-2*f);h=(int)Math.round(h*(1-f)+WATER*f);}}if(pit(x,z))h-=12;if(lava(x,z))h-=3;if(region(x,z)==4&&z>1770&&z<2060&&Math.abs(x-center(z))>145)h+=Math.max(0,(int)(22*Math.sin((z-1770)/290.0*Math.PI)));if(z<LAKE+200&&d>=0&&d<14&&!wallColumn(z)&&!dockArea(x,z))h=Math.min(h,WATER+(int)(d/2));for(int i=0;i<3;i++){var t=trial(i);int dist=Math.max(Math.abs(x-t.getX()),Math.abs(z-t.getZ()));if(dist<32){int delta=dist-16;h=t.getY()-1+Math.max(-delta,Math.min(delta,h-(t.getY()-1)));}}return h;}
 public static boolean borderRock(int x,int z){if(protectedArea(x,z)||river(x,z)||shore(x,z)<8||region(x,z)==4)return false;for(int b:new int[]{240,640,1040})if(Math.abs(z-b)<3+2*Math.sin(x/11.0))return Math.floorMod(hash(x,z),100)<55;return false;}
 public static long hash(int x,int z){long v=x*341873128712L+z*132897987541L+6181977L;v^=v>>>33;v*=0xff51afd7ed558ccdL;return v;}
 private UnderworldGeography(){}
}
