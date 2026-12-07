package org.slavicmyths.entity.boss.mor.ninemor;

import java.util.Arrays;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import static org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.*;

/** Per-encounter independent head schedules, victim/mark ownership and cooldowns. */
final class NineMorHeads {
    private final NineMorSerpent boss;
    private final UUID[] headVictims=new UUID[HEAD_COUNT];
    private final Vec3[] headMarks=new Vec3[HEAD_COUNT];
    private final int[] cooldown=new int[HEAD_COUNT];
    private int nextHead;
    NineMorHeads(NineMorSerpent boss){this.boss=boss;}
    void initialize(){Arrays.fill(cooldown,20);}
    UUID victim(int head){return headVictims[head];}
    Vec3 mark(int head){return headMarks[head];}
    int cooldown(int head){return cooldown[head];}
    void cooldown(int head,int value){cooldown[head]=value;}
    int nextHead(){return nextHead;}
    void nextHead(int value){nextHead=value;}
    void clearHead(int head,int rest){boss.clearHeadSync(head);headVictims[head]=null;headMarks[head]=null;cooldown[head]=rest;}
    private LivingEntity chooseHeadVictim(int head,LivingEntity primary){
        var options=boss.level().getEntitiesOfClass(Player.class,boss.getBoundingBox().inflate(64),p->boss.validVictim(p)&&boss.hasLineOfSight(p));
        java.util.List<LivingEntity> candidates=new java.util.ArrayList<>(options);
        if(boss.validVictim(primary)&&boss.hasLineOfSight(primary)&&!candidates.contains(primary))candidates.add(primary);
        LivingEntity best=null;double score=Double.MAX_VALUE;
        for(var p:candidates){
            int assigned=0;for(int i=0;i<9;i++)if(boss.headMode(i)!=0&&p.getUUID().equals(headVictims[i]))assigned++;
            double s=org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.assignmentScore(assigned,boss.headMouth(head).distanceToSqr(p.getEyePosition()));
            if(s<score){score=s;best=p;}
        }
        return best;
    }
    void tick(LivingEntity primary) {
        int active=0;
        for(int i=0;i<9;i++){
            if(cooldown[i]>0)cooldown[i]--;
            int mode=boss.headMode(i),age=boss.headAge(i);if(mode==0)continue;
            LivingEntity victim=boss.headTarget(i);
            if(!boss.validVictim(victim)||!boss.hasLineOfSight(victim)){clearHead(i,org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.HEAD_INVALID_REST);continue;}
            active++;age++;boss.setHeadPacked(i,org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.pack(age,mode));boss.aimHead(i,victim);
            if(org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.telegraph(age)){
                Vec3 from=boss.headMouth(i),direction=victim.getEyePosition().subtract(from).normalize();
                for(int k=0;k<4;k++)boss.coloredParticle((ServerLevel)boss.level(),i,from.add(direction.scale(k*.65)),2);
                boss.circle((ServerLevel)boss.level(),i,victim.position(),1.1,12);
            }
            if(age==org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.HEAD_WARNING&&mode==AREA){headMarks[i]=victim.position();boss.circle((ServerLevel)boss.level(),i,headMarks[i],5.5,36);}
            if(age==org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.HEAD_WARNING)boss.sound(mode==GRAB?"head_predator_grab":mode==AREA?"ground_spikes_warn":mode==BEAM?"head_fire_breath":"head_mor_shot",.9F);
            if(age==org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.HEAD_RELEASE)boss.executeHead(i,mode,victim);
            if(age>=org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.HEAD_RECOVERY){clearHead(i,org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.headRest(mode,bound->boss.getRandom().nextInt(bound)));active--;}
        }
        int start=nextHead;
        for(int attempt=0;attempt<org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.HEAD_COUNT&&active<org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.MAX_ACTIVE_HEADS;attempt++){
            int index=(start+attempt)%9;
            if(cooldown[index]>0||boss.headMode(index)!=0)continue;
            LivingEntity victim=chooseHeadVictim(index,primary);if(victim==null)continue;
            int mode=org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.chooseMode(index,bound->boss.getRandom().nextInt(bound));
            if(mode==GRAB&&boss.distanceToSqr(victim)>org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.GRAB_RANGE_SQUARED)continue;
            headVictims[index]=victim.getUUID();headMarks[index]=null;boss.setHeadTargetId(index,victim.getId());
            boss.setHeadPacked(index,org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.pack(1,mode));boss.aimHead(index,victim);active++;nextHead=(index+1)%9;
        }
    }
}
