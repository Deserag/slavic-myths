package org.slavicmyths.world.dimensions.end;
import org.slavicmyths.entity.boss.end.chernorizets.ChernorizetsRules;
import static org.slavicmyths.entity.boss.end.chernorizets.ChernorizetsRules.*;
public final class ChernorizetsCombatCheck {
    private static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
    public static void main(String[] args){
        check(phase(3200)==1&&phase(2080)==2&&phase(960)==3,"phase thresholds");
        check(ritual(90,20)==100&&ritual(4,-25)==0,"bounded rite");
        int skills=0;for(Skill s:Skill.values())if(s.allowed(3))skills++;
        check(skills==27,"27 selectable skills plus culmination");
        for(int p=1;p<=3;p++){check(magic(1000,p)<=18,"magic cap");check(simultaneous(p)<=awakened(p),"concurrency");}
        check(weight(Skill.AXE,1,18,0,0,0,true)==0&&weight(Skill.ORB,1,18,0,0,0,true)>0,"range selection");
        check(weight(Skill.AXE,1,3,8,0,0,true)==0,"anti-air range");
        var plan=new ChernorizetsTemplePlan(576);
        for(int i=0;i<IDOLS;i++){int x=postX(i),z=postZ(i);
            check(plan.material(plan.column(x,z),1)==ChernorizetsTemplePlan.Material.BLACK_BRICK,"idol pedestal "+i);
            for(int y=2;y<=6;y++)check(plan.material(plan.column(x,z),y)==ChernorizetsTemplePlan.Material.AIR,"idol space "+i);
        }
        System.out.println("CHERNORIZETS_COMBAT_PASS phases, range, magic cap, rite, 8 posts, 28 attack entries");
    }
}
