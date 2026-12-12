package org.slavicmyths.world.dimensions.end.academy;

import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;

/** Residential college: four occupied storeys, a double-height refectory and service basement. */
public final class AcademyDormitoryPlan implements AcademyVoxelPlan {
    public static final int RX=82,RZ=60,BOTTOM=-38,TOP=57;
    private final long seed;
    public AcademyDormitoryPlan(long seed){this.seed=seed;}
    private static boolean between(int v,int a,int b){return v>=a&&v<=b;}
    private static boolean body(int a,int q){return a<=66&&q<=30;}
    private static int roof(int a,int q){return a<=20?57-q/3:50-q/3;}
    private static AcademyMainPlan.Material floor(int a,int q){return a%8==0||q%8==0?TRIM:(a/4+q/4)%2==0?FLOOR:DARK_TILE;}
    private static boolean lane(int a,int z,int f){return between(a,f%2==0?57:62,f%2==0?59:64)&&between(z,-5,4);}
    private static int step(int z,int f){return f%2==0?z+6:5-z;}
    private static AcademyMainPlan.Material stair(int a,int y,int z){
        for(int f=0;f<4;f++)if(lane(a,z,f)){
            int at=-10+10*f+step(z,f);
            if(y==at)return f%2==0?STAIR_SOUTH:STAIR_NORTH;
            if(y==at-1&&Math.floorMod(y,10)!=0)return TRIM;
        }
        return null;
    }
    private static boolean stairAir(int a,int y,int z){
        for(int f=0;f<4;f++)if(lane(a,z,f)){
            int at=-10+10*f+step(z,f);
            if(y>at&&y<=at+3)return true;
        }
        return false;
    }
    private static boolean opening(int a,int y,int z){return Math.floorMod(y,10)==0&&stair(a,y,z)==null&&stairAir(a,y,z);}
    private static boolean guard(int a,int y,int z){
        int f=y-1;
        return Math.floorMod(y,10)==1&&stair(a,f,z)==null&&!opening(a,f,z)&&(opening(a-1,f,z)||opening(a+1,f,z)||opening(a,f,z-1)||opening(a,f,z+1));
    }
    private static int bay(int a){return a<39?0:1;}
    private static String use(int f,int a,int z){
        if(f==-1)return bay(a)==0?(z<0?"Прачечная":"Кладовая"):(z<0?"Хозяйственный склад":"Мастерская");
        if(f==0)return bay(a)==0?(z<0?"Кухня":"Комната отдыха"):(z<0?"Санитарная комната":"Учебная комната");
        if(f==3&&bay(a)==1)return z<0?"Кабинет наставника":"Общая гостиная";
        return "Жилая комната";
    }
    public String roomName(int x,int y,int z){return use(Math.floorDiv(y,10),Math.abs(x),z);}
    private static AcademyMainPlan.Material door(int z,int l){return z>0?(l==1?DOOR_SOUTH_LOWER:DOOR_SOUTH_UPPER):(l==1?DOOR_NORTH_LOWER:DOOR_NORTH_UPPER);}
    public AcademyMainPlan.Material material(int x,int y,int z){
        int a=Math.abs(x),q=Math.abs(z),l=Math.floorMod(y,10),f=Math.floorDiv(y,10);
        if(a>RX||q>RZ||y<BOTTOM||y>TOP)return null;
        double r=Math.sqrt(x*x/(82.0*82)+z*z/(60.0*60));
        int bottom=body(a,q)?-15-(int)(18*Math.max(0,1-r)):r<=1?-2-(int)(32*Math.pow(1-r,.7)):1;
        if(y<bottom)return null;
        if(y<-10||y<0&&!body(a,q))return ROCK;
        if(!body(a,q)){
            if(y==0)return a<=8?TILE:LAND;
            if(a<=9&&q>=31&&q<=37){
                int peak=17-a/2;
                if(a>=7&&y<=peak)return y%5==0?TRIM:STONE_RIB;
                if(y==peak||y==peak-1)return q==37?TRIM:ROOF_TEAL;
            }
            if(a>=22&&a<=66&&q>=31&&q<=34&&a%11<=1&&y<=38)return y%10==0?TRIM:STONE_RIB;
            if(a==10&&q==42&&y<=4)return y==4?ARCANE_LAMP:y==3?CHISELED:TRIM;
            if(a>=14&&a<=18&&q==40&&y<=2)return AMETHYST;
            return null;
        }
        if(y==-10||y==0&&a<=20)return floor(a,q);
        int roof=roof(a,q);
        // High eaves and closed, stepped roof shells; top storey opens directly into roof volume.
        if(y>roof)return null;
        int nextRoof=roof(a,Math.min(30,q+1));
        if(y>=nextRoof-1)return a%11==0||q==30?TRIM:ROOF_TEAL;
        if(a==66||q==30||a==21&&y>50-q/3){
            if(q==30&&a<=5&&y>=1&&y<=9)return null;
            int d=(q==30?Math.floorMod(a,11):Math.floorMod(q,11))-5;
            if(y>=1&&l>=3&&l<=7&&Math.abs(d)<=2)return d==0?MULLION:l==3?WINDOW_AMBER:WINDOW_VIOLET;
            return l==0||l==9?TRIM:Math.abs(d)==5?STONE_RIB:BRICK;
        }
        if(a<=20)return hall(a,y,z);
        var st=stair(a,y,z);if(st!=null)return st;
        if(stairAir(a,y,z))return null;
        if(l==0&&y<=30)return floor(a,q);
        if(y>=40){
            if(a%11==0&&y>=roof-4)return BEAM;
            return null;
        }
        if(q<=5){
            if(guard(a,y,z))return FENCE;
            if(q==5&&l==3&&(a==31||a==48))return z>0?ROOM_SIGN_N:ROOM_SIGN_S;
            if(q==5&&l==1&&a==24)return ARCANE_LAMP;
            if(l==8&&a%11==0)return BEAM;
            return null;
        }
        if(q==6){
            if(a>=56&&a<=64&&l<=4)return null;
            if((a==30||a==47)&&l<=2)return door(z,l);
            return l==9?BEAM:BRICK;
        }
        if(a==21||a==39||a==55)return l==9?BEAM:BRICK;
        // The staircase shaft occupies the final bay; its service alcoves remain open from the corridor.
        if(a>=56){
            if(l==1&&q==12&&a==60)return TABLE;
            if(l==2&&q==12&&a==60)return ARCANE_BOOKS;
            if(l==1&&q==15&&a==60)return BENCH_N;
            if(l<=3&&q==26&&between(a,58,63))return BOOK_CASE;
            return null;
        }
        int u=a-(bay(a)==0?22:40);
        String t=use(f,a,z);
        if(q>=29)return null;
        if(l==9&&(u==0||u==14||q%8==0))return BEAM;
        if(t.equals("Жилая комната")){
            // Four real beds per bedroom, separate desks, lockers, books and a clear central aisle.
            if(l==1&&(u==2||u==5||u==10||u==13)&&q==24)return z>0?BED_S_FOOT:BED_N_FOOT;
            if(l==1&&(u==2||u==5||u==10||u==13)&&q==25)return z>0?BED_S_HEAD:BED_N_HEAD;
            if(l==1&&(u==1||u==6||u==9||u==14)&&q==25)return CABINET;
            if(l==1&&(u==2||u==5||u==10||u==13)&&q==12)return TABLE;
            if(l==1&&(u==2||u==5||u==10||u==13)&&q==13)return z>0?CHAIR_N:CHAIR_S;
            if(l==2&&(u==2||u==10)&&q==12)return ARCANE_BOOKS;
            if(l<=2&&u==0&&between(q,16,19))return l==1?WARDROBE_N_LOWER:WARDROBE_N_UPPER;
            if(l==1&&u==14&&q==18)return CRATE;
            if(l==1&&u==0&&q==9)return ARCANE_LAMP;
        }else if(t.equals("Кухня")){
            if(l==1&&q==26&&between(u,1,14))return u%4==0?CAULDRON:u%4==1?FURNACE:TABLE;
            if(l==1&&q==18&&between(u,3,11))return TABLE;
            if(l==2&&q==18&&u%4==0&&between(u,3,11))return ARCANE_BOOKS;
            if(l<=3&&u==0&&between(q,10,24)&&q%3!=0)return BARREL;
        }else if(t.equals("Прачечная")||t.equals("Санитарная комната")){
            if(l==1&&q==24&&u%3==1)return CAULDRON;
            if(l==1&&q==17&&u%3==1)return TABLE;
            if(l<=2&&u==0&&between(q,12,23))return CABINET;
            if(l==1&&q==26&&u%4==0)return BARREL;
            if(l<=3&&q>=20&&q<=26&&u%3==0)return WOOD;
        }else if(t.contains("склад")||t.equals("Кладовая")||t.equals("Мастерская")){
            if(l<=3&&(u==0||u==14)&&between(q,9,27))return q%3==0?BARREL:CRATE;
            if(l==1&&q==20&&between(u,4,10))return t.equals("Мастерская")&&u%3==0?SMITHING:TABLE;
            if(l==1&&q==25&&u%3==0)return CRATE;
        }else{
            if(l==1&&between(q,12,24)&&q%6==0&&between(u,3,11))return TABLE;
            if(l==1&&between(q,13,25)&&q%6==1&&(u==4||u==7||u==10))return z>0?CHAIR_N:CHAIR_S;
            if(l==2&&q%6==0&&between(q,12,24)&&u==7)return ARCANE_BOOKS;
            if(l<=4&&(u==0||u==14)&&between(q,10,27)&&q%6<=3)return BOOK_CASE;
        }
        if(l==1&&u==14&&q==9)return ARCANE_LAMP;
        if(l==1&&u==14&&q==27)return ARCANE_LAMP;
        return null;
    }
    private AcademyMainPlan.Material hall(int a,int y,int z){
        int q=Math.abs(z),l=Math.floorMod(y,10);
        if(y<0){
            if(a==20)return q<=5&&l<=5?null:BRICK;
            if(l<=3&&a>=14&&q>=8&&q%6<=3)return BARREL;
            if(l==1&&a>=5&&a<=9&&q%8<=2)return TABLE;
            return null;
        }
        if(a==20){
            if(q<=5&&y<=5)return null;
            return l==0||l==9?TRIM:BRICK;
        }
        // Open refectory, long tables and a service counter. Central route stays unobstructed.
        if(y==1&&between(a,6,14)&&between(q,7,23)&&q%8<=1)return TABLE;
        if(y==1&&between(a,6,14)&&between(q,6,24)&&(q%8==2||q%8==7))return z>0?BENCH_N:BENCH_S;
        if(y==2&&(a==7||a==13)&&between(q,8,24)&&q%8==0)return CANDLE_LIGHT;
        if(y==1&&between(a,6,15)&&z==27)return TABLE;
        if(y==2&&a%4==0&&a>=8&&z==27)return ARCANE_BOOKS;
        if(a==18&&q%10==0&&y<=roof(a,q)-3)return y%10==0?TRIM:COLUMN;
        if(q%10==0&&y>=roof(a,q)-5&&y<=roof(a,q)-3)return BEAM;
        if(a==0&&q%12==6&&between(y,13,roof(a,q)-6))return CHAIN;
        if(q%12==6&&y==12&&a<=3)return BRASS;
        if(q%12==6&&y==11&&(a==0||a==3))return ARCANE_LAMP;
        if(a==19&&q%10==5&&between(y,5,11))return BANNER;
        return null;
    }
}
