package org.slavicmyths.entity.creatures.end.sirin;

/** One entity type, stable saved profile IDs and distinct attack timings. */
public enum SirinGuardProfile {
    SWORDS(0,100,8,2.7,0.38,30,24),
    SPEAR(1,120,11,4.2,0.34,26,32),
    TRIDENT(2,140,12,16,0.30,24,52);
    public final int id,health,damage,windup,cooldown;
    public final double reach,speed;
    SirinGuardProfile(int id,int health,int damage,double reach,double speed,int windup,int cooldown){
        this.id=id;this.health=health;this.damage=damage;this.reach=reach;this.speed=speed;this.windup=windup;this.cooldown=cooldown;
    }
    public static SirinGuardProfile byId(int id){return switch(id){case 1->SPEAR;case 2->TRIDENT;default->SWORDS;};}
    public static SirinGuardProfile random(java.util.Random random){return byId(random.nextInt(3));}
    public boolean hitAt(int elapsed){return switch(this){case SWORDS->elapsed==10||elapsed==22;case SPEAR->elapsed==16;case TRIDENT->elapsed==16;};}
}
