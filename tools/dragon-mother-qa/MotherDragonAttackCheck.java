package org.slavicmyths.entity.boss.end.dragonmother;
import static org.slavicmyths.entity.boss.end.dragonmother.MotherDragonRules.Skill;
public final class MotherDragonAttackCheck {
    private static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    private static MotherDragonAttackAI.Situation s(int p,double d,double y,double facing,boolean visible,boolean flight,boolean targetFlight,Skill prev){
        return new MotherDragonAttackAI.Situation(p,d,y,facing,visible,flight,targetFlight,0,prev);
    }
    public static void main(String[] args){
        check(MotherDragonAttackAI.weight(Skill.COMBO,s(1,4,0,1,true,false,false,Skill.IDLE))>
            MotherDragonAttackAI.weight(Skill.PACK,s(1,4,0,1,true,false,false,Skill.IDLE)),"weapon priority");
        check(MotherDragonAttackAI.weight(Skill.AXE,s(1,20,0,1,true,false,false,Skill.IDLE))==0,"no distant melee");
        check(MotherDragonAttackAI.weight(Skill.TAILS,s(3,8,0,-1,true,true,false,Skill.IDLE))>
            MotherDragonAttackAI.weight(Skill.BITE,s(3,8,0,-1,true,true,false,Skill.IDLE)),"rear attack");
        check(MotherDragonAttackAI.weight(Skill.BREATH,s(3,25,12,1,true,true,true,Skill.IDLE))>0,"anti-air");
        check(MotherDragonAttackAI.weight(Skill.LIGHT,s(1,12,0,1,false,false,false,Skill.IDLE))==0,"wall");
        check(MotherDragonAttackAI.weight(Skill.LIGHT,s(1,12,0,1,true,false,false,Skill.LIGHT))==0,"avoid immediate repeat");
        check(MotherDragonRules.recovery(1)==13&&MotherDragonRules.recovery(2)==11&&
            MotherDragonRules.recovery(3)==9&&MotherDragonRules.recovery(4)==7,"approved recovery window");
        for(var skill:Skill.values())if(skill.allowed(1)||skill.allowed(4)){
            for(int phase=1;phase<=4;phase++)if(skill.allowed(phase)){
                long old=Math.max(skill.duration+8,(long)(skill.cooldown*(phase>=3?.78:.90)));
                long adjusted=MotherDragonRules.cooldown(skill,phase);
                check(adjusted>=old&&adjusted<=old+45,"moderate cooldown adjustment "+skill+" phase "+phase);
                check(adjusted>=skill.duration+8,"cooldown cannot truncate attack");
            }
        }
        check(MotherDragonAttackAI.weight(Skill.STOMP,s(3,1,-7,0,true,true,false,Skill.IDLE))>MotherDragonAttackAI.weight(Skill.BITE,s(3,1,-7,0,true,true,false,Skill.IDLE)),"below body response");
        check(MotherDragonAttackAI.weight(Skill.STOMP,s(3,1,10,0,true,true,true,Skill.IDLE))==0,"no ground stomp against high flyer");
        check(MotherDragonAttackAI.chainBonus(Skill.DARK,Skill.LIGHT,3)>MotherDragonAttackAI.chainBonus(Skill.DARK,Skill.PACK,3),"void combo priority");
        check(MotherDragonAttackAI.chainBonus(Skill.AXE,Skill.HAMMER,1)>0,"weapon combo priority");
        for(int phase=1;phase<=4;phase++){
            float cap=12+phase*2;
            check(MotherDragonRules.magicDamage(1000,phase)==cap,"magic burst cap");
            check(Math.abs(MotherDragonRules.magicDamage(10,phase)-5.2F)<.001F,"low magic damage scaled");
        }
        check(!MotherDragonRules.magic(Skill.STOMP)&&MotherDragonRules.magic(Skill.LIGHT),"physical stomp and magical beam");
        check(MotherDragonRules.boneWave(1,22)&&!MotherDragonRules.boneWave(1,32)&&MotherDragonRules.boneWave(1,42),"bone wave spacing");
        check(!MotherDragonRules.boneWave(1,62)&&MotherDragonRules.boneWave(3,62),"advanced third wave");
        System.out.println("MOTHER_DRAGON_ATTACK_AI_PASS contextual melee, rear, ranged, flight, LOS, repeat and recovery");
    }
}
