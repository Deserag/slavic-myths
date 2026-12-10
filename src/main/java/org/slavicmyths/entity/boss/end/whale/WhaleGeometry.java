package org.slavicmyths.entity.boss.end.whale;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Same source coordinates, 32x renderer scale and articulated pivots as the whale model.
 * Model units are 1/16 at base scale; 32x means two world blocks per unit.
 * Positive model Z points backwards, positive model Y points down.
 */
public final class WhaleGeometry {
    public static final double SCALE=2, GROUND=24.016;
    public record Box(int node,double x,double y,double z,double w,double h,double d){}
    public record Pose(Vec3 origin,float yaw,int age,WhaleRules.Skill skill,int skillAge){}
    public static final int BODY=0,LEFT=1,RIGHT=2,TAIL0=3,TAIL1=4;
    public static final List<Box> BOXES=List.of(
        new Box(BODY,-10,-9,-13,20,16,25),
        new Box(BODY,-8,6,-13,16,2,23),
        new Box(BODY,-10,-9,-18,20,12,5),
        new Box(BODY,-9,3.8,-18,18,4,5),
        new Box(BODY,-8.5,3,-17.8,17,0.8,4.8),
        new Box(BODY,-9,-7.5,-22,18,10.5,4),
        new Box(BODY,-8.5,3.8,-22,17,3.4,4),
        new Box(BODY,-8,3,-21.8,16,0.8,3.8),
        new Box(BODY,-8,-6,-26,16,8.5,4),
        new Box(BODY,-7.3,3.2,-26,14.6,2.7,4),
        new Box(BODY,-7,2.5,-25.8,14,0.7,3.8),
        new Box(BODY,-6,-4.5,-28,12,6.6,2),
        new Box(BODY,-5.7,2.8,-28,11.4,2.3,2),
        new Box(BODY,-5.4,2.1,-27.8,10.8,0.7,1.8),
        new Box(BODY,-7,-9.6,-17,14,0.6,3),
        new Box(BODY,-5.7,-8,-21,11.4,0.5,2),
        new Box(BODY,-10.55,-4.5,-17.3,0.7,3.6,3.6),
        new Box(BODY,9.85,-4.5,-17.3,0.7,3.6,3.6),
        new Box(BODY,-10.82,-3.6,-16.55,0.29,1.8,1.8),
        new Box(BODY,10.53,-3.6,-16.55,0.29,1.8,1.8),
        new Box(LEFT,-13,0,0,13,2,8),new Box(LEFT,-17,0,4,4,1,4),
        new Box(RIGHT,0,0,0,13,2,8),new Box(RIGHT,13,0,4,4,1,4),
        new Box(TAIL0,-6,-5,0,12,10,11),
        new Box(TAIL1,-3,-3,0,6,6,6),
        new Box(TAIL1,-13,-1,5,13,2,7),new Box(TAIL1,0,-1,5,13,2,7));
    public static final List<Box> HIT_SECTIONS=split(BOXES,4);
    private static List<Box> split(List<Box> boxes,double step){
        List<Box> result=new ArrayList<>();
        for(Box b:boxes)for(double x=0;x<b.w;x+=step)for(double z=0;z<b.d;z+=step)
            result.add(new Box(b.node,b.x+x,b.y,b.z+z,Math.min(step,b.w-x),b.h,Math.min(step,b.d-z)));
        return List.copyOf(result);
    }
    public static float pitch(int node,float age,WhaleRules.Skill s,int t){
        float wave=(float)Math.sin(age*.035F),strike=strike(s,t);
        return switch(node){
            case BODY->s==WhaleRules.Skill.BREACH?strike*(t<55?.28F:-.28F):0;
            case TAIL0->wave*.12F+(s==WhaleRules.Skill.TAIL?strike*.45F:0);
            case TAIL1->(float)Math.sin(age*.035F-.65F)*.18F+(s==WhaleRules.Skill.TAIL?strike*.6F:0);
            default->0;
        };
    }
    public static float roll(int node,float age,WhaleRules.Skill s,int t){
        float wave=(float)Math.sin(age*.035F),strike=strike(s,t);
        return switch(node){
            case BODY->s==WhaleRules.Skill.ROLL?strike*1.45F:0;
            case LEFT->wave*.12F+(s==WhaleRules.Skill.LEFT_FIN?strike*.65F:0);
            case RIGHT->-wave*.12F-(s==WhaleRules.Skill.RIGHT_FIN?strike*.65F:0);
            default->0;
        };
    }
    private static float strike(WhaleRules.Skill s,int t){return (float)Math.sin(Math.PI*Math.min(1,t/(float)Math.max(1,s.duration)));}
    private static Vec3 pivot(int node){return switch(node){
        case BODY->new Vec3(0,14,0);
        case LEFT->new Vec3(-9,2,-5);
        case RIGHT->new Vec3(9,2,-5);
        case TAIL0->new Vec3(0,0,12);
        case TAIL1->new Vec3(0,0,11);
        default->Vec3.ZERO;};}
    private static int parent(int node){return node==TAIL1?TAIL0:node==BODY?-1:BODY;}
    // ModelPart applies Rz * Ry * Rx; these parts have no Y rotation.
    private static Vec3 rx(Vec3 p,double a){double c=Math.cos(a),s=Math.sin(a);return new Vec3(p.x,p.y*c-p.z*s,p.y*s+p.z*c);}
    private static Vec3 rz(Vec3 p,double a){double c=Math.cos(a),s=Math.sin(a);return new Vec3(p.x*c-p.y*s,p.x*s+p.y*c,p.z);}
    private static Vec3 rotate(Vec3 p,int node,Pose pose){return rz(rx(p,pitch(node,pose.age,pose.skill,pose.skillAge)),roll(node,pose.age,pose.skill,pose.skillAge));}
    public static Vec3 world(Vec3 local,int node,Pose pose){
        Vec3 p=local;
        for(int n=node;n>=0;n=parent(n))p=rotate(p,n,pose).add(pivot(n));
        double a=Math.toRadians(pose.yaw),c=Math.cos(a),s=Math.sin(a);
        return pose.origin.add(SCALE*(p.x*c+p.z*s),SCALE*(GROUND-p.y),SCALE*(p.x*s-p.z*c));
    }
    public static Vec3 local(Vec3 world,int node,Pose pose){
        Vec3 d=world.subtract(pose.origin);double a=Math.toRadians(pose.yaw),c=Math.cos(a),s=Math.sin(a);
        Vec3 p=new Vec3((d.x*c+d.z*s)/SCALE,GROUND-d.y/SCALE,(d.x*s-d.z*c)/SCALE);
        int[] chain=node==BODY?new int[]{BODY}:node==TAIL1?new int[]{BODY,TAIL0,TAIL1}:new int[]{BODY,node};
        for(int n:chain)p=rx(rz(p.subtract(pivot(n)),-roll(n,pose.age,pose.skill,pose.skillAge)),-pitch(n,pose.age,pose.skill,pose.skillAge));
        return p;
    }
    private static AABB bounds(Vec3 a,Vec3 b){return new AABB(a,b);}
    public static AABB worldBox(Box b,Pose p){
        AABB out=null;
        for(double x:new double[]{b.x,b.x+b.w})for(double y:new double[]{b.y,b.y+b.h})for(double z:new double[]{b.z,b.z+b.d}){
            Vec3 v=world(new Vec3(x,y,z),b.node,p);
            if(out==null)out=bounds(v,v);else out=out.minmax(bounds(v,v));
        }
        return out;
    }
    private static AABB localBounds(AABB query,int node,Pose p){
        AABB out=null;
        for(double x:new double[]{query.minX,query.maxX})for(double y:new double[]{query.minY,query.maxY})for(double z:new double[]{query.minZ,query.maxZ}){
            Vec3 v=local(new Vec3(x,y,z),node,p);
            if(out==null)out=bounds(v,v);else out=out.minmax(bounds(v,v));
        }
        return out;
    }
    public static double distance(Vec3 point,Pose p){
        double best=Double.POSITIVE_INFINITY;
        for(Box b:BOXES){Vec3 v=local(point,b.node,p);
            double x=Math.max(0,Math.max(b.x-v.x,v.x-b.x-b.w)),y=Math.max(0,Math.max(b.y-v.y,v.y-b.y-b.h)),z=Math.max(0,Math.max(b.z-v.z,v.z-b.z-b.d));
            best=Math.min(best,SCALE*Math.sqrt(x*x+y*y+z*z));
        }
        return best;
    }
    /** A local surface contact, with no snapping to a remote or invisible plane. */
    public record Contact(int node,Vec3 local){}
    public static Contact contact(Vec3 feet,Pose p){
        Contact best=null;double error=Double.POSITIVE_INFINITY;
        for(Box b:BOXES){
            Vec3 v=local(feet,b.node,p);
            if(v.x<b.x-.10||v.x>b.x+b.w+.10||v.z<b.z-.10||v.z>b.z+b.d+.10)continue;
            Vec3 surface=world(new Vec3(v.x,b.y,v.z),b.node,p);
            Vec3 up=world(new Vec3(v.x,b.y-1,v.z),b.node,p).subtract(surface);
            if(up.y<1.4)continue; // do not glue walkers to steep surfaces
            double e=Math.abs(surface.y-feet.y);
            double tolerance=.24+.8*Math.sqrt(Math.max(0,1-up.y*up.y/4));
            if(e<=tolerance&&e<=error){error=e;best=new Contact(b.node,new Vec3(v.x,b.y,v.z));}
        }
        return best;
    }
    /** Only nearby local cells are converted to collision shapes, not the entire 112-block animal. */
    public static void collect(AABB query,Pose p,List<AABB> result){
        double step=.5; // 1 block in world space; tight bounds even when rotated
        for(Box b:BOXES){
            if(!worldBox(b,p).intersects(query))continue;
            AABB q=localBounds(query,b.node,p).inflate(.5);
            double x0=Math.max(0,Math.floor((q.minX-b.x)/step)*step),x1=Math.min(b.w,q.maxX-b.x);
            double y0=Math.max(0,Math.floor((q.minY-b.y)/step)*step),y1=Math.min(b.h,q.maxY-b.y);
            double z0=Math.max(0,Math.floor((q.minZ-b.z)/step)*step),z1=Math.min(b.d,q.maxZ-b.z);
            for(double x=x0;x<x1;x+=step)for(double y=y0;y<y1;y+=step)for(double z=z0;z<z1;z+=step){
                AABB a=worldBox(new Box(b.node,b.x+x,b.y+y,b.z+z,Math.min(step,b.w-x),Math.min(step,b.h-y),Math.min(step,b.d-z)),p);
                if(a.intersects(query))result.add(a);
            }
        }
    }
    private WhaleGeometry(){}
}
