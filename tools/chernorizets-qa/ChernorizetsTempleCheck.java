package org.slavicmyths.world.dimensions.end;
import java.util.EnumSet;
public final class ChernorizetsTempleCheck {
    private static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
    private static ChernorizetsTemplePlan.Material m(ChernorizetsTemplePlan p,int x,int y,int z){return p.material(p.column(x,z),y);}
    public static void main(String[] args){
        for(long seed:new long[]{1,576,20261024,777,9823}){
            var p=new ChernorizetsTemplePlan(seed);var copy=new ChernorizetsTemplePlan(seed,ChernorizetsTemplePlan.VERSION);
            var palette=EnumSet.noneOf(ChernorizetsTemplePlan.Material.class);
            int floor=0,clear=0;
            for(int x=-50;x<=50;x++)for(int z=-50;z<=50;z++){
                var c=p.column(x,z);var other=copy.column(x,z);
                for(int y=-18;y<=42;y++){
                    var v=p.material(c,y);check(v==copy.material(other,y),"determinism");
                    if(v!=null){check(ChernorizetsTemplePlan.footprint(x,z),"footprint");palette.add(v);}
                }
                if(ChernorizetsTemplePlan.oct(x,z)<=10){
                    check(m(p,x,0,z)!=null&&m(p,x,0,z)!=ChernorizetsTemplePlan.Material.AIR,"arena floor");floor++;
                    if(m(p,x,4,z)==ChernorizetsTemplePlan.Material.AIR)clear++;
                }
            }
            check(floor==clear&&floor>300,"open arena");
            check(m(p,14,1,3)==ChernorizetsTemplePlan.Material.BENCH_N,"seating");
            check(m(p,0,4,-18)==ChernorizetsTemplePlan.Material.CRYSTAL,"altar crystal");
            check(m(p,0,3,-18)==ChernorizetsTemplePlan.Material.CHISELED_BRICK,"altar crystal full support");
            check(m(p,0,1,17)==ChernorizetsTemplePlan.Material.LIGHT,"aisle does not overwrite crystal support");
            check(m(p,30,2,-2)==ChernorizetsTemplePlan.Material.WOOD_SLAB,"attendants table");
            check(m(p,8,10,6)==ChernorizetsTemplePlan.Material.SOUL_LANTERN,"suspended light");
            for(int z=0;z<=44;z++)for(int y=3;y<=5;y++)check(m(p,0,y,z)==ChernorizetsTemplePlan.Material.AIR,"main approach "+z+"/"+y);
            for(int i=0;i<8;i++){double a=2*Math.PI*(i+.5)/8;int x=(int)Math.round(31*Math.cos(a)),z=(int)Math.round(31*Math.sin(a));check(m(p,x,16,z)!=ChernorizetsTemplePlan.Material.AIR,"idol "+i);}
            check(palette.containsAll(EnumSet.of(ChernorizetsTemplePlan.Material.STONE,ChernorizetsTemplePlan.Material.COBBLE,
                ChernorizetsTemplePlan.Material.STONE_BRICK,ChernorizetsTemplePlan.Material.CLAY_BRICK,ChernorizetsTemplePlan.Material.ANDESITE)),"varied masonry");
            System.out.println("CHERNORIZETS_TEMPLE_PLAN_PASS seed="+seed+" arena="+floor+" materials="+palette.size());
        }
    }
}
