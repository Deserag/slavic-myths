package org.slavicmyths.world.dimensions.end.academy;

import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;

/** Independently inhabited research tower, its island and themed crown. */
public final class AcademyResearchPlan implements AcademyVoxelPlan {
    public static final int R=35,BOTTOM=-38,TOP=92;
    public enum Kind {
        ELEMENTS(6,"Стихии"),SPACE(7,"Пространство"),RUNES(6,"Руны и конструкты"),LIFE(5,"Жизненная магия");
        public final int floors;public final String label;
        Kind(int floors,String label){this.floors=floors;this.label=label;}
    }
    private final Kind kind;
    private final long seed;
    public AcademyResearchPlan(Kind kind,long seed){this.kind=kind;this.seed=seed;}
    public Kind kind(){return kind;}
    private static boolean range(int n,int a,int b){return n>=a&&n<=b;}
    private static boolean foot(int a,int q,int r){return a<=r&&q<=r&&a+q<=r+12;}
    private static AcademyMainPlan.Material floor(int a,int q){
        return a%8==0||q%8==0?TRIM:(a/4+q/4)%2==0?FLOOR:DARK_TILE;
    }
    private static boolean lane(int x,int z,int f){return range(x,f%2==0?9:14,f%2==0?11:16)&&range(z,-5,4);}
    private static int step(int z,int f){return f%2==0?z+6:5-z;}
    private AcademyMainPlan.Material stairs(int x,int y,int z){
        for(int f=0;f<kind.floors-1;f++)if(lane(x,z,f)){
            int at=f*10+step(z,f);
            if(y==at)return f%2==0?STAIR_SOUTH:STAIR_NORTH;
            if(y==at-1&&Math.floorMod(y,10)!=0)return TRIM;
        }
        return null;
    }
    private boolean stairAir(int x,int y,int z){
        for(int f=0;f<kind.floors-1;f++)if(lane(x,z,f)){
            int at=f*10+step(z,f);
            if(y>at&&y<=at+3)return true;
        }
        return false;
    }
    private boolean opening(int x,int y,int z){return y%10==0&&stairs(x,y,z)==null&&stairAir(x,y,z);}
    private boolean guard(int x,int y,int z){
        int f=y-1;
        return y%10==1&&stairs(x,f,z)==null&&!opening(x,f,z)&&(opening(x-1,f,z)||opening(x+1,f,z)||opening(x,f,z-1)||opening(x,f,z+1));
    }
    public String roomName(int x,int y,int z){
        int f=Math.max(0,Math.min(kind.floors-1,Math.floorDiv(y,10)));
        return switch(kind){
            case ELEMENTS -> new String[]{"Зал стихий","Кафедра огня","Кафедра воды","Кафедра земли","Кафедра воздуха","Синтез стихий"}[f];
            case SPACE -> new String[]{"Зал координат","Портальная лаборатория","Кафедра геометрии","Картография пустоты","Измерительные приборы","Хранилище формул","Звёздный зал"}[f];
            case RUNES -> new String[]{"Мастерская конструктов","Рунная гравировка","Сборочный цех","Испытательный зал","Архив рун","Сердце конструкта"}[f];
            case LIFE -> new String[]{"Зал жизненной магии","Культивационная","Лаборатория образцов","Кафедра восстановления","Сад жизненной силы"}[f];
        };
    }
    public AcademyMainPlan.Material material(int x,int y,int z){
        int a=Math.abs(x),q=Math.abs(z),l=Math.floorMod(y,10),f=Math.floorDiv(y,10),top=kind.floors*10;
        if(a>R||q>R||y<BOTTOM||y>TOP)return null;
        double r=Math.sqrt(x*x+z*z)/R;
        if(r>1&&!foot(a,q,20))return null;
        int bottom=-2-(int)(34*Math.pow(Math.max(0,1-r),.65));
        if(foot(a,q,20))bottom=Math.min(bottom,-14);
        if(y<bottom)return null;
        if(y<0)return y<bottom+4&&Math.floorMod(seed+x*31L+z*13L+y*17L,37L)==0?AMETHYST:ROCK;
        if(y==0)return foot(a,q,20)?floor(a,q):a<=6||q<=6?TILE:LAND;
        if(y>top)return crown(x,y-top,z);
        if(!foot(a,q,20)){
            // Rooted buttresses differ by discipline, and the entrance porch is open at both ends.
            if(a<=8&&range(q,21,25)&&y<=15){
                if(a>=6&&y<=14)return y%5==0?TRIM:STONE_RIB;
                if(y==15-a/3||y==14-a/3)return ROOF_TEAL;
            }
            int reach=kind==Kind.RUNES?27-y/12:24-y/20;
            if((a>=20&&q<=2||q>=20&&a<=2||a>=14&&q>=14&&Math.abs(a-q)<=1)&&foot(a,q,reach)&&y<=top-5)return y%10==0?TRIM:kind==Kind.RUNES?STONE_RIB:TUFF;
            if(y<=3&&a==9&&q==25)return y==3?ARCANE_LAMP:y==2?CHISELED:TRIM;
            if(y<=2&&a>=25&&q%9==0)return AMETHYST;
            return null;
        }
        if(!foot(a,q,19)){
            if(q==20&&a<=4&&y<=6)return null;
            if(l==0||l==9)return TRIM;
            if(a+q>=29)return l==1||l==8?TUFF:STONE_RIB;
            int d=(a==20?q:a)%10;
            if(l>=3&&l<=7&&range(d,2,6)){
                if(d==4)return MULLION;
                return kind==Kind.ELEMENTS?elementGlass(f,x,z):kind==Kind.LIFE?GLASS:WINDOW_VIOLET;
            }
            if(q==20&&a==8&&range(l,3,7))return BANNER;
            return Math.floorMod(seed+x*31L+z*13L+y*17L,41L)==0?CHISELED:BRICK;
        }
        var st=stairs(x,y,z);if(st!=null)return st;
        if(stairAir(x,y,z))return null;
        if(l==0){
            int d=a*a+q*q;
            return range(d,30,44)||d<30&&(a==q||a==0||q==0)?PURPLE_RUNE:floor(a,q);
        }
        if(y>=top)return null;
        if(guard(x,y,z))return FENCE;
        if(kind==Kind.SPACE&&f==6&&a<=15&&q<=15&&l>=1&&l<=7)return null;
        if(q<=6){
            if(l==1&&x==-16&&q==5)return ARCANE_LAMP;
            if(l==1&&x==-10&&q==5)return BENCH_N;
            if(l==8&&a%8==0)return BEAM;
            return null;
        }
        // Compact demonstration circuit; preserve the central walking aisle and stairs.
        if(l==1&&z==7&&x>=-8&&x<=-4)return switch(x){case -8->MECH_ENERGY_CORE;case -7,-5->MECH_CONDUIT;case -6->MECH_ENERGY_CELL;default->MECH_ACTIVATOR;};
        if(l==1&&x==-5&&z==8)return switch(kind){case ELEMENTS->MECH_ELEMENT_ALTAR;case SPACE->MECH_ANCHOR;case RUNES->MECH_RUNE_DESK;case LIFE->MECH_CULTIVATOR;};
        if(kind==Kind.SPACE&&l==1&&x==-8&&z==8)return MECH_PORTAL;
        if(kind==Kind.SPACE&&l==1&&x==-6&&z>=8&&z<=14)return MECH_CONDUIT;
        if(kind==Kind.SPACE&&l==1&&x==-6&&z==15)return MECH_PORTAL;
        // Every level has study furniture, instruments, labelled thematic installations and clear aisles.
        if(a==18&&q<=12&&l<=4)return l==4?BEAM:LIBRARY_SHELF_Z;
        if(q==18&&a<=10&&a%5<=2&&l<=3)return BOOK_CASE;
        if(l==1&&(a==5||a==15)&&range(q,9,16)&&q%5<=1)return TABLE;
        if(l==2&&(a==5||a==15)&&q==10)return ARCANE_BOOKS;
        if(l==1&&(a==4||a==14)&&q==10)return x>0?CHAIR_E:CHAIR_W;
        if(l==1&&a==17&&q==10)return ARCANE_LAMP;
        if(l==9&&(a==18||q==18||q==12))return BEAM;
        if(a<=2||q==7)return null;
        if(l>=3&&l<=5&&a==17&&q==12)return ARCANE_DIAGRAM;
        if(l==1&&a==9&&q==17)return CRATE;
        if(l==1&&a==12&&q==14)return CABINET;
        return switch(kind){
            case ELEMENTS -> elements(f,x,z,l);
            case SPACE -> space(f,x,z,l);
            case RUNES -> runes(f,x,z,l);
            case LIFE -> life(f,x,z,l);
        };
    }
    private static AcademyMainPlan.Material elementGlass(int f,int x,int z){
        return switch(f==0?(x>0?z>0?1:2:z>0?3:4):f){
            case 1->WINDOW_AMBER;case 2->GLASS;case 3->WINDOW_GREEN;case 4->WINDOW_LIGHT;default->WINDOW_VIOLET;
        };
    }
    private static AcademyMainPlan.Material elements(int f,int x,int z,int l){
        int a=Math.abs(x),q=Math.abs(z),k=f==0?(x>0?z>0?1:2:z>0?3:4):f;
        if(a==8&&q==12){
            if(l==1)return CHISELED;
            if(l==2)return switch(k){case 1->MAGMA;case 2->BLUE_ICE;case 3->MOSS_PLANTER;case 4->WINDOW_LIGHT;default->ARCANE_CORE;};
            if(l==3)return k==1?ARCANE_LAMP:ARCANE_TIP_UP;
        }
        if(a==12&&range(q,8,11)&&l==1)return switch(k){case 1->FURNACE;case 2->CAULDRON;case 3->MOSS_PLANTER;case 4->ARCANE_ORRERY;default->ENCHANT;};
        if(a==12&&range(q,8,11)&&l==2&&k==3)return POTTED_FERN;
        if(a==8&&q==16&&l==1)return TABLE;
        if(a==8&&q==16&&l==2)return BREWING;
        return null;
    }
    private static AcademyMainPlan.Material space(int f,int x,int z,int l){
        int a=Math.abs(x),q=Math.abs(z);
        // Framed non-functional portal and armillary installations, not live teleporters.
        if(q==12&&range(a,7,13)){
            if(l==1)return CHISELED;
            if(l==2||l==7||a==7||a==13&&l<=7)return l<=7?BRASS:null;
            if(range(l,3,6)&&a==10)return ARCANE_CORE;
        }
        if(a==9&&q==16&&l==1)return TABLE;
        if(a==9&&q==16&&l==2)return f%2==0?ARCANE_ORRERY:LIBRARY_ATLAS;
        if(a==12&&q==17&&l==1)return LECTERN;
        return null;
    }
    private static AcademyMainPlan.Material runes(int f,int x,int z,int l){
        int a=Math.abs(x),q=Math.abs(z);
        if(a==8&&q==12&&l==1)return SMITHING;
        if(a==8&&q==13&&l==1)return ANVIL;
        if(a==8&&q==14&&l==1)return FURNACE;
        if(a==12&&q==12){
            if(l==1)return CHISELED;
            if(l==2||l==3)return STONE_RIB;
            if(l==4)return ARCANE_CORE;
            if(l==5)return CHISELED;
        }
        if(range(a,11,13)&&q==12&&l==4)return STONE_RIB;
        if(a==11&&q==12&&l==3||a==13&&q==12&&l==3)return COLUMN;
        if(a==8&&q==17&&l==1)return WEAPON_RACK_N;
        if(a==10&&q==17&&l==1)return TARGET;
        return null;
    }
    private static AcademyMainPlan.Material life(int f,int x,int z,int l){
        int a=Math.abs(x),q=Math.abs(z);
        if((a==8||a==12)&&range(q,8,16)&&q%4<=1){
            if(l==1)return MOSS_PLANTER;
            if(l==2)return switch((a+q+f)%5){case 0->POTTED_FERN;case 1->POTTED_WARPED_ROOTS;case 2->POTTED_CRIMSON_ROOTS;case 3->POTTED_ALLIUM;default->POTTED_AZURE_BLUET;};
        }
        if(a==9&&q==14&&l==1)return CAULDRON;
        if(a==10&&q==16&&l==1)return TABLE;
        if(a==10&&q==16&&l==2)return BREWING;
        if(a==12&&q==17&&l==1)return LECTERN;
        return null;
    }
    private AcademyMainPlan.Material crown(int x,int h,int z){
        int a=Math.abs(x),q=Math.abs(z),d=x*x+z*z;
        return switch(kind){
            case ELEMENTS -> {
                int r=20-(h-1)/2;
                if(h<=18&&foot(a,q,r)&&!foot(a,q,r-1))yield h%5==0?TRIM:ROOF_TEAL;
                if(h==3&&foot(a,q,19)&&!foot(a,q,16))yield BRASS;
                if(h<=16&&a==8&&q==8)yield h==16?ARCANE_LAMP:STONE_RIB;
                if(h<=21&&a==0&&q==0)yield h==21?BRASS:ARCANE_CORE;
                yield null;
            }
            case SPACE -> {
                if(h<=18&&(a==12&&q<=1||q==12&&a<=1))yield h%6==0?BRASS:STONE_RIB;
                if((h==9||h==17)&&range(d,180,220))yield BRASS;
                if(h>=5&&h<=17&&a+q<=(h==5||h==17?0:2))yield h==5?ARCANE_TIP_DOWN:h==17?ARCANE_TIP_UP:ARCANE_CORE;
                if(h<=22&&a==0&&q==0)yield h==22?BRASS:CHAIN;
                yield null;
            }
            case RUNES -> {
                int r=20-h/2;
                if(h<=20&&foot(a,q,r)&&!foot(a,q,r-1))yield h%5==0?TRIM:STONE_RIB;
                if(h<=18&&a==q&&a>=5&&a<=12)yield BRICK;
                if(h<=23&&a<=1&&q<=1)yield h==23?BRASS:ARCANE_CORE;
                yield null;
            }
            case LIFE -> {
                int r=20-h/2;
                if(h<=20&&foot(a,q,r)&&!foot(a,q,r-1))yield a%5==0||q%5==0?STONE_RIB:GLASS;
                if(h==1&&(a==8||a==12)&&range(q,8,14)&&q%3==0)yield MOSS_PLANTER;
                if(h==2&&(a==8||a==12)&&range(q,8,14)&&q%3==0)yield POTTED_ALLIUM;
                if(h<=18&&a==0&&q==0)yield h==18?ARCANE_TIP_UP:ARCANE_CORE;
                yield null;
            }
        };
    }
}
