package org.slavicmyths.entity.boss.sisters.effect;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import org.slavicmyths.entity.boss.sisters.SistersZone;
import org.slavicmyths.entity.boss.sisters.SisterBoss;

/** Authored periodic zone damage and slow, with original candidate/sight checks. */
public final class TremblingZoneDamage {
    private TremblingZoneDamage(){}
    public static void apply(SistersZone zone,SisterBoss boss){
        for(Player player:zone.level().getEntitiesOfClass(Player.class,zone.getBoundingBox().inflate(3.0,1.8,3.0),p -> p.isAlive() && !p.isCreative() && !p.isSpectator())) {
            if(player.distanceToSqr(zone.getX(),player.getY(),zone.getZ())>3*3 || Math.abs(player.getY()-zone.getY())>1.8 || !boss.getSensing().hasLineOfSight(player))continue;
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,34,0));
            player.hurt(zone.damageSources().mobAttack(boss),2);
        }
    }
}
