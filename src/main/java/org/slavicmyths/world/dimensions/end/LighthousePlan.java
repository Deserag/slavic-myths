package org.slavicmyths.world.dimensions.end;

/** Pure, versioned voxel plan. Coordinates are relative to the main island's walkable floor. */
public final class LighthousePlan {
    public static final int VERSION = 4, RADIUS = 100, BOTTOM = -37, TOP = 136;
    public static final int TOWER_RADIUS = 20, FLOOR_Y = 112;
    private static final double TAU = Math.PI * 2;
    public enum Material { LAND, DARK_ROCK, BRICK, DARK_BRICK, RUNIC, GLOW, GLASS, LANTERN, CORE, AUX_CORE, CRYSTAL_UP, CRYSTAL_DOWN, PURPUR }
    private final long seed;
    private final int version;
    public LighthousePlan(long seed) { this(seed,VERSION); }
    public LighthousePlan(long seed,int version) { this.seed=seed; this.version=Math.max(1,Math.min(version,VERSION)); }
    public int version(){return version;}
    // Dedicated upper landing, wide enough for a normal walking player to turn around.
    public static boolean crownRamp(int x,int z){return x>=1&&x<=9&&z>=-12&&z<=-9;}
    public static int crownRampFloor(int x){return Math.min(100,93+x);}
    private static boolean floorLight(int x,int z){return Math.floorMod(x,7)==0&&Math.floorMod(z,7)==0;}
    public static boolean satellite(int x,int z){return (Math.abs(x)==2&&z==0)||(Math.abs(z)==2&&x==0);}

    public record Column(int x, int z, double r, double theta, int landDepth, int spiralY,
                         double spiralOffset, double spiralT, int spiralDepth, boolean bridge) {}

    public Column column(int x,int z) {
        double r=Math.hypot(x,z), a=Math.atan2(z,x);
        if(a<0)a+=TAU;
        double edge=48+2*Math.sin(5*a)+1.5*Math.cos(9*a);
        int landDepth=r<=edge ? 2+(int)(31*Math.pow(Math.max(0,1-r/edge),.72))+Math.floorMod(hash(x/3,z/3),4) : -1;
        int sy=-1,depth=0; double off=100,tBest=-1;
        for(int turn=0;turn<2;turn++){
            double t=a+turn*TAU;
            if(t>3*Math.PI+0.12)continue;
            double offset=r-(43+4.4*t);
            if(Math.abs(offset)<=7.5&&Math.abs(offset)<Math.abs(off)){
                sy=(int)Math.round(t*8.6);
                off=offset;tBest=t;
                depth=2+(int)((1-Math.abs(off)/8)*12)+Math.floorMod(hash(x/3,z/3),4);
            }
        }
        boolean bridge=x<=-16&&x>=-85&&Math.abs(z)<=6;
        return new Column(x,z,r,a,landDepth,sy,off,tBest,depth,bridge);
    }

    /** Null means untouched air/native terrain; the generator never clears other islands. */
    public Material material(Column c,int y){
        Material m=rawMaterial(c,y);
        if(m==Material.CRYSTAL_UP||m==Material.CRYSTAL_DOWN||m==Material.LANTERN){
            Material support=rawMaterial(c,y+(m==Material.CRYSTAL_DOWN?1:-1));
            // Overlapping bridge/spiral/tower surfaces may mask a decorative footing.
            // Suppress that decorative voxel instead of creating a floating attachment.
            if(support==null||support==Material.CRYSTAL_UP||support==Material.CRYSTAL_DOWN
                ||support==Material.LANTERN||support==Material.CORE||support==Material.AUX_CORE)return null;
        }
        return m;
    }

    private Material rawMaterial(Column c,int y){
        int x=c.x(),z=c.z(); double r=c.r(),a=c.theta();
        if(y< BOTTOM||y>TOP||r>RADIUS)return null;
        Material tower=tower(c,y);
        if(tower!=null)return tower;
        // Final west-facing bridge reaches the tower's upper gallery from the second half-turn.
        if(c.bridge()){
            if(y==81)return Math.abs(z)<=1||(version>=4&&Math.abs(z)==4&&Math.floorMod(x,6)==0)?Material.GLOW:Material.BRICK;
            if(y>=77&&y<81)return Material.DARK_ROCK;
            if(y==82&&Math.abs(z)==6)return Material.PURPUR;
            if(y==83&&Math.abs(z)==6&&Math.floorMod(x,12)==0)return Material.LANTERN;
        }
        if(c.spiralY()>=0){
            int d=c.spiralY()-y;
            if(d==0)return Math.abs(c.spiralOffset())<1.15||(version>=4&&Math.abs(c.spiralOffset())>=4.5&&Math.abs(c.spiralOffset())<=5.6)?Material.GLOW:Material.BRICK;
            if(d>0&&d<=c.spiralDepth())return d<3?Material.LAND:Material.DARK_ROCK;
            if(d==c.spiralDepth()+1&&Math.floorMod(hash(x,z),23)==0)return Material.CRYSTAL_DOWN;
            // Occasional ceremonial arches across the road, clear central walking lane.
            double nearest=Math.round(c.spiralT()/1.05)*1.05;
            boolean gate=nearest>0.3&&nearest<9.0&&Math.abs(c.spiralT()-nearest)*r<1.3;
            double off=Math.abs(c.spiralOffset());
            if(gate&&d<0&&d>=-12){
                int h=-d;
                if((off>=5.2&&off<7&&h<=8)||(h>=8&&h<=11&&Math.abs(off-(11-h)*1.8)<1.5))
                    return h==11?Material.RUNIC:Material.PURPUR;
            }
            if(d==-1&&off>6&&Math.floorMod(hash(x,z),17)==0)return Material.LANTERN;
            if(d==-1&&off>4&&off<6&&Math.floorMod(hash(x,z),47)==0)return Material.CRYSTAL_UP;
        }
        if(c.landDepth()>=0){
            if(y==0){if(version>=4&&floorLight(x,z))return Material.GLOW;return r<31||Math.abs(z)<3||Math.abs(x)<3?Material.BRICK:Material.LAND;}
            if(y<0&&y>=-c.landDepth())return y>=-3?Material.LAND:Material.DARK_ROCK;
            if(y==-c.landDepth()-1&&Math.floorMod(hash(x,z),19)==0)return Material.CRYSTAL_DOWN;
            if(y==1&&r>32&&Math.floorMod(hash(x,z),83)==0)return Material.CRYSTAL_UP;
        }
        return null;
    }

    private Material tower(Column c,int y){
        double r=c.r(),a=c.theta();int x=c.x(),z=c.z();
        if(y<0||r>41)return null;
        // Solid entrance floor, hollow shaft, a walkable internal helical staircase.
        if(y==0&&r<=27)return version>=4&&floorLight(x,z)?Material.GLOW:Material.BRICK;
        // An explicit four-block-wide staircase extension replaces the last angular
        // treads and opens the ceiling exactly above the rising path. Unlike the
        // former angular hole, it shares full block faces with the old stair and floor.
        if(version>=4&&crownRamp(x,z)&&y>=94&&y<=104){
            int floor=crownRampFloor(x);
            if(y==floor)return z==-12?Material.GLOW:Material.BRICK;
            if(y==floor-1)return Material.BRICK;
            return null;
        }
        if(y>=1&&y<=99){
            if(version>=3&&y==81&&r>=14.5&&r<16)return version>=4?Material.GLOW:Material.BRICK;
            double radius=y<=12?26-y*.5:TOWER_RADIUS;
            boolean eastDoor=x>0&&Math.abs(z)<=4&&y<=11;
            boolean westDoor=x<0&&Math.abs(z)<=4&&y>=82&&y<=92;
            if(r>=radius-4&&r<=radius){
                if(eastDoor||westDoor)return null;
                if(version>=4&&r<radius-2.7&&Math.floorMod(y,8)==4&&Math.abs(Math.sin(a*4))<.38)return Material.GLOW;
                if(y==13||y==44||y==78||y==98)return Material.BRICK;
                double sector=Math.abs(Math.sin(a*4));
                int h=Math.floorMod(y-16,32);
                if(y>=16&&y<96&&h>=2&&h<=23&&sector<.23*(h>18?(24-h)/6.0:1))return Material.GLASS;
                if(sector<.1)return Material.GLOW;
                if(Math.abs(Math.cos(a*4))<.2||r>=radius-1.1)return Material.BRICK;
                return Material.DARK_BRICK;
            }
            if(r>=radius&&r<=radius+2&&Math.abs(Math.sin(a*4))<.13&&y<94)return Material.BRICK;
            if(y==81&&r>=13&&r<radius&&x<0&&Math.abs(z)<=5)return Material.BRICK;
            if((y==26||y==52||y==78)&&r>=15&&r<radius)return Material.PURPUR;
            if(r>=9.5&&r<=14.5){
                for(int turn=0;turn<4;turn++){
                    int step=(int)Math.floor((a+turn*TAU)*4.0);
                    if(y==step&&step<100)return version>=4&&(r<=10.8||r>=13.3)?Material.GLOW:Material.BRICK;
                    if(y==step+1&&r>13.6&&Math.floorMod(step,13)==0)return Material.LANTERN;
                }
            }
        }
        // Crown and observation platform: an opening above the last internal stair.
        if(y>=100&&y<=104&&r<=25){
            if(version>=4){
                if(y==100)return floorLight(x,z)||(r>=19&&r<=20.3)?Material.GLOW:Material.BRICK;
                return r>=23?(y==101?Material.RUNIC:Material.BRICK):null;
            }
            if(version>=3){
                // The last helical steps rise through a slot, then meet the Y100 floor.
                // Keep the entire walkable room at a single floor height.
                if(y==100){
                    if(r>=8.5&&r<=15.5&&a>=5.05&&a<6.12)return null;
                    return Material.BRICK;
                }
                return r>=23?(y==101?Material.RUNIC:Material.BRICK):null;
            }
            if(y<=101&&r>=9&&r<=15&&(a<.55||a>5.5))return null;
            if(version>=2&&y==101&&r<22)return null;
            if(y==104&&r<23)return null;
            if(y==103&&r<23)return null;
            if(y==102&&r<23)return null;
            return y==101?Material.RUNIC:Material.BRICK;
        }
        if(y>=105&&y<=123&&r>=21&&r<=24){
            if(Math.abs(Math.sin(a*4))<.16)return Material.BRICK;
            return Material.GLASS;
        }
        if(y>=102&&y<=106&&r<=5)return Material.DARK_BRICK;
        if(y==107&&r<=3)return Material.RUNIC;
        if(y==112&&x==0&&z==0)return Material.CORE;
        if(version>=3&&y==112&&satellite(x,z))return Material.AUX_CORE;
        // The large optical crystal surrounds the one craftable heart, with open space around it.
        if(y>=108&&y<=119){
            double cr=4.5-Math.abs(y-113.5)*.65;
            if(r>=1.5&&r<=cr)return Material.GLASS;
            if(r<1.5&&y!=112)return Material.GLOW;
        }
        if(y>=124&&y<=131){
            double rr=25-(y-124)*2.5;
            if(r<=rr&&r>=Math.max(0,rr-4))return y==124?Material.BRICK:Material.DARK_BRICK;
        }
        if(y>=132&&y<=136&&r<=2)return Material.GLOW;
        // Independent, suspended crown rings, broken into four segments for a distinct silhouette.
        if(version==1&&y>=124&&y<=126&&r>=34&&r<=38&&Math.abs(Math.sin(a*2))>.15)return y==125?Material.GLOW:Material.PURPUR;
        if(version==1&&y>=130&&y<=132&&r>=28&&r<=31&&Math.abs(Math.cos(a*2))>.18)return y==131?Material.GLOW:Material.PURPUR;
        return null;
    }
    private long hash(int x,int z){
        long h=seed^(x*341873128712L)^(z*132897987541L);
        h=(h^(h>>>30))*0xbf58476d1ce4e5b9L;
        h=(h^(h>>>27))*0x94d049bb133111ebL;
        return h^(h>>>31);
    }
}
