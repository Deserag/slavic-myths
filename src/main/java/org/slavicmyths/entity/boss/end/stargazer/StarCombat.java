package org.slavicmyths.entity.boss.end.stargazer;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.slavicmyths.combat.MythDamageSources;

/** Native server cast timeline. Marked locations are fixed at windup; all damage remains armor/shield aware. */
final class StarCombat {
    private static final DustParticleOptions WARN=new DustParticleOptions(new Vector3f(1,.55F,.12F),1.25F);
    private static final DustParticleOptions STAR=new DustParticleOptions(new Vector3f(.72F,.27F,1),1.4F);
    private static final DustParticleOptions DARK=new DustParticleOptions(new Vector3f(.26F,.08F,.42F),1.6F);
    private final Stargazer boss;
    private final EnumMap<StarSkill,Long> cooldown=new EnumMap<>(StarSkill.class);
    private Cast cast;
    private int delay=12;
    private StarSkill last=StarSkill.NONE;
    static final class Cast {
        final StarSkill skill;final Vec3 origin,aim;final UUID target;final List<Vec3> marks=new ArrayList<>();
        final Set<UUID> hits=new HashSet<>();final List<Integer> meteorVisuals=new ArrayList<>(),echoVisuals=new ArrayList<>();int tick;Vec3 followAim;
        Cast(StarSkill s,Vec3 origin,Vec3 aim,UUID target){skill=s;this.origin=origin;this.aim=aim;this.target=target;}
    }
    StarCombat(Stargazer boss){this.boss=boss;}
    boolean casting(){return cast!=null;}
    boolean guarding(){return cast!=null&&cast.skill==StarSkill.ORBITS&&cast.tick>=cast.skill.windup+30&&cast.tick<cast.skill.windup+45;}
    Vec3 focus(Player p){return cast==null?p.position():cast.aim;}
    void cancel(){if(cast!=null){cast=null;boss.publish(StarSkill.NONE,0);}delay=12;}
    private StarSkill choose(ServerLevel w,Player p){
        double dist=Math.sqrt(boss.distanceToSqr(p));var pool=new ArrayList<StarSkill>();
        for(var s:StarSkill.values())if(s.allowed(boss.phase(),dist)&&w.getGameTime()>=cooldown.getOrDefault(s,0L)){
            int weight=s==last?1:s.sword?(dist<9?5:dist<20?3:1):(dist>9?5:2);
            if(s==StarSkill.SLASH&&dist<=7)weight+=5;
            if(s==StarSkill.DASH&&dist>10)weight+=4;
            if(s.heavy())weight=Math.max(1,weight/2);
            for(int i=0;i<weight;i++)pool.add(s);
        }
        return pool.isEmpty()?StarSkill.NONE:pool.get(boss.getRandom().nextInt(pool.size()));
    }
    private Vec3 floor(Vec3 p){
        Vec3 h=Vec3.atBottomCenterOf(boss.arena()),d=new Vec3(p.x-h.x,0,p.z-h.z);
        if(d.length()>16)d=d.normalize().scale(16);
        return h.add(d.x,.15,d.z);
    }
    Cast begin(StarSkill s,Player p){
        var c=new Cast(s,boss.position(),p.position().add(0,p.getBbHeight()*.5,0),p.getUUID());
        Vec3 ground=floor(p.position());
        if(s==StarSkill.METEORS){for(int i=0;i<6;i++)c.marks.add(floor(ground.add(Math.cos(i*2.399)*Math.min(i,4),0,Math.sin(i*2.399)*Math.min(i,4))));}
        else if(s==StarSkill.CONSTELLATION||s==StarSkill.PORTAL_CUT||s==StarSkill.ORBITS||s==StarSkill.ECLIPSE){
            int n=s==StarSkill.CONSTELLATION?6:s==StarSkill.ECLIPSE?4:5;for(int i=0;i<n;i++)c.marks.add(floor(ground.add(Math.cos(i*Math.PI*2/n)*9,0,Math.sin(i*Math.PI*2/n)*9)));
        }else if(s==StarSkill.SHIFT){
            Vec3 home=Vec3.atBottomCenterOf(boss.arena());
            for(int i=0;i<3;i++){
                for(int j=0;j<12;j++){double a=(i*5+j)*Math.PI/6;Vec3 candidate=home.add(Math.cos(a)*12,0,Math.sin(a)*12);
                    if(StarArena.safe((ServerLevel)boss.level(),p,candidate,boss.arena())){c.marks.add(candidate);break;}}
            }
            if(c.marks.isEmpty())c.marks.add(ground.add(0,-.15,0));
        }else c.marks.add(ground);
        boss.playSound(SoundEvents.AMETHYST_BLOCK_CHIME,1.2F,s.sword?1.15F:.75F);
        return c;
    }
    void tick(ServerLevel w,Player target){
        if(cast==null){
            if(--delay>0)return;
            var s=choose(w,target);if(s==StarSkill.NONE){delay=5;return;}
            cast=begin(s,target);cooldown.put(s,w.getGameTime()+s.cooldown);last=s;
        }
        var c=cast;advanceCast(w,c);
        if(c.tick>=c.skill.duration){cast=null;boss.publish(StarSkill.NONE,0);delay=boss.phase()==3?5:boss.phase()==2?9:13;}
    }
    void advanceCast(ServerLevel w,Cast c){
        ++c.tick;boss.publish(c.skill,c.tick);
        c.meteorVisuals.clear();c.echoVisuals.clear();
        advance(w,c);
        boss.publishVisuals(c.meteorVisuals.stream().mapToInt(Integer::intValue).toArray(),c.echoVisuals.stream().mapToInt(Integer::intValue).toArray());
    }
    private List<Player> players(ServerLevel w){return w.players().stream().filter(boss::eligible).map(p->(Player)p).toList();}
    private Vec3 source(){return boss.position().add(0,2.4,0);}
    private Vec3 direction(Cast c){Vec3 d=c.aim.subtract(source());return d.lengthSqr()<.001?boss.getLookAngle():d.normalize();}
    private Vec3 clip(ServerLevel w,Vec3 a,Vec3 b){
        Vec3 d=b.subtract(a);int n=Math.max(1,(int)Math.ceil(d.length()/2));
        for(int i=0;i<=n;i++)if(!w.hasChunkAt(BlockPos.containing(a.add(d.scale(i/(double)n)))))return a.add(d.scale(Math.max(0,i-1)/(double)n));
        return w.clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,boss)).getLocation();
    }
    private boolean visible(ServerLevel w,Vec3 a,Player p){Vec3 b=p.position().add(0,p.getBbHeight()*.5,0);return clip(w,a,b).distanceToSqr(b)<.15;}
    private void hit(Cast c,Player p,float damage,boolean rapid){
        if(c.hits.add(p.getUUID()))p.hurt(rapid?MythDamageSources.caused("stargazer_rapid",boss):boss.damageSources().mobAttack(boss),damage);
    }
    private void strike(ServerLevel w,Cast c,float damage,double reach,double angle,boolean rapid){
        c.hits.clear();Vec3 a=source(),dir=direction(c);Vec3 h=new Vec3(dir.x,0,dir.z).normalize();
        for(Player p:players(w)){
            Vec3 d=p.position().add(0,1,0).subtract(a);Vec3 flat=new Vec3(d.x,0,d.z);
            if(d.length()<=reach&&flat.normalize().dot(h)>=Math.cos(Math.toRadians(angle))&&visible(w,a,p))hit(c,p,damage,rapid);
        }
        for(int i=0;i<=20;i++){double theta=Math.atan2(h.z,h.x)+Math.toRadians(-angle+2*angle*i/20);point(w,a.add(Math.cos(theta)*reach*.8,-.4,Math.sin(theta)*reach*.8),STAR);}
    }
    private void ray(ServerLevel w,Cast c,Vec3 a,Vec3 b,float damage,double width,boolean rapid){
        c.hits.clear();b=clip(w,a,b);line(w,a,b,STAR,Math.min(48,(int)(a.distanceTo(b)*2)+1));
        Vec3 d=b.subtract(a);double l=d.lengthSqr();if(l<.01)return;
        for(Player p:players(w)){Vec3 center=p.position().add(0,p.getBbHeight()*.5,0);double f=Math.clamp(center.subtract(a).dot(d)/l,0,1);if(center.distanceToSqr(a.add(d.scale(f)))<width*width&&visible(w,a,p))hit(c,p,damage,rapid);}
    }
    private void area(ServerLevel w,Cast c,Vec3 at,double radius,float damage,boolean rapid){
        c.hits.clear();ring(w,at,radius,STAR,32);
        for(Player p:players(w))if(p.position().add(0,.8,0).distanceToSqr(at)<=radius*radius&&visible(w,at.add(0,.5,0),p))hit(c,p,damage,rapid);
    }
    private void meteor(ServerLevel w,Cast c,Vec3 at,int elapsed,int flight,double radius,float damage){
        if(elapsed<0||elapsed>flight)return;
        double visualRadius=radius>=10?3.5:.65;
        // The rotunda ceiling is 19 blocks above its walking floor. Keep the whole meteor below it.
        Vec3 top=floor(at.add(5,0,-4)).add(0,Math.max(1,Math.min(14,w.getMaxBuildHeight()-at.y-visualRadius-2)),0);
        Vec3 body=top.lerp(at.add(0,visualRadius*.65,0),elapsed/(double)flight);
        if(elapsed<flight){writePoint(c.meteorVisuals,body);c.meteorVisuals.add((int)Math.round(visualRadius*256));}
        if(elapsed%2==0){w.sendParticles(STAR,body.x,body.y,body.z,Math.min(28,(int)(radius*3)),radius*.18,radius*.18,radius*.18,.015);line(w,body,body.add(1,2,-1),STAR,5);}
        if(elapsed==flight){w.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION,at.x,at.y+1,at.z,3,1,.6,1,0);boss.playSound(SoundEvents.AMETHYST_BLOCK_BREAK,1.1F,.7F);area(w,c,at,radius,damage,radius<4);}
    }
    private void lift(ServerLevel w,Cast c,int elapsed){
        if(elapsed!=0)return;
        for(Player p:players(w))if(p.getUUID().equals(c.target)&&p.position().subtract(c.aim).horizontalDistanceSqr()<4*4&&visible(w,source(),p)){
            // Slow falling is installed at the start, so cancellation, phase changes and movement cannot strand the player.
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,135,0,false,true));
            p.addEffect(new MobEffectInstance(MobEffects.LEVITATION,44,2,false,true));
        }
    }
    private void shift(ServerLevel w,Cast c,int slot){
        for(Player p:players(w))if(p.getUUID().equals(c.target)){
            if(slot>=c.marks.size())return;
            Vec3 at=c.marks.get(slot);
            if(!StarArena.safe(w,p,at,boss.arena()))return;
            ring(w,p.position(),1.5,STAR,18);p.teleportTo(at.x,at.y,at.z);
            p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;ring(w,at,1.5,STAR,18);
        }
    }
    private void pull(ServerLevel w,Vec3 at){
        for(Player p:players(w)){Vec3 d=at.subtract(p.position());if(d.horizontalDistanceSqr()<14*14&&visible(w,at.add(0,1,0),p)){
            Vec3 step=new Vec3(d.x,0,d.z).normalize().scale(.095);
            if(StarArena.safe(w,p,p.position().add(step),boss.arena())){p.push(step.x,0,step.z);p.hurtMarked=true;}
        }}
    }
    private void writePoint(List<Integer> out,Vec3 world){
        Vec3 d=world.subtract(boss.position());
        out.add((int)Math.round(d.x*256));out.add((int)Math.round(d.y*256));out.add((int)Math.round(d.z*256));
    }
    private void sat(int slot,Vec3 world){
        Vec3 d=world.subtract(boss.position());boss.publishSatellites(new int[]{slot,(int)Math.round(d.x*256),(int)Math.round(d.y*256),(int)Math.round(d.z*256)});
    }
    private void advance(ServerLevel w,Cast c){
        StarSkill s=c.skill;int t=c.tick,a=t-s.windup;Vec3 at=c.marks.getFirst();
        if(t<=s.windup&&t%4==0){
            switch(s){
                case SLASH,COMBO,DASH -> line(w,source(),clip(w,source(),source().add(direction(c).scale(s==StarSkill.DASH?20:7))),WARN,14);
                case SKY_CUT -> line(w,source(),clip(w,source(),source().add(direction(c).scale(32))),WARN,32);
                case RING_CUT -> ring(w,floor(c.origin),12,WARN,36);
                case GREAT_METEOR,APOCALYPSE -> ring(w,at,14,WARN,42);
                case BLACK_HOLE -> ring(w,at,14,WARN,30);
                case CONSTELLATION -> {for(int i=0;i<c.marks.size();i++){Vec3 start=c.marks.get(i).add(0,1,0);line(w,start,clip(w,start,c.marks.get((i+2)%c.marks.size()).add(0,1,0)),WARN,12);}}
                case PORTAL_CUT -> {for(int i=0;i<3;i++){Vec3 start=c.marks.get(i).add(0,2,0);line(w,start,clip(w,start,start.add(c.aim.subtract(start).normalize().scale(22))),WARN,12);}}
                case ORBITS,ECLIPSE -> c.marks.forEach(p->ring(w,p,2.2,WARN,16));
                case SHIFT -> c.marks.forEach(p->ring(w,p,1.5,WARN,16));
                default -> c.marks.forEach(p->ring(w,p,s==StarSkill.METEORS?2.8:3,WARN,14));
            }
        }
        if(s==StarSkill.GREAT_METEOR||s==StarSkill.APOCALYPSE)meteor(w,c,at,t-(s.windup-38),38,14,65);
        if(a<0)return;
        if(s==StarSkill.BLACK_HOLE)sat(3,at.add(0,2,0));
        if(s==StarSkill.GRAVITY||s==StarSkill.EXECUTION)sat(3,c.aim.add(0,4,0));
        if(s==StarSkill.CONSTELLATION)sat(4,c.marks.getFirst().add(0,4,0));
        if(s==StarSkill.METEORS)sat(1,boss.position().add(0,6,0));
        switch(s){
            case SLASH -> {if(a==0)strike(w,c,22,7,70,false);}
            case COMBO -> {
                if(t==8||t==15||t==26||t==33){boss.playSound(SoundEvents.PLAYER_ATTACK_SWEEP,1.1F,1.25F);strike(w,c,12,7,78,true);}
                else if(t==12||t==23||t==30)line(w,source(),clip(w,source(),source().add(direction(c).scale(7))),WARN,12);
            }
            case SKY_CUT -> {if(a==0)ray(w,c,source(),source().add(direction(c).scale(32)),36,1.5,false);}
            case RING_CUT -> {if(a==0)area(w,c,floor(c.origin),12,26,false);}
            case DASH -> {if(a==0){Vec3 h=new Vec3(c.aim.x-boss.getX(),0,c.aim.z-boss.getZ());double distance=Math.min(20,Math.max(0,h.length()-3));Vec3 dir=h.normalize();Vec3 start=boss.position();
                Vec3 end=start;for(int i=1;i<=Math.ceil(distance);i++){Vec3 q=start.add(dir.scale(Math.min(i,distance)));q=new Vec3(q.x,boss.arena().getY(),q.z);if(!StarArena.safe(w,boss,q,boss.arena()))break;end=q;}boss.teleportTo(end.x,end.y,end.z);boss.setDeltaMovement(Vec3.ZERO);line(w,start.add(0,1,0),end.add(0,1,0),STAR,20);strike(w,c,24,7,75,false);}}
            case METEORS -> {for(int i=0;i<c.marks.size();i++)meteor(w,c,c.marks.get(i),a-i*4,16,2.8,12);}
            case GREAT_METEOR -> {}
            case GRAVITY -> lift(w,c,a);
            case SHIFT -> {
                if(a==0||a==18||a==36)shift(w,c,a/18);
                else if(a==8||a==26){int i=a==8?1:2;if(i<c.marks.size())ring(w,c.marks.get(i),1.5,WARN,24);}
            }
            case BLACK_HOLE -> {if(a<80&&a%4==0){ring(w,at,Math.max(2,14-a*.14),DARK,28);pull(w,at);}if(a==79)area(w,c,at,14,40,false);}
            case CONSTELLATION -> {if(a==0)for(int i=0;i<c.marks.size();i++){Vec3 start=c.marks.get(i).add(0,1,0),end=c.marks.get((i+2)%c.marks.size()).add(0,1,0);ray(w,c,start,end,22,.95,false);}}
            case ECLIPSE -> {
                if(a==0){for(Player p:players(w))p.addEffect(new MobEffectInstance(MobEffects.DARKNESS,80,0,false,false));}
                if(a<72){for(var p:c.marks)if(p.distanceToSqr(boss.position())>4){writePoint(c.echoVisuals,p.add(0,-.15,0));}}
                if(a%12==0&&a<72){for(var p:c.marks)w.sendParticles(DARK,p.x,p.y+2,p.z,10,.5,1,.5,.015);}
                if(a==30){Vec3 dest=c.marks.get(0).add(0,-.15,0);if(StarArena.safe(w,boss,dest,boss.arena()))boss.teleportTo(dest.x,dest.y,dest.z);}
                if(a>=48&&a<60&&a%4==0)line(w,source(),clip(w,source(),source().add(direction(c).scale(9))),WARN,18);
                if(a==60)strike(w,c,24,9,70,false);
            }
            case EXECUTION -> {
                lift(w,c,a);
                if(a==18){for(Player p:players(w))if(p.getUUID().equals(c.target))c.followAim=p.position().add(0,1,0);}
                if(c.followAim!=null&&a>=18&&a<32&&a%3==0)line(w,source(),clip(w,source(),source().add(c.followAim.subtract(source()).normalize().scale(28))),WARN,24);
                if(a==32&&c.followAim!=null)ray(w,c,source(),source().add(c.followAim.subtract(source()).normalize().scale(28)),32,1.4,false);
            }
            case PORTAL_CUT -> {if(a==0||a==10||a==20){int i=a/10;Vec3 start=c.marks.get(i).add(0,2,0);ring(w,start,1.7,STAR,18);ray(w,c,start,start.add(c.aim.subtract(start).normalize().scale(22)),24,1.1,false);}}
            case ORBITS -> {int i=a/16;if(i<5){Vec3 p=c.marks.get(i).add(0,3,0);sat(i,p);if(a%16==0)ring(w,p,3,WARN,18);
                if(i==3&&a%4==0)pull(w,c.marks.get(i));
                if(a%16==10)switch(i){case 0->ray(w,c,p,p.add(c.aim.subtract(p).normalize().scale(22)),20,1.1,false);case 1->area(w,c,c.marks.get(i),5,20,false);case 2->ring(w,source(),4,STAR,24);case 3->{pull(w,c.marks.get(i));area(w,c,c.marks.get(i),4,16,false);}case 4->ray(w,c,p,p.add(c.aim.subtract(p).normalize().scale(28)),20,.85,false);}}}
            case APOCALYPSE -> {
                for(int impact:new int[]{16,28,40}){
                    Vec3 d=direction(c).yRot((float)((impact-28)*.06));
                    if(a>=impact-12&&a<impact&&a%4==0)line(w,source(),clip(w,source(),source().add(d.scale(32))),WARN,24);
                    if(a==impact)ray(w,c,source(),source().add(d.scale(32)),28,1.3,false);
                }
            }
            default -> {}
        }
    }
    private static void point(ServerLevel w,Vec3 p,DustParticleOptions color){w.sendParticles(color,p.x,p.y,p.z,1,0,0,0,0);}
    private static void line(ServerLevel w,Vec3 a,Vec3 b,DustParticleOptions color,int n){for(int i=0;i<=n;i++)point(w,a.lerp(b,i/(double)Math.max(1,n)),color);}
    private static void ring(ServerLevel w,Vec3 p,double r,DustParticleOptions color,int n){for(int i=0;i<n;i++){double a=i*Math.PI*2/n;point(w,p.add(Math.cos(a)*r,.1,Math.sin(a)*r),color);}}
}
