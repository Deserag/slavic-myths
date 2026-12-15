package org.slavicmyths.entity.boss.end.dragonmother;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.*;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.entity.creatures.end.dragon.*;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.sisters.FractureHooks;
import static org.slavicmyths.entity.boss.end.dragonmother.MotherDragonRules.Skill;

/** Nonlethal encounter. All damage, transitions and transient control are server authoritative. */
public final class MotherDragon extends Monster implements NativeEncounterCombatIntent {
    private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(MotherDragon.class,EntityDataSerializers.INT),
        ACTION=SynchedEntityData.defineId(MotherDragon.class,EntityDataSerializers.INT), AGE=SynchedEntityData.defineId(MotherDragon.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ACTIVE=SynchedEntityData.defineId(MotherDragon.class,EntityDataSerializers.BOOLEAN),
        DRAGON=SynchedEntityData.defineId(MotherDragon.class,EntityDataSerializers.BOOLEAN), AIR=SynchedEntityData.defineId(MotherDragon.class,EntityDataSerializers.BOOLEAN);
    private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatable("entity.slavicmyths.mother_of_dragons"),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
    private final long[] ready=new long[Skill.values().length];
    private final MotherDragonPart[] parts=new MotherDragonPart[12];
    private final Map<UUID,Long> summons=new HashMap<>();
    private final Map<UUID,Long> escape=new HashMap<>();
    private BlockPos home;
    private Vec3 aim=Vec3.ZERO,castOrigin=Vec3.ZERO,castForward=Vec3.ZERO;
    private UUID grabbed,grabConstruct;
    private final Set<UUID> constructs=new HashSet<>();
    private Vec3 holdAt;
    private int rest=MotherDragonRules.recovery(1),grabUntil;private Skill previous=Skill.IDLE;private UUID castTarget;private long landUntil,nextLanding,landingDeadline;private Vec3 landingDestination;private int stuckTicks;
    public MotherDragon(EntityType<? extends MotherDragon> t,Level w){super(t,w);setPersistenceRequired();xpReward=0;setHealth(getMaxHealth());
        for(int i=0;i<parts.length;i++)parts[i]=new MotherDragonPart(this,i);
        setId(ENTITY_COUNTER.getAndAdd(parts.length+1)+1);
    }
    public static AttributeSupplier.Builder attributes(){return createMonsterAttributes().add(Attributes.MAX_HEALTH,3600).add(Attributes.ATTACK_DAMAGE,24)
        .add(Attributes.MOVEMENT_SPEED,.30).add(Attributes.FLYING_SPEED,.48).add(Attributes.FOLLOW_RANGE,80).add(Attributes.KNOCKBACK_RESISTANCE,1);}
    @Override public float getMaxHealth(){return (float)CreatureHealthBalance.uncappedMaximum(getAttribute(Attributes.MAX_HEALTH));}
    @Override public double getAttributeValue(Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)?CreatureHealthBalance.uncappedMaximum(getAttribute(a)):super.getAttributeValue(a);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        super.defineSynchedData(b);b.define(PHASE,1);b.define(ACTION,0);b.define(AGE,0);b.define(ACTIVE,false);b.define(DRAGON,false);b.define(AIR,false);
    }
    public int phase(){return entityData.get(PHASE);}
    public Skill skill(){return Skill.values()[Math.clamp(entityData.get(ACTION),0,Skill.values().length-1)];}
    public int age(){return entityData.get(AGE);}
    public boolean dragon(){return entityData.get(DRAGON);}
    public boolean flying(){return entityData.get(AIR);}
    public boolean passed(){return phase()==5;}
    public boolean fighting(){return entityData.get(ACTIVE)&&!passed();}
    @Override public CombatTargeting.Intent encounterCombatIntent(){return fighting()?CombatTargeting.Intent.HOSTILE:CombatTargeting.Intent.NEUTRAL;}
    @Override protected EntityDimensions getDefaultDimensions(Pose p){return dragon()?EntityDimensions.scalable(5.2F,5.7F):super.getDefaultDimensions(p);}
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(key==DRAGON)refreshDimensions();}
    @Override public boolean isMultipartEntity(){return true;}
    @Override public MotherDragonPart[] getParts(){return parts;}
    @Override public void setId(int id){super.setId(id);if(parts!=null)for(int i=0;i<parts.length;i++)if(parts[i]!=null)parts[i].setId(id+i+1);}
    @Override public void tick(){super.tick();updateParts();}
    private void updateParts(){
        if(parts==null)return;
        for(int i=0;i<parts.length;i++)if(parts[i]!=null){Vec3 p=dragon()?partPosition(position(),i):position();parts[i].setPos(p.x,p.y,p.z);}
    }
    private Vec3 partPosition(Vec3 base,int i){
        Vec3 f=forward(),r=new Vec3(f.z,0,-f.x);
        if(i==0)return base.add(f.scale(7.0)).add(0,5.6,0);
        if(i==1)return base.add(f.scale(4)).add(0,3.8,0);
        if(i<6){int sign=i<4?-1:1;boolean tip=i%2==1;return base.add(f.scale(tip?-14:-8)).add(r.scale(sign*(tip?3.5:2))).add(0,2,0);}
        int pair=(i-6)/2,sign=i%2==0?-1:1;double reach=flying()?11-pair*1.6:5+pair*.5;
        return base.add(r.scale(sign*reach)).add(f.scale(3.5-pair*3.5)).add(0,flying()?5.5-pair*1.2:3.5+pair*.5,0);
    }
    public boolean hurtPart(int index,DamageSource source,float amount){
        boolean hit=hurt(source,amount);if(hit&&index==0&&grabbed!=null&&skill()==Skill.JAWS&&level() instanceof ServerLevel w)release(w);return hit;
    }
    @Override public boolean removeWhenFarAway(double d){return false;}
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean isPushable(){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource s){return false;}
    @Override public boolean isAlliedTo(Entity e){return e instanceof EndFamilyDragon||super.isAlliedTo(e);}
    @Override public void setHealth(float h){super.setHealth(Math.max(MotherDragonRules.FLOOR,h));}
    public void setHome(BlockPos at){home=at.immutable();}
    public BlockPos home(){return home==null?blockPosition():home;}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override public void onRemovedFromLevel(){bar.removeAllPlayers();super.onRemovedFromLevel();}
    @Override protected SoundEvent getAmbientSound(){return dragon()?SoundEvents.ENDER_DRAGON_GROWL:null;}
    @Override protected SoundEvent getHurtSound(DamageSource s){return dragon()?SoundEvents.ENDER_DRAGON_HURT:SoundEvents.AMETHYST_BLOCK_BREAK;}
    @Override public boolean hurt(DamageSource s,float amount){
        if(passed()||skill()==Skill.TRANSFORM||!(level() instanceof ServerLevel w)||!(s.getEntity() instanceof ServerPlayer p)||!canBeHitBy(p)||!Float.isFinite(amount)||amount<=0)return false;
        if(home==null)home=blockPosition();
        boolean hit=super.hurt(s,amount*(1-MotherDragonRules.mitigation(phase())));
        if(hit){boolean wasPassed=passed();if(!p.isCreative()){entityData.set(ACTIVE,true);setTarget(p);}updatePhase(w);if(!wasPassed&&passed()&&!p.isCreative()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer)){org.slavicmyths.content.weapons.end.EndWeaponLoot.motherVictory(this,p);org.slavicmyths.entity.boss.end.koschei.KoscheiProgression.grantDragonFragment(p);org.slavicmyths.tales.TaleService.subject(p,"entity/slavicmyths:mother_of_dragons",4,true);}}
        return hit;
    }
    @Override public void die(DamageSource s){if(level() instanceof ServerLevel w)finish(w);}
    @Override protected void dropAllDeathLoot(ServerLevel w,DamageSource s){}
    private boolean canBeHitBy(ServerPlayer p){return p!=null&&p.isAlive()&&!p.isSpectator()&&p.level()==level()&&(p.isCreative()||valid(p));}
    private boolean valid(ServerPlayer p){return p!=null&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&p.level()==level()
        &&p.position().distanceToSqr(Vec3.atBottomCenterOf(home()))<80*80&&distanceToSqr(p)<90*90;}
    private List<ServerPlayer> targets(ServerLevel w){return w.players().stream().filter(this::valid).toList();}
    private ServerPlayer target(ServerLevel w){return targets(w).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);}
    private Vec3 forward(){return Vec3.directionFromRotation(0,getYRot()).multiply(1,0,1).normalize();}
    private void face(Vec3 at){var d=at.subtract(position());if(d.horizontalDistanceSqr()>.01){setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));yBodyRot=yHeadRot=getYRot();}}
    private void form(boolean dragon){entityData.set(DRAGON,dragon);refreshDimensions();updateParts();}
    private void flight(boolean air){entityData.set(AIR,air);setNoGravity(air);if(air)getNavigation().stop();}
    private void action(Skill s){entityData.set(ACTION,s.ordinal());entityData.set(AGE,0);}
    private void updatePhase(ServerLevel w){
        int next=MotherDragonRules.phase(getHealth());
        if(next==5){finish(w);return;}
        if(next<=phase())return;
        release(w);clearConstructs(w);landingDestination=null;landUntil=0;nextLanding=0;entityData.set(PHASE,next);
        if(!dragon()){action(Skill.TRANSFORM);flight(false);getNavigation().stop();setDeltaMovement(Vec3.ZERO);}
        else{action(Skill.IDLE);rest=MotherDragonRules.recovery(next);}
        playSound(SoundEvents.ENDER_DRAGON_GROWL,1.8F,.65F);
    }
    private void finish(ServerLevel w){
        if(passed())return;
        super.setHealth(MotherDragonRules.FLOOR);release(w);clearSummons(w);
        entityData.set(PHASE,5);entityData.set(ACTIVE,false);setTarget(null);getNavigation().stop();
        action(Skill.YIELD);setDeltaMovement(Vec3.ZERO);bar.setVisible(false);
    }
    private void clearSummons(ServerLevel w){
        for(UUID id:summons.keySet()){var e=w.getEntity(id);if(e instanceof EndFamilyDragon)e.discard();}
        summons.clear();
        clearConstructs(w);
        // Vanilla breath clouds are removed when they belong to this encounter.
        for(var cloud:w.getEntitiesOfClass(AreaEffectCloud.class,getBoundingBox().inflate(96),c->c.getOwner()==this))cloud.discard();
        for(var shot:w.getEntitiesOfClass(DragonFireball.class,getBoundingBox().inflate(96),c->c.getOwner()==this))shot.discard();
    }
    private void clearConstructs(ServerLevel w){for(var id:constructs){var e=w.getEntity(id);if(e instanceof MotherBoneConstruct)e.discard();}constructs.clear();}
    public void boneBroken(ServerLevel w,UUID id){constructs.remove(id);if(id.equals(grabConstruct))release(w);}
    private MotherBoneConstruct construct(ServerLevel w,Vec3 at,int kind,int life){
        constructs.removeIf(id->w.getEntity(id)==null);if(constructs.size()>=24)return null;
        var e=MotherBoneConstruct.spawn(this,w,at,kind,life);if(e!=null)constructs.add(e.getUUID());return e;
    }
    private boolean loaded(ServerLevel w,AABB box){
        if(box.minY<w.getMinBuildHeight()||box.maxY>=w.getMaxBuildHeight())return false;
        for(int x=net.minecraft.util.Mth.floor(box.minX)>>4;x<=net.minecraft.util.Mth.floor(box.maxX)>>4;x++)
            for(int z=net.minecraft.util.Mth.floor(box.minZ)>>4;z<=net.minecraft.util.Mth.floor(box.maxZ)>>4;z++)
                if(!w.hasChunkAt(new BlockPos(x<<4,net.minecraft.util.Mth.floor(box.minY),z<<4)))return false;
        return true;
    }
    private boolean clear(ServerLevel w,Vec3 at,boolean large){
        double r=large?3:0.65,h=large?6:3.6;
        AABB box=new AABB(at.x-r,at.y,at.z-r,at.x+r,at.y+h,at.z+r);
        if(!loaded(w,box)||!w.getWorldBorder().isWithinBounds(BlockPos.containing(at))||!w.noCollision(this,box))return false;
        if(!large)return true;
        // Sample real extents, including both tails and all wing pairs. No synchronous chunk loads.
        for(int i=0;i<12;i++){
            Vec3 p=partPosition(at,i);double radius=i>=6?2.3:i==0?1.6:1.2;
            AABB b=new AABB(p.x-radius,p.y,p.z-radius,p.x+radius,p.y+(i==1?3:2),p.z+radius);
            if(!loaded(w,b)||w.getBlockCollisions(this,b).iterator().hasNext())return false;
        }
        if(flying())for(int sign:new int[]{-1,1}){
            Vec3 f=forward(),p=at.add(new Vec3(f.z,0,-f.x).scale(sign*15)).add(0,4,0);
            AABB b=new AABB(p.x-1.6,p.y-1,p.z-1.6,p.x+1.6,p.y+2,p.z+1.6);
            if(!loaded(w,b)||w.getBlockCollisions(this,b).iterator().hasNext())return false;
        }
        return true;
    }
    private boolean sight(ServerLevel w,Vec3 a,Vec3 b){return w.clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this)).getType()==HitResult.Type.MISS;}
    private Vec3 safeHome(ServerLevel w,boolean large){
        var center=Vec3.atBottomCenterOf(home());
        for(int y=large?6:0;y<=30;y+=3)for(int dx:new int[]{0,6,-6,12,-12})for(int dz:new int[]{0,6,-6,12,-12}){
            Vec3 at=center.add(dx,y,dz);if(clear(w,at,large)&&(large||w.getBlockState(BlockPos.containing(at).below()).isFaceSturdy(w,BlockPos.containing(at).below(),Direction.UP)))return at;
        }
        return null;
    }
    private Vec3 safeGround(ServerLevel w,boolean large){
        var center=Vec3.atBottomCenterOf(home());
        for(int dx:new int[]{0,6,-6,12,-12,18,-18})for(int dz:new int[]{0,6,-6,12,-12})for(int y:new int[]{0,1,-1,2,-2}){
            Vec3 at=center.add(dx,y,dz);BlockPos floor=BlockPos.containing(at).below();
            if(clear(w,at,large)&&w.hasChunkAt(floor)&&w.getBlockState(floor).isFaceSturdy(w,floor,Direction.UP))return at;
        }return null;
    }
    private void fx(ServerLevel w,ParticleOptions type,Vec3 at,int count,double spread){w.sendParticles(type,at.x,at.y,at.z,count,spread,spread,spread,.025);}
    private void ring(ServerLevel w,Vec3 at,double r,ParticleOptions type){
        for(int i=0;i<24;i++){double a=i*Math.PI/12;fx(w,type,at.add(r*Math.cos(a),.2,r*Math.sin(a)),1,0);}
    }
    private static ParticleOptions bones(){return new BlockParticleOption(ParticleTypes.BLOCK,Blocks.BONE_BLOCK.defaultBlockState());}
    private void hit(ServerPlayer p,float damage,boolean bone,boolean crush){
        if(!valid(p))return;
        float scaled=damage*MotherDragonRules.pressure(phase());
        boolean magic=MotherDragonRules.magic(skill());
        float raw=bone?MotherDragonEffects.boneDamage(p,scaled,crush):scaled;
        if(magic)raw=MotherDragonRules.magicDamage(raw,phase());
        float before=p.getHealth(),absorption=p.getAbsorptionAmount();
        if(p.hurt(magic?damageSources().indirectMagic(this,this):damageSources().mobAttack(this),raw)){
            if(bone&&p.isAlive())MotherDragonEffects.onBoneHit(p,crush);
            if(crush&&p.isAlive()){FractureHooks.apply(p);MotherDragonEffects.ossify(p);}
            if(!p.isAlive())com.mojang.logging.LogUtils.getLogger().info(
                "MotherDragon fatal hit: phase={} skill={} magic={} raw={} hpBefore={} absorptionBefore={} armor={}",
                phase(),skill(),magic,raw,before,absorption,p.getArmorValue());
        }
    }
    private void area(ServerLevel w,Vec3 at,double r,float damage,boolean bone,boolean crush){
        for(var p:targets(w))if(p.position().distanceToSqr(at)<=r*r&&sight(w,at.add(0,1,0),p.getEyePosition()))hit(p,damage,bone,crush);
    }
    private void arc(ServerLevel w,double r,float dot,float damage,boolean bone,boolean crush){
        for(var p:targets(w)){var d=p.position().subtract(position());
            if(d.lengthSqr()<=r*r&&d.multiply(1,0,1).normalize().dot(forward())>=dot&&hasLineOfSight(p))hit(p,damage,bone,crush);
        }
    }
    private void pull(ServerLevel w,Vec3 at,double radius){
        for(var p:targets(w)){var d=at.subtract(p.position());if(d.lengthSqr()>1&&d.lengthSqr()<radius*radius&&sight(w,p.getEyePosition(),at.add(0,1,0))){
            p.setDeltaMovement(p.getDeltaMovement().scale(.6).add(d.normalize().scale(.22)));p.hurtMarked=true;
        }}
    }
    private void grab(ServerLevel w,boolean jaws){
        if(grabbed!=null)return;
        for(var p:targets(w))if(p.position().distanceToSqr(jaws?partPosition(position(),0).add(0,-2,0):aim)<(jaws?5*5:3*3)
            &&escape.getOrDefault(p.getUUID(),0L)<=w.getGameTime()&&hasLineOfSight(p)){
            grabbed=p.getUUID();holdAt=p.position();grabUntil=age()+40;break;
        }
    }
    private void hold(ServerLevel w){
        if(grabbed==null)return;
        var p=w.getServer().getPlayerList().getPlayer(grabbed);
        if(!valid(p)||age()>=grabUntil||p.isShiftKeyDown()&&skill()!=Skill.CAGE||grabConstruct!=null&&w.getEntity(grabConstruct)==null){release(w);return;}
        Vec3 at=skill()==Skill.JAWS?partPosition(position(),0).add(0,-1.5,0):holdAt;
        if(skill()==Skill.CAGE&&p.position().distanceToSqr(at)<2.1*2.1)return;
        if(!sight(w,p.position(),at)||!loaded(w,p.getBoundingBox().move(at.subtract(p.position())))){release(w);return;}
        Vec3 d=at.subtract(p.position());p.setDeltaMovement(d.lengthSqr()<.09?Vec3.ZERO:d.normalize().scale(Math.min(.55,d.length()*.45)));p.hurtMarked=true;
        fx(w,bones(),p.position().add(0,1,0),4,.5);
    }
    private void release(ServerLevel w){
        if(grabbed!=null){escape.put(grabbed,w.getGameTime()+100);var p=w.getServer().getPlayerList().getPlayer(grabbed);
            if(p!=null&&p.level()==w){p.setDeltaMovement(Vec3.ZERO);p.hurtMarked=true;}}
        grabbed=null;holdAt=null;grabConstruct=null;
    }
    private void spawnPack(ServerLevel w){
        summons.entrySet().removeIf(e->e.getValue()<=w.getGameTime()||(w.getEntity(e.getKey())!=null&&!w.getEntity(e.getKey()).isAlive()));
        EndDragonProfile[] profiles=switch(phase()){
            case 1->new EndDragonProfile[]{EndDragonProfile.YOUNG,EndDragonProfile.YOUNG};
            case 2->new EndDragonProfile[]{EndDragonProfile.YOUNG,EndDragonProfile.YOUNG,EndDragonProfile.JUVENILE};
            case 3->new EndDragonProfile[]{EndDragonProfile.JUVENILE,EndDragonProfile.JUVENILE,EndDragonProfile.ADULT};
            default->new EndDragonProfile[]{EndDragonProfile.ADULT,EndDragonProfile.ADULT};};
        for(var profile:profiles){
            if(summons.size()>=MotherDragonRules.SUMMON_LIMIT)break;
            for(int i=0;i<8;i++){
                double a=(i+random.nextDouble())*Math.PI/4;BlockPos at=home().offset((int)(18*Math.cos(a)),0,(int)(18*Math.sin(a)));
                var mob=EndDragonPopulation.createResident(w,at,new EndDragonPopulation.Post(0,0,0,0,profile));
                if(mob==null)continue;
                long end=w.getGameTime()+1200;mob.getPersistentData().putUUID("MotherDragonSummon",getUUID());mob.getPersistentData().putLong("MotherDragonUntil",end);
                if(w.addFreshEntity(mob)){summons.put(mob.getUUID(),end);fx(w,ParticleTypes.PORTAL,mob.position(),40,1);break;}mob.discard();
            }
        }
    }
    private void begin(ServerLevel w,Skill s,ServerPlayer p){
        action(s);previous=s;castTarget=p.getUUID();aim=p.position();if(s!=Skill.TAILS)face(aim);castOrigin=position();castForward=forward();
        ready[s.ordinal()]=w.getGameTime()+MotherDragonRules.cooldown(s,phase());getNavigation().stop();setDeltaMovement(Vec3.ZERO);
        playSound(SoundEvents.AMETHYST_BLOCK_CHIME,1.3F,.7F);
    }
    private void choose(ServerLevel w,ServerPlayer p){
        Vec3 delta=p.position().subtract(position());
        double facing=delta.horizontalDistanceSqr()<.01?1:delta.multiply(1,0,1).normalize().dot(forward());
        var situation=new MotherDragonAttackAI.Situation(phase(),Math.sqrt(delta.horizontalDistanceSqr()),delta.y,facing,hasLineOfSight(p),flying(),p.isFallFlying()||delta.y>5,summons.size(),previous);
        int[] weights=new int[Skill.values().length];int total=0;
        for(var s:Skill.values())if(ready[s.ordinal()]<=w.getGameTime()){int n=MotherDragonAttackAI.weight(s,situation);if(n>0)n+=MotherDragonAttackAI.chainBonus(previous,s,phase());weights[s.ordinal()]=n;total+=n;}
        if(total==0){
            if(previous.allowed(phase())&&ready[previous.ordinal()]<=w.getGameTime()){
                var retry=new MotherDragonAttackAI.Situation(situation.phase(),situation.horizontal(),situation.vertical(),situation.facing(),situation.visible(),situation.flying(),situation.targetFlying(),situation.summons(),Skill.IDLE);
                if(MotherDragonAttackAI.weight(previous,retry)>0)begin(w,previous,p);
            }return;
        }
        int choice=random.nextInt(total);
        for(var s:Skill.values()){choice-=weights[s.ordinal()];if(choice<0){begin(w,s,p);return;}}
    }
    private ServerPlayer castPlayer(ServerLevel w){var p=castTarget==null?null:w.getServer().getPlayerList().getPlayer(castTarget);return valid(p)?p:target(w);}
    private void trackWindup(ServerLevel w,Skill s,int t){
        ServerPlayer p=castPlayer(w);if(p==null)return;
        boolean melee=s==Skill.AXE||s==Skill.HAMMER||s==Skill.COMBO||s==Skill.BITE||s==Skill.JAWS;
        if(t<=(melee?14:10)||s==Skill.COMBO&&t>=26&&t<=34){
            aim=p.position().add(p.getDeltaMovement().scale(melee?2:4));
            if(s!=Skill.TAILS)face(aim);castForward=forward();castOrigin=position();
        }
        if(melee&&(t<=14||s==Skill.COMBO&&t>=26&&t<=34)){
            if(dragon()){if(flying())steer(w,p.position().add(0,.5,0).subtract(forward().scale(5)),.76);else if(distanceToSqr(p)>36)getNavigation().moveTo(p,1.05);}
            else if(distanceToSqr(p)>9){getNavigation().moveTo(p,1.55);face(p.position());}
        }else if(!dragon())getNavigation().stop();
        else if(s!=Skill.DIVE)setDeltaMovement(Vec3.ZERO);
    }
    private void mouthStrike(ServerLevel w,float damage,boolean crush){
        Vec3 mouth=partPosition(position(),0);
        area(w,mouth.add(0,-1.3,0),5.0,damage,true,crush);
        // Low targets immediately below the jaw are threatened too, not the rear of the body.
        for(var p:targets(w)){Vec3 d=p.position().subtract(position());if(d.y>=-5&&d.y<=4&&d.horizontalDistanceSqr()<81&&d.multiply(1,0,1).normalize().dot(forward())>.65&&hasLineOfSight(p)&&p.position().distanceToSqr(mouth.add(0,-1.3,0))>25)hit(p,damage,true,crush);}
    }
    private void tailStrike(ServerLevel w,int side,float damage){
        Vec3 f=forward(),r=new Vec3(f.z,0,-f.x);
        for(var p:targets(w)){
            Vec3 d=p.position().subtract(position());double rear=-d.dot(f),lateral=d.dot(r)*side;
            if(rear>=-2&&rear<=16&&lateral>=-2&&lateral<=10&&Math.abs(d.y)<6&&hasLineOfSight(p))hit(p,damage,true,false);
        }
        fx(w,bones(),position().subtract(f.scale(9)).add(r.scale(side*3)),40,2);
    }
    private void lightBeam(ServerLevel w,boolean damage){
        Vec3 start=dragon()?partPosition(position(),0):position().add(0,2.4,0);
        Vec3 dir=aim.add(0,1,0).subtract(start).normalize();
        if(dir.lengthSqr()<.001)return;
        Vec3 end=start.add(dir.scale(38));
        var trace=w.clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));
        if(trace.getType()!=HitResult.Type.MISS)end=trace.getLocation();
        double length=start.distanceTo(end);
        for(double step=0;step<length;step+=damage?.7:2.5)fx(w,ParticleTypes.END_ROD,start.add(dir.scale(step)),damage?3:1,damage?.16:.04);
        if(damage)for(var player:targets(w)){
            Vec3 mid=player.position().add(0,.9,0),offset=mid.subtract(start);
            double distance=offset.dot(dir);
            if(distance>=0&&distance<=length&&offset.subtract(dir.scale(distance)).lengthSqr()<2.4*2.4)
                hit(player,38,false,false);
        }
    }
    private void cast(ServerLevel w){
        int t=age();Skill s=skill();trackWindup(w,s,t);
        if((s==Skill.BONE_SPIKES||s==Skill.BONE_RAIN)&&(t==30||s==Skill.BONE_RAIN&&t==50)){
            var p=castPlayer(w);if(p!=null){aim=p.position().add(p.getDeltaMovement().scale(3));ring(w,aim,5,bones());}
        }
        if(t<18&&t%4==0){ring(w,aim,s==Skill.BONE_HANDS||s==Skill.CAGE?3:5,s==Skill.LIGHT?ParticleTypes.END_ROD:s==Skill.DARK?ParticleTypes.PORTAL:bones());}
        hold(w);
        switch(s){
            case AXE->{if(t==18){arc(w,7,-.25F,42,true,false);for(var p:targets(w))if(p.distanceToSqr(this)<36&&hasLineOfSight(p))p.addEffect(new MobEffectInstance(ModEffects.CUT,100));}}
            case HAMMER->{if(t==25){area(w,position(),7,52,true,true);fx(w,bones(),castOrigin,45,2);}}
            case COMBO->{if(t==18)arc(w,7,-.1F,34,true,false);if(t==40)area(w,position(),7,58,true,true);}
            case BONE_SPIKES,BONE_RAIN->{if(MotherDragonRules.boneWave(s==Skill.BONE_RAIN?phase():1,t)){ring(w,aim,5,bones());fx(w,bones(),aim.add(0,1,0),55,2);
                for(int i=0;i<4;i++){double a=i*Math.PI/2+t*.12;construct(w,aim.add(Math.cos(a)*2.5,0,Math.sin(a)*2.5),MotherBoneConstruct.SPIKE,20);}
                area(w,aim,5,phase()>=3?38:30,true,false);}}
            case BONE_HANDS,CAGE->{if(t==20){var bone=construct(w,aim,s==Skill.CAGE?MotherBoneConstruct.CAGE:MotherBoneConstruct.HANDS,45);
                if(bone!=null){if(s==Skill.BONE_HANDS)area(w,aim,3,18,true,false);grab(w,false);if(grabbed!=null)grabConstruct=bone.getUUID();}}
                if(t>=20&&t%5==0)ring(w,aim,3,bones());
                if(t==40&&grabbed!=null){var p=w.getServer().getPlayerList().getPlayer(grabbed);if(valid(p))hit(p,28,true,true);}}
            case LIGHT->{if(t>=12&&t<=20&&t%4==0)lightBeam(w,false);if(t==24)lightBeam(w,true);
                if(phase()>=3&&t==32){var p=castPlayer(w);if(p!=null)aim=p.position();}
                if(phase()>=3&&(t==32||t==36||t==40))lightBeam(w,false);
                if(phase()>=3&&t==44)lightBeam(w,true);}
            case DARK->{if(t>=20&&t<=48){pull(w,aim,14);if(t%4==0)fx(w,ParticleTypes.PORTAL,aim,30,2);}if(t==48)area(w,aim,7,36,false,false);}
            case PACK->{if(t==25)spawnPack(w);}
            case BITE->{if(t==19)mouthStrike(w,54,false);}
            case JAWS->{if(t==20){mouthStrike(w,48,false);grab(w,true);}if(t==43&&grabbed!=null){var p=w.getServer().getPlayerList().getPlayer(grabbed);if(valid(p))hit(p,34,true,true);}if(t==56)release(w);}
            case TAILS->{if(t==20)tailStrike(w,-1,42);if(t==38)tailStrike(w,1,46);}
            case BREATH->{if(t==25||phase()>=3&&t==42){Vec3 mouth=partPosition(position(),0);var p=castPlayer(w);Vec3 destination=p==null?aim:p.getEyePosition().add(p.getDeltaMovement().scale(6));var shot=new DragonFireball(w,this,destination.subtract(mouth).normalize());shot.setPos(mouth.x,mouth.y,mouth.z);w.addFreshEntity(shot);playSound(SoundEvents.ENDER_DRAGON_SHOOT,1.5F,.7F);}}
            case WINGS->{if(t==24||phase()>=3&&t==36||phase()==4&&t==44){for(var p:targets(w))if(p.distanceToSqr(this)<15*15&&hasLineOfSight(p)){hit(p,phase()==4?30:23,false,false);p.knockback(1.4,getX()-p.getX(),getZ()-p.getZ());}ring(w,position(),14,ParticleTypes.CLOUD);}}
            case STOMP->{
                if(t<=16&&t%4==0)ring(w,aim,7,bones());
                if(t>=10&&t<=20&&flying())steer(w,aim.add(0,1,0),.9);
                if(t==22){
                    for(var p:targets(w)){Vec3 d=p.position().subtract(position());if(d.horizontalDistanceSqr()<64&&d.y>=-11&&d.y<=3&&hasLineOfSight(p)){
                        hit(p,46,true,true);p.knockback(1.0,getX()-p.getX(),getZ()-p.getZ());}
                        else if(p.position().distanceToSqr(aim)<25&&sight(w,aim.add(0,1,0),p.getEyePosition()))hit(p,34,true,true);}
                    ring(w,aim,8,bones());
                }
            }
            case DIVE->{if(t>=12&&t<=40){var p=castPlayer(w);if(t<=22&&p!=null)aim=p.position().add(p.getDeltaMovement().scale(5));steer(w,aim.add(0,1.2,0),1.05);if(t%8==0)ring(w,aim,7,bones());}if(t==41){area(w,position(),10,64,true,true);area(w,partPosition(position(),0),5,44,true,false);}}
            case CROSS_VOID->{if(t>=20&&t<52)pull(w,aim,18);if(t==52){ring(w,aim,8,ParticleTypes.END_ROD);area(w,aim,8,46,false,false);}}
            case HEART->{if(t>=24&&t<=84&&t%20==4){double r=6+(t-24)/10.0;ring(w,castOrigin,r,ParticleTypes.END_ROD);for(var p:targets(w))if(Math.abs(p.distanceTo(this)-r)<2.5&&hasLineOfSight(p))hit(p,34,false,false);}}
            default->{}
        }
        if(t>=s.duration){release(w);action(Skill.IDLE);rest=MotherDragonRules.recovery(phase());}
    }
    private void steer(ServerLevel w,Vec3 at,double speed){
        Vec3 d=at.subtract(position());if(d.lengthSqr()<1){setDeltaMovement(Vec3.ZERO);return;}
        Vec3 step=d.normalize().scale(speed);float previous=getYRot();face(at);
        if(clear(w,position().add(step),true)){setDeltaMovement(step);stuckTicks=0;}else{setYRot(previous);yBodyRot=yHeadRot=previous;stuckTicks++;for(var alt:new Vec3[]{new Vec3(0,.35,0),forward().scale(-.3),new Vec3(forward().z,0,-forward().x).scale(.3),new Vec3(-forward().z,0,forward().x).scale(.3)})if(clear(w,position().add(alt),true)){setDeltaMovement(alt);return;}setDeltaMovement(Vec3.ZERO);}
    }
    @Override public void move(MoverType type,Vec3 motion){
        if(dragon()&&flying()&&type==MoverType.SELF&&level() instanceof ServerLevel w&&motion.lengthSqr()>.00001){
            int steps=Math.max(1,(int)Math.ceil(motion.length()/.4));
            for(int i=1;i<=steps;i++)if(!clear(w,position().add(motion.scale(i/(double)steps)),true)){motion=Vec3.ZERO;setDeltaMovement(Vec3.ZERO);break;}
        }
        super.move(type,motion);
    }
    private boolean landing(ServerLevel w,ServerPlayer p){
        long now=w.getGameTime();
        if(p.isFallFlying()||p.getY()>getY()+6){landingDestination=null;landUntil=0;return false;}
        if(!flying()&&now<landUntil)return false;
        if(landingDestination==null&&now>=nextLanding&&flying()){
            nextLanding=now+(phase()==2?160:220);
            landingDestination=safeGround(w,true);
            landingDeadline=now+65;
        }
        if(landingDestination==null)return false;
        if(now>=landingDeadline){landingDestination=null;return false;}
        if(position().distanceToSqr(landingDestination)<1.25){
            setDeltaMovement(Vec3.ZERO);flight(false);landingDestination=null;landUntil=now+65;rest=0;return false;
        }
        steer(w,landingDestination,.8);
        return true;
    }
    @Override public void aiStep(){
        super.aiStep();if(!(level() instanceof ServerLevel w)||isNoAi())return;
        if(home==null)home=blockPosition();
        updatePhase(w);bar.setProgress(getHealth()/getMaxHealth());bar.setVisible(fighting());
        if(skill()!=Skill.IDLE)entityData.set(AGE,age()+1);
        if(passed()){
            if(getHealth()!=MotherDragonRules.FLOOR)super.setHealth(MotherDragonRules.FLOOR);
            if(!summons.isEmpty())clearSummons(w);
            if(skill()==Skill.YIELD){
                if(age()%5==0)fx(w,ParticleTypes.PORTAL,position().add(0,2,0),40,2);
                if(dragon()&&age()>=30&&age()%10==0){
                    Vec3 at=safeGround(w,false);
                    if(at!=null){setPos(at.x,at.y,at.z);form(false);flight(false);entityData.set(AGE,30);}
                    else{flight(true);setDeltaMovement(Vec3.ZERO);}
                }else if(!dragon()&&age()>=60){action(Skill.IDLE);}
            }return;
        }
        if(skill()==Skill.TRANSFORM){
            fx(w,ParticleTypes.PORTAL,position().add(0,2,0),25,2);
            if(age()==30){flight(true);Vec3 at=safeHome(w,true);if(at!=null){setPos(at.x,at.y,at.z);form(true);}else flight(false);}
            if(age()>=65){if(dragon()){action(Skill.IDLE);rest=MotherDragonRules.recovery(phase());}else entityData.set(AGE,0);}return;
        }
        if(!fighting()||w.getDifficulty()==Difficulty.PEACEFUL){release(w);clearConstructs(w);setDeltaMovement(Vec3.ZERO);if(w.getDifficulty()==Difficulty.PEACEFUL){setTarget(null);clearSummons(w);action(Skill.IDLE);}return;}
        ServerPlayer p=target(w);setTarget(p);
        if(p==null){release(w);clearConstructs(w);landingDestination=null;action(Skill.IDLE);setDeltaMovement(Vec3.ZERO);return;}
        if(skill()!=Skill.IDLE){cast(w);return;}
        if(dragon()&&landing(w,p))return;
        if(rest>0)rest--;else{choose(w,p);if(skill()!=Skill.IDLE)return;}
        if(dragon()){
            double horizontal=p.position().subtract(position()).horizontalDistanceSqr();
            if(!flying()&&w.getGameTime()<landUntil){if(distanceToSqr(p)>64)getNavigation().moveTo(p,1.0);face(p.position());return;}
            flight(true);
            Vec3 offset=p.position().subtract(position()).multiply(1,0,1).normalize();
            double gap=horizontal>144?6:4,alt=p.isFallFlying()?1.5:2.4;
            Vec3 at=p.position().subtract(offset.scale(gap)).add(0,alt,0);
            if(stuckTicks>12)at=position().add(0,5,0);
            steer(w,at,.52+.055*phase());
        }else if(distanceToSqr(p)>9){getNavigation().moveTo(p,1.55);face(p.position());}
        else {getNavigation().stop();face(p.position());}
    }
    @Override public void addAdditionalSaveData(CompoundTag n){
        super.addAdditionalSaveData(n);n.putInt("MotherPhase",phase());n.putBoolean("MotherDragonForm",dragon());n.putBoolean("MotherActive",fighting());n.putBoolean("MotherAir",flying());
        if(home!=null)n.putLong("MotherHome",home.asLong());
        var list=new ListTag();summons.forEach((id,end)->{var row=new CompoundTag();row.putUUID("Id",id);row.putLong("End",end);list.add(row);});n.put("MotherSummons",list);
    }
    @Override public void readAdditionalSaveData(CompoundTag n){
        super.readAdditionalSaveData(n);int phase=n.contains("MotherPhase")?Math.clamp(n.getInt("MotherPhase"),1,5):MotherDragonRules.phase(getHealth());
        if(getHealth()<=MotherDragonRules.FLOOR)phase=5;
        entityData.set(PHASE,phase);entityData.set(ACTIVE,n.getBoolean("MotherActive")&&phase<5);
        form(phase>1&&n.getBoolean("MotherDragonForm"));flight(dragon()&&(phase==5||n.getBoolean("MotherAir")));
        home=n.contains("MotherHome")?BlockPos.of(n.getLong("MotherHome")):blockPosition();action(phase==5&&dragon()?Skill.YIELD:phase>1&&phase<5&&!dragon()?Skill.TRANSFORM:Skill.IDLE);
        if(phase==5)super.setHealth(MotherDragonRules.FLOOR);
        summons.clear();for(var raw:n.getList("MotherSummons",Tag.TAG_COMPOUND)){var row=(CompoundTag)raw;if(row.hasUUID("Id"))summons.put(row.getUUID("Id"),row.getLong("End"));}
    }
}
