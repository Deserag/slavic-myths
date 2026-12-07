package org.slavicmyths.entity.boss.badlands.geometry;

import java.util.ArrayList;
import java.util.List;

/** Procedural port of approved Python mesh V1, in model voxels (16/block).
 * Original coordinate system X lateral, Y aft, Z up. No substitute cuboids. */
public final class BasiliskGeometry {
    public static final int BODY=0, NECK=1, HEAD=2, JAW=3, TAIL=4, LEFT_LEG=5, RIGHT_LEG=6, LEFT_WING=7, RIGHT_WING=8;
    public record V(double x,double y,double z){
        V plus(V b){return new V(x+b.x,y+b.y,z+b.z);}
        public V sub(V b){return new V(x-b.x,y-b.y,z-b.z);}
        V mul(double s){return new V(x*s,y*s,z*s);}
        double dot(V b){return x*b.x+y*b.y+z*b.z;}
        public V cross(V b){return new V(y*b.z-z*b.y,z*b.x-x*b.z,x*b.y-y*b.x);}
        public V norm(){return mul(1/Math.max(1e-8,Math.sqrt(dot(this))));}
    }
    public record Face(int group,int rgb,V[] points){}
    private static final ArrayList<Face> building=new ArrayList<>();
    private static int group;
    private static V v(double x,double y,double z){return new V(x,y,z);}
    private static V[] path(double... p){V[] q=new V[p.length/3];for(int i=0;i<q.length;i++)q[i]=v(p[3*i],p[3*i+1],p[3*i+2]);return q;}
    private static double[] a(double... x){return x;}
    private static int[] c(int... x){return x;}
    private static final int[] OLIVE=c(0x526b40,0x65794a,0x50623d,0x3e5539,0x495e3d,0x60784c,0x516b43,0x3c5036),
        DARK=c(0x2f4438,0x354b3c,0x3d513e,0x273b32,0x435b43,0x3a4d39,0x334a39,0x24382c),
        LEG=c(0x85864b,0x979957,0x737b45,0x646b3d,0x8e9455,0x7c8249,0xa1a15e,0x757949),
        RED=c(0xb94b32,0xd05a3b,0x963a2a);
    private static void face(int color,V... p){building.add(new Face(group,color,p));}
    private static V[] reverse(V[] p){V[] q=p.clone();for(int i=0;i<p.length;i++)q[i]=p[p.length-1-i];return q;}
    private static void loft(V[] p,double[] widths,double[] depths,int[] palette,double bevel){
        V[][] rings=new V[p.length][8];
        for(int i=0;i<p.length;i++){
            V d=p[Math.min(i+1,p.length-1)].sub(p[Math.max(0,i-1)]).norm(),u=v(1,0,0);u=u.sub(d.mul(u.dot(d))).norm();V w=d.cross(u);
            double a=widths[i]/2,b=depths[i]/2,k=1-bevel;
            double[][] uv={{-a,-b*k},{-a*k,-b},{a*k,-b},{a,-b*k},{a,b*k},{a*k,b},{-a*k,b},{-a,b*k}};
            for(int j=0;j<8;j++)rings[i][j]=p[i].plus(u.mul(uv[j][0])).plus(w.mul(uv[j][1]));
        }
        face(palette[0],reverse(rings[0]));face(palette[palette.length-1],rings[p.length-1]);
        for(int j=0;j<rings.length-1;j++)for(int k=0;k<8;k++)face(palette[(k+j*3)%palette.length],rings[j][k],rings[j][(k+1)%8],rings[j+1][(k+1)%8],rings[j+1][k]);
    }
    private static void fin(double x,double y,double z,double thick,double length,double height,double lean,int color){
        V[] a=path(x-thick/2,y-length/2,z,x-thick/2,y+length/2,z,x-thick/2,y+lean,z+height);
        V[] b=new V[3];for(int i=0;i<3;i++)b[i]=a[i].plus(v(thick,0,0));face(color,reverse(a));face(color,b);
        for(int i=0;i<3;i++)face(color,a[i],a[(i+1)%3],b[(i+1)%3],b[i]);
    }
    private static void panel(V center,V u,V w,double width,double height,double thickness,int color){
        V n=u.cross(w).norm();V[] a=new V[4],b=new V[4];int[][] signs={{-1,-1},{1,-1},{1,1},{-1,1}};
        for(int i=0;i<4;i++){a[i]=center.plus(u.mul(signs[i][0]*width/2)).plus(w.mul(signs[i][1]*height/2));b[i]=a[i].plus(n.mul(thickness));}
        face(color,reverse(a));face(color,b);for(int i=0;i<4;i++)face(color,a[i],a[(i+1)%4],b[(i+1)%4],b[i]);
    }
    static {
        group=BODY;
        loft(path(0,-24,36,0,-18,39,0,-7,42,0,10,42,0,24,44,0,30,44),a(19,31,37,35,27,19),a(22,29,30,27,21,17),OLIVE,.18);
        group=NECK;
        loft(path(0,-19,42,0,-25,48,0,-32,56,0,-36,65,0,-38,69),a(23,21,17,15,17),a(24,22,18,16,16),DARK,.12);
        for(int i=0;i<4;i++){double y=-27-i*3.4,z=42+i*5.7;loft(path(0,y-6,z-1,0,y-7,z+3),a(17-i*1.5,16-i*1.5),a(5,4),c(0x25392e,0x34463a),.12);}
        group=HEAD;
        loft(path(0,-49,66,0,-45,66,0,-35,66,0,-29,66),a(19,24,23,17),a(17,20,20,17),OLIVE,.13);
        loft(path(0,-48,66,0,-54,65,0,-61,62,0,-65,60),a(14,14,9,3),a(12,10,6,2),c(0xc5aa63,0xe2c47a,0xae914c,0xe4c981),.10);
        group=JAW;
        loft(path(0,-48,59.8,0,-55,59.6,0,-62,59.1),a(12,11,4),a(3.3,3,1.1),c(0x917943,0xbca05e),.14);
        group=HEAD;
        for(int s:new int[]{-1,1}){
            V u=v(.50,s*.8660254,0),w=v(0,0,1),n=u.cross(w),center=v(s*11.2,-46,67.1);
            panel(center,u,w,10,8,.35,0x253128);panel(center.plus(n.mul(.4)),u,w,7.5,6.1,.35,0xe4a32b);
            panel(center.plus(n.mul(.8)),u,w,2,5.8,.22,0x171b16);panel(center.plus(n.mul(1.05)).plus(u.mul(-2)),u,w,1.35,1.35,.13,0xfff0ac);
            loft(path(s*12,-48,72,s*12.7,-43,73,s*11.7,-36,72.5),a(2.5,3.8,2.4),a(2.5,3,2.2),c(0x314b37),.06);
            for(int i=0;i<3;i++)loft(path(s*(10.3-i*.6),-34+i*2,64-i*4,s*(13-i*.3),-30+i*3,62-i*4,s*(11-i*.4),-25+i*2,57-i*4),a(3.6,4.1,.7),a(5.8,4.2,.7),RED,.08);
        }
        double[] cy=a(-47,-43,-39,-35,-31,-27),ch=a(8,11,12,10,8,6);
        for(int i=0;i<cy.length;i++)fin(0,cy[i],i<4?75.2:73.5,2.7,5.2,ch[i],2.7,RED[i%3]);
        group=TAIL;
        loft(path(0,23,44,0,34,44,0,44,42,0,54,38,1,65,33,2,75,29,2,83,29,1,90,34,0,96,43,0,101,49),a(21,20,18,16,14,12,10,8,6,2.6),a(18,17,16,14,12,10,8,7,5,2.5),DARK,.11);
        double[][] fins={{32,52,5},{42,49.5,6},{52,45,7},{63,39.8,7},{74,34,7},{83,34,6},{91,39,5}};
        for(int i=0;i<fins.length;i++)fin(0,fins[i][0],fins[i][1],2.4,6,fins[i][2],2.2,RED[i%3]);
        for(int s:new int[]{-1,1}){
            group=s<0?LEFT_LEG:RIGHT_LEG;
            loft(path(s*12,2,40,s*14,-2,32,s*15,-8,24),a(14,13,10),a(16,14,11),LEG,.13);
            loft(path(s*15,-8,24,s*16,-4,18,s*17,3,8),a(10,8,7),a(10,8,7),LEG,.1);
            loft(path(s*17,3,9,s*17,1,5,s*17,-3,3.5),a(7,10,12),a(7,5,5),LEG,.1);
            for(int j=-1;j<=1;j++){
                double x=s*17+j*4.2,y=-5+Math.abs(j)*1.1;
                loft(path(x,-2,3,x,y-4,2.5,x,y-8,1.4),a(4.3,3.6,2.4),a(4.5,3.6,2.3),LEG,.1);
                loft(path(x,y-7,1.8,x,y-10,1.5,x,y-13,.5),a(3.7,2.8,.5),a(3.2,2.3,.5),c(0xcbb878,0xead392,0xb7a05f),.12);
            }
            loft(path(s*17,3,4,s*17,8,2,s*17,11,1),a(4,3,.6),a(3,2,.6),LEG,.15);
            group=s<0?LEFT_WING:RIGHT_WING;
            loft(path(s*16,-10,47,s*21,0,44,s*23,14,39,s*19,28,34),a(8,10,8,4),a(17,16,11,5),c(0x3b563e,0x4b653f,0x597447,0x455b3b),.12);
            for(int i=0;i<6;i++)loft(path(s*(20.8+i*.35),-5+i*4.4,44-i*1.7,s*(24-i*.35),9+i*4.7,36-i*1.45,s*(21-i*.22),20+i*5.3,30-i*.85),a(5.6,5.2,1.1),a(7,5.4,1.6),c(0x4a613e,0x3d5034,0x6c7845,0x52663f),.08);
            for(int i=0;i<4;i++)loft(path(s*22,-4+i*5.1,47-i*2,s*25,1+i*5.1,43-i*2,s*24,7+i*5.1,40-i*2),a(3.7,4.5,1),a(6,5.1,1.5),c(0x71804a,0x50653e,0x909253),.07);
            group=BODY;
            for(int j=0;j<3;j++)for(int k=0;k<2;k++)panel(v(s*(13.9+j*.75+k*.3),-20+j*4+k*1.5,34+k*6+j*.4),v(0,s,0),v(0,0,1),3.7,3.7,.6,c(0x78834b,0x596e46,0x8a8b51)[(j+k)%3]);
        }
    }
    public static final List<Face> FACES=List.copyOf(building);
    private static double clip(double x){return Math.max(0,Math.min(1,x));}
    private static V rot(V p,V pivot,int axis,double degrees){
        V q=p.sub(pivot);double a=Math.toRadians(degrees),c=Math.cos(a),s=Math.sin(a);
        return pivot.plus(switch(axis){case 0->v(q.x,c*q.y-s*q.z,s*q.y+c*q.z);case 1->v(c*q.x+s*q.z,q.y,-s*q.x+c*q.z);default->v(c*q.x-s*q.y,s*q.x+c*q.y,q.z);});
    }
    public static V transform(V original,int group,BasiliskPose p){
        V q=original;
        if(group==HEAD||group==JAW||group==NECK){
            if(group==JAW)q=rot(q,v(0,-47,61),0,-p.jaw());
            q=rot(q,v(0,-24,44),0,p.neck());q=rot(q,v(0,-24,44),2,p.yaw());
            if(group==NECK)q=original.plus(q.sub(original).mul(BasiliskPose.smooth((original.z-40)/25)));
        }
        if(group==TAIL){
            q=rot(q,v(0,23,0),2,p.tail()*clip((q.y-23)/78));
            q=v(q.x,q.y,q.z-p.tailRelax()*BasiliskPose.smooth((q.y-28)/65)*Math.max(q.z-26,0));
        }
        if(group==LEFT_WING||group==RIGHT_WING){
            int s=group==LEFT_WING?-1:1;V pivot=v(s*16,-10,47);
            q=rot(q,pivot,2,-s*p.wing()*.78);q=rot(q,pivot,1,-s*p.wing()*.40);
        }
        if(group==LEFT_LEG||group==RIGHT_LEG){
            int s=group==LEFT_LEG?-1:1;double a=BasiliskPose.smooth((40-q.z)/36);
            q=q.plus(v(0,a*(s<0?p.leftStride():p.rightStride()),a*(s<0?p.leftLift():p.rightLift())));
            double h=clip(q.z/40);q=q.plus(v(s*4*p.collapse()*Math.sin(Math.PI*h),10*p.collapse()*Math.sin(Math.PI*h),24*p.collapse()*(1-h)));
        }
        q=rot(q,v(0,0,33),0,p.pitch());q=rot(q,v(0,0,27),1,p.roll());q=rot(q,v(0,0,0),2,p.spin());
        return q.plus(v(0,p.travel(),p.lift()));
    }
    public static final class Prepared{
        private final BasiliskPose pose;
        private final double ground;
        public Prepared(BasiliskPose pose){this.pose=pose;double floor=0;for(Face f:FACES)for(V v:f.points)floor=Math.min(floor,transform(v,f.group,pose).z);ground=-floor;}
        /** Game model coordinates, X lateral, Y up, Z forward negative. */
        public V point(V v,int group){V q=transform(v,group,pose);return new V(q.x/16,(q.z+ground)/16,q.y/16);}
    }
    private BasiliskGeometry(){}
}
