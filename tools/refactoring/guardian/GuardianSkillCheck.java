package org.slavicmyths.entity.boss.end.lighthouse;
import java.util.Arrays;
public final class GuardianSkillCheck {
    private static void require(boolean value,String what){if(!value)throw new AssertionError(what);}
    public static void main(String[] args){
        require(GuardianSkill.values().length==19,"18 skills + idle");
        require(GuardianSkill.phase(2700,2700)==1&&GuardianSkill.phase(2700*.65F+.01F,2700)==1,"phase I");
        require(GuardianSkill.phase(2700*.65F,2700)==2&&GuardianSkill.phase(2700*.30F+.01F,2700)==2,"phase II");
        require(GuardianSkill.phase(2700*.30F,2700)==3&&GuardianSkill.phase(1,2700)==3,"phase III");
        int main=0,halo=0,beacon=0;
        for(var s:GuardianSkill.values())if(s!=GuardianSkill.NONE){
            require(s.windup>=18&&s.duration>s.windup,"readable telegraph "+s);
            require(s.phase>=1&&s.phase<=3&&s.allowed(3),"phase gating "+s);
            require(GuardianSkill.byId(s.ordinal())==s,"stable synced ID "+s);
            if(s.halo)halo++;else main++;
            if(s.beacon())beacon++;
        }
        require(main==13&&halo==5&&beacon==3,"skill families");
        require(GuardianSkill.HALO_ULTIMATE.phase==3&&GuardianSkill.BEACON_POLARITY.phase==3,"final phase skills");
        require(GuardianSkill.byId(-1)==GuardianSkill.NONE&&GuardianSkill.byId(999)==GuardianSkill.NONE,"safe unknown ID");
        System.out.println("GUARDIAN_RULES_PASS 18 skills, 3 HP phases, telegraph bounds and independent halo channel");
    }
}
