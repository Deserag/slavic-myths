package org.slavicmyths.badlands;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.*;
import org.slavicmyths.kalin.KalinParty;
import org.slavicmyths.karachun.NightOwners;
import static org.slavicmyths.badlands.AspidRules.*;
import static org.slavicmyths.badlands.AspidRules.Attack.*;

/**
 * Authoritative server combat implementation. Registry/client integration is deliberately
 * deferred until the approved V2 mesh and multipart transforms can be integrated together.
 */
public final class Aspid extends Monster {
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(Aspid.class,EntityDataSerializers.INT),
        AGE=SynchedEntityData.defineId(Aspid.class,EntityDataSerializers.INT),
        PHASE=SynchedEntityData.defineId(Aspid.class,EntityDataSerializers.INT),
        COOLING=SynchedEntityData.defineId(Aspid.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> HEAT=SynchedEntityData.defineId(Aspid.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> AIR=SynchedEntityData.defineId(Aspid.class,EntityDataSerializers.BOOLEAN);
    private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.aspid","Меднобронный Аспид"),BossEvent.BossBarColor.WHITE,BossEvent.BossBarOverlay.PROGRESS);
    private final Set<UUID> participants=new LinkedHashSet<>();
    private final Map<UUID,Float> dealt=new HashMap<>();
    private final long[] ready=new long[Attack.values().length];
    private Vec3 home,aim=Vec3.ZERO,launch=Vec3.ZERO,landing;
    private int rest=30,airTicks,groundTicks,sequence,landAge;
    private boolean forcedLanding,overheatPending,landingShock;
    public Aspid(EntityType<? extends Aspid> type,Level world){
        super(type,world);setPersistenceRequired();xpReward=300;setHealth(getMaxHealth());
    }
    public static AttributeSupplier.Builder attributes(){
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,BASE_HP)
            .add(Attributes.ARMOR,ARMOR).add(Attributes.ARMOR_TOUGHNESS,TOUGHNESS)
            .add(Attributes.ATTACK_DAMAGE,BASE_DAMAGE).add(Attributes.MOVEMENT_SPEED,.26)
            .add(Attributes.FLYING_SPEED,.75).add(Attributes.FOLLOW_RANGE,96)
            .add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.STEP_HEIGHT,1);
    }
    @Override public float getMaxHealth(){return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
    @Override public double getAttributeValue(Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)?CreatureHealthBalance.uncappedMaximum(getAttribute(a)):super.getAttributeValue(a);}
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor w,DifficultyInstance d,MobSpawnType reason,SpawnGroupData data){
        var result=super.finalizeSpawn(w,d,reason,data);setHealth(getMaxHealth());return result;
    }
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        super.defineSynchedData(b);b.define(ACTION,0);b.define(AGE,0);b.define(PHASE,1);b.define(COOLING,0);b.define(HEAT,0F);b.define(AIR,false);
    }
    public Attack action(){return Attack.values()[Math.clamp(entityData.get(ACTION),0,Attack.values().length-1)];}
    public int age(){return entityData.get(AGE);}
    public int phase(){return entityData.get(PHASE);}
    public float heat(){return entityData.get(HEAT);}
    public int cooling(){return entityData.get(COOLING);}
    public boolean airborne(){return entityData.get(AIR);}
    private void air(boolean a){entityData.set(AIR,a);setNoGravity(a);}
    private void change(Attack a){entityData.set(ACTION,a.ordinal());entityData.set(AGE,0);dealt.clear();}
    private void warm(double delta){entityData.set(HEAT,(float)AspidRules.heat(heat(),delta));if(heat()>=MAX_HEAT)overheatPending=true;}
    private void applyAttributes(){
        getAttribute(Attributes.ARMOR).setBaseValue(armor(phase(),cooling()>0));
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(groundSpeed(phase()));
        getAttribute(Attributes.FLYING_SPEED).setBaseValue(flightSpeed(phase()));
    }
    @Override public boolean removeWhenFarAway(double d){return false;}
    @Override public boolean isPushable(){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource s){return false;}
    @Override public boolean canBeAffected(MobEffectInstance e){return !e.getEffect().equals(MobEffects.POISON)&&super.canBeAffected(e);}
    @Override public boolean isInvulnerableTo(DamageSource s){return s.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)||super.isInvulnerableTo(s);}
    private boolean valid(ServerPlayer p){
        return p!=null&&p.level()==level()&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()
            &&distanceToSqr(p)<=96*96&&(home==null||p.position().distanceToSqr(home)<=112*112)
            &&CombatTargeting.canAttack(this,p,CombatTargeting.Context.AREA);
    }
    private List<ServerPlayer> players(ServerLevel w){return w.players().stream().filter(this::valid).toList();}
    private ServerPlayer owner(ServerLevel w,Entity e){
        if(e instanceof ServerPlayer p)return valid(p)?p:null;
        if(e==null)return null;
        UUID id=KalinParty.owner(e);if(id==null)id=NightOwners.owner(e);
        ServerPlayer p=id==null?null:w.getServer().getPlayerList().getPlayer(id);return valid(p)?p:null;
    }
    @Override public boolean hurt(DamageSource source,float amount){
        if(!isAlive()||amount<=0||!Float.isFinite(amount)||isInvulnerableTo(source))return false;
        if(!(level() instanceof ServerLevel w))return super.hurt(source,amount);
        ServerPlayer p=owner(w,source.getEntity());boolean added=p!=null&&participants.size()<MAX_PLAYERS&&participants.add(p.getUUID());
        float before=getHealth();double old=getMaxHealth();
        if(added){getAttribute(Attributes.MAX_HEALTH).setBaseValue(maximum(participants.size()));setHealth((float)Math.min(getMaxHealth(),before+Math.max(0,getMaxHealth()-old)));}
        boolean hit=super.hurt(source,amount*(cooling()>0?1.25F:1F));
        if(!hit&&added){participants.remove(p.getUUID());getAttribute(Attributes.MAX_HEALTH).setBaseValue(maximum(participants.size()));setHealth(Math.min(before,getMaxHealth()));}
        if(hit&&p!=null&&isAlive()){if(added&&participants.size()==1&&!airborne())groundTicks=0;setTarget(p);}
        return hit;
    }
    private Vec3 fwd(){return Vec3.directionFromRotation(0,getYRot()).multiply(1,0,1).normalize();}
    private static Vec3 flat(Vec3 v){return v.multiply(1,0,1);}
    private void face(Vec3 v){Vec3 d=flat(v.subtract(position()));if(d.lengthSqr()<.001)return;
        setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));yHeadRot=yBodyRot=getYRot();}
    private void stop(){getNavigation().stop();setDeltaMovement(0,airborne()?0:getDeltaMovement().y,0);}
    private boolean los(ServerLevel w,Vec3 at,Vec3 to){return w.clip(new ClipContext(at,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this)).getType()==HitResult.Type.MISS;}
    private boolean line(ServerLevel w,Vec3 at,ServerPlayer p){return los(w,at,p.getEyePosition());}
    private Vec3 head(){return position().add(fwd().scale(1.7)).add(0,1.8,0);}
    // The local proxy follows the V2 fixed-link centreline. Final attack/hitbox sockets must be
    // replaced with the exact shared animated geometry at the renderer integration gate.
    private Vec3 body(double u){
        Vec3 f=fwd(),side=new Vec3(-f.z,0,f.x);
        double length=18, bend=Math.sin(Math.PI*u)*Math.sin(2*Math.PI*u-.45)*(airborne()?1.1:2.4);
        double y=airborne()?Math.sin(Math.PI*u)*2.1:1.0+1.5*Math.exp(-u*u*60);
        if(action()==BODY_WAVE)y+=Math.sin(Math.PI*AspidRules.smooth((age()-16)/40.0))*Math.sin(2*Math.PI*(u-age()/60.0))*1.2;
        return position().subtract(f.scale(length*u)).add(side.scale(bend)).add(0,y,0);
    }
    private Vec3 tail(){return body(1).subtract(fwd().scale(1.5));}
    private boolean loaded(ServerLevel w,AABB a){
        if(a.minY<w.getMinBuildHeight()||a.maxY>=w.getMaxBuildHeight())return false;
        int x0=(int)Math.floor(a.minX)>>4,x1=(int)Math.floor(a.maxX)>>4,z0=(int)Math.floor(a.minZ)>>4,z1=(int)Math.floor(a.maxZ)>>4;
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)if(!w.hasChunkAt(new BlockPos(x<<4,(int)a.minY,z<<4)))return false;
        return true;
    }
    private boolean clear(ServerLevel w,Vec3 d){
        AABB box=getBoundingBox().expandTowards(d);
        if(!loaded(w,box)||!w.noCollision(this,box))return false;
        if(!airborne())return true;
        for(int i=1;i<=9;i++){Vec3 p=body(i/9.0);double r=1.5-i*.10;AABB part=new AABB(p.x-r,p.y-r,p.z-r,p.x+r,p.y+r,p.z+r).expandTowards(d);if(!loaded(w,part)||!w.noCollision(this,part))return false;}
        // Conservative leading wing samples, not final per-plate collision geometry.
        if(action()!=DIVE&&action()!=LAND){Vec3 f=fwd(),side=new Vec3(-f.z,0,f.x);for(int s:new int[]{-1,1})for(int i=1;i<=3;i++){Vec3 p=body(.22).add(side.scale(s*i*3)).add(0,1,0);AABB part=new AABB(p.x-.7,p.y-.5,p.z-.7,p.x+.7,p.y+.5,p.z+.7).expandTowards(d);if(!loaded(w,part)||!w.noCollision(this,part))return false;}}
        return true;
    }
    private boolean fly(ServerLevel w,Vec3 to,double speed){
        Vec3 d=to.subtract(position());if(d.lengthSqr()<.09){stop();return true;}
        Vec3 v=getDeltaMovement().scale(.45).add(d.normalize().scale(Math.min(speed,d.length())*.55));
        if(v.length()>speed)v=v.normalize().scale(speed);
        if(clear(w,v)){setDeltaMovement(v);return true;}
        Vec3 up=new Vec3(0,.35,0);if(getY()<home.y+34&&clear(w,up)){setDeltaMovement(up);return false;}
        stop();return false;
    }
    private Vec3 findLanding(ServerLevel w,Vec3 preferred){
        // Bounded search, loaded columns only. No chunk generation or teleport.
        for(int r:new int[]{0,6,12,20,28})for(int i=0;i<(r==0?1:12);i++){
            double a=i*Math.PI/6;BlockPos at=BlockPos.containing(preferred.x+r*Math.cos(a),getY(),preferred.z+r*Math.sin(a));
            if(!w.hasChunkAt(at))continue;
            BlockPos surface=w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,at);
            if(Math.abs(surface.getY()-home.y)>32||!w.getBlockState(surface.below()).isFaceSturdy(w,surface.below(),Direction.UP)||!w.getFluidState(surface).isEmpty())continue;
            Vec3 v=Vec3.atBottomCenterOf(surface);AABB b=getBoundingBox().move(v.subtract(position()));
            if(loaded(w,b)&&w.noCollision(this,b))return v;
        }
        return null;
    }
    private void beginLand(boolean shock){forcedLanding=true;landingShock=shock;landing=null;landAge=0;change(LAND);}
    private void finishLand(){
        air(false);forcedLanding=false;landing=null;airTicks=0;groundTicks=0;stop();
        if(overheatPending){overheatPending=false;entityData.set(COOLING,OVERHEAT_TICKS);applyAttributes();}
        change(IDLE);rest=20;
    }
    private void land(ServerLevel w,ServerPlayer target){
        landAge++;
        if(landing==null||landAge%80==0)landing=findLanding(w,landAge>160?home:target==null?position():target.position());
        if(landing==null||landAge>320){air(false);setDeltaMovement(0,Math.min(-.12,getDeltaMovement().y),0);if(onGround())finishLand();return;}
        if(flat(landing.subtract(position())).lengthSqr()>2){air(true);fly(w,new Vec3(landing.x,Math.max(getY(),landing.y+4),landing.z),.65);return;}
        if(getY()>landing.y+.6){air(true);Vec3 down=new Vec3(0,-Math.min(.4,getY()-landing.y),0);if(clear(w,down))setDeltaMovement(down);else{air(false);setDeltaMovement(0,-.12,0);}return;}
        air(false);if(onGround()||Math.abs(getY()-landing.y)<.2){
            if(landingShock&&!overheatPending)area(w,landing,10,3,LAND.damage,LAND.cap,1.2);
            finishLand();
        }
    }
    private void ring(ServerLevel w,Vec3 at,double r){
        for(int i=0;i<24;i++){double a=i*Math.PI/12;w.sendParticles(ParticleTypes.CLOUD,at.x+Math.cos(a)*r,at.y+.18,at.z+Math.sin(a)*r,1,0,0,0,0);}
    }
    private void sparks(ServerLevel w,Vec3 at,int count){w.sendParticles(ParticleTypes.CRIT,at.x,at.y,at.z,count,.35,.35,.35,.05);}
    private void trail(ServerLevel w,Vec3 a,Vec3 b){for(int i=0;i<=12;i++){Vec3 p=a.lerp(b,i/12.0);sparks(w,p,2);}}
    private void hit(ServerPlayer p,Vec3 from,float raw,float cap,double kb){
        if(!valid(p)||raw<=0)return;float factor=damageMultiplier(phase(),action());
        float actual=remainingDamage(raw*factor,dealt.getOrDefault(p.getUUID(),0F),cap*factor);
        if(actual<=0)return;
        if(p.hurt(damageSources().mobAttack(this),actual)){
            dealt.merge(p.getUUID(),actual,Float::sum);
            if(kb>0&&CombatTargeting.canControl(this,p))p.knockback(kb,from.x-p.getX(),from.z-p.getZ());
        }
    }
    private void area(ServerLevel w,Vec3 at,double radius,double height,float damage,float cap,double kb){
        for(var p:players(w))if(flat(p.position().subtract(at)).lengthSqr()<=radius*radius&&Math.abs(p.getY()-at.y)<=height&&line(w,at.add(0,.7,0),p))hit(p,at,damage,cap,kb);
    }
    private void cone(ServerLevel w,Vec3 from,Vec3 direction,double range,double dot,float damage,float cap){
        for(var p:players(w)){Vec3 d=p.getEyePosition().subtract(from);if(d.lengthSqr()<=range*range&&direction.dot(d.normalize())>=dot&&line(w,from,p)){
            hit(p,from,damage,cap,.1);p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,40,0));
        }}
    }
    private void blade(ServerLevel w,Vec3 from,Vec3 to,float damage,float cap){
        Vec3 d=to.subtract(from);if(d.length()>36)to=from.add(d.normalize().scale(36));trail(w,from,to);
        Vec3 v=to.subtract(from);double l=v.lengthSqr();if(l<.01)return;
        for(var p:players(w)){Vec3 q=p.getEyePosition().subtract(from);double t=Math.clamp(q.dot(v)/l,0,1);Vec3 closest=from.add(v.scale(t));
            if(closest.distanceToSqr(p.getEyePosition())<=1.5&&line(w,from,p))hit(p,from,damage,cap,.25);
        }
    }
    private void begin(Attack a,ServerPlayer p){
        aim=p.position();launch=position();if(!airborne())face(aim);change(a);stop();
        ready[a.ordinal()]=level().getGameTime()+a.cooldown;warm(a.heat);
        playSound(SoundEvents.IRON_GOLEM_ATTACK,1.6F,.65F);
        if(a==LAND){forcedLanding=true;landingShock=true;landing=null;landAge=0;}
    }
    private Attack choose(ServerPlayer p){
        Attack[] choices=airborne()?new Attack[]{DIVE,WING_PASS,SKY_WHIP,COPPER_DUST,BLADE_RAIN,VORTEX,ULTIMATE,LAND}:
            new Attack[]{BITE,TAIL,BODY_WAVE,SLAM,COILS,COPPER_DUST,TAKEOFF};
        double d=flat(p.position().subtract(position())).length();
        for(int i=0;i<choices.length;i++){Attack a=choices[Math.floorMod(sequence+i,choices.length)];
            if(!a.allowed(phase(),airborne(),cooling()>0)||ready[a.ordinal()]>level().getGameTime())continue;
            if(a==COILS&&phase()==2||a==TAKEOFF&&groundTicks<minGround(phase())||a==ULTIMATE&&heat()>75||a==LAND&&airTicks<100)continue;
            double range=switch(a){case BITE->7;case TAIL,SLAM,BODY_WAVE->30;case COILS->14;case COPPER_DUST->18;case TAKEOFF,LAND->96;default->48;};
            if(d>range)continue;if(a==TAIL&&flat(p.position().subtract(tail())).length()>15)continue;
            sequence+=i+1;return a;
        }
        return IDLE;
    }
    private void tickAttack(ServerLevel w,ServerPlayer p){
        Attack a=action();int n=age();
        if(a==LAND){land(w,p);return;}
        if(a==TRANSITION){stop();if(n>=a.duration){change(IDLE);rest=20;}return;}
        if(a==TAKEOFF){
            if(n<20&&n%5==0)ring(w,position(),8);
            if(n==20){area(w,position(),8,4,a.damage,a.cap,1.2);air(true);airTicks=0;}
            if(n>=20)fly(w,launch.add(0,10,0),.55);
        }else if(a==BITE){
            if(n<16)face(aim);if(n==16)area(w,head().add(fwd().scale(2)),4,4,a.damage,a.cap,.5);
        }else if(a==TAIL||a==SLAM){
            if(n<28&&n%5==0)ring(w,tail(),a==TAIL?11:12);
            if(a==TAIL&&n==28)area(w,tail(),11,3,a.damage,a.cap,1.6);
            if(a==SLAM&&n>=35&&n<=58){double r=(n-34)*.5;ring(w,tail(),r);
                for(var t:players(w))if(t.onGround()&&Math.abs(t.getY()-tail().y)<3&&Math.abs(flat(t.position().subtract(tail())).length()-r)<1.25&&line(w,tail(),t))hit(t,tail(),a.damage,a.cap,1.4);}
        }else if(a==BODY_WAVE){
            if(n>=10&&n<=50){double u=Math.clamp((n-10)/40.0,0,1);Vec3 at=body(u);sparks(w,at,6);if(n>=20)area(w,at,3.8,3,a.damage,a.cap,1);}
        }else if(a==COILS){
            if(n%5==0)ring(w,aim,9);
            if(n>=40&&n<=100&&n%20==0)for(var t:players(w)){Vec3 d=flat(t.position().subtract(aim));if(d.lengthSqr()<=81&&d.normalize().dot(fwd())<.65&&Math.abs(t.getY()-aim.y)<3&&line(w,aim.add(0,1,0),t))hit(t,aim,a.damage,a.cap,0);}
        }else if(a==DIVE){
            if(n<25){if(n%5==0)ring(w,aim,6);fly(w,launch.add(0,2,0),.35);}
            else{face(aim);fly(w,aim.add(0,1.2,0),1.4);if(position().distanceToSqr(aim.add(0,1,0))<49)area(w,aim,6,3,a.damage,a.cap,1.6);}
            if(n>=70||position().distanceToSqr(aim)<5){beginLand(false);return;}
        }else if(a==WING_PASS){
            if(n<20){if(n%5==0){Vec3 d=flat(aim.subtract(launch)).normalize();trail(w,aim.subtract(d.scale(15)),aim.add(d.scale(15)));}fly(w,launch,.25);}
            else{Vec3 d=flat(aim.subtract(launch)).normalize();if(d.lengthSqr()<.01)d=fwd();Vec3 dest=aim.add(d.scale(15)).add(0,2.4,0);face(dest);fly(w,dest,flightSpeed(phase()));
                Vec3 f=fwd(),s=new Vec3(-f.z,0,f.x);for(int sign:new int[]{-1,1})for(int k=1;k<=4;k++)area(w,body(.22).add(s.scale(sign*k*2.7)),2.5,2.2,a.damage,a.cap,1.0);}
        }else if(a==SKY_WHIP){
            if(n<30&&n%5==0)ring(w,aim,14);
            if(n>=30&&n<=45){Vec3 at=tail();sparks(w,at,8);area(w,at,14,6,a.damage,a.cap,1.1);}
        }else if(a==COPPER_DUST){
            Vec3 at=head(),d=aim.add(0,1,0).subtract(at).normalize();
            if(n<25){if(n%5==0)sparks(w,at,8);}else if(n>=25&&n<85&&n%10==5){trail(w,at,at.add(d.scale(18)));cone(w,at,d,18,.84,a.damage,a.cap);}
        }else if(a==BLADE_RAIN){
            if(n<20&&n%5==0)ring(w,aim,5);
            if(n>=20&&n<=44&&n%8==4){Vec3 f=fwd(),s=new Vec3(-f.z,0,f.x);for(int sign:new int[]{-1,1})blade(w,body(.22).add(s.scale(sign*6)),aim.add(s.scale(sign*(n-28)*.18)).add(0,1,0),a.damage,a.cap);}
        }else if(a==VORTEX){
            if(n%5==0)ring(w,aim,14);
            if(n>=20&&n%20==0)for(var t:players(w)){Vec3 d=aim.subtract(t.position());if(flat(d).lengthSqr()<=196&&Math.abs(d.y)<5&&line(w,aim.add(0,1,0),t)){
                hit(t,aim,a.damage,a.cap,0);if(CombatTargeting.canControl(this,t)){Vec3 push=flat(d).normalize().scale(.34);t.push(push.x,.04,push.z);}}}
        }else if(a==ULTIMATE){
            if(n<60){if(n%5==0)ring(w,aim,24);fly(w,aim.add(0,16,0),.6);}
            else if(n<140){if(n%20==0){for(int i=0;i<8;i++){double angle=i*Math.PI/4+n*.03;Vec3 at=aim.add(Math.cos(angle)*12,0,Math.sin(angle)*12);ring(w,at,3);}}if(n%20==10){for(int i=0;i<8;i++){double angle=i*Math.PI/4+(n-10)*.03;Vec3 at=aim.add(Math.cos(angle)*12,0,Math.sin(angle)*12);trail(w,at.add(0,12,0),at);area(w,at,3,4,10,20,.25);}}}
            else if(n<180){if(n==140)dealt.clear();face(aim);fly(w,aim.add(0,1,0),1.4);if(position().distanceToSqr(aim)<36)area(w,aim,6,4,40,40,1.5);}
            else if(n<220){if(n==180)dealt.clear();stop();for(int i=0;i<3;i++){double r=(n-180-i*10)*1.2;if(r>0&&r<=24){ring(w,aim,r);for(var t:players(w))if(t.onGround()&&Math.abs(t.getY()-aim.y)<3&&Math.abs(flat(t.position().subtract(aim)).length()-r)<1.3&&line(w,aim.add(0,1,0),t))hit(t,aim,10,20,1.2);}}}
            else{warm(100);beginLand(false);return;}
        }
        if(n>=a.duration){if(a==DIVE||a==ULTIMATE){if(a==ULTIMATE)warm(100);beginLand(false);}else{change(IDLE);rest=phase()==3?14:24;}}
    }
    private void updateBar(ServerLevel w){
        bar.setProgress(Math.clamp(getHealth()/getMaxHealth(),0,1));
        for(var p:new ArrayList<>(bar.getPlayers()))if(!valid(p))bar.removePlayer(p);
        for(var p:players(w))if(!bar.getPlayers().contains(p))bar.addPlayer(p);
    }
    @Override public void tick(){
        super.tick();if(!(level() instanceof ServerLevel w)||!isAlive())return;
        if(home==null)home=position();updateBar(w);
        entityData.set(AGE,age()+1);
        int next=AspidRules.phase(getHealth(),getMaxHealth(),phase());
        if(next>phase()){entityData.set(PHASE,next);applyAttributes();if(!airborne()&&action()!=LAND){change(TRANSITION);stop();}}
        ServerPlayer p=getTarget() instanceof ServerPlayer t&&valid(t)?t:players(w).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if(p!=null)setTarget(p);else setTarget(null);
        if(airborne()){airTicks++;if(action()!=ULTIMATE)warm(.1);}
        else{groundTicks++;if(cooling()>0){entityData.set(COOLING,cooling()-1);if(cooling()==0){entityData.set(HEAT,(float)RESET_HEAT);applyAttributes();}}else if(!overheatPending)warm(-.2);}
        if(action()==LAND){land(w,p);return;}
        if(overheatPending&&action()!=ULTIMATE&&action()!=DIVE){
            if(airborne()){beginLand(false);return;}
            if(cooling()==0){overheatPending=false;entityData.set(COOLING,OVERHEAT_TICKS);applyAttributes();change(IDLE);rest=10;}
        }
        if(airborne()&&airTicks>=maxFlight(phase())&&action()!=ULTIMATE&&action()!=DIVE){beginLand(false);return;}
        if(p==null){if(airborne())beginLand(false);else{stop();change(IDLE);}return;}
        if(action()!=IDLE){tickAttack(w,p);return;}
        if(rest>0)rest--;else{Attack a=choose(p);if(a!=IDLE){begin(a,p);return;}rest=8;}
        if(airborne()){
            double a=(tickCount+getId()*11)*.035;Vec3 desired=p.position().add(Math.cos(a)*16,Math.clamp(home.y+14-p.getY(),8,26),Math.sin(a)*16);
            face(desired);fly(w,desired,flightSpeed(phase()));
        }else if(cooling()==0&&flat(p.position().subtract(position())).lengthSqr()>36){face(p.position());if(tickCount%10==0)getNavigation().moveTo(p,1);}
        else stop();
    }
    @Override public void die(DamageSource source){bar.removeAllPlayers();air(false);getNavigation().stop();change(DEATH);super.die(source);}
    @Override protected void tickDeath(){entityData.set(AGE,Math.min(DEATH.duration,age()+1));deathTime++;if(deathTime>=DEATH.duration&&!level().isClientSide){level().broadcastEntityEvent(this,(byte)60);remove(RemovalReason.KILLED);}}
    @Override public void addAdditionalSaveData(CompoundTag n){
        super.addAdditionalSaveData(n);n.putInt("AspidPhase",phase());n.putFloat("AspidHeat",heat());n.putInt("AspidCooling",cooling());n.putBoolean("AspidAir",airborne());n.putBoolean("AspidOverheat",overheatPending);n.putInt("AspidAirTicks",airTicks);n.putInt("AspidGroundTicks",groundTicks);
        n.putLongArray("AspidReady",ready);ListTag list=new ListTag();for(UUID id:participants){CompoundTag t=new CompoundTag();t.putUUID("Id",id);list.add(t);}n.put("AspidPlayers",list);
        if(home!=null){n.putDouble("AspidHomeX",home.x);n.putDouble("AspidHomeY",home.y);n.putDouble("AspidHomeZ",home.z);}
    }
    @Override public void readAdditionalSaveData(CompoundTag n){
        super.readAdditionalSaveData(n);participants.clear();for(var v:n.getList("AspidPlayers",10)){CompoundTag t=(CompoundTag)v;if(t.hasUUID("Id")&&participants.size()<MAX_PLAYERS)participants.add(t.getUUID("Id"));}
        float hp=getHealth();getAttribute(Attributes.MAX_HEALTH).setBaseValue(maximum(participants.size()));setHealth(Math.min(hp,getMaxHealth()));
        entityData.set(PHASE,AspidRules.phase(getHealth(),getMaxHealth(),n.getInt("AspidPhase")));
        entityData.set(HEAT,(float)AspidRules.heat(n.getFloat("AspidHeat"),0));entityData.set(COOLING,Math.clamp(n.getInt("AspidCooling"),0,OVERHEAT_TICKS));overheatPending=n.getBoolean("AspidOverheat");
        airTicks=Math.clamp(n.getInt("AspidAirTicks"),0,600);groundTicks=Math.clamp(n.getInt("AspidGroundTicks"),0,600);
        long[] cd=n.getLongArray("AspidReady");System.arraycopy(cd,0,ready,0,Math.min(cd.length,ready.length));
        if(n.contains("AspidHomeX"))home=new Vec3(n.getDouble("AspidHomeX"),n.getDouble("AspidHomeY"),n.getDouble("AspidHomeZ"));
        air(n.getBoolean("AspidAir"));applyAttributes();change(IDLE);if(airborne())beginLand(false);rest=30;
    }
}
