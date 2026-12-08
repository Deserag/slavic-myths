package org.slavicmyths.entity.creatures.end;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.UUID;

/** Server-owned flight and strike state. Never requests a chunk or teleports a player. */
public final class EndFlyingCreature extends PathfinderMob {
    private static final EntityDataAccessor<Integer> STRIKE=SynchedEntityData.defineId(EndFlyingCreature.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PERCHED=SynchedEntityData.defineId(EndFlyingCreature.class,EntityDataSerializers.BOOLEAN);
    private final EndFaunaSpecies kind;
    private Vec3 destination;
    private UUID provoker;
    private int anger,windup,cooldown,retarget;
    private int restTicks,landingTicks;
    private Vec3 landing;
    public EndFlyingCreature(EntityType<? extends EndFlyingCreature> type,Level world,EndFaunaSpecies kind){
        super(type,world);this.kind=kind;setNoGravity(!kind.ground());xpReward=0;
        if(kind.ground()){
            goalSelector.addGoal(0,new net.minecraft.world.entity.ai.goal.FloatGoal(this));
            if(kind.predator()){
                goalSelector.addGoal(1,new net.minecraft.world.entity.ai.goal.MeleeAttackGoal(this,1.15,true));
                targetSelector.addGoal(1,new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this));
                targetSelector.addGoal(2,new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this,Player.class,true));
            }else goalSelector.addGoal(1,new net.minecraft.world.entity.ai.goal.PanicGoal(this,1.25));
            goalSelector.addGoal(2,new net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal(this,.8));
            goalSelector.addGoal(3,new net.minecraft.world.entity.ai.goal.LookAtPlayerGoal(this,Player.class,8));
            goalSelector.addGoal(4,new net.minecraft.world.entity.ai.goal.RandomLookAroundGoal(this));
        }
    }
    public EndFaunaSpecies kind(){return kind;}
    public static AttributeSupplier.Builder attributes(EndFaunaSpecies k){
        return createMobAttributes().add(Attributes.MAX_HEALTH,k.health).add(Attributes.MOVEMENT_SPEED,k.speed)
            .add(Attributes.FLYING_SPEED,k.speed).add(Attributes.ATTACK_DAMAGE,k.damage)
            .add(Attributes.FOLLOW_RANGE,36).add(Attributes.KNOCKBACK_RESISTANCE,k==EndFaunaSpecies.SKY_WHALE?.95:k==EndFaunaSpecies.VOID_TURTLE?.85:.15);
    }
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(STRIKE,0);b.define(PERCHED,false);}
    public boolean perched(){return entityData.get(PERCHED);}
    public int strikeRemaining(){return entityData.get(STRIKE);}
    @Override protected SoundEvent getAmbientSound(){return EndFaunaContent.sound(kind,EndFaunaContent.Cue.AMBIENT);}
    @Override protected SoundEvent getHurtSound(DamageSource source){return EndFaunaContent.sound(kind,EndFaunaContent.Cue.HURT);}
    @Override protected SoundEvent getDeathSound(){return EndFaunaContent.sound(kind,EndFaunaContent.Cue.DEATH);}
    @Override public int getAmbientSoundInterval(){return kind.ambientInterval();}
    @Override protected float getSoundVolume(){return kind==EndFaunaSpecies.SKY_WHALE?2F:kind==EndFaunaSpecies.VOID_TURTLE?1.5F:kind==EndFaunaSpecies.SILVERWING?.5F:.85F;}
    @Override protected boolean shouldDespawnInPeaceful(){return kind.predator();}
    @Override public int getMaxSpawnClusterSize(){return kind.group;}
    @Override public boolean causeFallDamage(float distance,float multiplier,DamageSource source){return kind.ground()&&super.causeFallDamage(distance,multiplier,source);}
    @Override public boolean hurt(DamageSource source,float amount) {
        boolean ok=super.hurt(source,amount);
        if(ok&&!level().isClientSide&&kind==EndFaunaSpecies.VOID_RAY&&source.getEntity() instanceof LivingEntity living) {
            provoker=living.getUUID();anger=400;
        }
        if(ok&&!level().isClientSide&&kind.damage==0&&!kind.ground()){destination=null;landing=null;restTicks=0;entityData.set(PERCHED,false);setNoGravity(true);}
        return ok;
    }
    @Override public void addAdditionalSaveData(CompoundTag tag){super.addAdditionalSaveData(tag);if(provoker!=null&&anger>0){tag.putUUID("EndFaunaProvoker",provoker);tag.putInt("EndFaunaAnger",anger);}}
    @Override public void readAdditionalSaveData(CompoundTag tag){super.readAdditionalSaveData(tag);provoker=tag.hasUUID("EndFaunaProvoker")?tag.getUUID("EndFaunaProvoker"):null;anger=Math.clamp(tag.getInt("EndFaunaAnger"),0,400);setNoGravity(!kind.ground());}
    @Override public void aiStep() {
        super.aiStep();
        if(!(level() instanceof ServerLevel world)||!isAlive()||isNoAi())return;
        if(kind.ground()){
            setNoGravity(false);
            if(world.getDifficulty()==Difficulty.PEACEFUL)setTarget(null);
            return;
        }
        if(kind.aquatic()){swimTick(world);return;}
        if(kind==EndFaunaSpecies.SILVERWING&&perchTick(world))return;
        setNoGravity(true);
        if(cooldown>0)cooldown--;
        if(anger>0&&--anger==0)provoker=null;
        boolean peaceful=world.getDifficulty()==Difficulty.PEACEFUL;
        if(!EndFlightRules.canAttack(kind,anger>0,peaceful))setTarget(null);
        if(tickCount%20==0&&EndFlightRules.canAttack(kind,anger>0,peaceful))chooseTarget(world);
        var target=getTarget();
        if(!validTarget(target)){setTarget(null);target=null;}
        if(windup>0) {
            if(target==null){windup=0;entityData.set(STRIKE,0);cooldown=20;}
            else {
                if(EndFlightRules.strike(windup)&&distanceToSqr(target)<reachSquared()&&hasLineOfSight(target))doHurtTarget(target);
                entityData.set(STRIKE,--windup);
                if(windup==0)cooldown=EndFlightRules.ATTACK_COOLDOWN;
                steer(world,target.position().add(0,target.getBbHeight()*.45,0),kind.speed*.45);
                return;
            }
        }
        if(target!=null) {
            if(cooldown==0&&distanceToSqr(target)<reachSquared()&&hasLineOfSight(target)){
                windup=EndFlightRules.ATTACK_WINDUP;entityData.set(STRIKE,windup);
                playSound(EndFaunaContent.sound(kind,EndFaunaContent.Cue.ATTACK),getSoundVolume(),1F);return;
            }
            if(cooldown==0){steer(world,target.position().add(0,target.getBbHeight()*.45,0),kind.speed*1.35);return;}
        }
        if(destination==null||position().distanceToSqr(destination)<4||--retarget<=0)chooseDestination(world);
        if(destination!=null)steer(world,destination,kind.speed);
        else setDeltaMovement(getDeltaMovement().scale(.6));
    }
    private void swimTick(ServerLevel world){
        setNoGravity(true);
        if(!isInWater()){setNoGravity(false);setDeltaMovement(getDeltaMovement().scale(.8));return;}
        if(destination==null||--retarget<=0||position().distanceToSqr(destination)<.5){
            destination=null;retarget=30+random.nextInt(50);
            for(int i=0;i<8;i++){
                Vec3 aim=position().add(random.nextInt(9)-4,random.nextInt(5)-2,random.nextInt(9)-4);
                BlockPos p=BlockPos.containing(aim);
                if(world.hasChunkAt(p)&&world.getFluidState(p).is(net.minecraft.tags.FluidTags.WATER)&&clear(world,aim.subtract(position()))){destination=aim;break;}
            }
        }
        if(destination!=null){
            Vec3 delta=destination.subtract(position());
            Vec3 next=getDeltaMovement().scale(.65).add(delta.normalize().scale(kind.speed*.35));
            BlockPos p=BlockPos.containing(position().add(next));
            if(world.hasChunkAt(p)&&world.getFluidState(p).is(net.minecraft.tags.FluidTags.WATER)&&clear(world,next))steer(world,destination,kind.speed);
            else{destination=null;setDeltaMovement(Vec3.ZERO);}
        }else setDeltaMovement(getDeltaMovement().scale(.6));
    }
    @Override public boolean canBreatheUnderwater(){return kind.aquatic()||super.canBreatheUnderwater();}
    private boolean perchTick(ServerLevel world) {
        if(restTicks>0){
            if(!onGround()||--restTicks==0){
                restTicks=0;entityData.set(PERCHED,false);setNoGravity(true);
                setDeltaMovement(0,.24,0);destination=null;
                return false;
            }
            setNoGravity(false);setDeltaMovement(0,getDeltaMovement().y,0);return true;
        }
        if(landing!=null){
            if(--landingTicks<=0){landing=null;setNoGravity(true);return false;}
            Vec3 delta=landing.subtract(position());
            if(delta.horizontalDistanceSqr()<.8&&Math.abs(delta.y)<1.25){
                if(onGround()&&delta.lengthSqr()<1.6){
                    restTicks=80+random.nextInt(121);landing=null;
                    entityData.set(PERCHED,true);setNoGravity(false);return true;
                }
                setNoGravity(false);setDeltaMovement(delta.x*.18,-.08,delta.z*.18);return true;
            }
            setNoGravity(true);steer(world,landing,.19);return true;
        }
        if(tickCount%240!=getId()%240||random.nextInt(3)==0)return false;
        for(int i=0;i<8;i++){
            int x=blockPosition().getX()+random.nextInt(33)-16,z=blockPosition().getZ()+random.nextInt(33)-16;
            if(world.dimension().equals(Level.END)&&!EndFlightRules.outer(x,z))continue;
            if(!world.hasChunkAt(new BlockPos(x,64,z)))continue;
            int y=world.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
            if(y<EndFlightRules.MIN_Y||Math.abs(y-getY())>24)continue;
            BlockPos p=new BlockPos(x,y,z),support=p.below();
            if(!world.getFluidState(p).isEmpty()||!world.getBlockState(support).isFaceSturdy(world,support,net.minecraft.core.Direction.UP))continue;
            Vec3 at=Vec3.atBottomCenterOf(p);
            if(clear(world,at.subtract(position()))){landing=at;landingTicks=180;destination=null;return true;}
        }
        return false;
    }

    private boolean validTarget(LivingEntity target) {
        return target!=null&&target.isAlive()&&target.level()==level()&&distanceToSqr(target)<44*44
            &&(!(target instanceof Player p)||!p.isCreative()&&!p.isSpectator())
            &&(!level().dimension().equals(Level.END)||EndFlightRules.outer(target.getX(),target.getZ()));
    }
    private double reachSquared(){double r=kind==EndFaunaSpecies.AIR_SERPENT?2.8:2.4;return r*r;}
    private void chooseTarget(ServerLevel world) {
        if(kind==EndFaunaSpecies.VOID_RAY) {
            var e=provoker==null?null:world.getEntity(provoker);
            setTarget(e instanceof LivingEntity l&&validTarget(l)?l:null);return;
        }
        if(!kind.predator())return;
        LivingEntity best=null;double distance=36*36;
        for(var prey:world.getEntitiesOfClass(EndFlyingCreature.class,getBoundingBox().inflate(32),
                e->e.kind()==EndFaunaSpecies.SILVERWING&&validTarget(e))){
            double d=distanceToSqr(prey);if(d<distance){distance=d;best=prey;}
        }
        for(var p:world.players())if(validTarget(p)&&(kind==EndFaunaSpecies.VOID_ANGLER||p.isFallFlying()||!p.onGround())){
            double d=distanceToSqr(p);if(d<distance){distance=d;best=p;}
        }
        setTarget(best);
    }
    private void chooseDestination(ServerLevel world){
        retarget=100+random.nextInt(160);destination=null;
        if(kind.flock()){
            // Follow one nearby older member, not an unbounded global flock scan.
            var peers=world.getEntitiesOfClass(EndFlyingCreature.class,getBoundingBox().inflate(18),e->e!=this&&e.kind==kind&&e.getId()<getId()&&e.isAlive());
            if(!peers.isEmpty()){
                var leader=peers.getFirst();
                double spacing=Math.max(3,kind.width+1.5);
                Vec3 aim=leader.position().add(spacing*Math.sin(getId()),1.2*Math.cos(getId()),spacing*Math.cos(getId()));
                if(clear(world,aim.subtract(position()))){destination=aim;return;}
            }
        }
        for(int i=0;i<8;i++){
            double a=random.nextDouble()*2*Math.PI,r=12+random.nextDouble()*kind.roamRadius();
            double x=getX()+Math.cos(a)*r,z=getZ()+Math.sin(a)*r;
            if(world.dimension().equals(Level.END)&&!EndFlightRules.outer(x,z))continue;
            BlockPos p=BlockPos.containing(x,getY(),z);
            if(!world.hasChunkAt(p))continue;
            int floor=world.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,p.getX(),p.getZ());
            double y=EndFlightRules.altitude(Math.max(kind.flightMin(),Math.max(floor+7,getY()+random.nextInt(21)-10)),world.getMaxBuildHeight(),getBbHeight());
            Vec3 aim=new Vec3(x,y,z);
            if(clear(world,aim.subtract(position()))){destination=aim;return;}
        }
        if(getY()<kind.flightMin()) {
            Vec3 rise=new Vec3(0,Math.min(16,kind.flightMin()-getY()),0);
            if(clear(world,rise))destination=position().add(rise);
        }
    }
    private boolean clear(ServerLevel world,Vec3 offset){
        AABB box=getBoundingBox().move(offset);
        if(box.minY<world.getMinBuildHeight()||box.maxY>=world.getMaxBuildHeight())return false;
        int x0=Mth.floor(box.minX),x1=Mth.floor(box.maxX),z0=Mth.floor(box.minZ),z1=Mth.floor(box.maxZ);
        for(int x=x0>>4;x<=x1>>4;x++)for(int z=z0>>4;z<=z1>>4;z++)
            if(!world.hasChunkAt(new BlockPos(x<<4,Mth.floor(box.minY),z<<4)))return false;
        return world.noCollision(this,box);
    }
    private void steer(ServerLevel world,Vec3 aim,double speed){
        Vec3 delta=aim.subtract(position());
        if(delta.lengthSqr()<.04){setDeltaMovement(getDeltaMovement().scale(.65));return;}
        Vec3 next=getDeltaMovement().scale(.72).add(delta.normalize().scale(speed*.28));
        if(!clear(world,next)){
            Vec3 up=new Vec3(0,Math.min(.22,speed),0);
            if(clear(world,up))next=up;else{next=Vec3.ZERO;destination=null;}
        }
        setDeltaMovement(next);
        if(next.horizontalDistanceSqr()>.0001){
            float yaw=(float)Math.toDegrees(Math.atan2(-next.x,next.z));
            setYRot(Mth.approachDegrees(getYRot(),yaw,kind==EndFaunaSpecies.SKY_WHALE?1:kind==EndFaunaSpecies.VOID_TURTLE?2:8));
            yBodyRot=getYRot();yHeadRot=getYRot();
        }
    }
}
