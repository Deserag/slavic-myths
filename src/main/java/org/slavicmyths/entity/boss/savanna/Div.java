package org.slavicmyths.entity.boss.savanna;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.CreatureHealthBalance;

public final class Div extends PathfinderMob {
    public static final int MAX_HP=1600, IDLE=0, CLAW=1, DOUBLE=2, WING=3, GRAB=4, TAIL=5, CURSED_CLAW=6, FEATHER=7, FAN=8, SCREAM=9, GAZE=10, GROUND=11, DIVE=12, FATE=13;
    private static final int[] COOLDOWN={0,60,140,180,500,160,240,80,200,320,400,480,440,0};
    private static final int[] DURATION={0,26,40,34,72,30,30,30,38,44,48,36,90,54};
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(Div.class,EntityDataSerializers.INT), AGE=SynchedEntityData.defineId(Div.class,EntityDataSerializers.INT), PHASE=SynchedEntityData.defineId(Div.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FATE_CHARGE=SynchedEntityData.defineId(Div.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FLYING=SynchedEntityData.defineId(Div.class,EntityDataSerializers.BOOLEAN);
    private final ServerBossEvent bar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.div","Див"),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
    private final long[] ready=new long[14];
    public static int phaseFor(float hp){return hp<=560?3:hp<=1120?2:1;}
    private final DivHazards hazards=new DivHazards(this,this::valid,this::mouth,this::damage,this::lookup,this::inRange,this::hit,this::particleLine,this::ring,this::start);
    private UUID locked;
    private final DivAttackExecution combat=new DivAttackExecution(this);
    private int delay,airTicks;
    private long roamAt;
    private Vec3 patrolPoint;
    private long patrolUntil;
    public Div(EntityType<? extends Div> type,Level world){super(type,world);setPersistenceRequired();xpReward=0;}
    public static AttributeSupplier.Builder attributes(){return org.slavicmyths.entity.boss.savanna.rules.SavannaBossAttributes.div();}
    @Override public float getMaxHealth(){return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
    @Override public double getAttributeValue(net.minecraft.core.Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)?CreatureHealthBalance.uncappedMaximum(getAttribute(a)):super.getAttributeValue(a);}
    @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(ACTION,0);b.define(AGE,0);b.define(PHASE,1);b.define(FLYING,false);b.define(FATE_CHARGE,0);}
    public int action(){return entityData.get(ACTION);} public int actionAge(){return entityData.get(AGE);} public int phase(){return entityData.get(PHASE);} public boolean flying(){return entityData.get(FLYING);} public int fateCharge(){return entityData.get(FATE_CHARGE);}
    public static int duration(int a){return a>=0&&a<DURATION.length?DURATION[a]:1;}
    @Override public int getMaxSpawnClusterSize(){return 1;}
    @Override public Component getName(){return hasCustomName()?super.getName():Component.translatableWithFallback(getType().getDescriptionId(),"Див");}
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor w,DifficultyInstance d,MobSpawnType reason,SpawnGroupData data){SpawnGroupData result=super.finalizeSpawn(w,d,reason,data);setHealth(MAX_HP);return result;}
    private boolean valid(LivingEntity x){return org.slavicmyths.entity.boss.savanna.ai.SavannaTargeting.ordinary(this,x,v->!(v instanceof Div));}
    private List<LivingEntity> candidates(ServerLevel w){return org.slavicmyths.entity.boss.savanna.ai.SavannaTargeting.nearby(this,w,this::valid);}
    private LivingEntity lookup(ServerLevel w,UUID id){return org.slavicmyths.entity.boss.savanna.ai.SavannaTargeting.resolve(w,id,this::valid);}
    @Override public boolean hurt(DamageSource s,float amount){boolean hit=super.hurt(s,amount);if(hit&&!level().isClientSide&&s.getEntity() instanceof LivingEntity x&&valid(x))setTarget(x);return hit;}
    Vec3 front(){return org.slavicmyths.entity.boss.savanna.ai.SavannaMovement.forward(getYRot());}
    private static Vec3 flat(Vec3 v){return org.slavicmyths.entity.boss.savanna.ai.SavannaMovement.flat(v);}
    void face(Vec3 p){float y=org.slavicmyths.entity.boss.savanna.ai.SavannaMovement.yaw(position(),p);setYRot(y);yBodyRot=y;setYHeadRot(y);}
    Vec3 mouth(){return position().add(0,7.6,0).add(front().scale(1.7));}
    boolean inRange(LivingEntity x,double r){return x!=null&&x.getBoundingBox().getCenter().distanceToSqr(position().add(0,2.1,0))<=r*r;}
    private float damage(float v){return v*(phase()==3?1.2F:1F);}
    boolean hit(LivingEntity x,float amount,boolean curse,double kb){if(!valid(x)||!hasLineOfSight(x))return false;if(!x.hurt(damageSources().mobAttack(this),damage(amount)))return false;if(kb>0)x.knockback(kb,getX()-x.getX(),getZ()-x.getZ());if(curse)mark(x);return true;}
    private void mark(LivingEntity x){hazards.mark(x);}
    void area(List<LivingEntity> xs,double r,double min,double max,float dmg,boolean curse,double kb){for(LivingEntity x:xs){double dot=front().dot(flat(x.position().subtract(position())));if(inRange(x,r)&&dot>=min&&dot<=max)hit(x,dmg,curse,kb);}}
    private void start(int a,LivingEntity t){entityData.set(ACTION,a);entityData.set(AGE,0);locked=t.getUUID();combat.begin(a,t);getNavigation().stop();ready[a]=level().getGameTime()+(phase()==3?(int)(COOLDOWN[a]*.75):COOLDOWN[a]);playSound(SoundEvents.PHANTOM_AMBIENT,1.8F,.65F);}
    void finish(){combat.clearCapture();patrolPoint=null;locked=null;entityData.set(ACTION,IDLE);entityData.set(AGE,0);delay=10;setNoGravity(false);entityData.set(FLYING,false);}
    @Override public boolean causeFallDamage(float distance,float multiplier,DamageSource source){return false;}
    void fly(Vec3 target,double speed){org.slavicmyths.entity.boss.savanna.ai.SavannaMovement.fly(this,target,speed,value->entityData.set(FLYING,value));}
    void particleLine(ServerLevel w,Vec3 a,Vec3 b){int count=Math.min(48,Math.max(1,(int)(a.distanceTo(b)*2)));for(int i=0;i<=count;i++){Vec3 v=a.lerp(b,i/(double)count);w.sendParticles(ParticleTypes.WITCH,v.x,v.y,v.z,1,0,0,0,0);}}
    void ring(ServerLevel w,Vec3 pos,double r){for(int i=0;i<32;i++){double a=i*Math.PI/16;w.sendParticles(ParticleTypes.WITCH,pos.x+r*Math.cos(a),pos.y+.15,pos.z+r*Math.sin(a),1,0,0,0,0);}}
    void shoot(LivingEntity t,int count,float dmg,boolean curse){hazards.shoot(t,count,dmg,curse);}
    private int choose(ServerLevel w,LivingEntity t){return org.slavicmyths.entity.boss.savanna.ai.DivAttackSelection.choose(this,w,t,a->ready[a],this::front);}
    @Override public void tick(){super.tick();if(!(level() instanceof ServerLevel w)||!isAlive()||isNoAi())return;if(w.getDifficulty()==Difficulty.PEACEFUL){discard();return;}entityData.set(PHASE,phaseFor(getHealth()));bar.setProgress(Math.clamp(getHealth()/getMaxHealth(),0,1));
        if(tickCount%20==0){Set<ServerPlayer> viewers=new HashSet<>();for(ServerPlayer p:w.players())if(!p.isSpectator()&&distanceToSqr(p)<=64*64)viewers.add(p);for(ServerPlayer p:List.copyOf(bar.getPlayers()))if(!viewers.contains(p))bar.removePlayer(p);for(ServerPlayer p:viewers)if(!bar.getPlayers().contains(p))bar.addPlayer(p);}
        var xs=candidates(w);hazards.tickShots(w);hazards.tickZones(w,xs);hazards.tickDoom(w);entityData.set(FATE_CHARGE,hazards.fateCharge(w));
        LivingEntity t=getTarget();if(!valid(t)||distanceToSqr(t)>4096){t=xs.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);setTarget(t);}
        if(action()!=IDLE){advance(w,lookup(w,locked),xs);return;}
        if(delay>0)delay--;
        if(t==null){
            long now=w.getGameTime();
            if(tickCount%60==0){LivingEntity prey=w.getEntitiesOfClass(SavannaAnimal.class,getBoundingBox().inflate(40),x->valid(x)&&(x.getType()==org.slavicmyths.registry.ModEntities.SAIGA.get()||x.getType()==org.slavicmyths.registry.ModEntities.JAYRAN.get()||x.getType()==org.slavicmyths.registry.ModEntities.TARPAN.get())).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);if(prey!=null){setTarget(prey);return;}}
            if(patrolPoint!=null){if(now>=patrolUntil||position().distanceToSqr(patrolPoint)<2){patrolPoint=null;setNoGravity(false);entityData.set(FLYING,false);setDeltaMovement(Vec3.ZERO);}else{face(patrolPoint);fly(patrolPoint,.38);}return;}
            if(now>=roamAt){roamAt=now+240;BlockPos p=blockPosition().offset(random.nextInt(41)-20,0,random.nextInt(41)-20);if(w.hasChunkAt(p)){p=w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,p);if(random.nextBoolean()&&w.canSeeSky(blockPosition())){patrolPoint=Vec3.atBottomCenterOf(p).add(0,10,0);patrolUntil=now+100;}else getNavigation().moveTo(p.getX()+.5,p.getY(),p.getZ()+.5,1);}}return;}
        if(patrolPoint!=null){patrolPoint=null;setNoGravity(false);entityData.set(FLYING,false);}
        if(delay==0){int a=choose(w,t);if(a!=IDLE){start(a,t);return;}}
        getLookControl().setLookAt(t,30,30);if(tickCount%8==0)getNavigation().moveTo(t,1.35);
    }
    void attackAge(int value){entityData.set(AGE,value);}
    void groundAttack(ServerLevel w,Vec3 aim){hazards.ground(w,aim);}
    private void advance(ServerLevel w,LivingEntity t,List<LivingEntity> xs){combat.advance(w,t,xs);}
    @Override public void die(DamageSource s){super.die(s);bar.removeAllPlayers();hazards.clear();combat.clearCapture();}
    @Override public void remove(RemovalReason r){bar.removeAllPlayers();super.remove(r);}
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);org.slavicmyths.entity.boss.savanna.persistence.SavannaBossSaveData.writeDiv(n,ready);CreatureHealthBalance.mark(n);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);org.slavicmyths.entity.boss.savanna.persistence.SavannaBossSaveData.readDiv(n,ready);finish();}
}
