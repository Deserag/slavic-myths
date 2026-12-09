package org.slavicmyths.world.dimensions.end;

import java.util.List;

/**
 * Versioned, seed-driven block plan for the Star Observatory (#571).
 * Pure geometry: no chunk loads, world reads, registries or mutable placement state.
 * Coordinates are relative to the lower arrival terrace.
 */
public final class StarObservatoryPlan {
    public static final int VERSION = 1, RADIUS = 125, BOTTOM = -65, TOP = 152, FLOOR_Y = 90;
    public enum Material { LAND, ROCK, VEIN, BRICK, PURPLE, BRASS, GLASS, GLOW, WOOD, BOOKS, CHEST, DEVICE, LOCK, GATE, LADDER, TILE, COLUMN, DESK, LANTERN, FENCE, CYAN_GLASS, TRUNK, LEAVES }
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
    public static final Point ARENA = new Point(0,49,0);
    public static final int RESIDENT_DEVICE = 1;
    public static final Point LOCK = new Point(2,-11,3);
    private final long seed;
    public StarObservatoryPlan(long seed){this.seed=seed;}
    public int version(){return VERSION;}
    private record Lobe(int x,int z,double rx,double rz,int height,int depth,boolean summit) {}
    private record Terrain(int surface,int depth) {}
    private static final List<Lobe> LOBES=List.of(
        new Lobe(0,0,66,61,47,63,true),
        new Lobe(-67,31,34,28,10,37,false),
        new Lobe(-37,55,18,26,10,31,false),
        new Lobe(0,88,25,32,10,33,false),
        new Lobe(63,0,32,32,7,39,false),
        new Lobe(28,48,18,25,15,32,false));
    private static final int[][] GARDEN={{-92,30},{-66,51},{-15,88},{15,88},{79,22}};
    private Terrain terrain(int x,int z){
        int surface=-1000,depth=-1;
        for(var l:LOBES){
            double dx=(x-l.x)/l.rx,dz=(z-l.z)/l.rz;
            double a=Math.atan2(dz,dx),q=Math.hypot(dx,dz)/(1+.055*Math.sin(5*a)+.035*Math.cos(9*a));
            if(q>1)continue;
            double shoulder=l.summit?.54:.64;
            double t=Math.max(0,Math.min(1,(q-shoulder)/(1-shoulder)));
            int sy=l.height-(int)Math.round((l.summit?40:5)*Math.pow(t,.68));
            int bottom=3+(int)((l.depth-3)*Math.pow(Math.max(0,1-q),.62))+(int)Math.floorMod(hash(Math.floorDiv(x,3),Math.floorDiv(z,3)),4);
            surface=Math.max(surface,sy);depth=Math.max(depth,Math.min(65,bottom));
        }
        return new Terrain(surface,depth);
    }
    public record Column(int x,int z,double r,double angle,int surface,int depth,int treeBase,int treeHeight,double treeDist) {}
    public Column column(int x,int z){
        var land=terrain(x,z);
        int base=-1000,height=0;double distance=100;
        for(var g:GARDEN){
            double d=Math.hypot(x-g[0],z-g[1]);
            if(d>5.5||d>=distance)continue;
            var anchor=terrain(g[0],g[1]);
            if(anchor.surface==-1000)continue;
            distance=d;base=anchor.surface;height=7+(int)Math.floorMod(hash(g[0],g[1]),3);
        }
        return new Column(x,z,Math.hypot(x,z),Math.atan2(z,x),land.surface,land.depth,base,height,distance);
    }
    public Material material(Column c,int y){
        int x=c.x(),z=c.z(); double r=c.r(),a=c.angle();
        if(y<BOTTOM||y>TOP||r>RADIUS)return null;
        for(var cache:CACHES){var p=cache.position();if(x==p.x&&y==p.y&&z==p.z)return Material.CHEST;}
        for(var p:DEVICES)if(x==p.x&&y==p.y&&z==p.z)return Material.DEVICE;
        if(x==LOCK.x&&y==LOCK.y&&z==LOCK.z)return Material.LOCK;
        // A 14-block-wide traversable entrance to the main rotunda.
        int ramp=48-Math.min(38,Math.max(0,z-33));
        if(z>=30&&z<=104&&Math.abs(x)<=7&&y<=Math.max(ramp+(z<=43?8:5),z<=41?50:Integer.MIN_VALUE)){
            if(y==ramp)return Material.BRICK;
            if(y==ramp+1&&Math.abs(x)==7&&z>=34)return Math.floorMod(z,9)==0?Material.COLUMN:Material.FENCE;
            if(y==ramp+2&&Math.abs(x)==7&&z>=34&&Math.floorMod(z,9)==0)return Material.LANTERN;
            if(y>ramp)return null;
            if(y<ramp&&y>=ramp-4)return Material.ROCK;
            if(Math.abs(x)>=5&&Math.floorMod(z-33,12)<=2&&y>=c.surface()&&y<ramp-4)return Material.COLUMN;
        }
        // A separate stair path joins the small academy to the arrival ramp.
        if(y<=15&&((x>=-49&&x<=-39&&Math.abs(z-31)<=3) || (z>=31&&z<=71&&Math.abs(x+39)<=3) || (x>=-39&&x<=-7&&Math.abs(z-71)<=3))){
            if(y==10)return Material.BRICK;
            if(y==11&&((Math.abs(x+39)==3&&z>=35&&z<=67)||(Math.abs(z-71)==3&&x>=-35&&x<=-10)))return Material.FENCE;
            if(y>10)return null;
            if(y>=6)return Material.ROCK;
        }
        // Academy on the lower western ledge, two furnished storeys.
        if(x>=-83&&x<=-50&&z>=19&&z<=43&&y>=6&&y<=45){
            int h=y-10;
            if(h<0)return Material.ROCK;
            if(h==0||h==12||h==24){
                if(h==12&&z>=20&&z<=22&&x>=-70&&x<=-68)return null;
                if(h<24&&x>-83&&x<-50&&z>19&&z<43&&Math.floorMod(x+82,4)==0&&Math.floorMod(z-20,4)==0)return Material.GLOW;
                return Material.BRICK;
            }
            if(h>=24){int roof=35-(int)Math.floor(Math.abs(z-31)*.8);if(h==roof)return Math.floorMod(x+83,8)==0?Material.BRICK:Material.PURPLE;if((x==-83||x==-50)&&h<roof)return Material.BRICK;return null;}
            boolean wall=x==-83||x==-50||z==19||z==43;
            if(wall){
                if(x==-50&&Math.abs(z-31)<=2&&h<=5)return null;
                if(h%12==1||h%12==10||h%12==11)return Material.BRICK;
                int bay=Math.floorMod((x==-83||x==-50?z:x),8)-4;
                if(h%12>=3&&h%12<=8-Math.abs(bay)&&Math.abs(bay)<=2)return Material.GLASS;
                if(Math.abs(bay)>=3)return Material.COLUMN;
                return Material.PURPLE;
            }
            if(x==-80&&h%12>=1&&h%12<=4)return Material.BOOKS;
            if(h%12==1&&x>=-74&&x<=-60&&(z==26||z==34)&&Math.floorMod(x,5)<=2)return Material.DESK;
            if(h%12==1&&(x==-81||x==-52)&&(z==21||z==41))return Material.LANTERN;
            if(z>=20&&z<=22&&x>=-78&&x<=-67&&h>=1&&h<=x+79)return Material.WOOD;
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
            if(y==24){int px=x-63;if(side<20&&Math.floorMod(px,8)==0&&Math.floorMod(z,8)==0)return Material.GLOW;return side<=19&&(Math.abs(px)<=1||Math.abs(z)<=1||Math.abs(Math.abs(px)-Math.abs(z))<=1||Math.abs(side-16)<=1)?Material.TILE:Material.BRICK;}
            if(y>=21&&y<24)return Material.BRICK;
            if(y<21&&side>=19)return Material.COLUMN;
            if(side>=21&&y==25)return Math.floorMod(x+z,9)==0?Material.COLUMN:Material.FENCE;
            if(side>=21&&y==26&&Math.floorMod(x+z,9)==0)return Material.LANTERN;
            return null;
        }
        if(y>=-2&&y<17&&side>=15&&side<=23){
            double sector=Math.atan2(z,x-63);if(Math.abs(Math.sin(sector*5))<.13)return Material.COLUMN;
        }
        // Hidden service shaft behind the library, descending to the underground corridor.
        if(y>=-11&&y<=48&&x>=-23&&x<=-19&&z>=-11&&z<=-8){
            if(x==-23||z==-11||z==-8)return Material.BRICK;
            if(x==-22&&z==-10)return Material.LADDER;
            if(y==48&&x==-19)return Material.BRICK;
            return null;
        }
        if(y>=-12&&y<=-7&&((x>=-22&&x<=3&&z>=-10&&z<=-8)||(x>=-2&&x<=3&&z>=-10&&z<=4))){
            if(y==-12||y==-7)return Material.BRICK;
            if((x==3||z==-10)&&y==-10&&Math.floorMod(x+z,6)==0)return Material.GLOW;
            return null;
        }
        // Telescope: actual hollow block tube with bronze bands and glazed aperture.
        // Axis points east/up from the mount; no special telescope item.
        double vx=x-3,vy=y-105,vz=z;
        double t=vx*.8660254037844386+vy*.5;
        double cross=-vx*.5+vy*.8660254037844386;
        double tube=Math.hypot(cross,vz);
        if(t>=0&&t<=67&&tube<=8.5){
            // Close the rear aperture with a solid decorative cap; the exterior lens remains glazed.
            if(t<=3)return tube<=2.5?Material.GLOW:tube>=6?Material.BRASS:Material.PURPLE;
            if(t>=65&&tube<=7)return Material.CYAN_GLASS;
            if(tube>=6.8)return Math.floorMod((int)t,12)<2||t>=64?Material.BRASS:Material.PURPLE;
            return null;
        }
        // Layered exterior galleries and cream ribs, beneath the dome and around the sphere hall.
        if(r>35&&r<=40&&y>=44&&y<=108){
            if(y==48||y==68||y==88||y==106)return Math.floorMod(x,4)==0&&Math.floorMod(z,4)==0?Material.GLOW:Material.BRICK;
            if((y==49||y==69||y==89||y==107)&&r>=39)return Math.abs(Math.sin(a*6))<.09?Material.COLUMN:Material.FENCE;
            if((y==50||y==70||y==90||y==108)&&r>=39&&Math.abs(Math.sin(a*6))<.09)return Material.LANTERN;
            if(Math.abs(Math.sin(a*6))<.10&&r<=38&&y>=45&&y<=105)return Material.COLUMN;
            if(y>=44&&y<=47&&r<=38)return Material.BRICK;
            if(r<=38&&(y==47||y==67||y==87||y==105))return Material.TILE;
        }
        // Three stacked open rotunda floors, buttresses, tall windows and doorways.
        if(r<=35&&y>=48&&y<=111){
            if(y==48||y==68||y==88||y==106){
                // Opening for continuous inner stair.
                if(r>=21&&r<=24&&y!=48){
                    double angle=a<0?a+2*Math.PI:a;
                    for(int turn=0;turn<3;turn++){
                        int h=49+(int)Math.floor((angle+turn*2*Math.PI)*20/(2*Math.PI));
                        if(h>=y-3&&h<y)return null;
                    }
                }
                if(r<30&&Math.floorMod(x,4)==0&&Math.floorMod(z,4)==0)return Material.GLOW;
                return (r<30&&(Math.abs(r-22)<.7||Math.abs(Math.sin(a*6))<.035))?Material.TILE:Material.BRICK;
            }
            if(y>=49&&y<=106&&r>=31){
                if(z>0&&Math.abs(x)<=7&&y<=56)return null;
                if(x>0&&Math.abs(z)<=4&&y<=56)return null;
                if(y>=69&&y<=85){int arch=Math.min(13,86-y);if((x>0&&Math.abs(z)<=arch)||(z>0&&Math.abs(x)<=arch))return null;}
                int h=Math.floorMod(y-49,20);
                double bay=Math.abs(Math.sin(a*6));
                if(h==18||h==19)return Material.BRICK;
                if(bay<.13)return h%4==2?Material.GLOW:Material.COLUMN;
                double distance=Math.abs(Math.cos(a*6));
                double width=h<=12?.48:Math.max(.06,.48-(h-12)*.095);
                if(h>=3&&h<=17&&distance<width+.13){
                    if(distance>=width||h==3||h==17)return Material.BRICK;
                    return distance<.10&&h%5==0?Material.GLOW:Material.GLASS;
                }
                if(h==2||bay<.22)return Material.BRICK;
                return Material.PURPLE;
            }
            if(y>=49&&y<=106&&r>=21&&r<=24){
                double stairAngle=a<0?a+2*Math.PI:a;
                for(int turn=0;turn<3;turn++){
                    int h=49+(int)Math.floor((stairAngle+turn*2*Math.PI)*20/(2*Math.PI));
                    if(y==h||y==h-1)return Material.BRICK;
                }
            }
            if(y>=69&&y<=83&&r<=12){
                double dy=y-76;
                double sphere=Math.sqrt(r*r+dy*dy);
                if(Math.abs(sphere-8)<.8&&(Math.abs(z)<=1||Math.abs(x+dy)<=1.4||Math.abs(dy)<=1))return Material.BRASS;
                if(sphere<=2.4)return Material.GLOW;
                if(y==69&&r<=4)return Material.BRICK;
                if(y>=70&&y<=74&&r<=1.5)return Material.BRASS;
            }
            if(y>=49&&y<=56&&x<-18&&Math.abs(z)>=5&&Math.abs(z)<=23&&Math.floorMod(z,4)==0)return Material.BOOKS;
            int floor=y<68?48:y<88?68:88;
            int h=y-floor;
            if((floor==48||floor==88)&&r>19&&r<30&&h>=1&&h<=10){
                // Furnishings rest directly on the floor; no suspended partition walls.
                if(h==1&&Math.abs(x)>19&&Math.abs(z)>6&&Math.floorMod(z,7)==2)return Material.DESK;
                if(h==1&&r>27&&Math.abs(Math.sin(a*6))<.13)return Material.LANTERN;
            }
            if(floor==68&&h==1&&r>=24&&r<=28&&Math.abs(Math.sin(a*6))<.15)return Material.LANTERN;
            if(y>=89&&y<=104&&Math.hypot(x-3,z)<=3)return Material.BRICK;
            if(y==104&&Math.hypot(x-3,z)<=6)return Material.BRASS;
            if(y<107)return null;
        }
        // Split dome, opening aligned to telescope rather than a solid roof.
        if(y>=106&&y<=141&&r<=35){
            double dy=y-106, d=Math.hypot(r,dy);
            if(d>=32.7&&d<=35.3){
                if(x>0&&Math.abs(z)<10)return null;
                double rib=Math.abs(Math.sin(a*6));
                if(rib<.11||Math.abs(z)==10&&x>0)return Material.BRICK;
                if(rib<.17)return Material.BRASS;
                if(Math.floorMod(y,5)==0&&rib>.93)return Material.GLOW;
                return Material.PURPLE;
            }
        }
        // Crown armillary ring and central star above the dome.
        if(y>=141&&y<=150){
            double dy=y-145;
            if(Math.abs(Math.hypot(r,dy*2)-9)<.8&&Math.abs(dy)<=2)return Material.BRASS;
            if(r<=2&&Math.abs(dy)<=3)return Material.GLOW;
            if(y==145&&r<=9&&(Math.abs(x)<=1||Math.abs(z)<=1))return Material.BRASS;
            if(r<=1&&y>=141&&y<=145)return Material.BRASS;
        }
        // Secret chamber inside the rock, with a single reserved gate.
        if(x>=-8&&x<=8&&z>=5&&z<=16&&y>=-12&&y<=-4){
            if(y==-12||y==-4||Math.abs(x)==8||z==16)return Material.BRICK;
            if(y==-11&&Math.abs(x)==6&&(z==8||z==14))return Material.LANTERN;
            if(z==5)return Math.abs(x)<=1&&y>=-11&&y<=-8?Material.GATE:Material.BRICK;
            return null;
        }
        // Contiguous foundations on the steep summit. The vault and shaft are resolved above.
        if(r<=38&&y>c.surface()&&y>=0&&y<=47)return y>=45?Material.BRICK:Material.ROCK;
        // Seeded small gardens on the lower ledges, using existing End vegetation.
        if(c.treeBase()!=-1000){
            int h=y-c.treeBase();
            if(c.treeDist()<1.2&&h>=1&&h<=c.treeHeight())return Material.TRUNK;
            if(h>=c.treeHeight()-3&&h<=c.treeHeight()+2){
                double cap=Math.sqrt(c.treeDist()*c.treeDist()+Math.pow((h-c.treeHeight()+.4)*1.5,2));
                if(cap<=5.4&&Math.floorMod(hash(x,z)^y,13)!=0)return Material.LEAVES;
            }
        }
        // Separate irregular shelves and a dark, tapered summit cliff rather than a flat disk.
        if(c.surface()!=-1000&&y<=c.surface()&&y>=-c.depth()){
            if(y>=c.surface()-2&&(c.surface()<=15||c.surface()>=45))return Material.LAND;
            if(Math.floorMod(hash(Math.floorDiv(x,3),Math.floorDiv(z,3)),37)==0&&y<c.surface()-3)return Material.VEIN;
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
