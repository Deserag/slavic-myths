package org.slavicmyths.entity.boss.savanna;

import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.savanna.SkarapeyaRules;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import org.joml.Vector3f;
import org.slavicmyths.combat.*;
import org.slavicmyths.registry.ModEffects;
import static org.slavicmyths.savanna.SkarapeyaRules.*;

/** Per-instance transient poison zones, moving waves and venom bolts.
 * Native damage/poison acceptance remains on the boss; all queue limits and hit journals are retained.
 */
final class SkarapeyaHazards {
 @FunctionalInterface interface Near { boolean test(LivingEntity x,Vec3 p,double radius); }
 @FunctionalInterface interface Hit { boolean apply(LivingEntity x,float damage,int a,int b,double knock); }
 @FunctionalInterface interface Poison { void apply(LivingEntity x,int a,int b); }
 @FunctionalInterface interface Ring { void draw(ServerLevel w,Vec3 p,double radius,int a); }
 @FunctionalInterface interface Dust { void draw(ServerLevel w,Vec3 p,int a,int count); }
 private final Skarapeya owner;
 private final Near near;
 private final Hit hit;
 private final Poison poison;
 private final Ring ring;
 private final Dust dust;
 private final List<Zone> zones=new ArrayList<>();
 private final List<Wave> waves=new ArrayList<>();
 private final List<Bolt> bolts=new ArrayList<>();
 private final Map<UUID,Long> exposed=new HashMap<>();
 private record Zone(Vec3 at,double radius,long start,long end,int a,int b,float burst){}
 private static final class Wave {final Vec3 origin,dir;final int a,b;final float damage;final double limit;final boolean radial;double r;final Set<UUID> hit=new HashSet<>();Wave(Vec3 p,Vec3 d,int a,int b,float dmg,double limit,boolean radial){origin=p;dir=d;this.a=a;this.b=b;damage=dmg;this.limit=limit;this.radial=radial;}}
 private record Bolt(Vec3 at,Vec3 velocity,int life,int a,int b,float damage){}
 SkarapeyaHazards(Skarapeya owner,Near near,Hit hit,Poison poison,Ring ring,Dust dust){
  this.owner=owner;this.near=near;this.hit=hit;this.poison=poison;this.ring=ring;this.dust=dust;
 }
 private static double horizontal(Vec3 a,Vec3 b){return Math.hypot(a.x-b.x,a.z-b.z);}
 void zone(ServerLevel w,Vec3 p,double r,int life,int a,int b,float burst){if(zones.size()>=90)zones.remove(0);long now=w.getGameTime();zones.add(new Zone(p,r,now+30,now+30+life,a,b,burst));ring.draw(w,p,r,a);}
 void tickZones(ServerLevel w,List<LivingEntity> xs){long now=w.getGameTime();zones.removeIf(z->now>=z.end||!w.hasChunkAt(BlockPos.containing(z.at)));exposed.entrySet().removeIf(e->e.getValue()<=now);for(var z:zones){if(now%10==0)ring.draw(w,z.at,z.radius,z.a);if(now==z.start&&z.burst>0)for(var x:xs)if(near.test(x,z.at,z.radius))hit.apply(x,z.burst,z.a,z.b,0);if(now>=z.start&&now%10==0)for(var x:xs)if(near.test(x,z.at,z.radius)&&!exposed.containsKey(x.getUUID())){poison.apply(x,z.a,z.b);exposed.put(x.getUUID(),now+40);}}}
 void wave(Vec3 p,Vec3 d,float damage,int a,int b,double range,boolean radial){if(waves.size()<48)waves.add(new Wave(p,d,a,b,damage,range,radial));}
 void tickWaves(ServerLevel w,List<LivingEntity> xs){var it=waves.iterator();while(it.hasNext()){var q=it.next();double old=q.r;q.r+=.72;if(q.r>q.limit){it.remove();continue;}Vec3 center=q.origin.add(q.dir.scale(q.r));if(q.radial)ring.draw(w,q.origin,q.r,q.a);else for(int i=-5;i<=5;i++)dust.draw(w,center.add(q.dir.z*i*.9,.4,-q.dir.x*i*.9),q.a,1);for(var x:xs){if(Math.abs(x.getY()-q.origin.y)>2.2||q.hit.contains(x.getUUID()))continue;Vec3 d=x.position().subtract(q.origin);double along=d.dot(q.dir),perp=Math.abs(d.x*q.dir.z-d.z*q.dir.x);boolean inside=q.radial?Math.abs(horizontal(x.position(),q.origin)-q.r)<1.8&&x.getY()<q.origin.y+1.15:along>=old-1&&along<=q.r+1&&perp<5;if(inside&&hit.apply(x,q.damage,q.a,q.b,.6))q.hit.add(x.getUUID());}}}
 void bolt(Vec3 from,Vec3 toward,int a,int b,float damage){if(bolts.size()<48)bolts.add(new Bolt(from,toward.subtract(from).normalize().scale(1.25),45,a,b,damage));}
 void tickBolts(ServerLevel w,List<LivingEntity> xs){var next=new ArrayList<Bolt>();for(var q:bolts){Vec3 end=q.at.add(q.velocity);if(!w.hasChunkAt(BlockPos.containing(end)))continue;var block=w.clip(new ClipContext(q.at,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner));Vec3 limit=block.getType()==HitResult.Type.MISS?end:block.getLocation();LivingEntity victim=null;double best=Double.MAX_VALUE;for(var x:xs){var point=x.getBoundingBox().inflate(.35).clip(q.at,limit);if(point.isPresent()){double d=q.at.distanceToSqr(point.get());if(d<best){victim=x;best=d;}}}dust.draw(w,limit,q.a,3);if(victim!=null){hit.apply(victim,q.damage,q.a,q.b,0);zone(w,victim.position(),2.5,120,q.a,q.b,0);}else if(block.getType()!=HitResult.Type.MISS)zone(w,limit,2.5,120,q.a,q.b,0);else if(q.life>1)next.add(new Bolt(end,q.velocity,q.life-1,q.a,q.b,q.damage));}bolts.clear();bolts.addAll(next);}

 // Exposed poison admission history deliberately survives both original cleanup sites.
 void clear(){zones.clear();waves.clear();bolts.clear();}
}
