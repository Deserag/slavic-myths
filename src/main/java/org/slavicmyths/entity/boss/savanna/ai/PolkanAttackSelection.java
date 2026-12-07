package org.slavicmyths.entity.boss.savanna.ai;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntPredicate;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.savanna.Polkan;
import static org.slavicmyths.entity.boss.savanna.Polkan.*;

/** Ordered native skill priority. Readiness, herd and random queries stay lazy. */
public final class PolkanAttackSelection {
 private PolkanAttackSelection(){}
 public record Selection(int action,int cooldown){}
 private static Vec3 flat(Vec3 v){return v.multiply(1,0,1).normalize();}
 public static Selection choose(Polkan owner,LivingEntity target,List<LivingEntity> xs,int phase,double d,
      IntPredicate available,Supplier<Vec3> forward,BooleanSupplier random,java.util.function.IntSupplier losses){

            if(phase>=2&&d>8&&d<38&&owner.hasLineOfSight(target)&&available.test(THROW)){return new Selection(THROW,800);}
            if(phase>=2&&xs.stream().filter(x->owner.distanceToSqr(x)<25).count()>=2&&available.test(STOMP)){return new Selection(STOMP,300);}
            if(d<=5&&forward.get().dot(flat(target.position().subtract(owner.position())))<-.4&&available.test(KICK)){return new Selection(KICK,120);}
            if(d<=5&&owner.hasLineOfSight(target)){int a=available.test(SWEEP)&&random.getAsBoolean()?SWEEP:THRUST;if(available.test(a)){return new Selection(a,a==SWEEP?200:45);}}
            if(phase>=2&&d>=7&&d<=22&&owner.onGround()&&owner.hasLineOfSight(target)&&available.test(CHARGE)){return new Selection(CHARGE,240);}
            if(phase>=2&&available.test(COMMAND)&&d<24&&losses.getAsInt()<HERD_SIZE){return new Selection(COMMAND,500);}
            if(phase>=2&&d<12&&available.test(GUARD)&&losses.getAsInt()<6){return new Selection(GUARD,400);}
            if(d>5&&d<=48&&owner.hasLineOfSight(target)){
                if(available.test(RUNE_BOW)&&phase>=2){return new Selection(RUNE_BOW,320);}
                if(available.test(VOLLEY)&&phase>=2){return new Selection(VOLLEY,160);}
                if(available.test(BOW)){return new Selection(BOW,55);}
            }
        
  return null;
 }
}
