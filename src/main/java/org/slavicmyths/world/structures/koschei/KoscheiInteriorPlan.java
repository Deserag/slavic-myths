package org.slavicmyths.world.structures.koschei;

import static org.slavicmyths.world.structures.koschei.KoscheiCastlePlan.Material.*;

/** Coordinate-based furnishing, separate from the load-bearing shell.
 * All objects are real vanilla blocks; main corridors and stair lanes stay free.
 */
final class KoscheiInteriorPlan {
    private static boolean between(int v,int lo,int hi){return v>=lo&&v<=hi;}
    private static KoscheiCastlePlan.Material table(int f,boolean leg){
        if(f==1&&leg)return TABLE_LEG;
        if(f==2)return TABLE_TOP;
        return AIR;
    }
    static KoscheiCastlePlan.Material palace(KoscheiCastlePlan.Column c,int floor,int f,int radius){
        int a=c.ax(),b=c.az();
        if(a<=3&&b<=radius-5&&f==1)return CARPET;
        if(a<16||b<16||a>radius-5||b>radius-5)return AIR;
        // A wide cross-hall, doorway approaches and diagonal wing routes are not furnished.
        if(Math.abs(a-b)<=3||a<=17&&between(b,18,22)||b<=17&&between(a,18,22))return AIR;
        int quadrant=(c.x()>0?1:0)+(c.z()>0?2:0);
        int theme=(quadrant+(floor-44)/15)%4;
        // Two accessible loot caches per ordinary palace floor.
        if(a==17&&b==25&&(theme==0||theme==2)){
            if(f==1)return theme==0?CHEST_ARCHIVE:CHEST_TREASURE;
            if(f<=3)return AIR;
        }
        if(b==25&&a==18&&f<=3)return AIR;
        if(theme==0){ // Library with shelving, reading desk and seats.
            if(a==16&&between(b,24,28)&&f<=4)return BOOKS;
            if(b==16&&between(a,24,28)&&f<=4)return BOOKS;
            if(b==18&&between(a,24,27)&&f<=2)return table(f,a==24||a==27);
            if(b==19&&(a==24||a==27)&&f==1)return c.x()>0?CHAIR_WEST:CHAIR_EAST;
            if(b==18&&a==25&&f==3)return LANTERN;
        }else if(theme==1){ // Council chamber: long table, seats and carpet.
            if(b==18&&between(a,23,28)&&f<=2)return table(f,a==23||a==28);
            if(b==16&&between(a,23,28)&&a%2==0&&f==1)return c.x()>0?CHAIR_WEST:CHAIR_EAST;
            if(b==20&&between(a,25,28)&&f==1)return c.x()>0?CHAIR_EAST:CHAIR_WEST;
            if(b==18&&a==26&&f==3)return LANTERN;
            if(f==1&&b==24&&between(a,16,19))return CARPET;
        }else if(theme==2){ // Reliquary: altar and paired illuminated bone pedestals.
            if(b==18&&between(a,24,28)){
                if(f==1)return BLACK;
                if(f==2&&between(a,25,27))return BONE;
                if(f==3&&a==26)return CRIMSON;
            }
            if(b==16&&(a==24||a==28)&&f<=4)return f==4?CRIMSON:BONE;
            if(f==1&&b==24&&between(a,16,19))return CARPET;
        }else{ // Workshop / armory, with shelving and work surfaces.
            if(b==16&&between(a,24,28)&&f<=3)return f==3?TABLE_TOP:WOOD;
            if(b==18&&a==25&&f==1)return WORKBENCH;
            if(b==18&&a==27&&f==1)return CHEST_ARMORY;
            if(b==18&&a==27&&f<=3)return AIR;
            if(b==24&&a==16&&f<=3)return BOOKS;
            if(b==26&&a==16&&f==1)return TABLE_LEG;
            if(b==26&&a==16&&f==2)return TABLE_TOP;
            if(b==26&&a==16&&f==3)return LANTERN;
        }
        return AIR;
    }
    static KoscheiCastlePlan.Material tower(KoscheiCastlePlan.Column c,int floor,int f,int radius){
        int x=c.tx(),z=c.tz(),a=Math.abs(x),b=Math.abs(z);
        int theme=((c.x()>0?1:0)+(c.z()>0?2:0)+floor/10)%4;
        // Never obstruct diagonal arrivals or the ground vestibule.
        if((floor==20||floor==50)&&c.diff()<=4)return AIR;
        if(floor==0&&a<=4)return AIR;
        if(x==0&&z==6&&(floor==10||floor==30||floor==60)){
            if(f==1)return theme==0?CHEST_ARCHIVE:theme==3?CHEST_ARMORY:CHEST_SUPPLY;
            if(f<=3)return AIR;
        }
        if(z==5&&a<=1&&f<=3)return AIR;
        if(theme==0){
            if(z==-(radius-4)&&a<=4&&f<=3)return BOOKS;
            if(z==6&&between(x,-5,-3)&&f<=2)return table(f,x==-5||x==-3);
            if(x==-4&&z==6&&f==3)return LANTERN;
            if(x==-4&&z==5&&f==1)return CHAIR_EAST;
        }else if(theme==1){
            if(z==-6&&between(x,-4,4)&&f<=2)return table(f,a==4);
            if(z==-7&&a==2&&f==1)return CHAIR_EAST;
            if(x==0&&z==-6&&f==3)return LANTERN;
        }else if(theme==2){
            if(z==-6&&a<=2&&f==1)return BLACK;
            if(z==-6&&a<=1&&f==2)return BONE;
            if(x==0&&z==-6&&f==3)return CRIMSON;
        }else{
            if(z==-6&&a<=4&&f<=3)return f==3?TABLE_TOP:WOOD;
            if(x==6&&z==5&&f==1)return WORKBENCH;
        }
        if(f==1&&a>=6&&b==0&&a<=radius-4)return x>0?CHAIR_WEST:CHAIR_EAST;
        return AIR;
    }
    static KoscheiCastlePlan.Material wing(KoscheiCastlePlan.Column c,int floor,int f){
        int x=c.ax()-32,z=c.az()-32;
        // Outer side of the turret, away from the inward entrance.
        if(x==3&&z==0){
            if(f==1&&(floor==89||floor==119))return CHEST_SUPPLY;
            if(f<=3)return AIR;
        }
        if(x==0&&z==3&&f<=3)return floor%30==14?BOOKS:WOOD;
        if(x==-3&&z==2&&f==1)return TABLE_LEG;
        if(x==-3&&z==2&&f==2)return TABLE_TOP;
        if(x==-3&&z==2&&f==3)return LANTERN;
        return AIR;
    }
    static KoscheiCastlePlan.Material royal(KoscheiCastlePlan.Column c,int f){
        int a=c.ax(),z=c.z();
        // Formal flanking braziers, carved pillars and seats remain outside the arena center.
        if((a==9||a==13)&&z==-25&&f<=5)return f==5?CRIMSON:f==1?BLACK:BONE;
        if(a==9&&z==-20&&f==1)return GOLD;
        if(a==9&&z==-20&&f==2)return CRIMSON;
        if(a==5&&z==-26&&f<=9)return f==9?CRIMSON:f<=2?BLACK:BONE;
        if(a==4&&between(z,-19,-10)&&f==1)return CARPET;
        if(a==19&&between(z,-17,-12)&&f==1)return c.x()>0?CHAIR_WEST:CHAIR_EAST;
        if(a==24&&(z==-18||z==18)&&f<=4)return f==4?CRIMSON:BONE;
        return null;
    }
    private KoscheiInteriorPlan(){}
}
