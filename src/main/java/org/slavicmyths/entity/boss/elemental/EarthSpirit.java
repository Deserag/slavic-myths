package org.slavicmyths.entity.boss.elemental;

import org.slavicmyths.earth.EarthArena;
import org.slavicmyths.earth.EarthContent;
import org.slavicmyths.earth.EarthRules;
import org.slavicmyths.earth.EarthSeal;


import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.DamageTypeTags;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.earth.EarthRules.Action;

/** One local attack timeline on the logical server. Rendering never causes hits or spawns. */
public final class EarthSpirit extends Monster {
    public String lastDamageReport="No registered hit against a player yet";
    private static final EntityDataAccessor<Integer> STATE=SynchedEntityData.defineId(EarthSpirit.class,EntityDataSerializers.INT),PHASE=SynchedEntityData.defineId(EarthSpirit.class,EntityDataSerializers.INT),PILLAR=SynchedEntityData.defineId(EarthSpirit.class,EntityDataSerializers.INT),PENDING=SynchedEntityData.defineId(EarthSpirit.class,EntityDataSerializers.INT),ARMOR=SynchedEntityData.defineId(EarthSpirit.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> PILLAR_POS=SynchedEntityData.defineId(EarthSpirit.class,EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> TOTAL=SynchedEntityData.defineId(EarthSpirit.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(EarthSpirit.class,EntityDataSerializers.LONG);
    private final ServerBossEvent bar=new org.slavicmyths.entity.boss.shared.CreatureBossBar(this,net.minecraft.network.chat.Component.translatable("entity.slavicmyths.earth_spirit"),org.slavicmyths.entity.boss.shared.BossBarPalette.colorFor(getType(),BossEvent.BossBarColor.YELLOW),BossEvent.BossBarOverlay.PROGRESS);
    private UUID arena;private BlockPos home;
    private int absent,ambientIn=300,walkTick;
    private final List<UUID> servants=new ArrayList<>();private final EarthSpiritCombat combat=new EarthSpiritCombat(this,servants);private boolean legitimate;private final Set<UUID> participants=new HashSet<>();
    public EarthSpirit(EntityType<? extends Monster> t,Level w){super(t,w);setPersistenceRequired();xpReward=80;getAttribute(Attributes.MAX_HEALTH).setBaseValue(EarthRules.HEALTH);setHealth((float)EarthRules.HEALTH);getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(EarthRules.SPEED);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(STATE,Action.IDLE.ordinal());b.define(PHASE,1);b.define(PILLAR,-1);b.define(PENDING,0);b.define(ARMOR,0);b.define(TOTAL,4);b.define(PILLAR_POS,BlockPos.ZERO);b.define(START,0L);}
    @Override public float getMaxHealth(){return (float)org.slavicmyths.combat.CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
 public Action action(){return Action.values()[entityData.get(STATE)];}public int phase(){return entityData.get(PHASE);}public BlockPos pillarOrigin(){return entityData.get(PILLAR_POS);}public int volleyTotal(){return entityData.get(TOTAL);}public int pending(){return entityData.get(PENDING);}public int pillar(){return entityData.get(PILLAR);}public int armorTicks(){return entityData.get(ARMOR);}public float age(float partial){return (float)(level().getGameTime()-entityData.get(START))+partial;}
    public net.minecraft.world.damagesource.DamageSource attackSource(Entity direct){var key=net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE,EarthContent.id(direct instanceof EarthActor actor&&(actor.kind()==EarthActor.STONE||actor.kind()==EarthActor.PILLAR)?"earth_projectile":"earth_strike"));return new net.minecraft.world.damagesource.DamageSource(level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(key),direct,this);}
    public UUID arenaId(){return arena;}public BlockPos home(){return home==null?blockPosition():home;}public void servantDied(UUID id){servants.remove(id);}
    public EarthArena.Entry entry(){return arena!=null&&level() instanceof ServerLevel w?EarthArena.get(w).entries.get(arena):null;}
    public void bind(UUID arena,BlockPos home){this.arena=arena;this.home=home.immutable();restrictTo(home,19);}
    public void addParticipant(Player player){if(valid(player))participants.add(player.getUUID());}
    public void awaken(){begin(Action.AWAKEN,EarthRules.INTRO);}
    @Override protected void registerGoals(){goalSelector.addGoal(1,new Goal(){ {setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}public boolean canUse(){return isAlive();}public void tick(){if(action()==Action.APPROACH){var e=entry();if(e!=null){Vec3 column=e.pillar(pillar()).getCenter().add(.5,0,.5);Vec3 inward=e.center.getCenter().subtract(column).multiply(1,0,1).normalize();Vec3 p=column.add(inward.scale(3.6));getLookControl().setLookAt(column.x,column.y+3,column.z,15,15);getNavigation().moveTo(p.x,e.center.getY(),p.z,1);}return;}if(action()!=Action.IDLE||!valid(getTarget())){getNavigation().stop();return;}getLookControl().setLookAt(getTarget(),12,12);getNavigation().moveTo(getTarget(),1);}});}
    public boolean valid(LivingEntity t){return t!=null&&org.slavicmyths.combat.CombatTargeting.canAttack(this,t,org.slavicmyths.combat.CombatTargeting.Context.ACQUIRE)&&inside(t.position())&&(t instanceof Player p&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&p.level()==level()||org.slavicmyths.combat.BossRetaliation.recent(this,t));}
    public boolean inside(Vec3 p){var e=entry();return e!=null?e.contains(p):Math.abs(p.y-home().getY())<8&&p.distanceToSqr(home().getCenter())<19*19;}
    @Override public boolean isAlliedTo(Entity e){return e instanceof EarthSpirit||e instanceof EarthServant||super.isAlliedTo(e);}
    @Override public boolean canBeAffected(MobEffectInstance e){return e.getEffect().value()!=ModEffects.CUT.get()&&e.getEffect().value()!=ModEffects.RARE_BLEED.get()&&e.getEffect().value()!=ModEffects.WOLF_CUT.get()&&super.canBeAffected(e);}
    @Override public boolean hurt(DamageSource s,float amount){if(action()==Action.AWAKEN&&!s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)||s.is(DamageTypes.FALL)||s.is(DamageTypes.IN_WALL)||s.getEntity() instanceof EarthServant||s.getEntity()==this)return false;boolean result=super.hurt(s,amount);return result;}
    public void registeredHit(DamageSource source,float actual){if(actual<=0)return;if(source.getEntity() instanceof LivingEntity attacker&&valid(attacker)){if(attacker instanceof Player p)participants.add(p.getUUID());if(!org.slavicmyths.entity.boss.targeting.BossThreat.attacking(this))setTarget(attacker);getLookControl().setLookAt(attacker,35,25);if(action()==Action.APPROACH)begin(Action.RECOVER,8);}if(source.is(DamageTypes.PLAYER_ATTACK)&&source.getDirectEntity() instanceof Player p&&valid(p))combat.recordMelee(p.getUUID());}
    public float armorMultiplier(DamageSource source){return combat.armorIn()>0?(source.is(DamageTypeTags.IS_PROJECTILE)||source.getDirectEntity()!=source.getEntity()?.75F:.90F):1;}
    private void begin(Action a,int ticks){combat.begin(a,ticks);}
    void startAction(Action a){entityData.set(STATE,a.ordinal());entityData.set(START,level().getGameTime());}
    void clearAttackParts(){entityData.set(PENDING,0);entityData.set(PILLAR,-1);}
    void selectPillar(int value){entityData.set(PILLAR,value);}
    void startVolley(int count){entityData.set(PENDING,count);entityData.set(TOTAL,count);}
    void setPending(int count){entityData.set(PENDING,count);}
    void setPillarOrigin(BlockPos p){entityData.set(PILLAR_POS,p);}
    void setArmorTicks(int value){entityData.set(ARMOR,value);}
    void cue(String s){if(level() instanceof ServerLevel w)EarthArena.cue(w,blockPosition(),s,.8F);}
    @Override public void aiStep(){super.aiStep();if(level().isClientSide||!isAlive())return;if(home==null){home=blockPosition();restrictTo(home,19);}var w=(ServerLevel)level();var e=entry();
        if(valid(getTarget())&&action()!=Action.APPROACH&&action()!=Action.AWAKEN&&action()!=Action.DORMANT){Vec3 focus=action()==Action.IDLE||action()==Action.RECOVER?getTarget().position():combat.aim();double dx=focus.x-getX(),dz=focus.z-getZ();float yaw=(float)(Math.atan2(dz,dx)*180/Math.PI)-90;setYRot(net.minecraft.util.Mth.rotLerp(.3F,getYRot(),yaw));yBodyRot=getYRot();getLookControl().setLookAt(getTarget(),35,25);}
        if(tickCount%10==0){var choices=w.getEntitiesOfClass(Player.class,new AABB(home).inflate(19,8,19),this::valid);if(org.slavicmyths.combat.BossRetaliation.recent(this,getLastHurtByMob())&&valid(getLastHurtByMob())&&!org.slavicmyths.entity.boss.targeting.BossThreat.attacking(this))setTarget(getLastHurtByMob());if(!valid(getTarget()))setTarget(choices.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null));if(choices.isEmpty())absent+=10;else absent=0;}
        if(absent>=EarthRules.DORMANT_AFTER&&action()!=Action.AWAKEN){if(action()!=Action.DORMANT){cancelActors();combat.clearArmor();entityData.set(ARMOR,0);begin(Action.DORMANT,0);if(e!=null){e.state=EarthArena.State.DORMANT;EarthArena.open(w,e);}}bar.setVisible(false);return;}
        if(action()==Action.DORMANT){if(!valid(getTarget()))return;combat.resumeSummon();begin(Action.RECOVER,40);if(e!=null){e.state=EarthArena.State.ACTIVE;EarthArena.get(w).setDirty();}}
        combat.tickCooldowns();
        if(e!=null&&(e.state==EarthArena.State.ACTIVE||action()==Action.AWAKEN&&combat.elapsed()>=16))EarthArena.gateTick(w,e);
        bar.setProgress(Math.clamp(getHealth()/getMaxHealth(),0,1));bar.setVisible(action()!=Action.AWAKEN&&action()!=Action.DORMANT);bar.setName(net.minecraft.network.chat.Component.translatable("earth.slavicmyths.boss_phase",getDisplayName(),phase()));
        combat.tickPressure(w);
        if(action()==Action.IDLE){int wanted=EarthRules.phase(getHealth(),getMaxHealth());if(wanted>phase()){entityData.set(PHASE,phase()+1);begin(Action.PHASE,phase()==3?50:40);cue("phase_change");return;}
            if(!inside(position())){getNavigation().moveTo(home.getX()+.5,home.getY(),home.getZ()+.5,1);return;}if(valid(getTarget()))combat.choose();
            if(--ambientIn<=0){cue(random.nextBoolean()?"ambient_1":"ambient_2");ambientIn=260+random.nextInt(141);}if(getDeltaMovement().horizontalDistanceSqr()>.0001&&++walkTick%16==0)cue(walkTick%32==0?"footstep_1":"footstep_2");
        }else {combat.tickAction();}
    }
    public Vec3 hand(){var at=EarthRules.hand(action(),age(0),volleyTotal(),yBodyRot,(float)Math.sin(tickCount*.045)*.55F,getScale());return position().add(at.x(),at.y(),at.z());}
    public void cancelPeacefully(){if(level() instanceof ServerLevel w){cancelActors();for(UUID id:servants){var servant=w.getEntity(id);if(servant!=null)servant.discard();}var e=entry();if(e!=null&&e.state!=EarthArena.State.DEFEATED){e.state=EarthArena.State.SEALED;e.boss=null;EarthArena.open(w,e);EarthArena.get(w).setDirty();}bar.removeAllPlayers();discard();}}
    private void cancelActors(){if(level() instanceof ServerLevel w)for(var actor:w.getEntitiesOfClass(EarthActor.class,getBoundingBox().inflate(40),a->getUUID().equals(a.owner())))actor.discard();entityData.set(PENDING,0);entityData.set(PILLAR,-1);}
    @Override public void die(DamageSource source){if(source.getEntity() instanceof Player p&&valid(p))participants.add(p.getUUID());legitimate=!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)&&!participants.isEmpty()&&!(source.getEntity() instanceof Player p&&(p.isCreative()||p.isSpectator()));if(!legitimate)xpReward=0;bar.removeAllPlayers();cancelActors();combat.clearArmor();begin(Action.DEATH,EarthRules.DEATH);if(level() instanceof ServerLevel w){var e=entry();if(e!=null)EarthArena.defeat(w,e,true);for(var id:servants)if(w.getEntity(id) instanceof EarthServant s)s.collapse();}if(legitimate&&level() instanceof ServerLevel w)for(var id:participants){var p=w.getServer().getPlayerList().getPlayer(id);if(p!=null)org.slavicmyths.progression.Knowledge.award(p,"earth_heart");}super.die(source);cue("death_fall");}
    @Override protected void tickDeath(){deathTime++;if(level() instanceof ServerLevel w){if(deathTime==16)EarthActor.collapse(w,position().add(0,5.8,0),8,.7);if(deathTime==28)EarthActor.collapse(w,position().add(0,3.6,0),12,1.4);if(deathTime==44)EarthActor.collapse(w,position().add(0,4.1,0),14,.85);if(deathTime==60)EarthActor.collapse(w,position().add(0,2.2,0),12,.7);if(deathTime==78)EarthActor.collapse(w,position().add(0,.8,0),12,.8);}if(deathTime>=EarthRules.DEATH&&!level().isClientSide)remove(RemovalReason.KILLED);}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}@Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}@Override public void remove(RemovalReason r){bar.removeAllPlayers();super.remove(r);}
    @Override protected void dropCustomDeathLoot(ServerLevel w,DamageSource s,boolean hit){super.dropCustomDeathLoot(w,s,hit);if(arena==null)spawnAtLocation(EarthContent.RUNE.get());}
    @Override protected boolean shouldDropLoot(){return super.shouldDropLoot();}
    @Override protected net.minecraft.sounds.SoundEvent getDeathSound(){return null;}@Override protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource s){return null;}
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);if(arena!=null)n.putUUID("EarthArena",arena);n.putLong("EarthHome",home().asLong());n.putInt("EarthPhase",phase());combat.writeSummon(n);n.putString("EarthAction",action().name());combat.writeAction(n);n.putInt("EarthAbsent",absent);combat.writeCooldowns(n);var list=new ListTag();for(var id:servants)list.add(NbtUtils.createUUID(id));n.put("EarthServants",list);var members=new ListTag();for(var id:participants)members.add(NbtUtils.createUUID(id));n.put("EarthParticipants",members);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);var hp=getAttribute(Attributes.MAX_HEALTH);if(hp!=null&&hp.getBaseValue()==800D&&EarthRules.HEALTH!=800D){float old=getHealth(),max=getMaxHealth();hp.setBaseValue(EarthRules.HEALTH);setHealth(org.slavicmyths.combat.CreatureHealthBalance.proportional(old,max,getMaxHealth()));}if(n.hasUUID("EarthArena"))arena=n.getUUID("EarthArena");home=BlockPos.of(n.getLong("EarthHome"));restrictTo(home,19);entityData.set(PHASE,Math.clamp(n.getInt("EarthPhase"),1,3));combat.readSummonAndId(n);absent=n.getInt("EarthAbsent");combat.readCooldowns(n);for(var t:n.getList("EarthServants",Tag.TAG_INT_ARRAY))servants.add(NbtUtils.loadUUID(t));combat.readLastHeavy(n);for(var t:n.getList("EarthParticipants",Tag.TAG_INT_ARRAY))participants.add(NbtUtils.loadUUID(t));if(phase()==3)getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(EarthRules.SPEED*1.08);var e=entry();if(e!=null){servants.removeAll(e.retired);e.retired.clear();EarthArena.get((ServerLevel)level()).setDirty();}if(e!=null&&!e.gateClosed)e.gateStart=0;String saved=n.getString("EarthAction");if(saved.equals("AWAKEN")){begin(Action.AWAKEN,88);entityData.set(START,level().getGameTime()-combat.restoreAwaken(n));}else if(saved.equals("DORMANT"))begin(Action.DORMANT,0);else begin(Action.RECOVER,40);}
}
