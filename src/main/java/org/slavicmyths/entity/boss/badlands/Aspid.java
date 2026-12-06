package org.slavicmyths.entity.boss.badlands;

import org.slavicmyths.badlands.AspidCombatPose;
import org.slavicmyths.badlands.AspidRules;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;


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
 * Server combat and shared V2 centerline. The client reconstruction is provisional.
 */
public final class Aspid extends Monster {
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(Aspid.class,EntityDataSerializers.INT),
        AGE=SynchedEntityData.defineId(Aspid.class,EntityDataSerializers.INT),
        PHASE=SynchedEntityData.defineId(Aspid.class,EntityDataSerializers.INT),
        COOLING=SynchedEntityData.defineId(Aspid.class,EntityDataSerializers.INT),COIL=SynchedEntityData.defineId(Aspid.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> HEAT=SynchedEntityData.defineId(Aspid.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> AIR=SynchedEntityData.defineId(Aspid.class,EntityDataSerializers.BOOLEAN);
    private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.aspid","Меднобронный Аспид"),BossEvent.BossBarColor.WHITE,BossEvent.BossBarOverlay.PROGRESS);
    private final Set<UUID> participants=new LinkedHashSet<>();
    private final Map<UUID,Float> dealt=new HashMap<>();
    private final long[] ready=new long[Attack.values().length];
    private Vec3 home,aim=Vec3.ZERO,launch=Vec3.ZERO,landing;
    private int rest=30,airTicks,groundTicks,sequence,landAge,coilSign=1;
    private int poseTick=-1,poseAge=-1;private Attack poseAction;private boolean poseAir;private AspidCombatPose.Point[] pose;
    private record Blade(Vec3 position,Vec3 velocity,int life){}
    private final List<Blade> blades=new ArrayList<>();
    private boolean forcedLanding,overheatPending,landingShock;
    private static final int BODY_PARTS=17;
    private final Segment[] parts=new Segment[BODY_PARTS+10];
    public static final class Segment extends net.neoforged.neoforge.entity.PartEntity<Aspid>{
        private final float width,height;
        Segment(Aspid parent,float w,float h){super(parent);width=w;height=h;noPhysics=true;refreshDimensions();}
        @Override protected void defineSynchedData(SynchedEntityData.Builder b){}
        @Override protected void addAdditionalSaveData(CompoundTag n){}
        @Override protected void readAdditionalSaveData(CompoundTag n){}
        @Override public EntityDimensions getDimensions(Pose p){return EntityDimensions.scalable(width,height);}
        @Override public boolean isPickable(){return true;}
        @Override public boolean shouldBeSaved(){return false;}
        @Override public boolean is(Entity e){return e==this||e==getParent();}
        @Override public boolean hurt(DamageSource source,float amount){return getParent().hurt(source,amount);}
    }
    @Override public boolean isMultipartEntity(){return true;}
    @Override public net.neoforged.neoforge.entity.PartEntity<?>[] getParts(){return parts;}
    @Override public void setId(int id){super.setId(id);if(parts!=null)for(int i=0;i<parts.length;i++)if(parts[i]!=null)parts[i].setId(id+i+1);}
    public Aspid(EntityType<? extends Aspid> type,Level world){
        super(type,world);setPersistenceRequired();xpReward=300;setHealth(getMaxHealth());noCulling=true;
        for(int i=0;i<BODY_PARTS;i++){float r=(float)AspidCombatPose.radius(i/(double)(BODY_PARTS-1));parts[i]=new Segment(this,r*2,r*1.72F);}
        parts[BODY_PARTS]=new Segment(this,2.1F,1.6F);
        parts[BODY_PARTS+1]=new Segment(this,.7F,.7F);
        for(int i=BODY_PARTS+2;i<parts.length;i++)parts[i]=new Segment(this,1.6F,1.1F);
    }
    public int coilDirection(){return entityData.get(COIL);}
    private void updateParts(){
        var line=AspidCombatPose.line(airborne(),action(),age(),coilDirection());
        for(int i=0;i<BODY_PARTS;i++)placePart(i,world(AspidCombatPose.at(line,i/(double)(BODY_PARTS-1))));
        placePart(BODY_PARTS,world(AspidCombatPose.mouth(line,age(),action())));
        placePart(BODY_PARTS+1,world(AspidCombatPose.tail(line)));
        int i=BODY_PARTS+2;
        for(int sign:new int[]{-1,1})for(int j=1;j<=4;j++)placePart(i++,world(AspidCombatPose.wing(line,sign,j*1.65,2.4,.8,airborne(),action(),age())));
    }
    private void placePart(int i,Vec3 p){parts[i].setPos(p.x,p.y-parts[i].getBbHeight()*.5,p.z);}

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
        super.defineSynchedData(b);b.define(ACTION,0);b.define(AGE,0);b.define(PHASE,1);b.define(COOLING,0);b.define(COIL,1);b.define(HEAT,0F);b.define(AIR,false);
    }
    public Attack action(){return Attack.values()[Math.clamp(entityData.get(ACTION),0,Attack.values().length-1)];}
    public int age(){return entityData.get(AGE);}
    public int phase(){return entityData.get(PHASE);}
    public float heat(){return entityData.get(HEAT);}
    public int cooling(){return entityData.get(COOLING);}
    public boolean airborne(){return entityData.get(AIR);}
    private void air(boolean a){entityData.set(AIR,a);setNoGravity(a);}
    private void change(Attack a){entityData.set(ACTION,a.ordinal());entityData.set(AGE,0);dealt.clear();blades.clear();poseTick=-1;}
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
            &&org.slavicmyths.badlands.mine.AspidLairRecords.allows(this,p.position())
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
    private AspidCombatPose.Point[] pose(){
        if(poseTick!=tickCount||poseAge!=age()||poseAction!=action()||poseAir!=airborne()){
            pose=AspidCombatPose.line(airborne(),action(),age(),coilSign);poseTick=tickCount;poseAge=age();poseAction=action();poseAir=airborne();
        }
        return pose;
    }
    private Vec3 world(AspidCombatPose.Point p){Vec3 f=fwd(),side=new Vec3(-f.z,0,f.x);return position().add(side.scale(p.x())).add(0,p.y(),0).subtract(f.scale(p.z()));}
    private Vec3 head(){return world(AspidCombatPose.mouth(pose(),age(),action()));}
    private Vec3 body(double u){return world(AspidCombatPose.at(pose(),u));}
    private Vec3 tail(){return world(AspidCombatPose.tail(pose()));}
    private Vec3 wing(int sign,double span,double aft,double up){return world(AspidCombatPose.wing(pose(),sign,span,aft,up,airborne(),action(),age()));}
    private boolean loaded(ServerLevel w,AABB a){
        if(a.minY<w.getMinBuildHeight()||a.maxY>=w.getMaxBuildHeight())return false;
        int x0=(int)Math.floor(a.minX)>>4,x1=(int)Math.floor(a.maxX)>>4,z0=(int)Math.floor(a.minZ)>>4,z1=(int)Math.floor(a.maxZ)>>4;
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)if(!w.hasChunkAt(new BlockPos(x<<4,(int)a.minY,z<<4)))return false;
        return true;
    }
    private boolean clear(ServerLevel w,Vec3 d){
        if(!org.slavicmyths.badlands.mine.AspidLairRecords.allows(this,position().add(d)))return false;
        AABB box=getBoundingBox().expandTowards(d);
        if(!loaded(w,box)||!w.noCollision(this,box))return false;
        for(int i=1;i<=16;i++){double u=i/16.0;Vec3 p=body(u);double r=AspidCombatPose.radius(u)*.85;AABB part=new AABB(p.x-r,p.y-r*.80,p.z-r,p.x+r,p.y+r*.80,p.z+r).expandTowards(d);if(!loaded(w,part)||!w.noCollision(this,part))return false;}
        if(airborne())for(int sign:new int[]{-1,1})for(int i=1;i<=4;i++)for(double aft:new double[]{.5,2.4,3.8}){Vec3 p=wing(sign,i*1.65,aft,.8);AABB part=new AABB(p.x-.65,p.y-.4,p.z-.65,p.x+.65,p.y+.4,p.z+.65).expandTowards(d);if(!loaded(w,part)||!w.noCollision(this,part))return false;}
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
            BlockPos surface=org.slavicmyths.badlands.mine.AspidLairRecords.bound(this)?null:w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,at);
            if(surface==null)for(int y=(int)Math.floor(home.y)+5;y>=(int)Math.floor(home.y)-5;y--){BlockPos q=new BlockPos(at.getX(),y,at.getZ());if(w.getBlockState(q.below()).isFaceSturdy(w,q.below(),Direction.UP)&&org.slavicmyths.badlands.StructureBossSpawn.air(w,q)&&org.slavicmyths.badlands.StructureBossSpawn.air(w,q.above())){surface=q;break;}}
            if(surface==null||!org.slavicmyths.badlands.mine.AspidLairRecords.allows(this,Vec3.atBottomCenterOf(surface)))continue;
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
            float before=dealt.getOrDefault(p.getUUID(),0F);hit(p,from,damage,cap,.1);if(dealt.getOrDefault(p.getUUID(),0F)>before)p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,40,0));
        }}
    }
    private void blade(ServerLevel w,Vec3 from,Vec3 to,float damage,float cap){
        Vec3 direction=to.subtract(from);if(direction.lengthSqr()<.01||blades.size()>=24)return;
        blades.add(new Blade(from,direction.normalize().scale(1.5),24));sparks(w,from,8);
    }
    private void tickBlades(ServerLevel w){
        for(int i=blades.size()-1;i>=0;i--){
            Blade b=blades.get(i);Vec3 end=b.position().add(b.velocity());
            if(!loaded(w,new AABB(b.position(),end).inflate(.3))||!los(w,b.position(),end)){blades.remove(i);continue;}
            sparks(w,end,3);ServerPlayer nearest=null;double best=Double.POSITIVE_INFINITY;
            for(var p:players(w)){
                var intercept=p.getBoundingBox().inflate(.25).clip(b.position(),end);
                if(intercept.isPresent()&&line(w,b.position(),p)){double d=intercept.get().distanceToSqr(b.position());if(d<best){best=d;nearest=p;}}
            }
            if(nearest!=null){hit(nearest,b.position(),BLADE_RAIN.damage,BLADE_RAIN.cap,.25);blades.remove(i);}
            else if(b.life()<=1)blades.remove(i);else blades.set(i,new Blade(end,b.velocity(),b.life()-1));
        }
    }
    private void begin(Attack a,ServerPlayer p){
        aim=p.position();launch=position();if(!airborne())face(aim);
        if(a==COILS){Vec3 d=flat(aim.subtract(position()));if(d.lengthSqr()>.01){Vec3 radial=d.normalize();coilSign=1;face(position().add(new Vec3(radial.z,0,-radial.x)));aim=position().add(radial.scale(4.4));}}
        else coilSign=random.nextBoolean()?1:-1;
        entityData.set(COIL,coilSign);change(a);stop();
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
            if(airborne()&&a!=LAND&&a!=ULTIMATE&&airTicks+a.duration>maxFlight(phase()))continue;
            if(a==COILS&&phase()==2||a==TAKEOFF&&groundTicks<minGround(phase())||a==ULTIMATE&&heat()>75||a==LAND&&airTicks<100)continue;
            double range=switch(a){case BITE->7;case TAIL,SLAM,BODY_WAVE->30;case COILS->7;case COPPER_DUST->18;case TAKEOFF,LAND->96;default->48;};
            if(d>range)continue;if(a==COILS&&d<2.8)continue;if(a==TAIL&&flat(p.position().subtract(tail())).length()>15)continue;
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
            if(n==16)area(w,head(),3.5,3,a.damage,a.cap,.5);
        }else if(a==TAIL||a==SLAM){
            if(n<28&&n%5==0)ring(w,tail(),a==TAIL?11:12);
            if(a==TAIL&&n>=24&&n<=35){Vec3 at=tail();sparks(w,at,5);area(w,at,3.8,3,a.damage,a.cap,1.6);}
            if(a==SLAM&&n>=35&&n<=58){double r=(n-34)*.5;ring(w,tail(),r);
                for(var t:players(w))if(t.onGround()&&Math.abs(t.getY()-tail().y)<3&&Math.abs(flat(t.position().subtract(tail())).length()-r)<1.25&&line(w,tail(),t))hit(t,tail(),a.damage,a.cap,1.4);}
        }else if(a==BODY_WAVE){
            if(n>=10&&n<=50){double u=Math.clamp((n-10)/40.0,0,1);Vec3 at=body(u);sparks(w,at,6);if(n>=20)area(w,at,3.8,3,a.damage,a.cap,1);}
        }else if(a==COILS){
            if(n%5==0){for(int i=0;i<=12;i++)sparks(w,body(i/12.0),2);ring(w,aim,4.4);}
            if(n>=40&&n<=100&&n%20==0)for(var t:players(w)){Vec3 d=flat(t.position().subtract(aim));Vec3 gap=flat(body(1).lerp(body(0),.5).subtract(aim)).normalize();if(d.lengthSqr()<=25&&d.normalize().dot(gap)<.65&&Math.abs(t.getY()-aim.y)<3&&line(w,aim.add(0,1,0),t))hit(t,aim,a.damage,a.cap,0);}
        }else if(a==DIVE){
            if(n<25){if(n%5==0)ring(w,aim,6);fly(w,launch.add(0,2,0),.35);}
            else{face(aim);fly(w,aim.add(0,1.2,0),1.4);if(position().distanceToSqr(aim.add(0,1,0))<49)area(w,aim,6,3,a.damage,a.cap,1.6);}
            if(n>=70||position().distanceToSqr(aim)<5){beginLand(false);return;}
        }else if(a==WING_PASS){
            if(n<20){if(n%5==0){Vec3 d=flat(aim.subtract(launch)).normalize();trail(w,aim.subtract(d.scale(15)),aim.add(d.scale(15)));}fly(w,launch,.25);}
            else{Vec3 d=flat(aim.subtract(launch)).normalize();if(d.lengthSqr()<.01)d=fwd();Vec3 dest=aim.add(d.scale(15)).add(0,2.4,0);face(dest);fly(w,dest,flightSpeed(phase()));
                for(int sign:new int[]{-1,1})for(int k=1;k<=5;k++)area(w,wing(sign,k*1.35,2.5,.65),2.1,2.2,a.damage,a.cap,1.0);}
        }else if(a==SKY_WHIP){
            if(n<30&&n%5==0)ring(w,aim,14);
            if(n>=26&&n<=45){Vec3 at=tail();sparks(w,at,8);area(w,at,4.5,4,a.damage,a.cap,1.1);}
        }else if(a==COPPER_DUST){
            Vec3 at=head(),d=aim.add(0,1,0).subtract(at).normalize();
            if(n<25){if(n%5==0)sparks(w,at,8);}else if(n>=25&&n<85&&n%10==5){trail(w,at,at.add(d.scale(18)));cone(w,at,d,18,.84,a.damage,a.cap);}
        }else if(a==BLADE_RAIN){
            if(n<20&&n%5==0)ring(w,aim,5);
            if(n>=20&&n<=36&&n%8==4){Vec3 f=fwd(),s=new Vec3(-f.z,0,f.x);for(int sign:new int[]{-1,1})blade(w,wing(sign,5.1,2.7,.8),aim.add(s.scale(sign*(n-28)*.18)).add(0,1,0),a.damage,a.cap);}
            tickBlades(w);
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
        super.tick();try{combatTick();}finally{updateParts();}
    }
    private void combatTick(){
        if(!(level() instanceof ServerLevel w)||!isAlive())return;
        if(home==null)home=position();updateBar(w);
        entityData.set(AGE,age()+1);
        int next=AspidRules.phase(getHealth(),getMaxHealth(),phase());
        if(next>phase()){entityData.set(PHASE,next);applyAttributes();if(!airborne()&&action()!=LAND){change(TRANSITION);stop();}}
        ServerPlayer p=getTarget() instanceof ServerPlayer t&&valid(t)?t:players(w).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if(p!=null)setTarget(p);else setTarget(null);
        if(airborne()){airTicks++;if(action()!=ULTIMATE)warm(.1);}
        else{groundTicks++;if(cooling()>0){entityData.set(COOLING,cooling()-1);if(cooling()==0){entityData.set(HEAT,(float)RESET_HEAT);applyAttributes();}}else if(!overheatPending)warm(-.2);}
        if(action()==LAND){land(w,p);return;}
        if(overheatPending&&action()==IDLE){
            if(airborne()){beginLand(false);return;}
            if(cooling()==0){overheatPending=false;entityData.set(COOLING,OVERHEAT_TICKS);applyAttributes();change(IDLE);rest=10;}
        }
        if(airborne()&&airTicks>=maxFlight(phase())&&action()==IDLE){beginLand(false);return;}
        if(p==null){if(airborne())beginLand(false);else{stop();change(IDLE);}return;}
        if(action()!=IDLE){tickAttack(w,p);return;}
        if(rest>0)rest--;else{Attack a=choose(p);if(a!=IDLE){begin(a,p);return;}rest=8;}
        if(airborne()){
            double a=(tickCount+getId()*11)*.035;Vec3 desired=p.position().add(Math.cos(a)*16,Math.clamp(home.y+14-p.getY(),8,26),Math.sin(a)*16);
            face(desired);fly(w,desired,flightSpeed(phase()));
        }else if(cooling()==0&&flat(p.position().subtract(position())).lengthSqr()>36){face(p.position());Vec3 d=fwd().scale(groundSpeed(phase()));if(clear(w,d))setDeltaMovement(d.x,getDeltaMovement().y,d.z);else stop();}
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
        float hp=getHealth(),oldMax=getMaxHealth();getAttribute(Attributes.MAX_HEALTH).setBaseValue(maximum(participants.size()));setHealth(CreatureHealthBalance.proportional(hp,oldMax,getMaxHealth()));
        entityData.set(PHASE,AspidRules.phase(getHealth(),getMaxHealth(),n.getInt("AspidPhase")));
        entityData.set(HEAT,(float)AspidRules.heat(n.getFloat("AspidHeat"),0));entityData.set(COOLING,Math.clamp(n.getInt("AspidCooling"),0,OVERHEAT_TICKS));overheatPending=n.getBoolean("AspidOverheat");
        airTicks=Math.clamp(n.getInt("AspidAirTicks"),0,600);groundTicks=Math.clamp(n.getInt("AspidGroundTicks"),0,600);
        long[] cd=n.getLongArray("AspidReady");System.arraycopy(cd,0,ready,0,Math.min(cd.length,ready.length));
        if(n.contains("AspidHomeX"))home=new Vec3(n.getDouble("AspidHomeX"),n.getDouble("AspidHomeY"),n.getDouble("AspidHomeZ"));
        air(n.getBoolean("AspidAir"));applyAttributes();change(IDLE);if(airborne())beginLand(false);rest=30;
    }
}
