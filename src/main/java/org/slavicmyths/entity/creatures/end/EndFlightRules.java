package org.slavicmyths.entity.creatures.end;

/** Pure bounded flight/spawn policy shared by runtime and regression. */
public final class EndFlightRules {
    public static final int CENTRAL_RADIUS=768, SPAWN_MIN_RADIUS=32, SPAWN_MAX_RADIUS=80, LOCAL_CAP=14;
    public static final int MIN_Y=24,MAX_Y=200,ATTACK_WINDUP=10,ATTACK_COOLDOWN=50;
    public static boolean outer(double x,double z){return Math.hypot(x,z)>CENTRAL_RADIUS;}
    public static double altitude(double desired,int maxHeight,float height){return Math.clamp(desired,MIN_Y,Math.min(MAX_Y,maxHeight-height-2));}
    public static boolean canAttack(EndFaunaSpecies kind,boolean provoked,boolean peaceful){return !peaceful&&(kind.predator()||kind==EndFaunaSpecies.VOID_RAY&&provoked);}
    public static int available(int local,int speciesLocal,EndFaunaSpecies kind){return Math.max(0,Math.min(kind.group,Math.min(LOCAL_CAP-local,kind.maxLocal-speciesLocal)));}
    public static boolean strike(int remaining){return remaining==1;}
    private EndFlightRules(){}
}
