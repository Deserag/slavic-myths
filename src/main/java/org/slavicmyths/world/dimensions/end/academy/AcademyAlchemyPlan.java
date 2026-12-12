package org.slavicmyths.world.dimensions.end.academy;

import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;

/** Five-island campus: three-storey laboratory, underground reactor and twin two-level conservatories. */
public final class AcademyAlchemyPlan implements AcademyVoxelPlan {
    public static final int RX=100,RZ=64,BOTTOM=-40,TOP=58;
    private final long seed;
    public AcademyAlchemyPlan(long seed){this.seed=seed;}
    private static boolean between(int v,int a,int b){return v>=a&&v<=b;}
    private static boolean core(int a,int q){return a<=44&&q<=32;}
    private static boolean garden(int a,int q){return between(a,45,90)&&q<=28&&a+q<=115;}
    private static boolean body(int a,int q){return core(a,q)||garden(a,q);}
    private static AcademyMainPlan.Material floor(int a,int q){return a%8==0||q%8==0?TRIM:(a/4+q/4)%2==0?FLOOR:DARK_TILE;}
    private static int roof(int a,int q){return a<=14?54-q/2:43-q/4;}
    private static int glassRoof(int q){return 29-q*q/72;}
    private static boolean lane(int a,int z,int f){return between(a,f%2==0?33:39,f%2==0?35:41)&&between(z,-5,4);}
    private static int step(int z,int f){return f%2==0?z+6:5-z;}
    private static AcademyMainPlan.Material stair(int a,int y,int z){
        for(int f=0;f<3;f++)if(lane(a,z,f)){
            int at=-10+10*f+step(z,f);
            if(y==at)return f%2==0?STAIR_SOUTH:STAIR_NORTH;
            if(y==at-1&&Math.floorMod(y,10)!=0)return TRIM;
        }
        return null;
    }
    private static boolean stairAir(int a,int y,int z){
        for(int f=0;f<3;f++)if(lane(a,z,f)){
            int at=-10+10*f+step(z,f);
            if(y>at&&y<=at+3)return true;
        }
        return false;
    }
    private static boolean opening(int a,int y,int z){return Math.floorMod(y,10)==0&&stair(a,y,z)==null&&stairAir(a,y,z);}
    private static boolean guard(int a,int y,int z){
        int f=y-1;return Math.floorMod(y,10)==1&&stair(a,f,z)==null&&!opening(a,f,z)&&(opening(a-1,f,z)||opening(a+1,f,z)||opening(a,f,z-1)||opening(a,f,z+1));
    }
    private static String use(int f,int x,int z){
        boolean e=x>0,n=z<0;
        return switch(f){
            case -1 -> n?(e?"Изолятор образцов":"Запретная лаборатория"):(e?"Хранилище реагентов":"Мастерская реакторов");
            case 0 -> n?(e?"Хранилище ингредиентов":"Учебная лаборатория"):(e?"Подготовка зелий":"Рабочая лаборатория");
            case 1 -> n?(e?"Лаборатория растений":"Анализ веществ"):(e?"Кристаллография":"Лаборатория эликсиров");
            default -> n?(e?"Архив формул":"Кабинет наставника"):(e?"Исследования пустоты":"Артефактология");
        };
    }
    public String roomName(int x,int y,int z){return Math.abs(x)>=45?(x<0?"Западная оранжерея":"Восточная оранжерея"):use(Math.floorDiv(y,10),x,z);}
    private static AcademyMainPlan.Material door(int z,int l){return z>0?(l==1?DOOR_SOUTH_LOWER:DOOR_SOUTH_UPPER):(l==1?DOOR_NORTH_LOWER:DOOR_NORTH_UPPER);}
    public AcademyMainPlan.Material material(int x,int y,int z){
        int a=Math.abs(x),q=Math.abs(z),l=Math.floorMod(y,10),f=Math.floorDiv(y,10);
        if(a>RX||q>RZ||y<BOTTOM||y>TOP)return null;
        double r=Math.sqrt(x*x/10000.0+z*z/4096.0);
        int bottom=body(a,q)?-15-(int)(22*Math.max(0,1-r)):r<=1?-2-(int)(35*Math.pow(1-r,.7)):1;
        if(y<bottom)return null;
        if(y<-10||y<0&&!core(a,q)){
            if(y<-4&&y>bottom+1&&Math.floorMod(seed+x*31L+z*13L+y*17L,79)==0)return AMETHYST;
            return ROCK;
        }
        if(!body(a,q)){
            if(y==0)return a<=8?TILE:LAND;
            if(a<=9&&q>=33&&q<=39&&y<=18){
                int peak=18-a/2;
                if(a>=7&&y<=peak)return y%5==0?TRIM:STONE_RIB;
                if(y==peak||y==peak-1)return q==39?TRIM:ROOF_TEAL;
            }
            if(a==10&&q==44&&y<=4)return y==4?ARCANE_LAMP:y==3?CHISELED:TRIM;
            if(a>=18&&a<=22&&q==38&&y<=2)return AMETHYST;
            return null;
        }
        if(garden(a,q))return greenhouse(x,y,z);
        if(y==-10||y==0&&a<=7)return floor(a,q);
        int roof=roof(a,q),next=roof(a,Math.min(32,q+1));
        if(y>roof){
            if(q==32&&a==0&&y<=58)return y==58?BRASS:ROOF_TEAL;
            return null;
        }
        if(y>=next-1)return a%11==0||q==32?TRIM:ROOF_TEAL;
        if(a==44||q==32||a==14&&y>roof(15,q)){
            if(q==32&&a<=5&&y>=1&&y<=9)return null;
            if(a==44&&q<=5&&y>=1&&y<=15&&l>=1&&l<=5)return null;
            int d=(q==32?Math.floorMod(a,11):Math.floorMod(q,11))-5;
            if(y>=1&&l>=3&&l<=8&&Math.abs(d)<=(l>=7?8-l:2))return d==0?MULLION:l==3?WINDOW_AMBER:WINDOW_VIOLET;
            if(q==32&&a>=9&&a<=11&&between(y,13,22))return BANNER;
            return l==0||l==9?TRIM:Math.abs(d)==5?STONE_RIB:BRICK;
        }
        if(a<=7)return hall(a,y,z);
        var st=stair(a,y,z);if(st!=null)return st;
        if(stairAir(a,y,z))return null;
        if(l==0&&y<=20)return floor(a,q);
        if(y>=30){
            if(a%11==0&&y>=roof-4)return BEAM;
            return null;
        }
        if(q<=5){
            if(guard(a,y,z))return FENCE;
            if(q==5&&l==3&&a==19)return z>0?ROOM_SIGN_N:ROOM_SIGN_S;
            if(q==5&&l==1&&a==9)return ARCANE_LAMP;
            if(l==8&&a%11==0)return BEAM;
            return null;
        }
        if(q==6){
            if(a>=32&&a<=41&&l<=4)return null;
            if(a==18&&l<=2)return door(z,l);
            return l==9?BEAM:BRICK;
        }
        if(a==30)return l==9?BEAM:BRICK;
        if(a>=31){
            if(l==1&&q==14&&a==35)return TABLE;
            if(l==2&&q==14&&a==35)return ARCANE_BOOKS;
            if(l<=3&&q==26&&between(a,34,40))return BOOK_CASE;
            if(l==1&&a==41&&q==24)return ARCANE_LAMP;
            return null;
        }
        if(q>=31)return null;
        // Clear central combat space of the forbidden laboratory; retain perimeter equipment and access.
        if(x<0&&z<0&&y>=-9&&y<=-1&&a>=9&&a<=28&&q>=7&&q<=30)return null;
        if(l==9&&(a==8||a==29||q%8==0))return BEAM;
        if(a==8||a==29){
            if(l<=4&&between(q,10,28)&&q%6<=3)return (f==-1||f==0)&&x>0?BARREL:LIBRARY_SHELF_Z;
            if(l==1&&(q==9||q==27))return ARCANE_LAMP;
        }
        if(l==1&&z==11&&x>=13&&x<=17)return switch(x){case 13->MECH_ENERGY_CORE;case 14,16->MECH_CONDUIT;case 15->MECH_ENERGY_CELL;default->MECH_REACTOR;};
        if(l==1&&x==14&&z==12)return MECH_CONTAINMENT;
        String t=use(f,x,z);
        if(t.contains("Хранилище")||t.equals("Архив формул")){
            if(l<=3&&(a==12||a==25)&&between(q,12,26)&&q%7<=4)return l==3?BEAM:f==2?LIBRARY_SHELF_Z:BARREL;
            if(l==1&&between(a,15,21)&&q==22)return TABLE;
            if(l==2&&(a==16||a==20)&&q==22)return ARCANE_BOOKS;
            if(l==1&&a==19&&q==23)return CHAIR_N;
            if(l==1&&a==23&&q==28)return CRATE;
        }else if(t.equals("Изолятор образцов")){
            if((a==12||a==25)&&between(q,13,26)&&q%7<=3){
                if(l==1)return CHISELED;
                if(l==2)return q%7==1?ARCANE_CORE:WINDOW_VIOLET;
                if(l==3)return GLASS;
                if(l==4)return TRIM;
            }
            if(l==1&&between(a,15,21)&&q==22)return TABLE;
            if(l==2&&a==18&&q==22)return ARCANE_ORRERY;
        }else{
            if(l==1&&(a==12||a==24)&&between(q,12,28)&&q%8<=4)return q%8==0?CAULDRON:q%8==4?FURNACE:TABLE;
            if(l==2&&(a==12||a==24)&&between(q,12,28)&&q%8==2)return BREWING;
            if(l==2&&(a==12||a==24)&&between(q,12,28)&&q%8==3)return ARCANE_BOOKS;
            if(l==1&&between(a,16,20)&&q==22)return TABLE;
            if(l==2&&a==18&&q==22)return f>=1||f<0?ARCANE_ORRERY:ARCANE_BOOKS;
            if(l==1&&(a==16||a==20)&&q==23)return z>0?CHAIR_N:CHAIR_S;
            if(l==1&&a==18&&q==28)return f<0||f==2?ENCHANT:LECTERN;
            if(l>=3&&l<=5&&q==30&&between(a,16,20))return l==5||a==16||a==20?BEAM:ARCANE_DIAGRAM;
            if(l==1&&a==27&&q==26)return CRATE;
            if(l==1&&a==10&&q==27)return CAULDRON;
        }
        return null;
    }
    private AcademyMainPlan.Material hall(int a,int y,int z){
        int q=Math.abs(z),l=Math.floorMod(y,10);
        if(y<0){
            if(a==7&&q>5)return BRICK;
            if(q==21&&a<=2&&between(y,-9,-8))return CHISELED;
            if(q==21&&a<=1&&between(y,-7,-3))return ARCANE_CORE;
            if(q==21&&a==0&&y==-2)return ARCANE_TIP_UP;
            if(q==21&&a==0&&y==-1)return CHAIN;
            if(a==5&&q>=12&&q%6==0&&y==-9)return ARCANE_LAMP;
            return null;
        }
        if(l==0&&y<=20)return floor(a,q);
        if(a==7&&q>5)return l==0||l==9?TRIM:BRICK;
        if(y<30){
            if(l==1&&a==5&&q%10==5)return BENCH_N;
            if(l==1&&a==6&&q%10==0&&q>=10)return ARCANE_LAMP;
            if(l==8&&q%10==0)return STONE_RIB;
        }else if(q%8==0&&y>=roof(a,q)-5)return STONE_RIB;
        return null;
    }
    private static boolean atrium(int a,int q){return between(a,55,80)&&between(q,8,17);}
    private static boolean atriumEdge(int a,int q){return !atrium(a,q)&&(atrium(a-1,q)||atrium(a+1,q)||atrium(a,q-1)||atrium(a,q+1));}
    private AcademyMainPlan.Material greenhouse(int x,int y,int z){
        int a=Math.abs(x),q=Math.abs(z),r=glassRoof(q);
        if(y<0)return ROCK;
        if(y>r)return null;
        if(y==0)return floor(a,q);
        boolean edge=a==90||q==28||a+q==115;
        if(y>=glassRoof(Math.min(28,q+1))-1||edge){
            if(a%7==3||q%7==0||y==10||y==1)return STONE_RIB;
            return (a+q)%13==0?WINDOW_VIOLET:GLASS;
        }
        if(y==10)return atrium(a,q)?null:floor(a,q);
        if(y>=11&&atriumEdge(a,q))return y==11?FENCE:null;
        if(y>=10&&atrium(a,q))return null;
        // Walkways along the central axis, perimeter and between planter rows.
        int l=y<10?y:y-10;
        if(q<=4||a<=48||a>=87)return null;
        if(y<10&&a==70&&between(q,5,24)){
            if(y==1)return q==5||q==24?TRIM:WATER;
            return null;
        }
        if(y==1&&(a==69||a==71)&&between(q,5,24))return TRIM;
        if((a==52||a==58||a==64||a==76||a==82)&&between(q,7,24)&&q%6<=3){
            if(l==1)return q%6==0?CHISELED:MOSS_PLANTER;
            if(l==2)return q%6==0?ARCANE_LAMP:switch((int)Math.floorMod(seed+x*31L+z*17L+y,5)){case 0->POTTED_FERN;case 1->POTTED_WARPED_ROOTS;case 2->POTTED_CRIMSON_ROOTS;case 3->POTTED_ALLIUM;default->POTTED_AZURE_BLUET;};
        }
        if(l==1&&(a==50||a==85)&&q==22)return TABLE;
        if(l==2&&(a==50||a==85)&&q==22)return ARCANE_BOOKS;
        if(l==1&&a==85&&q==18)return BARREL;
        if(l==1&&a==50&&q==18)return CAULDRON;
        if(l>=4&&l<=6&&a%7==3&&q==25)return CHAIN;
        return null;
    }
}
