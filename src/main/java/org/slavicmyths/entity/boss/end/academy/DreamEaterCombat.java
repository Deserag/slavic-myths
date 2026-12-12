package org.slavicmyths.entity.boss.end.academy;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.slavicmyths.registry.*;

final class DreamEaterCombat {
    private static final DustParticleOptions LIGHT=new DustParticleOptions(new Vector3f(.77F,.55F,.98F),1.25F),DARK=new DustParticleOptions(new Vector3f(.43F,.19F,.65F),1.4F);
    private final DreamEater b;
    private final EnumMap<DreamEaterSkill,Long> cooldown=new EnumMap<>(DreamEaterSkill.class);
    private final Set<UUID> struck=new HashSet<>();
    private DreamEaterSkill skill=DreamEaterSkill.IDLE,last=skill;private int age,delay=15;private UUID target;
    DreamEaterCombat(DreamEater b){this.b=b;}
    void cancel(ServerLevel w){skill=DreamEaterSkill.IDLE;age=0;delay=15;target=null;struck.clear();for(var m:w.getEntitiesOfClass(DreamMirror.class,b.getBoundingBox().inflate(64),m->m.ownedBy(b)))m.discard();}
    static Vec3 center(Player p){return p.position().add(0,p.getBbHeight()*.5,0);}
    static boolean visible(ServerLevel w,net.minecraft.world.entity.Entity owner,Vec3 a,Vec3 z){
        int count=Math.max(1,(int)Math.ceil(a.distanceTo(z)/3));for(int i=0;i<=count;i++)if(!w.hasChunkAt(BlockPos.containing(a.lerp(z,i/(double)count))))return false;
        return w.clip(new ClipContext(a,z,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner)).getLocation().distanceToSqr(z)<.08;
    }
    static void dot(ServerLevel w,Vec3 p,boolean dark){if(w.hasChunkAt(BlockPos.containing(p)))w.sendParticles(dark?DARK:LIGHT,p.x,p.y,p.z,1,0,0,0,0);}
    static void line(ServerLevel w,Vec3 a,Vec3 z,boolean dark){int n=Math.clamp((int)(a.distanceTo(z)*3),1,90);for(int i=0;i<=n;i++)dot(w,a.lerp(z,i/(double)n),dark);}
    private List<? extends Player> players(ServerLevel w){return w.players().stream().filter(b::eligible).toList();}
    static boolean hit(DreamEater b,Player p,float damage,boolean mor){if(!b.eligible(p))return false;boolean success=p.hurt(b.damageSources().indirectMagic(b,b),damage*(b.overload()>0?1.25F:1));if(success){b.addCharge(3);if(mor)b.infect(p);}return success;}
    private void ring(ServerLevel w,Vec3 at,double r,boolean dark){for(int i=0;i<48;i++){double a=i*Math.PI/24;dot(w,at.add(Math.cos(a)*r,0,Math.sin(a)*r),dark);}}
    private void pulse(ServerLevel w,boolean fear,boolean mor,int time){
        double r=time*.55;Vec3 at=b.position().add(0,2,0);if(time%3==0){ring(w,at,r,fear);ring(w,at.add(0,3,0),r,fear);}
        for(Player p:players(w)){double d=center(p).subtract(at).horizontalDistance();if(Math.abs(center(p).y-at.y)>5||Math.abs(d-r)>1.1||struck.contains(p.getUUID())||!visible(w,b,at,center(p)))continue;struck.add(p.getUUID());
            if(hit(b,p,fear?17:10,mor)){if(fear){p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,45,0));p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,120,0));Vec3 away=p.position().subtract(b.position());away=new Vec3(away.x,0,away.z).normalize().scale(.8);p.push(away.x,.22,away.z);p.hurtMarked=true;}else Drowsiness.accumulate(p);}}
    }
    private void choose(ServerLevel w,Player p){long now=w.getGameTime();var options=new ArrayList<DreamEaterSkill>();for(var s:DreamEaterSkill.values())if(s.attack()&&s.phase<=b.phase()&&now>=cooldown.getOrDefault(s,0L)){int weight=s==last?1:s.phase==b.phase()?4:2;if(p.getY()>b.getY()+5||p.isFallFlying())weight+=s==DreamEaterSkill.MIRROR||s==DreamEaterSkill.SHOTS||s==DreamEaterSkill.THREADS||s==DreamEaterSkill.BOOK?4:0;for(int i=0;i<weight;i++)options.add(s);}
        if(options.isEmpty()){delay=10;return;}skill=options.get(b.getRandom().nextInt(options.size()));last=skill;age=0;target=p.getUUID();struck.clear();cooldown.put(skill,now+skill.cooldown);b.publish(skill,0);
        b.playSound(switch(skill){case SONG->ModSounds.DREAM_LULLABY.get();case FEAR,RESONANCE,NIGHTMARE->ModSounds.DREAM_DREAD.get();case MIRROR,SHOTS->ModSounds.DREAM_MIRROR.get();default->ModSounds.DREAM_WHISPER.get();},1,1);
    }
    void tick(ServerLevel w,Player p){
        if(skill==DreamEaterSkill.IDLE){if(--delay<=0)choose(w,p);if(skill==DreamEaterSkill.IDLE)return;}
        Player v=w.getEntity(target) instanceof Player x&&b.eligible(x)?x:null;if(v==null){skill=DreamEaterSkill.IDLE;delay=12;b.publish(skill,0);return;}b.face(v);b.publish(skill,++age);
        Vec3 source=b.position().add(0,4,0),to=center(v);if(skill==DreamEaterSkill.BOOK||skill==DreamEaterSkill.DARKNESS)source=b.position().add(new Vec3(-35D/16,62D/16,10D/16).yRot(-b.getYRot()*net.minecraft.util.Mth.DEG_TO_RAD));
        switch(skill){
            case BOOK,DARKNESS->{if(age<24&&age%4==0)line(w,source,to,true);if(age==24&&visible(w,b,source,to)&&hit(b,v,skill==DreamEaterSkill.BOOK?18:12,true)){v.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,140,1));v.addEffect(new MobEffectInstance(MobEffects.DARKNESS,100,0));Drowsiness.accumulate(v);}}
            case SONG,FEAR->{if(age==20)struck.clear();if(age>=20&&age<78)pulse(w,skill==DreamEaterSkill.FEAR,b.phase()>=2,age-20);}
            case MIRROR,SHOTS->{if(age==22)DreamMirror.summon(w,b,v,skill==DreamEaterSkill.SHOTS?1:0,3);}
            case THREADS->{if(age>=15&&age<60&&age%5==0&&visible(w,b,source,to)){line(w,source,to,false);Vec3 d=source.subtract(to).normalize().scale(.24);v.push(d.x,Math.clamp(d.y,-.2,.35),d.z);v.hurtMarked=true;v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,30,1));if(age%20==0)hit(b,v,12,true);}}
            case NIGHTMARE->{if(age==25)DreamMirror.summon(w,b,v,2,3);if(age==45)for(Player q:players(w))if(q.distanceToSqr(b)<28*28&&visible(w,b,source,center(q))){q.addEffect(new MobEffectInstance(MobEffects.WITHER,100,1));q.addEffect(new MobEffectInstance(MobEffects.DARKNESS,120,0));Drowsiness.accumulate(q);b.infect(q);}}
            case RESONANCE->{if(age==25||age==72)struck.clear();if(age>=25&&age<71)pulse(w,true,true,age-25);if(age>=72&&age<119)pulse(w,false,true,age-72);if(age==28)DreamMirror.summon(w,b,v,1,3);}
            default->{}
        }
        if(age>=skill.duration){skill=DreamEaterSkill.IDLE;age=0;delay=b.overload()>0?10:b.phase()==3?18:30;b.publish(skill,0);}
    }
}
