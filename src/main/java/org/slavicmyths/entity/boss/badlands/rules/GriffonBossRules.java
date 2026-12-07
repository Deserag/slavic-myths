package org.slavicmyths.entity.boss.badlands.rules;

/** Authoritative fight constants: damage is raw HP before armor. */
public final class GriffonBossRules {
    private GriffonBossRules(){}
    public static final int HP=1000, LEVEL=6, ARMOR=12, TOUGHNESS=4, BASE_DAMAGE=24;
    public static final int REST=0, FLIGHT=1, LAND=2, DIVE=3, WING=4, PECK=5, GRAB=6, DUST=7, CALL=8, CHARGE=9, TRANSITION=10, DEATH=11;
    public static int phase(float hp){return hp<=500?2:1;}
    public static boolean allowed(int a,int phase){return switch(a){case DIVE,GRAB,CALL->phase==1;case DUST,CHARGE->phase==2;case WING,PECK->true;default->false;};}
    public static int duration(int a){return switch(a){case DIVE->56;case WING->36;case PECK->28;case GRAB->70;case DUST->48;case CALL->50;case CHARGE->42;case TRANSITION->48;case LAND->100;case FLIGHT->100;case DEATH->20;default->1;};}
    public static int contact(int a){return switch(a){case DIVE->40;case WING->16;case PECK->12;case GRAB->22;case DUST->13;case CALL->23;case CHARGE->28;default->-1;};}
    public static int cooldown(int a,int phase){int cd=switch(a){case DIVE->240;case WING->140;case PECK->50;case GRAB->500;case DUST->400;case CALL->600;case CHARGE->200;default->0;};return phase==2?cd*4/5:cd;}
    public static float damage(int a,int phase){float d=switch(a){case DIVE->26;case WING->18;case PECK->20;case GRAB->18;case DUST->8;case CHARGE->24;default->0;};return phase==2?d*1.25F:d;}
    public static float partMultiplier(int part){return switch(part){case 0->1.35F;case 1,2,3,4->.85F;case 5,6->.75F;default->1F;};}
    public static final float WING_THRESHOLD=110, GRAB_ESCAPE=60;
    public static final int FLOCK_MIN=3,FLOCK_MAX=6,REINFORCEMENTS=3;
}
