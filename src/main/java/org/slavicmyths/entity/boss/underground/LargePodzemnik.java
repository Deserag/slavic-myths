package org.slavicmyths.entity.boss.underground;

import org.slavicmyths.underground.EncounterRules;
import org.slavicmyths.underground.OminousAura;
import org.slavicmyths.entity.boss.underground.combat.LargePodzemnikCombat;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
public final class LargePodzemnik extends RoomBoss {
 private final LargePodzemnikCombat combat=new LargePodzemnikCombat();
 public LargePodzemnik(EntityType<? extends Monster> t,Level l){super(t,l);}
 protected int leash(){return 32;}
 public void aiStep(){super.aiStep();if(!level().isClientSide&&isAlive()&&getHealth()<=90&&!raged()&&action()==Action.IDLE){rage();getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(.242);begin(Action.RAGE,30);sound("rage",.8F);}}
 public boolean auraActive(){return isAlive()&&validTarget(getTarget());}
 protected void choose(){double d=distanceTo(getTarget());Action selected=org.slavicmyths.entity.boss.underground.ai.UndergroundAttackSelection.large(d,this::ready,()->clearCharge(getTarget().position().subtract(position()).normalize()),()->OminousAura.knocked(getTarget()));if(selected==Action.CHARGE){combat.clearChargeHits();begin(Action.CHARGE,42);sound("warning",.8F);}else if(selected==Action.TREMOR){begin(Action.TREMOR,34);sound("warning",.7F);}else if(selected==Action.HEAVY){begin(Action.HEAVY,raged()?62:70);sound("warning",.6F);}else if(selected==Action.MELEE)begin(Action.MELEE,35);}
 private boolean clearCharge(Vec3 d){return LargePodzemnikCombat.clearCharge(this,d,this::safe);}
 protected void step(){combat.execute(this,action(),()->elapsed,()->duration,()->aim,v->aim=v,this::validTarget,this::safe,this::melee,this::sound,this::dust,this::ring,this::victims,this::finish);}
}
