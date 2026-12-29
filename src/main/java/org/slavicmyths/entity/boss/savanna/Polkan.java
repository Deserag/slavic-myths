package org.slavicmyths.entity.boss.savanna;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.registry.ModEntities;
public final class Polkan extends PathfinderMob {
    public static final int HERD_SIZE=8,MAX_HP=1200;
    public static final int IDLE=0,THRUST=1,SWEEP=2,CHARGE=3,BOW=4,VOLLEY=5,RUNE_BOW=6,THROW=7,STOMP=8,KICK=9,COMMAND=10,GUARD=11;
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(Polkan.class,EntityDataSerializers.INT),AGE=SynchedEntityData.defineId(Polkan.class,EntityDataSerializers.INT),PHASE=SynchedEntityData.defineId(Polkan.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RUN=SynchedEntityData.defineId(Polkan.class,EntityDataSerializers.BOOLEAN),SPEAR_OUT=SynchedEntityData.defineId(Polkan.class,EntityDataSerializers.BOOLEAN);
    private final ServerBossEvent bar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.polkan","Полкан"),BossEvent.BossBarColor.RED,BossEvent.BossBarOverlay.PROGRESS);
    private final PolkanThreat threat=new PolkanThreat(this,this::valid);
    private final long[] ready=new long[12];
    private final PolkanAttackExecution combat=new PolkanAttackExecution(this);
    private boolean herdCreated;
    private UUID actionTarget;
    private int globalDelay;
    private long nextRoam;
    public Polkan(EntityType<? extends Polkan> t,Level w){super(t,w);setPersistenceRequired();xpReward=0;}
    public static AttributeSupplier.Builder attributes(){return org.slavicmyths.entity.boss.savanna.rules.SavannaBossAttributes.polkan();}
    @Override public float getMaxHealth(){return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
    @Override public double getAttributeValue(Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)?CreatureHealthBalance.uncappedMaximum(getAttribute(a)):super.getAttributeValue(a);}
    @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(ACTION,0);b.define(AGE,0);b.define(PHASE,1);b.define(RUN,false);b.define(SPEAR_OUT,false);}
    public int action(){return entityData.get(ACTION);} public int actionAge(){return entityData.get(AGE);} public int phase(){return entityData.get(PHASE);}
    public boolean running(){return entityData.get(RUN);} public boolean spearOut(){return entityData.get(SPEAR_OUT);}
    @Override public int getMaxSpawnClusterSize(){return 1;}
    @Override public Component getName(){return hasCustomName()?super.getName():Component.translatableWithFallback(getType().getDescriptionId(),"Полкан");}
    public boolean spawnHerd(ServerLevel w,ServerPlayer summoner){return PolkanHerdEncounter.spawn(this,w,summoner,herdCreated,()->herdCreated=true);}
    private boolean valid(LivingEntity x){return org.slavicmyths.entity.boss.savanna.ai.SavannaTargeting.ordinary(this,x,v->!(v instanceof Polkan)&&!(v instanceof SavannaAnimal a&&a.polkanGuard()));}
    public void provoke(LivingEntity x){threat.provoke(x);if(valid(x))org.slavicmyths.entity.boss.shared.RegionalBossRecovery.join(this,x);}
    public static LivingEntity encounterLeader(LivingEntity entity){
        if(entity instanceof SavannaAnimal guard&&guard.polkanGuard()&&guard.polkanOwner!=null&&entity.level() instanceof ServerLevel w&&w.getEntity(guard.polkanOwner) instanceof Polkan leader)return leader;
        return entity;
    }
    /** Reset this leader in place; keep the herd UUID and never call spawnHerd here. */
    public void recoverAfterPartyDefeat(){
        threat.clear();end();combat.clearAttempt();Arrays.fill(ready,0);globalDelay=20;
        entityData.set(SPEAR_OUT,false);setDeltaMovement(Vec3.ZERO);
        if(level() instanceof ServerLevel w){
            for(var missile:w.getEntitiesOfClass(PolkanMissile.class,getBoundingBox().inflate(128),m->m.getOwner()==this))missile.discard();
            for(var guard:guards(w)){guard.setTarget(null);guard.setLastHurtByMob(null);guard.getNavigation().stop();guard.polkanStrike(0,false);guard.setHealth(guard.getMaxHealth());}
            entityData.set(PHASE,org.slavicmyths.entity.boss.savanna.rules.SavannaBossRules.polkanPhase(this::getHealth,this::getMaxHealth,()->PolkanHerd.get(w).losses(getUUID())));
        }
        bar.setProgress(getHealth()/getMaxHealth());
    }
    public boolean hostileTo(LivingEntity x){return threat.hostileTo(x);}
    @Override public boolean hurt(DamageSource s,float amount){
        if(s.getDirectEntity() instanceof PolkanMissile m&&m.getOwner()==this)return false;
        if(s.getDirectEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow)amount*=.85F;
        boolean hit=super.hurt(s,amount);if(hit&&!level().isClientSide&&s.getEntity() instanceof LivingEntity a)provoke(a);return hit;
    }
    List<LivingEntity> candidates(ServerLevel w){return threat.candidates(w);}
    @Override public void tick(){
        super.tick();if(!(level() instanceof ServerLevel w)||!isAlive())return;
        if(!herdCreated){if(PolkanHerd.get(w).exists(getUUID()))herdCreated=true;else if(!spawnHerd(w,null)){discard();return;}}
        if(tickCount==1||tickCount%20==0)PolkanHerd.get(w).track(this);
        bar.setProgress(Math.clamp(getHealth()/getMaxHealth(),0,1));
        if(tickCount%20==0){Set<ServerPlayer> viewers=new HashSet<>();for(ServerPlayer p:w.players())if(!p.isSpectator()&&distanceToSqr(p)<=48*48)viewers.add(p);for(ServerPlayer p:List.copyOf(bar.getPlayers()))if(!viewers.contains(p))bar.removePlayer(p);for(ServerPlayer p:viewers)if(!bar.getPlayers().contains(p))bar.addPlayer(p);}
        int phase=org.slavicmyths.entity.boss.savanna.rules.SavannaBossRules.polkanPhase(this::getHealth,this::getMaxHealth,()->PolkanHerd.get(w).losses(getUUID()));entityData.set(PHASE,phase);
        if(globalDelay>0)globalDelay--;
        List<LivingEntity> xs=candidates(w);LivingEntity target=getTarget();if(!xs.contains(target)){target=xs.isEmpty()?null:xs.get(0);setTarget(target);}
        if(action()!=IDLE){LivingEntity locked=actionTarget!=null&&w.getEntity(actionTarget) instanceof LivingEntity l&&hostileTo(l)?l:target;advance(w,locked,xs);return;}
        if(target==null){entityData.set(RUN,false);if(w.getGameTime()>=nextRoam){nextRoam=w.getGameTime()+160;org.slavicmyths.entity.boss.savanna.ai.SavannaMovement.polkanRoam(this,w,random::nextInt);}return;}
        double d=distanceTo(target);
        if(globalDelay==0){
            var selected=org.slavicmyths.entity.boss.savanna.ai.PolkanAttackSelection.choose(this,target,xs,phase,d,a->available(w,a),this::forward,random::nextBoolean,()->PolkanHerd.get(w).losses(getUUID()));
            if(selected!=null){begin(w,selected.action(),target,selected.cooldown());return;}
        }
        getLookControl().setLookAt(target,30,30);entityData.set(RUN,true);if(tickCount%5==0)getNavigation().moveTo(target,phase==3?2.3:2.0);
    }
    private boolean available(ServerLevel w,int a){return w.getGameTime()>=ready[a];}
    private void begin(ServerLevel w,int a,LivingEntity t,int cooldown){
        ready[a]=w.getGameTime()+org.slavicmyths.entity.boss.savanna.rules.SavannaBossRules.polkanCooldown(a,cooldown,this::phase);entityData.set(ACTION,a);entityData.set(AGE,0);actionTarget=t.getUUID();getNavigation().stop();entityData.set(RUN,a==CHARGE);combat.reset();
        if(a!=KICK)face(t);
        if(a==CHARGE)combat.aimCharge(t);
        playSound(a==COMMAND?SoundEvents.HORSE_ANGRY:SoundEvents.PLAYER_ATTACK_SWEEP,1.2F,.8F);
    }
    void end(){if(action()==THROW)ready[THROW]=level().getGameTime()+800;entityData.set(ACTION,IDLE);entityData.set(AGE,0);entityData.set(RUN,false);actionTarget=null;getNavigation().stop();globalDelay=12;}
    Vec3 forward(){return org.slavicmyths.entity.boss.savanna.ai.SavannaMovement.forward(getYRot());}
    void face(LivingEntity x){Vec3 target=x.position();float y=org.slavicmyths.entity.boss.savanna.ai.SavannaMovement.yaw(position(),target);setYRot(y);yBodyRot=y;setYHeadRot(y);}
    static Vec3 flat(Vec3 d){return org.slavicmyths.entity.boss.savanna.ai.SavannaMovement.flat(d);}
    void hit(LivingEntity x,float damage,int slow,int weakness,double kb){
        if(!hostileTo(x)||!hasLineOfSight(x))return;
        if(x.hurt(damageSources().mobAttack(this),damage*(phase()==3?1.2F:1F))){
            if(kb>0)x.knockback(kb,getX()-x.getX(),getZ()-x.getZ());
            if(slow>0)x.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,slow,1));
            if(weakness>0)x.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,weakness,0));
        }
    }
    void area(List<LivingEntity> xs,double r,double minDot,float damage,int slow,int weak,double kb){for(LivingEntity x:xs)if(distanceToSqr(x)<=r*r&&forward().dot(flat(x.position().subtract(position())))>=minDot)hit(x,damage,slow,weak,kb);}
    void attackAge(int value){entityData.set(AGE,value);}
    void attackRun(boolean value){entityData.set(RUN,value);}
    void attackSpear(boolean value){entityData.set(SPEAR_OUT,value);}
    private void advance(ServerLevel w,LivingEntity t,List<LivingEntity> xs){combat.advance(w,t,xs);}
    Vec3 handPosition(){Vec3 f=forward(),side=new Vec3(-f.z,0,f.x);return position().add(0,2.65,0).add(f.scale(.65)).add(side.scale(.45));}
    boolean ownsSpear(UUID id){return combat.ownsSpear(id);}
    void spearReturned(){combat.spearReturned();}
    List<SavannaAnimal> guards(ServerLevel w){return w.getEntitiesOfClass(SavannaAnimal.class,getBoundingBox().inflate(64),g->getUUID().equals(g.polkanOwner)&&g.isAlive());}
    static void guardStep(SavannaAnimal g,ServerLevel w){PolkanGuardExecution.tick(g,w);}
    long commandDeadline(){return combat.commandDeadline();}
    @Override public void die(DamageSource s){super.die(s);if(level() instanceof ServerLevel w){PolkanHerd.get(w).finish(getUUID());for(SavannaAnimal g:guards(w)){Vec3 away=flat(g.position().subtract(position()));g.releasePolkan();g.getNavigation().moveTo(g.getX()+away.x*10,g.getY(),g.getZ()+away.z*10,1.4);}}bar.removeAllPlayers();}
    @Override public void remove(RemovalReason r){bar.removeAllPlayers();if(level() instanceof ServerLevel w&&r.shouldDestroy())PolkanHerd.get(w).finish(getUUID());super.remove(r);}
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);org.slavicmyths.entity.boss.savanna.persistence.SavannaBossSaveData.writePolkan(n,herdCreated,ready);threat.save(n);CreatureHealthBalance.mark(n);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);var auditHp=getAttribute(Attributes.MAX_HEALTH);if(auditHp!=null&&auditHp.getBaseValue()==1400D){float oldHp=getHealth(),oldMax=getMaxHealth();auditHp.setBaseValue(1200D);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(oldHp,oldMax,getMaxHealth()));}herdCreated=org.slavicmyths.entity.boss.savanna.persistence.SavannaBossSaveData.herdCreated(n);org.slavicmyths.entity.boss.savanna.persistence.SavannaBossSaveData.readPolkan(n,ready);threat.load(n);entityData.set(ACTION,0);entityData.set(AGE,0);entityData.set(SPEAR_OUT,false);}
}
