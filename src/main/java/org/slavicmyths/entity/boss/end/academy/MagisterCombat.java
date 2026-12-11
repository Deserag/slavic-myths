package org.slavicmyths.entity.boss.end.academy;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
final class MagisterCombat {
    private static final DustParticleOptions WARN=new DustParticleOptions(new Vector3f(1,.55F,.12F),1.2F),VOID=new DustParticleOptions(new Vector3f(.8F,.12F,.9F),1.4F);
    private final Magister b;private final EnumMap<MagisterSkill,Long> cooldown=new EnumMap<>(MagisterSkill.class);
    private MagisterSkill skill=MagisterSkill.NONE,last=MagisterSkill.NONE;private int tick,delay=12;private Vec3 mark,aim;private final long[] wardUntil=new long[4];
    private Vec3 hazard;private long hazardUntil,hazardStart;
    private final List<Bolt> bolts=new ArrayList<>();private record Bolt(Vec3 pos,Vec3 velocity,int life,UUID target){}
    MagisterCombat(Magister b){this.b=b;}
    boolean casting(){return skill!=MagisterSkill.NONE;}
    void cancel(){skill=MagisterSkill.NONE;b.publish(skill,0);delay=12;bolts.clear();hazard=null;}
    private Vec3 origin(){return b.position().add(0,2.4,0);}
    private List<Player> players(ServerLevel w){return w.players().stream().filter(b::eligible).map(p->(Player)p).toList();}
    private Vec3 clip(ServerLevel w,Vec3 a,Vec3 z){Vec3 d=z.subtract(a);int n=Math.max(1,(int)Math.ceil(d.length()/2));for(int i=0;i<=n;i++)if(!w.hasChunkAt(BlockPos.containing(a.add(d.scale(i/(double)n)))))return a.add(d.scale(Math.max(0,i-1)/(double)n));return w.clip(new ClipContext(a,z,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,b)).getLocation();}
    private boolean visible(ServerLevel w,Vec3 a,Player p){Vec3 z=p.position().add(0,p.getBbHeight()*.5,0);return clip(w,a,z).distanceToSqr(z)<.18;}
    private void hit(Player p,float damage,boolean infect){boolean ward=ward((ServerLevel)b.level(),infect?3:b.school());if(p.hurt(skill==MagisterSkill.TENDRILS?b.damageSources().mobAttack(b):b.damageSources().indirectMagic(b,b),damage*(ward?.8F:1F))){if(infect){if(!ward||b.getRandom().nextBoolean())VoidBlight.infect(p);}else switch(b.school()){case 0->p.igniteForSeconds(3);case 1->p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,1));case 2->p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,60,0));default->{if(!ward||b.getRandom().nextBoolean())VoidBlight.infect(p);}}}}
    private boolean ward(ServerLevel w,int school){
        if(w.getGameTime()<wardUntil[school])return true;
        BlockPos at=b.arena().offset(school%2==0?-10:10,0,school<2?-20:12);
        if(!w.hasChunkAt(at))return false;var s=w.getBlockState(at);
        var prop=org.slavicmyths.world.dimensions.end.academy.AcademyMechanismBlock.CHARGE;
        if(!s.is(org.slavicmyths.world.dimensions.end.academy.AcademyBlocks.ACTIVATOR.get())||s.getValue(prop)==0)return false;
        w.setBlock(at,s.setValue(prop,0),3);wardUntil[school]=w.getGameTime()+240;return true;
    }
    private void advanceBolts(ServerLevel w){
        for(int i=bolts.size()-1;i>=0;i--){var shot=bolts.get(i);if(shot.life<=0){bolts.remove(i);continue;}Vec3 v=shot.velocity;
            if(w.getEntity(shot.target) instanceof Player p&&b.eligible(p))v=v.scale(.84).add(target(p).subtract(shot.pos).normalize().scale(.16*v.length())).normalize().scale(.72);
            Vec3 end=shot.pos.add(v),stop=clip(w,shot.pos,end);boolean hit=false;
            for(Player p:players(w))if(p.getBoundingBox().inflate(.35).clip(shot.pos,stop).isPresent()){hit(p,12,false);hit=true;break;}
            w.sendParticles(VOID,stop.x,stop.y,stop.z,3,.08,.08,.08,0);
            if(hit||stop.distanceToSqr(end)>.02)bolts.remove(i);else bolts.set(i,new Bolt(end,v,shot.life-1,shot.target));
        }
    }
    private void point(ServerLevel w,Vec3 p,DustParticleOptions color){w.sendParticles(color,p.x,p.y,p.z,1,0,0,0,0);}
    private void ring(ServerLevel w,Vec3 p,double r,DustParticleOptions c){for(int i=0;i<32;i++){double a=i*Math.PI/16;point(w,p.add(Math.cos(a)*r,.1,Math.sin(a)*r),c);}}
    private void line(ServerLevel w,Vec3 a,Vec3 z,DustParticleOptions c){z=clip(w,a,z);for(int i=0;i<=32;i++)point(w,a.lerp(z,i/32.0),c);}
    private void area(ServerLevel w,Vec3 p,double r,float damage,boolean infect){ring(w,p,r,VOID);for(Player t:players(w))if(t.position().add(0,.8,0).distanceToSqr(p)<=r*r&&visible(w,p.add(0,.5,0),t))hit(t,damage,infect);}
    private void ray(ServerLevel w,Vec3 a,Vec3 z,float damage,double width,boolean infect){z=clip(w,a,z);line(w,a,z,VOID);Vec3 d=z.subtract(a);double l=d.lengthSqr();if(l<.01)return;for(Player p:players(w)){Vec3 c=p.position().add(0,p.getBbHeight()*.5,0);double f=Math.clamp(c.subtract(a).dot(d)/l,0,1);if(c.distanceToSqr(a.add(d.scale(f)))<width*width&&visible(w,a,p))hit(p,damage,infect);}}
    private Vec3 target(Player p){return p.position().add(0,p.getBbHeight()*.5,0);}
    private Vec3 direction(Vec3 a,Vec3 z,double reach){Vec3 d=z.subtract(a);return a.add(d.normalize().scale(reach));}
    void tick(ServerLevel w,Player p){
        advanceBolts(w);
        if(hazard!=null){long now=w.getGameTime();if(now>=hazardUntil)hazard=null;else if((now-hazardStart)%20==0)area(w,hazard,5+Math.min(3,(now-hazardStart)/80),4,true);}
        if(!casting()){
            if(--delay>0)return;var pool=new ArrayList<MagisterSkill>();double dist=Math.sqrt(b.distanceToSqr(p));
            for(var s:MagisterSkill.values())if(s!=MagisterSkill.NONE&&s.phase<=b.phase()&&w.getGameTime()>=cooldown.getOrDefault(s,0L)&&(s!=MagisterSkill.TENDRILS||dist<9)){
                int weight=s==last?1:s.phase==b.phase()?4:2;if(s==MagisterSkill.BOLTS&&dist>12)weight+=4;for(int i=0;i<weight;i++)pool.add(s);}
            if(pool.isEmpty()){delay=5;return;}skill=pool.get(b.getRandom().nextInt(pool.size()));last=skill;tick=0;mark=p.position();aim=target(p);cooldown.put(skill,w.getGameTime()+skill.cooldown);b.playSound(SoundEvents.AMETHYST_BLOCK_CHIME,1.1F,.7F);
        }
        b.publish(skill,++tick);int a=tick-skill.windup;Vec3 o=origin();
        if(a<0&&tick%4==0){if(skill==MagisterSkill.LECTURE){ring(w,Vec3.atBottomCenterOf(b.arena()).add(10,0,0),4,WARN);ring(w,Vec3.atBottomCenterOf(b.arena()).add(-10,0,0),4,WARN);}else if(skill==MagisterSkill.BOLTS||skill==MagisterSkill.BEAM||skill==MagisterSkill.HALO)line(w,o,direction(o,aim,35),WARN);else ring(w,mark,skill.reach>18?5:skill.reach,WARN);}
        if(a==0)b.playSound(SoundEvents.GENERIC_EXPLODE.value(),.8F,.8F);
        if(a>=0)switch(skill){
            case BOLTS -> {if(a<=24&&a%6==0&&bolts.size()<12)bolts.add(new Bolt(o,target(p).subtract(o).normalize().scale(.72),60,p.getUUID()));}
            case BOOKS -> {if(a==0)MagisterProjection.summon(w,b,false);}
            case TRAP -> {if(a==0)area(w,mark,4,28,true);}
            case SCHOOL -> {if(a==0){b.schoolNext();area(w,o,6,16,false);}}
            case TENDRILS -> {if(a==0){Vec3 dir=aim.subtract(o).normalize();for(Player t:players(w)){Vec3 d=target(t).subtract(o);if(d.length()<8&&d.normalize().dot(dir)>.15&&visible(w,o,t)){hit(t,32,true);t.push(dir.x*.5,.2,dir.z*.5);}}ring(w,b.position(),8,VOID);}}
            case REFLECTIONS -> {if(a==0)MagisterProjection.summon(w,b,true);}
            case CORRUPTION -> {if(a==0){hazard=mark;hazardStart=w.getGameTime();hazardUntil=hazardStart+300;area(w,hazard,5,4,true);}}
            case RIFT -> {if(a<16)for(Player t:players(w)){Vec3 d=mark.subtract(t.position());if(d.length()<12&&visible(w,mark.add(0,1,0),t)){Vec3 step=d.normalize().scale(.12);t.push(step.x,step.y*.3,step.z);t.hurtMarked=true;}}if(a==16)area(w,mark,12,40,true);}
            case BEAM -> {if(a%10==0&&a<60)ray(w,o,direction(o,target(p),40),10,1.1,true);}
            case HALO -> {if(a%6==0&&a<48){double q=a*Math.PI/24;Vec3 from=o.add(Math.cos(q)*2,2,Math.sin(q)*2);ray(w,from,direction(from,target(p),35),18,.8,true);}}
            case REWRITE -> {if(a==0)for(Player t:players(w))if(t.distanceToSqr(b)<24*24)t.getPersistentData().putLong("AcademyRewriteUntil",org.slavicmyths.rpg.classes.ClassState.now(t)+160);if(a%20==0&&a<80){area(w,mark.add(Math.cos(a)*3,0,Math.sin(a)*3),5,24,true);for(Player t:players(w))if(t.distanceToSqr(b)<24*24)t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,1));}}
            case LECTURE -> {if(a>=0&&a<45&&a%5==0)ring(w,Vec3.atBottomCenterOf(b.arena()).add(((a/15+1)%2==0?1:-1)*10,0,0),4,WARN);if(a%15==0&&a<60){Vec3 safe=Vec3.atBottomCenterOf(b.arena()).add((a%30==0?1:-1)*10,0,0);ring(w,safe,4,WARN);for(Player t:players(w))if(t.position().distanceToSqr(safe)>16&&visible(w,o,t))hit(t,45,true);}}
            default -> {}
        }
        if(tick>=skill.duration){skill=MagisterSkill.NONE;b.publish(skill,0);delay=b.phase()==3?9:15;}
    }
}
