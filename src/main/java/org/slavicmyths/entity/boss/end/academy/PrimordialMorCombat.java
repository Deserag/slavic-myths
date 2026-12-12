package org.slavicmyths.entity.boss.end.academy;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.ClipContext;
import org.joml.Vector3f;
final class PrimordialMorCombat {
    private static final DustParticleOptions MOR=new DustParticleOptions(new Vector3f(.59F,.16F,.76F),1.4F),WARN=new DustParticleOptions(new Vector3f(.93F,.60F,.99F),1F);
    private final PrimordialMor b;private final EnumMap<PrimordialMorSkill,Long> cooldown=new EnumMap<>(PrimordialMorSkill.class);
    private final List<Zone> zones=new ArrayList<>();private final Set<UUID> struck=new HashSet<>();private final List<UUID> summons=new ArrayList<>();
    private PrimordialMorSkill skill=PrimordialMorSkill.IDLE;private int age,rest=40;private long nextDefend,nextTrail;private Vec3 mark=Vec3.ZERO;private final Vec3[] marks=new Vec3[6];
    private record Zone(Vec3 at,double radius,long end){}
    PrimordialMorCombat(PrimordialMor b){this.b=b;}
    void cancel(ServerLevel w){skill=PrimordialMorSkill.IDLE;age=0;rest=40;nextDefend=w.getGameTime()+40;zones.clear();struck.clear();for(UUID id:summons){var e=w.getEntity(id);if(e!=null)e.discard();}summons.clear();b.publish(skill,0);}
    private static Vec3 center(LivingEntity e){return e.position().add(0,Math.min(e.getBbHeight()*.6,2),0);}
    private Vec3 source(){return b.position().add(0,2,0);}
    private List<LivingEntity> enemies(ServerLevel w){return w.getEntitiesOfClass(LivingEntity.class,b.getBoundingBox().inflate(46,12,46),b::eligible);}
    private boolean visible(ServerLevel w,Vec3 a,Vec3 z){int n=Math.max(1,(int)Math.ceil(a.distanceTo(z)/3));for(int i=0;i<=n;i++)if(!w.hasChunkAt(BlockPos.containing(a.lerp(z,i/(double)n))))return false;return w.clip(new ClipContext(a,z,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,b)).getLocation().distanceToSqr(z)<.1;}
    private void dot(ServerLevel w,Vec3 a,boolean warn){if(b.inHall(a,0)&&w.hasChunkAt(BlockPos.containing(a)))w.sendParticles(warn?WARN:MOR,a.x,a.y,a.z,1,0,0,0,0);}
    private void ring(ServerLevel w,Vec3 a,double r,boolean warn){for(int i=0;i<48;i++){double t=i*Math.PI/24;dot(w,a.add(Math.cos(t)*r,.12,Math.sin(t)*r),warn);}}
    private void line(ServerLevel w,Vec3 a,Vec3 z,boolean warn){int n=Math.clamp((int)(a.distanceTo(z)*3),1,80);for(int i=0;i<=n;i++)dot(w,a.lerp(z,i/(double)n),warn);}
    private boolean hit(LivingEntity e,int d,boolean magic){if(!b.eligible(e))return false;boolean ok=e.hurt(magic?b.damageSources().indirectMagic(b,b):b.damageSources().mobAttack(b),d);if(ok){b.addCharge(2);if(VoidBlight.infect(e))b.addCharge(3);}return ok;}
    private void area(ServerLevel w,Vec3 a,double r,int damage,boolean magic,double lift,boolean once){for(var e:enemies(w))if(center(e).distanceToSqr(a)<r*r&&(!once||!struck.contains(e.getUUID()))&&visible(w,a,center(e))&&hit(e,damage,magic)){if(once)struck.add(e.getUUID());if(lift>0){e.push(0,lift,0);e.hurtMarked=true;}}}
    private void cone(ServerLevel w,LivingEntity t,double range,int damage,boolean magic){Vec3 a=source(),f=center(t).subtract(a).normalize();for(var e:enemies(w)){Vec3 d=center(e).subtract(a);if(d.lengthSqr()<=range*range&&d.normalize().dot(f)>.45&&visible(w,a,center(e)))hit(e,damage,magic);}}
    private Vec3 floor(Vec3 a){return new Vec3(a.x,b.home().y+.12,a.z);}
    private void zone(ServerLevel w,Vec3 a,double r,int duration){a=floor(a);if(!b.inHall(a,0)||zones.size()>=18)return;zones.add(new Zone(a,r,w.getGameTime()+duration));ring(w,a,r,false);}
    private void hazards(ServerLevel w){long now=w.getGameTime();if(now>=nextTrail&&b.getDeltaMovement().horizontalDistanceSqr()>.002){nextTrail=now+50;zone(w,b.position(),3,120);}var victims=enemies(w);for(var it=zones.iterator();it.hasNext();){var z=it.next();if(now>=z.end){it.remove();continue;}if(now%10==0)ring(w,z.at,z.radius,false);}
        if(now%20==0)for(var e:victims){for(var z:zones)if(center(e).distanceToSqr(z.at)<z.radius*z.radius&&visible(w,z.at.add(0,.5,0),center(e))){hit(e,3,true);break;}}
        summons.removeIf(id->{var e=w.getEntity(id);return e==null||!e.isAlive();});}
    private void summon(ServerLevel w,boolean spirits){int n=Math.min(3,6-summons.size());for(int i=0;i<n;i++){for(int k=0;k<8;k++){double a=(i*2.1+k*.78);Vec3 at=floor(b.position().add(Math.cos(a)*7,0,Math.sin(a)*7));if(!b.inHall(at,2)||!w.hasChunkAt(BlockPos.containing(at)))continue;var m=(spirits?MorStudentContent.SPIRIT:MorStudentContent.ZOMBIE).get().create(w);if(m==null)break;m.moveTo(at.x,at.y,at.z,0,0);if(!w.noCollision(m,m.getBoundingBox())||!w.getBlockState(BlockPos.containing(at).below()).isFaceSturdy(w,BlockPos.containing(at).below(),net.minecraft.core.Direction.UP))continue;m.bindSummon(b,500);if(w.addFreshEntity(m)){summons.add(m.getUUID());break;}}}}
    private void begin(ServerLevel w,LivingEntity t,PrimordialMorSkill s){skill=s;age=0;b.beginMajor(s);mark=center(t);for(int i=0;i<6;i++)marks[i]=floor(mark.add(Math.cos(i*Math.PI/3)*4,0,Math.sin(i*Math.PI/3)*4));struck.clear();b.setDeltaMovement(Vec3.ZERO);b.publish(s,0);cooldown.put(s,w.getGameTime()+s.cooldown);b.playSound(s.major()?SoundEvents.WARDEN_ROAR:SoundEvents.RAVAGER_ROAR,1.3F,s.major()?.55F:.7F);}
    private void choose(ServerLevel w,LivingEntity t){int threshold=b.nextThreshold();if(threshold>0){begin(w,t,threshold==50?PrimordialMorSkill.INFECTION:PrimordialMorSkill.SPLIT);return;}double d=b.distanceTo(t);var list=new ArrayList<PrimordialMorSkill>();long now=w.getGameTime();for(var s:PrimordialMorSkill.values()){if(s==PrimordialMorSkill.IDLE||s==PrimordialMorSkill.DEATH||s.major()||now<cooldown.getOrDefault(s,0L))continue;if((s==PrimordialMorSkill.PAW||s==PrimordialMorSkill.CRUSH||s==PrimordialMorSkill.TAIL||s==PrimordialMorSkill.BITES||s==PrimordialMorSkill.GRAB)&&d>12)continue;if((s==PrimordialMorSkill.SPIRITS||s==PrimordialMorSkill.ZOMBIES)&&summons.size()>=6)continue;list.add(s);}if(!list.isEmpty())begin(w,t,list.get(b.getRandom().nextInt(list.size())));else rest=15;}
    void tick(ServerLevel w,LivingEntity t){hazards(w);if(skill==PrimordialMorSkill.IDLE){if(rest>0){rest--;if(!b.inHall(b.position(),7))return;if(rest<20&&b.distanceTo(t)>8)b.step(w,t.position(),.10);else b.setDeltaMovement(Vec3.ZERO);if(!b.half()&&b.charge()>=50||b.charge()>=100)return;if(w.getGameTime()>=nextDefend&&rest>12&&b.distanceTo(t)<6&&visible(w,source(),center(t))){nextDefend=w.getGameTime()+40;area(w,source(),6,8,false,0,false);}return;}if(b.distanceTo(t)>9)b.step(w,t.position(),.12);choose(w,t);return;}
        b.publish(skill,++age);Vec3 a=source(),z=center(t);if(age<=28&&age%5==0){if(skill==PrimordialMorSkill.GROWTH||skill==PrimordialMorSkill.INFECTION||skill==PrimordialMorSkill.SPLIT)for(var m:marks)ring(w,m,3,true);else ring(w,floor(b.position()),skill==PrimordialMorSkill.TAIL?11:8,true);}
        switch(skill){
            case PAW->{if(age==30)cone(w,t,9,20,false);}
            case CRUSH->{if(age==40)area(w,a,8,28,false,.55,false);}
            case TAIL->{if(age==32)area(w,a,11,16,false,.65,false);}
            case BITES->{if(age==30||age==42||age==54){var targets=enemies(w).stream().filter(e->center(e).distanceToSqr(a)<100&&visible(w,a,center(e))).sorted(java.util.Comparator.comparingDouble(b::distanceToSqr)).toList();if(!targets.isEmpty())hit(targets.get(((age-30)/12)%targets.size()),9,false);}}
            case GRAB->{if(age>=25&&age<49&&age%4==0&&visible(w,a,z)&&z.distanceToSqr(a)<144){line(w,a,z,false);Vec3 pull=a.subtract(z).normalize().scale(.30);t.push(pull.x,Math.clamp(pull.y,-.2,.3),pull.z);t.hurtMarked=true;}if(age==52&&z.distanceToSqr(a)<81&&visible(w,a,z))hit(t,22,false);}
            case BREATH->{if(age>=28&&age<=50&&age%4==0)line(w,a,z,false);if(age==36)cone(w,t,28,14,true);}
            case GROWTH->{if(age==35){for(var m:marks){line(w,m,m.add(0,4,0),false);area(w,m.add(0,1,0),3,12,true,.3,true);zone(w,m,2.4,100);}}}
            case SHED->{if(age>=30&&age<=55&&age%5==0){Vec3 p=a.lerp(mark,(age-30)/25D);line(w,p,p.add(0,1.5,0),false);area(w,p,2.5,10,true,0,true);}}
            case RUSH->{if(age>=25&&age<=48){b.step(w,mark,.27);area(w,source(),6,20,false,.3,true);}}
            case SPIRITS,ZOMBIES->{if(age==32)summon(w,skill==PrimordialMorSkill.SPIRITS);}
            case INFECTION->{if(age>=32&&age<=90){double r=(age-32)*.65;if(age%4==0)ring(w,floor(b.position()),r,false);for(var e:enemies(w))if(Math.abs(e.position().subtract(b.position()).horizontalDistance()-r)<1.2&&visible(w,a,center(e))&&struck.add(e.getUUID()))hit(e,16,true);}if(age==45){for(var m:marks)zone(w,m,3,200);summon(w,b.getRandom().nextBoolean());}}
            case SPLIT->{if(age>=35&&age<=115){for(int i=0;i<6;i++){Vec3 f=fragment(b,i,age);if(age%5==0)dot(w,f,false);if(age==55+i*9)area(w,f,3.8,10,true,.15,true);}}}
            default->{}
        }
        if(age>=skill.duration){b.finishMajor(skill);rest=skill.recovery;nextDefend=w.getGameTime()+40;skill=PrimordialMorSkill.IDLE;age=0;b.setDeltaMovement(Vec3.ZERO);b.publish(skill,0);}
    }
    static Vec3 fragment(PrimordialMor b,int i,int age){double spread=Math.sin(Math.PI*Math.clamp((age-25)/105D,0,1))*10,a=i*Math.PI/3+age*.012;return b.position().add(Math.cos(a)*spread,1.5+(i%2),Math.sin(a)*spread);}
}
