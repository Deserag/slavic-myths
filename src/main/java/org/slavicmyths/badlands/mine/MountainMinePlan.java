package org.slavicmyths.badlands.mine;

import java.util.*;

/** Versioned, seed-only geometry. Coordinates are relative to the owning chunk center. */
public final class MountainMinePlan {
    public static final int VERSION=1, RADIUS=94, BOTTOM=-31, TOP=48;
    public enum Variant { ABANDONED_MINE, CRYSTAL_CAVERN, MINERAL_RIFT }
    public enum Zone { ENTRY, MINE, CRYSTAL, DEPOSIT, LAIR, TUNNEL }
    public record Room(int x,int y,int z,int rx,int rz,int height,Zone zone){
        boolean covers(int px,int pz,int margin){
            double dx=(px-x)/(double)(rx+margin),dz=(pz-z)/(double)(rz+margin);
            return dx*dx+dz*dz<=1;
        }
        int ceiling(int px,int pz){
            double dx=(px-x)/(double)rx,dz=(pz-z)/(double)rz;
            return y+Math.max(4,(int)(height*Math.sqrt(Math.max(0,1-dx*dx-dz*dz))));
        }
    }
    public record Passage(Room a,Room b,int radius){
        double t(int x,int z){
            double dx=b.x-a.x,dz=b.z-a.z;
            return Math.clamp(((x-a.x)*dx+(z-a.z)*dz)/(dx*dx+dz*dz),0,1);
        }
        boolean covers(int x,int z,int margin){
            double t=t(x,z),dx=x-(a.x+(b.x-a.x)*t),dz=z-(a.z+(b.z-a.z)*t);
            return dx*dx+dz*dz<=(radius+margin)*(radius+margin);
        }
        int floor(int x,int z){return (int)Math.round(a.y+(b.y-a.y)*t(x,z));}
    }
    public record Column(int floor,int roof,Zone zone){}
    public final long seed;
    public final Variant variant;
    public final List<Room> rooms;
    public final List<Passage> passages;
    public final Room entry,lair;
    public MountainMinePlan(long seed){
        this.seed=seed;
        Random r=new Random(seed);
        variant=Variant.values()[r.nextInt(Variant.values().length)];
        int flip=r.nextBoolean()?1:-1;
        entry=new Room(0,22,-76,8,8,9,Zone.ENTRY);
        Room mine=new Room(-flip*30,12,-40,variant==Variant.ABANDONED_MINE?26:19,22,14,Zone.MINE);
        Room crystal=new Room(flip*43,4,-28,variant==Variant.CRYSTAL_CAVERN?34:24,25,25,Zone.CRYSTAL);
        Room deposit=new Room(-flip*49,-13,15,variant==Variant.MINERAL_RIFT?29:22,23,19,Zone.DEPOSIT);
        lair=new Room(0,-29,36,49,49,53,Zone.LAIR);
        rooms=List.of(entry,mine,crystal,deposit,lair);
        passages=List.of(new Passage(entry,mine,4),new Passage(mine,crystal,4),new Passage(mine,deposit,5),new Passage(crystal,lair,5),new Passage(deposit,lair,5));
    }
    /** Pick the deepest connected floor, preserving walkable overlap at chamber joins. */
    public Column column(int x,int z,int margin){
        Column best=null;
        for(Room r:rooms)if(r.covers(x,z,margin)){
            Column next=new Column(r.y,r.ceiling(x,z),r.zone);
            best=merge(best,next);
        }
        // A corridor's graded floor must survive overlap with an adjacent lower room.
        Column ramp=null;
        double nearest=Double.POSITIVE_INFINITY;
        for(Passage p:passages)if(p.covers(x,z,margin)){
            double t=p.t(x,z),dx=x-(p.a.x+(p.b.x-p.a.x)*t),dz=z-(p.a.z+(p.b.z-p.a.z)*t);
            double distance=dx*dx+dz*dz;
            if(distance<nearest){
                nearest=distance;int y=p.floor(x,z);
                ramp=new Column(y,y+7,Zone.TUNNEL);
            }
        }
        if(ramp==null)return best;
        return new Column(ramp.floor,Math.max(ramp.roof,best==null?ramp.roof:best.roof),best==null?Zone.TUNNEL:best.zone);
    }
    private static Column merge(Column a,Column b){
        if(a==null)return b;
        return new Column(Math.min(a.floor,b.floor),Math.max(a.roof,b.roof),a.floor<=b.floor?a.zone:b.zone);
    }
    public long hash(int x,int y,int z){
        long v=seed^((long)x*0x9E3779B97F4A7C15L)^((long)y*0xC2B2AE3D27D4EB4FL)^((long)z*0x165667B19E3779F9L);
        v=(v^(v>>>30))*0xBF58476D1CE4E5B9L;
        v=(v^(v>>>27))*0x94D049BB133111EBL;
        return v^(v>>>31);
    }
    /** Compact seeded veins, not a global biome modifier. */
    public int vein(int x,int y,int z){
        int gx=Math.floorDiv(x,7),gy=Math.floorDiv(y,5),gz=Math.floorDiv(z,7);
        long h=hash(gx,gy,gz);
        int dx=Math.floorMod(x,7)-(2+(int)Math.floorMod(h,3));
        int dy=Math.floorMod(y,5)-2;
        int dz=Math.floorMod(z,7)-(2+(int)Math.floorMod(h>>>8,3));
        if(dx*dx+dy*dy*2+dz*dz>7)return -1;
        return (int)Math.floorMod(h>>>16,100);
    }
}
