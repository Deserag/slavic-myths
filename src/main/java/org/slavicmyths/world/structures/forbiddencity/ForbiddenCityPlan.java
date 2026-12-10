package org.slavicmyths.world.structures.forbiddencity;

/** Immutable, chunk-independent blueprint. Coordinates are relative to the city street level. */
public final class ForbiddenCityPlan {
    public static final int RADIUS=120, VERSION=1;
    public enum Material { ROCK, BRICK, DARK, TRIM, COPPER, GLASS, LIGHT, WATER, AIR, WOOD, BOOK, TABLE, STAIR }
    private static final int[] TOWER_X={-103,103}, TOWER_Z={-76,76};
    private final long seed;
    private final int water;
    public ForbiddenCityPlan(long seed,int water){this.seed=seed;this.water=water;}
    private static int abs(int n){return Math.abs(n);}
    private static int sq(int n){return n*n;}
    private int hash(int x,int y,int z){long h=seed^(x*341873128712L)^(z*132897987541L)^(y*42317861L);h^=h>>>33;h*=0xff51afd7ed558ccdL;return (int)(h^(h>>>32));}
    private Material empty(int y){return y<water?Material.WATER:Material.AIR;}
    private Material masonry(int x,int y,int z){return Math.floorMod(hash(x,y,z),13)==0?Material.DARK:Material.BRICK;}
    public int top(){return water+37;}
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
            if(tz>0&&sq(dx)+sq(dz)<=sq(13)&&y>=-8&&y<=water){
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
            if(y>=-2&&y<=0)return y==0&&cross%4==0?Material.TRIM:Material.DARK;
            if(y>0&&y<=7){
                boolean rim=cross==r||y==7||(cross==r-1&&y==6);
                // Open portals at intersections, not walls bisecting the roads.
                if(junction&&y<=5&&((ax<=4)||(abs(az-46)<=4)))rim=false;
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
                        m=house(dx-hx,y,dz-hz,kind,dx>0);if(m!=null)return m;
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
    private Material tower(int x,int y,int z,int island,boolean ruined){
        int d=Math.max(abs(x),abs(z)),h=water+30;
        if(d>8||y<-3||y>h+7)return null;
        if(y<=0)return Material.DARK;
        if(ruined&&y>water+13&&x>0&&z>0)return empty(y);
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
            return empty(y);
        }
        int r=Math.max(0,7-(y-h));
        if(d==r)return y==h+7?Material.LIGHT:Material.COPPER;
        return d<r?empty(y):null;
    }
    private Material palace(int x,int y,int z){
        int ax=abs(x),az=abs(z);
        if(ax>23||az>22||y<-4||y>water+33)return null;
        if(y<=0)return y==0&&(ax%7==0||az%7==0)?Material.TRIM:Material.DARK;
        // Four corner spires with a stepped roof over the central hall.
        if(ax>=15&&az>=14){
            int dx=ax-19,dz=az-18,d=Math.max(abs(dx),abs(dz)),h=water+26;
            if(d<=4&&y<=h)return d==4?(y%7==0?Material.TRIM:(dx==0||dz==0)?Material.GLASS:Material.BRICK):empty(y);
            if(y>h&&y<=h+7&&d==Math.max(0,4-(y-h)/2))return Material.COPPER;
        }
        int h=water+7;
        if(y<=h){
            if(ax==23||az==22){
                if(z==22&&ax<=5&&y<=8)return empty(y);
                if(y%9==0||ax%7==0&&az==22||az%7==0&&ax==23)return Material.TRIM;
                if(y%9>=3&&y%9<=7)return Material.GLASS;
                return Material.BRICK;
            }
            if(ax==14&&az%9==0)return y%7==0?Material.LIGHT:Material.TRIM;
            if(y<=3&&z<-13&&ax<=8)return y==3?Material.TRIM:Material.DARK;
            if(y==4&&z==-17&&ax<=2)return Material.LIGHT;
            return empty(y);
        }
        int r=Math.max(0,23-(y-h)*2);
        if(ax<=r&&az<=Math.min(22,r))return ax>=r-1||az>=Math.min(22,r)-1||r==0?Material.COPPER:empty(y);
        return null;
    }
    private Material gate(int x,int y,int z){
        int ax=abs(x),az=abs(z);
        if(ax>13||az>4||y<0||y>18)return null;
        if(y==0)return Material.DARK;
        if(ax>=7&&ax<=13)return ax==7||ax==13||az==4||y%6==0?Material.BRICK:empty(y);
        if(y>=8&&y<=12)return y==12?Material.TRIM:Material.BRICK;
        return null;
    }
    /** Foundations are restricted to actual structural footprints. */
    public boolean foundation(int x,int z){return material(x,0,z)!=null;}
}
