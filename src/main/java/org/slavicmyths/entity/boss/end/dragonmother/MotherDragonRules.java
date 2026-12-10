package org.slavicmyths.entity.boss.end.dragonmother;

/** Encounter contract, independent of world and client. */
public final class MotherDragonRules {
    public static final float HEALTH=3600,FLOOR=150;
    public static final int SUMMON_LIMIT=6;
    public static int phase(float hp){return hp<=FLOOR?5:hp<=900?4:hp<=1800?3:hp<=2700?2:1;}
    public static int armorTier(int phase){return phase>=2&&phase<=4?phase-1:0;}
    public static float mitigation(int phase){return switch(phase){case 3->.08F;case 4->.16F;default->0F;};}
    public static int recovery(int phase){return switch(phase){case 1->13;case 2->11;case 3->9;default->7;};}
    public static long cooldown(Skill skill,int phase){return Math.max(skill.duration+8,(long)(skill.cooldown*(phase>=3?.88:.98)));}
    public static float pressure(int phase){return 1F+.12F*Math.max(0,phase-1);}
    /** Raw damage after pressure and resonance, before vanilla resistance/enchantments. */
    public static float magicDamage(float raw,int phase){
        float cap=switch(phase){case 1->14;case 2->16;case 3->18;default->20;};
        return Math.min(raw*.52F,cap);
    }
    public static boolean magic(Skill skill){return switch(skill){
        case LIGHT,DARK,CROSS_VOID,HEART,BONE_SPIKES,BONE_RAIN,BONE_HANDS,CAGE->true;
        default->false;
    };}
    public static boolean boneWave(int phase,int tick){return tick==22||tick==42||phase>=3&&tick==62;}

    public enum Skill {
        IDLE(0,0,0,0), AXE(30,55,1,1), HAMMER(40,85,1,1), COMBO(58,125,1,1),
        BONE_SPIKES(55,110,1,4), BONE_HANDS(65,180,1,4), CAGE(65,210,1,4), LIGHT(48,100,1,4),
        DARK(65,130,1,4), PACK(50,420,1,4), BITE(32,65,2,4), JAWS(65,180,2,4),
        TAILS(50,100,2,4), BREATH(60,125,2,4), WINGS(48,100,2,4), DIVE(65,155,2,4),
        BONE_RAIN(70,150,3,4), CROSS_VOID(80,180,3,4), HEART(100,220,4,4),
        TRANSFORM(65,0,0,0), YIELD(60,0,0,0), STOMP(36,80,2,4);
        public final int duration,cooldown,min,max;
        Skill(int duration,int cooldown,int min,int max){this.duration=duration;this.cooldown=cooldown;this.min=min;this.max=max;}
        public boolean allowed(int phase){return phase>=min&&phase<=max&&min>0;}
    }
    private MotherDragonRules(){}
}
