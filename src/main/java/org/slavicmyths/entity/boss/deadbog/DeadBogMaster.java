package org.slavicmyths.entity.boss.deadbog;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.entity.boss.seasonal.ai.SeasonalTargeting;
import org.slavicmyths.world.biomes.OverworldBiomeCatalog;
import org.slavicmyths.world.regions.deadbog.*;
import static org.slavicmyths.entity.boss.deadbog.DeadBogBossRules.*;

/** Native persistent giant tree; no arena, terrain edits, regeneration or spawned reinforcements. */
public final class DeadBogMaster extends Monster {
    public static final int DORMANT=0,WAKING=1,ACTIVE=2,WINDUP=3,RECOVER=4;
    private static final EntityDataAccessor<Integer> STATE=SynchedEntityData.defineId(DeadBogMaster.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FORM=SynchedEntityData.defineId(DeadBogMaster.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SKILL=SynchedEntityData.defineId(DeadBogMaster.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BROKEN=SynchedEntityData.defineId(DeadBogMaster.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(DeadBogMaster.class,EntityDataSerializers.LONG);
    private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatable("entity.slavicmyths.deadbog_master"),BossEvent.BossBarColor.GREEN,BossEvent.BossBarOverlay.PROGRESS);
    private Vec3 anchor,aim=Vec3.ZERO,mark;
    private UUID locked;
    private int cooldown=45,cursor,idle,groveUses,skyCooldown;
    public DeadBogMaster(EntityType<? extends DeadBogMaster> type,Level world){
        super(type,world);setHealth(getMaxHealth());bar.setVisible(false);
    }
    public static AttributeSupplier.Builder attributes(){
        return createMonsterAttributes().add(Attributes.MAX_HEALTH,MAX_HP).add(Attributes.ARMOR,18)
            .add(Attributes.ATTACK_DAMAGE,22).add(Attributes.MOVEMENT_SPEED,.18)
            .add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.FOLLOW_RANGE,TARGET_RANGE);
    }
    @Override public float getMaxHealth(){
        var attribute=getAttribute(Attributes.MAX_HEALTH);
        return attribute==null?MAX_HP:(float)CreatureHealthBalance.uncappedMaximum(attribute);
    }
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){
        super.defineSynchedData(builder);builder.define(STATE,DORMANT);builder.define(FORM,1);
        builder.define(SKILL,0);builder.define(BROKEN,0);builder.define(START,0L);
    }
    public int state(){return entityData.get(STATE);}
    public int form(){return entityData.get(FORM);}
    public int broken(){return entityData.get(BROKEN);}
    public Skill skill(){return Skill.byId(entityData.get(SKILL));}
    public float age(float partial){return Math.max(0,level().getGameTime()-entityData.get(START)+partial);}
    public float awake(float partial){
        if(state()==DORMANT)return 0;
        if(state()!=WAKING)return 1;
        float t=Math.clamp(age(partial)/WAKE,0,1);return t*t*(3-2*t);
    }
    private void enter(int state){entityData.set(START,level().getGameTime());entityData.set(STATE,state);}
    private SoundEvent cue(DeadBogSounds.Cue c){return DeadBogSounds.sound(DeadBogSounds.Voice.MASTER,c);}
    private void voice(DeadBogSounds.Cue c,float volume){playSound(cue(c),volume,1);}
    @Override protected SoundEvent getAmbientSound(){return state()==DORMANT?null:cue(DeadBogSounds.Cue.AMBIENT);}
    @Override protected SoundEvent getHurtSound(DamageSource source){return cue(DeadBogSounds.Cue.HURT);}
    @Override protected SoundEvent getDeathSound(){return cue(DeadBogSounds.Cue.DEATH);}
    @Override public int getAmbientSoundInterval(){return 240;}
    @Override public boolean isPushable(){return false;}
    @Override public int getMaxSpawnClusterSize(){return 1;}
    @Override public boolean removeWhenFarAway(double distance){return state()==DORMANT&&getHealth()>=getMaxHealth();}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override public void onRemovedFromLevel(){bar.removeAllPlayers();super.onRemovedFromLevel();}
    private Vec3 home(){return anchor==null?position():anchor;}
    private double horizontal(Vec3 p){return Math.hypot(p.x-getX(),p.z-getZ());}
    private boolean eligible(Player player){
        return SeasonalTargeting.base(this,player)&&distanceToSqr(player)<=TARGET_RANGE*TARGET_RANGE
            &&player.position().distanceToSqr(home())<=LEASH*LEASH;
    }
    private List<Player> players(){return SeasonalTargeting.nearby(this,TARGET_RANGE,this::eligible);}
    private void stop(){getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);}
    private void clear(){entityData.set(SKILL,0);locked=null;mark=null;stop();}
    private void wake(){if(state()!=DORMANT)return;setPersistenceRequired();enter(WAKING);voice(DeadBogSounds.Cue.AWAKEN,1.8F);}
    private void face(Vec3 position){
        Vec3 delta=position.subtract(this.position()).multiply(1,0,1);
        if(delta.lengthSqr()<.001)return;
        aim=delta.normalize();float yaw=(float)Math.toDegrees(Math.atan2(-aim.x,aim.z));
        setYRot(yaw);setYBodyRot(yaw);setYHeadRot(yaw);
    }
    @Override public boolean hurt(DamageSource source,float amount){
        if(source.is(DamageTypes.FALL))return false;
        boolean hit=super.hurt(source,source.is(DamageTypes.FREEZE)?amount*1.5F:amount);
        if(hit&&isAlive()&&!level().isClientSide&&state()==DORMANT){
            if(anchor==null)anchor=position();
            if(source.getEntity() instanceof Player p&&eligible(p))setTarget(p);
            wake();
        }
        return hit;
    }
    private boolean air(Player p){return p.isFallFlying()||p.getY()-getY()>6&& !p.onGround();}
    private void begin(Skill skill,Player target){
        clear();face(target.position());locked=target.getUUID();mark=target.position();
        entityData.set(SKILL,skill.ordinal());enter(WINDUP);voice(DeadBogSounds.Cue.WINDUP,1.35F);
        if(skill==Skill.SKY_LASH)skyCooldown=100;
    }
    @Override public void aiStep(){
        super.aiStep();
        if(!(level() instanceof ServerLevel world)||!isAlive())return;
        if(world.getDifficulty()==Difficulty.PEACEFUL){discard();return;}
        if(anchor==null)anchor=position();
        int old=form(),next=Math.max(old,DeadBogBossRules.phase(getHealth()));
        if(next!=old){
            entityData.set(FORM,next);
            getAttribute(Attributes.ARMOR).setBaseValue(next==2?15:9);
            if(state()!=DORMANT&&state()!=WAKING){clear();enter(ACTIVE);cooldown=40;}
            voice(DeadBogSounds.Cue.AWAKEN,1.6F);debris(world,35);
        }
        int broken=Math.max(broken(),DeadBogBossRules.brokenBranches(getHealth()));
        if(broken>broken()){entityData.set(BROKEN,broken);debris(world,24);voice(DeadBogSounds.Cue.HURT,1.2F);}
        bar.setProgress(Math.clamp(getHealth()/getMaxHealth(),0,1));
        bar.setName(getTypeName().copy().append(" • ").append(Component.translatable("deadbog.master.phase."+form())));
        bar.setVisible(state()!=DORMANT);
        if(skyCooldown>0)skyCooldown--;
        if(tickCount%10==0){
            if(!(getTarget() instanceof Player p)||!eligible(p))setTarget(null);
            if(getTarget()==null){
                var nearest=players().stream().filter(p->state()!=DORMANT||distanceToSqr(p)<=22*22)
                    .filter(this::hasLineOfSight).min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
                setTarget(nearest);
            }
        }
        Player target=getTarget() instanceof Player p&&eligible(p)?p:null;
        if(state()==DORMANT){stop();if(target!=null)wake();return;}
        if(state()==WAKING){stop();if(age(0)>=WAKE){enter(ACTIVE);cooldown=30;}return;}
        if(state()==WINDUP){
            stop();if(tickCount%5==0)telegraph(world);
            if(age(0)>=skill().windup){Skill current=skill();enter(RECOVER);resolve(world,current);}
            return;
        }
        if(state()==RECOVER){
            stop();if(age(0)>=RECOVERY){clear();enter(ACTIVE);cooldown=DeadBogBossRules.cooldown(form());}return;
        }
        if(target==null){
            if(idle++==0)clear();
            if(position().distanceToSqr(home())>9){
                if(tickCount%20==0)getNavigation().moveTo(home().x,home().y,home().z,.65);
            }else stop();
            // Never heal or reset a completed phase when combat ends.
            if(idle>240&&position().distanceToSqr(home())<16){clear();enter(DORMANT);}
            return;
        }
        idle=0;if(cooldown>0)cooldown--;
        if(horizontal(target.position())<=12)stop();
        else if(tickCount%10==0){
            if(position().distanceToSqr(home())<LEASH*LEASH)getNavigation().moveTo(target,form()==3?1.15:.85);
            else getNavigation().moveTo(home().x,home().y,home().z,.65);
        }
        if(tickCount%24==0&&getDeltaMovement().horizontalDistanceSqr()>.003)voice(DeadBogSounds.Cue.STEP,1.3F);
        if(cooldown>0)return;
        if(air(target)&&skyCooldown==0&&horizontal(target.position())<=Skill.SKY_LASH.reach&&target.getY()-getY()<=36){
            begin(Skill.SKY_LASH,target);return;
        }
        Skill choice=rotation(form(),cursor);
        if(choice==Skill.AWAKEN_GROVE&&groveUses>=2)choice=Skill.ROOT_GRASP;
        if(horizontal(target.position())<=choice.reach&&target.getY()-getY()<=22&&hasLineOfSight(target)){
            cursor++;begin(choice,target);
        }else if(horizontal(target.position())<=Skill.ROOT_GRASP.reach&&hasLineOfSight(target)){
            cursor++;begin(Skill.ROOT_GRASP,target);
        }
    }
    private void debris(ServerLevel w,int count){
        w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,DeadBogContent.get("deadbog_rotten_log").defaultBlockState()),
            getX(),getY()+12,getZ(),count,4,4,4,.09);
    }
    private void telegraph(ServerLevel w){
        if(mark==null)return;
        // Mark a fixed threatened position; no tracking after windup begins.
        if(skill()==Skill.ROOT_SLAM||skill()==Skill.ROOT_GRASP||skill()==Skill.HEART_SHOCK){
            double radius=skill()==Skill.ROOT_GRASP?3.5:skill()==Skill.ROOT_SLAM?5:7;
            for(int i=0;i<16;i++){
                double a=i*Math.PI/8,x=mark.x+Math.cos(a)*radius,z=mark.z+Math.sin(a)*radius;
                BlockPos column=BlockPos.containing(x,mark.y,z);
                if(!w.hasChunkAt(column))continue;
                int y=w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,column.getX(),column.getZ());
                w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,x,y+.15,z,1,0,0,0,0);
            }
        }else w.sendParticles(ParticleTypes.ASH,getX(),getY()+12,getZ(),10,3,3,3,.01);
    }
    private void resolve(ServerLevel w,Skill attack){
        voice(DeadBogSounds.Cue.ATTACK,1.6F);debris(w,28);
        if(attack==Skill.AWAKEN_GROVE){
            if(groveUses>=2)return;groveUses++;
            Player target=SeasonalTargeting.resolve(this,locked,this::eligible);
            if(target==null)return;
            w.getEntitiesOfClass(DeadBogLivingTree.class,getBoundingBox().inflate(26),
                tree->tree.isAlive()&&tree.phase()==DeadBogLivingTree.DORMANT&&tree.distanceToSqr(this)<=26*26)
                .stream().sorted(Comparator.comparingDouble(this::distanceToSqr)).limit(3)
                .forEach(tree->tree.awakenFromMaster(target));
            return;
        }
        if(mark==null)return;
        for(Player player:players()){
            double dx=player.getX()-getX(),dz=player.getZ()-getZ(),dy=player.getY()-getY();
            if(horizontal(player.position())>attack.reach||dy< -3||dy>(attack==Skill.SKY_LASH?36:20)||!hasLineOfSight(player))continue;
            Vec3 direction=new Vec3(dx,0,dz).normalize();
            double offset=Math.hypot(player.getX()-mark.x,player.getZ()-mark.z);
            boolean hit=switch(attack){
                case SWEEP->aim.dot(direction)>=.15;
                case ROOT_SLAM->offset<=5&&Math.abs(player.getY()-mark.y)<=3;
                case ROOT_GRASP->offset<=3.5&&Math.abs(player.getY()-mark.y)<=4;
                case HEART_SHOCK->offset<=7&&Math.abs(player.getY()-mark.y)<=5;
                case SKY_LASH->air(player)&&aim.dot(direction)>=.45&&player.position().distanceToSqr(mark)<=64;
                default->false;
            };
            if(!hit||!player.hurt(damageSources().mobAttack(this),attack.damage))continue;
            if(attack==Skill.ROOT_GRASP){
                player.knockback(1.25,dx,dz);player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,70,1));
            }else if(attack==Skill.SKY_LASH){
                player.stopFallFlying();player.push(0,-.8,0);player.hurtMarked=true;
            }else{
                player.knockback(attack==Skill.HEART_SHOCK?1.7:1.15,-dx,-dz);
                if(attack==Skill.ROOT_SLAM){player.push(0,.4,0);player.hurtMarked=true;}
            }
        }
    }
    @Override public void die(DamageSource source){if(dead)return;clear();bar.removeAllPlayers();super.die(source);}
    @Override protected void tickDeath(){
        deathTime++;stop();
        if(level() instanceof ServerLevel world){
            if(deathTime%5==0)debris(world,18);
            if(deathTime>=70)remove(RemovalReason.KILLED);
        }
    }
    public float deathAge(float partial){return deathTime+partial;}
    @Override public void addAdditionalSaveData(CompoundTag tag){
        super.addAdditionalSaveData(tag);tag.putInt("BogForm",form());tag.putBoolean("BogAwake",state()!=DORMANT);
        tag.putInt("BogGroveUses",groveUses);tag.putInt("BogCursor",cursor);tag.putInt("BogBroken",broken());
        if(anchor!=null){tag.putDouble("BogX",anchor.x);tag.putDouble("BogY",anchor.y);tag.putDouble("BogZ",anchor.z);}
    }
    @Override public void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);
        int phase=Math.max(DeadBogBossRules.phase(getHealth()),Math.clamp(tag.getInt("BogForm"),1,3));
        entityData.set(FORM,phase);entityData.set(BROKEN,Math.max(Math.clamp(tag.getInt("BogBroken"),0,5),DeadBogBossRules.brokenBranches(getHealth())));
        getAttribute(Attributes.ARMOR).setBaseValue(phase==1?18:phase==2?15:9);
        groveUses=Math.clamp(tag.getInt("BogGroveUses"),0,2);cursor=Math.max(0,tag.getInt("BogCursor"));
        if(tag.contains("BogX"))anchor=new Vec3(tag.getDouble("BogX"),tag.getDouble("BogY"),tag.getDouble("BogZ"));
        clear();enter(tag.getBoolean("BogAwake")?ACTIVE:DORMANT);cooldown=50;
    }
    public static boolean canSpawn(EntityType<DeadBogMaster> type,ServerLevelAccessor world,MobSpawnType reason,BlockPos pos,RandomSource random){
        if(!world.getLevel().dimension().equals(Level.OVERWORLD)||world.getDifficulty()==Difficulty.PEACEFUL
            ||!world.getBiome(pos).is(OverworldBiomeCatalog.DEAD_BOG)||!world.canSeeSky(pos)
            ||!DeadBogSpawnPolicy.validHeight(pos.getY(),world.getMaxBuildHeight())||random.nextInt(18)!=0)return false;
        if(!(world instanceof ServerLevel server))return false;
        if(!server.getEntitiesOfClass(DeadBogMaster.class,new net.minecraft.world.phys.AABB(pos).inflate(128),DeadBogMaster::isAlive).isEmpty())return false;
        // Exact body footprint: flat dry central footing, one-block dry depressions
        // permitted at the perimeter. Non-colliding vegetation is not a wall.
        return DeadBogSpawnPolicy.validFootprint(new DeadBogSpawnPolicy.Columns(){
            public boolean eligible(int dx,int dz){
                BlockPos p=pos.offset(dx,0,dz);
                return world.hasChunkAt(p)&&server.getWorldBorder().isWithinBounds(p)
                    &&world.getBiome(p).is(OverworldBiomeCatalog.DEAD_BOG);
            }
            public int supportDepth(int dx,int dz){
                BlockPos p=pos.offset(dx,-1,dz);
                var state=world.getBlockState(p);
                if(!state.getFluidState().isEmpty())return 0;
                if(state.isFaceSturdy(world,p,Direction.UP))return 1;
                // Do not mistake fences, slabs, liquid or other obstructions for a safe hollow.
                if(!state.getCollisionShape(world,p).isEmpty())return 0;
                BlockPos below=p.below();
                var lower=world.getBlockState(below);
                return lower.getFluidState().isEmpty()&&lower.isFaceSturdy(world,below,Direction.UP)?2:0;
            }
            public boolean clear(int dx,int dz,int dy){
                BlockPos p=pos.offset(dx,dy,dz);
                var state=world.getBlockState(p);
                return state.isAir()||state.getFluidState().isEmpty()&&state.getCollisionShape(world,p).isEmpty();
            }
        });
    }
}
