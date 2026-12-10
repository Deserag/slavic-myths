package org.slavicmyths.entity.boss.end.chernorizets;

/** Shared pure encounter rules; all values are server-owned. */
public final class ChernorizetsRules {
    public static final float HP=3200;
    public static final int IDOLS=8;
    private static final int[][] POSTS={{-11,-14},{11,-14},{-17,-10},{17,-10},{-17,11},{17,11},{-8,17},{8,17}};
    public static int postX(int i){return POSTS[i][0];}public static int postZ(int i){return POSTS[i][1];}
    public static int phase(float hp){return hp>2080?1:hp>960?2:3;}
    public static int awakened(int phase){return phase==1?2:phase==2?4:8;}
    public static int simultaneous(int phase){return phase==1?2:phase==2?3:4;}
    public static int recovery(int phase){return phase==1?16:phase==2?13:10;}
    public static float magic(float raw,int phase){return Math.min(raw*.70F,phase==1?14:phase==2?16:18);}
    public static int ritual(int current,int gain){return Math.clamp(current+gain,0,100);}
    public enum Skill {
        IDLE(0,0,0), AXE(32,64,1), DOUBLE(48,100,1), SHAFT(30,75,1), CRUSH(44,110,1),
        ORB(38,80,1), SEAL(45,105,1), ANCESTORS(55,260,1), SILENCE(42,180,1), PRAYER(80,240,1),
        SPIN(56,130,2), BLADE(40,100,2), STEP(48,125,2), IDOL_WRATH(48,145,2), DANCE(70,170,2),
        CHAINS(42,155,2), MIRROR(55,260,2), RUPTURE(58,145,2), GREAT_SILENCE(52,220,2), OFFERING(75,260,2),
        DIVINE_AXE(56,145,3), EIGHT(80,250,3), GATES(65,280,3), JUDGMENT(68,180,3), RIFT(55,140,3),
        STORM(70,185,3), PRISON(58,185,3), LAST(65,190,3), MANIFEST(120,0,0), EXHAUSTED(65,0,0);
        public final int duration,cooldown,minPhase;
        Skill(int duration,int cooldown,int minPhase){this.duration=duration;this.cooldown=cooldown;this.minPhase=minPhase;}
        public boolean allowed(int phase){return minPhase>0&&phase>=minPhase;}
        public boolean melee(){return switch(this){case AXE,DOUBLE,SHAFT,CRUSH,SPIN,STEP,DIVINE_AXE,LAST->true;default->false;};}
        public boolean channel(){return this==PRAYER||this==OFFERING||this==MANIFEST;}
        public static Skill byId(int id){return values()[Math.clamp(id,0,values().length-1)];}
    }
    public static int weight(Skill s,int phase,double distance,double vertical,int ritual,int spirits,boolean visible){
        if(!s.allowed(phase))return 0;
        if(s.melee())return distance<7&&Math.abs(vertical)<4&&visible?18: s==Skill.STEP&&distance<18?10:0;
        return switch(s){
            case ORB,BLADE,RIFT->visible?distance>7?20:8:0;
            case PRAYER,OFFERING->ritual<75?12:2;
            case ANCESTORS,MIRROR,GATES->spirits<4?12:0;
            case IDOL_WRATH,EIGHT->15;
            case SILENCE,GREAT_SILENCE,CHAINS,PRISON->distance<20?10:4;
            default->distance<30?13:0;
        };
    }
    private ChernorizetsRules(){}
}
