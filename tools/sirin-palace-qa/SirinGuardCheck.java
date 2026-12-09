package org.slavicmyths.entity.creatures.end.sirin;

import java.util.*;
import org.slavicmyths.world.dimensions.end.SirinPalacePlan;
public final class SirinGuardCheck {
    private static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    public static void main(String[] args){
        var counts=new EnumMap<SirinGuardProfile,Integer>(SirinGuardProfile.class);var positions=new HashSet<String>();
        check(SirinGuardPosts.POSTS.size()==56,"56 posts");
        long mask=0;
        for(var p:SirinGuardPosts.POSTS){
            check(p.id()>=0&&p.id()<56,"stable ID");
            check((mask&(1L<<p.id()))==0,"duplicate ID");mask|=1L<<p.id();
            check(positions.add(p.x()+":"+p.y()+":"+p.z()),"duplicate position");
            counts.merge(p.profile(),1,Integer::sum);
            for(long seed:new long[]{0,1,-1,572202612L}){
                var plan=new SirinPalacePlan(seed);var c=plan.column(p.x(),p.z());
                boolean clear=false;
                for(int dy=0;dy<=3;dy++)if(plan.material(c,p.y()+dy)==null&&plan.material(c,p.y()+dy+1)==null){clear=true;break;}
                check(clear,"post blocked "+p+" seed="+seed);
            }
        }
        check(mask==(1L<<56)-1,"all bits");
        check(counts.get(SirinGuardProfile.SWORDS)==28&&counts.get(SirinGuardProfile.SPEAR)==20&&counts.get(SirinGuardProfile.TRIDENT)==8,"approved distribution");
        var rng=new Random(572);counts.clear();for(int i=0;i<30000;i++)counts.merge(SirinGuardProfile.random(rng),1,Integer::sum);
        for(var p:SirinGuardProfile.values()){
            check(SirinGuardProfile.byId(p.id)==p,"save ID");
            check(counts.get(p)>9500&&counts.get(p)<10500,"uniform spawn profiles");
            int hits=0;for(int t=1;t<=p.windup;t++)if(p.hitAt(t))hits++;
            check(hits==(p==SirinGuardProfile.SWORDS?2:1),"attack timing");
        }
        check(SirinGuardProfile.SWORDS.health==100&&SirinGuardProfile.SPEAR.health==120&&SirinGuardProfile.TRIDENT.health==140,"HP");
        System.out.println("SIRIN_GUARD_RULES_PASS: 56 distinct clear posts, 30000 egg profile samples, stable IDs and attack windows");
    }
}
