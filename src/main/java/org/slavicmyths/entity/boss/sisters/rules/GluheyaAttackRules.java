package org.slavicmyths.entity.boss.sisters.rules;

import static org.slavicmyths.entity.boss.sisters.GluheyaBoss.*;

/** Attack durations and authored phase-one decision policy. */
public final class GluheyaAttackRules {
    private GluheyaAttackRules(){}
    public static int length(int action){return switch(action){
        case FAST_WAVE->35;case LONG_BELL->72;case SILENCE_RING->38;
        case SILENCE_FIELD->36;case BELL_STORM->220;case SHIFT->65;
        case COMBO->46;case DAGGER_THROW->34;case BACKSTAB->50;
        case HUNT->245;case PULL->55;default->0;
    };}
    public static int phaseOneAttack(int choice,double distanceSquared){
        return switch(choice){
            case 1->LONG_BELL;
            case 2->distanceSquared<=100D?SILENCE_RING:FAST_WAVE;
            case 3->BELL_STORM;
            default->FAST_WAVE;
        };
    }
}
