package org.slavicmyths.entity.boss.marine.rules;

import java.util.function.BooleanSupplier;

/** Original ZhelvaEntity native action IDs and ordered attack policy. */
public final class ZhelvaRules {
    private ZhelvaRules() {}
    public static final int IDLE = 0, SWIM = 1, BITE = 2, SWEEP_LEFT = 3, SWEEP_RIGHT = 4,
        PRESSURE_RING = 5, GUARD = 6, WHIRLPOOL = 7, SILT = 8, CHARGE = 9,
        SHELL_SLAM = 10, PRESSURE_LANCE = 11;
    public static final float HEALTH = 540F;
    public static final float BASE_DAMAGE = 14F;
    public static int phaseAt(float ratio){return ratio<=.32F?3:ratio<=.66F?2:1;}
    public static int recovery(int phase){return phase==3?10:phase==2?15:21;}
    public static int select(int phase,int selection,double horizontal,double heightDifference){
        if(heightDifference>5.5||horizontal>15*15)return PRESSURE_LANCE;
        if(horizontal<6.6*6.6){
            if(phase==3&&selection%5==0)return SHELL_SLAM;
            if(phase>=2&&selection%5==0)return GUARD;
            if(selection%3==0)return BITE;
            if(selection%3==1)return SWEEP_LEFT;
            return SWEEP_RIGHT;
        }
        if(horizontal<13*13){
            if(phase>=2&&selection%3==0)return WHIRLPOOL;
            if(phase==3&&selection%3==1)return CHARGE;
            if(phase>=2&&selection%3==2)return SILT;
            return PRESSURE_RING;
        }
        return IDLE;
    }
    public static int duration(int action){return switch(action){case PRESSURE_LANCE->44;case SHELL_SLAM->56;case GUARD->42;case BITE->34;case SWEEP_LEFT,SWEEP_RIGHT->38;case WHIRLPOOL->52;case CHARGE->54;case SILT->53;case PRESSURE_RING->48;default->0;};}

    public static boolean exposedHead(int a, int ticks) {
        return (a == BITE && ticks >= 9 && ticks <= 27)
            || (a == PRESSURE_RING && ticks >= 19 && ticks <= 34)
            || (a == CHARGE && ticks >= 30 && ticks <= 48)
            || (a == SHELL_SLAM && ticks >= 30 && ticks <= 48);
    }

    public static boolean insideWaveBand(double horizontal, double vertical) {
        return horizontal >= 7.0 && horizontal <= 9.4 && Math.abs(vertical) <= 3.1;
    }

    public static float effectiveDamage(float amount, boolean struckHead, boolean frontal, boolean hasOrigin,
            BooleanSupplier exposedHead, java.util.function.IntSupplier action) {
        // During telegraphed attacks the neck is vulnerable, not the shell.
        if (exposedHead.getAsBoolean() && frontal) return amount * (struckHead ? 1.65F : 1.38F);
        // Hiding inside the shell is strong, finite defense: no absolute immunity.
        if (action.getAsInt() == GUARD) return amount * .57F;
        // Rear armor is harder, but its protection is far below a serpent's total HP.
        if (!frontal && hasOrigin) return amount * .84F;
        return amount;
    }
}
