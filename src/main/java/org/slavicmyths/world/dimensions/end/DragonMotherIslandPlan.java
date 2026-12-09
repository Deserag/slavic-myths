package org.slavicmyths.world.dimensions.end;

import java.util.List;
import java.util.ArrayList;

/** Versioned, immutable terrain and dwelling blueprint. Local Y=0 is the main cavern floor. */
public final class DragonMotherIslandPlan {
    public static final int VERSION=1,RADIUS=125,FLOOR_Y=145,BOTTOM=-58,TOP=96;
    public static final int ARENA_X=44,ARENA_Z=0,ARENA_Y=57,ARENA_RADIUS=36;
    public enum Material { LAND, OBSIDIAN, BASALT, DARK_ROCK, BRICK, COLUMN, BONE, ROOT, WOOD, DARK_BRICK, ASCENDING_STEP }
    public record Satellite(int x,int z,int y,int radius,int depth) {}
    public static final List<Satellite> SATELLITES=List.of(
        new Satellite(-108,-32,7,13,16),new Satellite(107,33,39,13,17),
        new Satellite(-49,104,-4,15,20),new Satellite(31,-107,17,14,18),
        new Satellite(87,-82,35,10,14),new Satellite(-88,78,25,11,15));
    public record CrystalSite(int x,int y,int z,int stage,boolean down) {}
    public record Column(int x,int z,double r,double angle,int bottom,int top,
                         double hallR,int hallCeiling,double arenaR,int mainPath,int galleryPath,int lowerPath,
                         int satFloor,int satBottom,int satRadius,boolean nearRoom,boolean nearLower,
                         int texture,int coarse) {}
    private final long seed;
    public DragonMotherIslandPlan(long seed){this(seed,VERSION);}
    public DragonMotherIslandPlan(long seed,int version){
        if(version!=VERSION)throw new IllegalArgumentException("Unknown dragon mother island plan "+version);
        this.seed=seed;
    }
    public int version(){return VERSION;}
    private long hash(int x,int z){
        long h=seed^(x*341873128712L)^(z*132897987541L);
        h=(h^(h>>>30))*0xbf58476d1ce4e5b9L;
        h=(h^(h>>>27))*0x94d049bb133111ebL;
        return h^(h>>>31);
    }
    private static double ellipse(int x,int z,int rx,int rz){return Math.hypot(x/(double)rx,z/(double)rz);}
    private static double clamp(double x){return Math.max(0,Math.min(1,x));}
    public Column column(int x,int z){
        double r=ellipse(x,z,82,69),a=Math.atan2(z,x);
        double rim=1+.055*Math.sin(5*a)+.035*Math.cos(9*a);
        double mass=r/rim;
        int texture=Math.floorMod(hash(Math.floorDiv(x,4),Math.floorDiv(z,4)),17);
        int coarse=Math.floorMod(hash(Math.floorDiv(x,13),Math.floorDiv(z,13)),11);
        int bottom=1,top=0;
        if(mass<=1){
            bottom=-5-(int)(51*Math.pow(clamp(1-mass),.62))-texture%3;
            top=4+(int)(51*Math.pow(clamp(1-mass),.53))+texture%4;
            double peak=ellipse(x+34,z-9,43,43);
            if(peak<1)top=Math.max(top,40+(int)(53*Math.pow(1-peak,.72))+coarse%4);
        }
        double ar=Math.hypot(x-ARENA_X,z-ARENA_Z);
        if(ar<=ARENA_RADIUS+3){
            int d=5+(int)(30*Math.pow(clamp(1-ar/(ARENA_RADIUS+3)),.7));
            bottom=top<bottom?ARENA_Y-d:Math.min(bottom,ARENA_Y-d);
            top=Math.max(top,ARENA_Y);
        }
        double hall=ellipse(x,z,51,39);
        // Keep a continuous natural roof over the central hall (not a roof made of one-block shelves).
        if(hall<=1)top=Math.max(top,42-(int)(7*Math.pow(hall,5))+3+texture%3);
        if(hall<.91)top=Math.max(top,46+texture%3);
        int path=-100,gal=-100,low=-100;
        // Main route: broad sloped passage from the west mouth to the open nest plateau.
        if(x>=-78&&x<=52&&Math.abs(z+24)<=4)path=Math.max(0,Math.min(57,(x+62)/2));
        // Secondary walkway: from the ground floor up to the ring of wall-mounted galleries.
        if(x>=-43&&x<=-7&&Math.abs(z-27)<=3)gal=(x+43)/2;
        // A connected lower den, approached through a second inclined tunnel.
        if(x>=-70&&x<=-16&&Math.abs(z+11)<=3)low=Math.max(-18,Math.min(0,(x+52)/2-18));
        boolean room=ellipse(Math.abs(x)-55,Math.abs(z)-17,21,15)<1
            ||Math.abs(z-17)<=5&&Math.abs(x)>=35&&Math.abs(x)<=80
            ||Math.abs(z+17)<=5&&Math.abs(x)>=35&&Math.abs(x)<=80;
        boolean lower=ellipse(x+47,z+11,21,17)<1||Math.abs(z+11)<=6&&x>=-81&&x<=-35;
        int sy=-100,sb=1,sr=0;
        for(var s:SATELLITES){
            double d=Math.hypot(x-s.x,z-s.z);
            double edge=s.radius+1.4*Math.sin(4*Math.atan2(z-s.z,x-s.x));
            if(d<=edge){sy=s.y+(int)(2*clamp(1-d/edge));sb=s.y-2-(int)(s.depth*Math.pow(clamp(1-d/edge),.74));sr=(int)d;break;}
        }
        return new Column(x,z,r,a,bottom,top,hall,42-(int)(7*Math.pow(hall,5)),ar,path,gal,low,sy,sb,sr,room,lower,texture,coarse);
    }
    private static Material route(int y,int level,boolean natural,int brace,boolean nextHigher){
        if(y==level)return nextHigher?Material.ASCENDING_STEP:natural?Material.LAND:Material.BRICK;
        if(y==level-1)return natural?Material.DARK_ROCK:Material.BRICK;
        if(!natural&&brace<=1&&y>=level-7&&y<level-1)return Material.COLUMN;
        return null;
    }
    public Material material(Column c,int y){
        if(y<BOTTOM||y>TOP||Math.abs(c.x)>RADIUS||Math.abs(c.z)>RADIUS)return null;
        int x=c.x,z=c.z;
        if(c.satFloor>-100){
            if(y>=c.satBottom&&y<=c.satFloor)return y>=c.satFloor-2?Material.LAND:
                (c.texture<3?Material.OBSIDIAN:Material.DARK_ROCK);
            return null;
        }
        // The ascent emerges through a deliberate opening in the plateau, not into a solid ceiling.
        if(c.mainPath>-100&&c.mainPath<ARENA_Y&&y>c.mainPath&&y<=c.mainPath+8)return null;
        // Open plateau: the nest is on top of the rock, not in a tower.
        if(c.arenaR<=ARENA_RADIUS){
            int nx=x-ARENA_X,nz=z-ARENA_Z;
            double nr=c.arenaR;
            if(y==ARENA_Y)return nr>=ARENA_RADIUS-3?Material.LAND:Material.BRICK;
            if(y>ARENA_Y){
                int h=y-ARENA_Y;
                if(nr>=ARENA_RADIUS-2&&Math.abs(Math.sin(Math.atan2(nz,nx)*7))<.24&&h<=2)return Material.DARK_ROCK;
                // Woven roots and ribs form a broad low nest with four access gaps.
                if(nr>=12&&nr<=19&&h<=2+(int)(2*(1-Math.abs(nr-15.5)/4))&&Math.abs(Math.sin(Math.atan2(nz,nx)*4))>.15)
                    return (c.texture%3==0)?Material.WOOD:Material.ROOT;
                if(nr<12&&h==1&&c.texture%5!=0)return Material.ROOT;
                // Sweeping ribs are built from real bone blocks, not decorative entities.
                double ribRadius=19-h*.49;
                if(h>=3&&h<=15&&Math.abs(nr-ribRadius)<1.2&&Math.abs(Math.sin(Math.atan2(nz,nx)*8+.28))<.13)return Material.BONE;
                return null;
            }
        }
        // Main, lower and gallery passages override the terrain shell and have explicit headroom.
        if(c.mainPath>-100){
            if(y>c.mainPath&&y<=c.mainPath+8)return null;
            Material m=route(y,c.mainPath,false,Math.floorMod(x,14),x>=-62&&x<52&&Math.floorMod(x+62,2)==1);if(m!=null)return m;
        }
        if(c.galleryPath>-100){
            if(y>c.galleryPath&&y<=c.galleryPath+5)return null;
            Material m=route(y,c.galleryPath,false,Math.floorMod(x,11),x<-7&&Math.floorMod(x+43,2)==1);if(m!=null)return m;
        }
        if(c.lowerPath>-100){
            if(y>c.lowerPath&&y<=c.lowerPath+6)return null;
            Material m=route(y,c.lowerPath,true,0,x>=-52&&x<-16&&Math.floorMod(x+52,2)==1);if(m!=null)return m;
        }
        // Four large ground-level mouths and tunnels through to the central floor.
        boolean entrance=(Math.abs(z)<=7&&Math.abs(x)<=83)||(Math.abs(x)<=7&&Math.abs(z)<=69);
        if(entrance&&y>=-2&&y<=12){
            if(y>=1)return null;
            return y==0?Material.BRICK:Material.DARK_ROCK;
        }
        // Lower family den: an actual floor, vaulted cavity and exterior exit.
        if(c.nearLower&&y>=-19&&y<=-4){
            if(y==-19)return Material.DARK_ROCK;
            if(y==-18)return Material.LAND;
            if(y<=-6+2*Math.cos(x*.17))return null;
        }
        // Wall dwellings and connected flight corridors at gallery level.
        if(c.nearRoom&&y>=17&&y<=34){
            if(y==17)return Material.DARK_ROCK;
            if(y==18)return Material.BRICK;
            if(y<=30+2*Math.sin(z*.22))return null;
        }
        // Main chamber: one vast open volume, with a continuous floor and inhabitable wall ledges.
        if(c.hallR<=1){
            if(y==0)return c.texture%7==0?Material.DARK_BRICK:Material.LAND;
            int ceiling=c.hallCeiling;
            if(y>=1&&y<=ceiling){
                boolean ring=c.hallR>=.76;
                if(ring&&y==18)return c.texture%3==0?Material.LAND:Material.BRICK;
                // Natural buttresses and carved brackets taper toward the center.
                if(y>=10&&y<18&&c.hallR>=.97-(y-10)*.024
                    &&Math.abs(Math.sin(c.angle*9))<.17)return Material.DARK_ROCK;
                // Four modest, open-sided roost buildings on the main cavern floor.
                int dx=Math.abs(x)-27,dz=Math.abs(z)-20;
                if(Math.abs(dx)<=7&&Math.abs(dz)<=5){
                    if(y==1)return Material.BRICK;
                    boolean corner=Math.abs(dx)>=6&&Math.abs(dz)>=4;
                    if(corner&&y<=8)return Material.COLUMN;
                    if(y==8&&Math.abs(dx)<=7&&Math.abs(dz)<=5)return Material.BRICK;
                    if(y==9&&Math.abs(dx)<=5&&Math.abs(dz)<=4)return Material.DARK_BRICK;
                    if(y==2&&Math.abs(dx)<=3&&Math.abs(dz)<=2)return Material.ROOT;
                }
                // Isolated natural wall ribs and tooth-like stalactites, leaving the central flight space open.
                if(y>=ceiling-4&&c.hallR>.88&&c.coarse<4)return Material.DARK_ROCK;
                return null;
            }
        }
        if(y<c.bottom||y>c.top)return null;
        if(y>=c.top-3)return Material.LAND;
        if(c.texture<2&&y<c.top-8)return Material.OBSIDIAN;
        if(c.texture<5&&y<c.top-5)return Material.BASALT;
        if(c.coarse<3||y<0)return Material.DARK_ROCK;
        return Material.LAND;
    }
    public List<CrystalSite> crystals(){
        List<CrystalSite> sites=new ArrayList<>(List.of(
            new CrystalSite(-36,1,6,5,false),new CrystalSite(-17,1,16,4,false),
            new CrystalSite(17,1,-11,5,false),new CrystalSite(34,1,8,4,false),
            new CrystalSite(-16,1,-11,3,false),new CrystalSite(4,1,27,3,false),
            new CrystalSite(-32,1,-6,2,false),new CrystalSite(12,1,13,1,false),
            new CrystalSite(-12,42,4,5,true),new CrystalSite(12,42,-8,4,true),
            new CrystalSite(-20,42,0,3,true),new CrystalSite(20,42,4,5,true),
            new CrystalSite(-40,19,4,3,false),new CrystalSite(40,19,-4,4,false),
            new CrystalSite(-48,-17,-8,4,false),new CrystalSite(-60,-17,-19,2,false),
            new CrystalSite(ARENA_X-24,ARENA_Y+1,8,5,false),
            new CrystalSite(ARENA_X+24,ARENA_Y+1,-8,5,false),
            new CrystalSite(ARENA_X,ARENA_Y+1,27,4,false),
            new CrystalSite(ARENA_X,ARENA_Y+1,-28,3,false),
            new CrystalSite(-108,10,-32,3,false),new CrystalSite(107,42,33,4,false),
            new CrystalSite(-49,-1,104,2,false),new CrystalSite(31,20,-107,3,false),
            new CrystalSite(87,38,-82,1,false),new CrystalSite(-88,28,78,2,false)));
        // Natural growth on external outcrops; avoid the open nest and all three access paths.
        for(int x=-64;x<=64;x+=16)for(int z=-48;z<=48;z+=16){
            var c=column(x,z);
            if(c.r<.52||c.r>.98||c.top<c.bottom||c.top>TOP-2||c.arenaR<ARENA_RADIUS+5||c.mainPath>-100||c.galleryPath>-100||c.lowerPath>-100)continue;
            if(Math.floorMod(hash(x,z),3)==0)continue;
            sites.add(new CrystalSite(x,c.top+1,z,1+Math.floorMod(hash(z,x),3),false));
        }
        // Extra dispersed sources in the wide hall (small/medium clusters leave flight space free).
        for(int x=-24;x<=24;x+=16)for(int z=-24;z<=24;z+=16){
            var c=column(x,z);
            if(c.hallR<.82&&c.mainPath<-90&&c.galleryPath<-90&&c.lowerPath<-90)
                sites.add(new CrystalSite(x,1,z,1+Math.floorMod(hash(x,z),3),false));
        }
        return List.copyOf(sites);
    }
    public int topAt(Column c){
        if(c.satFloor>-100)return c.satFloor;
        int top=c.top;
        if(c.arenaR<=ARENA_RADIUS)top=Math.max(top,ARENA_Y+15);
        if(c.mainPath>-100)top=Math.max(top,c.mainPath);
        if(c.galleryPath>-100)top=Math.max(top,c.galleryPath);
        if(c.lowerPath>-100)top=Math.max(top,c.lowerPath);
        if(c.nearRoom)top=Math.max(top,18);
        if(c.nearLower)top=Math.max(top,-18);
        if((Math.abs(c.z)<=7&&Math.abs(c.x)<=83)||(Math.abs(c.x)<=7&&Math.abs(c.z)<=69))top=Math.max(top,0);
        if(c.hallR<=1)top=Math.max(top,18);
        return Math.min(TOP,top);
    }
    public int bottomAt(Column c){
        if(c.satFloor>-100)return c.satBottom;
        // Conservative bound including authored paths/entrances.
        int bottom=c.bottom;
        if(c.mainPath>-100)bottom=Math.min(bottom,c.mainPath-7);
        if(c.galleryPath>-100)bottom=Math.min(bottom,c.galleryPath-7);
        if(c.lowerPath>-100||c.nearLower)bottom=Math.min(bottom,-19);
        if(c.nearRoom)bottom=Math.min(bottom,17);
        if((Math.abs(c.z)<=7&&Math.abs(c.x)<=83)||(Math.abs(c.x)<=7&&Math.abs(c.z)<=69))bottom=Math.min(bottom,-2);
        return bottom;
    }
}
