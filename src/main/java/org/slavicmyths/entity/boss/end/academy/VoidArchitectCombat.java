package org.slavicmyths.entity.boss.end.academy;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

final class VoidArchitectCombat {
    private static final DustParticleOptions MOR=new DustParticleOptions(new Vector3f(.52F,.13F,.78F),1.2F),WARN=new DustParticleOptions(new Vector3f(.91F,.63F,1F),.85F);
    private final VoidArchitect b;
    private final EnumMap<VoidArchitectSkill,Long> cooldown=new EnumMap<>(VoidArchitectSkill.class);
    private final Set<UUID> struck=new HashSet<>();
    private final List<Shot> shots=new ArrayList<>();
    private VoidArchitectSkill skill=VoidArchitectSkill.IDLE,last=skill;private int age,delay=12,stanceTime=360;private UUID target;private Vec3 mark=Vec3.ZERO;private boolean parried;
    private record Shot(Vec3 pos,Vec3 velocity,UUID target,int life,float damage,boolean homing,int weapon,boolean left,boolean returning){}
    VoidArchitectCombat(VoidArchitect b){this.b=b;}
    void cancel(){skill=VoidArchitectSkill.IDLE;age=0;delay=12;stanceTime=360;target=null;shots.clear();publishFlight();struck.clear();b.setNoGravity(false);b.getNavigation().stop();b.publish(skill,0);}
    boolean parry(DamageSource s,float a){if(skill!=VoidArchitectSkill.PARRY||age<10||age>30||parried||!(s.getEntity() instanceof Player p)||p.isCreative()||!b.eligible(p)||b.distanceToSqr(p)>36)return false;Vec3 d=p.position().subtract(b.position());Vec3 f=b.getLookAngle();if(d.normalize().dot(f)<.15)return false;parried=true;b.playSound(SoundEvents.SHIELD_BLOCK,1,1);return true;}
    private static Vec3 center(Player p){return p.position().add(0,p.getBbHeight()*.5,0);}
    private Vec3 origin(){return b.position().add(0,1.15,0);}
    private List<? extends Player> players(ServerLevel w){return w.players().stream().filter(b::eligible).toList();}
    private Vec3 clip(ServerLevel w,Vec3 a,Vec3 z){int n=Math.max(1,(int)Math.ceil(a.distanceTo(z)/2));for(int i=0;i<=n;i++)if(!w.hasChunkAt(BlockPos.containing(a.lerp(z,i/(double)n))))return a.lerp(z,Math.max(0,i-1)/(double)n);return w.clip(new ClipContext(a,z,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,b)).getLocation();}
    private boolean visible(ServerLevel w,Vec3 a,Vec3 z){return clip(w,a,z).distanceToSqr(z)<.08;}
    private void dot(ServerLevel w,Vec3 a,boolean warn){if(w.hasChunkAt(BlockPos.containing(a)))w.sendParticles(warn?WARN:MOR,a.x,a.y,a.z,1,0,0,0,0);}
    private void line(ServerLevel w,Vec3 a,Vec3 z,boolean warn){int n=Math.clamp((int)(a.distanceTo(z)*3),1,90);for(int i=0;i<=n;i++)dot(w,a.lerp(z,i/(double)n),warn);}
    private void ring(ServerLevel w,Vec3 a,double r,boolean warn){for(int i=0;i<36;i++){double t=i*Math.PI/18;dot(w,a.add(Math.cos(t)*r,.12,Math.sin(t)*r),warn);}}
    private boolean hit(Player p,float damage,boolean magic,boolean infect){if(!b.eligible(p))return false;boolean ok=p.hurt(magic?b.damageSources().indirectMagic(b,b):b.damageSources().mobAttack(b),damage);if(ok){b.addCharge(3);if(infect)b.infect(p);}return ok;}
    private void melee(ServerLevel w,Player p,double reach,float damage,boolean around,double up){Vec3 a=origin(),f=center(p).subtract(a).normalize();for(Player q:players(w)){Vec3 d=center(q).subtract(a);if(d.lengthSqr()>reach*reach||!around&&d.normalize().dot(f)<.2||!visible(w,a,center(q)))continue;if(hit(q,damage,false,true)&&up>0){q.push(0,up,0);q.hurtMarked=true;}}}
    private void area(ServerLevel w,Vec3 a,double r,float damage,boolean lift){for(Player q:players(w))if(center(q).distanceToSqr(a)<r*r&&visible(w,a,center(q))&&hit(q,damage,true,true)&&lift){q.push(0,.65,0);q.hurtMarked=true;}}
    private void shoot(Player p,float damage,boolean home,double speed){if(shots.size()>=30)return;Vec3 a=origin();shots.add(new Shot(a,center(p).subtract(a).normalize().scale(speed),p.getUUID(),80,damage,home,-1,false,false));}
    private Vec3 anchor(int weapon,boolean left){
        if(weapon==b.stance())return b.position().add(new Vec3(left?.38:-.38,1.05,0).yRot((180-b.yBodyRot)*net.minecraft.util.Mth.DEG_TO_RAD));
        double t=(b.level().getGameTime()%100000)*-.022+weapon*Math.PI/3;
        return b.position().add(new Vec3(-Math.cos(t)*1.78+(left?-.10:.10),1.501-(.70+Math.sin(t)*1.78),.66).yRot((180-b.yBodyRot)*net.minecraft.util.Mth.DEG_TO_RAD));
    }
    private void launchWeapon(Player p,int weapon,boolean left,float damage,double speed){
        if(shots.size()>=30||shots.stream().anyMatch(s->s.weapon==weapon&&s.left==left))return;
        Vec3 a=anchor(weapon,left);
        if(!b.level().hasChunkAt(BlockPos.containing(a)))return;
        shots.add(new Shot(a,center(p).subtract(a).normalize().scale(speed),p.getUUID(),55,damage,false,weapon,left,false));publishFlight();
    }
    private void publishFlight(){CompoundTag root=new CompoundTag();ListTag data=new ListTag();for(Shot s:shots)if(s.weapon>=0){CompoundTag t=new CompoundTag();t.putInt("Weapon",s.weapon);t.putBoolean("Left",s.left);t.putDouble("X",s.pos.x);t.putDouble("Y",s.pos.y);t.putDouble("Z",s.pos.z);t.putDouble("VX",s.velocity.x);t.putDouble("VY",s.velocity.y);t.putDouble("VZ",s.velocity.z);data.add(t);}root.put("Weapons",data);b.publishFlight(root);}
    private void returnWeapon(int i,Shot s,Vec3 at){if(s.weapon<0)shots.remove(i);else shots.set(i,new Shot(at,Vec3.ZERO,s.target,45,0,false,s.weapon,s.left,true));}
    private void projectiles(ServerLevel w){for(int i=shots.size()-1;i>=0;i--){Shot s=shots.get(i);
        if(s.returning){Vec3 d=anchor(s.weapon,s.left).subtract(s.pos);if(s.life<=0||d.length()<1.25){shots.remove(i);continue;}Vec3 step=d.normalize().scale(1.25);shots.set(i,new Shot(s.pos.add(step),step,s.target,s.life-1,0,false,s.weapon,s.left,true));continue;}
        if(s.life<=0){returnWeapon(i,s,s.pos);continue;}Vec3 v=s.velocity;
        if(s.homing&&w.getEntity(s.target) instanceof Player p&&b.eligible(p))v=v.lerp(center(p).subtract(s.pos).normalize().scale(v.length()),.10);
        Vec3 end=s.pos.add(v),stop=clip(w,s.pos,end);Player victim=null;double best=s.pos.distanceToSqr(stop);
        for(Player p:players(w)){var x=p.getBoundingBox().inflate(.2).clip(s.pos,stop);if(x.isPresent()&&s.pos.distanceToSqr(x.get())<=best){best=s.pos.distanceToSqr(x.get());victim=p;stop=x.get();}}
        line(w,s.pos,stop,false);
        if(victim!=null){hit(victim,s.damage,s.weapon<0,true);returnWeapon(i,s,stop);}else if(stop.distanceToSqr(end)>.001)returnWeapon(i,s,stop);else shots.set(i,new Shot(end,v,s.target,s.life-1,s.damage,s.homing,s.weapon,s.left,false));
        }publishFlight();}
    private void begin(ServerLevel w,Player p,VoidArchitectSkill s){skill=s;age=0;target=p.getUUID();mark=center(p);struck.clear();parried=false;b.publish(s,0);b.getNavigation().stop();b.playSound(s.major()?SoundEvents.BEACON_ACTIVATE:SoundEvents.AMETHYST_BLOCK_CHIME,1,s.major()?.6F:1F);if(s.attack())cooldown.put(s,w.getGameTime()+s.cooldown);}
    private void choose(ServerLevel w,Player p){long now=w.getGameTime();double d=b.distanceTo(p);if(b.charge()>=100&&b.consumeCharge()){begin(w,p,VoidArchitectSkill.values()[VoidArchitectSkill.ARSENAL.ordinal()+b.getRandom().nextInt(3)]);return;}
        if(stanceTime<=0){b.switchStance(VoidArchitectSkill.nextStance(b.stance(),b.getRandom().nextInt(5)));stanceTime=300+b.getRandom().nextInt(201);begin(w,p,VoidArchitectSkill.SWITCH);shots.clear();publishFlight();return;}
        var options=new ArrayList<VoidArchitectSkill>();for(var s:VoidArchitectSkill.values())if(s.attack()&&!s.major()&&(s.stance==b.stance()||s.stance==-1)&&d<=s.range&&now>=cooldown.getOrDefault(s,0L)){int weight=s==last?1:s.stance==b.stance()?4:1;for(int i=0;i<weight;i++)options.add(s);}
        if(options.isEmpty()){delay=8;return;}begin(w,p,options.get(b.getRandom().nextInt(options.size())));}
    private void rush(ServerLevel w,Player p,double speed){Vec3 d=center(p).subtract(origin()),step=new Vec3(d.x,0,d.z).normalize().scale(speed);if(b.moveSafe(w,b.position().add(step))){b.setDeltaMovement(step.add(0,b.getDeltaMovement().y,0));b.hasImpulse=true;}}
    private void pulse(ServerLevel w,double r,float damage){Vec3 a=origin();ring(w,b.position(),r,false);for(Player q:players(w))if(Math.abs(q.position().subtract(b.position()).horizontalDistance()-r)<1.2&&Math.abs(center(q).y-a.y)<3&&struck.add(q.getUUID())&&visible(w,a,center(q)))hit(q,damage,true,true);}
    void tick(ServerLevel w,Player p){projectiles(w);if(skill!=VoidArchitectSkill.SWITCH)stanceTime--;if(skill==VoidArchitectSkill.IDLE){if(b.distanceTo(p)>3&&b.inArena(p.position()))b.getNavigation().moveTo(p,1.1);else b.getNavigation().stop();if(--delay<=0)choose(w,p);if(skill==VoidArchitectSkill.IDLE)return;}
        if(skill==VoidArchitectSkill.SWITCH){b.publish(skill,++age);b.getNavigation().stop();if(age>=40)finish();return;}
        Player v=w.getEntity(target) instanceof Player q&&b.eligible(q)?q:null;if(v==null){finish();return;}b.face(v);b.publish(skill,++age);Vec3 a=origin(),z=center(v);
        if(age<16&&age%4==0){if(skill.major()||skill==VoidArchitectSkill.STAFF_TRAP||skill==VoidArchitectSkill.STAFF_RIFT)ring(w,mark.add(0,-.8,0),skill.major()?7:3,true);else line(w,a,a.lerp(z,.25),true);}
        switch(skill){
            case DAGGER_COMBO->{if(age==12||age==19||age==26||age==33)melee(w,v,3.8,7,false,0);}
            case BACKSTAB->{if(age==12){Vec3 back=v.getLookAngle();Vec3 pos=v.position().subtract(new Vec3(back.x,0,back.z).normalize().scale(1.7));b.relocate(w,pos);}if(age==23)melee(w,v,3.6,16,false,0);}
            case DAGGER_THROW->{if(age==16||age==24)launchWeapon(v,0,age==24,10,1.0);}
            case SWORD_SWEEP->{if(age==16||age==28)melee(w,v,4.6,12,true,0);}
            case SWORD_WAVE->{if(age==20)shoot(v,18,false,1.1);}
            case PARRY->{if(age==32&&parried)melee(w,v,5,24,false,.25);}
            case HAMMER_LIFT->{if(age==22)melee(w,v,5.5,24,true,.85);}
            case HAMMER_CRUSH->{if(age==28)melee(w,v,5,28,false,.3);}
            case HAMMER_WAVE->{if(age>=20&&age<49)pulse(w,(age-20)*.65,16);}
            case AXE_SPIN->{if(age==22)melee(w,v,5.5,22,true,.2);}
            case AXE_BREAK->{if(age==22){if(v.distanceToSqr(b)<25&&visible(w,a,z)&&v.isBlocking()){v.getCooldowns().addCooldown(net.minecraft.world.item.Items.SHIELD,80);v.stopUsingItem();}melee(w,v,5,25,false,0);}}
            case AXE_THROW->{if(age==20)launchWeapon(v,3,false,20,.85);}
            case SPEAR_RUSH->{if(age>=12&&age<=25){rush(w,v,.65);if(b.distanceTo(v)<4&&struck.add(v.getUUID()))melee(w,v,4.5,20,false,.15);}}
            case SPEAR_THRUST->{if(age==15||age==25||age==35)melee(w,v,6.5,8,false,0);}
            case SPEAR_THROW->{if(age==22)launchWeapon(v,4,false,22,1.35);}
            case STAFF_BEAM->{if(age>=18&&age<=54&&age%4==2){Vec3 stop=clip(w,a,z);line(w,a,stop,false);if((age-18)%12==0&&stop.distanceToSqr(z)<.08)hit(v,5,true,true);}}
            case STAFF_RIFT->{if(age>=16&&age<=30&&age%4==0)ring(w,mark.add(0,-.7,0),3,true);if(age==34)area(w,mark,3.5,22,false);}
            case STAFF_TRAP->{if(age>=16&&age<40&&age%4==0)ring(w,mark.add(0,-.7,0),3,true);if(age==40)for(Player q:players(w))if(center(q).distanceToSqr(mark)<9&&visible(w,mark,center(q))&&hit(q,14,true,true))q.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,5));}
            case TENTACLES->{if(age>=16&&age<40&&age%4==0&&visible(w,a,z)){line(w,a,z,false);Vec3 pull=a.subtract(z).normalize().scale(.35);v.push(pull.x,Math.clamp(pull.y,-.2,.25),pull.z);v.hurtMarked=true;}if(age==32&&visible(w,a,z)&&b.distanceTo(v)<18)hit(v,14,true,true);}
            case HOMING->{if(age==16||age==24||age==32)shoot(v,8,true,.62);}
            case WINGS->{if(age>=10&&age<=24){Vec3 at=b.position().add(0,.22,0);if(b.moveSafe(w,at)){b.setNoGravity(true);b.setDeltaMovement(0,.22,0);b.hasImpulse=true;}else b.setDeltaMovement(Vec3.ZERO);}if(age==25){b.setDeltaMovement(Vec3.ZERO);shoot(v,14,true,.9);}}
            case ARSENAL->{if(age>=24&&age<=80&&(age-24)%8==0){int i=(age-24)/8;int weapon=new int[]{0,0,1,2,3,4,5,5}[i];if(weapon!=b.stance())launchWeapon(v,weapon,i==1||i==7,12,1.05);}}
            case MOR_STORM->{if(age>=20&&age<=84&&(age-20)%16==0){mark=center(v);ring(w,mark.add(0,-.8,0),3,true);}if(age>=32&&age<=96&&(age-32)%16==0){for(int j=0;j<5;j++)line(w,mark.add(Math.cos(j*1.26)*3,-1,Math.sin(j*1.26)*3),mark.add(0,2,0),false);area(w,mark,3,14,false);}}
            case COLLAPSE->{if(age>=20&&age<75&&age%4==0){ring(w,mark.add(0,-.8,0),7,true);for(Player q:players(w))if(center(q).distanceToSqr(mark)<49&&visible(w,mark,center(q))){Vec3 pull=mark.subtract(center(q)).normalize().scale(.18);q.push(pull.x,0,pull.z);q.hurtMarked=true;}}if(age==80)area(w,mark,5,30,true);}
            default->{}
        }
        if(age>=skill.duration)finish();
    }
    private void finish(){last=skill;skill=VoidArchitectSkill.IDLE;age=0;delay=16;b.setNoGravity(false);b.publish(skill,0);}
}
