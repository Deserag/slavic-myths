package org.slavicmyths.entity.boss.bogatyr.finist;

import java.util.Comparator;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;

/** Server-side falcon watch, dive and intercept lifecycle. Native tracked fields remain on Finist. */
final class FinistFalconController {
    private final FinistEntity hero;
    FinistFalconController(FinistEntity hero){this.hero=hero;}
 void tick(ServerPlayer p){if(hero.cursed())return;if(hero.bird()==1){if(hero.tickCount%20==0){var list=hero.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(20,8,20),hero::allowed).stream().filter(hero::hasLineOfSight).sorted(Comparator.comparingDouble(hero::distanceToSqr)).limit(3).toList();hero.updateWatch(list);}if(hero.level().getGameTime()-hero.birdStarted()>=100){hero.bird(0,null);hero.updateWatch(List.of());hero.cooldown("watch",120);}}
 else if(hero.bird()==2){if(hero.birdAge(0)==16&&hero.level().getEntity(hero.birdTarget()) instanceof LivingEntity t&&hero.allowed(t)&&hero.hasLineOfSight(t)&&hero.distanceTo(t)<=20){t.hurt(hero.damageSources().mobAttack(hero),t instanceof KartausEntity||t instanceof org.slavicmyths.entity.boss.bogatyr.kalin.KalinEntity?2:3);if(t instanceof Monster m)m.getPersistentData().putLong("FinistDistractedUntil",hero.level().getGameTime()+35);hero.cue("entity.falcon.dive_impact");}if(hero.birdAge(0)>=26)hero.bird(0,null);}else if(hero.bird()==3&&hero.birdAge(0)>=25)hero.bird(0,null);
 }
}
