package org.slavicmyths.world.dimensions.end;

import java.util.HashSet;

public final class DragonMotherIslandCheck {
    private static void check(boolean value,String what){if(!value)throw new AssertionError(what);}
    private static DragonMotherIslandPlan.Material m(DragonMotherIslandPlan p,int x,int y,int z){return p.material(p.column(x,z),y);}
    public static void main(String[] args){
        for(long seed:new long[]{568,20261024,1,77,987654321}){
            var p=new DragonMotherIslandPlan(seed);var copy=new DragonMotherIslandPlan(seed,p.version());
            check(p.version()==1,"version");
            check(m(p,0,0,0)!=null,"main hall floor");
            for(int y=1;y<=35;y++)check(m(p,0,y,0)==null,"central chamber "+y);
            check(m(p,0,43,0)!=null,"main hall roof");
            int floor=0,air=0;
            for(int x=-45;x<=45;x++)for(int z=-32;z<=32;z++){
                if(Math.hypot(x/51.0,z/39.0)>.87)continue;
                if(m(p,x,0,z)!=null)floor++;
                if(m(p,x,14,z)==null)air++;
            }
            check(floor>3800&&air>3500,"continuous hall and open flight space "+floor+"/"+air);
            for(int x=-83;x<=83;x++){check(m(p,x,0,0)!=null,"east/west entrance floor "+x);check(m(p,x,6,0)==null,"east/west mouth "+x);}
            for(int z=-69;z<=69;z++){check(m(p,0,0,z)!=null,"north/south entrance floor "+z);check(m(p,0,6,z)==null,"north/south mouth "+z);}
            int previous=0;
            for(int x=-78;x<=52;x++){
                var c=p.column(x,-24);int h=c.mainPath();
                check(h-previous<=1&&h>=previous,"ramp continuity "+x);
                check(m(p,x,h,-24)!=null,"ramp floor "+x);
                for(int y=h+1;y<=h+3;y++)check(m(p,x,y,-24)==null,"ramp headroom "+x+"/"+y);
                previous=h;
            }
            check(previous==DragonMotherIslandPlan.ARENA_Y,"route joins arena");
            check(m(p,48,57,-24)==null,"opening through plateau for final ascent");
            check(m(p,52,57,-24)!=null,"level landing onto arena");
            for(int x=-43;x<=-7;x++){var c=p.column(x,27);int h=c.galleryPath();check(m(p,x,h,27)!=null&&m(p,x,h+1,27)==null,"gallery access "+x);}
            for(int x=-52;x<=-16;x++){var c=p.column(x,-11);int h=c.lowerPath();check(m(p,x,h,-11)!=null&&m(p,x,h+1,-11)==null,"lower access "+x);}
            check(m(p,-48,-18,-8)!=null,"lower den floor");
            check(m(p,44,57,0)!=null&&m(p,44,64,0)==null,"arena");
            check(m(p,44,58,27)==null,"arena open battle apron");
            int ribs=0;for(int x=24;x<=64;x++)for(int z=-20;z<=20;z++)for(int y=60;y<=72;y++)if(m(p,x,y,z)==DragonMotherIslandPlan.Material.BONE)ribs++;
            check(ribs>50,"nest ribs "+ribs);
            check(DragonMotherIslandPlan.SATELLITES.size()==6,"six satellites");
            for(var s:DragonMotherIslandPlan.SATELLITES){
                var c=p.column(s.x(),s.z());check(c.satFloor()==s.y()+2&&m(p,s.x(),s.y(),s.z())!=null,"satellite mass");
                check(Math.abs(s.x())+s.radius()+2<=125&&Math.abs(s.z())+s.radius()+2<=125,"satellite bounds");
            }
            for(int x=-125;x<=125;x+=3)for(int z=-125;z<=125;z+=3){
                var c=p.column(x,z);check(c.equals(copy.column(x,z)),"deterministic column");
                for(int y=DragonMotherIslandPlan.BOTTOM;y<=DragonMotherIslandPlan.TOP;y+=3){
                    var value=p.material(c,y);
                    check(value==copy.material(c,y),"deterministic voxel");
                    if(value!=null)check(y>=p.bottomAt(c)&&y<=p.topAt(c),"column bounds "+x+"/"+y+"/"+z);
                }
            }
            check(p.crystals().size()>=26,"crystal coverage");
            var stages=new HashSet<Integer>();for(var site:p.crystals())stages.add(site.stage());
            check(stages.size()==5,"five crystal stages in blueprint");
            System.out.println("DRAGON_MOTHER_PLAN_PASS seed="+seed+" hall="+floor+" open="+air+" ribs="+ribs+" crystals="+p.crystals().size());
        }
    }
}
