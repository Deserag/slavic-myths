package org.slavicmyths.entity.boss.bogatyr.core;

import org.slavicmyths.bogatyr.BogatyrConfig;
import org.slavicmyths.bogatyr.BogatyrContent;
import org.slavicmyths.bogatyr.BogatyrLedger;
import org.slavicmyths.bogatyr.BogatyrMotion;
import org.slavicmyths.bogatyr.BogatyrRules;


import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.slavicmyths.bogatyr.BogatyrRules.State;

/** Entity-local encounter, marked vanilla minions, locked headings and bounded hit budgets. */
public final class IdolishcheEntity extends CombatEntity {
    private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(IdolishcheEntity.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<BlockPos> ORIGIN=SynchedEntityData.defineId(IdolishcheEntity.class,EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Boolean> RAGE=SynchedEntityData.defineId(IdolishcheEntity.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> HEADING=SynchedEntityData.defineId(IdolishcheEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> VICTIM=SynchedEntityData.defineId(IdolishcheEntity.class,EntityDataSerializers.INT);
    private final ServerBossEvent bar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,Component.translatable("entity.slavicmyths.idolishche_poganoe"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.RED),BossEvent.BossBarOverlay.PROGRESS);
    public UUID encounter=UUID.randomUUID(),initiator;
    public Vec3 origin=Vec3.ZERO;
    public boolean active,debug=true,intro,recorded;
    public int feeds,hunger;
    private long startTick,lastPlayerHit,tauntUntil,tauntImmune,comboUntil,lastValidTick,introStart;
    private final IdolishcheAttackExecution combat=new IdolishcheAttackExecution(this);
    private UUID taunted;
    private final Map<UUID,Long> playerHits=new HashMap<>();
    private final Map<UUID,Long> rangedHits=new HashMap<>();
    private record Pressure(long tick,UUID target,float damage){}
    private final Deque<Pressure> pressure=new ArrayDeque<>();
    public boolean ownerActive(UUID owner){return owner!=null&&level().getGameTime()-playerHits.getOrDefault(owner,-10000L)<=240;}
    public void outgoingHit(LivingEntity target,float damage){long now=level().getGameTime();while(!pressure.isEmpty()&&now-pressure.peekFirst().tick>300)pressure.removeFirst();pressure.addLast(new Pressure(now,target.getUUID(),damage));}
    private boolean staticTank(){float total=0,hero=0;long now=level().getGameTime();for(var e:pressure)if(now-e.tick<=300){total+=e.damage;if(level() instanceof ServerLevel w&&w.getEntity(e.target) instanceof IlyaEntity)hero+=e.damage;}return total>=40&&hero/total>.7F;}
    private final Map<UUID,Long> contributions=new HashMap<>();
    private final Set<UUID> alliesAtStart=new HashSet<>();
    public String lastDamageReport="No measured player hit";
    public final IdolishcheHand rightHand=new IdolishcheHand(this,true);
    public final IdolishcheHand leftHand=new IdolishcheHand(this,false);
    private final net.neoforged.neoforge.entity.PartEntity<?>[] parts={rightHand,leftHand};
    public boolean handHit;private boolean resetOnLoad;
    public boolean encounterActive(){return entityData.get(ACTIVE);}
    public Vec3 arenaOrigin(){return entityData.get(ORIGIN).getBottomCenter();}
    @Override public boolean isMultipartEntity(){return true;}
    @Override public net.neoforged.neoforge.entity.PartEntity<?>[] getParts(){return parts;}
    @Override public void setId(int id){super.setId(id);if(rightHand!=null)rightHand.setId(id+1);if(leftHand!=null)leftHand.setId(id+2);}
    @Override public boolean canBeCollidedWith(){return isAlive();}
    public IdolishcheEntity(EntityType<? extends IdolishcheEntity> t,Level w){super(t,w);xpReward=0;}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(ACTIVE,false);b.define(ORIGIN,BlockPos.ZERO);b.define(RAGE,false);b.define(HEADING,0F);b.define(VICTIM,-1);}
    @Override public float getMaxHealth(){return (float)org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH));}
public boolean rage(){return entityData.get(RAGE);}
    public float lockedYaw(){return entityData.get(HEADING);}
    public int victimId(){return entityData.get(VICTIM);}
    void syncVictim(int id){entityData.set(VICTIM,id);}
    void syncHeading(float yaw){entityData.set(HEADING,yaw);}
    void attackHint(String key){for(var p:bar.getPlayers())p.displayClientMessage(Component.translatable(key),true);}
    public boolean grabbed(LivingEntity e){return combat.grabbed(e);}
    public boolean dangerous(){return switch(state()){case FIST_WINDUP,STOMP_TELEGRAPH,GRAB_START,BREATH_WINDUP,CHARGE_WINDUP->true;default->false;};}
    public void start(ServerPlayer p,boolean debug){this.debug=debug;initiator=p.getUUID();origin=position();active=true;entityData.set(ACTIVE,true);entityData.set(ORIGIN,BlockPos.containing(origin));startTick=level().getGameTime();lastValidTick=startTick;lastPlayerHit=startTick;encounter=UUID.randomUUID();if(!debug)for(var h:level().getEntitiesOfClass(IlyaEntity.class,getBoundingBox().inflate(40),h->h.isAlive()&&h.owner!=null)){h.bind(this);alliesAtStart.add(h.owner);}cue("roar_01");}
    public void contribution(ServerPlayer p){if(active&&!p.isCreative()&&!p.isSpectator())contributions.put(p.getUUID(),level().getGameTime());}
    boolean valid(LivingEntity t){if(t==null||!t.isAlive()||t.level()!=level()||t.position().distanceToSqr(origin)>72*72)return false;if(org.slavicmyths.combat.BossRetaliation.recent(this,t))return true;if(t instanceof ServerPlayer p)return !p.isSpectator()&&!p.isCreative();if(debug&&org.slavicmyths.bogatyr.HeroThreats.availableHero(t))return true;return t instanceof IlyaEntity h&&!h.recovering()&&encounter.equals(h.encounter);}
    List<LivingEntity> targets(double r){return level().getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(r),this::valid);}
    public void taunt(IlyaEntity h,boolean crisis){long now=level().getGameTime();if(now<tauntImmune&&!crisis)return;taunted=h.getUUID();tauntUntil=now+(now<tauntImmune?60:120);tauntImmune=tauntUntil+260;setTarget(h);}
    public void heroMace(IlyaEntity h){combat.heroMace(h);}
    public static DamageSource source(LivingEntity owner,String attack){var type=ResourceKey.create(Registries.DAMAGE_TYPE,BogatyrContent.id("idolishche_"+attack));return new DamageSource(owner.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type),owner);}
    @Override public void begin(State s,int d){super.begin(s,d);combat.begin(s);}
    @Override public void tick(){super.tick();var hand=hand();rightHand.setPos(hand.x,hand.y-.7,hand.z);var leftWristPosition=position().add(BogatyrMotion.leftWrist(state(),age(0),tickCount,getYRot()));leftHand.setPos(leftWristPosition.x,leftWristPosition.y-.7,leftWristPosition.z);if(!(level() instanceof ServerLevel w)||!isAlive())return;bar.setProgress(Math.clamp(getHealth()/getMaxHealth(),0,1));bar.setName(Component.translatable("entity.slavicmyths.idolishche_poganoe").append("  "+(int)getHealth()+" / "+(int)getMaxHealth()));
        if(resetOnLoad){resetOnLoad=false;reset();}
        if(!active){if(tickCount%10==0){if(debug){var h=org.slavicmyths.bogatyr.HeroThreats.debugOpponent(this,24);if(h!=null&&org.slavicmyths.bogatyr.HeroThreats.availableHero(h)){var owner=org.slavicmyths.kalin.KalinParty.owner(h);start(w.getServer().getPlayerList().getPlayer(owner),true);return;}}var p=w.getNearestPlayer(this,24);if(p instanceof ServerPlayer sp&&!sp.isCreative()&&!sp.isSpectator())start(sp,debug);}return;}
        if(tickCount%10==0){boolean any=false;for(var p:w.getEntitiesOfClass(ServerPlayer.class,new AABB(origin,origin).inflate(72),p->p.isAlive()&&!p.isCreative()&&!p.isSpectator())){double d=p.position().multiply(1,0,1).distanceToSqr(origin.multiply(1,0,1));if(d<=26*26){any=true;bar.addPlayer(p);}else{bar.removePlayer(p);if(BogatyrConfig.HINTS.get())p.displayClientMessage(Component.translatable("gui.slavicmyths.171.leave_arena"),true);}}if(debug&&org.slavicmyths.bogatyr.HeroThreats.debugOpponent(this,26)!=null)any=true;if(any)lastValidTick=w.getGameTime();if(w.getGameTime()-lastValidTick>=100){reset();return;}
            if(!intro){for(var h:w.getEntitiesOfClass(IlyaEntity.class,getBoundingBox().inflate(24),h->encounter.equals(h.encounter))){intro=true;introStart=w.getGameTime();for(var p:bar.getPlayers()){p.sendSystemMessage(Component.translatable("dialogue.slavicmyths.171.ilya"));}h.cue("taunt_nonverbal_01");break;}}
        }
        if(introStart>0&&w.getGameTime()-introStart>=56){for(var p:bar.getPlayers())p.sendSystemMessage(Component.translatable("dialogue.slavicmyths.171.idol"));introStart=0;}
        combat.tickPoison(w);
        if(!rage()&&BogatyrRules.rage(getHealth())&&!combat.hasVictim()){entityData.set(RAGE,true);getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(.24*1.18);begin(State.RAGE_TRANSITION,65);}
        if(combat.hasVictim())holdVictim(w);
        step(w);if(duration()>0&&elapsed()>=duration())finish(w);
        if(duration()>0)return;
        if(tickCount%8==0){LivingEntity t=null;if(taunted!=null&&w.getGameTime()<tauntUntil&&w.getEntity(taunted) instanceof LivingEntity h&&valid(h))t=h;
            if(t==null){rangedHits.entrySet().removeIf(x->w.getGameTime()-x.getValue()>160);t=targets(36).stream().filter(e->e instanceof ServerPlayer&&rangedHits.containsKey(e.getUUID())&&hasLineOfSight(e)).max(Comparator.comparingLong(e->rangedHits.get(e.getUUID()))).orElse(null);}
            if(t==null&&staticTank())t=targets(36).stream().filter(e->e instanceof ServerPlayer&&hasLineOfSight(e)).min(Comparator.comparingDouble(this::distanceToSqr)).orElse(t);
            if(t==null)t=targets(36).stream().filter(this::hasLineOfSight).min(Comparator.comparingDouble(e->distanceToSqr(e)+(e instanceof IlyaEntity?35:0))).orElse(null);setTarget(t);if(t!=null){face(t);choose(w,t);}else if(tickCount%16==0)getNavigation().stop();}
        if(tickCount%16==0&&valid(getTarget())&&duration()==0){var t=getTarget();if(edge(t)>3.6&&position().distanceToSqr(origin)<23*23)getNavigation().moveTo(t,1);else getNavigation().stop();}
        if(getDeltaMovement().horizontalDistanceSqr()>.0005&&tickCount%18==9)cue("step_heavy_01");if(tickCount%900==0)cue(random.nextBoolean()?"idle_growl_01":"idle_growl_02");
        if((w.getGameTime()-startTick)%1200==0&&w.getGameTime()-lastPlayerHit>=240)hunger=Math.min(2,hunger+1);
    }
    private void choose(ServerLevel w,LivingEntity t){combat.choose(w,t,startTick);}
    private void step(ServerLevel w){combat.step(w);}
    private void finish(ServerLevel w){combat.finish(w);}
        @Override public void face(LivingEntity t){getLookControl().setLookAt(t,20,20);float wanted=(float)Math.toDegrees(Math.atan2(t.getZ()-getZ(),t.getX()-getX()))-90;setYRot(net.minecraft.util.Mth.approachDegrees(getYRot(),wanted,8));yBodyRot=getYRot();}
    public Vec3 originContact(){return position().add(heading().scale(1));}
    public Vec3 hand(){return position().add(BogatyrMotion.wrist(state(),age(0),tickCount,getYRot()));}
    private void holdVictim(ServerLevel w){combat.holdVictim(w);}
    public void release(boolean rescued){combat.release(rescued);}
    public void struggle(ServerPlayer p){combat.struggle(p);}
    public void registeredHit(DamageSource s,float raw,float actual){if(actual<=0)return;if(s.getEntity() instanceof ServerPlayer p){contribution(p);playerHits.put(p.getUUID(),level().getGameTime());if(s.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE))rangedHits.put(p.getUUID(),level().getGameTime());lastPlayerHit=level().getGameTime();combat.registeredDamage(raw);if(state()==State.STUNNED&&duration()==50&&ready("combo")){var h=level().getEntitiesOfClass(IlyaEntity.class,getBoundingBox().inflate(4),h1->h1.isAlive()&&!h1.recovering()&&h1.edge(this)<=3.3&&hasLineOfSight(h1)&&encounter.equals(h1.encounter)).stream().findFirst().orElse(null);if(h!=null){cooldown("combo",700);comboUntil=level().getGameTime()+24;h.jointStrikeBoss=getUUID();h.jointStrikeUntil=comboUntil;h.setTarget(this);h.face(this);h.begin(State.MACE_WINDUP,31);h.cooldown("mace",42);p.getPersistentData().putLong("IdolComboUntil",comboUntil);p.getPersistentData().putUUID("IdolComboBoss",getUUID());}}}if(ready("hurt_sound")){cooldown("hurt_sound",32);cue(random.nextBoolean()?"hurt_01":"hurt_02");}}
    private void clean(ServerLevel w){release(true);combat.clearMinions(w);for(var h:w.getEntitiesOfClass(IlyaEntity.class,getBoundingBox().inflate(80),h->encounter.equals(h.encounter)))h.endEncounter();bar.removeAllPlayers();combat.clearPoison();}
    public void reset(){if(level() instanceof ServerLevel w){clean(w);active=false;entityData.set(ACTIVE,false);feeds=0;hunger=0;contributions.clear();playerHits.clear();rangedHits.clear();pressure.clear();alliesAtStart.clear();intro=false;setTarget(null);entityData.set(RAGE,false);setHealth(getMaxHealth());getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(.24);cooldowns.clear();begin(State.IDLE,0);}}
    @Override public void die(DamageSource s){boolean advancementWasDead=dead;org.slavicmyths.progression.AdvancementMilestones.beginDeath(this);if(level() instanceof ServerLevel w){if(!debug&&!recorded&&!s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)){recorded=true;for(var e:contributions.entrySet()){var p=w.getServer().getPlayerList().getPlayer(e.getKey());if(p!=null&&!p.isCreative()&&!p.isSpectator()&&p.level()==w&&p.position().distanceToSqr(origin)<=72*72&&w.getGameTime()-e.getValue()<=900)BogatyrLedger.get(w).victory(p,this,alliesAtStart.contains(p.getUUID()));}}clean(w);active=false;entityData.set(ACTIVE,false);}super.die(s);begin(State.DEATH,110);cue("death_01");org.slavicmyths.progression.AdvancementMilestones.endDeath(this,!advancementWasDead&&dead,s);}
    @Override protected void dropAllDeathLoot(ServerLevel w,DamageSource s){}
    @Override protected void tickDeath(){deathTime++;if(deathTime==65)dust(40);if(deathTime>=110&&!level().isClientSide)remove(RemovalReason.KILLED);}
    @Override public void onRemovedFromLevel(){bar.setVisible(false);bar.removeAllPlayers();super.onRemovedFromLevel();}
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putUUID("Encounter",encounter);if(initiator!=null)n.putUUID("Initiator",initiator);n.putDouble("OriginX",origin.x);n.putDouble("OriginY",origin.y);n.putDouble("OriginZ",origin.z);n.putBoolean("Debug",debug);n.putBoolean("Recorded",recorded);n.putBoolean("Rage",rage());n.putInt("Feeds",feeds);n.putBoolean("WasActive",active);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);var auditHp=getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);if(auditHp!=null&&(auditHp.getBaseValue()==900D)){float before=getHealth(),max=getMaxHealth();auditHp.setBaseValue(1200D);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(before,max,getMaxHealth()));}encounter=n.hasUUID("Encounter")?n.getUUID("Encounter"):UUID.randomUUID();initiator=n.hasUUID("Initiator")?n.getUUID("Initiator"):null;origin=new Vec3(n.getDouble("OriginX"),n.getDouble("OriginY"),n.getDouble("OriginZ"));debug=n.getBoolean("Debug");recorded=n.getBoolean("Recorded");feeds=n.getInt("Feeds");entityData.set(RAGE,n.getBoolean("Rage"));active=false;resetOnLoad=n.getBoolean("WasActive");entityData.set(ORIGIN,BlockPos.containing(origin));/* Restarts abort the encounter. Own orphan minions reconcile on entity join. */}
}

