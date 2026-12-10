package org.slavicmyths.world.structures.koschei;

/** Versioned, dimension-independent, block-scale blueprint. No world access. */
public final class KoscheiCastlePlan {
    public static final int VERSION=3, RADIUS=118, TOP=168;
    public static final int TOWER_CENTER=100, TOWER_FLOORS=8, TOWER_FLOOR_HEIGHT=10;
    public static final int LOWER_TOWER=20, UPPER_TOWER=50, LOWER_PALACE=44, UPPER_PALACE=74;
    public static final int ARENA_Y=104;
    public enum Material {
        AIR, DARK, TILE, BLACK, BONE, IVORY, RED, RED_GLASS, LIGHT, REDSTONE,
        BOOKS, WOOD, CARPET, RAIL, LANTERN, CRIMSON, GLOW_GLASS, GOLD, TABLE, STEP_NORTH, STEP_SOUTH, STEP_WEST, STEP_EAST
    }
    public record Column(int x,int z,int ax,int az,int u,int diff,int tx,int tz,boolean tower,boolean bridge,boolean core,boolean gallery) {}
    private static boolean shape(int a,int b,int radius,int diagonal) {
        return a<=radius&&b<=radius&&a+b<=diagonal;
    }
    public static Column column(int x,int z) {
        int a=Math.abs(x),b=Math.abs(z),tx=x-(x<0?-TOWER_CENTER:TOWER_CENTER),tz=z-(z<0?-TOWER_CENTER:TOWER_CENTER);
        int u=Math.min(a,b),d=Math.abs(a-b);
        return new Column(x,z,a,b,u,d,tx,tz,tx*tx+tz*tz<=18*18,
            u>=35&&u<=95&&d<=5,shape(a,b,42,74),shape(a,b,47,83));
    }
    public static boolean active(Column c) {
        return c.tower||c.bridge||c.gallery||skullColumn(c)||spireColumn(c)||royalBalconyColumn(c)||facadeColumn(c)||wingPassageColumn(c);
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
        // The extra landing ends at the tower interior; never erase internal stair flights.
        int inner=upper?9:10;
        if(c.u>90&&c.tx*c.tx+c.tz*c.tz<=inner*inner)return null;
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
    private static boolean circle(int x,int z,int radius){return x*x+z*z<=radius*radius;}
    private static boolean pointed(int offset,int height,int width,int tall){
        return height>=2&&height<=tall&&offset<=Math.min(width,Math.max(0,(tall-height+1)/2));
    }
    private static Material tower(Column c,int y) {
        if(!c.tower||y<0)return null;
        int a=Math.abs(c.tx),b=Math.abs(c.tz),rr=c.tx*c.tx+c.tz*c.tz;
        int radius=y<=20?16:y<=50?12:y<=80?11:0;
        int f=y%10, floor=y-f;
        // Walkable rings, with overhanging stepped roofs at the changes of silhouette.
        if(y==20||y==50||y==80){
            int outer=y==20?17:y==50?15:13;
            if(rr<=outer*outer){
                if(stairHole(c.tx,c.tz,y,0,10,-7,-3,7))return Material.AIR;
                return rr>(outer-1)*(outer-1)?Material.BONE:(a+b)%7==0?Material.CRIMSON:Material.TILE;
            }
        }
        for(int level:new int[]{20,50,80}){
            int outer=level==20?17:level==50?15:13;
            if(y==level+1&&rr<=outer*outer&&rr>(outer-1)*(outer-1))return Material.RAIL;
            if(y==level+2&&rr<=outer*outer&&rr>(outer-1)*(outer-1)&&(a<=1||b<=1||Math.abs(a-b)<=1))return Material.CRIMSON;
            if(level!=80&&y>=level+1&&y<=level+4&&rr<=(outer-1)*(outer-1)&&rr>(outer-3)*(outer-3)&&(a<=1||b<=1||Math.abs(a-b)<=1))return y==level+3?Material.CRIMSON:Material.BONE;
            if(y>=level+4&&y<=level+8&&level!=80){
                int r=outer-(y-level-4);
                if(rr<=r*r&&rr>(r-2)*(r-2)&&rr>=(radius+1)*(radius+1))
                    return y==level+4?Material.BONE:y==level+8?Material.CRIMSON:Material.RED;
            }
        }
        if(y<=80&&rr<=radius*radius){
            boolean inside=rr<=(radius-2)*(radius-2);
            if(f==0){
                if(stairHole(c.tx,c.tz,y,0,10,-7,-3,7))return Material.AIR;
                return inside&&a%5==0&&b%5==0?Material.CRIMSON:inside?Material.TILE:Material.BLACK;
            }
            boolean outward=c.tz*Integer.signum(c.z)>=radius-3;
            boolean door=(floor==0&&a<=3&&outward&&f<=6)
                ||((floor==20||floor==50)&&c.diff<=3&&c.u>=83&&c.u<=99&&f<=6);
            if(!inside){
                if(door)return Material.AIR;
                int axis=Math.min(a,b),diagonal=Math.abs(a-b);
                boolean rib=axis<=1||diagonal<=1;
                if(rib)return f==1||f==8?Material.BONE:Material.BLACK;
                int windowOffset=Math.min(Math.abs(axis-5),Math.abs(diagonal-5));
                if(pointed(windowOffset,f,2,8))return Material.GLOW_GLASS;
                if(f==8&&windowOffset<=3)return Material.BONE;
                if(f==2&&windowOffset==3)return Material.IVORY;
                return (a+b+y)%11==0?Material.BLACK:Material.DARK;
            }
            if(floor==0&&a<=3&&c.tz*Integer.signum(c.z)>=8&&f<=6)return Material.AIR;
            Material stairs=stair(c.tx,c.tz,y,0,10,-7,-3,7);
            if(stairs!=null)return stairs;
            // Keep the entire alternating stair lane and its turnaround free of furniture.
            if(c.tx>=-9&&c.tx<=5&&c.tz>=-4&&c.tz<=4)return Material.AIR;
            if(a%4==0&&b%4==0&&(f==8||f==9))return f==8?Material.CRIMSON:Material.BONE;
            if(f<=4&&c.tz<=-(radius-4)&&a<=radius-6&&a%4!=3)return floor%30==0?Material.WOOD:Material.BOOKS;
            if(f==1&&c.tx>=6&&c.tx<=8&&Math.abs(c.tz)<=2)return Material.TABLE;
            if(f==2&&c.tx==7&&c.tz==0)return Material.CRIMSON;
            if(f==1&&a<=2&&b<=2&&floor>0)return Material.CARPET;
            if(f==1&&a>=radius-5&&a<=radius-3&&b==0)return Material.STEP_EAST;
            return Material.AIR;
        }
        // Tall tent roof with bone ribs and a pronounced red crown, rather than a flat pyramid.
        if(y>=81&&y<=105){
            int t=y-81,r=Math.max(1,13-(t*12/24));
            if(rr<=r*r&&rr>=(Math.max(0,r-2)*Math.max(0,r-2))){
                if(t%7==0||a<=1||b<=1)return Material.BONE;
                return t%5==0?Material.CRIMSON:Material.RED;
            }
        }
        if(y>=106&&y<=108&&a<=1&&b<=1)return Material.CRIMSON;
        return null;
    }
    private static final int WING_CENTER=32,WING_RADIUS=7;
    private static boolean spireColumn(Column c) {
        return circle(c.ax-WING_CENTER,c.az-WING_CENTER,WING_RADIUS+1);
    }
    private static boolean wingPassageColumn(Column c){
        return c.u>=19&&c.u<=32&&c.diff<=3;
    }
    private static boolean wingDoor(Column c){
        return c.ax<=WING_CENTER&&c.az<=WING_CENTER&&c.diff<=3;
    }
    /** Each of the four corner turrets is a continuous wing from the suspended
     * lower palace, with seven occupied landings and inward-facing doors.
     * Its upper levels are connected to the main stair hall at every floor. */
    private static Material spire(Column c,int y) {
        if(!spireColumn(c)||y<36||y>160)return null;
        int a=Math.abs(c.ax-WING_CENTER),b=Math.abs(c.az-WING_CENTER),rr=a*a+b*b;
        if(y<44){
            int r= Math.min(WING_RADIUS,Math.max(1,y-36));
            if(rr<=r*r)return y==43?Material.BONE:Material.DARK;
            return null;
        }
        if(y<=144){
            if(rr>WING_RADIUS*WING_RADIUS)return null;
            int floor=44+(y-44)/15*15,f=y-floor;
            if(f==0)return rr>=36?Material.BONE:Material.TILE;
            if(wingDoor(c)&&f<=6)return Material.AIR;
            if(rr>25){
                if(f==14)return Material.BLACK;
                if((a<=1||b<=1)&&f>=3&&f<=10)return f==10?Material.BONE:Material.GLOW_GLASS;
                if(a==b||a==0||b==0)return f==1||f==12?Material.BONE:Material.BLACK;
                return Material.DARK;
            }
            if(f==1&&a<=1&&b<=1)return Material.CARPET;
            if(f<=3&&b>=3&&a<=2&&!wingDoor(c))return floor%30==14?Material.BOOKS:Material.WOOD;
            if(f==1&&a==3&&b==0)return Material.CRIMSON;
            if(f==8&&a==0&&b==0)return Material.CRIMSON;
            if(f>=9&&f<=14&&a==0&&b==0)return Material.BONE;
            return Material.AIR;
        }
        if(y==145&&rr<=64)return Material.BLACK;
        if(y>=146&&y<=157){
            int r=Math.max(1,8-(y-146)*2/3);
            // Solid stepped roof joins every layer; no holes between successive radii.
            if(rr<=r*r)return a<=1||b<=1||a==b?Material.BONE:Material.RED;
        }
        if(y>=158&&rr<=1)return Material.CRIMSON;
        return null;
    }
    private static Material wingPassage(Column c,int y){
        if(!wingPassageColumn(c)||y<44||y>140)return null;
        int f=(y-44)%15;
        if(f==0)return c.diff==3?Material.BONE:Material.TILE;
        if(f>=1&&f<=6&&c.diff<=2)return Material.AIR;
        if(f>=1&&f<=5&&c.diff==3)return f==3?Material.GLOW_GLASS:Material.BLACK;
        if(f==7)return Material.DARK;
        if(f==8&&c.diff==3&&c.u%5==0)return Material.CRIMSON;
        return null;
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
                return switch(s){case 'B'->Material.BONE;case 'I'->Material.IVORY;default->(row==4||row==5)&&z==-44?Material.CRIMSON:Material.BLACK;};
        }
        int a=Math.abs(x);
        if(a>=8&&a<=18&&y>=100&&y<=115){
            int target=100+(a-8)*3/2;
            if(Math.abs(y-target)<=1&&z>=-45)return y==target+1?Material.IVORY:Material.BONE;
        }
        return null;
    }
    // Radius is constant between two floors. The horizontal slab at the
    // change of profile covers both adjacent stories, including their walls.
    public static int palaceRadius(int y){
        if(y<59)return 42;
        if(y<74)return 40;
        if(y<89)return 42;
        if(y<104)return 39;
        if(y<119)return 38;
        if(y<134)return 33;
        return 30;
    }
    private static boolean palaceShape(Column c,int radius,int inset){
        int r=radius-inset;
        // The large axial transepts project beyond narrower diagonal wings.
        return shape(c.ax,c.az,r,r*7/4)
            ||(Math.min(c.ax,c.az)<=9-inset&&Math.max(c.ax,c.az)<=Math.min(42,r+3));
    }
    private static boolean royalBalconyColumn(Column c){
        return c.ax<=12&&c.az>=37&&c.az<=49;
    }
    private static Material royalBalcony(Column c,int y){
        if(!royalBalconyColumn(c)||c.az<39)return null;
        if(y==ARENA_Y)return c.az==49||c.ax==12?Material.BONE:Material.TILE;
        if(y>=ARENA_Y-3&&y<ARENA_Y&&c.az<=46-(ARENA_Y-y))return Material.DARK;
        if(y==ARENA_Y+1&&(c.az==49||c.ax==12))return Material.RAIL;
        if(y==ARENA_Y+2&&(c.az==49||c.ax==12)&&c.ax%6==0)return Material.CRIMSON;
        if(y>ARENA_Y&&y<=ARENA_Y+4&&(!palaceShape(c,palaceRadius(y),0)||c.ax<=5))return Material.AIR;
        return null;
    }
    private static boolean stairZone(Column c){
        return c.x>=-13&&c.x<=7&&c.z>=17&&c.z<=27;
    }
    private static Material furnishing(Column c,int y,int floor,int radius){
        int f=y-floor,a=c.ax,b=c.az;
        if(stairZone(c))return Material.AIR;
        if(floor==ARENA_Y){
            // Central throne on a three-step red dais, with a clear combat floor.
            if(c.z>=-26&&c.z<=-20&&a<=6){
                int h=c.z>=-21?1:c.z>=-23?2:3;
                if(f<=h)return f==h?Material.CRIMSON:Material.BLACK;
                if(c.z==-26&&a<=3&&f<=11)return a==3||f==11?Material.BONE:Material.RED;
                if(c.z==-25&&a<=2&&f==4)return Material.RED;
                if(c.z==-24&&a==3&&f<=6)return Material.IVORY;
            }
            if(f==1&&a<=3&&c.z>-20&&c.z<16)return Material.CARPET;
            if(f==1&&a==15&&b==18)return Material.CRIMSON;
            if(f>=1&&f<=10&&a==15&&b==18)return f==10?Material.CRIMSON:Material.BONE;
            return Material.AIR;
        }
        // Real partitions: four side chambers around a broad cross-shaped circulation hall.
        if((a==13&&b>=13&&palaceShape(c,radius,3)||b==13&&a>=13&&palaceShape(c,radius,3))){
            int q=a==13?b:a;
            if(q>=18&&q<=22&&f<=6)return Material.AIR;
            if(q>=18&&q<=22&&f==7)return Material.BONE;
            if(f==14||floor==134&&f==10)return Material.BLACK;
            if(f==10&&q%6==0)return Material.CRIMSON;
            return f==1?Material.BLACK:Material.DARK;
        }
        if(f<=4&&a>=radius-7&&a<=radius-5&&b>=17&&b<=radius-7&&b%5!=0)
            return floor%30==14?Material.BOOKS:Material.WOOD;
        int room=(c.x>0?1:0)+(c.z>0?2:0),theme=(room+(floor-44)/15)%4;
        if(a>=17&&b>=17&&a<=radius-6&&b<=radius-6){
            // Distinct rooms: archives, ceremonial council, reliquary, magical study.
            if(theme==0&&f<=4&&(a==19||a==25)&&b%6!=0)return Material.BOOKS;
            if(theme==1&&f==1&&a>=19&&a<=23&&b>=21&&b<=28)return Material.TABLE;
            if(theme==1&&f==1&&(a==17||a==25)&&b>=21&&b<=28&&b%2==1)return a==17?(c.x>0?Material.STEP_EAST:Material.STEP_WEST):(c.x>0?Material.STEP_WEST:Material.STEP_EAST);
            if(theme==1&&f==2&&a==21&&b%4==0)return Material.CRIMSON;
            if(theme==2&&a>=20&&a<=24&&b>=20&&b<=24&&f==1)return Material.BLACK;
            if(theme==2&&a==22&&b==22&&f<=4)return f==4?Material.CRIMSON:Material.BONE;
            if(theme==2&&a==b&&(a==18||a==27)&&f<=6)return f==6?Material.CRIMSON:Material.BONE;
            if(theme==3&&f==1&&a>=19&&a<=23&&b>=24&&b<=26)return Material.TABLE;
            if(theme==3&&f==2&&a==21&&b==25)return Material.CRIMSON;
            if(theme==3&&f<=3&&b==18&&a%4!=3)return Material.BOOKS;
        }
        if(f==1&&a<=3&&b<=radius-5)return Material.CARPET;
        if(f==1&&a==18&&b==18)return Material.STEP_EAST;
        return Material.AIR;
    }
    private static boolean facadeColumn(Column c){
        return c.ax<=16&&c.az>=38&&c.az<=47;
    }
    /** Projecting central portal composition, continuous from the upper
     * entrance to a stepped gable. No disconnected facade pieces. */
    private static Material facade(Column c,int y){
        if(!facadeColumn(c)||y<80||y>125)return null;
        int a=c.ax,b=c.az;
        int width=y<=106?13:Math.max(1,13-(y-106)/2);
        if(a>width||b>45)return null;
        // The royal balcony door remains traversable on both facades.
        if(y>ARENA_Y&&y<=ARENA_Y+5&&a<=5)return Material.AIR;
        if(b<40)return null;
        if(y==80)return Material.BLACK;
        if(y>=107&&a>=width-1)return y%3==0?Material.BONE:Material.BLACK;
        if(a>=width-1)return a==width?Material.BONE:Material.DARK;
        if(a==width-3&&(y%6==0||y==81))return Material.CRIMSON;
        if(y<=103&&a<=8&&b>=42){
            int half=y>=96?Math.max(1,8-(y-96)):8;
            if(a>half)return a==half+1?Material.BONE:Material.DARK;
            if(a<=1||a==half)return Material.BONE;
            return Material.GLOW_GLASS;
        }
        if(y>=110&&a<=2&&b>=43)return Material.CRIMSON;
        if(y<=103&&a>=10&&b>=43)return Material.RED;
        return Material.DARK;
    }
    /** Stone ribs and recessed fixtures in the circulation halls. The central
     * arena remains open, and every stair/door clearance takes precedence. */
    private static Material hallRibs(Column c,int y,int floor){
        if(floor==ARENA_Y||floor==134)return null;
        int f=y-floor,a=c.ax,b=c.az;
        int cross=-1;
        if(b%12==6&&a<=11)cross=a;
        if(a%12==6&&b<=11)cross=b;
        if(cross<0)return null;
        int ribY=14-Math.max(0,cross-4)/2;
        if(f==ribY||f==ribY-1){
            if(f==ribY&&cross%4==0)return Material.BONE;
            return f==ribY-1&&cross==6?Material.CRIMSON:Material.DARK;
        }
        if(cross==11&&f>=1&&f<=ribY)return f==1||f==ribY-2?Material.BONE:Material.BLACK;
        return null;
    }
    /** Small solid architectural finials, not inaccessible hollow towers.
     * Each stands directly on the sealed top-story cap. */
    private static Material roofCrown(Column c,int y){
        if(y<145||y>166)return null;
        int dx=Math.abs(c.ax-16),dz=Math.abs(c.az-16);
        int r=y<153?3:y<160?2:y<164?1:0;
        if(dx+dz>r)return null;
        if(y==145||y==153||y==160||dx+dz==r&&y%4==0)return Material.BONE;
        if(y>=164)return Material.CRIMSON;
        return dx+dz==r?Material.RED:Material.BLACK;
    }
    private static Material palace(Column c,int y) {
        if(!c.core||y<22)return null;
        int a=c.ax,b=c.az;
        if(y<44){
            int d=Math.min(22,Math.max(a,b)/2+(a+b)/12);
            if(y>=22+d){
                if(y==22+d&&((a+b)%9==0||a<=1||b<=1))return Material.CRIMSON;
                return y>=42?Material.BLACK:(y==22+d?Material.TILE:Material.DARK);
            }
            return null;
        }
        int radius=palaceRadius(y);
        boolean shape=palaceShape(c,radius,0),inside=palaceShape(c,radius,3);
        if(y<=144){
            int floor=44+(y-44)/15*15;
            int f=y-floor;
            boolean previous=palaceShape(c,palaceRadius(Math.max(44,floor-1)),0);
            if(f==0){
                if(!shape&&!previous)return null;
                if(stairHole(c.x,c.z,y,44,15,-11,19,6))return Material.AIR;
                if(inside&&a%6==0&&b%6==0)return Material.CRIMSON;
                return inside?Material.TILE:Material.BLACK;
            }
            if(!shape){
                // Walkable terrace on the exposed portion of the previous story.
                if(previous&&f==1&&(!palaceShape(c,palaceRadius(floor-1),1)))return Material.RAIL;
                if(previous&&f==2&&!palaceShape(c,palaceRadius(floor-1),1)&&(a+b)%7==0)return Material.CRIMSON;
                return null;
            }
            boolean gate=(atEntrance(y,44)||atEntrance(y,74))&&((c.diff<=4&&c.u>=32)||a<=5&&b>=36);
            if(atEntrance(y,ARENA_Y)&&a<=5&&b>=34)gate=true;
            if(!inside){
                if(gate)return Material.AIR;
                int cross=Math.min(a,b);
                // Huge pointed central window, smaller side arches and projecting dark buttresses.
                boolean central=a<=9&&b>=radius-2;
                if(central&&y>=81&&y<=103){
                    if(a>=8||y>=101&&a>=Math.max(1,104-y))return Material.BONE;
                    return Material.GLOW_GLASS;
                }
                int window=Math.min(Math.abs(cross-8),Math.min(Math.abs(cross-21),Math.abs(cross-32)));
                int height=window==Math.abs(cross-21)?12:10;
                if(pointed(window,f,3,height))return Material.GLOW_GLASS;
                if(pointed(Math.max(0,window-1),f,3,height+1)&&window>=3)return Material.BONE;
                if(cross==0||cross==13||cross==27||a==b)
                    return f==1||f>=12?Material.BONE:Material.BLACK;
                if(f==14||floor==134&&f==10)return cross%7==0?Material.CRIMSON:Material.BLACK;
                return (a+b+y)%11==0?Material.BLACK:Material.DARK;
            }
            Material stairs=stair(c.x,c.z,y,44,15,-11,19,6);
            if(stairs!=null)return stairs;
            if(stairZone(c))return Material.AIR;
            Material rib=hallRibs(c,y,floor);
            if(rib!=null)return rib;
            // Small ceiling insets outside the central aisles.
            if(a%14==7&&b%14==7&&floor!=134&&(f==13||f==14))return f==13?Material.CRIMSON:Material.BONE;
            if(f==14||floor==134&&f==10){
                if(a==13||b==13||a==0||b==0)return Material.BLACK;
            }
            return furnishing(c,y,floor,radius);
        }
        // Multi-tiered steep royal roof: folded ridges and crown-like points.
        if(y==145&&palaceShape(c,palaceRadius(144),0))return Material.BLACK;
        Material crown=roofCrown(c,y);if(crown!=null)return crown;
        if(y>=146&&y<=163){
            int t=y-146,r=Math.max(3,30-t*3/2);
            if(shape(a,b,r,r*7/4)){
                if(t==0||!shape(a,b,Math.max(0,r-3),Math.max(0,r*7/4-5)))
                    return a<=1||b<=1||a==b||t%7==0?Material.BONE:t%4==0?Material.CRIMSON:Material.RED;
                return Material.AIR;
            }
        }
        if(y>=164&&y<=TOP&&a<=1&&b<=1)return Material.CRIMSON;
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
        m=royalBalcony(c,y);if(m!=null)return m;
        if(Math.abs(c.tx)<=3&&c.tz*Integer.signum(c.z)==17){
            if(y==0)return c.z>0?Material.STEP_NORTH:Material.STEP_SOUTH;
            if(y<=3)return Material.AIR;
        }
        m=tower(c,y);if(m!=null)return m;
        m=wingPassage(c,y);if(m!=null)return m;
        m=spire(c,y);if(m!=null)return m;
        m=facade(c,y);if(m!=null)return m;
        return palace(c,y);
    }
    private KoscheiCastlePlan(){}
}
