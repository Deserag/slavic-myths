package org.slavicmyths.entity.boss.underground.combat;

import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.underground.EncounterMob.Action;

/** Typed native callbacks shared by underground attack executors. */
public final class UndergroundAttackHooks {
 private UndergroundAttackHooks(){}
 @FunctionalInterface public interface Melee {void apply(float damage,double reach);}
 @FunctionalInterface public interface Sound {void play(String kind,float pitch);}
 @FunctionalInterface public interface Ring {void apply(double radius,int count);}
 @FunctionalInterface public interface Victims {List<LivingEntity> find(Vec3 center,double radius);}
 @FunctionalInterface public interface Finish {void apply(Action action,int cooldown,int recovery);}
}
