package org.slavicmyths.entity.boss.badlands;

import org.slavicmyths.entity.boss.badlands.GriffonBoss;


import org.slavicmyths.world.biomes.BiomePolicies;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import org.slavicmyths.registry.ModEntities;

/** Neutral flock; no autonomous player target goal. */
public final class GriffonVulture extends PathfinderMob {
    public static final int REST=0, FLAP=1, GLIDE=2, DIVE=3, STRIKE=4, LAND=5;
    private static final EntityDataAccessor<Integer> MOTION=SynchedEntityData.defineId(GriffonVulture.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STRIKE_AGE=SynchedEntityData.defineId(GriffonVulture.class,EntityDataSerializers.INT);
    private UUID flock, aggressor, bossOwner;
    private int ownerMissing;
    private boolean dungeonFlock;
    private long angerUntil;
    private BlockPos home;
    private int rest=60,cooldown,strikeAge,flightAge,pendingFlock,spawnRetries;
    private record FlockData(UUID id,BlockPos home) implements SpawnGroupData {}

    public GriffonVulture(EntityType<? extends GriffonVulture> type,Level world){super(type,world);xpReward=2;}
    public static AttributeSupplier.Builder attributes(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,22).add(Attributes.MOVEMENT_SPEED,.24).add(Attributes.FLYING_SPEED,.38).add(Attributes.ATTACK_DAMAGE,4).add(Attributes.FOLLOW_RANGE,72);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(MOTION,REST);b.define(STRIKE_AGE,0);}
    public int motion(){return entityData.get(MOTION);}
    public int strikeAge(){return entityData.get(STRIKE_AGE);}
    private void motion(int m){entityData.set(MOTION,m);setNoGravity(m!=REST&&!isInWater());}
    @Override public int getMaxSpawnClusterSize(){return 6;}
    @Override public boolean removeWhenFarAway(double distance){return false;}
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor w,DifficultyInstance d,MobSpawnType reason,SpawnGroupData group){
        super.finalizeSpawn(w,d,reason,group);
        FlockData data=group instanceof FlockData f?f:new FlockData(UUID.randomUUID(),blockPosition());
        if(reason==MobSpawnType.SPAWN_EGG&&group==null){
            for(var bird:w.getLevel().getEntitiesOfClass(GriffonVulture.class,getBoundingBox().inflate(12),v->v.isAlive()&&v.flock!=null&&v.pendingFlock==0&&v.bossOwner==null)){
                if(bird.members(w.getLevel()).size()<6){data=new FlockData(bird.flock,bird.home==null?bird.blockPosition():bird.home);break;}
            }
        }
        flock=data.id();home=data.home();rest=30+random.nextInt(80);
        if(group==null&&(reason==MobSpawnType.NATURAL||reason==MobSpawnType.CHUNK_GENERATION))pendingFlock=3+random.nextInt(4);
        return data;
    }
    public static void placements(RegisterSpawnPlacementsEvent event){
        event.register(ModEntities.GRIFFON_VULTURE.get(),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,GriffonVulture::canSpawn,RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
    private static boolean canSpawn(EntityType<GriffonVulture> type,ServerLevelAccessor w,MobSpawnType reason,BlockPos p,RandomSource random){
        var b=w.getBiome(p);
        return w.getLevel().dimension()==Level.OVERWORLD&&BiomePolicies.isVanillaBadlands(b)&&w.canSeeSky(p)&&w.getFluidState(p).isEmpty()&&w.getBlockState(p.below()).isFaceSturdy(w,p.below(),net.minecraft.core.Direction.UP)&&Mob.checkMobSpawnRules(type,w,reason,p,random);
    }
    private List<GriffonVulture> members(ServerLevel w){return w.getEntitiesOfClass(GriffonVulture.class,getBoundingBox().inflate(72),v->v.isAlive()&&flock!=null&&flock.equals(v.flock));}
    private boolean formFlock(ServerLevel w){
        List<GriffonVulture> created=new ArrayList<>();
        for(int i=0;i<24&&created.size()<pendingFlock-1;i++){
            double a=i*Math.PI/6;double radius=3+(i/12)*2;
            Vec3 at=position().add(Math.cos(a)*radius,2+(i/12)*2,Math.sin(a)*radius);
            if(!w.hasChunkAt(BlockPos.containing(at))||!w.getFluidState(BlockPos.containing(at)).isEmpty())continue;
            GriffonVulture bird=ModEntities.GRIFFON_VULTURE.get().create(w);
            if(bird==null)continue;
            bird.moveTo(at.x,at.y,at.z,getYRot(),0);
            if(!w.noCollision(bird,bird.getBoundingBox())||created.stream().anyMatch(v->v.getBoundingBox().intersects(bird.getBoundingBox())))continue;
            bird.finalizeSpawn(w,w.getCurrentDifficultyAt(bird.blockPosition()),MobSpawnType.NATURAL,new FlockData(flock,home));
            bird.motion(FLAP);bird.rest=0;created.add(bird);
        }
        if(created.size()!=pendingFlock-1)return false;
        List<GriffonVulture> added=new ArrayList<>();
        for(var bird:created){if(!w.addFreshEntity(bird)){added.forEach(Entity::discard);return false;}added.add(bird);}
        pendingFlock=0;rest=0;motion(FLAP);return true;
    }
    public boolean belongsTo(UUID owner){return owner.equals(bossOwner);}
    public void bindBoss(GriffonBoss boss){bossOwner=boss.getUUID();dungeonFlock=org.slavicmyths.dungeon.DungeonGuardians.guardian(boss);flock=bossOwner;home=boss.blockPosition();pendingFlock=0;rest=0;motion(FLAP);}
    public void bossOrder(ServerPlayer p,long until){if(bossOwner!=null)anger(p.getUUID(),until);}
    public void releaseBoss(){dungeonFlock=false;bossOwner=null;aggressor=null;angerUntil=0;strikeAge=0;entityData.set(STRIKE_AGE,0);setTarget(null);flock=UUID.randomUUID();home=blockPosition();rest=0;flightAge=0;}
    private void anger(UUID id,long until){aggressor=id;angerUntil=until;rest=0;}
    @Override public boolean hurt(DamageSource source,float amount){
        boolean hit=super.hurt(source,amount);
        if(hit&&level() instanceof ServerLevel w&&source.getEntity() instanceof ServerPlayer p&&!p.isCreative()&&!p.isSpectator()){
            long until=w.getGameTime()+600;
            anger(p.getUUID(),until);
            if(bossOwner!=null&&w.getEntity(bossOwner) instanceof GriffonBoss boss)boss.provoke(p);
            for(var bird:members(w))bird.anger(p.getUUID(),until);
        }
        return hit;
    }
    private ServerPlayer enemy(ServerLevel w){
        if(aggressor==null||w.getGameTime()>=angerUntil){aggressor=null;return null;}
        var p=w.getServer().getPlayerList().getPlayer(aggressor);
        if(dungeonFlock&&(!(w.getEntity(bossOwner) instanceof GriffonBoss boss)||!boss.isAlive()||!org.slavicmyths.dungeon.DungeonGuardians.canTarget(boss,p)))return null;
        return p!=null&&p.level()==w&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&distanceToSqr(p)<96*96?p:null;
    }
    private boolean clear(Vec3 v){return level().noCollision(this,getBoundingBox().move(v));}
    private void steer(Vec3 destination,double speed){
        Vec3 direction=destination.subtract(position());
        if(direction.lengthSqr()<.04){setDeltaMovement(getDeltaMovement().scale(.6));return;}
        Vec3 v=getDeltaMovement().scale(.55).add(direction.normalize().scale(speed*.45));
        if(!clear(v)){Vec3 up=new Vec3(v.x*.25,.24,v.z*.25);v=clear(up)?up:Vec3.ZERO;}
        setDeltaMovement(v);
        if(v.horizontalDistanceSqr()>.001){float yaw=(float)(Math.atan2(-v.x,v.z)*180/Math.PI);setYRot(yaw);yBodyRot=yaw;yHeadRot=yaw;}
    }
    @Override public boolean causeFallDamage(float distance,float multiplier,DamageSource source){return false;}
    @Override public void aiStep(){
        super.aiStep();
        if(!(level() instanceof ServerLevel w)||!isAlive())return;
        if(flock==null)flock=UUID.randomUUID();
        if(home==null)home=blockPosition();
        if(isNoAi())return;
        if(bossOwner!=null){if(w.getEntity(bossOwner) instanceof GriffonBoss boss&&boss.isAlive()){ownerMissing=0;if(!boss.inCombat()){aggressor=null;angerUntil=0;}}else if(!dungeonFlock&&w.hasChunkAt(home)&&++ownerMissing>100)releaseBoss();}
        if(pendingFlock>0){
            if(tickCount%20==1&&!formFlock(w)&&++spawnRetries>=5)discard();
            if(pendingFlock>0)return;
        }
        if(cooldown>0)cooldown--;
        if(tickCount%20==0)for(var bird:members(w))if(bird.angerUntil>angerUntil&&bird.aggressor!=null&&bird.angerUntil>w.getGameTime())anger(bird.aggressor,bird.angerUntil);
        if(isInWater()){motion(REST);setDeltaMovement(getDeltaMovement().add(0,.08,0));return;}
        var target=enemy(w);
        if(strikeAge>0){
            motion(STRIKE);entityData.set(STRIKE_AGE,strikeAge);
            if(target!=null&&strikeAge==6&&distanceToSqr(target)<6.25&&hasLineOfSight(target))doHurtTarget(target);
            if(target!=null)steer(target.position().add(0,.65,0),.32);
            if(++strikeAge>14){strikeAge=0;entityData.set(STRIKE_AGE,0);cooldown=28+random.nextInt(25);motion(FLAP);}
            return;
        }
        if(target!=null){
            rest=0;flightAge=0;
            if(cooldown==0&&distanceToSqr(target)<5.5&&hasLineOfSight(target)){strikeAge=1;entityData.set(STRIKE_AGE,1);motion(STRIKE);return;}
            if(cooldown>0){motion(FLAP);double a=(tickCount+getId()*11)*.09;steer(target.position().add(Math.cos(a)*7,5,Math.sin(a)*7),.48);}
            else{motion(DIVE);steer(target.position().add(0,.75,0),.62);}
            return;
        }
        if(motion()==REST&&onGround()&&rest-->0){setDeltaMovement(getDeltaMovement().multiply(.7,1,.7));return;}
        double angle=w.getGameTime()*.018+(getId()%6)*Math.PI/3;
        Vec3 anchor=Vec3.atCenterOf(home);
        double x=anchor.x+Math.cos(angle)*15,z=anchor.z+Math.sin(angle)*15;
        if(!w.hasChunkAt(BlockPos.containing(x,0,z)))return;
        BlockPos ground=dungeonFlock?BlockPos.containing(x,home.getY(),z):w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,BlockPos.containing(x,0,z));
        if(++flightAge>450+(getId()%6)*22){
            double lx=anchor.x+Math.cos((getId()%6)*Math.PI/3)*4,lz=anchor.z+Math.sin((getId()%6)*Math.PI/3)*4;
            if(!w.hasChunkAt(BlockPos.containing(lx,0,lz)))return;
            BlockPos landing=dungeonFlock?BlockPos.containing(lx,home.getY(),lz):w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,BlockPos.containing(lx,0,lz));
            motion(LAND);Vec3 at=Vec3.atBottomCenterOf(landing);
            if(onGround()&&distanceToSqr(at)<4){motion(REST);flightAge=0;rest=90+random.nextInt(120);return;}
            if(position().distanceToSqr(at)<1.5){setNoGravity(false);setDeltaMovement(0,-.12,0);}
            else steer(at,.27);
            if(flightAge>780){flightAge=0;motion(FLAP);}
        }else{
            motion(flightAge<40||flightAge%100<25?FLAP:GLIDE);
            steer(new Vec3(x,Math.min(w.getMaxBuildHeight()-4,Math.max(home.getY(),ground.getY())+(dungeonFlock?5:10)+(getId()%3)*1.5),z),.38);
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);if(bossOwner!=null)n.putUUID("BossOwner",bossOwner);if(flock!=null)n.putUUID("Flock",flock);if(aggressor!=null)n.putUUID("Aggressor",aggressor);n.putLong("AngerUntil",angerUntil);if(home!=null)n.putLong("FlockHome",home.asLong());n.putInt("PendingFlock",pendingFlock);n.putBoolean("DungeonFlock",dungeonFlock);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);dungeonFlock=n.getBoolean("DungeonFlock");if(n.hasUUID("BossOwner"))bossOwner=n.getUUID("BossOwner");if(n.hasUUID("Flock"))flock=n.getUUID("Flock");if(n.hasUUID("Aggressor"))aggressor=n.getUUID("Aggressor");angerUntil=n.getLong("AngerUntil");if(n.contains("FlockHome"))home=BlockPos.of(n.getLong("FlockHome"));pendingFlock=Math.max(0,Math.min(6,n.getInt("PendingFlock")));motion(REST);}
}
