package org.slavicmyths.entity.boss.bogatyr.marinka;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;
import org.slavicmyths.marinka.MarinkaContent;
import org.slavicmyths.marinka.WitchAction;
import org.slavicmyths.marinka.WitchYard;
import static org.slavicmyths.entity.boss.bogatyr.marinka.MarinkaEntity.source;

/** Native spell impacts, offensive budget, footprint history and flight aim. */
final class MarinkaAttackExecution {
    private final MarinkaEntity boss;
    private int offensive;
    private Vec3 destination,locked;
    private final Deque<BlockPos> footprints=new ArrayDeque<>();
    MarinkaAttackExecution(MarinkaEntity boss){this.boss=boss;}
    void setDestination(Vec3 at){destination=at;}
    void setLocked(Vec3 at){locked=at;}
    void clearFootprints(){footprints.clear();}
    void recordFoot(BlockPos foot){if(footprints.isEmpty()||!footprints.peekLast().equals(foot)){footprints.addLast(foot);while(footprints.size()>3)footprints.removeFirst();}}
 void step(ServerLevel w,WitchYard.Entry e){int t=(int)(boss.age()*(boss.length()>0?boss.action().ticks/(double)boss.length():1));var p=w.getServer().getPlayerList().getPlayer(boss.owner);var victim=boss.getTarget();if(victim==null||!victim.isAlive()||org.slavicmyths.combat.CreatureSafety.protectedPlayer(victim))victim=null;switch(boss.action()){
 case INTRO->{if(boss.frame(14))boss.arenaCue(w,"ritual_circle_pulse_01");if(boss.frame(32)&&p!=null)boss.bark(1);}
 case FIRE->{if(boss.frame(5))boss.cue("fire_charge_01");if(boss.frame(11)&&p!=null){if(locked==null)locked=p.position().add(0,1,0).subtract(boss.position().add(0,1.3,0)).normalize();boolean major=boss.burst();for(int i=-1;i<=1;i++){if(i==0&&!major)continue;var bolt=MarinkaContent.BOLT.get().create(w);bolt.boss=boss.getUUID();bolt.encounter=boss.encounter;bolt.arena=boss.arena;bolt.raw=i==0?17.5F:10;bolt.armingTicks=boss.phase==3?11:9;bolt.reflectable=i==0;bolt.setOwner(boss);bolt.moveTo(boss.getX(),boss.getY()+1.3,boss.getZ());bolt.launch(locked.yRot((float)Math.toRadians(i*18)).scale(.65));w.addFreshEntity(bolt);}boss.cue("fire_release_01");boss.cooldown("heavy_safe",24);offensive++;}}
 case TRACE->{if(boss.frame(11)&&victim!=null){if(footprints.isEmpty())rune(w,e,victim.position(),0,35);else for(var foot:footprints)rune(w,e,foot.getBottomCenter(),0,35);if(!boss.falseBody())w.players().stream().filter(q->q.isAlive()&&!org.slavicmyths.combat.CreatureSafety.protectedPlayer(q)&&q!=boss.getTarget()&&e.radius(q.position())<=21).limit(2).forEach(q->rune(w,e,q.position(),0,35));boss.cue("trace_hex_01");offensive++;}}
 case LURE->{if(t>=22&&t<38&&victim!=null&&boss.hasLineOfSight(victim)&&boss.distanceToSqr(victim)<169){if(boss.frame(22)){victim.hurt(source(boss,"lure"),7.32F);boss.setControlSafe(w.getGameTime()+25);boss.cooldown("heavy_safe",25);boss.cue("witch_whisper_02");offensive++;}Vec3 move=boss.position().subtract(victim.position()).multiply(1,0,1).normalize().scale(.15);if(org.slavicmyths.combat.CombatTargeting.canControl(boss,victim)&&!victim.isBlocking()&&w.noCollision(victim,victim.getBoundingBox().move(move))){victim.setDeltaMovement(move);victim.hurtMarked=true;}}}
 case SHADOW->{if(boss.frame(1)){boss.cue("shadow_dissolve_01");boss.message("clone_warning");}if(boss.frame(13)&&p!=null)boss.spawnClones(w,p);}
 case VEIL->{if(boss.frame(8)&&!boss.falseBody()&&boss.shadowEnd()==0&&!boss.bird()&&w.getGameTime()>=boss.brokenEnd()){boss.raiseVeil(w.getGameTime()+180);boss.cue("barrier_raise_01");}}
 case BLINK->{if(boss.frame(1))boss.cue("witch_blink_01");if(boss.frame(10)&&destination!=null&&boss.validLanding(destination)){boss.teleportTo(destination.x,destination.y,destination.z);boss.cooldown("heavy_safe",12);}}
 case BIRD_CHANGE->{if(boss.frame(1))boss.cue("magpie_change_01");if(boss.frame(9))boss.bird(true);}
 case BIRD_FLIGHT->{if(destination!=null){double f=Math.clamp(t/26.0,0,1);Vec3 delta=destination.subtract(boss.position());var next=boss.position().add(delta.scale(1.0/Math.max(1,26-t))).add(0,t<13?.08:-.08,0);if(e.radius(next)<=21&&w.hasChunkAt(BlockPos.containing(next))&&w.noCollision(boss,boss.getBoundingBox().move(next.subtract(boss.position()))))boss.move(MoverType.SELF,next.subtract(boss.position()));}if(t%10==0)boss.cue("magpie_wings_01");}
 case BIRD_RETURN->{if(boss.frame(9)){boss.bird(false);if(destination!=null&&boss.validLanding(destination))boss.teleportTo(destination.x,destination.y,destination.z);}}
 case CURSE->{if(boss.frame(23)&&p!=null){var at=e.at(7,1,2).getCenter().add(0,-.5,0);if(boss.validLanding(at)){var a=MarinkaContent.ANCHOR.get().create(w);a.boss=boss.getUUID();a.arena=boss.arena;a.moveTo(at.x,at.y,at.z);if(w.addFreshEntity(a))boss.anchor=a.getUUID();}}if(boss.frame(25)&&boss.anchor!=null&&p!=null){var h=WitchYard.hero(p);if(h!=null){h.transform(700);boss.cue("aurochs_hex_01");boss.message("anchor_warning");}}}
 case HERD->{if(boss.frame(14)){int count=w.getEntitiesOfClass(TurMinion.class,new AABB(e.center).inflate(32),a->boss.getUUID().equals(a.boss)).size();for(int i=count;i<2;i++){var at=boss.landing(p,8,11);if(at==null)continue;var tur=MarinkaContent.TUR.get().create(w);tur.boss=boss.getUUID();tur.arena=boss.arena;tur.owner=boss.owner;tur.expires=w.getGameTime()+440;tur.moveTo(at.x,at.y,at.z);w.addFreshEntity(tur);}boss.cue("enchanted_herd_01");}}
 case RAGE->{if(boss.frame(21)&&p!=null)for(int i=0;i<3;i++)rune(w,e,p.position().add((i-1)*3,0,i%2*2),1,20);}
 default->{}
 }}
 private void rune(ServerLevel w,WitchYard.Entry e,Vec3 pos,int kind,int wait){var floor=BlockPos.containing(pos).below();if(!w.hasChunkAt(floor)||!w.getBlockState(floor).isCollisionShapeFullBlock(w,floor)||e.radius(pos)>25)return;var r=MarinkaContent.RUNE.get().create(w);r.boss=boss.getUUID();r.arena=boss.arena;r.kind(kind);r.waitTicks=wait;r.moveTo(floor.getX()+.5,floor.getY()+1.015,floor.getZ()+.5);w.addFreshEntity(r);}
 void finish(ServerLevel w){switch(boss.action()){case BIRD_CHANGE->boss.begin(WitchAction.BIRD_FLIGHT);case BIRD_FLIGHT->boss.begin(WitchAction.BIRD_RETURN);case BIRD_RETURN->{boss.bird(false);boss.begin(WitchAction.EXHAUSTED);}case BLINK->boss.begin(WitchAction.EXHAUSTED,12);case RAGE,CRACK,CURSE,HERD->boss.begin(WitchAction.EXHAUSTED);default->{if((boss.phase==3&&offensive>=2)||(boss.phase<3&&offensive>=3)){offensive=0;boss.begin(WitchAction.EXHAUSTED);}else boss.begin(WitchAction.IDLE);}}}
}
