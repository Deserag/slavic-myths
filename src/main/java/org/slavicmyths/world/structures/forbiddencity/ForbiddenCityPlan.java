package org.slavicmyths.world.structures.forbiddencity;

/** Immutable, chunk-independent blueprint. Coordinates are relative to the city street level. */
public final class ForbiddenCityPlan {
    public static final int RADIUS=120, VERSION=3;
    public enum Material { ROCK, BRICK, DARK, TRIM, COPPER, GLASS, LIGHT, WATER, AIR, WOOD, BOOK, TABLE, STAIR, BARREL, FURNACE, BENCH, RUG, SHELF, BED_BASE, BED_TOP, CHAIN, SOUL_LIGHT, CRACKED, LADDER, LADDER_EAST, LADDER_WEST }
    private static final int[] TOWER_X={-103,103}, TOWER_Z={-76,76};
    private final long seed;
    private final int water,version;
    public ForbiddenCityPlan(long seed,int water){this(seed,water,VERSION);}
    public ForbiddenCityPlan(long seed,int water,int version){this.seed=seed;this.water=water;this.version=version;}
    public int version(){return version;}
    private static int abs(int n){return Math.abs(n);}
    private static int sq(int n){return n*n;}
    private int hash(int x,int y,int z){long h=seed^(x*341873128712L)^(z*132897987541L)^(y*42317861L);h^=h>>>33;h*=0xff51afd7ed558ccdL;return (int)(h^(h>>>32));}
    private Material empty(int y){return y<water?Material.WATER:Material.AIR;}
    private Material masonry(int x,int y,int z){return Math.floorMod(hash(x,y,z),13)==0?Material.DARK:Material.BRICK;}
    public static final int FIXED_TOP=60;
    public int top(){return topFor(water,version);}
    public static int topFor(int water,int version){return version>=3?FIXED_TOP:water+37;}
    public int bottom(){return -18;}
    public Material material(int x,int y,int z){
        int ax=abs(x),az=abs(z);
        // Palace at the end of the north boulevard. Wide unobstructed boss hall.
        Material m=palace(x,y,z+96);if(m!=null)return m;
        // Four repeated watchtower presets, two with artificial surface islets.
        for(int tx:TOWER_X)for(int tz:TOWER_Z){
            int dx=x-tx,dz=z-tz;
            m=tower(dx,y,dz,tz>0?1:0,tx<0&&tz<0);
            if(m!=null)return m;
            if(tz>0&&(version<3||water<=49)&&sq(dx)+sq(dz)<=sq(13)&&y>=-8&&y<=water){
                int r= y<water-5?9:13-(water-y)/3;
                if(sq(dx)+sq(dz)<=sq(r))return y==water?Material.ROCK:Material.DARK;
            }
        }
        // Gate at the southern end of the street.
        m=gate(x,y,z-105);if(m!=null)return m;
        // Enclosed glass street network: main north/south axis and two east/west streets.
        boolean main=ax<=5&&z>=-76&&z<=105;
        boolean branch=az>=41&&az<=51&&ax<=103;
        boolean outer=abs(ax-103)<=4&&az>=46&&az<=76;
        boolean junction=ax<=9&&abs(az-46)<=9;
        if(main||branch||outer||junction){
            int cross=junction?Math.max(ax,abs(az-46)):main?ax:outer?abs(ax-103):abs(az-46);
            int r=junction?9:outer?4:5;
            if(y>=-2&&y<=0){if(version>=2&&y==0&&cross<=1&&(main?z:x)%10==0)return Material.LIGHT;return y==0&&cross%4==0?Material.TRIM:Material.DARK;}
            if(y>0&&y<=7){
                boolean rim=cross==r||y==7||(cross==r-1&&y==6);
                // Open portals at intersections, not walls bisecting the roads.
                if(junction&&y<=5&&((ax<=4)||(abs(az-46)<=4)))rim=false;
                if(version>=2&&branch&&y<=3&&abs(ax-53)<=20&&(abs(ax-41)<=2||abs(ax-65)<=2))rim=false;
                if(rim)return (main?z:x)%8==0?Material.TRIM:Material.GLASS;
                if(y==1&&cross==r-1&&(main?z:x)%8==0)return Material.LIGHT;
                return empty(y);
            }
        }
        // Four districts with differently damaged domes and distinct civic buildings.
        int cx=x<0?-53:53,cz=z<0?-46:46,dx=x-cx,dz=z-cz;
        int d2=sq(dx)+sq(dz);
        if(d2<=29*29){
            if(y>=-3&&y<=0)return y==0&&((abs(dx)<=2)||(abs(dz)<=2))?Material.TRIM:Material.BRICK;
            if(y>=1&&y<=29){
                int s=d2+sq(y);
                if(s<=29*29&&s>=27*27){
                    boolean damage=(cx<0&&cz>0&&dx>5&&y>11)||(cx>0&&cz>0&&dz<-4&&y>15);
                    boolean door=abs(dz)<=5&&abs(dx)>=24&&y<=7;
                    if(!damage&&!door)return (abs(dx)%9==0||abs(dz)%9==0||y%9==0)?Material.COPPER:Material.GLASS;
                    return empty(y);
                }
                if(s<27*27){
                    if(abs(dz)>7){
                        int hx=dx<0?-12:12,hz=dz<0?-13:13;
                        int kind=(cx>0?1:0)+(cz>0?2:0);
                        m=house(dx-hx,y,version>=2&&hz>0?hz-dz:dz-hz,kind,dx>0);if(m!=null)return m;
                    }
                    if(abs(dx)<=2&&abs(dz-6)<=2&&y<=4)return y==4?Material.LIGHT:Material.TRIM;
                    return empty(y);
                }
            }
        }
        return null;
    }
    private Material house(int x,int y,int z,int kind,boolean large){
        int w=large?8:6,l=6,h=large?12:8;
        if(abs(x)>w+1||abs(z)>l+1||y<0||y>h+5)return null;
        if(y==0&&abs(x)<=w&&abs(z)<=l)return Material.DARK;
        if(y>=1&&y<=h&&abs(x)<=w&&abs(z)<=l){
            if(abs(x)==w||abs(z)==l){
                if(z==l&&abs(x)<=1&&y<=3)return empty(y);
                if(y==h||y%5==0||abs(x)==w&&abs(z)==l)return Material.TRIM;
                if(y%5>=2&&((abs(x)==w&&abs(z)%4<=1)||(abs(z)==l&&abs(x)%4<=1)))return Material.GLASS;
                return masonry(x,y,z);
            }
            if(version>=2){Material furnished=houseInterior(x,y,z,w,l,h,kind,large);if(furnished!=null)return furnished;return empty(y);}
            if(y%5==0&&abs(x)>1)return Material.WOOD;
            if(y==1&&abs(z)==l-1&&abs(x)>=2)return kind==1?Material.BOOK:kind==2?Material.TABLE:Material.DARK;
            if(y%5==1&&abs(x)==w-1&&z==0)return Material.LIGHT;
            return empty(y);
        }
        if(y>h&&y<=h+5&&abs(z)<=l+1){
            int edge=w+1-(y-h-1)*2;
            if(abs(x)<=Math.max(1,edge)&&(abs(x)>=Math.max(0,edge-2)||abs(z)==l+1))return Material.DARK;
            if(abs(x)<edge)return empty(y);
        }
        return null;
    }
    private Material houseInterior(int x,int y,int z,int w,int l,int h,int kind,boolean large){
        int ax=abs(x),az=abs(z),floor=y/5,rel=y%5;
        if(y==h)return Material.WOOD;
        // A backed ladder occupies a dedicated side bay; the doorway and central aisle stay open.
        if(x==w-1&&z==0)return Material.TRIM;
        if(x==w-2&&z==0)return Material.LADDER_WEST;
        if(x==w-3&&z==0)return empty(y);
        if(rel==0)return Material.WOOD;
        if(rel==4&&ax==w-2&&az==l-2)return Material.LIGHT;
        if(rel==1&&az==l-1&&ax>=2){if(floor>0)return z<0?Material.BED_BASE:Material.BARREL;return switch(kind){case 1->Material.BOOK;case 2->Material.TABLE;case 3->Material.FURNACE;default->Material.BARREL;};}
        if(rel==2&&z==-l+1&&ax>=2&&(kind==1||floor==0&&kind==0))return kind==1?Material.BOOK:Material.SHELF;
        if(rel==1&&z==-2&&ax<=2)return ax==2?Material.BENCH:Material.TABLE;
        if(rel==1&&z==-l+2&&ax>=2&&floor>0)return Material.BED_TOP;
        if(rel<=3&&large&&x==0&&z<-2)return z==-3&&rel<=2?empty(y):Material.TRIM;
        return null;
    }
    private Material tower(int x,int y,int z,int island,boolean ruined){
        int d=Math.max(abs(x),abs(z)),h=version>=3?53:water+30;
        if(d>8||y<-3||y>h+7)return null;
        if(y<=0)return Material.DARK;
        if(ruined&&y>(version>=3?h-10:water+13)&&x>0&&z>0)return empty(y);
        if(y<=h){
            int r=(y<=4||y%10==0||y>=h-3)?7:5;
            if(d>r)return null;
            if(y%10==0&&d<=r&&d>=4)return Material.TRIM;
            if(d==r){
                if(abs(z)==r&&abs(x)<=2&&(y<=5||(island==1&&abs(y-water)<=3)))return empty(y);
                if(abs(x)==r&&abs(z)==r||y%10==1||y%10==9)return Material.TRIM;
                if((abs(x)<=2||abs(z)<=2)&&y%10>=3&&y%10<=7)return Material.GLASS;
                return masonry(x,y,z);
            }
            // Ascending stepped spiral around the central shaft.
            int phase=Math.floorMod(y,8);
            int sx=switch(phase){case 0,1,7->2;case 3,4,5->-2;default->0;};
            int sz=switch(phase){case 1,2,3->2;case 5,6,7->-2;default->0;};
            if(abs(x-sx)<=1&&abs(z-sz)<=1)return Material.TRIM;
            if(x==0&&z==0)return y%5==0?Material.LIGHT:Material.DARK;
            if(version>=2&&y%10==1&&abs(x)==4&&abs(z)<=1)return Material.BARREL;
            if(version>=2&&y%10==5&&abs(x)==3&&z==0)return Material.LIGHT;
            return empty(y);
        }
        int r=Math.max(0,7-(y-h));
        if(d==r)return y==h+7?Material.LIGHT:Material.COPPER;
        return d<r?empty(y):null;
    }
    private Material palace(int x,int y,int z){
        int ax=abs(x),az=abs(z);
        if(ax>23||az>22||y<-4||y>(version>=3?56:water+33))return null;
        if(y<=0)return y==0&&(ax%7==0||az%7==0)?Material.TRIM:Material.DARK;
        // Four corner spires with a stepped roof over the central hall.
        if(ax>=15&&az>=14){
            int dx=ax-19,dz=az-18,d=Math.max(abs(dx),abs(dz)),h=version>=3?49:water+26;
            if(d<=4&&y<=h)return d==4?(y%7==0?Material.TRIM:(dx==0||dz==0)?Material.GLASS:Material.BRICK):empty(y);
            if(y>h&&y<=h+7&&d==Math.max(0,4-(y-h)/2))return Material.COPPER;
        }
        int h=version>=3?31:water+7;
        if(y<=h){
            if(ax==23||az==22){
                if(z==22&&ax<=5&&y<=8)return empty(y);
                if(y%9==0||ax%7==0&&az==22||az%7==0&&ax==23)return Material.TRIM;
                if(y%9>=3&&y%9<=7)return Material.GLASS;
                return Material.BRICK;
            }
            if(version>=2){Material inside=palaceInterior(x,y,z,h);if(inside!=null)return inside;}
            if(ax==14&&az%9==0)return y%7==0?Material.LIGHT:Material.TRIM;
            if(y<=3&&z<-13&&ax<=8)return y==3?Material.TRIM:Material.DARK;
            if(y==4&&z==-17&&ax<=2)return Material.LIGHT;
            return empty(y);
        }
        int r=Math.max(0,23-(y-h)*2);
        if(ax<=r&&az<=Math.min(22,r))return ax>=r-1||az>=Math.min(22,r)-1||r==0?Material.COPPER:empty(y);
        return null;
    }
    /** Six side rooms per floor, two galleries, a vestibule and a clear central arena. */
    private Material palaceInterior(int x,int y,int z,int h){
        int ax=abs(x),az=abs(z),level=(y-1)/7,rel=(y-1)%7+1;
        if(ax<=12){
            // Low recessed aisle lighting and high hanging fixtures do not obstruct combat.
            if(y==1&&ax==12&&z%6==0)return Material.LIGHT;
            if(y==h-1&&ax==8&&z%8==0)return Material.LIGHT;
            if(y==h-2&&ax==8&&z%8==0)return Material.CHAIN;
            if(z==15&&ax>=6&&ax<=11&&y<=5)return y==5?Material.LIGHT:Material.TRIM;
            return null;
        }
        if(y>h-3)return null;
        if(ax==13){
            boolean portal=(z>=-12&&z<=-10)||(z>=-1&&z<=1)||(z>=10&&z<=12);
            if(portal&&rel<=4)return empty(y);
            if(rel==5&&portal)return Material.LIGHT;
            return rel==7?Material.TRIM:Material.BRICK;
        }
        if(ax==14&&rel==7)return Material.LIGHT;
        // Vertical access through a clear flooded shaft, including its floor openings.
        if(ax==22&&z==4)return Material.TRIM;
        if(ax==21&&z==4)return x>0?Material.LADDER_WEST:Material.LADDER_EAST;
        if(ax==20&&z==4)return empty(y);
        if(rel==7&&ax>=14)return Material.DARK;
        if((z==-6||z==6)&&ax>=15){if(ax==15&&rel<=3)return empty(y);return Material.TRIM;}
        int room=z<-6?0:z>6?2:1;
        if(rel==6&&ax==18&&(z==-13||z==0||z==13))return Material.LIGHT;
        if(rel<=3&&ax==22&&az<=16){
            if(room==0)return Material.BOOK;
            if(room==1)return rel==1?Material.BARREL:empty(y);
            if(level%2==0)return rel==1?Material.FURNACE:empty(y);
            return rel==1?Material.BED_BASE:empty(y);
        }
        if(rel==1&&ax==19&&z%4==0)return room==0?Material.TABLE:room==1?Material.BENCH:Material.BARREL;
        if(rel==1&&room==2&&ax==21&&z%3==0)return Material.BED_TOP;
        if(rel==1&&ax==16&&z%6==0)return Material.LIGHT;
        return empty(y);
    }
    private Material gate(int x,int y,int z){
        int ax=abs(x),az=abs(z);
        if(ax>13||az>4||y<0||y>18)return null;
        if(y==0)return version>=2&&ax%5==0?Material.LIGHT:Material.DARK;
        if(ax>=7&&ax<=13)return ax==7||ax==13||az==4||y%6==0?Material.BRICK:empty(y);
        if(y>=8&&y<=12)return y==12?Material.TRIM:Material.BRICK;
        return null;
    }
    /** Foundations are restricted to actual structural footprints. */
    public boolean foundation(int x,int z){return material(x,0,z)!=null;}
}
