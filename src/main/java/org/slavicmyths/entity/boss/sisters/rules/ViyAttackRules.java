package org.slavicmyths.entity.boss.sisters.rules;

import static org.slavicmyths.entity.boss.sisters.ViyBoss.*;

/** Authored attack duration table. */
public final class ViyAttackRules {
    private ViyAttackRules(){}
    public static int duration(int move){return switch(move){
        case FIST->40;case STOMP->54;case RIFT->60;case IRON_HAND->90;
        case OPEN_EYES->42;case SUMMON->70;case FINGER->42;case EYE_WAVE->65;case VERDICT->120;
        default->0;};}
}
