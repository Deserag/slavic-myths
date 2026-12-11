package org.slavicmyths.world.dimensions.end.academy;

import java.util.ArrayList;
import java.util.List;

/** Pure, versioned voxel plan for the central academic island. Coordinates are relative to its entrance floor. */
public final class AcademyMainPlan {
    public static final int VERSION=1, RX=90, RZ=66, BOTTOM=-34, TOP=88;
    public static final int FLOORS=5, STOREY=10;
    public enum Material { ROCK, LAND, BRICK, TRIM, COLUMN, ROOF, GLASS, FLOOR, WOOD, BOOKS, DESK, SEAT, LECTERN, BARREL, BOARD, CARPET, LIGHT, STAIR_SOUTH, STAIR_NORTH, FENCE, CRYSTAL }
    public record Room(int floor,int side,int bay,int half,int x0,int x1,int z0,int z1,String use) {}
    private final long seed;
    private final List<Room> rooms;
    public AcademyMainPlan(long seed){this.seed=seed;var list=new ArrayList<Room>();
        for(int f=0;f<FLOORS;f++)for(int s:new int[]{-1,1})for(int b=0;b<3;b++)for(int h:new int[]{-1,1}){
            int a=24+b*16, c=a+15;
            list.add(new Room(f,s,b,h,s>0?a:-c,s>0?c:-a,h<0?-43:6,h<0?-6:43,use(f,b,h)));
        }
        rooms=List.copyOf(list);
    }
    private static String use(int f,int b,int h){return switch(f){
        case 0 -> b==0?"reception":b==1?(h<0?"guard":"cloakroom"):"service";
        case 1 -> b==0?"lecture":b==1?"theory":"classroom";
        case 2 -> b==0?"practice":b==1?"runes":"research";
        case 3 -> b==0?"faculty":b==1?"office":"seminar";
        default -> b==0?"council":b==1?"rector":"archive";
    };}
    public List<Room> rooms(){return rooms;}
    private int hash(int x,int y,int z){long n=seed+x*341873128712L+z*132897987541L+y*42317861L;n=(n^(n>>>33))*0xff51afd7ed558ccdL;return (int)(n^(n>>>33));}
    private static boolean between(int v,int a,int b){return v>=a&&v<=b;}
    private static boolean body(int x,int z){return Math.abs(x)<=72&&Math.abs(z)<=44;}
    private static boolean atrium(int x,int z){return Math.abs(x)<=19&&Math.abs(z)<=21;}
    private static boolean flight(int x,int z){return between(Math.abs(x),20,22)&&between(z,-13,-4);}
    public int islandBottom(int x,int z){
        double r=Math.sqrt(x*x/(90.0*90.0)+z*z/(66.0*66.0));
        if(body(x,z))return -7-(int)(24*Math.max(0,1-r));
        return r<=1.0?-2-(int)(31*Math.pow(1-r,.65)):1;
    }
    public Material material(int x,int y,int z){
        if(Math.abs(x)>RX||Math.abs(z)>RZ||y<BOTTOM||y>TOP)return null;
        int ax=Math.abs(x),az=Math.abs(z);
        if(y<0){int bottom=islandBottom(x,z);if(y<bottom)return null;return y==-1?Material.LAND:Math.floorMod(hash(x,y,z),11)==0?Material.BRICK:Material.ROCK;}
        if(y==0&&islandBottom(x,z)<=0){return body(x,z)?Material.FLOOR:ax<=8&&z>=44?Material.TRIM:Material.LAND;}
        // Front entrance stairs from the plaza, and four internal flights through the academic floors.
        if(body(x,z)&&y<=50){
            int f=y/STOREY, local=y%STOREY;
            if(flight(x,z)){
                int step=z+14;
                if(y>=step&&y<=40+step&&(y-step)%STOREY==0)return Material.STAIR_SOUTH;
                if(local==0&&y>0&&step>=7)return null;
                if(local==0)return Material.FLOOR;
                if(y>=step-1&&y<=39+step&&(y-step+1)%STOREY==0)return Material.TRIM;
                return null;
            }
            if(y==50)return Material.FLOOR;
            boolean exterior=ax==72||az==44;
            if(exterior){
                if(z==44&&ax<=5&&y<=6)return null;
                if((az==44?ax%12==0:az%11==0)||local==0||local==9)return Material.TRIM;
                if(local>=3&&local<=7&&(z==44||z==-44?ax%12>=4&&ax%12<=6:az%11>=4&&az%11<=6))return Material.GLASS;
                return Material.BRICK;
            }
            if(local==0){
                if(y>0&&atrium(x,z))return null;
                return Material.FLOOR;
            }
            if(atrium(x,z)){
                if(y<=2&&ax<=2&&az<=2)return y==2?Material.CRYSTAL:Material.TRIM;
                if(y==1&&ax%9==0&&az%9==0&&ax>0)return Material.SEAT;
                return null;
            }
            if(y>10&&local==1&&((ax==20&&az<=21)||(az==22&&ax<=19))&&!flight(x,z)&&!(ax==20&&between(z,-3,2)))return Material.FENCE;
            if(ax<=23||az<=5){
                if(local>=1&&local<=8&&ax==23&&Math.floorMod(z,12)==0)return Material.COLUMN;
                if(local==5&&ax==22&&Math.floorMod(z,36)==0)return Material.LIGHT;
                return null;
            }
            int a=24+((ax-24)/16)*16, end=a+15;
            if(ax>=72)return Material.BRICK;
            int u=ax-a,v=az-6;
            // Each room opens directly onto the east-west corridor; long rooms contain internal subdivisions by furniture.
            if(az==6){if(between(u,6,9)&&local<=3)return null;return Material.BRICK;}
            if(u==0||u==15)return local==9?Material.TRIM:Material.BRICK;
            int bay=(ax-24)/16;
            String type=use(f,bay,z<0?-1:1);
            if(local==9)return Material.TRIM;
            if(local==5&&u==1&&v==17)return Material.LIGHT;
            if(local==1&&u==7&&v==3)return Material.CARPET;
            if(type.equals("lecture")||type.equals("theory")||type.equals("classroom")||type.equals("seminar")){
                if(v==33&&between(u,3,12)&&between(local,3,6))return Material.BOARD;
                if(v==30&&u==7&&local==1)return Material.LECTERN;
                if(v>=8&&v<=26&&v%4==0&&between(u,2,13)&&u!=7&&u!=8&&local==1)return Material.DESK;
                if(v>=9&&v<=27&&v%4==1&&between(u,2,13)&&u!=7&&u!=8&&local==1)return Material.SEAT;
            }else if(type.equals("practice")||type.equals("runes")||type.equals("research")){
                if(local==1&&v%9==4&&(u==3||u==11))return Material.DESK;
                if(local==1&&v==25&&u>=5&&u<=10)return Material.TRIM;
                if(local==2&&v==25&&(u==5||u==10))return Material.CRYSTAL;
                if(local<=3&&v>=9&&v<=30&&u==1)return Material.BOOKS;
            }else{
                if(local<=4&&v>=6&&v<=33&&(u==1||u==14))return type.equals("service")||type.equals("cloakroom")?Material.BARREL:Material.BOOKS;
                if(local==1&&between(u,4,10)&&v==20)return Material.DESK;
                if(local==1&&u==7&&v==21)return Material.SEAT;
                if(local==1&&v==30&&(u==4||u==11))return Material.BARREL;
                if(type.equals("council")&&local==1&&between(u,5,10)&&between(v,9,15))return Material.DESK;
            }
            return null;
        }
        // Tall enclosed upper hall, stepped gables and dark roof wings.
        if(y>50&&ax<=38&&az<=32){
            int h=y-50;
            int roof=26+(38-ax)/3;
            if(h>roof)return null;
            if(h==roof||h==roof-1)return Material.ROOF;
            if(ax==38||az==32){
                if(z==32&&ax<=3&&h<=7)return null;
                if((az==32?ax%10==0:az%8==0))return Material.COLUMN;
                if(h>=6&&h<=22&&((z==32||z==-32)?ax%10>=3&&ax%10<=5:az%8>=2&&az%8<=4))return Material.GLASS;
                return Material.BRICK;
            }
            if((ax==33&&az%12==0)|| (az==27&&ax%12==0))return Material.COLUMN;
            // Two accessible side galleries. Each flight ascends south, with a landing at its top.
            if(ax>=34&&ax<=36&&between(z,-20,-12)){
                int step=z+21;
                if(h==step||h==9+step)return Material.STAIR_SOUTH;
                if(h==9&&step>=6)return null;
                if(h==18&&step>=6)return null;
                if(h==step-1||h==8+step)return Material.TRIM;
            }
            if((h==9||h==18)&&((ax>=31&&ax<=37)||(az>=26&&az<=31)))return Material.FLOOR;
            if((h==10||h==19)&&((ax==30&&az<=25)||(az==25&&ax<=30)))return Material.FENCE;
            if(h==1&&ax<=1&&az<=1)return Material.TRIM;
            if(h==2&&x==0&&z==0)return Material.CRYSTAL;
            if(h==5&&ax==32&&az%24==0)return Material.LIGHT;
            return null;
        }
        if(y>50&&ax<=72&&az<=44){
            int roof=51+(44-az)/4;
            if(ax>38&&y==roof)return Material.ROOF;
            if(ax>38&&(ax==72||ax==39)&&y<roof)return Material.BRICK;
        }
        return null;
    }
}
