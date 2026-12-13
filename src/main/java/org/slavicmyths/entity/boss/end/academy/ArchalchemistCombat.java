package org.slavicmyths.entity.boss.end.academy;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import org.joml.Vector3f;

final class ArchalchemistCombat {
    private final Archalchemist b;
    private ArchalchemistSkill skill=ArchalchemistSkill.IDLE,last=skill;
    private int age,delay=15;
    private UUID target;
    private long nextBuff,nextSummon;
    private final List<Shot> shots=new ArrayList<>();
    private final List<Zone> zones=new ArrayList<>();
    private final Map<UUID,Long> minions=new HashMap<>();
    private final Set<UUID> struck=new HashSet<>();
    private record Shot(Vec3 at,Vec3 v,ArchalchemistSkill kind,int life){}
    private record Zone(Vec3 at,ArchalchemistSkill kind,double radius,long end){}
    ArchalchemistCombat(Archalchemist b){this.b=b;}
    boolean isMinion(Entity e){return e!=null&&minions.containsKey(e.getUUID());}
    void cancel(ServerLevel w){skill=ArchalchemistSkill.IDLE;age=0;delay=15;target=null;shots.clear();zones.clear();struck.clear();for(UUID id:minions.keySet()){Entity e=w.getEntity(id);if(e!=null)e.discard();}minions.clear();}
    private List<? extends Player> players(ServerLevel w){return w.players().stream().filter(b::eligible).toList();}
    static Vec3 center(LivingEntity p){return p.position().add(0,p.getBbHeight()*.5,0);}
    private static boolean loaded(ServerLevel w,Vec3 v){BlockPos p=BlockPos.containing(v);return w.hasChunkAt(p)&&!w.isOutsideBuildHeight(p);}
    private Vec3 clip(ServerLevel w,Vec3 a,Vec3 z){Vec3 d=z.subtract(a);int n=Math.max(1,(int)Math.ceil(d.length()/2));for(int i=0;i<=n;i++)if(!loaded(w,a.add(d.scale(i/(double)n))))return a.add(d.scale(Math.max(0,i-1)/(double)n));return w.clip(new ClipContext(a,z,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,b)).getLocation();}
    private boolean visible(ServerLevel w,Vec3 at,LivingEntity p){Vec3 to=center(p);return clip(w,at,to).distanceToSqr(to)<.12;}
    private DustParticleOptions color(ArchalchemistSkill kind){Vector3f c=switch(kind){case MOR->new Vector3f(.76F,.25F,.98F);case SLOW->new Vector3f(.35F,.76F,.93F);case BLAST->new Vector3f(1,.39F,.2F);case HEAL->new Vector3f(1,.52F,.72F);case STRENGTH->new Vector3f(1,.34F,.3F);default->new Vector3f(.55F,.85F,.22F);};return new DustParticleOptions(c,1.25F);}
    private void dust(ServerLevel w,Vec3 at,ArchalchemistSkill kind,int n){if(loaded(w,at))w.sendParticles(color(kind),at.x,at.y,at.z,n,.18,.18,.18,.01);}
    private void ring(ServerLevel w,Vec3 at,double r,ArchalchemistSkill kind){for(int i=0;i<28;i++){double a=i*Math.PI/14;dust(w,at.add(Math.cos(a)*r,.12,Math.sin(a)*r),kind,1);}}
    private boolean hit(Player p,float damage,boolean magic,boolean mor){if(!b.eligible(p))return false;float boost=b.overload()>0?(b.phase()==1?1.2F:b.phase()==2?1.25F:1.3F):1;var strength=b.getEffect(MobEffects.DAMAGE_BOOST);if(strength!=null)boost+=.15F*(strength.getAmplifier()+1);if(!p.hurt(magic?b.damageSources().indirectMagic(b,b):b.damageSources().mobAttack(b),damage*boost))return false;b.addCharge(3);if(mor)b.infect(p);return true;}
    private Vec3 ground(ServerLevel w,Vec3 at){Vec3 a=at.add(0,.25,0),z=a.add(0,-7,0);return clip(w,a,z).add(0,.08,0);}
    private void zone(ServerLevel w,Vec3 at,ArchalchemistSkill kind,double r,int ticks){if(zones.size()>=10||!loaded(w,at))return;zones.add(new Zone(at,kind,r,w.getGameTime()+ticks));ring(w,at,r,kind);}
    private void impact(ServerLevel w,Vec3 at,ArchalchemistSkill kind){
        if(kind==ArchalchemistSkill.THROW){for(Player p:players(w))if(center(p).distanceToSqr(at)<2.25&&visible(w,at,p))hit(p,18,false,true);return;}
        dust(w,at,kind,30);b.playSound(SoundEvents.GLASS_BREAK,1,.85F);
        if(kind==ArchalchemistSkill.BLAST){for(Player p:players(w))if(center(p).distanceToSqr(at)<16&&visible(w,at,p))hit(p,24,true,false);w.sendParticles(ParticleTypes.EXPLOSION,at.x,at.y,at.z,1,0,0,0,0);return;}
        zone(w,ground(w,at),kind,kind==ArchalchemistSkill.HEAL||kind==ArchalchemistSkill.STRENGTH?3.5:3,kind==ArchalchemistSkill.MOR?100:120);
    }
    private Shot aimedShot(Player p,ArchalchemistSkill kind){Vec3 forward=p.position().subtract(b.position());Vec3 h=new Vec3(forward.x,0,forward.z).normalize(),side=new Vec3(h.z,0,-h.x);Vec3 at=b.position().add(0,b.phase()==1?1.45:1.9,0).add(side.scale(-.65)).add(h.scale(.85));
        boolean helpful=kind==ArchalchemistSkill.HEAL||kind==ArchalchemistSkill.STRENGTH;Vec3 to=helpful?b.position().add(h.scale(3)).add(0,.3,0):center(p);double d=at.distanceTo(to);int flight=Math.clamp((int)(d/.85),8,24);
        var aim=ArchalchemistMuzzle.aim(ArchalchemistMuzzle.elbow(b.position(),b.phase(),b.yBodyRot),to,b.phase(),flight,kind==ArchalchemistSkill.THROW?0:.035,h);
        return new Shot(aim.origin(),aim.velocity(),kind,flight+12);
    }
    private void projectiles(ServerLevel w){
        for(int i=shots.size()-1;i>=0;i--){Shot s=shots.get(i);if(s.life<=0){shots.remove(i);continue;}Vec3 end=s.at.add(s.v);if(!loaded(w,end)){shots.remove(i);continue;}Vec3 stop=clip(w,s.at,end);double nearest=s.at.distanceToSqr(stop);Player victim=null;boolean helpful=s.kind==ArchalchemistSkill.HEAL||s.kind==ArchalchemistSkill.STRENGTH;
            if(!helpful)for(Player p:players(w)){var x=p.getBoundingBox().inflate(.2).clip(s.at,stop);if(x.isPresent()&&s.at.distanceToSqr(x.get())<=nearest){nearest=s.at.distanceToSqr(x.get());stop=x.get();victim=p;}}
            if(s.kind==ArchalchemistSkill.THROW)w.sendParticles(new ItemParticleOption(ParticleTypes.ITEM,new ItemStack(Items.IRON_NUGGET)),s.at.x,s.at.y,s.at.z,2,.05,.05,.05,0);
            else{w.sendParticles(new ItemParticleOption(ParticleTypes.ITEM,new ItemStack(Items.GLASS_BOTTLE)),s.at.x,s.at.y,s.at.z,1,0,0,0,0);dust(w,s.at,s.kind,2);}
            if(victim!=null&&s.kind==ArchalchemistSkill.THROW){hit(victim,20,false,true);shots.remove(i);}
            else if(victim!=null||stop.distanceToSqr(end)>.0001||s.life==1){impact(w,stop.distanceToSqr(end)>.0001&&victim==null?stop.subtract(s.v.normalize().scale(.05)):stop,s.kind);shots.remove(i);}
            else shots.set(i,new Shot(end,s.v.add(0,s.kind==ArchalchemistSkill.THROW?0:-.035,0),s.kind,s.life-1));
        }
    }
    private void applyZones(ServerLevel w){long now=w.getGameTime();for(var it=zones.iterator();it.hasNext();){var z=it.next();if(now>=z.end){it.remove();continue;}if(now%5==0){ring(w,z.at,z.radius,z.kind);for(int j=0;j<8;j++){double a=b.getRandom().nextDouble()*Math.PI*2,r=b.getRandom().nextDouble()*z.radius;dust(w,z.at.add(Math.cos(a)*r,b.getRandom().nextDouble()*1.5,Math.sin(a)*r),z.kind,1);}}
            if(now%20!=0)continue;Vec3 at=z.at.add(0,.7,0);
            for(Player p:players(w))if(center(p).distanceToSqr(at)<=z.radius*z.radius&&visible(w,at,p)){switch(z.kind){
                case HEAL->p.heal(3);case STRENGTH->p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,45,0));case SLOW->p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,45,1));case MOR->hit(p,5,true,true);default->{p.addEffect(new MobEffectInstance(MobEffects.POISON,50,1));hit(p,4,true,false);}
            }}
            if(center(b).distanceToSqr(at)<=z.radius*z.radius&&visible(w,at,b)){if(z.kind==ArchalchemistSkill.HEAL){float cap=b.phase()==1?b.getMaxHealth():b.getMaxHealth()*(b.phase()==2?.8F:.5F);if(b.getHealth()<cap)b.heal(Math.min(5,cap-b.getHealth()));}else if(z.kind==ArchalchemistSkill.STRENGTH)b.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,45,0));}
        }}
    private void summon(ServerLevel w,Player p){long now=w.getGameTime();nextSummon=now+300;for(int i=0;i<4&&minions.size()<4;i++){double a=i*Math.PI/2;Vec3 pos=b.position().add(Math.cos(a)*3,0,Math.sin(a)*3);if(!loaded(w,pos)||!b.inArena(pos))continue;var m=EntityType.ENDERMITE.create(w);if(m==null)continue;m.moveTo(pos.x,pos.y,pos.z,0,0);if(!w.noCollision(m,m.getBoundingBox()))continue;m.addTag("slavicmyths_archalchemist_experiment");m.getPersistentData().putUUID("ArchalchemistOwner",b.getUUID());m.getPersistentData().putLong("ArchalchemistExpiry",now+200);m.setTarget(p);if(w.addFreshEntity(m))minions.put(m.getUUID(),now+200);}}
    private void minions(ServerLevel w){long now=w.getGameTime();for(var it=minions.entrySet().iterator();it.hasNext();){var e=it.next();Entity m=w.getEntity(e.getKey());if(m==null||!m.isAlive()||now>=e.getValue()){if(m!=null)m.discard();it.remove();}}}
    private void choose(ServerLevel w,Player p){
        double dist=b.distanceTo(p);long now=w.getGameTime();var rng=b.getRandom();ArchalchemistSkill s;
        if(b.phase()==1||b.phase()==2&&!b.instinct()){
            if(dist<5)s=b.phase()==1?(rng.nextBoolean()?ArchalchemistSkill.GLOVE:ArchalchemistSkill.RETREAT):(rng.nextBoolean()?ArchalchemistSkill.SLASH:ArchalchemistSkill.RETREAT);
            else if(!b.hasLineOfSight(p)){b.approach(w,p,false,1);delay=10;return;}
            else if(b.phase()==1&&now>=nextBuff&&rng.nextInt(20)==0){s=rng.nextBoolean()?ArchalchemistSkill.HEAL:ArchalchemistSkill.STRENGTH;nextBuff=now+360;}
            else if(now>=nextSummon&&rng.nextInt(9)==0)s=ArchalchemistSkill.SUMMON;
            else if(b.phase()==2)s=ArchalchemistSkill.THROW;
            else {ArchalchemistSkill[] a={ArchalchemistSkill.POISON,ArchalchemistSkill.POISON,ArchalchemistSkill.MOR,ArchalchemistSkill.SLOW,ArchalchemistSkill.BLAST};s=a[rng.nextInt(a.length)];}
        }else if(p.getY()>b.getY()+2||p.isFallFlying())s=ArchalchemistSkill.JUMP;
        else if(dist>5)s=rng.nextBoolean()?ArchalchemistSkill.RUSH:ArchalchemistSkill.CHASE;
        else{ArchalchemistSkill[] a=b.phase()==2?new ArchalchemistSkill[]{ArchalchemistSkill.SLASH,ArchalchemistSkill.TAIL,ArchalchemistSkill.GRAB,ArchalchemistSkill.FRENZY,ArchalchemistSkill.UPPERCUT}:new ArchalchemistSkill[]{ArchalchemistSkill.BITE,ArchalchemistSkill.CLAW,ArchalchemistSkill.TAIL,ArchalchemistSkill.GRAB,ArchalchemistSkill.SMASH,ArchalchemistSkill.FRENZY,ArchalchemistSkill.UPPERCUT};s=a[rng.nextInt(a.length)];}
        skill=s;last=s;age=0;target=p.getUUID();struck.clear();b.publish(s,0);b.playSound(SoundEvents.AMETHYST_BLOCK_CHIME,1,.65F);
    }
    private void melee(ServerLevel w,Player target,double reach,float damage,boolean around,double up,boolean pull){
        Vec3 from=center(b);Vec3 direction=target.position().subtract(b.position());Vec3 flat=new Vec3(direction.x,0,direction.z).normalize();
        for(Player p:players(w)){if(struck.contains(p.getUUID()))continue;Vec3 d=center(p).subtract(from);Vec3 horizontal=new Vec3(d.x,0,d.z);if(d.lengthSqr()>reach*reach||!around&&horizontal.lengthSqr()>.01&&horizontal.normalize().dot(flat)<.15||!visible(w,from,p))continue;
            if(hit(p,damage,false,true)){struck.add(p.getUUID());Vec3 push=horizontal.normalize().scale(pull?-.9:.65);p.push(push.x,up,push.z);p.hurtMarked=true;}}
    }
    void tick(ServerLevel w,Player p){
        projectiles(w);applyZones(w);minions(w);
        if(skill==ArchalchemistSkill.IDLE){if(b.phase()==1||b.phase()==2&&!b.instinct()){if(b.distanceTo(p)<8)b.approach(w,p,true,1.15);else if(b.distanceTo(p)>16)b.approach(w,p,false,1);else b.getNavigation().stop();}
            else b.approach(w,p,false,b.phase()==3?1.35:1.15);
            if(--delay<=0)choose(w,p);if(skill==ArchalchemistSkill.IDLE)return;}
        Player v=w.getEntity(target) instanceof Player x&&b.eligible(x)?x:null;if(v==null){skill=ArchalchemistSkill.IDLE;delay=8;b.publish(skill,0);return;}b.face(v);b.publish(skill,++age);
        if(!skill.moving())b.getNavigation().stop();
        if((skill.flask()||skill==ArchalchemistSkill.THROW)&&age<=18){
            var shot=aimedShot(v,skill);
            b.aimBarrel(shot.v(),v.position());
            if(age==18&&shots.size()<12){shots.add(shot);b.playSound(SoundEvents.CROSSBOW_SHOOT,1,.8F);}
        }
        else switch(skill){
            case GLOVE->{if(age<20&&age%5==0)ring(w,b.position(),4,ArchalchemistSkill.POISON);if(age==20)zone(w,b.position(),ArchalchemistSkill.POISON,4,120);}
            case SUMMON->{if(age==25)summon(w,v);}
            case RETREAT->{b.approach(w,v,true,1.4);if(age==10&&b.phase()==1)zone(w,b.position(),ArchalchemistSkill.POISON,2.5,80);}
            case RUSH,CHASE->{if(age<10)b.getNavigation().stop();else{b.approach(w,v,false,skill==ArchalchemistSkill.RUSH?1.85:1.45);melee(w,v,b.phase()==3?4.8:3.6,b.phase()==3?36:24,false,.5,false);}}
            case JUMP->{if(age==10){Vec3 d=center(v).subtract(center(b));Vec3 flat=new Vec3(d.x,0,d.z).normalize();b.getNavigation().stop();b.setDeltaMovement(flat.scale(Math.min(1.1,d.horizontalDistance()*.13)).add(0,Math.clamp(.65+d.y*.12,.65,1.3),0));b.hasImpulse=true;}if(age>=11&&age<=35)melee(w,v,b.phase()==3?5:3.7,b.phase()==3?42:28,true,.7,false);}
            case SLASH->{if(age==13||age==23){struck.clear();melee(w,v,3.8,25,false,.18,false);}}
            case TAIL->{if(age==20)melee(w,v,b.phase()==3?6:5,32,true,.55,false);}
            case BITE->{if(age==14)melee(w,v,4.8,46,false,.25,false);}
            case CLAW->{if(age==15||age==25){struck.clear();melee(w,v,5,32,false,.22,false);}}
            case GRAB->{if(age==15)melee(w,v,b.phase()==3?5:4,24,false,.25,true);if(age==29){struck.clear();melee(w,v,b.phase()==3?5:4,35,false,.75,false);}}
            case SMASH->{if(age==25)melee(w,v,5.2,45,true,.85,false);}
            case FRENZY->{if(age==13||age==25||age==37||age==47){struck.clear();melee(w,v,b.phase()==3?5:3.8,b.phase()==3?26:19,false,.12,false);}}
            case UPPERCUT->{if(age==18)melee(w,v,b.phase()==3?5:4,34,false,1.05,false);}
            default->{}
        }
        if(age>=skill.duration){skill=ArchalchemistSkill.IDLE;age=0;delay=b.overload()>0?6:b.phase()==3?10:18;b.publish(skill,0);}
    }
}
