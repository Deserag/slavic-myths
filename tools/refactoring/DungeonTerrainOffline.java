package org.slavicmyths.dungeon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.function.IntBinaryOperator;

public final class DungeonTerrainOffline {
    private record Sample(int map, int x, int z) {}
    private static int oldLow(DungeonPlan p,int x,int z,int surface,boolean badlands,IntBinaryOperator height) {
        int low=surface;
        for(var b:p.boxes)if(b.floor()==0){
            for(int dx=b.x0();dx<=b.x1();dx+=8)for(int dz=b.z0();dz<=b.z1();dz+=8)low=Math.min(low,height.applyAsInt(x+dx,z+dz));
            if(badlands){
                for(int dx=b.x0();dx<=b.x1();dx+=8)low=Math.min(low,height.applyAsInt(x+dx,z+b.z1()));
                for(int dz=b.z0();dz<=b.z1();dz+=8)low=Math.min(low,height.applyAsInt(x+b.x1(),z+dz));
                low=Math.min(low,height.applyAsInt(x+b.x1(),z+b.z1()));
            }
        }
        return low;
    }
    private static boolean oldDry(int x,int z,int surface,IntBinaryOperator floor,IntBinaryOperator top) {
        for(int dx=-2;dx<=2;dx+=2)for(int dz=-2;dz<=2;dz+=2){
            int ground=floor.applyAsInt(x+dx,z+dz);
            if(Math.abs(ground-surface)>1||top.applyAsInt(x+dx,z+dz)!=ground)return false;
        }
        return true;
    }
    private static IntBinaryOperator sampler(List<Sample> trace,int map,long seed,boolean gentle) {
        return (x,z)->{
            trace.add(new Sample(map,x,z));
            int h = Math.floorMod((int)(seed ^ (x*73519L) ^ (z*9187L)),gentle?3:80);
            return gentle ? 63 + h + (map==1 && seed%4==0 ? 1:0) : h;
        };
    }
    public static void main(String[] args) {
        int[][] offsets={{0,0},{8,0},{0,8},{-8,0},{0,-8},{8,8},{-8,8},{-8,-8},{8,-8},{16,0},{0,16},{-16,0},{0,-16}};
        if (!DungeonTerrainPolicy.BADLANDS_OFFSETS.equals(Arrays.stream(offsets).map(a->new DungeonPlan.Point(a[0],a[1])).toList())) throw new AssertionError("Offset order");
        Random rng=new Random(20261205L);
        long calls=0;
        for(int i=0;i<512;i++){
            long seed=rng.nextLong();int x=rng.nextInt(),z=rng.nextInt();
            DungeonPlan plan=DungeonPlan.create(seed,3+i%3,1+i%3,i%2==0);
            for(boolean far:new boolean[]{false,true}){
                List<Sample> a=new ArrayList<>(),b=new ArrayList<>();
                int expected=oldLow(plan,x,z,64,far,sampler(a,0,seed,false));
                int actual=DungeonTerrainPolicy.lowestRoof(plan,x,z,64,far,sampler(b,0,seed,false));
                if(expected!=actual||!a.equals(b))throw new AssertionError("Roof sampling");
                calls+=a.size();
            }
            for(boolean gentle:new boolean[]{false,true}){
                List<Sample> a=new ArrayList<>(),b=new ArrayList<>();
                boolean expected=oldDry(x,z,64,sampler(a,0,seed,gentle),sampler(a,1,seed,gentle));
                boolean actual=DungeonTerrainPolicy.dryWell(x,z,64,sampler(b,0,seed,gentle),sampler(b,1,seed,gentle));
                if(expected!=actual||!a.equals(b))throw new AssertionError("Well short circuit");
                calls+=a.size();
            }
        }
        System.out.println("PASS dungeon terrain: "+calls+" identical ordered sample calls, 13 retry offsets");
    }
}
