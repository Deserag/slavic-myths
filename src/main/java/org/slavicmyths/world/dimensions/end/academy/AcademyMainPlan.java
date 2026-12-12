package org.slavicmyths.world.dimensions.end.academy;

import java.util.ArrayList;
import java.util.List;

/** V3. Central nave, four independent inhabited towers and recessed academic wings.
 * A single voxel query is shared by the preview renderer and geometry tests. */
public final class AcademyMainPlan implements AcademyVoxelPlan {
    public static final int VERSION=5,RX=100,RZ=75,BOTTOM=AcademyUndergroundPlan.BOTTOM,TOP=104,FLOORS=5,STOREY=10;
    public enum Material {
        ROCK,LAND,BRICK,TRIM,COLUMN,ROOF,GLASS,FLOOR,WOOD,BOOKS,LECTERN,BARREL,BOARD,
        STAIR_SOUTH,STAIR_NORTH,FENCE,CRYSTAL,MULLION,DOOR_NORTH_LOWER,DOOR_NORTH_UPPER,DOOR_SOUTH_LOWER,DOOR_SOUTH_UPPER,
        CANDLE_LIGHT,SOUL_LIGHT,UNLIT_CANDLE,CHAIN,CAULDRON,BREWING,ENCHANT,AMETHYST,IRON_BARS,BRASS,CHISELED,
        STAIR_EAST,STAIR_WEST,TUFF,ROOF_TEAL,WINDOW_AMBER,WINDOW_VIOLET,TILE,DARK_TILE,BEAM,
        TABLE,CHAIR_N,CHAIR_S,CHAIR_E,CHAIR_W,BENCH_N,BENCH_S,CABINET,CRATE,WARDROBE_N_LOWER,WARDROBE_N_UPPER,
        WARDROBE_S_LOWER,WARDROBE_S_UPPER,BOOK_CASE,SOUL_WALL_N,SOUL_WALL_S, ARCANE_CORE,ARCANE_TIP_UP,ARCANE_TIP_DOWN,ARCANE_ORRERY,ARCANE_BOOKS,ARCANE_DIAGRAM,ARCANE_LAMP,ROOM_SIGN_N,ROOM_SIGN_S,PURPLE_RUNE,STONE_RIB,BANNER,TARGET,WEAPON_RACK_N,WEAPON_RACK_S,DUMMY_N_LOWER,DUMMY_N_UPPER,DUMMY_S_LOWER,DUMMY_S_UPPER,ANVIL,SMITHING,LIBRARY_SHELF_X,LIBRARY_SHELF_Z,LIBRARY_CASE,LIBRARY_ATLAS,BED_N_FOOT,BED_N_HEAD,BED_S_FOOT,BED_S_HEAD,FURNACE,MOSS_PLANTER,POTTED_FERN,POTTED_WARPED_ROOTS,POTTED_CRIMSON_ROOTS,POTTED_ALLIUM,POTTED_AZURE_BLUET,WATER,WINDOW_GREEN,WINDOW_LIGHT,MAGMA,BLUE_ICE,MECH_ENERGY_CORE,MECH_CONDUIT,MECH_ENERGY_CELL,MECH_ACTIVATOR,MECH_SEAL,MECH_ANCHOR,MECH_PORTAL,MECH_ELEMENT_ALTAR,MECH_RUNE_DESK,MECH_CULTIVATOR,MECH_REACTOR,MECH_CONTAINMENT,MECH_ABSORBER,MECH_FAULT_CONDUIT,MECH_FAULT_REACTOR
    }
    public record Room(int floor,int side,int bay,int half,int x0,int x1,int z0,int z1,String use){}
    public record Tower(int x,int z,int levels,int roofTop){}
    public static final List<Tower> TOWERS=List.of(new Tower(-64,34,8,102),new Tower(64,34,8,102),new Tower(-64,-34,7,90),new Tower(64,-34,7,90));
    private final long seed;
    private final AcademyUndergroundPlan underground;
    private final List<Room> rooms;
    public AcademyMainPlan(long seed){
        this.seed=seed;underground=new AcademyUndergroundPlan(seed^0x581D06L);var list=new ArrayList<Room>();
        for(int f=0;f<FLOORS;f++)for(int s:new int[]{-1,1})for(int b=0;b<2;b++)for(int h:new int[]{-1,1}){
            int a=24+b*15,c=a+15;
            list.add(new Room(f,s,b,h,s>0?a:-c,s>0?c:-a,h<0?-28:4,h<0?-4:28,use(f,s,b,h)));
        }
        rooms=List.copyOf(list);
    }
    private static String use(int f,int s,int b,int h){return switch(f){
        case 0 -> b==0?(h>0?"reception":"registrar"):(s==h?"cloakroom":"guard");
        case 1 -> b==0?"lecture":s==h?"seminar":"history";
        case 2 -> b==0?(s==h?"research":"alchemy"):(h>0?(s>0?"practice":"library"):s<0?"runes":"enchantment");
        case 3 -> b==0?(h>0?"faculty":"office"):(s==h?"maps":"consultation");
        default -> b==0?(h>0?"council":"meeting"):(s==h?"rector":"archive");
    };}
    public List<Room> rooms(){return rooms;}
    public String roomName(int x,int y,int z){
        if(y<0&&underground.contains(x,y,z))return underground.roomName(x,y,z);
        int ax=Math.abs(x),f=y/10,b=Math.min(1,(ax-24)/15);
        if(f==5)return "Верхняя мастерская";
        return switch(use(f,x<0?-1:1,b,z<0?-1:1)){
            case "reception" -> "Приёмная";case "registrar" -> "Канцелярия";case "cloakroom" -> "Гардероб";
            case "guard" -> "Караульная";case "lecture" -> "Лекционный зал";case "seminar" -> "Семинарская";
            case "history" -> "История магии";case "research" -> "Исследования";case "runes" -> "Кафедра рун";
            case "alchemy" -> "Алхимия";case "practice" -> "Практикум";case "enchantment" -> "Зачарование";
            case "faculty" -> "Преподаватели";case "office" -> "Кабинет магистра";case "maps" -> "Картография";
            case "library" -> "Учебная библиотека";case "consultation" -> "Консультации";case "council" -> "Зал совета";case "meeting" -> "Зал собраний";
            case "rector" -> "Ректорат";case "archive" -> "Архив";default -> "Академия";
        };
    }
    private int hash(int x,int y,int z){long n=seed+x*341873128712L+z*132897987541L+y*42317861L;n=(n^(n>>>33))*0xff51afd7ed558ccdL;return (int)(n^(n>>>33));}
    private static boolean between(int a,int lo,int hi){return a>=lo&&a<=hi;}
    private static int oct(int x,int z){int a=Math.abs(x),b=Math.abs(z);return Math.max(Math.max(a,b),(a+b+2)/2);}
    private static boolean towerFoot(int dx,int dz,int r){return Math.abs(dx)<=r&&Math.abs(dz)<=r&&Math.abs(dx)+Math.abs(dz)<=r+6;}
    private static boolean body(int x,int z){int a=Math.abs(x),b=Math.abs(z);return (a<=23&&b<=44)||(a<=70&&b<=28);}
    private static boolean occupied(int x,int z){
        if(body(x,z))return true;
        for(var t:TOWERS)if(towerFoot(x-t.x,z-t.z,12))return true;
        return false;
    }
    public int islandBottom(int x,int z){
        double r=Math.sqrt(x*x/10000.0+z*z/5625.0),edge=1+.025*Math.sin(Math.atan2(z,x)*7)+.018*Math.cos(Math.atan2(z,x)*11);
        int natural=occupied(x,z)?-12-(int)(30*Math.max(0,1-r)):r<=edge?-3-(int)(38*Math.pow(Math.max(0,1-r/edge),.72)):1;
        return underground.foundationBottom(x,z,natural);
    }
    private static Material door(int z,int l){return z>0?(l==1?Material.DOOR_SOUTH_LOWER:Material.DOOR_SOUTH_UPPER):(l==1?Material.DOOR_NORTH_LOWER:Material.DOOR_NORTH_UPPER);}
    private static Material chair(int z){return z>0?Material.CHAIR_S:Material.CHAIR_N;}
    private static Material seatSide(int x,int u){return (u<7)==(x>0)?Material.CHAIR_E:Material.CHAIR_W;}
    private static Material floor(int x,int z){
        int a=Math.abs(x),q=Math.abs(z);
        if(a%10==0||q%10==0)return Material.TRIM;
        if((a+q)%10==5&&a%5==0)return Material.CHISELED;
        return ((a/5+q/5)&1)==0?Material.FLOOR:Material.DARK_TILE;
    }
    private Material masonry(int x,int y,int z){
        int l=Math.floorMod(y,10);
        if(l==0||l==9)return Material.TRIM;
        if(l==1)return Material.TUFF;
        return Math.floorMod(hash(x,y,z),71)==0?Material.CHISELED:Material.BRICK;
    }
    private static Material window(int d,int l){
        int w=Math.abs(d);
        if(l>=3&&l<=7&&w<=(l==7?0:l==6?1:2))return w==0&&l<=5?Material.MULLION:l==3?Material.WINDOW_AMBER:Material.GLASS;
        if(l>=2&&l<=8&&w<=3&&w>=(l==8?0:l==7?1:l==6?2:3))return Material.TUFF;
        return null;
    }
    /** Alternating parallel stair lanes. A flat landing joins both lanes at each storey. */
    private static boolean lane(int x,int z,int f){return between(x,f%2==0?-5:2,f%2==0?-3:4)&&between(z,-5,4);}
    private static int step(int z,int f){return f%2==0?z+6:5-z;}
    private static boolean stairAir(int x,int y,int z,int levels){
        for(int f=0;f<levels;f++)if(lane(x,z,f)){
            int a=f*10+step(z,f);if(y>a&&y<=a+3)return true;
        }
        return false;
    }
    private static Material stair(int x,int y,int z,int levels){
        for(int f=0;f<levels;f++)if(lane(x,z,f)){
            int at=f*10+step(z,f);
            if(y==at)return f%2==0?Material.STAIR_SOUTH:Material.STAIR_NORTH;
            if(y==at-1&&y%10!=0)return Material.TRIM;
        }
        return null;
    }
    private Material tower(Tower t,int x,int y,int z){
        int dx=x-t.x,dz=z-t.z,a=Math.abs(dx),q=Math.abs(dz),roof=t.levels*10;
        if(!towerFoot(dx,dz,12))return null;
        if(y<0)return null;
        if(y<=roof){
            boolean core=towerFoot(dx,dz,10),wall=core&&!towerFoot(dx,dz,9);
            int l=y%10;
            if(!core){
                if(y<50&&l>=1&&l<=4&&a<=3&&dz*Integer.signum(t.z)<=-10)return null;
                if(y<=roof&&((a>=10&&q<=2)||(q>=10&&a<=2)||(a==q&&a>=7))){
                    int reach=y<20?12:y<roof-10?11:10;
                    if(a<=reach&&q<=reach)return l==0||l==9?Material.TRIM:Material.TUFF;
                }
                if(y>0&&(l==0||l==9)&&towerFoot(dx,dz,11))return Material.TRIM;
                return null;
            }
            if(wall){
                // Passage on the inward face at every floor below the wing roof.
                if(dz==-Integer.signum(t.z)*10&&a<=2&&y<50&&l>=1&&l<=4)return null;
                if((a==10&&q<=3||q==10&&a<=3)&&l>=3&&l<=7){var m=window(a==10?dz:dx,l);if(m!=null)return m;}
                if(a+q>=15||a==10&&q==4||q==10&&a==4)return l==0||l==9?Material.TRIM:Material.TUFF;
                return masonry(x,y,z);
            }
            var st=stair(dx,y,dz,t.levels);if(st!=null)return st;
            if(stairAir(dx,y,dz,t.levels))return null;
            if(l==0)return floor(dx,dz);
            if(l==9&&(a==8||q==8))return Material.BEAM;
            // Keep the entire central aisle and both stair landings empty.
            if(a<=5||between(dz,-6,5))return null;
            if(l==1&&a==7&&q==7)return Material.TABLE;
            if(l==1&&a==6&&q==7)return dx>0?Material.CHAIR_E:Material.CHAIR_W;
            if(l==2&&a==7&&q==7)return Material.CANDLE_LIGHT;
            if(l<=3&&a==8&&q==6)return Material.BOOK_CASE;
            return null;
        }
        if(y>t.roofTop)return null;
        int h=y-roof;
        // Projecting octagonal crown rests on the full final floor, then narrows continuously.
        int radius=Math.max(0,11-(h+1)/2);
        if(h<=3){
            if(towerFoot(dx,dz,11)&&!towerFoot(dx,dz,9))return h==1?Material.TRIM:h==3?Material.TUFF:Material.BRICK;
            if(h==3&&towerFoot(dx,dz,11))return Material.ROOF_TEAL;
            return null;
        }
        if(radius==0)return dx==0&&dz==0?(y==t.roofTop?Material.BRASS:Material.ROOF_TEAL):null;
        if(!towerFoot(dx,dz,radius))return null;
        if(!towerFoot(dx,dz,radius-1)||h%2==0)return h%6==0?Material.TRIM:Material.ROOF_TEAL;
        return null;
    }
    private boolean towerCoreOrDetail(Tower t,int x,int z){return towerFoot(x-t.x,z-t.z,12);}
    public Material material(int x,int y,int z){
        int ax=Math.abs(x),az=Math.abs(z);
        if(ax>RX||az>RZ||y<BOTTOM||y>TOP)return null;
        if(underground.surfaceOverride(x,y,z))return underground.surface(x,y,z);
        if(y<0){if(underground.contains(x,y,z))return underground.material(x,y,z);if(y<islandBottom(x,z))return null;return y==-1?Material.ROCK:Math.floorMod(hash(x,y,z),17)==0?Material.BRICK:Material.ROCK;}
        if(y==0&&islandBottom(x,z)<=0){
            if(occupied(x,z))return floor(x,z);
            return ax<=12&&z>=44||az<=30&&ax<=76?Material.TILE:Material.LAND;
        }
        // Towers are built from the island upward, not suspended on the cornice.
        for(var t:TOWERS)if(towerCoreOrDetail(t,x,z)){
            Material m=tower(t,x,y,z);
            if(m!=null)return m;
            if(towerFoot(x-t.x,z-t.z,10)&&y<=t.levels*10)return null;
        }
        // Broad entrance staircase and two-level archway, framed by carved columns.
        if(z>=45&&z<=51&&ax<=14&&y<=23){
            int inner=15-ax/2,peak=23-ax/2;
            if(ax>=11&&ax<=13&&y<peak)return y%5==0?Material.TRIM:Material.TUFF;
            if(ax<=10&&(y==inner+1||y==inner+2))return y==inner+2?Material.TRIM:Material.TUFF;
            if(y==peak||y==peak-1)return z==45||z==51?Material.TRIM:Material.ROOF_TEAL;
            if((z==45||z==51)&&ax<=13&&y>inner+2&&y<peak-1)return Material.BRICK;
        }
        if(z==45&&ax>=14&&ax<=16&&y>=24&&y<=35)return Material.BANNER;
        if(z==45&&ax>=14&&ax<=16&&y==36)return Material.BRASS;
        if(ax>=19&&ax<=21&&az>=45&&az<=49&&y<=60){
            int reach=y<18?5:y<38?4:y<54?3:2;
            if(az<=44+reach)return y%10==0||y==54?Material.TRIM:Material.TUFF;
        }
        // Deep, tapered buttresses on the wings; intermediate cornices are deliberately discontinuous.
        if(ax>=24&&ax<=53&&az>=29&&az<=33&&y<=52){
            int d=(ax-24)%15,reach=y<15?5:y<34?4:y<47?3:1;
            if((d<=1||d>=14)&&az<=28+reach)return y%10==0?Material.TRIM:Material.TUFF;
            if((y==10||y==30||y==50)&&az==29)return Material.TRIM;
            if(y>=44&&y<=52&&d==0&&az==30)return Material.ROOF_TEAL;
        }
        if(y==50&&ax<=12&&az<=12){
            int d=ax*ax+az*az;
            if(d>=96&&d<=130||d<=100&&(ax==az||ax==0||az==0))return Material.PURPLE_RUNE;
        }
        if(y==50&&ax<=70&&az<=29&&ax>=24)return floor(x,z);
        if(body(x,z)&&y<=50){
            if(ax<=23)return center(x,y,z);
            return wing(x,y,z);
        }
        if(y>=103&&y<=104&&x==0&&az==40)return y==104?Material.BRASS:Material.ROOF_TEAL;
        // Cathedral-like upper hall: tall enclosed nave, sloped teal roof, flying ribs and tracery.
        if(y>50&&ax<=24&&az<=40){
            int h=y-50,roof=52-ax;
            if(h>roof)return null;
            if(h>=roof-1)return (az%10==0||ax==0)?Material.TRIM:Material.ROOF_TEAL;
            if(ax==24||az==40){
                if(ax==24&&az<=3&&h<=5)return null;
                if(az==40){
                    int dy=h-27,r2=ax*ax+dy*dy;
                    if(r2<=100)return (ax==0||dy==0||Math.abs(ax)==Math.abs(dy))?Material.MULLION:r2>=73?Material.WINDOW_AMBER:Material.WINDOW_VIOLET;
                    if(r2<=130)return Material.TUFF;
                }
                if(ax==24&&h>=4&&h<=18){int d=Math.floorMod(z+40,16)-8;var m=window(d,(h+1)/2);if(m!=null)return m;}
                if((ax==24?az%10==0:ax%8==0))return Material.TUFF;
                return masonry(x,y,z);
            }
            if(ax>=18&&ax<=20&&az%10<=1&&h<=roof-2)return h%10==0||h==roof-2?Material.TRIM:ax==19?Material.COLUMN:Material.STONE_RIB;
            if(az%10==0&&h>=27&&h<=roof-2&&Math.abs(h-(49-ax))<=2)return Material.STONE_RIB;
            if(az%20==10&&ax==17&&h>=8&&h<=14)return Material.BANNER;
            if(ax==17&&az%20==10&&h==5)return Material.ARCANE_LAMP;
            if(ax==17&&az%20==10&&h==4)return Material.TRIM;
            if(h==1&&ax+az<=7&&Math.max(ax,az)<=5)return Material.TRIM;
            if(h==2&&ax+az<=5&&Math.max(ax,az)<=4)return Material.STONE_RIB;
            if(h==3&&ax+az<=3)return Material.CHISELED;
            if(h==5&&ax==0&&az==0)return Material.ARCANE_TIP_DOWN;
            if(h>=6&&h<=12){
                int radius=h==6||h==12?0:h==7||h==11?1:2;
                if(ax+az<=radius)return Material.ARCANE_CORE;
            }
            if(h==13&&ax==0&&az==0)return Material.ARCANE_TIP_UP;
            if(h>=7&&h<=10){
                int d=ax*ax+az*az;
                if(d>=30&&d<=43&&h==8+(x>0?1:0))return Material.BRASS;
                if(d>=64&&d<=83&&h==9+(z>0?1:0))return Material.BRASS;
            }
            if(h==1&&(z==-4||z==28)&&ax>=10&&ax<=12)return ax==10?Material.MECH_ACTIVATOR:ax==11?Material.MECH_CONDUIT:Material.MECH_ENERGY_CORE;
            if(h==1&&ax==5&&az==5)return Material.ARCANE_LAMP;
            if(h==1&&between(ax,11,15)&&az%10==5)return z>0?Material.BENCH_N:Material.BENCH_S;
            if(h==1&&ax==18&&az%20==10)return Material.SOUL_LIGHT;
            return null;
        }
        if(y>50&&ax>=25&&ax<=70&&az<=29)return attic(x,y,z);
        // A small number of courtyard lanterns on decorated plinths.
        if(y<=3&&ax==10&&z>=55&&z<=65&&z%10==5)return y==3?Material.SOUL_LIGHT:y==2?Material.CHISELED:Material.TRIM;
        return null;
    }
    private static int atticRoof(int ax,int az){
        int base=54+(29-az)/2;
        int center=ax<39?31:46,du=Math.abs(ax-center);
        return du<=6&&az>=17&&ax<=53?Math.max(base,68-du):base;
    }
    private Material attic(int x,int y,int z){
        int ax=Math.abs(x),az=Math.abs(z),h=y-50,roof=atticRoof(ax,az);
        if(y>roof)return null;
        if(y>=roof-1)return (ax%15==9||az==29)?Material.TRIM:Material.ROOF_TEAL;
        // Seal the exposed gable cheeks where a raised cross-roof meets a lower roof.
        if(ax>25&&roof-atticRoof(ax-1,az)>=3&&y>=atticRoof(ax-1,az)-1||
           ax<70&&roof-atticRoof(ax+1,az)>=3&&y>=atticRoof(ax+1,az)-1||
           az>0&&roof-atticRoof(ax,az-1)>=3&&y>=atticRoof(ax,az-1)-1)
            return y==roof-2?Material.TRIM:Material.BRICK;
        if(az==29||ax==70){
            int d=Math.abs(ax-(ax<39?31:46));
            if(az==29&&d<=2&&h>=4&&h<=10-d)return d==0?Material.MULLION:Material.GLASS;
            return h==1?Material.TUFF:Material.BRICK;
        }
        if(az==3&&ax<=54&&Math.floorMod(ax-24,15)==10&&h==3)return z>0?Material.ROOM_SIGN_N:Material.ROOM_SIGN_S;
        if(az==4&&ax<=54){
            int u=Math.floorMod(ax-24,15);
            if(u==7&&h<=2)return door(z,h);
            if(u>=6&&u<=8&&h==3)return Material.TUFF;
            return Material.BRICK;
        }
        if(az>=5&&ax<=54&&(ax==39||ax==54))return Material.BRICK;
        if(az<=3||ax>=55)return null;
        int u=Math.floorMod(ax-24,15),v=az-4;
        if(az>=27)return null;
        if(h<=4&&u==2&&between(v,7,18)&&v%6<=3)return Material.BOOK_CASE;
        if(h==1&&(u==5||u==10)&&between(v,8,18)&&v%5==3)return Material.TABLE;
        if(h==1&&(u==5||u==10)&&between(v,8,18)&&v%5==4)return chair(-z);
        if(h==2&&u==5&&v==13)return Material.ARCANE_ORRERY;
        if(h==2&&u==10&&v==13)return Material.ARCANE_BOOKS;
        if(h==1&&u==12&&v==20)return Material.ARCANE_LAMP;
        if(h==3&&u==7&&v==20)return Material.ARCANE_DIAGRAM;
        if(v==21&&between(u,4,10)&&h<=4)return h==4?Material.BEAM:Material.BRICK;
        return null;
    }
    private Material center(int x,int y,int z){
        int ax=Math.abs(x),az=Math.abs(z),l=y%10;
        boolean exterior=az==44||ax==23&&az>28;
        if(exterior){
            if(z==44&&ax<=8&&y<=15-ax/2)return null;
            if(z==44&&ax<=10&&y<=18&&y>=16-ax/2)return Material.TUFF;
            if(az==44&&ax<=9&&between(y,18,36)){
                int dy=y-27,r2=ax*ax+dy*dy;
                if(r2<=64)return (ax==0||dy==0||Math.abs(ax)==Math.abs(dy))?Material.MULLION:Material.GLASS;
                if(r2<=100)return Material.TUFF;
            }
            if(ax==23&&az>28){var m=window(Math.floorMod(z+44,14)-7,l);if(m!=null)return m;}
            if(az==44&&ax>=12&&ax<=18){var m=window(ax-15,l);if(m!=null)return m;}
            if(ax==20||ax==23)return l==0||l==9?Material.TRIM:Material.TUFF;
            return masonry(x,y,z);
        }
        // Internal stairs on both sides: same landing contract as the inhabited towers.
        int sx=ax-16;
        var st=stair(sx,y,z,5);if(ax>=11&&ax<=20&&st!=null)return st;
        if(ax>=11&&ax<=20&&stairAir(sx,y,z,5))return null;
        boolean nave=ax<=10&&between(z,-33,43);
        boolean bridge=az<=3;
        // Bundled nave piers also occupy the gallery cutouts at Y=10/20.
        if(y>0&&y<30&&ax>=13&&ax<=15&&Math.floorMod(z+40,12)<=1&&az>=10)
            return l==0||l==1||l==8||y>=28?Material.TRIM:ax==14?Material.COLUMN:Material.STONE_RIB;
        if(l==0){
            if(y>0&&y<30&&nave&&!bridge)return null;
            if(y>0&&y<30&&ax<=15&&z>=16&&z<=43)return null;
            return floor(x,z);
        }
        // Two-storey entrance and nave: columns and pointed transverse arch ribs, never solid partitions.
        if(y<30&&ax<=15){
            if(ax>=13&&ax<=15&&Math.floorMod(z+40,12)<=1)return y%10==1||y%10==8||y>=28?Material.TRIM:ax==14?Material.COLUMN:Material.STONE_RIB;
            if(y>=21&&y<=29&&Math.floorMod(z+40,12)==0&&ax<=13&&Math.abs(y-(29-ax/2))<=1)return Material.STONE_RIB;
            if(y==1&&ax>=5&&ax<=10&&z>=29&&z<=36&&az%6==0)return z>0?Material.BENCH_N:Material.BENCH_S;
            if(y==1&&ax>=5&&ax<=10&&z<=-20&&az%6==0)return Material.BENCH_S;
            if(y<=2&&ax<=4&&az<=4)return y==1?Material.CHISELED:ax<=2&&az<=2?Material.TRIM:null;
            if(y==4&&ax==0&&az==0)return Material.ARCANE_TIP_DOWN;
            if(y>=5&&y<=7&&ax+az<=(y==5||y==7?0:1))return Material.ARCANE_CORE;
            if(y==8&&ax==0&&az==0)return Material.ARCANE_TIP_UP;
            if(y==6&&ax*ax+az*az>=12&&ax*ax+az*az<=20)return Material.BRASS;
            if(y==1&&ax==12&&az%12==6)return Material.SOUL_LIGHT;
            if(y>=10&&l==1&&!bridge&&ax==11&&z<=15&&z>=-33)return Material.FENCE;
            if(y>=10&&l==1&&az==3&&ax<=10)return Material.FENCE;
            return null;
        }
        // Balcony edges, framed side recesses, service and reading alcoves.
        if(y<30&&l==1&&ax==16&&z>=16&&z<=43)return Material.FENCE;
        if(ax>=17&&az>=10){
            if(l<=3&&ax==21&&az%8<=4&&az<=38)return Material.BOOK_CASE;
            if(l==1&&ax==19&&az%12==6)return Material.TABLE;
            if(l==1&&ax==18&&az%12==6)return x>0?Material.CHAIR_E:Material.CHAIR_W;
            if(l==2&&ax==19&&az%24==6)return Material.CANDLE_LIGHT;
        }
        // Upper two storeys: two furnished galleries with a broad uninterrupted cross-axis.
        if(y>=30&&az>6){
            if(ax==12&&az%10==0)return l==1||l==9?Material.TRIM:Material.COLUMN;
            if(l>=7&&az%10==0&&ax<=12&&Math.abs(l-(9-ax/5))<=1)return Material.STONE_RIB;
            if(l==9&&az%10==0)return Material.BEAM;
            if(l==1&&ax>=5&&ax<=9&&az%10==6)return Material.TABLE;
            if(l==1&&ax>=5&&ax<=9&&az%10==7)return chair(z);
            if(l==1&&ax==14&&az%20==10)return Material.SOUL_LIGHT;
            if(l<=3&&ax==20&&az%7<=4&&az<=38)return Material.BOOK_CASE;
        }
        return null;
    }
    private Material wing(int x,int y,int z){
        int ax=Math.abs(x),az=Math.abs(z),l=y%10,f=y/10;
        if(az==28||ax==70){
            // Direct corridor into the tower through the inward face, not a decorative blocked doorway.
            if(az==28&&between(ax,61,67)&&l>=1&&l<=4)return null;
            if(l==0||l==9)return Material.TRIM;
            int d=az==28?Math.floorMod(ax-24,15)-7:Math.floorMod(z+28,14)-7;
            var m=window(d,l);if(m!=null)return m;
            if(d==7||d==-7)return Material.TUFF;
            return masonry(x,y,z);
        }
        if(l==0)return floor(x,z);
        if(az<=3||ax>=55){
            // Corridor ribs and alcoves, while the central walking lane stays completely open.
            if(az==3&&ax<=54&&Math.floorMod(ax-24,15)==0&&l<=7)return Material.TUFF;
            if(l==8&&ax<=54&&Math.floorMod(ax-24,15)==0&&az<=3)return Material.BEAM;
            if(l==1&&az==3&&ax%15==4)return z>0?Material.BENCH_N:Material.BENCH_S;
            if(l==3&&az==3&&ax<=54&&Math.floorMod(ax-24,15)==10)return z>0?Material.ROOM_SIGN_N:Material.ROOM_SIGN_S;
            if(l==4&&az==3&&ax==31)return z>0?Material.SOUL_WALL_N:Material.SOUL_WALL_S;
            if(az==3&&ax<=54&&Math.floorMod(ax-24,15)==4&&l<=3)return l==3?Material.ARCANE_LAMP:l==2?Material.CHISELED:Material.TRIM;
            if(l==1&&ax==68&&az==12)return Material.SOUL_LIGHT;
            return null;
        }
        int bay=Math.min(1,(ax-24)/15),u=ax-24-bay*15,v=az-4;
        if(az==4){
            if(u==7&&l<=2)return door(z,l);
            if(between(u,6,8)&&l==3)return Material.TUFF;
            if((u==5||u==9)&&l<=3)return Material.TUFF;
            return masonry(x,y,z);
        }
        if(u==0||u==15||ax==54)return masonry(x,y,z);
        if(az>=27)return null;
        if(l==9&&(u==1||u==14||v%7==0))return Material.BEAM;
        if((u==1||u==14)&&v%7==0&&l>=4)return l==8?Material.TRIM:Material.STONE_RIB;
        if(l==1&&u==7&&v==1)return null;
        return furnishings(use(f,x<0?-1:1,bay,z<0?-1:1),x,z,u,v,l);
    }
    private Material furnishings(String type,int x,int z,int u,int v,int l){
        if(l==1&&u==7&&v<=3)return null;
        boolean lecture=type.equals("lecture"),history=type.equals("history"),
            seminar=type.equals("seminar")||type.equals("consultation");
        if(lecture||history){
            if(v==20&&between(u,3,12)&&between(l,3,6))return u==3||u==12||l==3||l==6?Material.BEAM:Material.BOARD;
            if(v==19&&l==5&&u==7)return Material.ARCANE_DIAGRAM;
            if(v==19&&l==1&&between(u,4,10))return Material.TRIM;
            if(v==19&&l==2&&u==7)return Material.LECTERN;
            if(v==18&&l==1&&u==3)return Material.TABLE;
            if(v==18&&l==2&&u==3)return Material.CANDLE_LIGHT;
            int row=history?4:3;
            boolean seatBank=between(u,2,5)||between(u,9,12);
            int rise=!history&&v>=4&&v<=8&&seatBank?1:0;
            if(rise==1&&l==1)return v==8? (z>0?Material.STAIR_NORTH:Material.STAIR_SOUTH):Material.WOOD;
            if(l==1+rise&&between(v,6,15)&&Math.floorMod(v-6,row)==0&&(u==3||u==4||u==10||u==11))return Material.TABLE;
            if(l==2+rise&&between(v,6,15)&&Math.floorMod(v-6,row)==0&&(u==4||u==11)&&v%2==0)return Material.ARCANE_BOOKS;
            if(l==1+rise&&between(v,5,14)&&Math.floorMod(v-5,row)==0&&(u==3||u==4||u==10||u==11))return chair(z);
            if(l<=3&&u==1&&between(v,10,19)&&v%5<=2)return Material.BOOK_CASE;
            return null;
        }
        if(seminar){
            if(l==1&&between(v,8,13)&&(u==6||u==7||u==8))return Material.TABLE;
            if(l==1&&between(v,8,13)&&v%2==0&&(u==5||u==9))return seatSide(x,u);
            if(l==2&&u==7&&v==8)return Material.CANDLE_LIGHT;
            if(l==2&&u==7&&v==12)return Material.ARCANE_BOOKS;
            if(l==1&&u==7&&v==15)return chair(-z);
            if(l==1&&u==7&&v==19)return Material.LECTERN;
            if(l<=3&&u==1&&between(v,15,20))return Material.BOOK_CASE;
            return null;
        }
        if(type.equals("library")){
            // Six tall bookcase groups on wood plinths, clear cross-aisles, reading tables and a catalogue.
            if((u==1||u==13)&&between(v,5,21)&&v%7<=4&&l<=6)return l==6?Material.BEAM:Material.BOOK_CASE;
            if((u==4||u==10)&&between(v,8,15)&&v%7<=3&&l<=4)return l==4?Material.BEAM:Material.BOOK_CASE;
            if(l==1&&between(u,5,9)&&v==18)return Material.TABLE;
            if(l==1&&(u==5||u==7||u==9)&&v==17)return chair(z);
            if(l==2&&u==6&&v==18)return Material.ARCANE_BOOKS;
            if(l==2&&u==8&&v==18)return Material.CANDLE_LIGHT;
            if(l==1&&u==7&&v==21)return Material.LECTERN;
            if(l==1&&u==12&&v==20)return Material.ARCANE_LAMP;
            return null;
        }
        if(type.equals("research")){
            if(l==1&&((u==3||u==11)&&between(v,6,18)&&v%4<=1||between(u,5,9)&&v==18))return Material.TABLE;
            if(l==2&&u==3&&v==8||l==2&&u==11&&v==12)return Material.ARCANE_ORRERY;
            if(l==2&&u==3&&v==12||l==2&&u==11&&v==8)return Material.ARCANE_BOOKS;
            if(l==2&&u==7&&v==18)return Material.ARCANE_ORRERY;
            if(l==1&&u==7&&v==10)return Material.CHISELED;
            if(l==2&&u==7&&v==10)return Material.ARCANE_CORE;
            if(l==1&&(u==3||u==11)&&v==10)return chair(z);
            if(l<=4&&u==1&&between(v,9,20)&&v%6<=3)return Material.BOOK_CASE;
            if(l==1&&u==12&&v==20)return Material.ARCANE_LAMP;
            if(l==4&&u==7&&v==20)return Material.ARCANE_DIAGRAM;
        if(v==21&&between(u,5,9)&&l<=5)return l==5?Material.BEAM:Material.BRICK;
            return null;
        }
        if(List.of("runes","alchemy","practice","enchantment").contains(type)){
            if(l==1&&(u==3||u==11)&&between(v,6,18)&&v%5<=1)return Material.TABLE;
            if(l==2&&(u==3||u==11)&&between(v,6,18)&&v%5==0)return type.equals("alchemy")?Material.BREWING:type.equals("runes")?Material.ARCANE_CORE:Material.ARCANE_ORRERY;
            if(l==1&&u==7&&v==18)return type.equals("alchemy")?Material.CAULDRON:type.equals("enchantment")?Material.ENCHANT:Material.CHISELED;
            if(l==1&&u==7&&v==20)return Material.ARCANE_LAMP;
            if(l==4&&u==7&&v==21)return Material.ARCANE_DIAGRAM;
            if(v==22&&between(u,5,9)&&l<=5)return l==5?Material.BEAM:Material.BRICK;
            if(l<=3&&u==1&&between(v,9,20)&&v%6<=3)return Material.BOOK_CASE;
            return null;
        }
        if(type.equals("archive")||type.equals("registrar")){
            if(l<=4&&(u==2||u==12)&&between(v,6,20)&&v%7<=4)return Material.BOOK_CASE;
            if(l==1&&between(u,5,8)&&v==13)return Material.TABLE;
            if(l==1&&u==6&&v==14)return chair(-z);
            if(l==2&&u==5&&v==13)return Material.CANDLE_LIGHT;
            if(l==1&&u==4&&between(v,17,20))return Material.CABINET;
            return null;
        }
        if(type.equals("cloakroom")||type.equals("guard")){
            if((l==1||l==2)&&(u==2||u==12)&&between(v,6,18)&&v%3==0)return z>0?(l==1?Material.WARDROBE_N_LOWER:Material.WARDROBE_N_UPPER):(l==1?Material.WARDROBE_S_LOWER:Material.WARDROBE_S_UPPER);
            if(l==1&&between(u,5,9)&&v==13)return Material.TABLE;
            if(l==1&&u==7&&v==14)return chair(-z);
            if(l==2&&u==5&&v==13)return Material.CANDLE_LIGHT;
            if(l==1&&(u==3||u==11)&&v==20)return Material.CRATE;
            return null;
        }
        if(type.equals("council")||type.equals("meeting")||type.equals("faculty")){
            if(l==1&&between(u,6,8)&&between(v,8,16))return Material.TABLE;
            if(l==1&&between(v,8,16)&&v%2==0&&(u==5||u==9))return seatSide(x,u);
            if(l==1&&u==7&&v==17)return chair(-z);
            if(l==2&&u==7&&v==8)return Material.CANDLE_LIGHT;
            if(l<=3&&u==1&&between(v,15,20))return Material.BOOK_CASE;
            return null;
        }
        if(type.equals("maps")){
            if(l==1&&between(u,4,10)&&between(v,10,12))return Material.TABLE;
            if(l==2&&u==7&&v==11)return Material.ARCANE_ORRERY;
            if(l==2&&(u==5||u==9)&&v==10)return Material.ARCANE_BOOKS;
            if(l==1&&(u==5||u==9)&&v==9)return chair(z);
            if(l<=4&&(u==1||u==13)&&between(v,6,19)&&v%7<=4)return Material.BOOK_CASE;
            if(l==1&&u==7&&v==20)return Material.ARCANE_LAMP;
            if(v==21&&between(u,3,11)&&l>=1&&l<=6)return l==6||u==3||u==11?Material.BEAM:Material.BRICK;
            if(v==20&&between(u,5,9)&&l>=3&&l<=5)return Material.ARCANE_DIAGRAM;
            return null;
        }
        if(type.equals("rector")){
            if(l==1&&between(u,5,10)&&v==16)return Material.TABLE;
            if(l==2&&u==6&&v==16)return Material.ARCANE_BOOKS;
            if(l==2&&u==9&&v==16)return Material.ARCANE_ORRERY;
            if(l==1&&u==7&&v==17)return chair(-z);
            if(l==1&&(u==6||u==9)&&v==14)return chair(z);
            if(l<=5&&(u==1||u==13)&&between(v,8,20)&&v%7<=4)return Material.BOOK_CASE;
            if(l==1&&(u==3||u==11)&&v==20)return Material.ARCANE_LAMP;
            if(l>=3&&l<=7&&v==22&&between(u,5,9))return Material.BANNER;
            if(l==1&&u==3&&v==8)return Material.CABINET;
            return null;
        }
        // Reception and professor suites: actual furniture, sideboards and decorated desk.
        if(l==1&&between(u,5,10)&&v==13)return Material.TABLE;
        if(l==1&&u==7&&v==14)return chair(-z);
        if(l==1&&(u==6||u==9)&&v==11)return chair(z);
        if(l==2&&u==5&&v==13)return Material.CANDLE_LIGHT;
        if(l==2&&u==9&&v==13)return type.equals("maps")||type.equals("rector")?Material.ARCANE_ORRERY:Material.ARCANE_BOOKS;
        if(l==4&&u==7&&v==20)return Material.ARCANE_DIAGRAM;
        if(l==1&&u==12&&v==20)return Material.ARCANE_LAMP;
        if(l<=3&&(u==1||u==13)&&between(v,8,20)&&v%7<=3)return Material.BOOK_CASE;
        if(l==1&&u==3&&between(v,17,20))return Material.CABINET;
        if(l==1&&u==7&&v==19)return Material.LECTERN;
        return null;
    }
}
