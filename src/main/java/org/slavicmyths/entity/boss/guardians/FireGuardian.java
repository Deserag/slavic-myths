package org.slavicmyths.entity.boss.guardians;

import org.slavicmyths.guardians.GuardianContent;
import org.slavicmyths.entity.boss.guardians.rules.GuardianCombatRules;

import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraft.core.particles.ParticleTypes;
public final class FireGuardian extends GuardianEntity {
 private final FireGuardianCombat attacks=new FireGuardianCombat(this);
 public FireGuardian(EntityType<? extends FireGuardian> t,Level w){super(t,w,false);}
 public boolean lastEmbers(){return getHealth()<=getMaxHealth()*.25;}
 @Override protected boolean hit(LivingEntity target,float damage){return super.hit(target,damage,state()==GuardianCombatRules.MELEE?damageSources().mobAttack(this):GuardianContent.fireDamage(this));}
 public boolean dangerous(Vec3 at,int wave){var b=arena();return GuardianCombatRules.strip(at.x,b.minX,b.getXsize())!=GuardianCombatRules.safeStrip(pattern(),wave);}
 @Override protected void combat(){attacks.tick();}
}
