package org.slavicmyths.entity.boss.winter;

import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.entity.boss.winter.morozko.FrostHazard;
import org.slavicmyths.entity.boss.winter.morozko.FrostShard;


import org.slavicmyths.owl.WinterOwlContent;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.*;
import org.slavicmyths.morozko.*;
import static org.slavicmyths.entity.boss.winter.rules.OwlRules.*;

/** Native flight geometry, loaded-only collision, steering and landing. */
final class OwlFlight {
 private final WinterOwl owl;
 OwlFlight(WinterOwl owl){this.owl=owl;}
 void face(Vec3 d){if(d.horizontalDistanceSqr()<.0001)return;float desired=(float)Math.toDegrees(Math.atan2(-d.x,d.z));float turn=Mth.clamp(Mth.wrapDegrees(desired-owl.getYRot()),-12F,12F);owl.setYRot(owl.getYRot()+turn);owl.setYBodyRot(owl.getYRot());owl.setYHeadRot(owl.getYRot());owl.setBank(turn*.035F);}
 boolean clear(ServerLevel w,Vec3 step){BlockPos p=BlockPos.containing(owl.position().add(step));return w.hasChunkAt(p)&&w.getWorldBorder().isWithinBounds(p)&&w.noCollision(owl,owl.getBoundingBox().move(step))&&!w.containsAnyLiquid(owl.getBoundingBox().move(step));}
 void steer(ServerLevel w,Vec3 dest,double speed){Vec3 d=dest.subtract(owl.position());Vec3 desired=d.lengthSqr()<.08?Vec3.ZERO:d.normalize().scale(Math.min(speed,d.length()));Vec3 v=owl.getDeltaMovement().scale(.45).add(desired.scale(.55));if(!clear(w,v)){Vec3 up=new Vec3(0,.25,0);v=clear(w,up)&&owl.action()!=LAND&&owl.action()!=LOW?up:Vec3.ZERO;}owl.setDeltaMovement(v);face(v);}
 Vec3 floor(ServerLevel w,Vec3 p,double below){if(!w.hasChunkAt(BlockPos.containing(p)))return null;var h=w.clip(new ClipContext(p,p.add(0,-below,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owl));return h.getType()==HitResult.Type.BLOCK?h.getLocation().add(0,.05,0):null;}
 Vec3 findLanding(ServerLevel w,LivingEntity p){for(int i=0;i<9;i++){double a=i*Math.PI/4;Vec3 at=p.position().add(i==0?0:Math.cos(a)*4,0,i==0?0:Math.sin(a)*4);Vec3 safe=FrostWorld.safe(w,at,owl.getBbWidth(),owl.getBbHeight(),2);if(safe!=null)return safe;}return null;}
 void orbit(ServerLevel w,LivingEntity p,double height,double radius,double speed,int combatAge){double angle=combatAge*.035+(owl.getUUID().getLeastSignificantBits()&7);steer(w,p.position().add(Math.cos(angle)*radius,height,Math.sin(angle)*radius),speed);}

}
