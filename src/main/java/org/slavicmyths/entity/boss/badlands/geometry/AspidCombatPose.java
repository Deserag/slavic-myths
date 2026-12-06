package org.slavicmyths.entity.boss.badlands.geometry;
import org.slavicmyths.entity.boss.badlands.rules.AspidRules;

import static org.slavicmyths.entity.boss.badlands.rules.AspidRules.Attack;

/** V2 fixed-link centreline in block units: x lateral, y up, z aft.
 * Shared server sockets; renderer must consume these transforms rather than a second curve. */
public final class AspidCombatPose {
    public static final int LINKS=64;
    public static final double SCALE=1.30, LINK=13.8*SCALE/LINKS;
    public record Point(double x,double y,double z) {
        public Point add(Point p){return new Point(x+p.x,y+p.y,z+p.z);}
        public Point sub(Point p){return new Point(x-p.x,y-p.y,z-p.z);}
        public Point mul(double v){return new Point(x*v,y*v,z*v);}
        public double length(){return Math.sqrt(x*x+y*y+z*z);}
        public Point unit(){return mul(1/Math.max(1e-9,length()));}
        public Point cross(Point p){return new Point(y*p.z-z*p.y,z*p.x-x*p.z,x*p.y-y*p.x);}
    }
    private static double smooth(double t){return AspidRules.smooth(t);}
    private static double envelope(int age,int duration){return smooth(age/16.0)*smooth((duration-age)/16.0);}
    public static double radius(double u){
        double[] x={0,.08,.23,.38,.55,.72,.90,1},r={.80,1,1.27,1.20,.95,.70,.40,.25};
        u=Math.clamp(u,0,1);
        for(int i=1;i<x.length;i++)if(u<=x[i])return SCALE*(r[i-1]+(r[i]-r[i-1])*(u-x[i-1])/(x[i]-x[i-1]));
        return r[7]*SCALE;
    }
    private static double groundY(double u){return radius(u)*.86+SCALE*(.09+2.25*Math.exp(-Math.pow(u/.15,2)));}
    public static Point[] line(boolean air,Attack action,int age,int coilSign){
        Point[] p=new Point[LINKS+1];boolean dive=air&&(action==Attack.DIVE||action==Attack.ULTIMATE&&age>=140&&age<180);
        double diveBlend=dive?smooth((age-(action==Attack.DIVE?25:140))/15.0):0;
        p[0]=new Point(0,air?1.8:groundY(0),0);
        double e=envelope(age,action.duration);
        for(int i=0;i<LINKS;i++){
            double u=(i+.5)/LINKS;
            double yaw=(air?.50:1.12)*Math.sin(2*Math.PI*u-(air?0:.45))*Math.sqrt(Math.sin(Math.PI*u));
            double pitch=air?-.16+.38*Math.sin(2*Math.PI*u-.20):0;
            if(dive){yaw=yaw*(1-diveBlend)+.26*Math.sin(2*Math.PI*u)*diveBlend;pitch=pitch*(1-diveBlend)+(.73+.15*Math.sin(2*Math.PI*u))*diveBlend;}
            if(action==Attack.COILS&&!air){double a=smooth(age/40.0)*smooth((120-age)/20.0);yaw=yaw*(1-a)+coilSign*u*4.05*a;}
            if(action==Attack.BODY_WAVE)yaw+=e*.85*Math.sin(2*Math.PI*(u-age/60.0))*Math.sin(Math.PI*u);
            if(action==Attack.TAIL||action==Attack.SKY_WHIP||action==Attack.SLAM){
                double k=smooth((u-.35)/.65),s=Math.sin(2*Math.PI*(age-9)/action.duration);
                yaw+=e*k*s*1.6*coilSign;
                if(air)pitch+=e*k*.45*Math.cos(Math.PI*age/action.duration);
            }
            double dy=air?LINK*Math.sin(pitch):groundY((i+1.0)/LINKS)-groundY(i/(double)LINKS);
            if(action==Attack.SLAM&&!air)dy+=e*.9*(smooth(((i+1.0)/LINKS-.6)/.4)-smooth((i/(double)LINKS-.6)/.4))*Math.sin(Math.PI*Math.min(1,age/35.0));
            dy=Math.clamp(dy,-LINK,LINK);double h=Math.sqrt(Math.max(0,LINK*LINK-dy*dy));
            p[i+1]=p[i].add(new Point(Math.sin(yaw)*h,dy,Math.cos(yaw)*h));
        }
        return p;
    }
    public static Point at(Point[] p,double u){double f=Math.clamp(u,0,1)*LINKS;int i=Math.min(LINKS-1,(int)f);return p[i].add(p[i+1].sub(p[i]).mul(f-i));}
    public static Point tangent(Point[] p,int i){return p[Math.min(LINKS,i+1)].sub(p[Math.max(0,i-1)]).unit();}
    public static Point tail(Point[] p){return p[LINKS].add(tangent(p,LINKS).mul(.98*SCALE));}
    public static Point mouth(Point[] p,int age,Attack action){return p[0].sub(tangent(p,0).mul(2.1*SCALE+(action==Attack.BITE?.55*envelope(age,32):0)));}
    /** V2 wing root at link 14; the same folded/open/swept local rotations as Python. */
    public static Point wing(Point[] p,int sign,double x,double aft,double up,boolean air,Attack action,int age){
        int i=14;Point t=tangent(p,i),a=t.cross(new Point(0,1,0)).unit(),b=a.cross(t).unit();
        double fold=air?0:52,sweep=air?0:26;
        if(action==Attack.TAKEOFF){double k=smooth(age/20.0);fold=52*(1-k);sweep=26*(1-k);}
        if(action==Attack.DIVE){double k=smooth((age-20)/15.0);fold=12*k;sweep=28*k;}
        if(action==Attack.LAND){fold=12;sweep=28;}
        double cp=Math.cos(Math.toRadians(fold)),sp=Math.sin(Math.toRadians(fold)),cy=Math.cos(Math.toRadians(sweep)),sy=Math.sin(Math.toRadians(sweep));
        double xx=x*cp-up*sp,zz=x*sp+up*cp,yy=aft;
        return p[i].add(a.mul(sign*(radius(i/(double)LINKS)*.65+SCALE*(xx*cy-yy*sy))))
            .add(t.mul(SCALE*(xx*sy+yy*cy))).add(b.mul(SCALE*(.25+zz)));
    }
    private AspidCombatPose(){}
}
