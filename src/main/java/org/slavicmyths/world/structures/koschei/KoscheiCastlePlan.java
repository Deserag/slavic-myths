package org.slavicmyths.world.structures.koschei;

/** Versioned, dimension-independent, block-scale blueprint. No world access. */
public final class KoscheiCastlePlan {
    public static final int VERSION=1, RADIUS=117, TOP=168;
    public static final int TOWER_CENTER=100, TOWER_FLOORS=8, TOWER_FLOOR_HEIGHT=10;
    public static final int LOWER_TOWER=20, UPPER_TOWER=50, LOWER_PALACE=44, UPPER_PALACE=74;
    public static final int ARENA_Y=104;
    public enum Material {
        AIR, DARK, TILE, BLACK, BONE, IVORY, RED, RED_GLASS, LIGHT, REDSTONE,
        BOOKS, WOOD, CARPET, RAIL, LANTERN, STEP_NORTH, STEP_SOUTH, STEP_WEST, STEP_EAST
    }
    public record Column(int x,int z,int ax,int az,int u,int diff,int tx,int tz,boolean tower,boolean bridge,boolean core,boolean gallery) {}
    private static boolean shape(int a,int b,int radius,int diagonal) {
        return a<=radius&&b<=radius&&a+b<=diagonal;
    }
    public static Column column(int x,int z) {
        int a=Math.abs(x),b=Math.abs(z),tx=x-(x<0?-TOWER_CENTER:TOWER_CENTER),tz=z-(z<0?-TOWER_CENTER:TOWER_CENTER);
        int u=Math.min(a,b),d=Math.abs(a-b);
        return new Column(x,z,a,b,u,d,tx,tz,shape(Math.abs(tx),Math.abs(tz),17,29),
            u>=35&&u<=90&&d<=5,shape(a,b,42,74),shape(a,b,47,83));
    }
    public static boolean active(Column c) {
        return c.tower||c.bridge||c.gallery||skullColumn(c)||spireColumn(c);
    }
    public static int bridgeY(int u,boolean upper) {
        return LOWER_PALACE-(Math.clamp(u,39,87)-39)/2+(upper?30:0);
    }
    private static Material inward(Column c) {
        if(c.ax<c.az)return c.x>0?Material.STEP_WEST:Material.STEP_EAST;
        return c.z>0?Material.STEP_NORTH:Material.STEP_SOUTH;
    }
    private static Material bridge(Column c,int y,boolean upper) {
        if(!c.bridge)return null;
        int h=bridgeY(c.u,upper);
        boolean rail=c.diff>=4&&c.u>=43&&c.u<=83;
        if(y==h) {
            if(c.diff<=3&&bridgeY(c.u+1,upper)<h)return inward(c);
            return c.diff==0?Material.RED:Material.TILE;
        }
        if(y<h&&y>=h-2)return y==h-1&&c.diff>=4?Material.IVORY:Material.DARK;
        if(y==h-3&&c.u%8<=2)return Material.BLACK;
        if(rail&&y==h+1)return Material.RAIL;
        if(rail&&y==h+2&&c.u%11==0)return Material.LANTERN;
        if(y>h&&y<=h+4)return Material.AIR;
        return null;
    }
    private static boolean atEntrance(int y,int level){return y>level&&y<=level+5;}
    private static Material gallery(Column c,int y,int level) {
        if(!c.gallery||c.core)return null;
        boolean edge=!shape(c.ax,c.az,46,81);
        if(y==level)return edge?Material.IVORY:Material.TILE;
        if(y==level-1)return Material.DARK;
        if(y==level-2&&(c.ax+c.az)%7<=2)return Material.BLACK;
        if(y==level+1&&edge)return Material.RAIL;
        if(y==level+2&&edge&&(c.ax+c.az)%9==0)return Material.LANTERN;
        if(y>level&&y<=level+4)return Material.AIR;
        return null;
    }
    /** Stair flight with two alternating lanes; upper floor holes preserve headroom. */
    private static int flightStep(int x,int z,int flight,int height,int startX,int laneZ) {
        int lane=laneZ+(flight%2)*4;
        if(z<lane||z>lane+2)return -1;
        return flight%2==0?x-startX:startX+height-x;
    }
    private static Material stair(int x,int z,int y,int base,int height,int startX,int laneZ,int flights) {
        int n=Math.floorDiv(y-base,height);
        if(n<0||n>=flights)return null;
        int step=flightStep(x,z,n,height,startX,laneZ);
        int local=y-base-n*height;
        if(step>=1&&step<height&&local==step)return n%2==0?Material.STEP_EAST:Material.STEP_WEST;
        return null;
    }
    private static boolean stairHole(int x,int z,int floor,int base,int height,int startX,int laneZ,int flights) {
        int n=(floor-base)/height-1;
        if(n<0||n>=flights)return false;
        int step=flightStep(x,z,n,height,startX,laneZ);
        return step>=height-3&&step<height;
    }
    private static Material tower(Column c,int y) {
        if(!c.tower)return null;
        int a=Math.abs(c.tx),b=Math.abs(c.tz),edge=Math.max(a,b),sum=a+b;
        boolean inside=shape(a,b,13,24);
        if(y<0)return null;
        if(y<=80) {
            if(!shape(a,b,16,28))return null;
            if(y%10==0) {
                if(stairHole(c.tx,c.tz,y,0,10,-7,4,7))return Material.AIR;
                return !inside?Material.IVORY:Material.TILE;
            }
            int floor=y-y%10;
            boolean door=(floor==0&&a<=3&&c.tz*Integer.signum(c.z)>=13&&y<=5)
                ||((floor==20||floor==50)&&c.diff<=3&&c.u<90&&y<=floor+7);
            if(!inside) {
                if(door)return Material.AIR;
                if(y%10==9||y%10==1&&edge==16)return Material.IVORY;
                boolean pillar=(a==b||Math.min(a,b)==9||Math.min(a,b)==0);
                if(pillar&&y%10<=8)return Material.BONE;
                if(y%10>=3&&y%10<=7&&Math.min(a,b)%8<=3){
                    if(shape(a,b,14,25)&&y%10==5)return Material.LIGHT;
                    return Material.RED_GLASS;
                }
                return (a+b+y)%7==0?Material.BLACK:Material.DARK;
            }
            Material stair=stair(c.tx,c.tz,y,0,10,-7,4,7);
            if(stair!=null)return stair;
            if(y%10==8&&(a==11&&b%7==0||b==11&&a%7==0))return Material.LIGHT;
            if(c.tz<=-10&&a<=9&&a%4!=3&&y%10<=3&&floor>0)return floor%30==0?Material.WOOD:Material.BOOKS;
            if(y%10==1&&c.tx>=8&&c.tx<=10&&Math.abs(c.tz)<=4)return Material.WOOD;
            if(y%10==1&&a<=2&&b<=2&&floor>0)return Material.CARPET;
            return Material.AIR;
        }
        if(y<=102) {
            int t=y-81, radius=Math.max(1,17-t*3/4);
            if(shape(a,b,radius,radius*7/4)) {
                if(t==0||edge>=radius-1||sum>=radius*7/4-1)return t%6==0?Material.IVORY:Material.RED;
                return Material.AIR;
            }
        }
        if(y>=103&&y<=108&&a<=1&&b<=1)return y>=106?Material.REDSTONE:Material.BONE;
        return null;
    }
    private static boolean spireColumn(Column c) {
        return Math.abs(c.ax-26)<=5&&Math.abs(c.az-26)<=5;
    }
    private static Material spire(Column c,int y) {
        if(!spireColumn(c)||y<116||y>153)return null;
        int a=Math.abs(c.ax-26),b=Math.abs(c.az-26),r=y<137?5:Math.max(1,5-(y-137)/3);
        if(!shape(a,b,r,r*2-1))return null;
        if(y==116||y==126||y==136)return Material.IVORY;
        if(y>=150&&a==0&&b==0)return Material.REDSTONE;
        if(y>=137)return Material.RED;
        if(a==r||b==r)return (a==0||b==0)&&y%10>=3&&y%10<=7?Material.RED_GLASS:Material.DARK;
        return Material.AIR;
    }
    private static boolean skullColumn(Column c){return c.z>=-48&&c.z<=-42&&c.ax<=18;}
    // Sculpture is individual building blocks, with contrasting sockets, teeth, brows and horns.
    private static final String[] SKULL={
        ".....BBBBBBBBBBB.....",
        "...BBIIIIIIIIIIIBB...",
        "..BIIIIIIIIIIIIIIIB..",
        ".BIIIIIIIIIIIIIIIIIB.",
        ".BIIKKKKIIIIIKKKKIIB.",
        ".BIIKKKKIIIIIKKKKIIB.",
        ".BIIIKKIIIIIIIKKIIIB.",
        "..BIIIIIKKKKKIIIIIB..",
        "...BIIIIIKKKIIIIIB...",
        "...BIIIIIIIIIIIIIB...",
        "....BIKIKIKIKIKIB....",
        ".....BIIIIIIIIIB.....",
        "......BIBIBIBIB......"
    };
    private static Material skull(Column c,int y) {
        if(!skullColumn(c))return null;
        int x=c.x,z=c.z;
        int row=102-y;
        if(row>=0&&row<SKULL.length&&x>=-10&&x<=10){
            char s=SKULL[row].charAt(x+10);
            if(s!='.'&&z>=-46&&(s!='K'||z>=-44))
                return switch(s){case 'B'->Material.BONE;case 'I'->Material.IVORY;default->Material.BLACK;};
        }
        int a=Math.abs(x);
        if(a>=8&&a<=18&&y>=100&&y<=115){
            int target=100+(a-8)*3/2;
            if(Math.abs(y-target)<=1&&z>=-45)return y==target+1?Material.IVORY:Material.BONE;
        }
        return null;
    }
    private static Material palace(Column c,int y) {
        if(!c.core||y<22)return null;
        int a=c.ax,b=c.az;
        if(y<44){
            int d=Math.min(22,Math.max(a,b)/2+(a+b)/12);
            if(y>=22+d)return y>=42?Material.IVORY:(y==22+d?Material.BLACK:Material.DARK);
            return null;
        }
        int radius=y<=104?42:34, diagonal=y<=104?74:60;
        boolean shape=shape(a,b,radius,diagonal),inside=shape(a,b,radius-3,diagonal-5);
        if(y<=144&&shape){
            if((y-44)%15==0){
                if(stairHole(c.x,c.z,y,44,15,-11,19,6))return Material.AIR;
                return inside?Material.TILE:Material.IVORY;
            }
            int floor=44+(y-44)/15*15;
            boolean gate=(atEntrance(y,44)||atEntrance(y,74))&&((c.diff<=4&&c.u>=32)||a<=5&&b>=38);
            if(!inside) {
                if(gate)return Material.AIR;
                int f=y-floor;
                if(f==1||f==14)return Material.IVORY;
                if(Math.min(a,b)%11==0||a==b)return Material.BONE;
                boolean window=f>=3&&f<=12&&(Math.min(a,b)%13<=5);
                if(window){
                    if(shape(a,b,radius-2,diagonal-4)&&(f==5||f==10))return Material.LIGHT;
                    return f>=11&&Math.min(a,b)%13==5?Material.IVORY:Material.RED_GLASS;
                }
                return (a+b+y)%9==0?Material.BLACK:Material.DARK;
            }
            Material stairs=stair(c.x,c.z,y,44,15,-11,19,6);
            if(stairs!=null)return stairs;
            int local=y-floor;
            // Keep the arena center clear; decorations stay on the perimeter.
            if(local==12&&(a==radius-5&&b%9==0||b==radius-5&&a%9==0))return Material.LIGHT;
            if(local==1&&Math.max(a,b)==radius-7&&Math.min(a,b)%10==0)return Material.LANTERN;
            if(floor!=ARENA_Y&&floor!=UPPER_PALACE&&local<=4&&b==radius-6&&a<=radius-12&&a%6!=0)
                return floor%30==14?Material.BOOKS:Material.WOOD;
            if(local==1&&a<=7&&b<=7&&floor!=ARENA_Y)return Material.CARPET;
            return Material.AIR;
        }
        if(y>=145&&y<=163){
            int t=y-145,r=Math.max(3,34-t*5/3);
            if(shape(a,b,r,r*7/4)){
                if(t==0||!shape(a,b,r-2,r*7/4-3))return t%7==0?Material.IVORY:Material.RED;
                return Material.AIR;
            }
        }
        if(y>=164&&y<=TOP&&a<=1&&b<=1)return y>=166?Material.REDSTONE:Material.IVORY;
        return null;
    }
    /** Null preserves outside space; AIR explicitly describes inhabitable clearance. */
    public static Material material(Column c,int y){
        if(y<0||y>TOP)return null;
        Material m=skull(c,y);if(m!=null)return m;
        m=bridge(c,y,false);if(m!=null)return m;
        m=bridge(c,y,true);if(m!=null)return m;
        m=gallery(c,y,LOWER_PALACE);if(m!=null)return m;
        m=gallery(c,y,UPPER_PALACE);if(m!=null)return m;
        if(Math.abs(c.tx)<=3&&c.tz*Integer.signum(c.z)==17){
            if(y==0)return c.z>0?Material.STEP_NORTH:Material.STEP_SOUTH;
            if(y<=3)return Material.AIR;
        }
        m=tower(c,y);if(m!=null)return m;
        m=spire(c,y);if(m!=null)return m;
        return palace(c,y);
    }
    private KoscheiCastlePlan(){}
}
