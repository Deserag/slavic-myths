package org.slavicmyths.world.dimensions.end.academy;

import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;

/** Dedicated combat college: tall central arena, inhabited wings, two galleries and basement. */
public final class AcademyTrainingPlan implements AcademyVoxelPlan {
    public static final int RX=74,RZ=58,BOTTOM=-38,TOP=55;
    private final long seed;
    public AcademyTrainingPlan(long seed){this.seed=seed;}
    private static boolean range(int n,int a,int b){return n>=a&&n<=b;}
    private static boolean body(int x,int z){int a=Math.abs(x),q=Math.abs(z);return a<=34&&q<=30||a>=35&&a<=54&&q<=39;}
    private int bottom(int x,int z){
        double r=Math.sqrt(x*x/(74.0*74.0)+z*z/(58.0*58.0));
        if(body(x,z))return -17-(int)(18*Math.max(0,1-r));
        return r<=1?-3-(int)(32*Math.pow(1-r,.7)):1;
    }
    private static AcademyMainPlan.Material floor(int x,int z){
        return x%8==0||z%8==0?TRIM:((Math.floorDiv(x,4)+Math.floorDiv(z,4))&1)==0?FLOOR:DARK_TILE;
    }
    private static AcademyMainPlan.Material door(int z,int l){return z>0?(l==1?DOOR_SOUTH_LOWER:DOOR_SOUTH_UPPER):(l==1?DOOR_NORTH_LOWER:DOOR_NORTH_UPPER);}
    private static AcademyMainPlan.Material chair(int z){return z>0?CHAIR_N:CHAIR_S;}
    private static AcademyMainPlan.Material dummy(int z,int l){return z>0?(l==1?DUMMY_N_LOWER:DUMMY_N_UPPER):(l==1?DUMMY_S_LOWER:DUMMY_S_UPPER);}
    private static AcademyMainPlan.Material rack(int z){return z>0?WEAPON_RACK_N:WEAPON_RACK_S;}
    private static boolean lane(int ax,int z,int f){return range(ax,f%2==0?45:50,f%2==0?47:52)&&range(z,14,23);}
    private static int step(int z,int f){return f%2==0?z-13:24-z;}
    private static AcademyMainPlan.Material stairs(int ax,int y,int z){
        for(int f=0;f<3;f++)if(lane(ax,z,f)){
            int at=-10+f*10+step(z,f);
            if(y==at)return f%2==0?STAIR_SOUTH:STAIR_NORTH;
            if(y==at-1&&Math.floorMod(y,10)!=0)return TRIM;
        }
        return null;
    }
    private static boolean stairAir(int ax,int y,int z){
        for(int f=0;f<3;f++)if(lane(ax,z,f)){
            int at=-10+f*10+step(z,f);
            if(y>at&&y<=at+3)return true;
        }
        return false;
    }
    public String roomName(int x,int y,int z){
        boolean east=x>0,north=z<0;
        return switch(Math.floorDiv(y,10)){
            case -1 -> north?(east?"Хранилище снаряжения":"Опасная магия"):(east?"Ремонтная мастерская":"Испытательная камера");
            case 0 -> north?(east?"Оружейная":"Зал фехтования"):(east?"Раздевалка":"Зал боевых искусств");
            case 1 -> north?(east?"Стрельбище":"Малая дуэльная"):(east?"Класс боевой магии":"Зал заклинаний");
            default -> north?(east?"Кабинет наставника":"Зал разбора дуэлей"):(east?"Наблюдательная":"Кабинет тактики");
        };
    }
    public AcademyMainPlan.Material material(int x,int y,int z){
        int a=Math.abs(x),q=Math.abs(z);
        if(a>RX||q>RZ||y<BOTTOM||y>TOP)return null;
        int bottom=bottom(x,z);
        if(y<bottom)return null;
        if(y<0&&(!body(x,z)||y<-10))return ((seed+x*31L+z*17L+y*13L)&15)==0?BRICK:ROCK;
        if(y==0&&!body(x,z))return a>=54&&q<=4?TILE:LAND;
        if(y>0&&!body(x,z)){
            // Entrance piers, projecting buttresses, carved eaves and small pinnacles.
            if(a>=55&&a<=58&&q>=7&&q<=10&&y<=23)return y%7==0?TRIM:TUFF;
            if(a>=55&&a<=58&&q<=10&&y==23-q/2)return TRIM;
            if(q>=40&&q<=43&&a>=36&&a<=54&&Math.floorMod(a-36,9)<=1&&y<=30){
                int reach=y<12?3:y<23?2:1;
                if(q<=39+reach)return y%10==0?TRIM:STONE_RIB;
            }
            if(q>=31&&q<=33&&a<=34&&a%11<=1&&y<=36)return y%9==0?TRIM:TUFF;
            if(a>=57&&a<=61&&q==7&&y<=3)return y==3?ARCANE_LAMP:TRIM;
            return null;
        }
        if(!body(x,z))return null;
        if(a>=35)return wing(x,y,z);
        if(q>30)return null;
        return arena(x,y,z);
    }
    private AcademyMainPlan.Material arena(int x,int y,int z){
        int a=Math.abs(x),q=Math.abs(z);
        if(y<-10)return ROCK;
        if(y<0){
            if(y==-10)return floor(x,z);
            if(a==34||q==30){
                if(a==34&&q<=3)return null;
                return y==-1?TRIM:BRICK;
            }
            if(a<=3||q<=3)return null;
            if(q==18||a==18){
                if(a<=6||q<=6)return null;
                return BRICK;
            }
            if(y==-9&&a%8==4&&q%8==4)return CHISELED;
            if(y==-8&&a%8==4&&q%8==4)return ARCANE_CORE;
            if(y==-9&&a%8==2&&q%8==4)return TABLE;
            if(y==-8&&a%8==2&&q%8==4)return ARCANE_ORRERY;
            if(y==-9&&a%16==6&&q%16==6)return ARCANE_LAMP;
            return null;
        }
        int roof=38+(30-q)/2;
        if(y>roof)return null;
        if(y>=roof-1)return a%11<=1||q==30?TRIM:ROOF_TEAL;
        if(a==34||q==30){
            if(a==34&&q<=3&&(y>=1&&y<=5||y>=11&&y<=15||y>=21&&y<=25))return null;
            int d=q==30?Math.abs(Math.floorMod(x+33,11)-5):Math.abs(Math.floorMod(z+30,10)-5);
            if(y>=5&&y<=29&&y!=10&&y!=20&&d<=(y>=26?(30-y)/2:2))return d==0&&y<26?MULLION:GLASS;
            if(d==3&&y>=4&&y<=29)return TUFF;
            return y%10==0||y==37?TRIM:BRICK;
        }
        if(y==0){
            int d=x*x+z*z;
            if(d>=280&&d<=330||d>=190&&d<=214||d<190&&(a==q||a==0||q==0))return PURPLE_RUNE;
            return floor(x,z);
        }
        // Tiered spectators' seating, with radial stair aisles and a continuous rim at Y=10/20.
        if(range(q,21,28)&&a<=22&&y<=q-20){
            int rise=q-20;
            if(y<rise)return BRICK;
            return z>0?STAIR_SOUTH:STAIR_NORTH;
        }
        if((y==10||y==20)&&(a>=24||q>=22))return floor(x,z);
        if((y==11||y==21)&&(a==24&&q<=22||q==22&&a<=24)&&!(a==24&&q<=3))return FENCE;
        if((y==11||y==21)&&q==25&&a%5<=2)return z>0?BENCH_N:BENCH_S;
        if((y==11||y==21)&&a==29&&q%12==6)return ARCANE_LAMP;
        // Vault ribs connect to the roof, with piers running to the foundation.
        if(q>=27&&q<=28&&a%11<=1&&y<=roof-2)return y%10==0?TRIM:q==27?COLUMN:STONE_RIB;
        if(a%11==0&&y>=32&&y<=roof-2&&Math.abs(y-(48-q/2))<=2)return STONE_RIB;
        if(q==26&&a%22==0&&y>=25&&y<=31)return BANNER;
        if(y==1&&a==19&&q==19)return ARCANE_LAMP;
        // Arena equipment deliberately stays outside the central duel circle.
        if(y==1&&a==20&&q==8)return dummy(z,1);
        if(y==2&&a==20&&q==8)return dummy(z,2);
        if(y==1&&a==22&&q==8)return TARGET;
        return null;
    }
    private AcademyMainPlan.Material wing(int x,int y,int z){
        int a=Math.abs(x),q=Math.abs(z),l=Math.floorMod(y,10),f=Math.floorDiv(y,10);
        int roof=32+(39-q)/3;
        if(y>roof)return null;
        if(y>=roof-1)return a%9==0||q==39?TRIM:ROOF_TEAL;
        if(y==-10)return floor(x,z);
        if(a==54||q==39||a==35&&q>30){
            if(a==54&&q<=3&&y>=1&&y<=5)return null;
            if(a==54&&q<=5&&y>=6&&y<=9-q/2)return TUFF;
            if(y>0&&l>=3&&l<=7&&Math.abs(Math.floorMod(a==54?z+39:x+54,9)-4)<=(l>=6?7-l:2))return l==3?WINDOW_AMBER:GLASS;
            return l==0||l==9?TRIM:BRICK;
        }
        var st=stairs(a,y,z);if(st!=null)return st;
        if(stairAir(a,y,z))return null;
        if(y<=20&&l==0)return floor(x,z);
        if(y>=30){
            if(a%9==0&&q%12==0&&y<=roof-2)return COLUMN;
            return null;
        }
        if(q<=3){
            if(q==3&&a==48&&l==3)return z>0?ROOM_SIGN_N:ROOM_SIGN_S;
            if(q==3&&a==38&&l==1)return ARCANE_LAMP;
            if(l==8&&a%9==0)return BEAM;
            return null;
        }
        if(q==4){
            if(a==43&&l<=2)return door(z,l);
            return l==3&&range(a,42,44)?TUFF:BRICK;
        }
        if(q>=38||a>=53)return null;
        if(z>0&&a>=44&&q>=12)return null; // stairwell and unobstructed landings
        if(l==9&&(a==36||a==52||q%9==0))return BEAM;
        if((a==36||a==52)&&q%12==0&&l>=4)return COLUMN;
        if(f==-1){
            if(l==1&&a==38&&q%5==1)return x>0?CRATE:CHISELED;
            if(l==2&&a==38&&q%5==1&&x<0)return ARCANE_CORE;
            if(l==1&&a==41&&q%7==2)return x>0?ANVIL:TABLE;
            if(l==2&&a==41&&q%7==2&&x<0)return ARCANE_ORRERY;
            if(l==1&&a==40&&q==10)return ARCANE_LAMP;
            if(l==1&&a==40&&q==18&&x>0)return SMITHING;
        }else if(f==0){
            if(x>0&&z<0){
                if(l==1&&a==37&&q%3==0)return rack(z);
                if(l==1&&a==49&&q%4==0)return rack(-z);
                if(l==1&&a==41&&range(q,15,20))return TABLE;
                if(l==1&&a==40&&q%7==0)return CRATE;
            }else if(x>0){
                if((l==1||l==2)&&a==37&&q%3==0)return l==1?WARDROBE_N_LOWER:WARDROBE_N_UPPER;
                if(l==1&&a==41&&q%4==0)return BENCH_N;
            }else{
                if((l==1||l==2)&&a==38&&q%7==0)return dummy(z,l);
                if(l==1&&a==41&&q%7==2)return TARGET;
                if(l==1&&a==37&&q%11==4)return rack(z);
            }
            if(l==1&&a==40&&q==10)return ARCANE_LAMP;
        }else if(f==1){
            if((l==1||l==2)&&a==38&&q%6==0)return dummy(z,l);
            if(l==1&&a==41&&q%6==0)return TARGET;
            if(l==1&&a==37&&q%9==3)return TABLE;
            if(l==2&&a==37&&q%9==3)return ARCANE_ORRERY;
            if(l==1&&a==40&&q==10)return ARCANE_LAMP;
            if(l==4&&a==36&&q%9==3)return ARCANE_DIAGRAM;
        }else{
            if(l==1&&a==39&&range(q,10,14))return TABLE;
            if(l==1&&a==40&&q%4==0)return chair(z);
            if(l==2&&a==39&&q==12)return ARCANE_BOOKS;
            if(l==2&&a==39&&q==14)return ARCANE_ORRERY;
            if(l<=4&&a==36&&q%8<=4)return BOOK_CASE;
            if(l==1&&a==41&&q==18)return CABINET;
            if(l==1&&a==40&&q==10)return ARCANE_LAMP;
        }
        return null;
    }
}
