package org.slavicmyths.entity.boss.end.sirin;

import java.util.HashSet;

public final class SirinBossCheck {
    private static void require(boolean ok,String label){if(!ok)throw new AssertionError(label);}
    public static void main(String[] args){
        require(SirinSkill.phase(2800,2800)==1,"start phase");
        require(SirinSkill.phase(1821,2800)==1&&SirinSkill.phase(1820,2800)==2,"65 percent boundary");
        require(SirinSkill.phase(841,2800)==2&&SirinSkill.phase(840,2800)==3,"30 percent boundary");
        var union=new HashSet<SirinSkill>();
        for(int p=1;p<=3;p++){
            var pool=SirinSkill.pool(p);union.addAll(pool);
            require(pool.contains(SirinSkill.SONG),"song phase "+p);
            for(var skill:pool){
                require(skill.minimum<=p,"early skill");
                require(p==1?skill.kind!=SirinSkill.Kind.SPEAR:skill.kind!=SirinSkill.Kind.TRIDENT,"weapon phase "+skill);
                require(skill.impact>0&&skill.impact<skill.duration,"telegraph "+skill);
                require(skill.hits(skill.impact),"first hit "+skill);
                for(int t=skill.duration+1;t<=skill.duration+60;t++)require(!skill.hits(t),"late damage "+skill);
            }
        }
        require(union.size()==27,"27 prototype attacks");
        require(!SirinSkill.pool(2).contains(SirinSkill.SIX_WING_STORM)&&SirinSkill.pool(3).contains(SirinSkill.SIX_WING_STORM),"six-wing finale");
        System.out.println("SIRIN_BOSS_RULES_PASS: 2800 HP, 1820/840 transitions, 27 attack patterns, phase-appropriate weapon and telegraph windows");
    }
}
