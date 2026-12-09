package com.devaxo.templeoftheaxolotl.underworld;

import java.util.ArrayList;
import java.util.List;
import static com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.*;

/** Forward-only, curvature-constrained ferry routing in the canonical river corridor. */
final class FerryRoutePlanner {
    record Point(double x,double z,double heading) {}
    private record Word(String turns,double a,double b,double c) {}
    private static final double TAU=2*Math.PI, STEP=.22;
    private static double mod(double a){return (a%TAU+TAU)%TAU;}
    private static double centerline(double z){int border=GATE;for(int b:BORDERS)if(Math.abs(z-b)<Math.abs(z-border))border=b;
        double t=Math.max(0,Math.min(1,(Math.abs(z-border)-9)/16));t=t*t*(3-2*t);return center(border)*(1-t)+center(z)*t;}
    private static Point middle(double z,double sign){return new Point(centerline(z),z,Math.atan2(sign,sign*(centerline(z+.1)-centerline(z-.1))/.2));}
    private static boolean clear(Point p){
        // Check the hull rather than just the mathematical path. Gate opening is seven blocks wide.
        double dx=Math.cos(p.heading),dz=Math.sin(p.heading);
        double[] lengths={-3.5,-2.875,-1.94,-.875,.125,1.19,2.125,2.75,3.5};
        double[] widths={.28,.57,.78,.81,.81,.78,.57,.28,.28};
        for(int i=0;i<lengths.length;i++)for(int sign:new int[]{-1,1}){
            double along=lengths[i],side=sign*widths[i];
            double x=p.x+along*dx-side*dz,z=p.z+along*dz+side*dx;
            if(!river((int)Math.floor(x),(int)Math.floor(z))||Math.abs(x-center(z))>bank(z)-1)return false;
            for(int border:BORDERS)if(Math.abs(z-border)<2.5&&Math.abs(x-Math.round(center(border)))>2.6)return false;
            // The bank piers protrude nine blocks into the river. Allow adjacency to the
            // landing ladder, but do not sweep the hull across the actual deck.
            int bx=(int)Math.floor(x),bz=(int)Math.floor(z);
            for(int stop=0;stop<4;stop++)if(Math.abs(bz-STOPS[stop])<=2)for(int bankSide:new int[]{-1,1}){
                var dock=dock(stop,bankSide);int offset=bankSide*(bx-dock.getX());if(offset>=-9&&offset<=3)return false;
            }
            // The original island mooring can touch the pier with its narrow tip.
            // Keep the broad hull out of the deck, including during turns.
            if(Math.abs(along)<3){var islandDock=dock(4);if(Math.abs(bx-islandDock.getX())<=2&&bz-islandDock.getZ()>=-5&&bz-islandDock.getZ()<=12)return false;}
        }
        return true;
    }
    private static void add(List<Word> list,String type,double t,double p,double q){if(Double.isFinite(t)&&Double.isFinite(p)&&Double.isFinite(q))list.add(new Word(type,mod(t),p,mod(q)));}
    private static List<Word> words(double a,double b,double d){
        double sa=Math.sin(a),sb=Math.sin(b),ca=Math.cos(a),cb=Math.cos(b),cab=Math.cos(a-b),p2,tmp,t,p,q;
        List<Word> out=new ArrayList<>();
        p2=2+d*d-2*cab+2*d*(sa-sb);if(p2>=0){tmp=Math.atan2(cb-ca,d+sa-sb);add(out,"LSL",-a+tmp,Math.sqrt(p2),b-tmp);}
        p2=2+d*d-2*cab+2*d*(sb-sa);if(p2>=0){tmp=Math.atan2(ca-cb,d-sa+sb);add(out,"RSR",a-tmp,Math.sqrt(p2),-b+tmp);}
        p2=-2+d*d+2*cab+2*d*(sa+sb);if(p2>=0){p=Math.sqrt(p2);tmp=Math.atan2(-ca-cb,d+sa+sb)-Math.atan2(-2,p);add(out,"LSR",-a+tmp,p,-b+tmp);}
        p2=d*d-2+2*cab-2*d*(sa+sb);if(p2>=0){p=Math.sqrt(p2);tmp=Math.atan2(ca+cb,d-sa-sb)-Math.atan2(2,p);add(out,"RSL",a-tmp,p,b-tmp);}
        tmp=(6-d*d+2*cab+2*d*(sa-sb))/8;if(Math.abs(tmp)<=1){p=mod(TAU-Math.acos(tmp));t=mod(a-Math.atan2(ca-cb,d-sa+sb)+p/2);q=mod(a-b-t+p);add(out,"RLR",t,p,q);}
        tmp=(6-d*d+2*cab+2*d*(sb-sa))/8;if(Math.abs(tmp)<=1){p=mod(TAU-Math.acos(tmp));t=mod(-a-Math.atan2(ca-cb,d+sa-sb)+p/2);q=mod(b-a-t+p);add(out,"LRL",t,p,q);}
        return out;
    }
    private static Point step(Point a,char turn,double distance,double radius){
        if(turn=='S')return new Point(a.x+distance*Math.cos(a.heading),a.z+distance*Math.sin(a.heading),a.heading);
        double k=(turn=='L'?1:-1)/radius,h=a.heading+k*distance;
        return new Point(a.x+(Math.sin(h)-Math.sin(a.heading))/k,a.z+(Math.cos(a.heading)-Math.cos(h))/k,h);
    }
    private static List<Point> connect(Point start,Point end){
        double best=Double.POSITIVE_INFINITY;List<Point> result=null;
        double dx=end.x-start.x,dz=end.z-start.z,dir=Math.atan2(dz,dx);
        for(double radius:new double[]{8,6,4.5}){
            for(Word w:words(mod(start.heading-dir),mod(end.heading-dir),Math.hypot(dx,dz)/radius)){
                double cost=(w.a+w.b+w.c)*radius;if(cost>=best)continue;
                var path=new ArrayList<Point>();Point pt=start;boolean good=true;
                double[] lengths={w.a,w.b,w.c};
                for(int k=0;k<3&&good;k++){
                    double distance=lengths[k]*radius;if(distance<1e-7)continue;
                    int n=(int)Math.ceil(distance/STEP);
                    for(int i=0;i<n;i++){pt=step(pt,w.turns.charAt(k),distance/n,radius);if(!clear(pt)){good=false;break;}path.add(pt);}
                }
                if(good&&!path.isEmpty()&&Math.hypot(pt.x-end.x,pt.z-end.z)<.005&&Math.abs(Math.atan2(Math.sin(pt.heading-end.heading),Math.cos(pt.heading-end.heading)))<.005){path.set(path.size()-1,end);best=cost;result=path;}
            }
            if(result!=null)return result; // Prefer wide arcs to tight manoeuvres.
        }
        return result;
    }
    private static List<Point> dockLeg(Point from,double x,double z,double sign){
        List<Point> a=connect(from,new Point(x,z,Math.atan2(sign,0))),b=connect(from,new Point(x,z,Math.atan2(-sign,0)));
        if(a==null)return b;if(b==null)return a;return length(from,a)<=length(from,b)?a:b;
    }
    static double length(Point from,List<Point> list){double total=0;for(Point p:list){total+=Math.hypot(p.x-from.x,p.z-from.z);from=p;}return total;}
    static List<Point> plan(double x,double z,float yaw,double endX,double endZ){
        Point start=new Point(x,z,Math.toRadians(yaw+90));double distance=Math.abs(endZ-z),sign=endZ>=z?1:-1;
        if(distance<65){var direct=dockLeg(start,endX,endZ,sign);if(direct!=null)return direct;}
        // Tangent-constrained approach to a centerline waypoint, then tangent-constrained docking.
        for(double offset:new double[]{32,44,22,56,14,0,-22,-36}){
            double aZ=z+sign*Math.min(Math.max(0,distance*.45),offset),bZ=endZ-sign*Math.min(32,distance*.35);
            if(sign*(bZ-aZ)<.5)continue;
            Point a=middle(aZ,sign),b=middle(bZ,sign);var first=connect(start,a);if(first==null)continue;
            var last=dockLeg(b,endX,endZ,sign);if(last==null)continue;
            var all=new ArrayList<>(first);int n=Math.max(1,(int)Math.ceil(Math.abs(bZ-aZ)/STEP));boolean safe=true;
            for(int i=1;i<=n;i++){Point pt=middle(aZ+(bZ-aZ)*i/n,sign);if(!clear(pt)){safe=false;break;}all.add(pt);}
            if(safe){all.addAll(last);return all;}
        }
        return null; // Do not spin, teleport, or cross land when there is no safe path.
    }
}
