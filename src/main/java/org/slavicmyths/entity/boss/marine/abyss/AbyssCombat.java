package org.slavicmyths.entity.boss.marine.abyss;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;
import org.slavicmyths.marine.forbiddencity.MorCityContent;
import org.slavicmyths.marine.forbiddencity.MorCityGuards;

/** Server-owned timeline; fixed telegraphs, wall-aware damage, no world edits. */
final class AbyssCombat {
    private final AbyssLord boss;
    private int cooldown=30,serial;
    private AbyssSkill previous=AbyssSkill.NONE;
    private Vec3 mark=Vec3.ZERO,heading=Vec3.ZERO;
    private UUID focus;
    private final Set<UUID> summons=new HashSet<>();
    private final List<Vec3> zones=new ArrayList<>();
    AbyssCombat(AbyssLord boss){this.boss=boss;}
    void cancel(){boss.publish(AbyssSkill.NONE);zones.clear();focus=null;cooldown=Math.max(cooldown,20);}
    void tick(ServerLevel w,Player p){
        AbyssSkill skill=boss.skill();
        if(skill==AbyssSkill.NONE){
            if(cooldown-->0)return;
            var choices=new ArrayList<AbyssSkill>();double distance=boss.center().distanceTo(p.getEyePosition());
            for(var s:AbyssSkill.values())if(s!=AbyssSkill.NONE&&s.phase<=boss.phase()&&s!=previous&&(!s.melee()||distance<=14)&&
                (s!=AbyssSkill.SUMMON||liveSummons(w)<3))choices.add(s);
            if(choices.isEmpty()){cooldown=10;return;}
            var latest=choices.stream().filter(s->s.phase==boss.phase()).toList();
            var pool=!latest.isEmpty()&&boss.getRandom().nextInt(3)!=0?latest:choices;
            skill=pool.get(boss.getRandom().nextInt(pool.size()));previous=skill;serial++;
            focus=p.getUUID();mark=p.position().add(0,.8,0);heading=p.getEyePosition().subtract(boss.center()).normalize();
            zones.clear();int count=switch(skill){case TENTACLES->5;case CONTAGION->4;case UPRISING->8;default->0;};
            for(int i=0;i<count;i++){double a=i*Math.PI*2/count+serial*.7;zones.add(mark.add(Math.cos(a)*5,((i%3)-1)*2,Math.sin(a)*5));}
            boss.publish(skill);boss.playSound(SoundEvents.CONDUIT_ACTIVATE,1.4F,.6F);return;
        }
        var locked=focus==null?null:w.getEntity(focus);
        if(!(locked instanceof Player victim)||!boss.eligible(victim)){cancel();return;}
        p=victim;
        int tick=boss.skillTick(),t=tick-skill.warn;
        if(tick<skill.warn){if(tick%5==0)telegraph(w,skill);return;}
        if(t>=skill.active){if(tick>=skill.duration()){boss.publish(AbyssSkill.NONE);cooldown=Math.max(22,52-boss.phase()*6);zones.clear();}return;}
        if(t==0)boss.playSound(SoundEvents.TRIDENT_THUNDER.value(),1.4F,.65F);
        switch(skill){
            case SWEEP->{if(t==0)cone(w,8,.1,skill,1.0);}
            case TRIDENTS,STORM->{int interval=skill==AbyssSkill.STORM?4:6;if(t%interval==0)shot(w,p,skill,t);}
            case FLOOR_WAVE->{if(t%3==0)wave(w,t,skill);}
            case VORTEX,MOR_VORTEX->{if(t%4==0)pull(w,mark,skill==AbyssSkill.VORTEX?10:16,.10);if(skill==AbyssSkill.MOR_VORTEX&&t%20==0)area(w,mark,16,skill,1,0);if(skill==AbyssSkill.VORTEX&&t==68)area(w,mark,10,skill,1,1.2);}
            case WHIP->{if(t%8==0)cone(w,12,-.15,skill,.45);}
            case GRAB,EXECUTION->{if(t<20&&t%4==0)pull(w,boss.center(),14,.22);if(t==20)area(w,boss.center(),7,skill,1,1.4);}
            case TENTACLES,UPRISING->{if(t%4==0){for(int i=0;i<zones.size();i++){Vec3 z=zones.get(i);if(skill==AbyssSkill.UPRISING&&(t/8+i)%3!=0)continue;tentacle(w,z,t,i);if(t%16==0)area(w,z,2.7,skill,1,.6);}}}
            case SUMMON->{if(t==0)summon(w);}
            case GAZE->{if(t%4==0){var q=p.getEyePosition().subtract(boss.center()).normalize();heading=heading.lerp(q,.12).normalize();beam(w,heading,30,skill,t%12==0);}}
            case CONTAGION->{if(t%10==0)for(Vec3 z:zones){particles(w,z,18,true);if(t%20==0)area(w,z,5,skill,1,0);}}
            case HEART->{if(t==0){for(var target:w.players())if(boss.eligible(target)&&target.position().distanceTo(boss.center())<=22&&visible(w,boss.center(),target.getEyePosition())&&!safe(target.position()))hit(target,skill,1,1.5);}}
            default->{}
        }
    }
    private boolean safe(Vec3 p){Vec3 d=p.subtract(boss.center());return d.horizontalDistanceSqr()>16&&Math.abs(d.x)<2.5;}
    private void telegraph(ServerLevel w,AbyssSkill s){
        boolean red=s.phase>=2;
        if(s==AbyssSkill.HEART){ring(w,boss.center(),22,true);for(int z=-20;z<=20;z+=2)particles(w,boss.center().add(0,0,z),2,false);pull(w,boss.center(),22,.045);return;}
        if(!zones.isEmpty()){for(var z:zones)ring(w,z,s==AbyssSkill.CONTAGION?5:3,red);return;}
        if(s==AbyssSkill.VORTEX||s==AbyssSkill.MOR_VORTEX)ring(w,mark,s==AbyssSkill.VORTEX?10:16,red);
        else if(s==AbyssSkill.GAZE||s.shots())beam(w,heading,30,s,false);
        else ring(w,boss.center(),s==AbyssSkill.FLOOR_WAVE?14:s.melee()?10:6,red);
    }
    private boolean visible(ServerLevel w,Vec3 from,Vec3 to){return w.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,boss)).getType()==HitResult.Type.MISS;}
    private void hit(Player p,AbyssSkill s,float scale,double push){
        if(p.hurt(boss.damageSources().mobAttack(boss),s.damage*scale*boss.pressure.damageMultiplier(p))){
            boss.pressure.add(p,s.pressure);
            if(push>0){Vec3 v=p.position().subtract(boss.center()).normalize().scale(push*.45);p.setDeltaMovement(p.getDeltaMovement().add(v));p.hurtMarked=true;}
        }
    }
    private void area(ServerLevel w,Vec3 center,double radius,AbyssSkill s,float scale,double push){
        for(var p:w.players())if(boss.eligible(p)&&p.getEyePosition().distanceToSqr(center)<=radius*radius&&visible(w,center,p.getEyePosition()))hit(p,s,scale,push);
    }
    private void cone(ServerLevel w,double range,double dot,AbyssSkill s,double push){
        for(var p:w.players()){Vec3 d=p.getEyePosition().subtract(boss.center());if(boss.eligible(p)&&d.lengthSqr()<=range*range&&heading.dot(d.normalize())>=dot&&visible(w,boss.center(),p.getEyePosition()))hit(p,s,1,push);}
        ring(w,boss.center(),range,s.phase>=2);
    }
    private void pull(ServerLevel w,Vec3 c,double range,double strength){
        for(var p:w.players())if(boss.eligible(p)&&p.position().distanceToSqr(c)<range*range&&visible(w,c,p.getEyePosition())){Vec3 d=c.subtract(p.position().add(0,.8,0));if(d.lengthSqr()>2){p.setDeltaMovement(p.getDeltaMovement().add(d.normalize().scale(strength)));p.hurtMarked=true;}}
    }
    private void wave(ServerLevel w,int t,AbyssSkill s){
        double r=2+t*.8;ring(w,boss.center(),r,false);
        for(var p:w.players())if(boss.eligible(p)&&Math.abs(p.getEyePosition().distanceTo(boss.center())-r)<1.25&&visible(w,boss.center(),p.getEyePosition()))hit(p,s,1,1);
    }
    private void beam(ServerLevel w,Vec3 dir,double range,AbyssSkill s,boolean damage){
        Vec3 start=boss.center().add(0,2.3,0);
        for(int i=1;i<=range;i++){Vec3 at=start.add(dir.scale(i));if(!visible(w,start,at))break;particles(w,at,1,s.phase>=2);}
        if(damage)for(var p:w.players()){Vec3 d=p.getEyePosition().subtract(start);double a=d.dot(dir);if(boss.eligible(p)&&a>=0&&a<=range&&d.subtract(dir.scale(a)).lengthSqr()<2.25&&visible(w,start,p.getEyePosition()))hit(p,s,1,0);}
    }
    private void shot(ServerLevel w,Player p,AbyssSkill s,int t){
        Vec3 start=boss.center().add(0,1.4,0);
        if(s==AbyssSkill.STORM){double a=t*.8;Vec3 candidate=p.position().add(Math.cos(a)*7,3,Math.sin(a)*7);if(w.hasChunkAt(BlockPos.containing(candidate))&&visible(w,start,candidate)&&visible(w,candidate,p.getEyePosition()))start=candidate;}
        var projectile=new ThrownTrident(w,boss,new ItemStack(Items.TRIDENT));projectile.setPos(start.x,start.y,start.z);projectile.pickup=AbstractArrow.Pickup.DISALLOWED;
        projectile.getPersistentData().putInt("AbyssSkill",s.ordinal());
        Vec3 d=p.getEyePosition().subtract(start);projectile.shoot(d.x,d.y+.04*d.length(),d.z,2.1F,2F);w.addFreshEntity(projectile);
    }
    private void tentacle(ServerLevel w,Vec3 p,int tick,int i){
        // A visible rising and curling volume, bounded by walls. No terrain modification.
        double height=3+Math.sin((tick+i*4)*.14)*1.5;
        for(int j=0;j<=12;j++){double f=j/12D;Vec3 at=p.add(Math.sin(f*2+i)*f*1.6,height*f,Math.cos(f*2+i)*f*1.6);
            if(!visible(w,p,at))break;
            particles(w,at,2,true);
            if(j%3==0)w.sendParticles(ParticleTypes.SMOKE,at.x,at.y,at.z,3,.18,.18,.18,.01);
        }
    }
    private void ring(ServerLevel w,Vec3 p,double r,boolean red){for(int i=0;i<32;i++){double a=i*Math.PI/16;particles(w,p.add(Math.cos(a)*r,0,Math.sin(a)*r),1,red);}}
    private void particles(ServerLevel w,Vec3 p,int n,boolean red){w.sendParticles(new DustParticleOptions(red?new Vector3f(.85F,.035F,.10F):new Vector3f(.10F,.85F,.95F),1.25F),p.x,p.y,p.z,n,.18,.18,.18,.01);}
    private int liveSummons(ServerLevel w){summons.removeIf(id->w.getEntity(id)==null||!w.getEntity(id).isAlive());return summons.size();}
    private void summon(ServerLevel w){
        int count=liveSummons(w);
        for(int i=count;i<5;i++){
            Mob m=switch(i%3){case 0->MorCityContent.DROWNED.get().create(w);case 1->MorCityContent.SKELETON.get().create(w);default->MorCityContent.RUSALKA.get().create(w);};
            if(m==null)continue;double a=i*1.26;Vec3 p=Vec3.atBottomCenterOf(boss.arena()).add(Math.cos(a)*7,0,Math.sin(a)*7);
            m.moveTo(p.x,p.y,p.z,0,0);if(!w.hasChunkAt(m.blockPosition())||!w.noCollision(m))continue;
            m.getPersistentData().putUUID("AbyssSummoner",boss.getUUID());
            if(i%3!=2)MorCityGuards.equip(m,i%2==0?Items.TRIDENT:Items.IRON_SWORD);
            m.setTarget(boss.getTarget());m.setHealth(m.getMaxHealth());if(w.addFreshEntity(m))summons.add(m.getUUID());
        }
    }
    void clearSummons(){if(boss.level() instanceof ServerLevel w)for(UUID id:summons){var e=w.getEntity(id);if(e!=null)e.discard();}summons.clear();}
    void save(CompoundTag n){var list=new net.minecraft.nbt.ListTag();for(var id:summons){var row=new CompoundTag();row.putUUID("Id",id);list.add(row);}n.put("Summons",list);}
    void load(CompoundTag n){summons.clear();for(var v:n.getList("Summons",10)){var row=(CompoundTag)v;if(row.hasUUID("Id"))summons.add(row.getUUID("Id"));}cooldown=30;}
}
