package org.slavicmyths.entity.boss.underground;

import org.slavicmyths.underground.UndergroundMobs;
import org.slavicmyths.entity.boss.underground.combat.KladovikCombat;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
public final class Kladovik extends RoomBoss {
 private final KladovikCombat combat=new KladovikCombat();private int lost;
 public Kladovik(EntityType<? extends Monster> t,Level l){super(t,l);}
 protected boolean neutral(){return true;}
 public void aiStep(){if(!level().isClientSide&&home!=null&&action()==Action.IDLE&&getTarget()==null&&tickCount%20==0){var t=level().getNearestPlayer(getX(),getY(),getZ(),7,p->p instanceof Player player&&!player.isCreative()&&!p.isSpectator()&&p.isAlive()&&Math.abs(p.getY()-home.getY())<1.5&&hasLineOfSight(p));if(t!=null){setTarget(t);begin(Action.ALERT,20);}}
  super.aiStep();if(!level().isClientSide){if(getTarget()==null||!hasLineOfSight(getTarget()))lost++;else lost=0;if(lost>=300){setTarget(null);if(home!=null)getNavigation().moveTo(home.getX()+.5,home.getY(),home.getZ()+.5,.8);}if(getHealth()<=100&&!raged()){rage();getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(.3);sound("rage",1);}}
 }
 protected void choose(){double d=distanceTo(getTarget());Action selected=org.slavicmyths.entity.boss.underground.ai.UndergroundAttackSelection.kladovik(d,this::ready);combat.prepare(this,selected,this::safe,this::begin,()->random.nextFloat());}
 protected void step(){combat.execute(this,action(),()->elapsed,()->duration,this::validTarget,this::melee,this::sound,this::dust,this::ring,this::victims,this::finish,v->noPhysics=v);}
 public boolean isPickable(){return action()!=Action.BURROW||age(0)<20||age(0)>=75;}
 public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource d){return action()==Action.BURROW&&age(0)>=20&&age(0)<75&&!d.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)||super.isInvulnerableTo(d);}
 protected void cancel(){super.cancel();combat.restorePosition(this,this::safe);}
 public void die(net.minecraft.world.damagesource.DamageSource d){if(!level().isClientSide){for(var s:level().getEntitiesOfClass(ThrownStone.class,getBoundingBox().inflate(40),s->s.getOwner()==this))s.discard();for(var s:level().getEntitiesOfClass(StoneSpike.class,getBoundingBox().inflate(40),s->getUUID().equals(s.owner)))s.discard();}super.die(d);}
}
