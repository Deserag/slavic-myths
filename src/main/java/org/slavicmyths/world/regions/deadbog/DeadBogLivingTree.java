package org.slavicmyths.world.regions.deadbog;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.world.biomes.OverworldBiomeCatalog;

/** One entity per tree. No replacement of natural log blocks, no global player or chunk scans. */
public final class DeadBogLivingTree extends PathfinderMob {
    public static final int DORMANT=0, WAKING=1, ACTIVE=2, WINDUP=3, RECOVERY=4, SLEEPING=5;
    public static final int WAKE_TICKS=30, SLEEP_TICKS=40;
    private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(DeadBogLivingTree.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CLOCK=SynchedEntityData.defineId(DeadBogLivingTree.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK=SynchedEntityData.defineId(DeadBogLivingTree.class,EntityDataSerializers.INT);
    private int idle, cooldown, sequence;
    public DeadBogLivingTree(EntityType<? extends DeadBogLivingTree> type, Level level){super(type,level);}
    public boolean willow(){return getType()==ModEntities.AWAKENED_WILLOW.get();}
    public static AttributeSupplier.Builder attributes(boolean willow){
        return createMobAttributes().add(Attributes.MAX_HEALTH,willow?120:80)
            .add(Attributes.ARMOR,willow?5:7).add(Attributes.ATTACK_DAMAGE,willow?10:12)
            .add(Attributes.MOVEMENT_SPEED,willow?.17:.21).add(Attributes.KNOCKBACK_RESISTANCE,.85)
            .add(Attributes.FOLLOW_RANGE,willow?26:20);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        super.defineSynchedData(b);b.define(PHASE,DORMANT);b.define(CLOCK,0);b.define(ATTACK,0);
    }
    public int phase(){return entityData.get(PHASE);}
    public int attackKind(){return entityData.get(ATTACK);}
    public int windupTicks(){return willow()?24:18;}
    public float phaseTime(float partial){return Math.max(0,(int)level().getGameTime()-entityData.get(CLOCK)+partial);}
    private void enter(int phase){entityData.set(CLOCK,(int)level().getGameTime());entityData.set(PHASE,phase);}
    public float awakening(float partial){
        return switch(phase()){
            case DORMANT -> 0F;
            case WAKING -> smooth(Math.min(1F,phaseTime(partial)/WAKE_TICKS));
            case SLEEPING -> 1F-smooth(Math.min(1F,phaseTime(partial)/SLEEP_TICKS));
            default -> 1F;
        };
    }
    private static float smooth(float t){return t*t*(3F-2F*t);}
    private DeadBogSounds.Voice voice(){return willow()?DeadBogSounds.Voice.AWAKENED_WILLOW:DeadBogSounds.Voice.CURSED_TREE;}
    private SoundEvent cue(DeadBogSounds.Cue cue){return DeadBogSounds.sound(voice(),cue);}
    private void sound(DeadBogSounds.Cue cue,float volume){playSound(cue(cue),volume,1F);}
    @Override protected SoundEvent getAmbientSound(){return phase()==DORMANT?null:cue(DeadBogSounds.Cue.AMBIENT);}
    @Override protected SoundEvent getHurtSound(DamageSource source){return cue(DeadBogSounds.Cue.HURT);}
    @Override protected SoundEvent getDeathSound(){return cue(DeadBogSounds.Cue.DEATH);}
    @Override public int getAmbientSoundInterval(){return 280;}
    @Override protected boolean shouldDespawnInPeaceful(){return true;}
    @Override public int getMaxSpawnClusterSize(){return 1;}
    @Override public boolean isPushable(){return phase()!=DORMANT&&phase()!=WAKING;}
    @Override public boolean hurt(DamageSource source,float amount){
        // Native freezing only; plant fire/bleeding physiology comes from CreatureProperties.
        boolean hit=super.hurt(source,source.is(DamageTypes.FREEZE)?amount*1.5F:amount);
        if(hit&&isAlive()&&!level().isClientSide&&(phase()==DORMANT||phase()==SLEEPING)){
            if(source.getEntity() instanceof Player p&&valid(p))setTarget(p);
            wake();
        }
        return hit;
    }
    private boolean valid(LivingEntity e){
        return e instanceof Player p&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()
            &&distanceToSqr(p)<(willow()?26*26:20*20);
    }
    public boolean awakenFromMaster(Player target){
        if(level().isClientSide||phase()!=DORMANT||!valid(target)||!hasLineOfSight(target))return false;
        setTarget(target);wake();return true;
    }
    private void wake(){idle=0;enter(WAKING);sound(DeadBogSounds.Cue.AWAKEN,1.0F);}
    private void stop(){getNavigation().stop();Vec3 v=getDeltaMovement();setDeltaMovement(0,v.y,0);}
    private double reach(){return willow()?9.0:4.7;}
    private boolean inReach(LivingEntity target){
        if(!valid(target))return false;
        double dx=target.getX()-getX(),dz=target.getZ()-getZ(),dy=target.getY()-getY();
        return dx*dx+dz*dz<=reach()*reach()&&dy>=-2&&dy<=getBbHeight()+1.5&&hasLineOfSight(target);
    }
    private void face(LivingEntity target){
        var delta=target.position().subtract(position());
        float yaw=(float)(Math.atan2(delta.z,delta.x)*180/Math.PI)-90F;
        setYRot(yaw);setYHeadRot(yaw);yBodyRot=yaw;
    }
    @Override public void aiStep(){
        super.aiStep();
        if(!(level() instanceof ServerLevel world))return;
        if(world.getDifficulty()==Difficulty.PEACEFUL){discard();return;}
        if(!isAlive())return;
        if(cooldown>0)cooldown--;
        int phase=phase();
        if(tickCount%10==0){
            if(!valid(getTarget()))setTarget(null);
            if(getTarget()==null){
                Player candidate=world.getNearestPlayer(this,phase==DORMANT?(willow()?12:8):20);
                if(valid(candidate)&&hasLineOfSight(candidate))setTarget(candidate);
            }
        }
        LivingEntity target=getTarget();
        if(phase==DORMANT){
            stop();
            if(valid(target))wake();
            return;
        }
        if(phase==WAKING){
            stop();
            if(phaseTime(0)>=WAKE_TICKS){enter(ACTIVE);cooldown=10;}
            return;
        }
        if(phase==SLEEPING){
            stop();
            if(valid(target)){wake();return;}
            if(phaseTime(0)>=SLEEP_TICKS)enter(DORMANT);
            return;
        }
        if(phase==WINDUP){
            stop();
            if(phaseTime(0)>=windupTicks()){
                // Transition first: an interrupted/reloaded attack can never resolve twice.
                enter(RECOVERY);cooldown=willow()?48:36;
                strike(world,target);
            }
            return;
        }
        if(phase==RECOVERY){
            stop();
            if(phaseTime(0)>=16)enter(ACTIVE);
            return;
        }
        if(!valid(target)){
            stop();
            if(++idle>=200){setTarget(null);enter(SLEEPING);}
            return;
        }
        idle=0;
        if(inReach(target)){
            stop();face(target);
            if(cooldown==0){
                entityData.set(ATTACK,sequence++%(willow()?3:2));
                enter(WINDUP);sound(DeadBogSounds.Cue.WINDUP,.85F);
            }
        }else if(tickCount%10==0){
            getNavigation().moveTo(target,1.0);
        }
        if(tickCount%18==0&&getDeltaMovement().horizontalDistanceSqr()>.004)
            sound(DeadBogSounds.Cue.STEP,.65F);
    }
    private void strike(ServerLevel world,LivingEntity target){
        sound(DeadBogSounds.Cue.ATTACK,1.0F);
        world.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,DeadBogContent.get("deadbog_rotten_log").defaultBlockState()),
            getX(),getY()+1,getZ(),12,1.0,.4,1.0,.08);
        if(!inReach(target))return;
        Vec3 facing=getLookAngle().multiply(1,0,1).normalize();
        Vec3 direction=target.position().subtract(position()).multiply(1,0,1).normalize();
        if(direction.lengthSqr()>0.01&&facing.dot(direction)<.25)return;
        int kind=attackKind();
        float damage=(float)getAttributeValue(Attributes.ATTACK_DAMAGE);
        if(!target.hurt(damageSources().mobAttack(this),damage))return;
        double dx=target.getX()-getX(),dz=target.getZ()-getZ();
        if(willow()){
            if(kind==0)target.knockback(1.0,-dx,-dz);
            else if(kind==1){target.knockback(.75,dx,dz);target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,45,0));}
            else {target.push(0,.42,0);target.hurtMarked=true;}
        }else if(kind==0)target.knockback(.8,-dx,-dz);
        else {target.knockback(.45,dx,dz);target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,50,1));}
    }
    @Override public void addAdditionalSaveData(CompoundTag tag){
        super.addAdditionalSaveData(tag);tag.putBoolean("TreeAwake",phase()!=DORMANT);
        tag.putInt("TreeSequence",sequence);tag.putInt("TreeCooldown",cooldown);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);sequence=Math.max(0,tag.getInt("TreeSequence"));
        cooldown=Math.clamp(tag.getInt("TreeCooldown"),0,80);
        // Never resume an uncommitted strike after loading.
        enter(tag.getBoolean("TreeAwake")?ACTIVE:DORMANT);cooldown=Math.max(cooldown,20);
    }
    public static boolean canSpawn(EntityType<DeadBogLivingTree> type,ServerLevelAccessor world,MobSpawnType reason,BlockPos pos,RandomSource random){
        if(!world.getLevel().dimension().equals(Level.OVERWORLD)||world.getDifficulty()==Difficulty.PEACEFUL
                ||!world.getBiome(pos).is(OverworldBiomeCatalog.DEAD_BOG)||!world.canSeeSky(pos))return false;
        boolean willow=type==ModEntities.AWAKENED_WILLOW.get();
        if(random.nextInt(willow?5:3)!=0)return false;
        int radius=willow?2:1, height=willow?9:5;
        if(pos.getY()<54||pos.getY()+height>=world.getMaxBuildHeight())return false;
        for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++){
            BlockPos p=pos.offset(x,0,z);
            if(!world.hasChunkAt(p)||!world.getBiome(p).is(OverworldBiomeCatalog.DEAD_BOG))return false;
            BlockState ground=world.getBlockState(p.below());
            if(!ground.isFaceSturdy(world,p.below(),Direction.UP)||!ground.getFluidState().isEmpty())return false;
            for(int y=0;y<height;y++)if(!world.getBlockState(p.above(y)).isAir())return false;
        }
        return true;
    }
}
