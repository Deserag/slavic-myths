package org.slavicmyths.entity.boss.end.lighthouse;

import java.util.*;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import org.joml.Vector3f;

/** Two bounded attack channels, with authoritative windups, collision and per-cast hit ledgers. */
final class GuardianCombat {
    private static final DustParticleOptions LIGHT=new DustParticleOptions(new Vector3f(1F,.9F,.53F),1.25F);
    private static final DustParticleOptions DARK=new DustParticleOptions(new Vector3f(.28F,.06F,.42F),1.45F);
    private static final DustParticleOptions WARN=new DustParticleOptions(new Vector3f(.85F,.38F,1F),1.1F);
    private final LighthouseGuardian boss;
    private Cast main,halo;
    private final Map<UUID,Long> sightRecovery=new HashMap<>();
    private int mainDelay=25,haloDelay=70,mainIndex,haloIndex;
    GuardianCombat(LighthouseGuardian boss){this.boss=boss;}
    static final class Cast {
        final GuardianSkill skill;final Vec3 aim,origin;final List<Vec3> marks=new ArrayList<>();
        final Map<UUID,Integer> hits=new HashMap<>();
        int tick;Vec3 ball,velocity,beamDirection;boolean exploded;
        final List<Blade> blades=new ArrayList<>();
        Cast(GuardianSkill skill,Vec3 aim,Vec3 origin){this.skill=skill;this.aim=aim;this.origin=origin;}
    }
    private static final class Blade {
        final int id;Vec3 position,velocity;int age;boolean returning;
        final Set<UUID> hit=new HashSet<>();
        Blade(int id,Vec3 p,Vec3 v){this.id=id;position=p;velocity=v;}
    }
    Vec3 focus(Player target){return main!=null&&main.skill!=GuardianSkill.DARK_RAY?main.aim:target.position();}
    boolean casting(){return main!=null||halo!=null;}
    boolean guarding(){return halo!=null&&halo.skill==GuardianSkill.HALO_GUARD&&halo.tick>=halo.skill.windup;}
    void cancel(){
        if(main!=null||halo!=null){main=null;halo=null;boss.publish(false,GuardianSkill.NONE,0);boss.publish(true,GuardianSkill.NONE,0);boss.opticalMode(0);}
        mainDelay=25;haloDelay=70;
    }
    private GuardianSkill choose(boolean isHalo,Player target){
        var pool=new ArrayList<GuardianSkill>();
        for(var s:GuardianSkill.values())if(s.allowed(boss.phase())&&s.halo==isHalo&&(!s.beacon()||boss.bound()))pool.add(s);
        if(pool.isEmpty())return GuardianSkill.NONE;
        Cast other=isHalo?main:halo;
        if(other!=null&&other.skill.controlHeavy()){
            pool.removeIf(GuardianSkill::controlHeavy);
            if(pool.isEmpty())return GuardianSkill.NONE;
        }
        if(!isHalo&&boss.distanceToSqr(target)>49)pool.removeIf(s->s==GuardianSkill.STAFF_STRIKE||s==GuardianSkill.STAFF_SWEEP);
        int n=isHalo?haloIndex++:mainIndex++;
        return pool.get(Math.floorMod(n,pool.size()));
    }
    Cast begin(GuardianSkill s,Player target){
        Vec3 a=target.position().add(0,1,0),origin=boss.position().add(0,2.7,0);
        Cast c=new Cast(s,a,origin);
        if(s==GuardianSkill.LIGHT_PILLARS){
            c.marks.add(target.position());
            for(int i=0;i<6;i++)c.marks.add(target.position().add(Math.cos(i*Math.PI/3)*5,0,Math.sin(i*Math.PI/3)*5));
        }
        boss.playSound(s.dark()?SoundEvents.BEACON_DEACTIVATE:SoundEvents.AMETHYST_BLOCK_CHIME,1.2F,s.halo?.8F:1F);
        return c;
    }
    void tick(ServerLevel w,Player target){
        if(w.getGameTime()%100==0)sightRecovery.entrySet().removeIf(e->e.getValue()<w.getGameTime());
        if(main==null&&--mainDelay<=0&&(boss.phase()==3||halo==null)){
            GuardianSkill s=choose(false,target);if(s!=GuardianSkill.NONE)main=begin(s,target);else mainDelay=15;
        }
        if(halo==null&&--haloDelay<=0&&(boss.phase()==3||main==null)&&(main==null||!main.skill.beacon())){
            GuardianSkill s=choose(true,target);if(s!=GuardianSkill.NONE)halo=begin(s,target);else haloDelay=15;
        }
        if(main!=null){advance(w,main,target,false);if(main.tick>=main.skill.duration){if(main.skill.beacon())boss.opticalMode(0);main=null;boss.publish(false,GuardianSkill.NONE,0);mainDelay=boss.phase()==3?20:35;}}
        if(halo!=null){advance(w,halo,target,true);if(halo.tick>=halo.skill.duration){halo=null;boss.publish(true,GuardianSkill.NONE,0);haloDelay=boss.phase()==3?38:65;}}
    }
    void advance(ServerLevel w,Cast c,Player target,boolean channel){
        GuardianSkill s=c.skill;int t=++c.tick;boss.publish(channel,s,t);
        Vec3 source=boss.position().add(0,2.7,0);
        if(t<=s.windup){
            if(t%4==0){
                switch(s){
                    case STAFF_STRIKE,STAFF_SWEEP,LIGHT_WAVE,HALO_GUARD,HALO_ULTIMATE,DARK_VEIL,BEACON_DARK,BEACON_LIGHT,BEACON_POLARITY->ring(w,boss.position().add(0,.15,0),s==GuardianSkill.STAFF_STRIKE?4:s==GuardianSkill.STAFF_SWEEP?6:9,WARN,28);
                    case LIGHT_PILLARS->c.marks.forEach(p->ring(w,p.add(0,.1,0),1.5,WARN,12));
                    case DARK_CHAINS->ring(w,c.aim.add(0,-.8,0),2,WARN,20);
                    case HALO_ECLIPSE->ring(w,c.aim,9,WARN,30);
                    case HALO_GRID->{for(int i=0;i<6;i++)ring(w,c.aim.add(-10+4*i,-.9,-8),1,WARN,10);}
                    default->line(w,source,clip(w,source,c.aim),WARN,12);
                }
            }
            if(t<s.windup)return;
            boss.playSound(s.dark()?SoundEvents.ENDERMAN_TELEPORT:SoundEvents.BEACON_POWER_SELECT,1.1F,s.dark()?.65F:1.3F);
        }
        int a=t-s.windup;
        switch(s){
            case STAFF_STRIKE->{if(a==0)area(w,c,boss.position(),4.4,18,1,false,false,.35);}
            case STAFF_SWEEP->{if(a==0){ring(w,boss.position().add(0,1,0),6,LIGHT,34);area(w,c,boss.position(),6,22,1,false,false,.45);}}
            case LIGHT_RAY->{if(a==0)ray(w,c,source,source.add(c.aim.subtract(source).normalize().scale(42)),26,1,false,true,1);}
            case LIGHT_ORB,DARK_ORB->orb(w,c,source,a,s==GuardianSkill.DARK_ORB);
            case LIGHT_WAVE->{
                if(a%2==0&&a<=32){double r=1+a*.72;Vec3 center=c.origin.add(0,-2.55,0);ring(w,center,r,LIGHT,36);
                    for(Player p:players(w))if(Math.abs(p.position().subtract(center).horizontalDistance()-r)<1.25&&Math.abs(p.getY()-center.y)<.9&&visible(w,center.add(0,.7,0),p))hit(c,p,18,1,false,true,.35);}
            }
            case LIGHT_PILLARS->{if(a%6==0&&a<=36){int i=a/6;if(i<c.marks.size()){Vec3 p=c.marks.get(i);line(w,p,p.add(0,14,0),LIGHT,24);area(w,c,p.add(0,1,0),2.4,30,15,false,true,.1);}}}
            case DARK_RAY->{
                if(a==0)c.beamDirection=c.aim.subtract(source).normalize();
                if(a<=60&&c.beamDirection!=null){
                    Vec3 desired=target.position().add(0,1,0).subtract(source).normalize();
                    c.beamDirection=c.beamDirection.lerp(desired,.045).normalize();
                    if(a%5==0)ray(w,c,source,source.add(c.beamDirection.scale(36)),8,1,true,false,10);
                }
            }
            case DARK_VEIL->{
                if(a%10==0){ring(w,boss.position().add(0,.15,0),Math.min(28,9+a*.3),DARK,42);
                    for(Player p:players(w))if(boss.distanceToSqr(p)<=28*28)effect(p,true,45);}
            }
            case DARK_CHAINS->{if(a==0){ring(w,c.aim,2,DARK,22);for(Player p:players(w))if(p.position().distanceToSqr(c.aim)<9&&visible(w,c.aim,p)){hit(c,p,16,1,true,false,0);p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,6));}}}
            case HALO_BLADES->{
                if(a%9==0&&a<54){
                    int i=a/9;double theta=i*Math.PI/3;
                    Vec3 start=source.add(Math.cos(theta)*1.8,Math.sin(theta)*1.8,0);
                    c.blades.add(new Blade(i,start,target.position().add(0,1,0).subtract(start).normalize().scale(1.05)));
                }
                Iterator<Blade> iterator=c.blades.iterator();
                while(iterator.hasNext()){
                    Blade b=iterator.next();b.age++;
                    if(b.age>20)b.returning=true;
                    if(b.returning){
                        Vec3 delta=source.subtract(b.position);
                        if(delta.lengthSqr()<1.6*1.6||b.age>40){iterator.remove();continue;}
                        b.velocity=delta.normalize().scale(1.55);
                    }
                    Vec3 next=b.position.add(b.velocity),end=clip(w,b.position,next);
                    if(!b.returning){
                        Vec3 d=end.subtract(b.position);double l=d.lengthSqr();
                        for(Player p:players(w)){
                            Vec3 center=p.position().add(0,p.getBbHeight()*.5,0);
                            double f=l<.001?0:Math.clamp(center.subtract(b.position).dot(d)/l,0,1);
                            if(center.distanceToSqr(b.position.add(d.scale(f)))<1.1&&b.hit.add(p.getUUID()))hit(c,p,14,5,false,false,.1);
                        }
                        if(end.distanceToSqr(next)>.02)b.returning=true;
                    }
                    b.position=end;
                    if(b.age%2==0){
                        w.sendParticles(LIGHT,end.x,end.y,end.z,4,.22,.22,.22,.015);
                        double q=b.age*.75;
                        w.sendParticles(WARN,end.x+Math.cos(q)*.65,end.y+Math.sin(q)*.65,end.z,1,0,0,0,0);
                        w.sendParticles(WARN,end.x-Math.cos(q)*.65,end.y-Math.sin(q)*.65,end.z,1,0,0,0,0);
                    }
                }
                // The client renders the exact six authored segments at their actual server positions,
                // rather than leaving a decorative copy attached to the guardian.
                if(a%2==0){
                    int[] tracked=new int[c.blades.size()*4];
                    for(int i=0;i<c.blades.size();i++){Blade b=c.blades.get(i);writePosition(tracked,i,b.id,b.position);}
                    boss.haloPositions(tracked);
                }
            }
            case HALO_GUARD->{if(a%10==0){ring(w,source,3.8,LIGHT,24);area(w,c,boss.position().add(0,1,0),3.7,12,20,false,false,.25);}}
            case HALO_ECLIPSE->{
                if(a%2==0){
                    int[] positions=new int[24];
                    for(int i=0;i<6;i++)writePosition(positions,i,i,c.aim.add(Math.cos(i*Math.PI/3)*9,0,Math.sin(i*Math.PI/3)*9));
                    boss.haloPositions(positions);
                }
                if(a%11==0&&a<66){int i=a/11;double angle=i*Math.PI/3;Vec3 start=c.aim.add(Math.cos(angle)*9,0,Math.sin(angle)*9);
                    Vec3 end=c.aim.add(-Math.cos(angle)*9,0,-Math.sin(angle)*9);ray(w,c,start,end,20,.85,i%2==1,i%2==0,9);}
            }
            case HALO_GRID->{
                if(a%2==0){
                    int[] positions=new int[24];
                    for(int i=0;i<6;i++)writePosition(positions,i,i,c.aim.add(-10+4*i,10.1,-10+a*.2));
                    boss.haloPositions(positions);
                }
                if(a%5==0&&a<=100){for(int i=0;i<6;i++){Vec3 p=c.aim.add(-10+4*i,-.9,-10+a*.2);line(w,p,p.add(0,11,0),i%2==0?LIGHT:DARK,12);
                    for(Player player:players(w))if(player.position().subtract(p).horizontalDistanceSqr()<1.25*1.25&&Math.abs(player.getY()-p.y)<10&&visible(w,p.add(0,1,0),player))hit(c,player,18,15,i%2==1,i%2==0,.05);}}
            }
            case HALO_ULTIMATE->{
                if(a<40&&a%4==0){ring(w,c.aim,Math.max(3,18-a*.32),DARK,42);pull(w,c.aim,18,.095);}
                if(a==40){ring(w,c.aim,18,LIGHT,60);area(w,c,c.aim,18,40,1,false,true,.35);}
            }
            case BEACON_DARK->{
                if(a==0)boss.opticalMode(1);
                if(a%15==0)for(Player p:players(w))effect(p,true,45);
                if(a%30==0){c.ball=target.position();ring(w,c.ball.add(0,.1,0),4,WARN,25);}
                if(a%30==12&&c.ball!=null){ring(w,c.ball,4,DARK,25);area(w,c,c.ball,4,14,20,true,false,0);}
                else if(a%30<12&&a%4==0&&c.ball!=null)ring(w,c.ball.add(0,.1,0),4,WARN,16);
            }
            case BEACON_LIGHT,BEACON_POLARITY->{
                boolean dark=s==GuardianSkill.BEACON_POLARITY&&(a/30)%2==1;
                if(a==0||a%30==0)boss.opticalMode(dark?1:2);
                if(a%5==0){
                    Vec3 p=Vec3.atBottomCenterOf(boss.home()).add(0,1.35,0);
                    double theta=(w.getGameTime()%1200)*Math.PI/600;
                    Vec3 end=p.add(Math.cos(theta)*34,0,Math.sin(theta)*34);
                    ray(w,c,p,end,s.damage,1.2,dark,!dark,15);
                }
            }
            default->{}
        }
    }
    private void writePosition(int[] result,int index,int segment,Vec3 world){
        Vec3 d=world.subtract(boss.position());int i=index*4;
        result[i]=segment;result[i+1]=(int)Math.round(d.x*256);result[i+2]=(int)Math.round(d.y*256);result[i+3]=(int)Math.round(d.z*256);
    }
    private void orb(ServerLevel w,Cast c,Vec3 source,int a,boolean dark){
        if(c.exploded)return;
        if(a==0){c.ball=source;c.velocity=c.aim.subtract(source).normalize().scale(dark?.48:.95);}
        if(c.ball==null)return;
        if(!dark||a<20){
            Vec3 next=c.ball.add(c.velocity),end=clip(w,c.ball,next);
            boolean collision=end.distanceToSqr(next)>.01;c.ball=end;
            boolean player=players(w).stream().anyMatch(p->p.position().add(0,1,0).distanceToSqr(c.ball)<1.6*1.6);
            if(!dark&&(collision||player||a>=30)){explode(w,c,false);return;}
            if(dark&&collision)c.velocity=Vec3.ZERO;
        }
        if(a%2==0){w.sendParticles(dark?DARK:LIGHT,c.ball.x,c.ball.y,c.ball.z,8,.35,.35,.35,.02);ring(w,c.ball,1.1,dark?DARK:LIGHT,10);}
        if(dark&&a>=20){if(a%4==0){pull(w,c.ball,10,.12);ring(w,c.ball,6,DARK,24);}if(a>=58)explode(w,c,true);}
    }
    private void explode(ServerLevel w,Cast c,boolean dark){c.exploded=true;ring(w,c.ball,dark?7:5,dark?DARK:LIGHT,40);area(w,c,c.ball,dark?7:5,dark?28:22,1,dark,!dark,.3);}
    private List<Player> players(ServerLevel w){return w.players().stream().filter(boss::eligible).map(p->(Player)p).toList();}
    private Vec3 clip(ServerLevel w,Vec3 start,Vec3 end){
        // Never ask ray tracing to load distant chunks. The encounter radius is bounded.
        Vec3 d=end.subtract(start);int steps=Math.max(1,(int)Math.ceil(d.length()/4));
        for(int i=1;i<=steps;i++)if(!w.hasChunkAt(net.minecraft.core.BlockPos.containing(start.add(d.scale(i/(double)steps)))))return start.add(d.scale((i-1)/(double)steps));
        return w.clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,boss)).getLocation();
    }
    private boolean visible(ServerLevel w,Vec3 start,Player p){Vec3 e=p.position().add(0,p.getBbHeight()*.5,0);return clip(w,start,e).distanceToSqr(e)<.1;}
    private void ray(ServerLevel w,Cast c,Vec3 start,Vec3 end,float damage,double width,boolean dark,boolean blind,int interval){
        end=clip(w,start,end);line(w,start,end,dark?DARK:LIGHT,Math.min(48,(int)(start.distanceTo(end)*2)+1));
        Vec3 d=end.subtract(start);double l=d.lengthSqr();if(l<.01)return;
        for(Player p:players(w)){Vec3 center=p.position().add(0,p.getBbHeight()*.5,0);double f=Math.clamp(center.subtract(start).dot(d)/l,0,1);
            if(center.distanceToSqr(start.add(d.scale(f)))<width*width)hit(c,p,damage,interval,dark,blind,.13);}
    }
    private void area(ServerLevel w,Cast c,Vec3 center,double radius,float damage,int interval,boolean dark,boolean blind,double knock){
        for(Player p:players(w))if(p.position().add(0,.8,0).distanceToSqr(center)<radius*radius&&visible(w,center.add(0,.3,0),p))hit(c,p,damage,interval,dark,blind,knock);
    }
    private void hit(Cast c,Player p,float damage,int interval,boolean dark,boolean blind,double knock){
        int next=c.hits.getOrDefault(p.getUUID(),-1);if(c.tick<next)return;c.hits.put(p.getUUID(),c.tick+Math.max(1,interval));
        if(p.hurt(boss.damageSources().mobAttack(boss),damage)){
            if(dark)effect(p,true,60);else if(blind)effect(p,false,60);
            if(knock>0){Vec3 d=p.position().subtract(boss.position());p.knockback(knock,-d.x,-d.z);}
        }
    }
    private void effect(Player p,boolean dark,int ticks){
        var type=dark?MobEffects.DARKNESS:MobEffects.BLINDNESS;
        var opposite=dark?MobEffects.BLINDNESS:MobEffects.DARKNESS;
        long now=p.level().getGameTime();
        if(now<sightRecovery.getOrDefault(p.getUUID(),0L)||p.hasEffect(opposite)||p.hasEffect(type))return;
        int duration=Math.clamp(ticks,1,80);
        if(p.addEffect(new MobEffectInstance(type,duration,0,false,false,true)))sightRecovery.put(p.getUUID(),now+duration+40);
    }
    private void pull(ServerLevel w,Vec3 center,double radius,double force){
        for(Player p:players(w)){Vec3 d=center.subtract(p.position().add(0,.8,0));if(d.lengthSqr()<radius*radius&&visible(w,center,p)){Vec3 v=d.normalize().scale(force);p.push(v.x,Math.clamp(v.y,-.025,.045),v.z);p.hurtMarked=true;}}
    }
    private static void line(ServerLevel w,Vec3 start,Vec3 end,DustParticleOptions p,int n){
        for(int i=0;i<=n;i++){Vec3 v=start.lerp(end,i/(double)Math.max(1,n));w.sendParticles(p,v.x,v.y,v.z,1,0,0,0,0);}
    }
    private static void ring(ServerLevel w,Vec3 center,double r,DustParticleOptions p,int n){
        for(int i=0;i<n;i++){double a=i*Math.PI*2/n;w.sendParticles(p,center.x+Math.cos(a)*r,center.y,center.z+Math.sin(a)*r,1,0,0,0,0);}
    }
}
