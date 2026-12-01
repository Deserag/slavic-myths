package org.slavicmyths.badlands.temple;

import java.util.*;

/** Version 1: a 60x60 ruined enclosure, rotunda and rooftop serpent. Pure block geometry. */
public final class BasiliskTemplePlan {
    public static final int MIN=-29,MAX=30,H=30,CZ=8,VERSION=1;
    public enum Material { AIR, TERRAIN, STONE, CRACKED, BRICK, RED, GOLD, TRIM, CARVED, PILLAR, DARK, PURPLE, CRYSTAL, RUBBLE, WOOD, FENCE, CHEST, STAIR, COPPER, GLOWING_COAL, SUN_HEART, FIRE_TORCH }
    private static final Material[] MATERIALS=Material.values();
    public record Cache(int x,int y,int z,String loot){}
    public final long seed;
    private final byte[] cells=new byte[60*60*H];
    public final List<Cache> caches=List.of(new Cache(-21,1,-17,"supplies"),new Cache(21,1,-17,"arrows"),
        new Cache(-21,1,24,"ores"),new Cache(21,1,24,"minerals"),new Cache(-10,2,15,"supplies"),new Cache(10,2,15,"minerals"));
    public BasiliskTemplePlan(long seed){
        this.seed=seed;
        for(int x=MIN;x<=MAX;x++)for(int z=MIN;z<=MAX;z++)if(authored(x,z)){
            boolean court=Math.abs(x)<=24&&z>=-19&&z<=27;
            boolean road=Math.abs(x)<=5&&z<-19;
            double d=Math.hypot(x,z+24);
            Material floor=court?weather(x,0,z,Material.STONE):Material.TERRAIN;
            if(road||d<=9)floor=d<=9&&((int)d==8||(int)d==5||Math.abs(x)==Math.abs(z+24))?Material.RED:Material.TRIM;
            if(court&&Math.abs(x)<=3&&z< CZ)floor=Math.abs(x)==3?Material.GOLD:Material.RED;
            put(x,0,z,floor);
        }
        // Layered enclosure; a seven-block-wide arched gateway in front.
        for(int x=-23;x<=23;x++)for(int z=-17;z<=24;z++)if(Math.abs(x)==23||z==-17||z==24){
            for(int y=1;y<=8;y++){
                boolean gate=z==-17&&Math.abs(x)<=3&&y<=6+(Math.abs(x)<=1?1:0);
                boolean sideBreak=Math.abs(x)==23&&z>=0&&z<=3&&y>=4;
                if(gate||sideBreak||y==8&&Math.floorMod(x+z,3)==0)continue;
                put(x,y,z,y==1||y==7?Material.TRIM:y==4?Material.GOLD:weather(x,y,z,Material.BRICK));
            }
        }
        for(int side:new int[]{-1,1})for(int z:new int[]{-17,24})tower(side*21,z);
        for(int x:new int[]{-5,5}){pillar(x,-18,1,8);pillar(x,-16,1,8);}
        for(int x=-5;x<=5;x++)for(int z=-18;z<=-16;z++){
            int y=9-Math.max(0,Math.abs(x)-2)/2;put(x,y,z,Material.CARVED);
        }
        // Raised circular shrine, open arched front and side arcades.
        for(int x=-15;x<=15;x++)for(int z=CZ-15;z<=CZ+15;z++){
            double d=Math.hypot(x,z-CZ);
            if(d<=14.7){
                put(x,1,z,d>13.3?Material.CARVED:d>11.8?Material.RED:weather(x,1,z,Material.STONE));
                if(d>12.5&&d<=14.7&&z>CZ+2&&Math.abs(x)>2)
                    for(int y=2;y<=12;y++)if(!(y>=5&&y<=9&&Math.floorMod(x+z,7)<3))put(x,y,z,y==3||y==11?Material.GOLD:weather(x,y,z,Material.BRICK));
                if(d<=14.7&&d>=12.4)for(int y=13;y<=15;y++)put(x,y,z,y==14?Material.CARVED:Material.TRIM);
                // solid domed roof with three shallow concentric steps
                put(x,16,z,d>13?Material.TRIM:Material.RED);
                if(d<=11.7)put(x,17,z,d>10.4?Material.TRIM:Material.BRICK);
                if(d<=8.7)put(x,18,z,d>7.5?Material.TRIM:Material.RED);
            }
        }
        for(int i=0;i<12;i++){
            double a=2*Math.PI*i/12;
            int x=(int)Math.round(12.7*Math.cos(a)),z=CZ+(int)Math.round(12.7*Math.sin(a));
            if(z<CZ-10&&Math.abs(x)<4)continue;
            pillar(x,z,2,12);
        }
        // Broad stair and open front. Keep the 7-block approach and arena clear.
        for(int x=-4;x<=4;x++)for(int z=-10;z<=-7;z++)put(x,1,z,z==-10?Material.STAIR:Material.TRIM);
        for(int x=-3;x<=3;x++)for(int z=-7;z<=-4;z++)for(int y=2;y<=10;y++)put(x,y,z,Material.AIR);
        for(int x=-3;x<=3;x++)for(int z=17;z<=20;z++)put(x,2,z,Material.CARVED);
        put(0,3,19,Material.PURPLE);
        // Serpent mosaic in the shrine floor and weathered courtyard.
        for(int z=-1;z<=14;z++){
            int x=(int)Math.round(4*Math.sin((z+1)*.52));
            for(int dx=-1;dx<=1;dx++)put(x+dx,1,z,Material.RED);
        }
        for(int s:new int[]{-1,1}){
            statue(s*17,0,-10);statue(s*17,0,13);statue(s*8,0,-24);
            for(int z:new int[]{-13,1,17}){int x=s*19;pillar(x,z,1,3+(int)Math.floorMod(mix(x,1,z),4));}
            for(int z:new int[]{-24,-8,18}){int x=s*12;put(x,1,z,Material.DARK);put(x,2,z,Material.CRYSTAL);}
            for(int z=-25;z<=26;z+=7){int x=s*(25+(int)Math.floorMod(mix(s,0,z),3));put(x,1,z,Material.RUBBLE);}
            // fallen pillar pieces near the approach
            for(int i=0;i<4;i++)put(s*(13+i),1,-22-i/2,Material.PILLAR);
        }
        // Broad three-dimensional coil, rising neck and open-mouthed head.
        for(int i=0;i<100;i++){
            double a=i*2*Math.PI/100;
            ball((int)Math.round(8*Math.cos(a)),19,CZ+(int)Math.round(6*Math.sin(a)),2,Material.TRIM);
            if(i%4==0)put((int)Math.round(8*Math.cos(a)),21,CZ+(int)Math.round(6*Math.sin(a)),Material.RED);
        }
        for(int y=19;y<=26;y++){
            int z=CZ+2-(y-19)/2;int x=2-(y-19)/3;
            ball(x,y,z, y<23?2:1,Material.TRIM);put(x,y,z+1,Material.RED);
        }
        box(-3,25,CZ-5,3,27,CZ,Material.TRIM);
        box(-2,27,CZ-6,2,28,CZ-1,Material.RED);
        box(-2,24,CZ-5,2,24,CZ-1,Material.TRIM);
        box(-1,25,CZ-5,1,25,CZ-2,Material.DARK);
        for(int x:new int[]{-3,3}){put(x,26,CZ-4,Material.PURPLE);put(x/3*2,25,CZ-6,Material.TRIM);put(x/3*2,24,CZ-6,Material.TRIM);}
        // Carved serpent motifs in the facade, with dark red backing.
        for(int s:new int[]{-1,1})for(int y=2;y<=7;y++){
            for(int dx=-2;dx<=2;dx++)put(s*12+dx,y,-18,Material.RED);
            int dx=(int)Math.round(1.3*Math.sin((y-2)*1.4));
            put(s*12+dx,y,-19,Material.GOLD);
        }
        // Open the jaws and leave actual teeth; not a dark solid cube.
        box(-1,25,CZ-6,1,25,CZ-3,Material.AIR);
        for(Cache c:caches){put(c.x,c.y,c.z,Material.CHEST);put(c.x,c.y+1,c.z,Material.AIR);}
        lighting();
    }
    private void floorLight(int x,int y,int z,Material light){
        Material floor=at(x,y,z);
        if((floor==Material.STONE||floor==Material.CRACKED||floor==Material.TRIM||floor==Material.BRICK)
            &&at(x,y+1,z)==Material.AIR&&at(x,y+2,z)==Material.AIR)put(x,y,z,light);
    }
    private void lighting(){
        // Shrine floor: preserve the serpent mosaic, altar, pillars and open boss volume.
        for(int x=-10;x<=10;x+=5)for(int z=-2;z<=18;z+=5)
            if(Math.hypot(x,z-CZ)<12)floorLight(x,1,z,Material.SUN_HEART);
        // Court and entrance: illuminated paths without flattening the ruined silhouette.
        for(int side:new int[]{-1,1}){
            for(int z=-14;z<=21;z+=7)floorLight(side*16,0,z,Material.GLOWING_COAL);
            for(int z:new int[]{-25,-20,-12}){
                int x=side*4;
                floorLight(x,0,z,Material.GLOWING_COAL);
            }
            // Light the interior of all four corner towers at walking height.
            for(int z:new int[]{-17,24}){
                int x=side*21;
                floorLight(x,0,z,Material.GLOWING_COAL);
                floorLight(x+1,0,z,Material.GLOWING_COAL);
            }
            // Torches on solid existing pedestals, away from doorways and combat.
            for(int z:new int[]{-13,1,17}){
                int x=side*19;
                for(int y=3;y<=7;y++)if(at(x,y,z)==Material.CARVED&&at(x,y+1,z)==Material.AIR){
                    put(x,y+1,z,Material.FIRE_TORCH);break;
                }
            }
        }
        // Keep every cache and its opening volume intact.
        for(Cache c:caches)for(int dx:new int[]{-1,1})
            floorLight(c.x+dx,c.y-1,c.z,Material.GLOWING_COAL);
    }
    public boolean authored(int x,int z){return x>=MIN&&x<=MAX&&z>=MIN&&z<=MAX&&!(Math.abs(x)>26&&Math.abs(z)>26);}
    private int index(int x,int y,int z){return ((x-MIN)*60+(z-MIN))*H+y;}
    public Material at(int x,int y,int z){return !authored(x,z)||y<0||y>=H?Material.AIR:MATERIALS[cells[index(x,y,z)]];}
    private void put(int x,int y,int z,Material m){if(authored(x,z)&&y>=0&&y<H)cells[index(x,y,z)]=(byte)m.ordinal();}
    private void box(int x0,int y0,int z0,int x1,int y1,int z1,Material m){for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)for(int y=y0;y<=y1;y++)put(x,y,z,m);}
    private void ball(int x,int y,int z,int r,Material m){for(int a=-r;a<=r;a++)for(int b=-r;b<=r;b++)for(int c=-r;c<=r;c++)if(a*a+b*b+c*c<=r*r+1)put(x+a,y+b,z+c,m);}
    private long mix(int x,int y,int z){long h=seed^(x*341873128712L)^(z*132897987541L)^(y*0x9E3779B9L);h^=h>>>33;h*=0xff51afd7ed558ccdL;return h^(h>>>33);}
    private Material weather(int x,int y,int z,Material m){return Math.floorMod(mix(x,y,z),11)==0?Material.CRACKED:m;}
    private void pillar(int x,int z,int low,int high){for(int y=low;y<=high;y++){
        Material m=y==low||y==high?Material.CARVED:Material.PILLAR;
        put(x,y,z,m);put(x+1,y,z,m);put(x,y,z+1,m);put(x+1,y,z+1,m);
    }}
    private void tower(int cx,int cz){
        for(int x=cx-3;x<=cx+3;x++)for(int z=cz-3;z<=cz+3;z++){
            boolean edge=Math.abs(x-cx)==3||Math.abs(z-cz)==3;
            for(int y=1;y<=10;y++){
                if(y<9&&!edge){put(x,y,z,Material.AIR);continue;}
                if(y<=3&&Math.abs(x-cx)<=1&&z==cz+(cz<0?3:-3)){put(x,y,z,Material.AIR);continue;}
                if(y==9||edge&&y<9)put(x,y,z,y==9||y==8?Material.TRIM:y==4?Material.GOLD:weather(x,y,z,Material.BRICK));
                if(y==10&&edge&&Math.floorMod(x+z,2)==0)put(x,y,z,Material.CARVED);
            }
        }
        for(int x:new int[]{cx-2,cx+2})for(int z:new int[]{cz-2,cz+2})box(x,10,z,x,12,z,Material.FENCE);
        for(int x=cx-2;x<=cx+2;x++)for(int z=cz-2;z<=cz+2;z++)if(Math.floorMod(mix(x,13,z),5)>1)put(x,13,z,Material.RED);
    }
    private void statue(int x,int y,int z){
        box(x-1,y+1,z-1,x+1,y+1,z+1,Material.CRACKED);
        put(x-1,y+2,z,Material.STONE);put(x+1,y+2,z,Material.STONE);
        box(x-1,y+3,z,x+1,y+4,z,Material.STONE);
        put(x-2,y+4,z,Material.STONE);put(x+2,y+3,z,Material.STONE);put(x,y+5,z,Material.CARVED);
    }
}
