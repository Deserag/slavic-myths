package org.slavicmyths.entity.boss.bogatyr.finist;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import org.slavicmyths.finist.FalconAction;
import org.slavicmyths.finist.FinistContent;
import org.slavicmyths.skim.HeroCalls;

/** Native active action impacts, preserving committed target and native mark/sync ownership. */
final class FinistAttackExecution {
    private final FinistEntity hero;
    FinistAttackExecution(FinistEntity hero){this.hero=hero;}
    void tick(ServerLevel w,ServerPlayer p,LivingEntity committed){
if(hero.action()==FalconAction.DASH||hero.action()==FalconAction.MORPH)hero.leapTick();if(hero.action()==FalconAction.SWORD&&hero.frame(8)&&hero.allowed(committed)&&hero.cone(committed,2.7,95)&&hero.hasLineOfSight(committed)){if(committed.hurt(hero.damageSources().mobAttack(hero),5))hero.playSound(FinistContent.sound("entity.finist.sword_contact"),.8F,1);}if(hero.action()==FalconAction.MARK&&hero.frame(12)&&hero.allowed(committed)&&hero.distanceTo(committed)<=20&&hero.hasLineOfSight(committed)&&!hero.cursed()){hero.mark(committed,w.getGameTime()+120);}if(hero.action()==FalconAction.INSPIRE&&hero.frame(15)&&hero.distanceTo(p)<=12){p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,100,0));for(String id:List.of("ilya_muromets","dobrynya_nikitich","alyosha_popovich")){var ally=HeroCalls.loaded(p,id);if(ally instanceof LivingEntity a&&a.level()==w&&hero.distanceTo(a)<=12)a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,100,0));}}
 if(hero.age()>=hero.duration())hero.begin(FalconAction.IDLE);
    }
}
