package org.slavicmyths.entity.boss.badlands.rules;

/** Server and renderer share the same tick clock; no global attribute limits are changed. */
public final class ClayGolemRules {
 public static final float HP=1800, HALF=900;
 public static final int IDLE=0, SLAM=1, SWEEP=2, SPIKES=3, THROW=4, GRAB=5, QUAKE=6, MINIONS=7, REBUILD=8, WALL=9, BURST=10, BURIAL=11, TRANSITION=12, DEATH=13;
 public static final int HEAD=0,CHEST=1,CORE=2,HEAVY=3,LIGHT=4,LEFT_LEG=5,RIGHT_LEG=6;
 public static final int ALL=(1<<7)-1-(1<<CORE), MAX_REBUILDS=3;
 private static final int[] LENGTH={40,112,54,76,60,62,110,70,120,72,100,72,55,40};
 private static final int[] HIT={0,67,28,40,34,34,18,45,120,40,60,40,0,0};
 private static final int[] COOLDOWN={0,140,80,180,120,240,360,600,900,360,700,500,0,0};
 private static final float[] DAMAGE={0,30,22,18,24,8,10,0,0,10,0,10,0,0};
 private static final float[] DAMAGE2={0,36,26,22,28,10,12,0,0,10,36,12,0,0};
 public static int phase(float health){return health>HALF?1:2;}
 public static boolean intact(int mask,int part){return (mask&(1<<part))!=0;}
 public static int broken(int mask){return Integer.bitCount(ALL&~mask);}
 public static int armor(int mask){return Math.max(6,24-3*broken(mask));}
 public static float speed(int mask){return 1+Math.min(.5F,broken(mask)*.1F);}
 public static int scaled(int ticks,int mask){return Math.max(1,Math.round(ticks/speed(mask)));}
 public static int duration(int a,int mask){return a==REBUILD||a==TRANSITION||a==DEATH?LENGTH[a]:scaled(LENGTH[a],mask);}
 public static int contact(int a,int mask,int phase){if(a==REBUILD)return 120;if(a==BURIAL)return phase==1?40:30;return scaled(HIT[a],mask);}
 public static int cooldown(int a,int mask,int phase){if(a==BURIAL)return phase==1?500:360;if(a==REBUILD)return 900;return scaled(COOLDOWN[a],mask);}
 public static float damage(int a,int phase){return (phase==1?DAMAGE:DAMAGE2)[a];}
 public static float threshold(int part){return switch(part){case HEAD->105;case CHEST->220;case HEAVY->165;case LIGHT->125;case LEFT_LEG,RIGHT_LEG->140;default->Float.MAX_VALUE;};}
 public static boolean allowed(int a,int phase,int mask,int rebuilds){return switch(a){case SLAM,SWEEP,SPIKES->intact(mask,HEAVY);case THROW,GRAB,WALL,BURIAL->intact(mask,LIGHT)||a==BURIAL;case QUAKE->intact(mask,LEFT_LEG)||intact(mask,RIGHT_LEG);case MINIONS->broken(mask)>0;case REBUILD->phase==1&&broken(mask)>0&&rebuilds<MAX_REBUILDS;case BURST->phase==2;default->false;};}
 public static int trapLimit(int phase){return phase==1?3:5;}
 public static int trapTicks(int phase){return phase==1?140:200;}
 public static int trapDot(int phase){return phase==1?3:4;}
 public static double movement(int mask){return Math.min(.19,.14+broken(mask)*.008)*(intact(mask,LEFT_LEG)&&intact(mask,RIGHT_LEG)?1:.75);}
 private ClayGolemRules(){}
}
