package org.slavicmyths.entity.boss.end.dragonmother;

import static org.slavicmyths.entity.boss.end.dragonmother.MotherDragonRules.Skill;

/** Situation-dependent priorities; no attacks selected solely because their cooldown elapsed. */
public final class MotherDragonAttackAI {
    public record Situation(int phase,double horizontal,double vertical,double facing,boolean visible,boolean flying,boolean targetFlying,int summons,Skill previous){}
    public static int weight(Skill s,Situation v){
        if(!s.allowed(v.phase())||s==v.previous())return 0;
        double d=v.horizontal(),y=Math.abs(v.vertical());
        boolean close=d<7&&y<4,near=d<15&&y<9;
        if(!v.visible()&&s!=Skill.PACK)return 0;
        return switch(s){
            case AXE->close?18:0;
            case HAMMER->close?18:0;
            case COMBO->close?22:0;
            case BONE_SPIKES->d<32?close?6:11:0;
            case BONE_HANDS,CAGE->d<30?8:0;
            case LIGHT->d<38?10:0;
            case DARK->d<35?8:0;
            case PACK->v.summons()<MotherDragonRules.SUMMON_LIMIT?3:0;
            case BITE,JAWS->near&&v.facing()>.15&&v.vertical()>-6?(y<6?17:7):0;
            case TAILS->near&&v.facing()<.45?16:0;
            case WINGS->near?14:0;
            case STOMP->d<8&&v.vertical()<=2&&v.vertical()>=-12?26:0;
            case BREATH->d<48&&y<28?(v.targetFlying()?18:14):0;
            case DIVE->v.flying()&&d<38&&y<25?(v.targetFlying()?25:16):0;
            case BONE_RAIN->d<35?11:0;
            case CROSS_VOID->d<38?12:0;
            case HEART->d<23&&y<12?10:0;
            default->0;
        };
    }
    public static int chainBonus(Skill previous,Skill next,int phase){
        if(previous==Skill.IDLE||previous==next)return 0;
        return switch(previous){
            case AXE->next==Skill.HAMMER||next==Skill.COMBO?22:0;
            case HAMMER->next==Skill.BONE_SPIKES||next==Skill.AXE?15:0;
            case BONE_HANDS,CAGE->next==Skill.HAMMER||next==Skill.JAWS||next==Skill.LIGHT?25:0;
            case DARK->next==Skill.LIGHT||next==Skill.CROSS_VOID?28:0;
            case TAILS->next==Skill.WINGS||next==Skill.STOMP?20:0;
            case DIVE->next==Skill.STOMP||next==Skill.BITE?20:0;
            case BREATH->next==Skill.BONE_RAIN||next==Skill.DIVE?15:0;
            default->0;
        };
    }
    private MotherDragonAttackAI(){}
}
