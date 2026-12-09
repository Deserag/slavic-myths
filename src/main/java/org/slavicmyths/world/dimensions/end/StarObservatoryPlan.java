package org.slavicmyths.world.dimensions.end;

import java.util.List;

/**
 * Versioned, seed-driven block plan for the Star Observatory (#571).
 * Pure geometry: no chunk loads, world reads, registries or mutable placement state.
 * Coordinates are relative to the lower arrival terrace.
 */
public final class StarObservatoryPlan {
    public static final int VERSION = 1, RADIUS = 125, BOTTOM = -65, TOP = 152, FLOOR_Y = 90;
    public enum Material { LAND, ROCK, VEIN, BRICK, PURPLE, BRASS, GLASS, GLOW, WOOD, BOOKS, CHEST, DEVICE, GATE, LADDER }
    public enum Loot { ACADEMY, LIBRARY, RESEARCH, TECHNICAL, SPHERE, QUARTERS, SECRET }
    public record Point(int x,int y,int z) {}
    public record Cache(Point position,Loot loot) {}
    public static final List<Cache> CACHES = List.of(
        new Cache(new Point(-76,11,25),Loot.ACADEMY),
        new Cache(new Point(-66,11,37),Loot.ACADEMY),
        new Cache(new Point(-58,23,28),Loot.ACADEMY),
        new Cache(new Point(-23,49,-13),Loot.LIBRARY),
        new Cache(new Point(-23,49,13),Loot.LIBRARY),
        new Cache(new Point(18,49,-18),Loot.RESEARCH),
        new Cache(new Point(18,49,18),Loot.RESEARCH),
        new Cache(new Point(0,49,-25),Loot.RESEARCH),
        new Cache(new Point(-15,89,-10),Loot.TECHNICAL),
        new Cache(new Point(-15,89,10),Loot.TECHNICAL),
        new Cache(new Point(20,69,0),Loot.SPHERE),
        new Cache(new Point(0,89,-22),Loot.QUARTERS),
        new Cache(new Point(0,-11,11),Loot.SECRET));
    public static final List<Point> DEVICES = List.of(new Point(-65,11,30),new Point(0,49,20),new Point(63,25,0));
    private final long seed;
    public StarObservatoryPlan(long seed){this.seed=seed;}
    public int version(){return VERSION;}
    public record Column(int x,int z,double r,double angle,int surface,int depth) {}
    public Column column(int x,int z){
        double r=Math.hypot(x,z), a=Math.atan2(z,x);
        double edge=116+4*Math.sin(5*a)+3*Math.cos(9*a);
        int surface=(int)Math.round(47*Math.pow(Math.max(0,1-r/edge),1.25));
        int depth=(int)(58*Math.pow(Math.max(0,1-r/edge),.68))+4+(int)Math.floorMod(hash(x/5,z/5),4);
        return new Column(x,z,r,a,r<=edge?surface:-1000,depth);
    }
    public Material material(Column c,int y){
        int x=c.x(),z=c.z(); double r=c.r(),a=c.angle();
        if(y<BOTTOM||y>TOP||r>RADIUS)return null;
        for(var cache:CACHES){var p=cache.position();if(x==p.x&&y==p.y&&z==p.z)return Material.CHEST;}
        for(var p:DEVICES)if(x==p.x&&y==p.y&&z==p.z)return Material.DEVICE;
        // A 14-block-wide traversable entrance to the main rotunda.
        int ramp=48-Math.min(38,Math.max(0,z-33));
        if(z>=33&&z<=104&&Math.abs(x)<=7){
            if(y==ramp)return Material.BRICK;
            if(y==ramp+1&&Math.abs(x)==7)return Material.BRASS;
            if(y>ramp)return null;
            if(y<ramp&&y>=ramp-4)return Material.ROCK;
        }
        // A separate stair path joins the small academy to the arrival ramp.
        if(x>=-50&&x<=-39&&Math.abs(z-31)<=3 || z>=31&&z<=71&&Math.abs(x+39)<=3 || x>=-39&&x<=-7&&Math.abs(z-71)<=3){
            if(y==10)return Material.BRICK;
            if(y>10)return null;
            if(y>=6)return Material.ROCK;
        }
        // Academy on the lower western ledge, two furnished storeys.
        if(x>=-83&&x<=-50&&z>=19&&z<=43&&y>=6&&y<=37){
            int h=y-10;
            if(h<0)return Material.ROCK;
            if(h==0||h==12||h==24){
                if(h==12&&z>=20&&z<=22&&x>=-70&&x<=-68)return null;
                return Material.BRICK;
            }
            if(h>=24){int roof=27-Math.abs(z-31)/4;return h==roof?Material.PURPLE:null;}
            boolean wall=x==-83||x==-50||z==19||z==43;
            if(wall){
                if(x==-50&&Math.abs(z-31)<=2&&h<=5)return null;
                if(h%12>=3&&h%12<=8&&((x+z)&3)<2)return Material.GLASS;
                return Material.BRICK;
            }
            if(x==-80&&h%12>=1&&h%12<=4)return Material.BOOKS;
            if(z>=20&&z<=22&&x>=-78&&x<=-67&&h==x+79)return Material.WOOD;
            return null;
        }
        // Eastern access rises gradually to the central floor.
        if(x>=34&&x<=58&&Math.abs(z)<=4){
            int h=82-x;
            if(y==h)return Material.BRICK;
            if(y<h&&y>=h-4)return Material.ROCK;
            if(y>h&&y<=h+5)return null;
        }
        // Projecting observation terrace, with unobstructed center and rim.
        double side=Math.hypot(x-63,z);
        if(side<=23&&y>=17&&y<=29){
            if(y<=24)return y==24?Material.BRICK:Material.ROCK;
            if(side>=21&&y==25)return Material.BRASS;
            if(side>=21&&y==26&&Math.floorMod(x+z,9)==0)return Material.GLOW;
            return null;
        }
        // Hidden service shaft behind the library, descending to the underground corridor.
        if(y>=-11&&y<=48&&x>=-23&&x<=-19&&z>=-11&&z<=-8){
            if(x==-23||z==-11||z==-8)return Material.BRICK;
            if(x==-22&&z==-10)return Material.LADDER;
            if(y==48&&x==-19)return Material.BRICK;
            return null;
        }
        if(y>=-12&&y<=-7&&((x>=-21&&x<=1&&z>=-10&&z<=-8)||(Math.abs(x)<=1&&z>=-10&&z<=4))){
            return y==-12||y==-7?Material.BRICK:null;
        }
        // Telescope: actual hollow block tube with bronze bands and glazed aperture.
        // Axis points east/up from the mount; no special telescope item.
        double vx=x-3,vy=y-105,vz=z;
        double t=vx*.8660254037844386+vy*.5;
        double cross=-vx*.5+vy*.8660254037844386;
        double tube=Math.hypot(cross,vz);
        if(t>=0&&t<=67&&tube<=8.5){
            if(t>=65&&tube<=7)return Material.GLASS;
            if(tube>=6.8)return Math.floorMod((int)t,12)<2||t>=64?Material.BRASS:Material.PURPLE;
            return null;
        }
        // Three stacked open rotunda floors, buttresses, tall windows and doorways.
        if(r<=35&&y>=48&&y<=111){
            if(y==48||y==68||y==88||y==106){
                // Opening for continuous inner stair.
                if(r>=10&&r<=18&&y!=48){
                    double angle=a<0?a+2*Math.PI:a;
                    for(int turn=0;turn<3;turn++){
                        int h=49+(int)Math.floor((angle+turn*2*Math.PI)*20/(2*Math.PI));
                        if(h>=y-3&&h<y)return null;
                    }
                }
                return Material.BRICK;
            }
            if(y>=49&&y<=106&&r>=31){
                if(z>0&&Math.abs(x)<=5&&y<=56)return null;
                if(x>0&&Math.abs(z)<=4&&y<=56)return null;
                if(x>0&&Math.abs(z)<=8&&y>=69&&y<=83)return null;
                int h=Math.floorMod(y-49,20);
                if(Math.abs(Math.sin(a*6))<.17||h==18||h==19)return Material.BRICK;
                if(h>=4&&h<=15)return Material.GLASS;
                return Material.PURPLE;
            }
            if(y>=49&&y<=106&&r>=10&&r<=18){
                double stairAngle=a<0?a+2*Math.PI:a;
                for(int turn=0;turn<3;turn++){
                    int h=49+(int)Math.floor((stairAngle+turn*2*Math.PI)*20/(2*Math.PI));
                    if(y==h)return Material.BRICK;
                }
            }
            if(y>=69&&y<=83&&r<=12){
                double dy=y-76;
                double sphere=Math.sqrt(r*r+dy*dy);
                if(Math.abs(sphere-8)<.8&&(Math.abs(z)<=1||Math.abs(x+dy)<=1.4||Math.abs(dy)<=1))return Material.BRASS;
                if(sphere<=2.4)return Material.GLOW;
                if(y==69&&r<=4)return Material.BRICK;
            }
            if(y>=49&&y<=56&&x<-18&&Math.abs(z)>=5&&Math.abs(z)<=23&&Math.floorMod(z,4)==0)return Material.BOOKS;
            if(y>=89&&y<=104&&Math.hypot(x-3,z)<=3)return Material.BRICK;
            if(y==104&&Math.hypot(x-3,z)<=6)return Material.BRASS;
            if(y<107)return null;
        }
        // Split dome, opening aligned to telescope rather than a solid roof.
        if(y>=106&&y<=141&&r<=35){
            double dy=y-106, d=Math.hypot(r,dy);
            if(d>=32.7&&d<=35.3){
                if(x>0&&Math.abs(z)<10)return null;
                return Math.abs(Math.sin(a*6))<.13?Material.BRICK:Material.PURPLE;
            }
        }
        // Crown armillary ring and central star above the dome.
        if(y>=141&&y<=150){
            double dy=y-145;
            if(Math.abs(Math.hypot(r,dy*2)-9)<.8&&Math.abs(dy)<=2)return Material.BRASS;
            if(r<=2&&Math.abs(dy)<=3)return Material.GLOW;
        }
        // Secret chamber inside the rock, with a single reserved gate.
        if(x>=-8&&x<=8&&z>=5&&z<=16&&y>=-12&&y<=-4){
            if(y==-12||y==-4||Math.abs(x)==8||z==16)return Material.BRICK;
            if(z==5)return Math.abs(x)<=1&&y>=-11&&y<=-8?Material.GATE:Material.BRICK;
            return null;
        }
        // Island mass, broken terraces and coherent vertical luminous seams.
        if(c.surface()!=-1000&&y<=c.surface()&&y>=-c.depth()){
            if(y>=c.surface()-2)return Material.LAND;
            if(Math.floorMod(hash(x/3,z/3),47)==0&&y<c.surface()-5)return Material.VEIN;
            return Material.ROCK;
        }
        return null;
    }
    private long hash(int x,int z){
        long h=seed^(x*341873128712L)^(z*132897987541L);
        h=(h^(h>>>30))*0xbf58476d1ce4e5b9L;
        h=(h^(h>>>27))*0x94d049bb133111ebL;
        return h^(h>>>31);
    }
}
