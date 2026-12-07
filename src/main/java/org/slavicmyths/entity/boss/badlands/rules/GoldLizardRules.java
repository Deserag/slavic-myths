package org.slavicmyths.entity.boss.badlands.rules;
public final class GoldLizardRules {
 private GoldLizardRules(){}
 public static final int HP=1200, LEVEL=6, IDLE=0,BITE=1,TAIL=2,CHARGE=3,BURROW=4,QUAKE=5,SCALES=6,RIFT=7,TRANSITION=8,STUN=9,DEATH=10;
 public static int phase(float hp){return hp<=420?3:hp<=840?2:1;}
 public static float protection(int p){return p==1?.35F:p==2?.20F:.10F;}
 public static boolean allowed(int a,int p){return a>=BITE&&a<=RIFT&&(p>=2||a==BITE||a==TAIL||a==CHARGE||a==QUAKE);}
 public static int cooldown(int a,int p){int n=switch(a){case BITE->60;case TAIL->140;case CHARGE->360;case BURROW->440;case QUAKE->300;case SCALES->320;case RIFT->400;default->0;};return p==3?n*7/10:n;}
 public static int duration(int a){return switch(a){case BITE->28;case TAIL->40;case CHARGE->58;case BURROW->76;case QUAKE->60;case SCALES->42;case RIFT->58;case TRANSITION->40;case STUN->80;case DEATH->20;default->1;};}
 public static int contact(int a){return switch(a){case BITE->13;case TAIL->20;case CHARGE->18;case BURROW->54;case QUAKE->25;case SCALES->18;case RIFT->22;default->-1;};}
 public static float damage(int a,int p){float d=switch(a){case BITE->22;case TAIL->28;case CHARGE->26;case BURROW->24;case QUAKE->20;case SCALES->16;case RIFT->24;default->0;};return p==3?d*1.25F:d;}
 public static double speed(int p){return p==1?1:p==2?1.25:1.5;}
}
