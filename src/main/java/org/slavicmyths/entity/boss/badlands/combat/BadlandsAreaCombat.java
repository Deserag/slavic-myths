package org.slavicmyths.entity.boss.badlands.combat;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.entity.boss.badlands.Aspid;
import org.slavicmyths.entity.boss.badlands.Basilisk;
import org.slavicmyths.entity.boss.badlands.ClayGolem;
import org.slavicmyths.entity.boss.badlands.GoldLizard;
import org.slavicmyths.entity.boss.badlands.GriffonBoss;
import org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress.Skill;
import org.slavicmyths.entity.boss.badlands.rules.AspidRules;
import org.slavicmyths.entity.boss.badlands.rules.ClayGolemRules;
import org.slavicmyths.entity.boss.badlands.rules.GoldLizardRules;
import org.slavicmyths.entity.boss.badlands.rules.GriffonBossRules;

/** Family combat execution; distinct validity, hit-cap, sector and control policies remain explicit. */
public final class BadlandsAreaCombat {
    private BadlandsAreaCombat() {}
    @FunctionalInterface public interface PlayerSight {boolean test(ServerLevel w,Vec3 at,ServerPlayer p);}
    @FunctionalInterface public interface SegmentSight {boolean test(ServerLevel w,Vec3 from,Vec3 to);}
    @FunctionalInterface public interface ActionHit {boolean apply(ServerPlayer p,int action,double knockback);}
    @FunctionalInterface public interface CappedHit {void apply(ServerPlayer p,Vec3 at,float damage,float cap,double knockback);}
    @FunctionalInterface public interface DamageHit {void apply(ServerPlayer p,float damage,double knockback);}
    @FunctionalInterface public interface SimpleHit {void apply(ServerPlayer p,float damage);}
    private static Vec3 flat(Vec3 v){return v.multiply(1,0,1);}

 public static void gold(ServerLevel w,GoldLizard boss,int a,Vec3 at,double r,double h,double dot,double kb,boolean ground,Predicate<ServerPlayer> valid,Supplier<Vec3> forward,Set<UUID> hit){
  for(ServerPlayer p:w.players()){
   Vec3 d=flat(p.position().subtract(at)),from=flat(p.position().subtract(boss.position()));
   if(!valid.test(p)||d.lengthSqr()>r*r||Math.abs(p.getY()-at.y)>h||forward.get().dot(from.normalize())<dot||ground&&!p.onGround()||!boss.hasLineOfSight(p)||!CombatTargeting.canAttack(boss,p,CombatTargeting.Context.AREA)||!hit.add(p.getUUID()))continue;
   if(p.hurt(boss.damageSources().mobAttack(boss),GoldLizardRules.damage(a,boss.phase()))&&kb>0)p.knockback(kb,at.x-p.getX(),at.z-p.getZ());
  }
 }

 public static void clay(ServerLevel w,ClayGolem boss,int a,Vec3 center,double radius,double height,double sector,double knock,boolean ground,Predicate<ServerPlayer> valid,Supplier<Vec3> dir,Set<UUID> hit){
  for(ServerPlayer p:w.players()){Vec3 delta=flat(p.position().subtract(center)),from=flat(p.position().subtract(boss.position()));
   if(!valid.test(p)||delta.lengthSqr()>radius*radius||Math.abs(p.getY()-center.y)>height||ground&&!p.onGround()||sector>-1&&dir.get().dot(from.normalize())<sector||!boss.hasLineOfSight(p)||!hit.add(p.getUUID()))continue;
   if(p.hurt(boss.damageSources().mobAttack(boss),ClayGolemRules.damage(a,boss.phase()))&&knock>0&&CombatTargeting.canControl(boss,p))p.knockback(knock,center.x-p.getX(),center.z-p.getZ());}
 }

    public static boolean griffonHit(GriffonBoss boss,ServerPlayer p,int a,double kb,Predicate<ServerPlayer> hostile,Set<UUID> hit){
        if(!hostile.test(p)||!boss.hasLineOfSight(p)||!CombatTargeting.canAttack(boss,p,CombatTargeting.Context.AREA)||!hit.add(p.getUUID()))return false;
        if(!p.hurt(boss.damageSources().mobAttack(boss),GriffonBossRules.damage(a,boss.phase())))return false;
        if(kb>0)p.knockback(kb,boss.getX()-p.getX(),boss.getZ()-p.getZ());
        return true;
    }
    public static void griffonArea(ServerLevel w,GriffonBoss boss,int a,Vec3 center,double radius,double height,double dot,double kb,Predicate<ServerPlayer> hostile,Supplier<Vec3> forward,ActionHit hitPlayer){
        for(var p:w.players())if(hostile.test(p)&&flat(p.position().subtract(center)).lengthSqr()<=radius*radius&&Math.abs(p.getY()-center.y)<=height&&forward.get().dot(flat(p.position().subtract(boss.position())).normalize())>=dot)hitPlayer.apply(p,a,kb);
    }

    public static void aspidHit(Aspid boss,ServerPlayer p,Vec3 from,float raw,float cap,double kb,Predicate<ServerPlayer> valid,Map<UUID,Float> dealt){
        if(!valid.test(p)||raw<=0)return;float factor=AspidRules.damageMultiplier(boss.phase(),boss.action());
        float actual=AspidRules.remainingDamage(raw*factor,dealt.getOrDefault(p.getUUID(),0F),cap*factor);
        if(actual<=0)return;
        if(p.hurt(boss.damageSources().mobAttack(boss),actual)){
            dealt.merge(p.getUUID(),actual,Float::sum);
            if(kb>0&&CombatTargeting.canControl(boss,p))p.knockback(kb,from.x-p.getX(),from.z-p.getZ());
        }
    }
    public static void aspidArea(ServerLevel w,Vec3 at,double radius,double height,float damage,float cap,double kb,Function<ServerLevel,List<ServerPlayer>> players,PlayerSight line,CappedHit hit){
        for(var p:players.apply(w))if(flat(p.position().subtract(at)).lengthSqr()<=radius*radius&&Math.abs(p.getY()-at.y)<=height&&line.test(w,at.add(0,.7,0),p))hit.apply(p,at,damage,cap,kb);
    }
    public static void aspidCone(ServerLevel w,Vec3 from,Vec3 direction,double range,double dot,float damage,float cap,Function<ServerLevel,List<ServerPlayer>> players,PlayerSight line,CappedHit hit,Map<UUID,Float> dealt){
        for(var p:players.apply(w)){Vec3 d=p.getEyePosition().subtract(from);if(d.lengthSqr()<=range*range&&direction.dot(d.normalize())>=dot&&line.test(w,from,p)){
            float before=dealt.getOrDefault(p.getUUID(),0F);hit.apply(p,from,damage,cap,.1);if(dealt.getOrDefault(p.getUUID(),0F)>before)p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,40,0));
        }}
    }

 public static boolean basiliskCone(ServerLevel w,ServerPlayer p,Vec3 origin,Vec3 direction,double radius,double dot,PlayerSight los){Vec3 d=p.getEyePosition().subtract(origin);return d.lengthSqr()<=radius*radius&&flat(direction).normalize().dot(flat(d).normalize())>=dot&&los.test(w,origin,p);}
 public static void basiliskHit(Basilisk boss,ServerPlayer p,float damage,double knockback,Predicate<ServerPlayer> valid){if(!valid.test(p)||damage<=0)return;if(p.hurt(boss.damageSources().mobAttack(boss),damage)&&knockback>0)p.knockback(knockback,boss.getX()-p.getX(),boss.getZ()-p.getZ());}
 public static void basiliskArea(ServerLevel w,Basilisk boss,Vec3 pos,double r,double h,double dot,float damage,double kb,Function<ServerLevel,List<ServerPlayer>> players,Supplier<Vec3> forward,PlayerSight los,DamageHit hurtPlayer){for(var p:players.apply(w))if(flat(p.position().subtract(pos)).lengthSqr()<=r*r&&Math.abs(p.getY()-pos.y)<=h&&flat(p.position().subtract(boss.position())).normalize().dot(forward.get())>=dot&&los.test(w,pos.add(0,1,0),p))hurtPlayer.apply(p,damage,kb);}

    public static void copperArea(ServerLevel w,Vec3 at,double r,float damage,Skill kind,Function<ServerLevel,List<ServerPlayer>> targets,SegmentSight clear,SimpleHit hit){
        for(ServerPlayer p:targets.apply(w)){
            if(flat(p.position().subtract(at)).lengthSqr()>r*r||Math.abs(p.getY()-at.y)>3||!clear.test(w,at.add(0,.5,0),p.getEyePosition()))continue;
            hit.apply(p,damage);
            if(kind==Skill.FIRE)p.setRemainingFireTicks(Math.max(p.getRemainingFireTicks(),80));
            if(kind==Skill.WATER){p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,80,0));p.knockback(.7,at.x-p.getX(),at.z-p.getZ());}
        }
    }

}
