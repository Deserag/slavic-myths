package org.slavicmyths.world.dimensions.end.academy;

import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;

/** Four excavated storeys inside the main island. Null means carved air, not an absent structure. */
public final class AcademyUndergroundPlan {
    public static final int BOTTOM=-54,STOREY=12,LEVELS=4;
    private static final int[] RX={0,60,52,44,38},RZ={0,56,42,36,30};
    private final long seed;
    public AcademyUndergroundPlan(long seed){this.seed=seed;}
    private static boolean range(int v,int a,int b){return v>=a&&v<=b;}
    private static boolean foot(int a,int q,int n,int pad){
        return a<=RX[n]+pad&&q<=RZ[n]+pad&&a+q<=RX[n]+RZ[n]-10+2*pad;
    }
    private static int level(int y){return -Math.floorDiv(y,STOREY);}
    public int foundationBottom(int x,int z,int natural){
        int a=Math.abs(x),q=Math.abs(z),bottom=natural;
        for(int n=1;n<=LEVELS;n++){
            if(foot(a,q,n,4))bottom=Math.min(bottom,-n*STOREY-4);
            else if(foot(a,q,n,7))bottom=Math.min(bottom,-n*STOREY-1);
        }
        return bottom;
    }
    public boolean contains(int x,int y,int z){
        int n=level(y);return n>=1&&n<=LEVELS&&foot(Math.abs(x),Math.abs(z),n,0);
    }
    private static boolean entryLane(int x,int z){return range(x,-30,-28)&&range(z,43,54);}
    private static int entryStep(int z){return -12+z-42;}
    private static boolean lane(int x,int z,int f){return range(x,f%2==0?24:30,f%2==0?26:32)&&range(z,-5,6);}
    private static int step(int z,int f){return f%2==0?z+6:7-z;}
    private static AcademyMainPlan.Material stair(int x,int y,int z){
        if(entryLane(x,z)){
            int at=entryStep(z);
            if(y==at)return STAIR_SOUTH;
            if(y==at-1&&y!=-12)return TRIM;
        }
        for(int f=0;f<3;f++)if(lane(x,z,f)){
            int at=-48+f*12+step(z,f);
            if(y==at)return f%2==0?STAIR_SOUTH:STAIR_NORTH;
            if(y==at-1&&Math.floorMod(y,12)!=0)return TRIM;
        }
        return null;
    }
    private static boolean stairAir(int x,int y,int z){
        if(entryLane(x,z)){int at=entryStep(z);if(y>at&&y<=at+3)return true;}
        for(int f=0;f<3;f++)if(lane(x,z,f)){
            int at=-48+f*12+step(z,f);
            if(y>at&&y<=at+3)return true;
        }
        return false;
    }
    private static boolean opening(int x,int y,int z){return Math.floorMod(y,12)==0&&stair(x,y,z)==null&&stairAir(x,y,z);}
    private static boolean guard(int x,int y,int z){
        int f=y-1;return Math.floorMod(y,12)==1&&stair(x,f,z)==null&&!opening(x,f,z)&&(opening(x-1,f,z)||opening(x+1,f,z)||opening(x,f,z-1)||opening(x,f,z+1));
    }
    public boolean surfaceOverride(int x,int y,int z){
        return range(y,0,3)&&(entryLane(x,z)&&(stair(x,y,z)!=null||stairAir(x,y,z))||y==1&&range(x,-31,-27)&&range(z,42,55)&&guard(x,y,z));
    }
    public AcademyMainPlan.Material surface(int x,int y,int z){
        if(guard(x,y,z))return FENCE;
        return stair(x,y,z);
    }
    private static AcademyMainPlan.Material floor(int a,int q){
        return a%8==0||q%8==0?TRIM:((a/4+q/4)&1)==0?FLOOR:DARK_TILE;
    }
    private static AcademyMainPlan.Material door(int z,int l){
        return z>0?(l==1?DOOR_SOUTH_LOWER:DOOR_SOUTH_UPPER):(l==1?DOOR_NORTH_LOWER:DOOR_NORTH_UPPER);
    }
    public String roomName(int x,int y,int z){
        int n=level(y);boolean east=x>0,north=z<0;
        return switch(n){
            case 1 -> north?(east?"Распределительный узел":"Ремонтная мастерская"):(east?"Склад материалов":"Техническая станция");
            case 2 -> north?(east?"Изолятор существ":"Лаборатория пустоты"):(east?"Камеры образцов":"Запретная алхимия");
            case 3 -> north?(east?"Хранилище реликвий":"Архив запретных формул"):(east?"Камера стабилизации":"Хранилище артефактов");
            default -> "Зал древнего ядра";
        };
    }
    public AcademyMainPlan.Material material(int x,int y,int z){
        int n=level(y),a=Math.abs(x),q=Math.abs(z),l=Math.floorMod(y,12);
        if(n<1||n>4||!foot(a,q,n,0))return null;
        var st=stair(x,y,z);if(st!=null)return st;
        if(stairAir(x,y,z))return null;
        if(l==0){
            if(n==4){int d=x*x+z*z;if(range(d,125,155)||range(d,290,320)||d<125&&(a==q||a==0||q==0))return PURPLE_RUNE;}
            return floor(a,q);
        }
        if(!foot(a,q,n,-1))return l==1||l==11?TRIM:l%5==0||a%8==0&&q%8==0?STONE_RIB:BRICK;
        if(guard(x,y,z))return FENCE;
        // Full twelve-block height in the deepest chamber; stairs and their landings stay clear.
        if(n==4)return arena(x,y,z,l);
        if(q<=6||a<=6){
            if(q==5&&a==18&&l==3)return z>0?ROOM_SIGN_N:ROOM_SIGN_S;
            if(q==6&&a>6&&!(x>=23&&x<=33)){
                if(a==17&&l<=2)return door(z,l);
                if(range(a,15,19)&&l==3)return TRIM;
                return l==11?BEAM:BRICK;
            }
            if(a==6&&q>6){
                if(q==15&&l<=4)return null;
                return l==11?BEAM:BRICK;
            }
            if(q==4&&a%16==8&&l==1)return ARCANE_LAMP;
            if(a==4&&q%16==8&&l==1)return ARCANE_LAMP;
            if(l==10&&(a%12==0||q%12==0))return STONE_RIB;
            return null;
        }
        // Keep the entire service staircase and the outer room aisles free.
        if(x>=23&&x<=33&&q<=9)return null;
        if(n==1&&x<0&&range(a,25,33)&&z>=40)return null;
        if(a>=RX[n]-2||q>=RZ[n]-2)return null;
        if(l==11&&(a%12==0||q%12==0))return BEAM;
        if(l>=1&&l<=9&&a%16==8&&q%14==7)return l==1||l==9?TRIM:COLUMN;
        if(l==1&&a%12==9&&q%12==9)return ARCANE_LAMP;
        if(l<=4&&a==9&&range(q,10,RZ[n]-5)&&q%7<=4)return n==3?LIBRARY_SHELF_Z:BARREL;
        if(l==1&&a==12&&q%10==8)return CRATE;
        if(l==1&&z==20&&x>=13&&x<=18)return switch(x){case 13->MECH_ENERGY_CORE;case 14->MECH_CONDUIT;case 15->MECH_ENERGY_CELL;case 16->n==2?MECH_FAULT_CONDUIT:MECH_CONDUIT;case 17->n==2?MECH_FAULT_REACTOR:MECH_ABSORBER;default->MECH_CONTAINMENT;};
        if(l==1&&x==14&&z==21)return n==3?MECH_SEAL:MECH_CONTAINMENT;
        if(n==1)return technical(x,z,l);
        if(n==2)return laboratory(x,z,l);
        return vault(x,z,l);
    }
    private static AcademyMainPlan.Material technical(int x,int z,int l){
        int a=Math.abs(x),q=Math.abs(z);
        if(l==8&&a%12==3&&q>=10)return BRASS;
        if(l==7&&a%12==3&&q%10==0)return CHAIN;
        if(l==1&&a%12==4&&range(q%12,2,6))return q%12==2?FURNACE:q%12==6?ANVIL:TABLE;
        if(l==2&&a%12==4&&q%12==4)return ARCANE_ORRERY;
        if(l==1&&a%12==7&&q%9==4)return x>0?BARREL:CRATE;
        if(l==1&&a%12==1&&q%10==2)return SMITHING;
        return null;
    }
    private static AcademyMainPlan.Material laboratory(int x,int z,int l){
        int a=Math.abs(x),q=Math.abs(z),u=a%12,v=q%12;
        if(range(u,2,5)&&range(v,2,5)){
            if(l==1||l==6)return l==1?CHISELED:TRIM;
            if(range(l,2,5)){
                if(u==2||u==5||v==2||v==5)return x>0&&z<0?IRON_BARS:GLASS;
                if(u==3&&v==3)return l==5?ARCANE_TIP_UP:ARCANE_CORE;
            }
        }
        if(l==1&&u==8&&range(v,2,6))return v==2?CAULDRON:TABLE;
        if(l==2&&u==8&&v==4)return BREWING;
        if(l==2&&u==8&&v==5)return ARCANE_BOOKS;
        if(l==1&&u==9&&v==5)return x>0?CHAIR_W:CHAIR_E;
        if(l==1&&u==0&&v==8)return ENCHANT;
        return null;
    }
    private static AcademyMainPlan.Material vault(int x,int z,int l){
        int a=Math.abs(x),q=Math.abs(z),u=a%12,v=q%12;
        if(range(u,2,4)&&range(v,2,4)){
            if(l==1)return CHISELED;
            if(l==2)return u==3&&v==3?LIBRARY_CASE:GLASS;
            if(l==3)return u==3&&v==3?ARCANE_CORE:GLASS;
            if(l==4)return TRIM;
        }
        if(l<=4&&u==7&&range(v,2,6))return l==4?BEAM:LIBRARY_SHELF_Z;
        if(l==1&&u==10&&range(v,2,5))return TABLE;
        if(l==2&&u==10&&v==3)return ARCANE_BOOKS;
        if(l==2&&u==10&&v==4)return ARCANE_ORRERY;
        if(l==1&&u==11&&v==3)return x>0?CHAIR_W:CHAIR_E;
        return null;
    }
    private static AcademyMainPlan.Material arena(int x,int y,int z,int l){
        int a=Math.abs(x),q=Math.abs(z),d=x*x+z*z;
        if(a<=4&&q<=4&&l>=6&&l<=10){
            int r=l==6||l==10?1:3;
            if(a+q<=r)return l==6?ARCANE_TIP_DOWN:l==10?ARCANE_TIP_UP:ARCANE_CORE;
        }
        if(a==0&&q==0&&l==11)return CHAIN;
        if(range(d,20,30)&&l==9)return BRASS;
        if(range(d,55,70)&&l==10)return BRASS;
        if(a==q&&range(a,4,9)&&l==11)return CHAIN;
        if(range(a,18,21)&&q%10==0&&q>=10&&l<=10)return l==1||l==10?TRIM:COLUMN;
        if(l>=8&&q%10==0&&a>=18&&a<=22)return STONE_RIB;
        if(a==19&&q==15&&range(l,4,8))return BANNER;
        if(l==1&&a==21&&q==15)return ARCANE_LAMP;
        if(l==1&&a==18&&q==24)return CHISELED;
        if(l==2&&a==18&&q==24)return ARCANE_CORE;
        if(l==3&&a==18&&q==24)return ARCANE_TIP_UP;
        if(l==1&&a>=28&&a<=34&&q>=12&&q<=23&&q%6<=2)return TABLE;
        if(l==2&&a==30&&q==13)return ARCANE_ORRERY;
        if(l<=3&&a==35&&range(q,10,22))return LIBRARY_SHELF_Z;
        if(l==1&&q==27&&a%8==4)return ARCANE_LAMP;
        return null;
    }
}
