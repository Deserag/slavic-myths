package org.slavicmyths.world.dimensions.end;

/** Versioned, deterministic voxel blueprint; no world reads, writes or global state. */
public final class SirinPalacePlan {
    public static final int VERSION=1,RADIUS=125,BOTTOM=-30,TOP=121,FLOOR_Y=108;
    public static final int RING_INNER=87,RING_OUTER=111,TOWER_RADIUS=12,ARENA_RADIUS=34,ARENA_Y=76;
    public enum Material { LAND, DARK_ROCK, BRICK, QUARTZ, COLUMN, PURPUR, DARK_BRICK, GOLD, GLOW, GLASS, PINK_GLASS, ASCENDING_STEP, INTERIOR_STEP_OUT,
        GRASS, MOSS, SNOW, ICE, CRIMSON_SOIL, WARPED_SOIL, CRIMSON_STEM, WARPED_STEM, CRIMSON_TOP, WARPED_TOP,
        OAK_LOG, OAK_LEAVES, CHERRY_LOG, CHERRY_LEAVES, SPRUCE_LOG, SPRUCE_LEAVES, GROVE_LOG, AZURE_LEAVES,
        FROST_LOG, FROST_LEAVES, FLOWER, RED_FLOWER, BLUE_FLOWER, SHROOMLIGHT, WATER, BOOKS, PLANKS, CARPET, TABLE, CHAIR, SHELF, BENCH }
    private final long seed;
    private static final int[][] TOWERS={{103,0},{73,73},{0,103},{-73,73},{-103,0},{-73,-73},{0,-103},{73,-73}};
    public SirinPalacePlan(long seed){this(seed,VERSION);}
    public SirinPalacePlan(long seed,int version){if(version!=VERSION)throw new IllegalArgumentException("Unknown Sirin palace plan "+version);this.seed=seed;}
    public int version(){return VERSION;}
    public record Column(int x,int z,double r,double angle,int u,int v,int towerX,int towerZ,double towerR,int sector,
                         int depth,int treeX,int treeZ,int treeH,int treeKind) {}
    public Column column(int x,int z){
        double r=Math.hypot(x,z),a=Math.atan2(z,x);
        int u=Math.max(Math.abs(x),Math.abs(z)),v=Math.min(Math.abs(x),Math.abs(z));
        double tr=1000;int tx=0,tz=0;
        for(int[] t:TOWERS){double d=Math.hypot(x-t[0],z-t[1]);if(d<tr){tr=d;tx=t[0];tz=t[1];}}
        int sector=x>=0?(z>=0?0:1):(z>=0?2:3);
        double edge=119+2*Math.sin(a*8);
        int depth=r<=edge?4+(int)(24*Math.pow(Math.max(0,1-r/edge),.72))+Math.floorMod(hash(x/4,z/4),3):0;
        int gx=Math.floorDiv(x+8,17)*17,gz=Math.floorDiv(z+8,17)*17;
        int cx=gx+Math.floorMod(hash(gx,gz),5)-2,cz=gz+Math.floorMod(hash(gz,gx),5)-2;
        long h=hash(gx,gz);int ht=7+Math.floorMod(h,6);
        boolean tree=Math.hypot(cx,cz)>22&&Math.hypot(cx,cz)<79&&Math.abs(cx)>12&&Math.abs(cz)>12&&Math.floorMod(h,5)!=0;
        return new Column(x,z,r,a,u,v,tx,tz,tr,sector,depth,cx,cz,tree?ht:0,Math.floorMod(h>>>8,2));
    }
    public static int bridgeY(int u){return 30+Math.max(0,Math.min(46,(int)Math.floor((92-u)*46.0/58)));}
    public static int roadY(int u){return Math.max(0,Math.min(8,(88-u)/9));}
    private static boolean landing(int y){return y==0||y==10||y==20||y==30;}
    private static int stairY(Column c,int level){
        int lane=level%2==0?25:32;
        if(c.v()<lane||c.v()>lane+2||c.u()<91||c.u()>101)return -100;
        return level*10+(level%2==0?c.u()-91:101-c.u());
    }
    private static boolean stairHole(Column c,int floor){
        if(floor<=0)return false;int s=stairY(c,floor/10-1);return s>=floor-3&&s<floor;
    }
    public Material material(Column c,int y){
        if(y<BOTTOM||y>TOP||c.r()>RADIUS)return null;
        int x=c.x(),z=c.z(),u=c.u(),v=c.v();double r=c.r(),a=c.angle();
        // Floating royal chambers: no vertical column connecting the arena to the garden.
        if(r<=ARENA_RADIUS){
            int d=(int)(16*Math.pow(Math.max(0,1-r/ARENA_RADIUS),.8))+3;
            if(y>=ARENA_Y-d&&y<ARENA_Y)return y>=ARENA_Y-2?Material.QUARTZ:Material.DARK_ROCK;
            if(y==ARENA_Y)return r<28&&((Math.abs(x)%8==0)||(Math.abs(z)%8==0)||Math.abs(r-20)<1)?Material.GLOW:Material.BRICK;
            boolean door=v<=5&&u>=27&&y<=ARENA_Y+9;
            if(y>ARENA_Y&&y<=104&&r>=30){
                if(door)return null;
                if(y==105-1||y==ARENA_Y+11||y==ARENA_Y+2)return Material.GOLD;
                if(Math.abs(Math.sin(a*8))<.16)return Material.COLUMN;
                if(y>=ARENA_Y+5&&y<=100&&Math.abs(Math.sin(a*8))>.42)return Material.GLASS;
                return Material.QUARTZ;
            }
            if(y>=105&&y<=118){double roof=35-(y-105)*2.5;
                if(r<=roof&&r>=Math.max(0,roof-4))return y==105?Material.GOLD:Material.PURPUR;
            }
            if(y>=119&&r<=1.5)return Material.GLOW;
        }
        // Four elevated stair corridors, all meeting the circular chamber at the same floor.
        if(v<=6&&u>=33&&u<=96){
            int h=bridgeY(u);
            if(y==h)return v<5&&bridgeY(u+1)<h?Material.ASCENDING_STEP:v==0?Material.GLOW:Material.QUARTZ;
            if(y>=h-3&&y<h)return Material.BRICK;
            if(v>=5&&y==h+1)return Material.PURPUR;
            if(v==6&&y==h+2&&u%10==0)return Material.GLOW;
        }
        // Eight hollow towers; open tangential doors on each inhabited level.
        if(c.towerR()<=TOWER_RADIUS+1){
            double t=c.towerR(),ta=Math.atan2(z-c.towerZ(),x-c.towerX());
            double radial=Math.abs(((x-c.towerX())*c.towerX()+(z-c.towerZ())*c.towerZ())/Math.hypot(c.towerX(),c.towerZ()));
            boolean passage=(radial<=4||(v<=5&&u>=90))&&y>=1&&y<=36&&Math.floorMod(y,10)>=1&&Math.floorMod(y,10)<=6;
            if(landing(y)&&t<=12)return Material.BRICK;
            if(y>=1&&y<=39&&t>=10&&t<=12){
                if(passage)return null;
                if(y%10==0||y%10==9)return Material.GOLD;
                if(Math.abs(Math.sin(ta*4))<.22)return Material.COLUMN;
                if(y%10>=3&&y%10<=7)return Material.GLASS;
                return Material.QUARTZ;
            }
            if(y>=40&&y<=55){double roof=13-(y-40)*.82;
                if(t<=roof&&t>=Math.max(0,roof-3))return y==40?Material.GOLD:Material.PURPUR;
            }
            if(y>=56&&y<=60&&t<=1)return Material.GLOW;
            if(y>=1&&y<=39&&t<10)return null;
        }
        // Full inhabited ring: three internal floors and a roof promenade.
        if(r>=RING_INNER-2&&r<=RING_OUTER+3){
            boolean ring=r>=RING_INNER&&r<=RING_OUTER;
            if(ring&&y>=0&&y<=30){
                for(int level=0;level<3;level++)if(y==stairY(c,level))return y%10==0?Material.QUARTZ:level%2==0?Material.INTERIOR_STEP_OUT:Material.ASCENDING_STEP;
                for(int level=0;level<3;level++){int stair=stairY(c,level);if(stair>=0&&y>stair&&y<=stair+3)return null;}
                if(landing(y)&&!stairHole(c,y))return y==30?Material.PURPUR:Material.BRICK;
                boolean wall=r<=RING_INNER+2||r>=RING_OUTER-2;
                if(wall){
                    boolean balconyDoor=r>=RING_OUTER-2&&(y>=11&&y<=15||y>=21&&y<=25)&&Math.abs(Math.sin(a*12))>.96;
                    boolean entrance=(v<=5&&Math.floorMod(y,10)<=6)||balconyDoor;
                    if(entrance&&y%10!=0)return null;
                    int h=Math.floorMod(y,10);
                    double motif=Math.abs(Math.sin(a*24));
                    if(h==9||h==1)return Material.GOLD;
                    if(motif<.17)return Material.COLUMN;
                    if(h>=3&&h<=7&&motif>.45)return Material.GLASS;
                    return Material.QUARTZ;
                }
                int roomHeight=Math.floorMod(y,10);
                // Radial room dividers stop short of the continuous main gallery.
                if((r<95||r>101)&&roomHeight>=1&&roomHeight<=8&&Math.abs(Math.sin(a*16))<.075
                    &&stairY(c,y/10)<0&&v>8)return roomHeight==8?Material.COLUMN:Material.QUARTZ;
                if(y==1||y==11||y==21){
                    double roomPhase=Math.abs(Math.sin(a*16));
                    if(v>8&&stairY(c,y/10)<0&&roomPhase>.8){
                        if(Math.abs(r-104)<.55)return Material.TABLE;
                        if(Math.abs(r-106)<.55)return Material.CHAIR;
                        if(Math.abs(r-92)<.55)return y==11?Material.SHELF:Material.BENCH;
                    }
                    if(r>RING_OUTER-6&&Math.abs(Math.sin(a*12))<.12)return Material.BOOKS;
                    if(Math.abs(r-98)<1&&Math.abs(Math.sin(a*8))>.35)return Material.CARPET;
                }
                if(y==8||y==18||y==28){if(Math.abs(r-98)<1&&Math.abs(Math.sin(a*24))<.08)return Material.GLOW;}
                return null;
            }
            boolean balcony=r>RING_OUTER&&r<=RING_OUTER+3&&Math.abs(Math.sin(a*12))>.55;
            if(balcony&&(y==10||y==20))return Material.QUARTZ;
            if(balcony&&(y==11||y==21)&&r>RING_OUTER+2)return Material.GOLD;
            if(y==31&&(r<RING_INNER+1||r>RING_OUTER-1)&&ring&&v>6)return Material.PURPUR;
        }
        // Garden paths rise to a small central terrace; the royal room remains above open air.
        if(r<88&&(v<=4||r<=12)){
            int h=r<=12?8:roadY(u);
            if(y==h)return r>12&&v<4&&roadY(u+1)<h?Material.ASCENDING_STEP:v==0||r<=12&&Math.abs(r-10)<1?Material.GLOW:Material.BRICK;
            if(y>=0&&y<h)return Material.QUARTZ;
            if(y==h+1&&v==4&&r>12&&u%13==0)return Material.GLOW;
        }
        if(y<0&&c.depth()>0&&y>=-c.depth())return y>=-3?Material.LAND:Material.DARK_ROCK;
        if(r>=87)return y==0&&c.depth()>0?Material.BRICK:null;
        // Four enclosed gardens using existing vanilla and mod vegetation.
        boolean pool=c.sector()!=0&&Math.hypot(Math.abs(x)-47,Math.abs(z)-47)<9;
        if(pool){
            if(y==-1)return Material.BRICK;
            if(y==0)return c.sector()==1?Material.ICE:c.sector()==2?Material.MOSS:Material.WATER;
        }
        if(y==0)return switch(c.sector()){case 0->(c.treeKind()==0?Material.CRIMSON_SOIL:Material.WARPED_SOIL);case 1->Material.SNOW;case 2->Material.MOSS;default->Material.GRASS;};
        if(y<1||y>18||v<=5||r<=13)return null;
        if(c.treeH()>0&&!pool){
            int dx=x-c.treeX(),dz=z-c.treeZ(),h=c.treeH();double d=Math.hypot(dx,dz);
            if(dx==0&&dz==0&&y<=h)return switch(c.sector()){case 0->c.treeKind()==0?Material.CRIMSON_STEM:Material.WARPED_STEM;case 1->c.treeKind()==0?Material.FROST_LOG:Material.GROVE_LOG;case 2->c.treeKind()==0?Material.OAK_LOG:Material.SPRUCE_LOG;default->c.treeKind()==0?Material.CHERRY_LOG:Material.OAK_LOG;};
            double crown=(c.sector()==1||c.sector()==2&&c.treeKind()==1)?Math.max(1,5-(y-(h-5))*.65):5-Math.abs(y-h)*.75;
            if(y>=h-3&&y<=h+3&&d<=crown)return switch(c.sector()){case 0->Math.floorMod(hash(x,z),13)==0?Material.SHROOMLIGHT:c.treeKind()==0?Material.CRIMSON_TOP:Material.WARPED_TOP;case 1->c.treeKind()==0?Material.FROST_LEAVES:Material.AZURE_LEAVES;case 2->c.treeKind()==0?Material.OAK_LEAVES:Material.SPRUCE_LEAVES;default->c.treeKind()==0?Material.CHERRY_LEAVES:Material.OAK_LEAVES;};
        }
        if(y==1&&!pool&&Math.floorMod(hash(x,z),19)==0)return switch(c.sector()){case 0->Material.SHROOMLIGHT;case 1->Material.ICE;case 2->Material.SHROOMLIGHT;default->Material.FLOWER;};
        return null;
    }
    private long hash(int x,int z){long h=seed^(x*341873128712L)^(z*132897987541L);h=(h^(h>>>30))*0xbf58476d1ce4e5b9L;h=(h^(h>>>27))*0x94d049bb133111ebL;return h^(h>>>31);}
}
