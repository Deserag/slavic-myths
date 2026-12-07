package org.slavicmyths.entity.boss.badlands.ai;

import java.util.Comparator;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.slavicmyths.content.weapons.badlands.BadlandsCombat;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress;

/** Native subordinate targeting and melee execution. Lifetime and persisted counters remain entity-owned. */
public final class BadlandsMinionAI {
    private BadlandsMinionAI() {}

    public static void followBossTarget(Mob minion,LivingEntity target,IntSupplier tickCooldown,IntConsumer setCooldown,float damage){
        if(target==null||!CombatTargeting.canAttack(minion,target,CombatTargeting.Context.DIRECT)){minion.getNavigation().stop();return;}
        minion.getNavigation().moveTo(target,1);
        if(tickCooldown.getAsInt()==0&&minion.distanceToSqr(target)<4&&minion.hasLineOfSight(target)){
            target.hurt(minion.damageSources().mobAttack(minion),damage);
            setCooldown.accept(25);
        }
    }

    public static void followPlayer(Mob minion,ServerPlayer player,double speed,IntSupplier tickCooldown,Consumer<LivingEntity> strike){
        var target=BadlandsCombat.summonTarget(player,minion);minion.setTarget(target);
        if(minion.tickCount%10==0)minion.getNavigation().moveTo(target==null?player:target,speed);
        int attack=tickCooldown.getAsInt();
        if(target!=null&&attack==0&&minion.distanceToSqr(target)<4&&minion.hasLineOfSight(target))strike.accept(target);
    }

    public static void followCopperTrial(Mob minion,ServerLevel w,CopperMistress boss,IntSupplier tickCooldown,Consumer<ServerPlayer> strike){
        var target=boss.targets(w).stream().min(Comparator.comparingDouble(minion::distanceToSqr)).orElse(null);
        if(target==null){minion.getNavigation().stop();return;}
        if(minion.tickCount%10==0)minion.getNavigation().moveTo(target,1.15);
        minion.getLookControl().setLookAt(target);
        if(tickCooldown.getAsInt()==0&&minion.distanceToSqr(target)<3.2&&minion.hasLineOfSight(target))strike.accept(target);
    }
}
