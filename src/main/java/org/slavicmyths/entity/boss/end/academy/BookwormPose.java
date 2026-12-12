package org.slavicmyths.entity.boss.end.academy;
import java.util.*;
import net.minecraft.world.phys.Vec3;
/** Rigid frames sampled by arc length, using the prototype's 13 segments, 1.49 block spacing and jaw hinge. */
public final class BookwormPose {
    public static final int SEGMENTS=13,PARTS=14;
    public static final double SPACING=1.49;
    public static final Vec3 JAW=new Vec3(0,-.48,.1);
    public record Frame(Vec3 o,Vec3 x,Vec3 y,Vec3 z){
        public Vec3 vector(Vec3 v){return x.scale(v.x).add(y.scale(v.y)).add(z.scale(v.z));}
        public Vec3 point(Vec3 v){return o.add(vector(v));}
        public Frame local(Vec3 pivot,Vec3 r){return new Frame(point(pivot.subtract(rotate(pivot,r))),vector(rotate(new Vec3(1,0,0),r)),vector(rotate(new Vec3(0,1,0),r)),vector(rotate(new Vec3(0,0,1),r)));}
    }
    public record Pose(Frame[] body,Frame jaw,Frame[][] legs){}
    private record Path(List<Vec3> points,double[] distance,double total,Vec3[] sides){
        Vec3 sample(double d){
            int n=points.size();if(d<=0)return points.getFirst().add(points.get(1).subtract(points.getFirst()).normalize().scale(d));
            if(d>=total)return points.getLast().add(points.getLast().subtract(points.get(n-2)).normalize().scale(d-total));
            int a=0,b=n-1;while(b-a>1){int m=(a+b)/2;if(distance[m]<d)a=m;else b=m;}
            return points.get(a).lerp(points.get(b),(d-distance[a])/Math.max(1e-8,distance[b]-distance[a]));
        }
        Frame frame(double d){
            Vec3 p=sample(d),z=sample(d+.10).subtract(sample(d-.10)).normalize();
            if(z.lengthSqr()<.001)z=new Vec3(0,0,1);
            int i=Arrays.binarySearch(distance,Math.clamp(d,0,total));if(i<0)i=Math.max(0,-i-2);
            Vec3 x=sides[i];if(i+1<sides.length)x=x.lerp(sides[i+1],Math.clamp((d-distance[i])/Math.max(1e-8,distance[i+1]-distance[i]),0,1));
            x=x.subtract(z.scale(x.dot(z))).normalize();
            if(x.lengthSqr()<.001)x=(Math.abs(z.y)>.98?new Vec3(0,0,1):new Vec3(0,1,0)).cross(z).normalize();
            return new Frame(p,x,z.cross(x).normalize(),z);
        }
    }
    static double sm(double q){q=Math.clamp(q,0,1);return q*q*(3-2*q);}
    static Vec3 rotate(Vec3 v,Vec3 r){
        double a=Math.toRadians(r.x),b=Math.toRadians(r.y),c=Math.toRadians(r.z);
        double x=v.x,y=v.y*Math.cos(a)-v.z*Math.sin(a),z=v.y*Math.sin(a)+v.z*Math.cos(a);
        double xx=x*Math.cos(b)+z*Math.sin(b),zz=-x*Math.sin(b)+z*Math.cos(b);
        return new Vec3(xx*Math.cos(c)-y*Math.sin(c),xx*Math.sin(c)+y*Math.cos(c),zz);
    }
    private static Vec3 cat(Vec3 a,Vec3 b,Vec3 c,Vec3 d,double u){return b.scale(2).add(c.subtract(a).scale(u)).add(a.scale(2).subtract(b.scale(5)).add(c.scale(4)).subtract(d).scale(u*u)).add(a.scale(-1).add(b.scale(3)).subtract(c.scale(3)).add(d).scale(u*u*u)).scale(.5);}
    private static Path path(List<Vec3> p){
        var points=new ArrayList<Vec3>();for(int i=0;i<p.size()-1;i++)for(int j=0;j<20;j++)points.add(cat(p.get(Math.max(0,i-1)),p.get(i),p.get(i+1),p.get(Math.min(p.size()-1,i+2)),j/20D));points.add(p.getLast());
        double[] distance=new double[points.size()];Vec3[] sides=new Vec3[points.size()];Vec3 side=new Vec3(1,0,0);
        for(int i=0;i<distance.length;i++){
            if(i>0)distance[i]=distance[i-1]+points.get(i).distanceTo(points.get(i-1));
            Vec3 tangent=points.get(Math.min(points.size()-1,i+1)).subtract(points.get(Math.max(0,i-1))).normalize();
            if(tangent.lengthSqr()<.001)tangent=new Vec3(0,0,1);
            side=side.subtract(tangent.scale(side.dot(tangent))).normalize();
            if(side.lengthSqr()<.001)side=(Math.abs(tangent.y)>.98?new Vec3(0,0,1):new Vec3(0,1,0)).cross(tangent).normalize();
            sides[i]=side;
        }
        return new Path(points,distance,distance[distance.length-1],sides);
    }
    private static double distanceAt(Path p,int index){return p.distance[Math.min(p.distance.length-1,index*20)];}
    private static double lerp(double a,double b,double q){return a+(b-a)*sm(q);}
    public static double radius(int index){return index==0?1.6:1.32*(1-.57*Math.pow((index-1)/12D,1.65));}
    public static Frame identity(Vec3 p){return new Frame(p,new Vec3(1,0,0),new Vec3(0,1,0),new Vec3(0,0,1));}
    /** All positions are relative to the stationary arena anchor. The exit and target are locked by the server. */
    public static Pose compute(BookwormSkill skill,double tick,Vec3 mark,Vec3 entry,Vec3 normal,double idleClock){
        double q=Math.clamp(tick/skill.duration,0,1),t=skill.attack()||skill==BookwormSkill.DEATH?tick/20:idleClock/20;
        BookwormSkill mode=skill;double u=q;
        if(skill==BookwormSkill.FUSION){int stage=Math.min(2,(int)(q*3));mode=stage==0?BookwormSkill.BURROW:stage==1?BookwormSkill.WALL:BookwormSkill.CEILING;u=q*3-stage;}
        List<Vec3> pts=new ArrayList<>();double d;
        if(mode.travel()){
            Vec3 n=normal.normalize();if(n.lengthSqr()<.1)n=new Vec3(0,1,0);
            Vec3 side=new Vec3(-n.z,0,n.x);if(side.lengthSqr()<.1)side=new Vec3(1,0,0);
            Vec3 approach=entry.subtract(n.scale(19)),emerge=entry.add(n.scale(2.4));
            Vec3 end=mark.add(0,1.4,0),away=end.subtract(emerge).normalize();if(away.lengthSqr()<.01)away=n;
            // Enter the attack from a complete rigid idle curve, then re-form that curve during recovery.
            // Every section travels the same sampled line at a fixed arc-distance behind the head.
            for(int i=0;i<=22;i++){double v=i/22D;pts.add(new Vec3(8+Math.sin(v*6.4)*3,1.48+3*sm((v-.61)/.39),-16+v*24));}
            int start=pts.size()-1;
            pts.add(approach.subtract(side.scale(7)));pts.add(entry.subtract(n.scale(12)).subtract(side.scale(4)));pts.add(entry.subtract(n.scale(4)));int hidden=pts.size()-1;
            pts.add(entry);int mouth=pts.size()-1;pts.add(emerge);pts.add(end);int strike=pts.size()-1;pts.add(end.add(away.scale(5)).add(0,1,0));pts.add(end.add(away.scale(9)).add(side.scale(4)));
            for(int i=0;i<=22;i++){double v=i/22D;pts.add(new Vec3(8+Math.sin(v*6.4)*3,1.48+3*sm((v-.61)/.39),-16+v*24));}
            Path p=path(pts);double a=distanceAt(p,start),h=distanceAt(p,hidden),m=distanceAt(p,mouth),k=distanceAt(p,strike);
            d=u<.28?lerp(a,h,u/.28):u<.44?lerp(h,m,(u-.28)/.16):u<.72?lerp(m,k,(u-.44)/.28):lerp(k,p.total,(u-.72)/.28);
            return frames(p,d,skill,mode,t,u,q);
        }
        if(mode==BookwormSkill.SWEEP){for(int i=0;i<=26;i++){double a=-Math.PI*.9+i*.25;pts.add(mark.add(Math.cos(a)*8,1.55+Math.sin(a*2)*.3,Math.sin(a)*8));}Path p=path(pts);return frames(p,20+q*Math.max(0,p.total-20),skill,mode,t,u,q);}
        for(int i=0;i<=22;i++){double v=i/22D,z=-16+v*24,x=8+Math.sin(v*6.4+t*.9)*(mode==BookwormSkill.MOVE?4:3),y=1.48+Math.sin(v*4+t*2)*.13+3*sm((v-.61)/.39);
            if(mode==BookwormSkill.DEATH)y=y+(.65-y)*sm(q);if(mode==BookwormSkill.MOVE)z+=Math.sin(t)*2;pts.add(new Vec3(x,y,z));}
        Path p=path(pts);return frames(p,p.total,skill,mode,t,u,q);
    }
    private static Pose frames(Path p,double d,BookwormSkill skill,BookwormSkill mode,double t,double u,double q){
        Frame[] body=new Frame[PARTS];Frame[][] legs=new Frame[SEGMENTS][2];body[0]=p.frame(d);
        double jaw=32+5*Math.sin(t*2);if(mode.travel()){jaw=12+35*Math.sin(Math.PI*Math.clamp((u-.32)/.35,0,1));if(mode==BookwormSkill.GRAB&&u>.56)jaw=5;}if(skill==BookwormSkill.DEATH)jaw=20*sm(q);
        Frame hinge=body[0].local(JAW,new Vec3(jaw,0,0));
        for(int i=0;i<SEGMENTS;i++){Frame a=body[i+1]=p.frame(d-2-i*SPACING);double r=radius(i+1);
            for(int j=0;j<2;j++){int side=j==0?-1:1;double angle=skill==BookwormSkill.DEATH?15*sm(q):Math.sin(t*5-i*.8+side)*(skill==BookwormSkill.IDLE?7:19);legs[i][j]=a.local(new Vec3(side*r*.93,-r*.18,.08),new Vec3(angle,0,side*Math.sin(t*4-i*.6)*8));}}
        return new Pose(body,hinge,legs);
    }
    private BookwormPose(){}
}
