package org.slavicmyths.entity.boss.bogatyr.core;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.bogatyr.BogatyrLedger;
import org.slavicmyths.bogatyr.BogatyrRules;
import org.slavicmyths.bogatyr.BogatyrRules.State;

/** Native ally action impacts and taunt delivery; public encounter state remains on Ilya. */
final class IlyaAttackExecution {
    private final IlyaEntity hero;
    IlyaAttackExecution(IlyaEntity hero){this.hero=hero;}
    void step(ServerLevel w,IdolishcheEntity b){int t=hero.elapsed();switch(hero.state()){
        case TAUNT_CAST->{if(t==15){taunt(w,b,false);hero.cooldown("taunt",400);}}
        case UNYIELDING->{if(t==16)taunt(w,b,true);}
        case SHIELD_RAISE->{if(t==8)hero.cue("shield_raise_01");}
        case PROTECTOR_DASH->{if(b!=null)hero.face(b);}
        case MACE_WINDUP->{if(t==13)hero.cue("mace_swing_01");if(t==19){var target=hero.getTarget();if(target!=null&&target.isAlive()&&hero.cone(target,3.3,120,hero.heading())&&hero.hasLineOfSight(target)){if(target instanceof org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz poloz)org.slavicmyths.poloz.PolozAim.strike(hero,poloz,12);else target.hurt(hero.damageSources().mobAttack(hero),target instanceof IdolishcheEntity&&target.getUUID().equals(hero.jointStrikeBoss)&&w.getGameTime()<=hero.jointStrikeUntil?15:target instanceof IdolishcheEntity?10:12);if(target instanceof IdolishcheEntity giant)giant.heroMace(hero);else target.knockback(.55,hero.getX()-target.getX(),hero.getZ()-target.getZ());hero.cue("mace_impact_01");hero.jointStrikeBoss=null;}}}
        case SHOCKWAVE_CAST->{if(t==29){for(var enemy:w.getEntitiesOfClass(LivingEntity.class,hero.getBoundingBox().inflate(4.5),e->e.isAlive()&&e!=hero&&!hero.isAlliedTo(e)&&(e instanceof Monster||e instanceof IdolishcheEntity||org.slavicmyths.kalin.KalinParty.allowed(hero,e))))if(hero.distanceToSqr(enemy)<20.25&&hero.hasLineOfSight(enemy)){enemy.hurt(hero.damageSources().mobAttack(hero),enemy instanceof IdolishcheEntity?5:8);if(enemy instanceof IdolishcheEntity giant&&giant.state()==State.CHARGE_WINDUP)giant.begin(State.STUNNED,10);else if(!(enemy instanceof IdolishcheEntity))enemy.knockback(.45,hero.getX()-enemy.getX(),hero.getZ()-enemy.getZ());}hero.dust(25);hero.cue("mace_impact_01");}}
        default->{}
    }}
    void finish(){switch(hero.state()){case SHIELD_RAISE,PROTECTOR_DASH->hero.begin(State.SHIELD_HOLD,64);case SHIELD_HOLD->hero.begin(State.SHIELD_RECOVER,10);case RETURNING->{org.slavicmyths.skim.HeroCalls.recovered(hero);hero.begin(State.GUARD,0);}default->hero.begin(State.GUARD,0);}}
    private void taunt(ServerLevel w,IdolishcheEntity b,boolean crisis){var k=org.slavicmyths.kalin.KalinParty.commander(hero);if(k!=null&&hero.distanceToSqr(k)<=144&&hero.hasLineOfSight(k)){k.getPersistentData().putUUID("BogatyrTauntHero",hero.getUUID());k.getPersistentData().putLong("BogatyrTauntUntil",w.getGameTime()+120);k.setTarget(hero);}hero.cue("taunt_nonverbal_01");if(b!=null&&hero.distanceToSqr(b)<=144&&hero.hasLineOfSight(b))b.taunt(hero,crisis);int count=0;for(var m:w.getEntitiesOfClass(Monster.class,hero.getBoundingBox().inflate(12),m->m.isAlive()&&!hero.isAlliedTo(m)&&hero.distanceToSqr(m)<=144&&hero.hasLineOfSight(m))){if(count++>=5)break;m.setTarget(hero);m.getPersistentData().putLong("BogatyrTauntUntil",w.getGameTime()+120);m.getPersistentData().putUUID("BogatyrTauntHero",hero.getUUID());}hero.dust(14);}
}
