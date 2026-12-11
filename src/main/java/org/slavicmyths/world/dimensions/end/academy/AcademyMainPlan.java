package org.slavicmyths.world.dimensions.end.academy;

import java.util.ArrayList;
import java.util.List;

/** Version two: articulated Gothic volumes and authored, usable room furniture. Local Y=0 is the plaza. */
public final class AcademyMainPlan {
    public static final int VERSION=2, RX=94, RZ=70, BOTTOM=-40, TOP=96;
    public static final int FLOORS=5, STOREY=10;
    public enum Material {
        ROCK,LAND,BRICK,TRIM,COLUMN,ROOF,GLASS,FLOOR,WOOD,BOOKS,DESK,SEAT,LECTERN,BARREL,BOARD,CARPET,LIGHT,
        STAIR_SOUTH,STAIR_NORTH,FENCE,CRYSTAL, MULLION,DESK_LEG,DESK_TOP,SEAT_NORTH,SEAT_SOUTH,
        SEAT_EAST,SEAT_WEST,DOOR_NORTH_LOWER,DOOR_NORTH_UPPER,DOOR_SOUTH_LOWER,DOOR_SOUTH_UPPER,
        DOOR_EAST_LOWER,DOOR_EAST_UPPER,DOOR_WEST_LOWER,DOOR_WEST_UPPER,
        CANDLE_LIGHT,SOUL_LIGHT,SOUL_WALL_NORTH,SOUL_WALL_SOUTH,UNLIT_CANDLE,CHAIN,CAULDRON,BREWING,ENCHANT,AMETHYST,IRON_BARS,BRASS,CHISELED,STAIR_EAST,STAIR_WEST
    }
    public record Room(int floor,int side,int bay,int half,int x0,int x1,int z0,int z1,String use){}
    private final long seed;
    private final List<Room> rooms;
    public AcademyMainPlan(long seed){
        this.seed=seed;var list=new ArrayList<Room>();
        for(int f=0;f<FLOORS;f++)for(int s:new int[]{-1,1})for(int b=0;b<3;b++)for(int h:new int[]{-1,1}){
            int a=23+b*15,c=a+15;
            list.add(new Room(f,s,b,h,s>0?a:-c,s>0?c:-a,h<0?-30:4,h<0?-4:30,use(f,s,b,h)));
        }
        rooms=List.copyOf(list);
    }
    private static String use(int f,int s,int b,int h){return switch(f){
        case 0 -> b==0?(h>0?"reception":"registrar"):b==1?(h<0?"guard":"cloakroom"):(s==h?"service":"records");
        case 1 -> b==0?"lecture":b==1?(s==h?"theory":"seminar"):(s==h?"history":"classroom");
        case 2 -> b==0?"practice":b==1?(h<0?"runes":"alchemy"):(s==h?"research":"enchantment");
        case 3 -> b==0?"faculty":b==1?(h<0?"office":"seminar"):(s==h?"maps":"consultation");
        default -> b==0?(h>0?"council":"meeting"):b==1?(s==h?"rector":"secretary"):"archive";
    };}
    public List<Room> rooms(){return rooms;}
    private int hash(int x,int y,int z){long n=seed+x*341873128712L+z*132897987541L+y*42317861L;n=(n^(n>>>33))*0xff51afd7ed558ccdL;return (int)(n^(n>>>33));}
    private static boolean between(int v,int a,int b){return v>=a&&v<=b;}
    private static boolean body(int x,int z){int a=Math.abs(x),q=Math.abs(z);return a<=23&&q<=42||a<=68&&q<=30;}
    private static boolean atrium(int x,int z){return Math.abs(x)<=10&&Math.abs(z)<=12;}
    private static boolean stairLane(int ax,int z,int flight){return between(ax,flight%2==0?13:18,flight%2==0?15:20)&&between(z,-5,4);}
    private static int stairStep(int z,int flight){return flight%2==0?z+6:5-z;}
    private static boolean isStairSpace(int ax,int z,int y){
        for(int f=0;f<5;f++)if(stairLane(ax,z,f)){
            int step=stairStep(z,f),at=f*10+step;
            if(y>at&&y<=at+3)return true;
        }
        return false;
    }
    private static Material door(int z,int local){return z>0?(local==1?Material.DOOR_SOUTH_LOWER:Material.DOOR_SOUTH_UPPER):(local==1?Material.DOOR_NORTH_LOWER:Material.DOOR_NORTH_UPPER);}
    public int islandBottom(int x,int z){
        double r=Math.sqrt(x*x/(94.0*94.0)+z*z/(70.0*70.0));
        if(body(x,z))return -10-(int)(27*Math.max(0,1-r));
        double edge=1+.025*Math.sin(Math.atan2(z,x)*7)+.018*Math.cos(Math.atan2(z,x)*11);
        return r<=edge?-3-(int)(34*Math.pow(Math.max(0,1-r/edge),.72)):1;
    }
    private Material rock(int x,int y,int z){return Math.floorMod(hash(x,y,z),13)==0?Material.BRICK:Material.ROCK;}
    public Material material(int x,int y,int z){
        int ax=Math.abs(x),az=Math.abs(z);
        if(ax>RX||az>RZ||y<BOTTOM||y>TOP)return null;
        if(y<0){if(y<islandBottom(x,z))return null;return y==-1?Material.ROCK:rock(x,y,z);}
        if(y==0&&islandBottom(x,z)<=0){
            if(body(x,z))return Material.FLOOR;
            return (ax<=9&&z>=42||az<=33&&ax<=72||az<=45&&ax<=26)?Material.TRIM:Material.LAND;
        }
        // Entrance portico: deep pointed arch, columns, cornice and stone landing.
        if(z>=43&&z<=49&&ax<=12&&y<=18){
            if(ax>=10&&ax<=12&&y<=15)return y%5==0?Material.TRIM:Material.COLUMN;
            int rise=17-ax/2;
            if(y==rise||y==rise-1)return Material.TRIM;
            if(y==18&&ax<=9&&z<=45)return Material.ROOF;
        }
        // Tall central entrance piers, tapered finials, deep cornices and roof balustrades.
        if(ax>=15&&ax<=17&&az>=43&&az<=46&&y<=57){
            int reach=y<12?4:y<34?3:y<49?2:1;
            if(y<=49&&az<=42+reach)return y%10==0||y==49?Material.TRIM:Material.COLUMN;
            if(y>=50&&ax==16&&az==43)return y==57?Material.BRASS:Material.ROOF;
        }
        if(y==51&&ax<=23&&az==42)return ax%4==0?Material.CHISELED:Material.FENCE;
        if(y==52&&ax<=23&&az==42&&ax%4==0)return Material.TRIM;
        if(y>=93&&y<=96&&x==0&&az==34)return y==96?Material.BRASS:Material.ROOF;
        // Vertical buttresses with taper, projecting away from all principal window openings.
        if(ax>=25&&ax<=68&&az>=31&&az<=34&&y<=54){
            int d=(ax-23)%15,reach=y<15?4:y<34?3:y<49?2:1;
            if((d<=1||d>=14)&&az<=30+reach)return y%10==0||y==49?Material.TRIM:Material.COLUMN;
            if((y==10||y==30||y==50)&&az==31)return Material.TRIM;
        }
        if(ax>=69&&ax<=72&&az<=30&&y<=52){
            int d=az%15,reach=y<18?4:y<39?3:2;
            if(d<=1&&ax<=68+reach)return y%10==0?Material.TRIM:Material.COLUMN;
            if((y==10||y==30||y==50)&&ax==69)return Material.TRIM;
        }
        if(ax>=24&&ax<=27&&az>=31&&az<=42&&y<=54){
            if(az%10<=1&&ax<=26)return y%10==0?Material.TRIM:Material.COLUMN;
        }
        // Stepped rooftop pinnacles: solid structural ornaments, not fake empty rooms.
        if(y>=50){
            int tx=Math.min(Math.abs(ax-64),Math.abs(ax-24)),tz=Math.abs(az-29);
            int d=Math.max(tx,tz),height=ax>=44?76:86;
            int radius=y<height-17?5:y<height-10?3:y<height-5?2:1;
            if(d<=radius&&y<=height){
                if(y==height)return Material.BRASS;
                if(y>=height-17)return y==height-17||y==height-10?Material.TRIM:Material.ROOF;
                return d==radius&&y%5==0?Material.TRIM:Material.COLUMN;
            }
        }
        if(y==50&&ax<=26&&az<=34&&!body(x,z))return Material.FLOOR;
        if(body(x,z)&&y<=50){
            int f=y/10,l=y%10;
            for(int i=0;i<5;i++)if(stairLane(ax,z,i)){
                int at=i*10+stairStep(z,i);
                if(y==at)return i%2==0?Material.STAIR_SOUTH:Material.STAIR_NORTH;
                if(y==at-1&&l!=0)return Material.TRIM;
            }
            if(isStairSpace(ax,z,y))return null;
            boolean exterior=ax==68||az==30&&ax>23||az==42&&ax<=23||ax==23&&az>30;
            if(exterior){
                if(z==42&&ax<=6&&y<=10-(ax/2))return null;
                if(az==42&&ax<=7&&y>=15&&y<=35&&l>=2&&l<=8){
                    int dy=y-25;
                    if(ax*ax+dy*dy<=64)return ax==0||dy==0?Material.MULLION:Material.GLASS;
                }
                if(l==0||l==9)return Material.TRIM;
                int d=(az==30||az==42)?Math.floorMod(ax-23,15):Math.floorMod(z+30,15);
                if(d==0||d==14)return Material.COLUMN;
                // Pointed, tall recessed window. Interior side is reserved by the room layout.
                int w=Math.abs(d-7);
                if(l>=2&&l<=8&&w<=(l>=7?8-l:2))return w==0&&l!=8?Material.MULLION:Material.GLASS;
                return Math.floorMod(hash(x,y,z),53)==0?Material.CHISELED:Material.BRICK;
            }
            if(l==0){
                if(y>0&&y<40&&atrium(x,z))return null;
                return Material.FLOOR;
            }
            if(atrium(x,z)&&y<40){
                if(y<=3&&ax<=3&&az<=3){
                    if(y==1)return Material.CHISELED;
                    if(ax<=1&&az<=1)return y==3?Material.CRYSTAL:Material.TRIM;
                }
                if(y==1&&ax>=5&&ax<=8&&az==8)return z>0?Material.SEAT_NORTH:Material.SEAT_SOUTH;
                if(y==1&&(ax==0||az==0))return Material.CARPET;
                return null;
            }
            if(y<40&&l==1&&(ax==11&&az<=12||az==13&&ax<=10))return y==1?Material.TRIM:Material.FENCE;
            if(ax<=23){
                // Narrow gallery around the atrium and stair landings; front/back have furnished secondary rooms.
                if(az<=15){
                    if(l==1&&az<=2&&ax<=12)return Material.CARPET;
                    if(ax==12&&az%12==0&&l<=8)return Material.COLUMN;
                    return null;
                }
                if(az==16&&ax>4){if(ax==7||ax==8){if(l<=2)return door(z,l);if(l==3)return Material.TRIM;}return Material.BRICK;}
                if(az>16&&ax>4){
                    if(az>=41||ax==22&&az>30)return null;
                    int v=az-16;
                    if(ax==5&&l<=8)return Material.BRICK;
                    if(ax==22&&az<=37&&l<=3&&v%7<=4)return Material.BOOKS;
                    if(l==1&&ax>=9&&ax<=18&&v%9==4)return ax==9||ax==18?Material.DESK_LEG:Material.DESK_TOP;
                    if(l==1&&ax>=10&&ax<=17&&v%9==5)return z>0?Material.SEAT_NORTH:Material.SEAT_SOUTH;
                    if(l==1&&ax==21&&v==12)return Material.SOUL_LIGHT;
                    return null;
                }
                if(l==1&&ax<=2)return Material.CARPET;
                if(l==1&&ax==4&&az%12==0)return Material.CANDLE_LIGHT;
                return null;
            }
            if(az<=3){
                if(l==1&&az==0)return Material.CARPET;
                if(l==1&&az==3&&ax%15==5)return Material.SEAT_NORTH;
                if(l==4&&az==3&&ax%30==8)return z>0?Material.SOUL_WALL_NORTH:Material.SOUL_WALL_SOUTH;
                return null;
            }
            int bay=Math.min(2,(ax-23)/15),u=(ax-23)-bay*15,v=az-4;
            if(az==4){
                if(u==7&&l<=2)return door(z,l);
                if(u>=6&&u<=8&&l==3)return Material.TRIM;
                return Material.BRICK;
            }
            if(u==0||u==15)return Material.BRICK;
            // Do not back windows with a second wall, shelf, or board.
            if(az>=29||ax>=67)return null;
            String type=use(f,x<0?-1:1,bay,z<0?-1:1);
            return furniture(type,x,z,u,v,l,f,bay);
        }
        // Central high hall: steep gabled roof with a stepped rose window and a genuine two-level nave.
        if(y>50&&ax<=26&&az<=34){
            int h=y-50,roof=42-ax;
            if(h>roof)return null;
            if(h>=roof-1)return ax%4==0?Material.TRIM:Material.ROOF;
            if(ax==26||az==34){
                if(az==34&&ax*ax+(h-23)*(h-23)<=64)return ax==0||h==23?Material.MULLION:Material.GLASS;
                if(ax==26&&h>=4&&h<=12&&Math.abs(Math.floorMod(z+34,12)-6)<=1)return Material.GLASS;
                if((az==34?ax%8==0:az%10==0))return Material.COLUMN;
                return Material.BRICK;
            }
            if(ax==23&&az%12==0)return Material.COLUMN;
            if(between(ax,20,22)&&between(z,-20,-12)){
                int step=z+21;
                if(h==step)return Material.STAIR_SOUTH;
                if(h>step&&h<=step+3)return null;
                if(h==step-1)return Material.TRIM;
            }
            if(h==9&&((ax>=20&&ax<=25)||(az>=28&&az<=33)))return Material.FLOOR;
            if(h==10&&((ax==19&&az<=27)||(az==27&&ax<=19)))return Material.FENCE;
            if(h==1&&ax<=7&&az<=7&&(ax==7||az==7))return Material.CARPET;
            if(h<=3&&ax<=2&&az<=2)return h==3&&ax<=1&&az<=1?Material.AMETHYST:Material.CHISELED;
            if(h==1&&ax>=10&&ax<=15&&az%8==0)return Material.SEAT_NORTH;
            if(h==1&&ax==18&&az%16==0)return Material.CANDLE_LIGHT;
            return null;
        }
        // Wing roofs are pitched across their depth, with closed gable ends and overhanging eaves.
        if(y>50&&ax>=27&&ax<=69&&az<=31){
            int roof=52+(31-az)/2;
            if(y==roof||y==roof-1)return ax%15==8?Material.TRIM:Material.ROOF;
            if((ax==68||ax==27)&&y<roof)return Material.BRICK;
        }
        // Stone lamps on a low plinth outside, not a fully illuminated plaza.
        if(y<=3&&ax==9&&z>=53&&z<=65&&z%12==5)return y==3?Material.SOUL_LIGHT:Material.TRIM;
        return null;
    }
    private Material furniture(String type,int x,int z,int u,int v,int l,int f,int bay){
        if(l==1&&u==7&&v>=2&&v<=3)return Material.CARPET;
        boolean lecture=type.equals("lecture"), theory=type.equals("theory")||type.equals("history"),
            seminar=type.equals("seminar")||type.equals("classroom")||type.equals("consultation");
        Material toward=z>0?Material.SEAT_SOUTH:Material.SEAT_NORTH;
        if(lecture||theory){
            if(v==21&&u>=3&&u<=12&&l>=3&&l<=6)return Material.BOARD;
            if(l==1&&v==19&&u==7)return Material.LECTERN;
            if(l==1&&v>=5&&v<=16&&Math.floorMod(v-5,lecture?3:4)==0&&between(u,2,12)&&u!=7&&u!=8)
                return u==2||u==6||u==9||u==12?Material.DESK_LEG:Material.DESK_TOP;
            if(l==1&&v>=4&&v<=15&&Math.floorMod(v-4,lecture?3:4)==0&&between(u,2,12)&&u!=7&&u!=8)return toward;
            if(l==1&&v==18&&u==3)return Material.CANDLE_LIGHT;
            return null;
        }
        if(seminar){
            if(l==1&&between(v,7,17)&&(u==4||u==10))return v==7||v==17?Material.DESK_LEG:Material.DESK_TOP;
            if(l==1&&between(v,8,16)&&v%2==0&&(u==3||u==5||u==9||u==11))return (u==3||u==9)==(x>0)?Material.SEAT_EAST:Material.SEAT_WEST;
            if(l==1&&v==20&&u==7)return Material.LECTERN;
            if(l<=4&&v>=18&&v<=22&&u==1)return Material.BOOKS;
            if(l==2&&v==12&&u==4)return Material.CANDLE_LIGHT;
            return null;
        }
        if(type.equals("practice")||type.equals("runes")||type.equals("alchemy")||type.equals("research")||type.equals("enchantment")){
            if(l==1&&(u==3||u==11)&&between(v,6,20)&&v%5<=2)return v%5==0?Material.DESK_LEG:Material.DESK_TOP;
            if(l==2&&(u==3||u==11)&&between(v,6,20)&&v%5==0)return type.equals("alchemy")?Material.BREWING:type.equals("runes")?Material.AMETHYST:Material.UNLIT_CANDLE;
            if(l==1&&u==7&&v==17)return type.equals("alchemy")?Material.CAULDRON:type.equals("enchantment")?Material.ENCHANT:Material.CHISELED;
            if(l==1&&type.equals("practice")&&between(u,5,9)&&between(v,8,12)&&(u==5||u==9||v==8||v==12))return Material.CARPET;
            if(l<=3&&u==1&&between(v,5,21)&&v%7<=4)return Material.BOOKS;
            if(l==1&&u==7&&v==20)return Material.CANDLE_LIGHT;
            return null;
        }
        if(type.equals("archive")||type.equals("records")||type.equals("service")||type.equals("cloakroom")||type.equals("guard")){
            if(l<=3&&(u==2||u==6||u==12)&&v>=6&&v<=20&&v%7<=4)return type.equals("archive")||type.equals("records")?Material.BOOKS:Material.BARREL;
            if(l==1&&u>=8&&u<=11&&v==5)return u==8||u==11?Material.DESK_LEG:Material.DESK_TOP;
            if(l==1&&u==10&&v==4)return toward;
            if(l==2&&u==8&&v==5)return Material.CANDLE_LIGHT;
            return null;
        }
        if(type.equals("council")||type.equals("meeting")||type.equals("faculty")){
            if(l==1&&between(u,5,9)&&between(v,7,18))return (v==7||v==18)&&(u==5||u==9)?Material.DESK_LEG:Material.DESK_TOP;
            if(l==1&&v%2==0&&between(v,8,16)&&(u==4||u==10))return (u==4)==(x>0)?Material.SEAT_EAST:Material.SEAT_WEST;
            if(l==1&&u==7&&v==19)return z>0?Material.SEAT_NORTH:Material.SEAT_SOUTH;
            if(l==2&&v==7&&u==5)return Material.CANDLE_LIGHT;
            if(l<=3&&u==1&&v>=17&&v<=22)return Material.BOOKS;
            return null;
        }
        // Offices, rectorate, reception, and cartography have a counter or writing desk, seats, and storage.
        if(l==1&&between(u,4,11)&&v==13)return u==4||u==11?Material.DESK_LEG:Material.DESK_TOP;
        if(l==1&&u==7&&v==14)return z>0?Material.SEAT_NORTH:Material.SEAT_SOUTH;
        if(l==1&&v==10&&(u==5||u==9))return toward;
        if(l<=4&&(u==1||u==12)&&between(v,6,20)&&v%6<=3)return Material.BOOKS;
        if(l==2&&v==13&&u==4)return Material.CANDLE_LIGHT;
        if(l==1&&v==20&&u==7)return Material.LECTERN;
        if(l==1&&v==20&&u==10)return type.equals("rector")?Material.ENCHANT:Material.BARREL;
        return null;
    }
}
