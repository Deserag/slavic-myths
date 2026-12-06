package org.slavicmyths.entity.boss.underground.combat;

import java.util.*;
import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.underground.LargePodzemnik;
import org.slavicmyths.entity.boss.underground.EncounterMob.Action;
import org.slavicmyths.entity.boss.underground.rules.UndergroundAttackRules;
import org.slavicmyths.underground.OminousAura;
import static org.slavicmyths.entity.boss.underground.combat.UndergroundAttackHooks.*;

/** Owns heavy attack heading and charge hit deduplication; native phase, aim and clocks stay in the entity. */
public final class LargePodzemnikCombat {
 private Vec3 heading=Vec3.ZERO;
 private final Set<UUID> chargeHits=new HashSet<>();
 public void clearChargeHits(){chargeHits.clear();}
 public static boolean clearCharge(LargePodzemnik boss,Vec3 d,Predicate<BlockPos> safe){Vec3 dir=new Vec3(d.x,0,d.z).normalize();for(double x=1;x<=7;x+=.5){BlockPos p=BlockPos.containing(boss.position().add(dir.scale(x)));if(!safe.test(p))return false;for(int a=-1;a<=1;a++)for(int b=-1;b<=1;b++)if(!boss.level().getBlockState(p.offset(a,-1,b)).isCollisionShapeFullBlock(boss.level(),p.offset(a,-1,b)))return false;}return true;}
 public void execute(LargePodzemnik boss,Action action,IntSupplier elapsed,IntSupplier duration,Supplier<Vec3> aim,Consumer<Vec3> setAim,Predicate<LivingEntity> valid,Predicate<BlockPos> safe,Melee melee,Sound sound,BiConsumer<Vec3,Integer> dust,Ring ring,Victims victims,Finish finish){switch(action){
  case MELEE->{if(elapsed.getAsInt()==10)melee.apply(10,3);if(elapsed.getAsInt()==duration.getAsInt())finish.apply(Action.MELEE,4,6);}
  case HEAVY->{int impact=boss.raged()?32:38;if(elapsed.getAsInt()==impact-12){if(valid.test(boss.getTarget()))setAim.accept(boss.getTarget().position());heading=new Vec3(aim.get().x-boss.getX(),0,aim.get().z-boss.getZ()).normalize();}if(elapsed.getAsInt()==impact){sound.play("impact",.65F);dust.accept(boss.position().add(heading.scale(2)),40);for(var t:victims.find(boss.position(),3.1)){Vec3 d=t.position().subtract(boss.position()).normalize();if(UndergroundAttackRules.inCone(d.dot(heading),boss.distanceTo(t),OminousAura.knocked(t)))t.hurt(boss.damageSources().mobAttack(boss),UndergroundAttackRules.HEAVY_DAMAGE);}}if(elapsed.getAsInt()==duration.getAsInt())finish.apply(Action.HEAVY,boss.raged()?250:320,1);}
  case TREMOR->{if(elapsed.getAsInt()==1){ring.apply(2,12);ring.apply(4,12);ring.apply(6,12);}if(elapsed.getAsInt()==24){sound.play("impact",.8F);dust.accept(boss.position(),36);for(var t:victims.find(boss.position(),6))if(t.onGround()&&!t.isPassenger()&&Math.abs(t.getY()-boss.getY())<.6&&!(t instanceof Player p&&(p.isCreative()||p.isSpectator()))){t.hurt(boss.damageSources().mobAttack(boss),3);t.push(0,.18,0);if(t instanceof Player p)OminousAura.knock(p,boss);}}if(elapsed.getAsInt()==duration.getAsInt())finish.apply(Action.TREMOR,350,18);}
  case CHARGE->{if(elapsed.getAsInt()==18){heading=aim.get().subtract(boss.position());heading=new Vec3(heading.x,0,heading.z).normalize();if(!clearCharge(boss,heading,safe)){finish.apply(Action.CHARGE,280,30);return;}sound.play("charge",.8F);}if(elapsed.getAsInt()>=19&&elapsed.getAsInt()<=36){if(boss.horizontalCollision||!safe.test(BlockPos.containing(boss.position().add(heading.scale(.45))))){boss.setDeltaMovement(0,boss.getDeltaMovement().y,0);sound.play("impact",.7F);finish.apply(Action.CHARGE,280,30);return;}boss.setDeltaMovement(heading.x*.42,boss.getDeltaMovement().y,heading.z*.42);for(var t:victims.find(boss.position().add(heading.scale(.4)),1.7))if(chargeHits.add(t.getUUID())){t.hurt(boss.damageSources().mobAttack(boss),8);t.push(heading.x*.8,.2,heading.z*.8);}if(elapsed.getAsInt()%5==0)dust.accept(boss.position(),3);}if(elapsed.getAsInt()==duration.getAsInt()){boss.setDeltaMovement(0,boss.getDeltaMovement().y,0);finish.apply(Action.CHARGE,280,18);}}
  case RAGE->{if(elapsed.getAsInt()==10){dust.accept(boss.position(),30);sound.play("rage",.7F);}}
  default->{}
 }}
}
