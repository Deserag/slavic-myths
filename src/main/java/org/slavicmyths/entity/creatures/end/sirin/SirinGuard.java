package org.slavicmyths.entity.creatures.end.sirin;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.WeaponProjectile;

/** Locally tethered airborne palace resident. AI and damage are server-owned. */
public final class SirinGuard extends PathfinderMob {
    private static final EntityDataAccessor<Integer> PROFILE=SynchedEntityData.defineId(SirinGuard.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CAST=SynchedEntityData.defineId(SirinGuard.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RESTING=SynchedEntityData.defineId(SirinGuard.class,EntityDataSerializers.BOOLEAN);
    private static final int PATROL_RADIUS=16,CHASE_RADIUS=25;
    private BlockPos home;
    private Vec3 destination;
    private int retry,cooldown,cast,restTicks;
    private UUID projectile;
    private int projectileAge;
    public SirinGuard(EntityType<? extends SirinGuard> type,Level world){super(type,world);setNoGravity(true);setPersistenceRequired();xpReward=18;}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,100).add(Attributes.ATTACK_DAMAGE,8)
        .add(Attributes.MOVEMENT_SPEED,.30).add(Attributes.FLYING_SPEED,.34).add(Attributes.FOLLOW_RANGE,24)
        .add(Attributes.ARMOR,5).add(Attributes.KNOCKBACK_RESISTANCE,.25);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PROFILE,0);b.define(CAST,0);b.define(RESTING,false);}
    public SirinGuardProfile profile(){return SirinGuardProfile.byId(entityData.get(PROFILE));}
    public int attackTick(){return entityData.get(CAST);}
    public boolean resting(){return entityData.get(RESTING);}
    public boolean ownsProjectile(UUID id){return id.equals(projectile);}
    public void configure(SirinGuardProfile p,BlockPos anchor){
        entityData.set(PROFILE,p.id);home=anchor.immutable();setPersistenceRequired();
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(p.health);getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(p.damage);
        setHealth(p.health);equip();
    }
    private void equip(){
        ItemStack main=projectile==null?new ItemStack(SirinGuardContent.weapon(profile())):ItemStack.EMPTY;
        setItemSlot(EquipmentSlot.MAINHAND,main);
        setItemSlot(EquipmentSlot.OFFHAND,profile()==SirinGuardProfile.SWORDS?new ItemStack(SirinGuardContent.SWORD.get()):ItemStack.EMPTY);
        for(EquipmentSlot slot:EquipmentSlot.values())setDropChance(slot,0);
    }
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor world,DifficultyInstance difficulty,MobSpawnType reason,SpawnGroupData data){
        var result=super.finalizeSpawn(world,difficulty,reason,data);
        configure(SirinGuardProfile.byId(random.nextInt(3)),blockPosition());return result;
    }
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean removeWhenFarAway(double distance){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource source){return false;}
    @Override public boolean isAlliedTo(Entity e){return e instanceof SirinGuard||e instanceof org.slavicmyths.entity.boss.end.sirin.Sirin||super.isAlliedTo(e);}
    @Override public boolean hurt(DamageSource source,float amount){return !(source.getEntity() instanceof SirinGuard)&&super.hurt(source,amount);}
    private boolean valid(LivingEntity e){
        return e instanceof Player p&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&p.level()==level()
            &&distanceToSqr(p)<=24*24&&home!=null&&Vec3.atBottomCenterOf(home).distanceToSqr(p.position())<=CHASE_RADIUS*CHASE_RADIUS;
    }
    @Override public void aiStep(){
        super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive()||isNoAi())return;
        if(home==null){configure(SirinGuardProfile.byId(random.nextInt(3)),blockPosition());}
        if(projectile!=null){
            var e=w.getEntity(projectile);
            if(++projectileAge>180||e==null||!e.isAlive()){
                if(e instanceof WeaponProjectile shot)shot.discard();
                projectile=null;projectileAge=0;equip();
            }
        }
        if(cooldown>0)cooldown--;
        if(w.getDifficulty()==Difficulty.PEACEFUL){setTarget(null);cancelCast();}
        else if(tickCount%10==Math.floorMod(getId(),10)){
            Player best=null;double d=24*24;
            for(var p:w.players())if(valid(p)&&hasLineOfSight(p)&&distanceToSqr(p)<d){best=p;d=distanceToSqr(p);}
            setTarget(best);
        }
        var target=getTarget();if(!valid(target)){setTarget(null);target=null;cancelCast();}
        var anchor=Vec3.atBottomCenterOf(home);
        if(position().distanceToSqr(anchor)>CHASE_RADIUS*CHASE_RADIUS){
            setTarget(null);cancelCast();setNoGravity(true);entityData.set(RESTING,false);steer(w,anchor,.36);return;
        }
        if(target!=null){
            restTicks=0;entityData.set(RESTING,false);setNoGravity(true);
            var p=profile();var aim=target.position().add(0,Math.max(0,target.getBbHeight()*.5-getBbHeight()*.5),0);
            look(target.position().add(0,target.getBbHeight()*.5,0));
            double distance=distanceTo(target);
            if(cast>0){
                int elapsed=cast++;
                if(p==SirinGuardProfile.SPEAR&&elapsed>=8&&elapsed<=16)steer(w,aim,.65);
                else setDeltaMovement(getDeltaMovement().scale(.45));
                if(p.hitAt(elapsed)&&hasLineOfSight(target)&&valid(target)){
                    if(p==SirinGuardProfile.TRIDENT&&projectile==null&&distance<=p.reach)throwTrident(w,target);
                    else if(p!=SirinGuardProfile.TRIDENT&&distance<=p.reach)target.hurt(damageSources().mobAttack(this),p.damage);
                    w.sendParticles(ParticleTypes.CRIT,getX(),getEyeY(),getZ(),8,.3,.3,.3,.05);
                }
                if(cast>p.windup){cancelCast();cooldown=p.cooldown;}else entityData.set(CAST,cast);
                return;
            }
            if(cooldown==0&&projectile==null&&distance<=p.reach&&hasLineOfSight(target)){
                cast=1;entityData.set(CAST,1);playSound(SoundEvents.PLAYER_ATTACK_SWEEP,.6F,1.25F);return;
            }
            double desired=p==SirinGuardProfile.TRIDENT?9:2;
            if(distance>desired)steer(w,aim,p.speed*1.25);
            else if(distance<desired-1)steer(w,position().add(position().subtract(aim).normalize().scale(3)),p.speed*.8);
            else setDeltaMovement(getDeltaMovement().scale(.7));
            return;
        }
        if(restTicks>0){if(--restTicks>0&&onGround()){setDeltaMovement(0,0,0);return;}restTicks=0;entityData.set(RESTING,false);setNoGravity(true);}
        if(onGround()&&tickCount%100==Math.floorMod(getId(),100)){restTicks=40+random.nextInt(60);setNoGravity(false);entityData.set(RESTING,true);return;}
        setNoGravity(true);
        if(destination==null||--retry<=0||position().distanceToSqr(destination)<1){
            retry=50+random.nextInt(50);destination=null;
            for(int i=0;i<8;i++){
                Vec3 pos=anchor.add(random.nextInt(25)-12,random.nextInt(9)-3,random.nextInt(25)-12);
                if(pos.distanceToSqr(anchor)<=PATROL_RADIUS*PATROL_RADIUS&&clear(w,pos.subtract(position()))){destination=pos;break;}
            }
        }
        // steer() may invalidate the shared destination when both forward and upward movement are blocked.
        // Look only at the stable target of this tick; never read the cleared field after steering.
        Vec3 patrolAim=destination;
        if(patrolAim!=null){
            steer(w,patrolAim,profile().speed*.7);
            if(destination!=null)look(patrolAim);
        }else setDeltaMovement(getDeltaMovement().scale(.6));
    }
    private void cancelCast(){if(cast>0){cast=0;entityData.set(CAST,0);cooldown=Math.max(cooldown,12);}}
    private void throwTrident(ServerLevel w,LivingEntity target){
        var shot=new WeaponProjectile(w,this,new ItemStack(SirinGuardContent.TRIDENT.get()),false,false);
        shot.configurePairThrow(profile().damage);shot.setNoGravity(true);
        Vec3 aim=target.getEyePosition().subtract(shot.position());shot.shoot(aim.x,aim.y,aim.z,1.35F,.4F);
        if(w.addFreshEntity(shot)){projectile=shot.getUUID();projectileAge=0;equip();playSound(SoundEvents.TRIDENT_THROW.value(),.7F,1.1F);}
    }
    private boolean clear(ServerLevel w,Vec3 offset){
        AABB box=getBoundingBox().move(offset);
        if(box.minY<w.getMinBuildHeight()||box.maxY>=w.getMaxBuildHeight())return false;
        for(int x=Mth.floor(box.minX)>>4;x<=Mth.floor(box.maxX)>>4;x++)for(int z=Mth.floor(box.minZ)>>4;z<=Mth.floor(box.maxZ)>>4;z++)
            if(!w.hasChunkAt(new BlockPos(x<<4,Mth.floor(box.minY),z<<4)))return false;
        return w.noCollision(this,box);
    }
    private void steer(ServerLevel w,Vec3 aim,double speed){
        Vec3 delta=aim.subtract(position());if(delta.lengthSqr()<.05){setDeltaMovement(getDeltaMovement().scale(.65));return;}
        Vec3 next=getDeltaMovement().scale(.6).add(delta.normalize().scale(speed*.4));
        if(!clear(w,next)){
            Vec3 up=new Vec3(0,.18,0);if(clear(w,up))next=up;else{next=Vec3.ZERO;destination=null;retry=0;}
        }
        setDeltaMovement(next);
    }
    private void look(Vec3 aim){if(aim==null)return;Vec3 d=aim.subtract(position());if(d.horizontalDistanceSqr()<.001)return;
        setYRot(Mth.approachDegrees(getYRot(),(float)Math.toDegrees(Math.atan2(-d.x,d.z)),12));yBodyRot=getYRot();yHeadRot=getYRot();}
    @Override public void die(DamageSource source){
        if(level() instanceof ServerLevel w&&projectile!=null&&w.getEntity(projectile) instanceof WeaponProjectile shot)shot.discard();
        cancelCast();super.die(source);
    }
    @Override public void addAdditionalSaveData(CompoundTag tag){
        super.addAdditionalSaveData(tag);tag.putInt("SirinProfile",profile().id);
        if(home!=null)tag.putLong("SirinHome",home.asLong());if(projectile!=null){tag.putUUID("SirinProjectile",projectile);tag.putInt("SirinProjectileAge",projectileAge);}
    }
    @Override public void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);entityData.set(PROFILE,SirinGuardProfile.byId(tag.getInt("SirinProfile")).id);
        home=tag.contains("SirinHome")?BlockPos.of(tag.getLong("SirinHome")):blockPosition();
        projectile=tag.hasUUID("SirinProjectile")?tag.getUUID("SirinProjectile"):null;projectileAge=tag.getInt("SirinProjectileAge");
        cast=0;cooldown=20;setNoGravity(true);equip();
    }
}
