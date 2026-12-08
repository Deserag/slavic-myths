package org.slavicmyths.entity.boss.deadbog;

/** Pure tuning and attack timing shared by server and client. */
public final class DeadBogBossRules {
    public static final float MAX_HP=1300F;
    public static final int WAKE=60, RECOVERY=24;
    public static final double TARGET_RANGE=48, LEASH=64;
    public enum Skill {
        NONE(0,0,0), SWEEP(34,18,18), ROOT_SLAM(42,13,22),
        ROOT_GRASP(36,20,16), AWAKEN_GROVE(48,26,0),
        SKY_LASH(30,30,18), HEART_SHOCK(32,22,25);
        public final int windup; public final double reach; public final float damage;
        Skill(int windup,double reach,float damage){this.windup=windup;this.reach=reach;this.damage=damage;}
        public static Skill byId(int id){return id>=0&&id<values().length?values()[id]:NONE;}
    }
    public static int phase(float hp){return hp<=MAX_HP*.25F?3:hp<=MAX_HP*.60F?2:1;}
    public static int cooldown(int phase){return phase==1?50:phase==2?38:27;}
    public static Skill rotation(int phase,int cursor){
        Skill[] choices=switch(phase){
            case 1->new Skill[]{Skill.SWEEP,Skill.ROOT_SLAM};
            case 2->new Skill[]{Skill.SWEEP,Skill.ROOT_GRASP,Skill.ROOT_SLAM,Skill.AWAKEN_GROVE};
            default->new Skill[]{Skill.HEART_SHOCK,Skill.ROOT_GRASP,Skill.SWEEP,Skill.ROOT_SLAM};
        };
        return choices[Math.floorMod(cursor,choices.length)];
    }
    public static int brokenBranches(float hp){return hp>MAX_HP*.25F?0:Math.clamp(1+(int)((MAX_HP*.25F-hp)/65F),1,5);}
    private DeadBogBossRules(){}
}
