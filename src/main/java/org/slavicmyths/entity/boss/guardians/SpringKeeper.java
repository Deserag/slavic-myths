package org.slavicmyths.entity.boss.guardians;

import org.slavicmyths.guardians.GuardianContent;
import org.slavicmyths.guardians.GuardianLedger;
import org.slavicmyths.entity.boss.guardians.rules.GuardianCombatRules;
import org.slavicmyths.guardians.GuardianWorld;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
public final class SpringKeeper extends GuardianEntity {
 private static final EntityDataAccessor<Integer> VALVES=SynchedEntityData.defineId(SpringKeeper.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<org.joml.Vector3f> WHIRL_AT=SynchedEntityData.defineId(SpringKeeper.class,EntityDataSerializers.VECTOR3);
 private final SpringKeeperCombat attacks=new SpringKeeperCombat(this);
 public SpringKeeper(EntityType<? extends SpringKeeper> t,Level w){super(t,w,true);}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(VALVES,0);b.define(WHIRL_AT,new org.joml.Vector3f());}
 public int valves(){return entityData.get(VALVES);}
 public Vec3 whirlCenter(){var p=entityData.get(WHIRL_AT);return new Vec3(origin().getX()+p.x,origin().getY()+p.y,origin().getZ()+p.z);}
 public boolean desperation(){return getHealth()<=getMaxHealth()*.3;}
 @Override protected void combat(){attacks.tick();}
 public AABB[] floodRegions(){return org.slavicmyths.entity.boss.guardians.geometry.GuardianArenaGeometry.floodRegions(this);}
 public boolean floodDanger(double x,double z){return org.slavicmyths.entity.boss.guardians.geometry.GuardianArenaGeometry.floodDanger(this,x,z);}
 void syncWhirl(Vec3 whirl){entityData.set(WHIRL_AT,new org.joml.Vector3f((float)(whirl.x-origin().getX()),(float)(whirl.y-origin().getY()),(float)(whirl.z-origin().getZ())));}
 void syncValves(int value){entityData.set(VALVES,value);}
 public void prisonHit(ServerPlayer p){attacks.prisonHit(p);}
 @Override protected void clearHazards(){attacks.clearHazards();}
}
