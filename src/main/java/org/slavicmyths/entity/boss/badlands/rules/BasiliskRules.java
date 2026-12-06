package org.slavicmyths.entity.boss.badlands.rules;

/** Server-independent contract for the approved basilisk encounter. Time units are game ticks. */
public final class BasiliskRules {
    private BasiliskRules() {}
    public static final int HP=1400, LEVEL=9, ARMOR=16, TOUGHNESS=4, BASE_DAMAGE=20;
    public static final double SPEED_I=.29, SPEED_II=.35, KNOCKBACK_RESISTANCE=1, FOLLOW_RANGE=48;
    public static final int STATUE_TICKS=80, IMMUNITY_TICKS=160, DECAY_DELAY=60, ALLY_RESCUE_TICKS=40;
    public static final int MAX_GUARDS=4, GUARD_HP=60, DEATH_TICKS=80;
    public enum Attack {
        BEAK(1,20,60,36,14), CLAWS(1,12,100,48,14,30),
        TAIL(1,24,140,44,22), SPIT(1,14,160,46,16),
        GAZE(1,0,280,88,30), JUMP(1,28,200,50,36),
        WINGS(1,16,240,56,28), BREATH(2,6,360,92,24),
        SCREAM(2,12,400,54,24), SPIKES(2,26,320,66,26),
        STATUES(2,0,900,72,30), ULTIMATE(2,0,1000,240,40);
        public final int minPhase, damage, cooldown, duration;
        private final int[] contacts;
        Attack(int phase,int damage,int cooldown,int duration,int... contacts) {
            this.minPhase=phase;this.damage=damage;this.cooldown=cooldown;this.duration=duration;
            this.contacts=contacts.clone();
        }
        public boolean allowed(int phase){return phase>=minPhase;}
        public boolean contact(int age){for(int t:contacts)if(t==age)return true;return false;}
    }
    public static int healthForPlayers(int count){return HP+240*(Math.max(1,Math.min(6,count))-1);}
    public static int phase(double hp,double maximum){return hp<=maximum*.5?2:1;}
    public static double gazePerTick(int phase){return phase==2?.75:.4;}
    public static final double ULTIMATE_PER_TICK=1.0, SPIT_STONE=8, SCREAM_STONE=15;
    public static double speedFactor(double stone){return stone>=100?0:stone>=75?.4:stone>=50?.7:stone>=25?.9:1;}
    public static double attackFactor(double stone){return stone>=100?0:stone>=75?.5:stone>=50?.8:1;}
    public static boolean canJump(double stone){return stone<75;}
    public static boolean gazeActive(Attack a,int age){
        return a==Attack.GAZE&&age>=30&&age<73||a==Attack.ULTIMATE&&age>=40&&age<160;
    }
    public static boolean breathActive(int age){return age>=24&&age<84;}
    public static double clamp(double value){return Math.max(0,Math.min(100,value));}

    /** One independent player meter; immutable and serializable via its four fields.
     * Times are absolute server ticks. Advance once per tick, then apply exposures. */
    public record Stone(double amount,long lastExposure,long frozenUntil,long immuneUntil) {
        public Stone {amount=clamp(amount);}
        public static Stone empty(){return new Stone(0,Long.MIN_VALUE,0,0);}
        public boolean frozen(long now){return amount>=100&&now<frozenUntil;}
        public boolean immune(long now){return now<immuneUntil;}
        public Stone advance(long now){
            if(amount>=100&&now>=frozenUntil)return release(now);
            if(frozen(now)||immune(now)||amount==0)return this;
            if(lastExposure!=Long.MIN_VALUE&&now-lastExposure>=DECAY_DELAY)
                return new Stone(amount-.25,lastExposure,0,immuneUntil);
            return this;
        }
        public Stone expose(double gain,long now){
            if(gain<=0||frozen(now)||immune(now)||amount>=100)return this;
            double next=clamp(amount+gain);
            return new Stone(next,now,next>=100?now+STATUE_TICKS:0,immuneUntil);
        }
        public Stone release(long now){
            if(amount<100)return this;
            return new Stone(30,now,0,now+IMMUNITY_TICKS);
        }
        public Stone antidote(long now){
            if(amount>=100)return new Stone(50,now,0,now+IMMUNITY_TICKS);
            return new Stone(amount-50,now,0,immuneUntil);
        }
    }
}
