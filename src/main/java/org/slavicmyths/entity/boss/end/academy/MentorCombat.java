package org.slavicmyths.entity.boss.end.academy;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.slavicmyths.registry.ModEffects;

final class MentorCombat {
    private static final DustParticleOptions WARN=new DustParticleOptions(new Vector3f(1,.66F,.2F),1.2F),MOR=new DustParticleOptions(new Vector3f(.82F,.12F,.9F),1.5F);
    private final Mentor b;private final EnumMap<MentorSkill,Long> cooldown=new EnumMap<>(MentorSkill.class);
    private final Map<UUID,Long> executionCooldown=new HashMap<>();
    private final List<Bolt> bolts=new ArrayList<>();
    private record Bolt(Vec3 at,Vec3 velocity,int life,UUID target,boolean homing,boolean ground,float damage){}
    private MentorSkill skill=MentorSkill.NONE,last=MentorSkill.NONE;private int tick,delay=8,melee,ranged,magic;private long lastParry,livingUntil;
    private Vec3 mark,aim;private UUID victim;private boolean parried,executing,spearHit,maceHit;
    MentorCombat(Mentor b){this.b=b;}
    boolean casting(){return skill!=MentorSkill.NONE;}
    boolean lockFacing(){return casting()&&skill!=MentorSkill.BREATH&&skill!=MentorSkill.WHIRL&&tick>skill.duration*.35F;}
    void cancel(){skill=MentorSkill.NONE;tick=0;delay=12;bolts.clear();livingUntil=0;b.livingBlight(false);b.publish(skill,0);}
    void observe(DamageSource s){if(s.getEntity() instanceof Player p){if(s.getDirectEntity()!=p)ranged=Math.min(20,ranged+2);else if(s.is(net.minecraft.world.damagesource.DamageTypes.MAGIC)||s.is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC))magic=Math.min(20,magic+2);else melee=Math.min(20,melee+2);}}
    boolean parry(DamageSource s){
        if(skill!=MentorSkill.PARRY||tick<skill.duration*.15F||tick>skill.duration*.65F||s.getSourcePosition()==null)return false;
        Vec3 d=s.getSourcePosition().subtract(b.position());if(d.horizontalDistanceSqr()<.01||horizontal(d).dot(forward())<.35)return false;
        parried=true;if(b.level().getGameTime()-lastParry>=8){lastParry=b.level().getGameTime();b.addCharge(10);}b.playSound(SoundEvents.SHIELD_BLOCK,1.2F,.65F);return true;
    }
    private List<Player> players(ServerLevel w){return w.players().stream().filter(b::eligible).map(p->(Player)p).toList();}
    private Vec3 origin(){return b.position().add(0,2.3,0);}
    private static Vec3 center(Player p){return p.position().add(0,p.getBbHeight()*.5,0);}
    private static Vec3 horizontal(Vec3 d){return new Vec3(d.x,0,d.z).normalize();}
    private Vec3 forward(){double a=Math.toRadians(b.getYRot());return new Vec3(-Math.sin(a),0,Math.cos(a));}
    private Vec3 clip(ServerLevel w,Vec3 a,Vec3 z){Vec3 d=z.subtract(a);int n=Math.max(1,(int)Math.ceil(d.length()/2));for(int i=0;i<=n;i++)if(!w.hasChunkAt(BlockPos.containing(a.add(d.scale(i/(double)n)))))return a.add(d.scale(Math.max(0,i-1)/(double)n));return w.clip(new ClipContext(a,z,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,b)).getLocation();}
    private boolean visible(ServerLevel w,Vec3 a,Player p){Vec3 z=center(p);return clip(w,a,z).distanceToSqr(z)<.25;}
    private void particle(ServerLevel w,Vec3 p,DustParticleOptions c){w.sendParticles(c,p.x,p.y,p.z,1,0,0,0,0);}
    private void ring(ServerLevel w,Vec3 at,double r,DustParticleOptions c){for(int i=0;i<36;i++){double a=i*Math.PI/18;particle(w,at.add(Math.cos(a)*r,.12,Math.sin(a)*r),c);}}
    private void line(ServerLevel w,Vec3 a,Vec3 z,DustParticleOptions c){z=clip(w,a,z);for(int i=0;i<=24;i++)particle(w,a.lerp(z,i/24D),c);}
    private boolean hit(Player p,float damage,int weapon,boolean infect,boolean magical){
        if(!b.eligible(p))return false;
        if(b.raging())damage*=1.2F;if(b.form()==4)damage*=1.35F;
        if(weapon==1&&p.isBlocking()){p.stopUsingItem();p.getCooldowns().addCooldown(Items.SHIELD,60);}
        boolean ok=weapon==2&&!magical?b.spearDamage(p,damage):p.hurt(magical?b.damageSources().indirectMagic(b,b):b.damageSources().mobAttack(b),damage);
        if(!ok)return false;
        if(weapon>0)b.addCharge(weapon==1?5:4);
        if(infect||skill==MentorSkill.AWAKENING||b.form()==4)b.infect(p);
        return true;
    }
    private void area(ServerLevel w,Vec3 at,double radius,float damage,int weapon,boolean infection,boolean magical){
        ring(w,at,radius,MOR);for(Player p:players(w))if(center(p).distanceToSqr(at.add(0,1,0))<=radius*radius&&visible(w,at.add(0,.8,0),p)){if(hit(p,damage,weapon,infection,magical)&&weapon==1){Vec3 d=horizontal(p.position().subtract(at));p.push(d.x*.5,.3,d.z*.5);p.hurtMarked=true;}}
    }
    private void arc(ServerLevel w,double reach,float damage,int weapon,boolean infection,double cone){
        Vec3 o=origin(),f=forward();line(w,o,o.add(f.scale(reach)),MOR);
        for(Player p:players(w)){Vec3 d=center(p).subtract(o);if(d.lengthSqr()<=reach*reach&&horizontal(d).dot(f)>=cone&&visible(w,o,p))hit(p,damage,weapon,infection,false);}
    }
    private void wave(ServerLevel w,Vec3 at,double r,double width,float damage,boolean infect){
        ring(w,at,r,MOR);for(Player p:players(w)){Vec3 d=p.position().subtract(at);if(Math.abs(d.y)<3&&Math.abs(d.horizontalDistance()-r)<=width&&visible(w,at.add(0,1,0),p))hit(p,damage,0,infect,true);}
    }
    private void pull(ServerLevel w,Player p,double reach,double strength){
        if(center(p).distanceToSqr(origin())>reach*reach||!visible(w,origin(),p))return;Vec3 d=b.position().subtract(p.position());if(d.lengthSqr()<.01)return;d=d.normalize().scale(strength);p.push(d.x,d.y*.5,d.z);p.hurtMarked=true;line(w,origin(),center(p),MOR);
    }
    private void launch(Player p,boolean homing,boolean ground,float damage,double speed){Vec3 from=origin().add(0,1,0),d=center(p).subtract(from).normalize().scale(speed);if(bolts.size()<24)bolts.add(new Bolt(from,d,55,p.getUUID(),homing,ground,damage));}
    private void advance(ServerLevel w){
        for(int i=bolts.size()-1;i>=0;i--){var s=bolts.get(i);if(s.life<=0){bolts.remove(i);continue;}Vec3 v=s.velocity;
            if(s.homing&&w.getEntity(s.target) instanceof Player p&&b.eligible(p))v=v.scale(.88).add(center(p).subtract(s.at).normalize().scale(v.length()*.12)).normalize().scale(v.length());
            Vec3 end=s.at.add(v),stop=clip(w,s.at,end);boolean struck=false;
            for(Player p:players(w))if(p.getBoundingBox().inflate(.35).clip(s.at,stop).isPresent()){if(hit(p,s.damage,2,true,false)&&s.ground){p.setDeltaMovement(p.getDeltaMovement().x,-1.3,p.getDeltaMovement().z);p.hurtMarked=true;}struck=true;break;}
            line(w,s.at,stop,MOR);if(struck||stop.distanceToSqr(end)>.02)bolts.remove(i);else bolts.set(i,new Bolt(end,v,s.life-1,s.target,s.homing,s.ground,s.damage));
        }
    }
    private boolean at(double q){return tick==Math.max(1,Math.round((float)(skill.duration*q)));}
    private boolean combo(int i,int n){return at((i+.56)/n);}
    private void shift(ServerLevel w,Player p,double strength){Vec3 d=horizontal(p.position().subtract(b.position())).scale(strength);Vec3 home=Vec3.atBottomCenterOf(b.arena()),next=b.position().add(d);if(Math.abs(next.x-home.x)<26&&Math.abs(next.z-home.z)<18&&w.hasChunkAt(BlockPos.containing(next))&&w.noCollision(b,b.getBoundingBox().move(d)))b.move(MoverType.SELF,d);}
    private void begin(ServerLevel w,MentorSkill next,Player p){skill=next;last=next;tick=0;mark=p.position();aim=center(p);victim=p.getUUID();parried=executing=spearHit=maceHit=false;cooldown.put(next,w.getGameTime()+next.cooldown);b.publish(skill,0);b.getNavigation().stop();b.setDeltaMovement(Vec3.ZERO);b.playSound(SoundEvents.AMETHYST_BLOCK_CHIME,1.1F,.65F);}
    private void choose(ServerLevel w,Player p){
        if(b.charge()>=100&&b.consumeCharge()){begin(w,MentorSkill.special(b.phase()),p);return;}
        long now=w.getGameTime();
        if(b.phase()>=2&&now>=cooldown.getOrDefault(MentorSkill.MOR_EXECUTION,0L))for(Player v:players(w)){var infection=v.getEffect(ModEffects.VOID_BLIGHT);if(infection!=null&&infection.getAmplifier()>=4&&now>=executionCooldown.getOrDefault(v.getUUID(),0L)&&center(v).distanceToSqr(origin())<14*14){executionCooldown.put(v.getUUID(),now+600);begin(w,MentorSkill.MOR_EXECUTION,v);return;}}
        double dist=center(p).distanceTo(origin());boolean air=p.getY()>b.getY()+3||p.isFallFlying();
        var pool=new ArrayList<MentorSkill>();for(var s:MentorSkill.values()){
            if(s==MentorSkill.NONE||s.charged()||s==MentorSkill.MOR_EXECUTION||s.phase>b.phase()&&!(s==MentorSkill.THROW&&b.phase()==1&&air)||now<cooldown.getOrDefault(s,0L))continue;
            if(dist>s.reach&&s!=MentorSkill.STUDENTS&&s!=MentorSkill.RAGE)continue;
            int weight=s==last?1:s.phase==b.phase()?4:2;
            if(s==MentorSkill.PARRY)weight+=melee/3;
            if(s==MentorSkill.THROW||s==MentorSkill.ARSENAL||s==MentorSkill.CHAINS)weight+=ranged/4+(air?8:0);
            if(s==MentorSkill.THRUST||s==MentorSkill.LESSON)weight+=magic/4;
            if(s==MentorSkill.SLAM&&p.isBlocking())weight+=7;
            for(int i=0;i<weight;i++)pool.add(s);
        }
        if(pool.isEmpty()){delay=5;return;}begin(w,pool.get(b.getRandom().nextInt(pool.size())),p);
    }
    void tick(ServerLevel w,Player p){
        advance(w);
        b.livingBlight(w.getGameTime()<livingUntil);
        if(b.livingBlight()&&w.getGameTime()%15==0)arc(w,15,18,0,true,-.4);
        if(!casting()){if(--delay<=0)choose(w,p);if(!casting())return;}
        if(w.getGameTime()%40==0){melee=Math.max(0,melee-1);ranged=Math.max(0,ranged-1);magic=Math.max(0,magic-1);}
        int steps=b.raging()&&!skill.charged()&&w.getGameTime()%4==0?2:1;
        for(int step=0;step<steps&&casting();step++){
            b.publish(skill,++tick);float q=tick/(float)skill.duration;
            if(tick%5==1&&q<.45F){if(skill==MentorSkill.THRUST||skill==MentorSkill.THROW||skill==MentorSkill.BREATH)line(w,origin(),aim,WARN);else ring(w,skill==MentorSkill.ROOTS?mark:b.position(),Math.min(12,skill.reach),WARN);}
            Player v=w.getEntity(victim) instanceof Player x&&b.eligible(x)?x:p;
            switch(skill){
                case SLAM->{if(at(.57))area(w,b.position(),7,38,1,false,false);}
                case THRUST->{for(int i=0;i<3;i++){if(at((i+.3)/3))shift(w,p,.55);if(combo(i,3))arc(w,9,22,2,false,.55);}}
                case PARRY->{if(at(.8)&&parried)arc(w,8,42,1,false,.05);}
                case LESSON->{for(int i=0;i<5;i++)if(combo(i,5)){if(i==4)area(w,b.position(),7,36,1,false,false);else arc(w,9,i==2?18:24,i%2==0?2:1,false,.15);}}
                case FISSURE->{if(at(.57)){Vec3 f=forward(),o=b.position();for(int i=-2;i<=2;i++){double a=i*.26;Vec3 d=new Vec3(f.x*Math.cos(a)-f.z*Math.sin(a),0,f.x*Math.sin(a)+f.z*Math.cos(a));for(int n=2;n<=18;n+=2){Vec3 z=o.add(d.scale(n));line(w,z,z.add(0,2,0),MOR);}}for(Player x:players(w)){Vec3 d=x.position().subtract(o);if(d.horizontalDistance()<=18&&Math.abs(d.y)<3&&horizontal(d).dot(f)>.83&&visible(w,origin(),x))hit(x,35,0,true,true);}}}
                case THROW->{if(at(.43))launch(p,false,true,30,1.35);}
                case CHAINS->{if(q>.20&&q<.62&&tick%4==0)for(Player x:players(w))pull(w,x,12,.55);if(at(.42))arc(w,12,15,0,true,.15);if(at(.72))area(w,b.position(),7,40,1,true,false);}
                case STUDENTS->{if(at(.49))MentorSupport.students(w,b);}
                case WHIRL->{if(q>.14&&q<.85){if(tick%5==0)shift(w,p,.22);if(tick%10==0)area(w,b.position(),7,18,1,true,false);}}
                case TITAN->{if(at(.43))shift(w,p,Math.min(4,Math.max(0,b.distanceTo(p)-3)));if(at(.65))area(w,b.position(),4,55,1,true,false);for(int i=0;i<3;i++)if(at(.67+i*.1))wave(w,b.position(),6+i*5,2,25,true);}
                case EXECUTION->{if(combo(0,2)||combo(1,2)){var inf=v.getEffect(ModEffects.VOID_BLIGHT);float d=(combo(0,2)?18:22)*(1+.1F*(inf==null?0:inf.getAmplifier()+1));arc(w,9,d,combo(0,2)?2:1,true,.35);}}
                case ARSENAL->{for(int i=0;i<8;i++)if(at(.42+i*.065))launch(p,true,false,20,.85);}
                case RAGE->{if(at(.2))b.rage(w.getGameTime()+160);for(int i=1;i<4;i++)if(combo(i,4))arc(w,9,24,i%2==0?2:1,true,.15);}
                case FINAL->{for(int i=0;i<12;i++)if(combo(i,12)){if(i%4==2)area(w,b.position(),7,35,1,true,false);else if(i%4==3)launch(p,false,true,22,1.25);else arc(w,9,18+i%3*5,i%2==0?2:1,true,.2);}if(at(.96))area(w,b.position(),14,60,0,true,true);}
                case MORGRAB->{if(q>.27&&q<.67&&tick%4==0)for(Player x:players(w))pull(w,x,12,.7);if(at(.46))arc(w,12,25,0,true,.1);}
                case ROOTS->{if(at(.5))MentorSupport.root(w,b,v);}
                case CORE->{if(at(.48))MentorSupport.core(w,b);}
                case BREATH->{if(q>.30&&q<.95&&tick%10==0)arc(w,18,8,0,true,.70);}
                case LIVING->{if(at(.22))livingUntil=w.getGameTime()+200;for(int i=0;i<3;i++)if(combo(i,3))arc(w,9,18, i%2==0?1:2,true,.15);}
                case AWAKENING->{for(int i=1;i<7;i++)if(combo(i,7))arc(w,9,32*1.25F,i%2==0?1:2,true,.1);}
                case EPICENTER->{for(int i=0;i<5;i++)if(at(.54+i*.085))wave(w,b.position(),(i+1)*4.8,2.2,30,true);}
                case ABSOLUTE->{if(b.form()==4&&tick%20==0)area(w,b.position(),7,10,0,true,true);for(double f:new double[]{.22,.38,.49,.62,.82})if(at(f))arc(w,12,32,1,true,.1);if(at(.95))area(w,b.position(),18,65,0,true,true);}
                case MOR_EXECUTION->{if(!v.getUUID().equals(victim)){executing=spearHit=maceHit=false;break;}if(at(.15)){var inf=v.getEffect(ModEffects.VOID_BLIGHT);executing=inf!=null&&inf.getAmplifier()==4&&center(v).distanceToSqr(origin())<14*14&&visible(w,origin(),v);}if(executing&&q>.15&&q<.44&&tick%4==0)pull(w,v,14,.6);
                    if(at(.31)&&executing){var inf=v.getEffect(ModEffects.VOID_BLIGHT);executing=inf!=null&&inf.getAmplifier()==4&&center(v).distanceToSqr(origin())<9*9&&visible(w,origin(),v);if(executing){spearHit=hit(v,30,2,false,false);if(spearHit){v.push(0,.65,0);v.hurtMarked=true;}}}
                    if(at(.75)&&spearHit&&center(v).distanceToSqr(origin())<9*9&&visible(w,origin(),v))maceHit=hit(v,45,1,false,false);
                    if(at(.9)&&maceHit&&center(v).distanceToSqr(origin())<10*10&&visible(w,origin(),v)&&hit(v,25,0,false,true)){v.removeEffect(ModEffects.VOID_BLIGHT);v.addEffect(new MobEffectInstance(ModEffects.VOID_BLIGHT,400,1));}}
                default->{}
            }
            if(tick>=skill.duration){skill=MentorSkill.NONE;b.publish(skill,0);delay=b.raging()?5:10;}
        }
    }
}
