package org.slavicmyths.entity.boss.badlands.rules;

/** Local Aspid combat contract. All durations are game ticks, damage is raw HP. */
public final class AspidRules {
    public static final int BASE_HP=2200, EXTRA_HP=200, MAX_PLAYERS=6, LEVEL=9;
    public static final int ARMOR=20, TOUGHNESS=8, BASE_DAMAGE=32, OVERHEAT_TICKS=240;
    public static final double MAX_HEAT=100, CRITICAL_HEAT=75, RESET_HEAT=25;
    public enum Attack {
        IDLE(1,0,0,0,0,0,false,false),
        BITE(1,80,32,32,32,0,true,false),
        TAIL(1,180,56,42,42,0,true,false),
        BODY_WAVE(1,240,60,36,36,0,true,false),
        COILS(1,560,120,9,36,0,true,false),
        SLAM(1,360,70,32,32,0,true,false),
        TAKEOFF(1,300,50,18,18,10,true,false),
        DIVE(1,320,80,36,36,20,false,true),
        WING_PASS(2,280,60,38,38,0,false,true),
        SKY_WHIP(2,260,60,30,30,0,false,true),
        LAND(1,400,60,34,34,0,false,true),
        COPPER_DUST(1,400,90,7,42,15,true,true),
        BLADE_RAIN(2,360,64,16,48,12,false,true),
        VORTEX(2,600,120,8,48,15,false,true),
        ULTIMATE(3,1300,280,0,55,0,false,true),
        TRANSITION(1,0,50,0,0,0,false,false),
        DEATH(1,0,80,0,0,0,false,false);
        public final int minPhase,cooldown,duration,damage,cap,heat;
        public final boolean ground,air;
        Attack(int phase,int cooldown,int duration,int damage,int cap,int heat,boolean ground,boolean air){
            this.minPhase=phase;this.cooldown=cooldown;this.duration=duration;
            this.damage=damage;this.cap=cap;this.heat=heat;this.ground=ground;this.air=air;
        }
        public boolean allowed(int phase,boolean airborne,boolean cooling){
            return phase>=minPhase&&(airborne?air:ground)&&(!cooling||this==BITE||this==TAIL);
        }
    }
    public static int maximum(int players){return BASE_HP+EXTRA_HP*(Math.clamp(players,1,MAX_PLAYERS)-1);}
    public static int phase(double hp,double max,int previous){
        int next=hp*10<=max*3?3:hp*10<=max*7?2:1;
        return Math.max(Math.clamp(previous,1,3),next);
    }
    public static int armor(int phase,boolean cooling){return cooling?8:phase==3?14:ARMOR;}
    public static double groundSpeed(int phase){return switch(phase){case 2->.29;case 3->.32;default->.26;};}
    public static double flightSpeed(int phase){return switch(phase){case 2->.75;case 3->.85;default->.55;};}
    public static int maxFlight(int phase){return switch(phase){case 2->500;case 3->400;default->300;};}
    public static int minGround(int phase){return switch(phase){case 2->240;case 3->300;default->360;};}
    public static double heat(double current,double delta){return Math.clamp(current+delta,0,MAX_HEAT);}
    public static float damageMultiplier(int phase,Attack a){return phase==3&&a!=Attack.ULTIMATE?1.2F:1F;}
    public static float remainingDamage(float requested,float already,float cap){return Math.max(0,Math.min(requested,cap-already));}
    public static double smooth(double t){t=Math.clamp(t,0,1);return t*t*(3-2*t);}
    private AspidRules(){}
}
