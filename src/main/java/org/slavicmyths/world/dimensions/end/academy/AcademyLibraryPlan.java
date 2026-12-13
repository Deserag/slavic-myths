package org.slavicmyths.world.dimensions.end.academy;

import static org.slavicmyths.world.dimensions.end.academy.AcademyMainPlan.Material.*;

/** Five-storey library with an open rotunda, enclosed reading wings and an underground archive. */
public final class AcademyLibraryPlan implements AcademyVoxelPlan {
    public static final int RX=74,RZ=58,BOTTOM=-38,TOP=82;
    private final long seed;
    public AcademyLibraryPlan(long seed){this.seed=seed;}
    private static boolean range(int x,int a,int b){return x>=a&&x<=b;}
    private static boolean center(int a,int q){return a<=24&&q<=30&&a+q<=48;}
    private static boolean wing(int a,int q){return a>=25&&a<=48&&q<=34;}
    private static boolean body(int a,int q){return center(a,q)||wing(a,q);}
    private static boolean hole(int a,int q){return a<=14&&q<=16&&a+q<=24;}
    private static boolean edge(int a,int q){return !hole(a,q)&&(hole(a-1,q)||hole(a,q-1)||a+q==26&&a<=15&&q<=17);}
    private static boolean outside(int a,int q){return !center(a+1,q)||!center(a,q+1);}
    private int bottom(int x,int z){
        int a=Math.abs(x),q=Math.abs(z);
        double r=Math.sqrt(x*x/5476.0+z*z/3364.0);
        if(body(a,q))return -15-(int)(21*Math.max(0,1-r));
        return r<=1?-3-(int)(32*Math.pow(1-r,.7)):1;
    }
    private static AcademyMainPlan.Material floor(int x,int z){
        int a=Math.abs(x),q=Math.abs(z);
        if(a%8==0||q%8==0)return TRIM;
        return ((a/4+q/4)&1)==0?FLOOR:DARK_TILE;
    }
    private static AcademyMainPlan.Material door(int z,int l){return z>0?(l==1?DOOR_SOUTH_LOWER:DOOR_SOUTH_UPPER):(l==1?DOOR_NORTH_LOWER:DOOR_NORTH_UPPER);}
    private static AcademyMainPlan.Material chair(int z){return z>0?CHAIR_S:CHAIR_N;}
    private static boolean lane(int a,int z,int f){
        return f%2==0 ? range(a,37,39)&&range(z,-4,5) : range(a,43,45)&&range(z,-5,4);
    }
    private static int step(int z,int f){return f%2==0?z+5:5-z;}
    private static AcademyMainPlan.Material stair(int a,int y,int z){
        for(int f=0;f<5;f++)if(lane(a,z,f)){
            int at=-10+f*10+step(z,f);
            if(y==at)return f%2==0?STAIR_SOUTH:STAIR_NORTH;
            if(y==at-1&&Math.floorMod(y,10)!=0)return TRIM;
        }
        return null;
    }
    private static boolean stairAir(int a,int y,int z){
        for(int f=0;f<5;f++)if(lane(a,z,f)){
            int at=-10+f*10+step(z,f);
            if(y>at&&y<=at+3)return true;
        }
        return false;
    }
    private static boolean stairOpening(int a,int y,int z){
        return Math.floorMod(y,10)==0&&stair(a,y,z)==null&&stairAir(a,y,z);
    }
    private static boolean stairGuard(int a,int y,int z){
        int floor=y-1;
        if(Math.floorMod(y,10)!=1||stair(a,floor,z)!=null||stairOpening(a,floor,z))return false;
        return stairOpening(a-1,floor,z)||stairOpening(a+1,floor,z)||stairOpening(a,floor,z-1)||stairOpening(a,floor,z+1);
    }
    private static String room(int f,int x,int z){
        boolean e=x>0,n=z<0;
        return switch(f){
            case -1 -> n?(e?"sealed":"forbidden"):(e?"conservation":"vault");
            case 0 -> n?(e?"catalog":"reception"):(e?"reading":"reading_small");
            case 1 -> n?(e?"natural":"history"):(e?"elements":"runes");
            case 2 -> n?(e?"maps":"research"):(e?"scriptorium":"restoration");
            case 3 -> n?(e?"chronicles":"manuscripts"):(e?"rare":"archive");
            default -> n?(e?"higher":"forbidden_study"):(e?"restricted":"scholars");
        };
    }
    public String roomName(int x,int y,int z){
        return switch(room(Math.floorDiv(y,10),x,z)){
            case "sealed" -> "Закрытый архив";case "forbidden" -> "Запретные труды";case "conservation" -> "Консервация книг";case "vault" -> "Хранилище рукописей";
            case "catalog" -> "Каталог фонда";case "reception" -> "Выдача книг";case "reading" -> "Читальный зал";case "reading_small" -> "Малый читальный зал";
            case "natural" -> "Природная магия";case "history" -> "История магии";case "elements" -> "Магия стихий";case "runes" -> "Рунические труды";
            case "maps" -> "Карты и атласы";case "research" -> "Кабинет исследований";case "scriptorium" -> "Скрипторий";case "restoration" -> "Реставрация книг";
            case "chronicles" -> "Древние хроники";case "manuscripts" -> "Рукописи";case "rare" -> "Редкие трактаты";case "archive" -> "Архив академии";
            case "higher" -> "Высшая магия";case "forbidden_study" -> "Запретные знания";case "restricted" -> "Закрытая секция";default -> "Кабинет учёных";
        };
    }
    private AcademyMainPlan.Material masonry(int x,int y,int z){
        int l=Math.floorMod(y,10);
        if(l==0||l==9)return TRIM;
        if(l==1)return TUFF;
        return Math.floorMod(seed+x*31L+y*17L+z*13L,83L)==0?CHISELED:BRICK;
    }
    private static AcademyMainPlan.Material glazing(int d,int l){
        int w=Math.abs(d);
        if(l>=3&&l<=8&&w<=(l>=7?8-l:2))return w==0&&l<7?MULLION:l==3?WINDOW_AMBER:GLASS;
        if(l>=2&&l<=8&&w==3)return TUFF;
        return null;
    }
    public AcademyMainPlan.Material material(int x,int y,int z){
        int a=Math.abs(x),q=Math.abs(z);
        if(a>RX||q>RZ||y<BOTTOM||y>TOP||y<bottom(x,z))return null;
        if(y<-10||y<0&&!body(a,q))return Math.floorMod(seed+x*31L+z*17L+y*13L,19L)==0?BRICK:ROCK;
        if(y==0&&!body(a,q))return a>=48&&q<=8||q>=30&&q<=35&&a<=24?TILE:LAND;
        if(y>0&&!body(a,q)){
            // Deep front stair portal and structural buttresses, grounded in the island.
            if(a>=49&&a<=55&&q>=7&&q<=10&&y<=22)return y%7==0?TRIM:q==8?COLUMN:TUFF;
            if(a>=49&&a<=55&&q<=10){
                int inner=15-q/2,peak=24-q/2;
                if(y==inner+1||y==inner+2)return y==inner+2?TRIM:STONE_RIB;
                if(y==peak||y==peak-1)return a==55?TRIM:ROOF_TEAL;
                if(a==55&&y>inner+2&&y<peak-1)return BRICK;
            }
            if(a>=49&&a<=52&&q>=12&&q<=34&&q%10<=1&&y<=52){
                int reach=y<20?4:y<40?3:2;
                if(a<=48+reach)return y%10==0?TRIM:STONE_RIB;
            }
            if(q>=35&&q<=38&&range(a,25,48)&&a%10<=1&&y<=52){
                int reach=y<20?4:y<40?3:2;
                if(q<=34+reach)return y%10==0?TRIM:TUFF;
            }
            // Corner finials rise directly from the wing buttresses, rather than floating over the eaves.
            if(range(a,49,53)&&range(q,31,35)&&y<=64){
                int rad=y<=48?2:y<=55?2:y<=60?1:0;
                if(Math.abs(a-51)<=rad&&Math.abs(q-33)<=rad)return y==64?BRASS:y>=49?ROOF_TEAL:y%10==0?TRIM:STONE_RIB;
            }
            // Spires are narrow, continuously supported from their bases, not inaccessible rooms.
            if(range(q,31,34)&&range(a,17,20)&&y<=64){
                int rad=y<=48?3:y<=56?2:y<=61?1:0;
                if(Math.abs(a-18)<=rad&&Math.abs(q-32)<=rad)return y==64?BRASS:y>48?ROOF_TEAL:y%10==0?TRIM:STONE_RIB;
            }
            if(a==60&&q==8&&y<=3)return y==3?ARCANE_LAMP:y==2?CHISELED:TRIM;
            return null;
        }
        if(wing(a,q))return wingMaterial(x,y,z);
        if(center(a,q))return rotunda(x,y,z);
        return null;
    }
    private static int domeRoof(int x,int z){
        double r=x*x/(24.0*24.0)+z*z/(30.0*30.0);
        return 52+(int)Math.floor(24*Math.sqrt(Math.max(0,1-r)));
    }
    private AcademyMainPlan.Material rotunda(int x,int y,int z){
        int a=Math.abs(x),q=Math.abs(z),l=Math.floorMod(y,10);
        if(y<0){
            if(y==-10)return floor(x,z);
            if(outside(a,q)){if(a==24&&q<=3)return null;return BRICK;}
            if((a==12||q==15)&&a>3&&q>3&&!(range(a,5,7)||range(q,5,7)))return BRICK;
            if(a<=3||q<=3)return null;
            if(a%8==4&&q%7<=3&&l<=5)return l==5?BEAM:LIBRARY_SHELF_X;
            if(a%8==6&&q%10==5&&l==1)return TABLE;
            if(a%8==6&&q%10==5&&l==2)return ARCANE_BOOKS;
            if(a==20&&q==6&&l==1)return ARCANE_LAMP;
            return null;
        }
        // A stepped dome with a crown lantern; a true shell, not a solid roof mass.
        if(y>=50){
            int roof=domeRoof(x,z);
            if(y>roof){
                if(a<=1&&q<=1&&y<=82)return y==82?BRASS:y==80?ARCANE_CORE:ROOF_TEAL;
                return null;
            }
            int neighbor=Math.min(domeRoof(a+1,q),domeRoof(a,q+1));
            if(y>=roof-2||y>=neighbor-1){
                if(a%8==0||q%10==0||a==q)return TRIM;
                if(y>=67&&y<=74&&(a%8>=2&&a%8<=5||q%10>=3&&q%10<=6))return WINDOW_VIOLET;
                return ROOF_TEAL;
            }
            if(outside(a,q)){
                if(y>=51&&y<=56&&q%10>=3&&q%10<=6)return WINDOW_VIOLET;
                return y%5==0?TRIM:BRICK;
            }
            if(a==20&&q%12<=1)return y%5==0?TRIM:COLUMN;
            if(q%12==0&&a<=20&&y>=roof-5)return STONE_RIB;
            if(a==0&&q==0&&y<=73)return CHAIN;
            return null;
        }
        if(outside(a,q)){
            if(a==24&&q<=3&&l>=1&&l<=5)return null;
            // Do not put glazing against the attached wing.
            if(a==24)return masonry(x,y,z);
            int d=Math.floorMod(x+24,12)-6;
            var m=glazing(d,l);if(m!=null)return m;
            return d==-6||d==5?STONE_RIB:masonry(x,y,z);
        }
        // A hanging armillary hangs from the dome on a central chain, above the lower crystal plinth.
        if(a==0&&q==0&&range(y,42,49))return CHAIN;
        if(range(y,32,41)&&a+q<=(y==32||y==41?0:y==33||y==40?1:2))return y==32?ARCANE_TIP_DOWN:y==41?ARCANE_TIP_UP:ARCANE_CORE;
        if(range(y,34,38)){
            int d=a*a+q*q;
            if(range(d,34,47)&&y==35+(x>0?1:0)||range(d,66,85)&&y==36+(z>0?1:0))return BRASS;
        }
        // Suspend the uninterrupted crystal and armillary rings inside the open shaft.
        if(y==5&&a==0&&q==0)return ARCANE_TIP_DOWN;
        if(range(y,6,11)&&a+q<=(y==6||y==11?0:1))return ARCANE_CORE;
        if(y==12&&a==0&&q==0)return ARCANE_TIP_UP;
        if(y==9&&range(a*a+q*q,24,33))return BRASS;
        if(y==11&&range(a*a+q*q,46,57))return BRASS;
        if(l==0){
            if(y>0&&hole(a,q))return null;
            int d=x*x+z*z;
            if(y==0&&(range(d,95,115)||range(d,45,57)))return PURPLE_RUNE;
            return floor(x,z);
        }
        if(y>=10&&l==1&&edge(a,q))return FENCE;
        // Vault supports remain continuous across the floors and are crowned by the dome.
        if(a==20&&q%12<=1)return l==1||l==9?TRIM:COLUMN;
        if(y==49&&q%12==0&&a>=20)return STONE_RIB;
        if(y==1&&a+q<=4)return TRIM;
        if(y==2&&a+q<=2)return CHISELED;
        if(y>=10&&hole(a,q))return null;
        // Bookshelves are in bays between windows; all rim paths are continuous.
        if(q>=22&&q<=25&&a<=19&&a%12<=3&&l<=7)return l==7?BEAM:l==1?WOOD:LIBRARY_SHELF_Z;
        if(q==26&&a%12<=3&&a<=19&&l<=8)return l==8?TRIM:BEAM;
        if(y==0)return null;
        if(l==1&&range(a,17,18)&&q%12==6)return TABLE;
        if(l==2&&a==18&&q%12==6)return ARCANE_BOOKS;
        if(l==1&&a==19&&q%12==6)return x>0?CHAIR_W:CHAIR_E;
        if(l==1&&q==19&&a%12==6)return ARCANE_LAMP;
        if(l>=4&&l<=8&&q==27&&a%12==0)return BANNER;
        if(y==1&&q>=10&&q<=13&&range(a,4,8)&&q%3==1)return TABLE;
        if(y==2&&q==10&&a==6)return ARCANE_BOOKS;
        if(y==1&&q==9&&range(a,4,8))return chair(z);
        return null;
    }
    private AcademyMainPlan.Material wingMaterial(int x,int y,int z){
        int a=Math.abs(x),q=Math.abs(z),l=Math.floorMod(y,10),f=Math.floorDiv(y,10);
        int roof=53+(34-q)/2;
        // The entire roof is a closed two-block shell with a solid gable at each end.
        if(y>roof)return null;
        if(y>=roof-1)return a%8==0||q==34?TRIM:ROOF_TEAL;
        if(y==-10)return floor(x,z);
        if(a==48||q==34||a==25&&q>30){
            if(a==48&&q<=4&&y>=1&&y<=9-q/2)return null;
            if(a==48&&q<=6&&y>=1&&y<=9&&q>=4)return TUFF;
            if(y>0&&y<50){
                int d=q==34?Math.floorMod(a-25,12)-6:Math.floorMod(z+34,12)-6;
                var m=glazing(d,l);if(m!=null&&!(a==25))return m;
                if(d==-6||d==5)return TUFF;
            }
            return masonry(x,y,z);
        }
        if(y>=50){
            if(a==25||q==6)return y%5==0?TRIM:BRICK;
            if(a%8==0&&q%10==0)return COLUMN;
            if(a%8==0&&y>=roof-4)return STONE_RIB;
            return null;
        }
        var st=stair(a,y,z);if(st!=null)return st;
        if(stairAir(a,y,z))return null;
        if(l==0)return floor(x,z);
        if(q<=5){
            if(stairGuard(a,y,z))return FENCE;
            if(q==5&&a==34&&l==3)return z>0?ROOM_SIGN_N:ROOM_SIGN_S;
            if(q==5&&a==27&&l==1)return ARCANE_LAMP;
            if(l==8&&a%8==0)return BEAM;
            return null;
        }
        if(q==6){
            if(a==31&&l<=2)return door(z,l);
            return range(a,30,32)&&l==3?TUFF:masonry(x,y,z);
        }
        if(q>=33||a>=47)return null;
        // Framed ceiling and bookcase alcoves. Walls are kept clear immediately behind glazing.
        if(l==9&&(a==26||a==46||q%8==0))return BEAM;
        if((a==26||a==46)&&q%8==0&&l>=4)return l==8?TRIM:STONE_RIB;
        if(a==26&&q>=8&&q<=29&&q%8<=5&&q%8!=4&&l<=6)return l==6?BEAM:l==1?WOOD:LIBRARY_SHELF_X;
        if(a==46&&q>=9&&q<=30&&q%8<=5&&l<=5)return l==5?BEAM:BOOK_CASE;
        if(a==31&&q<=9)return null;
        String t=room(f,x,z);
        if(t.equals("reading")||t.equals("reading_small")){
            if(l==1&&range(q,12,27)&&q%5==2&&a!=31&&(range(a,29,33)||range(a,39,43)))return TABLE;
            if(l==1&&range(q,11,26)&&q%5==1&&(a==30||a==32||a==40||a==42))return chair(z);
            if(l==2&&q%10==2&&(a==32||a==42)&&range(q,12,27))return ARCANE_BOOKS;
            if(l==2&&q==22&&a==30)return CANDLE_LIGHT;
        }else if(t.equals("catalog")||t.equals("reception")){
            if(l==1&&range(a,29,43)&&q==16)return TABLE;
            if(l==1&&(a==32||a==40)&&q==17)return chair(-z);
            if(l==2&&q==16&&(a==32||a==40))return ARCANE_BOOKS;
            if(l==2&&a==36&&q==16)return CANDLE_LIGHT;
            if(l<=4&&a==44&&range(q,22,28))return l==1?CABINET:LIBRARY_SHELF_X;
            if(l==1&&a==33&&q==25)return LECTERN;
        }else if(t.equals("maps")||t.equals("research")||t.equals("scriptorium")||t.equals("restoration")||t.equals("conservation")||t.equals("scholars")){
            if(l==1&&a==36&&q==16&&t.equals("maps"))return LIBRARY_ATLAS;
            if(l==1&&range(a,32,41)&&range(q,15,17)&&t.equals("maps"))return TABLE;
            if(l==1&&(a==30||a==42)&&range(q,12,27)&&q%5<=2)return TABLE;
            if(l==1&&(a==31||a==41)&&range(q,12,27)&&q%5==0)return a==31?(x>0?CHAIR_W:CHAIR_E):(x>0?CHAIR_E:CHAIR_W);
            if(l==2&&a==30&&q==15)return t.equals("research")?ARCANE_ORRERY:ARCANE_BOOKS;
            if(l==2&&a==42&&q==20)return t.equals("restoration")||t.equals("conservation")?ARCANE_BOOKS:ARCANE_ORRERY;
            if(l==2&&a==39&&q==16&&t.equals("maps"))return ARCANE_ORRERY;
            if(l==1&&a==36&&q==26)return t.equals("restoration")?SMITHING:LECTERN;
            if(l==1&&a==36&&q==20&&t.equals("research"))return CHISELED;
            if(l==2&&a==36&&q==20&&t.equals("research"))return ARCANE_CORE;
            if(l>=3&&l<=5&&q==29&&range(a,34,38))return l==5||a==34||a==38?BEAM:ARCANE_DIAGRAM;
            if(l==1&&a==34&&q==24&&t.equals("restoration"))return CRATE;
        }else{
            // The archive wings have tall shelves, transverse access aisles, reading stations and restricted cases.
            if((a==30||a==36||a==42)&&range(q,13,28)&&q%8<=4&&l<=5)return l==5?BEAM:BOOK_CASE;
            if(l==1&&range(a,32,39)&&q==10)return TABLE;
            if(l==1&&(a==34||a==38)&&q==11)return chair(-z);
            if(l==2&&a==34&&q==10)return ARCANE_BOOKS;
            if(l==1&&a==39&&q==30)return LECTERN;
            if(l==1&&a==33&&q==30)return LIBRARY_CASE;
            if(l==1&&a==36&&q==30&&(f>=4||f<0))return LIBRARY_CASE;
            if(l==1&&a==44&&q==12&&f<0)return CRATE;
        }
        if(l==1&&a==44&&q==30)return ARCANE_LAMP;
        return null;
    }
}
