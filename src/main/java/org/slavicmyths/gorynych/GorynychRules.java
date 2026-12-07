package org.slavicmyths.gorynych;
/** Compatibility entry point; all production formulas live in org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules. */
public final class GorynychRules {
 public static final float HP=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.HP;
 public static final float TRANSFORM_HP=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.TRANSFORM_HP;
 public static final float FLOOR=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.FLOOR;
 public static final String BALANCE=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.BALANCE;
 public static final int BALANCE_VERSION=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.BALANCE_VERSION;
 public static final int PATROL=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.PATROL;
 public static final int GROUND=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.GROUND;
 public static final int TRANSFORM=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.TRANSFORM;
 public static final int AIR=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.AIR;
 public static final int EXHAUSTED=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.EXHAUSTED;
 public static final int CLEANSING=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.CLEANSING;
 public static final int PURIFIED=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.PURIFIED;
 public static final int TRANSFORM_TICKS=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.TRANSFORM_TICKS;
 public static final int CLEANSE_TICKS=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.CLEANSE_TICKS;
 public static final int GRAB_MAX=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.GRAB_MAX;
 public static final int GRAB_IMMUNITY=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.GRAB_IMMUNITY;
 public static final int CLOUD_LIFE=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.CLOUD_LIFE;
 public static final int CLOUD_USES=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.CLOUD_USES;
 public static final int SHED_INTERVAL=org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.SHED_INTERVAL;
 public static boolean migrate(net.minecraft.nbt.CompoundTag n,String hpKey,String stateKey){return org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.migrate(n,hpKey,stateKey);}
 public static float remaining(float hp,float damage){return org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.remaining(hp,damage);}
 public static int clean(int mask,int head){return org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.clean(mask,head);}
 public static boolean canClean(int state,int mask,int head){return org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules.canClean(state,mask,head);}
 private GorynychRules(){}
}
