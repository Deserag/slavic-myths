package org.slavicmyths.entity.creatures.end.dragon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;

/** Territorial non-boss End dragon. No EndDragonFight, portal, terrain destruction or crystal healing. */
public final class EndFamilyDragon extends Monster {
    public static final int IDLE=0,BITE=1,TAIL=2,SWIPE=3,BREATH=4,DIVE=5,WING=6;
    private static final EntityDataAccessor<Integer> PROFILE=SynchedEntityData.defineId(EndFamilyDragon.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(EndFamilyDragon.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CAST=SynchedEntityData.defineId(EndFamilyDragon.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FLY=SynchedEntityData.defineId(EndFamilyDragon.class,EntityDataSerializers.BOOLEAN);
    private final EndDragonPart[] parts=new EndDragonPart[6];
    private BlockPos home;
    private Vec3 destination;
    private int retry,cooldown,cast,airTicks;
    private boolean configured;
    public EndFamilyDragon(EntityType<? extends EndFamilyDragon> t,Level w){
        super(t,w);setPersistenceRequired();xpReward=0;
        for(int i=0;i<parts.length;i++)parts[i]=new EndDragonPart(this,i);
        setId(ENTITY_COUNTER.getAndAdd(parts.length+1)+1);
    }
    public static AttributeSupplier.Builder attributes(){
        return createMonsterAttributes().add(Attributes.MAX_HEALTH,80).add(Attributes.ATTACK_DAMAGE,8)
            .add(Attributes.MOVEMENT_SPEED,.29).add(Attributes.FLYING_SPEED,.44).add(Attributes.FOLLOW_RANGE,64)
            .add(Attributes.KNOCKBACK_RESISTANCE,.4);
    }
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        super.defineSynchedData(b);b.define(PROFILE,0);b.define(ACTION,0);b.define(CAST,0);b.define(FLY,false);
    }
    public EndDragonProfile profile(){return EndDragonProfile.byId(entityData.get(PROFILE));}
    @Override protected net.minecraft.network.chat.Component getTypeName(){return net.minecraft.network.chat.Component.translatable("entity.slavicmyths.end_family_dragon."+profile().name().toLowerCase(java.util.Locale.ROOT));}
    public int action(){return entityData.get(ACTION);}
    public int attackTick(){return entityData.get(CAST);}
    public boolean flying(){return profile().winged()&&entityData.get(FLY);}
    public BlockPos home(){return home==null?blockPosition():home;}
    public void configure(EndDragonProfile p,BlockPos anchor){
        entityData.set(PROFILE,p.id);home=anchor.immutable();configured=true;
        applyAttributes(p);setHealth(p.health);setFlight(false);setPersistenceRequired();refreshBody();
    }
    private void applyAttributes(EndDragonProfile p){
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(p.health);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(p.damage);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(p==EndDragonProfile.YOUNG?.29:.25);
        getAttribute(Attributes.FLYING_SPEED).setBaseValue(p.speed);
        getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(p==EndDragonProfile.ADULT?.8:.4);
    }
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor w,DifficultyInstance d,MobSpawnType reason,SpawnGroupData group){
        var result=super.finalizeSpawn(w,d,reason,group);
        if(!configured)configure(EndDragonProfile.weighted(random.nextInt(100)),blockPosition());
        return result;
    }
    @Override protected EntityDimensions getDefaultDimensions(Pose pose){return super.getDefaultDimensions(pose).scale(profile().scale());}
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){
        super.onSyncedDataUpdated(key);if(key==PROFILE)refreshBody();
    }
    private void refreshBody(){
        refreshDimensions();
        if(parts!=null)for(var part:parts)if(part!=null)part.updateSize();
    }
    @Override public boolean isMultipartEntity(){return true;}
    @Override public EndDragonPart[] getParts(){return parts;}
    @Override public void setId(int id){super.setId(id);if(parts!=null)for(int i=0;i<parts.length;i++)if(parts[i]!=null)parts[i].setId(id+i+1);}
    private Vec3 forward(){double a=Math.toRadians(getYRot());return new Vec3(-Math.sin(a),0,Math.cos(a));}
    private Vec3 right(){var f=forward();return new Vec3(f.z,0,-f.x);}
    private void updateParts(){
        float s=profile().scale();var f=forward();var r=right();var base=position();
        Vec3[] offsets={f.scale(1.65*s).add(0,.63*s,0),f.scale(.85*s).add(0,.6*s,0),
            f.scale(-1.35*s).add(0,.55*s,0),f.scale(-2.2*s).add(0,.5*s,0),
            r.scale(flying()?2*s:.85*s).add(0,.85*s,0),r.scale(flying()?-2*s:-.85*s).add(0,.85*s,0)};
        for(int i=0;i<parts.length;i++){
            var at=base.add(offsets[i]);if(i>=4&&!profile().winged())at=base;
            parts[i].setPos(at.x,at.y,at.z);
        }
    }
    @Override public void tick(){super.tick();updateParts();}
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean removeWhenFarAway(double distance){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource source){return profile().winged()?false:super.causeFallDamage(d,m,source);}
    @Override public boolean isAlliedTo(Entity e){return e instanceof EndFamilyDragon||e instanceof EndDragonPart||super.isAlliedTo(e);}
    @Override public boolean hurt(DamageSource source,float amount){
        if(source.getEntity() instanceof EndFamilyDragon||source.getEntity() instanceof EndDragonPart)return false;
        if(source.getDirectEntity() instanceof net.minecraft.world.entity.AreaEffectCloud cloud&&cloud.getOwner() instanceof EndFamilyDragon)return false;
        return super.hurt(source,amount);
    }
    @Override protected SoundEvent getAmbientSound(){return SoundEvents.ENDER_DRAGON_GROWL;}
    @Override protected SoundEvent getHurtSound(DamageSource s){return SoundEvents.ENDER_DRAGON_HURT;}
    @Override protected SoundEvent getDeathSound(){return SoundEvents.ENDER_DRAGON_DEATH;}
    @Override public float getVoicePitch(){return profile().pitch;}
    @Override protected float getSoundVolume(){return profile()==EndDragonProfile.ADULT?1.8F:1F;}
    private void cue(SoundEvent event,float volume){playSound(event,volume,profile().pitch);}
    private boolean valid(LivingEntity e){
        return e instanceof Player p&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&p.level()==level()
            &&distanceToSqr(p)<64*64&&Vec3.atBottomCenterOf(home()).distanceToSqr(p.position())<Math.pow(profile().radius()+18,2);
    }
    public boolean spawnSpaceClear(ServerLevel world){
        return clear(world,Vec3.ZERO,false)&&world.getBlockState(blockPosition().below()).isFaceSturdy(world,blockPosition().below(),Direction.UP);
    }
    private boolean loaded(ServerLevel w,AABB box){
        if(box.minY<w.getMinBuildHeight()||box.maxY>=w.getMaxBuildHeight())return false;
        for(int x=Mth.floor(box.minX)>>4;x<=Mth.floor(box.maxX)>>4;x++)
            for(int z=Mth.floor(box.minZ)>>4;z<=Mth.floor(box.maxZ)>>4;z++)
                if(!w.hasChunkAt(new BlockPos(x<<4,Mth.floor(box.minY),z<<4)))return false;
        return true;
    }
    /** Body collision and conservative head/tail/wing clearance, without synchronous chunk loads. */
    private boolean clear(ServerLevel w,Vec3 motion,boolean air){
        float s=profile().scale();
        AABB body=getBoundingBox().move(motion);
        if(!loaded(w,body)||!w.noCollision(this,body))return false;
        var center=position().add(motion);var f=forward();var r=right();
        for(double distance:new double[]{1.1,1.9,-1.25,-2.1,-2.65}){
            Vec3 p=center.add(f.scale(distance*s)).add(0,.42*s,0);
            AABB b=new AABB(p.x-.4*s,p.y,p.z-.4*s,p.x+.4*s,p.y+.75*s,p.z+.4*s);
            if(!loaded(w,b)||!w.noCollision(this,b))return false;
        }
        if(air&&profile().winged()){
            for(int sign:new int[]{-1,1})for(double reach:new double[]{.9,1.7,2.5,profile().wingSpan/(2.0*s)-.3}){
                Vec3 p=center.add(r.scale(sign*reach*s)).add(0,.7*s,0);
                AABB b=new AABB(p.x-.5*s,p.y-.45*s,p.z-.5*s,p.x+.5*s,p.y+.8*s,p.z+.5*s);
                if(!loaded(w,b)||!w.noCollision(this,b))return false;
            }
        }
        return true;
    }
    private void setFlight(boolean value){
        value=value&&profile().winged();
        entityData.set(FLY,value);setNoGravity(value);
        if(value)getNavigation().stop();else airTicks=0;
    }
    public boolean tryTakeOff(ServerLevel w){
        if(!profile().winged()||flying()||!clear(w,Vec3.ZERO,true)||!clear(w,new Vec3(0,.32,0),true)||!clear(w,new Vec3(0,.9,0),true))return false;
        setFlight(true);setDeltaMovement(0,.32,0);cue(SoundEvents.ENDER_DRAGON_FLAP,1.1F);return true;
    }
    private void turn(Vec3 aim){
        Vec3 d=aim.subtract(position());if(d.horizontalDistanceSqr()<.001)return;
        float before=getYRot();
        setYRot(Mth.approachDegrees(before,(float)Math.toDegrees(Math.atan2(-d.x,d.z)),9));
        if(level() instanceof ServerLevel w&&!clear(w,Vec3.ZERO,flying()))setYRot(before);
        yBodyRot=getYRot();yHeadRot=getYRot();
    }
    private void steer(ServerLevel w,Vec3 aim,double speed){
        Vec3 delta=aim.subtract(position());if(delta.lengthSqr()<.1){setDeltaMovement(getDeltaMovement().scale(.6));return;}
        turn(aim);Vec3 next=getDeltaMovement().scale(.52).add(delta.normalize().scale(speed*.48));
        if(!clear(w,next,true)){
            next=Vec3.ZERO;
            for(var candidate:new Vec3[]{new Vec3(0,.19,0),right().scale(.19),right().scale(-.19),forward().scale(-.18)}){
                if(clear(w,candidate,true)){next=candidate;break;}
            }
            destination=null;retry=0;
        }
        setDeltaMovement(next);
    }
    @Override public void move(MoverType type,Vec3 motion){
        // Vanilla handles the main body/vertical physics. Guard the longer head and tail during
        // horizontal movement as well, including movements requested by ground pathfinding.
        if(type==MoverType.SELF&&level() instanceof ServerLevel w&&!isNoAi()){
            if(flying()&&motion.lengthSqr()>.00001){
                // Wings, head and tail must also clear roofs during pure vertical movement.
                // Subdivide longer motion so a fast dive cannot skip a thin obstacle.
                int samples=Math.max(1,(int)Math.ceil(motion.length()/.35));
                for(int i=1;i<=samples;i++){
                    if(clear(w,motion.scale(i/(double)samples),true))continue;
                    destination=null;retry=0;setDeltaMovement(Vec3.ZERO);
                    motion=Vec3.ZERO;break;
                }
            }else if(!flying()&&motion.horizontalDistanceSqr()>.00001){
                Vec3 horizontal=new Vec3(motion.x,0,motion.z);
                if(!clear(w,horizontal,false)&&!clear(w,horizontal.add(0,Math.max(0,motion.y)+.65,0),false))
                    motion=new Vec3(0,motion.y,0);
            }
        }
        super.move(type,motion);
    }
    private void stopAttack(){if(cast>0){cast=0;entityData.set(CAST,0);entityData.set(ACTION,IDLE);cooldown=Math.max(cooldown,12);}}
    private void startAttack(int action){cast=1;entityData.set(CAST,cast);entityData.set(ACTION,action);cue(SoundEvents.ENDER_DRAGON_GROWL,.85F);}
    private int duration(int a){return switch(a){case BREATH->30;case DIVE->24;case WING->22;case TAIL->20;default->16;};}
    private void attack(ServerLevel w,LivingEntity target){
        int action=action(),elapsed=cast++;float scale=profile().scale();double reach=2.2*scale+1.5;
        if(action==DIVE&&elapsed>=8&&elapsed<=16&&flying())steer(w,target.position().add(0,1.0,0),profile().speed*1.65);
        else if(flying())setDeltaMovement(getDeltaMovement().scale(.72));
        else getNavigation().stop();
        if(elapsed==10&&action==BREATH&&profile().winged()&&valid(target)&&hasLineOfSight(target)){
            Vec3 mouth=position().add(forward().scale(1.8*scale)).add(0,.9*scale,0);
            var shot=new DragonFireball(w,this,target.getEyePosition().subtract(mouth).normalize());
            shot.setPos(mouth.x,mouth.y,mouth.z);
            if(w.addFreshEntity(shot)){cue(SoundEvents.ENDER_DRAGON_SHOOT,1);w.sendParticles(ParticleTypes.DRAGON_BREATH,mouth.x,mouth.y,mouth.z,12,.3,.2,.3,.025);}
        }
        if(elapsed==(action==DIVE?14:10)&&action!=BREATH){
            double radius=action==WING?reach+scale:reach;
            for(var player:w.getEntitiesOfClass(Player.class,getBoundingBox().inflate(radius),p->valid(p)&&hasLineOfSight(p))){
                Vec3 delta=player.position().subtract(position());
                if(delta.lengthSqr()>radius*radius)continue;
                double dot=delta.horizontalDistanceSqr()<.01?1:delta.multiply(1,0,1).normalize().dot(forward());
                if(action==TAIL&&dot>.15||action==BITE&&dot<.25||action==SWIPE&&dot<-.2)continue;
                float damage=profile().damage*(action==DIVE?1.35F:action==WING?1.15F:1F);
                if(player.hurt(damageSources().mobAttack(this),damage)){
                    double strength=action==WING?1.8:action==DIVE?1.2:.65;
                    player.knockback(strength,getX()-player.getX(),getZ()-player.getZ());
                }
            }
            if(action==WING)cue(SoundEvents.ENDER_DRAGON_FLAP,1.4F);
        }
        if(cast>duration(action)){stopAttack();cooldown=action==BREATH?70:action==DIVE?55:30+random.nextInt(15);}
        else entityData.set(CAST,cast);
    }
    @Override public void aiStep(){
        super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive()||isNoAi())return;
        if(getPersistentData().hasUUID("MotherDragonSummon")){
            var owner=w.getEntity(getPersistentData().getUUID("MotherDragonSummon"));
            if(getPersistentData().getLong("MotherDragonUntil")<=w.getGameTime()||!(owner instanceof org.slavicmyths.entity.boss.end.dragonmother.MotherDragon mother)||!mother.fighting()){discard();return;}
        }
        if(!configured)configure(EndDragonProfile.weighted(random.nextInt(100)),blockPosition());
        if(cooldown>0)cooldown--;
        if(flying()){
            airTicks++;if(tickCount%22==0)cue(SoundEvents.ENDER_DRAGON_FLAP,.8F);
        }else if(!profile().winged()&&isNoGravity())setNoGravity(false);
        if(w.getDifficulty()==Difficulty.PEACEFUL){setTarget(null);stopAttack();}
        else if(tickCount%10==Math.floorMod(getId(),10)){
            Player best=null;double nearest=64*64;
            for(var p:w.players())if(valid(p)&&hasLineOfSight(p)&&distanceToSqr(p)<nearest){best=p;nearest=distanceToSqr(p);}
            setTarget(best);
        }
        var target=getTarget();if(!valid(target)){setTarget(null);target=null;stopAttack();}
        Vec3 anchor=Vec3.atBottomCenterOf(home());double leash=profile().radius()+18;
        if(position().distanceToSqr(anchor)>leash*leash){
            setTarget(null);stopAttack();target=null;destination=anchor.add(0,3,0);
            if(!flying()){
                if(profile().winged()&&tryTakeOff(w))return;
                if(tickCount%10==0&&w.hasChunkAt(home()))getNavigation().moveTo(anchor.x,anchor.y,anchor.z,1.1);
                return;
            }
        }
        if(target!=null){
            double distance=distanceTo(target),reach=2.2*profile().scale()+1.5;
            if(cast>0){attack(w,target);return;}
            if(cooldown==0&&hasLineOfSight(target)){
                if(distance<=reach){
                    Vec3 d=target.position().subtract(position()).multiply(1,0,1).normalize();
                    int choice=d.dot(forward())<-.25?TAIL:profile().winged()&&random.nextInt(4)==0?WING:random.nextBoolean()?BITE:SWIPE;
                    if(choice!=TAIL)turn(target.position());startAttack(choice);return;
                }
                if(profile().winged()&&distance<=32&&random.nextInt(3)==0){
                    turn(target.position());startAttack(flying()&&random.nextBoolean()?DIVE:BREATH);return;
                }
            }
            if(profile().winged()&&!flying()&&(distance>reach+5||target.getY()>getY()+4)&&tryTakeOff(w))return;
            if(flying()){
                Vec3 aim=target.position().add(0,distance>reach+4?3.5:1.0,0);
                steer(w,aim,profile().speed);
            }else if(tickCount%10==0&&w.hasChunkAt(target.blockPosition())){
                getNavigation().moveTo(target,1.1);turn(target.position());
            }
            return;
        }
        if(flying()){
            // Return to a real floor instead of dropping into the void. If approach is obstructed, patrol.
            if(airTicks>180&&anchor.distanceToSqr(position())<4&&w.hasChunkAt(home())
                &&w.getBlockState(home().below()).isFaceSturdy(w,home().below(),Direction.UP)
                &&clear(w,anchor.subtract(position()),false)){
                setFlight(false);setDeltaMovement(Vec3.ZERO);return;
            }
            if(airTicks>180)destination=anchor.add(0,.35,0);
            else if(destination==null||--retry<=0||position().distanceToSqr(destination)<5){
                retry=50+random.nextInt(50);destination=null;
                for(int i=0;i<8;i++){
                    int radius=profile().radius();
                    Vec3 at=anchor.add(random.nextInt(radius*2+1)-radius,5+random.nextInt(16),random.nextInt(radius*2+1)-radius);
                    if(at.distanceToSqr(anchor)<radius*radius&&clear(w,at.subtract(position()),true)){destination=at;break;}
                }
            }
            Vec3 aim=destination;if(aim!=null)steer(w,aim,profile().speed*.78);else setDeltaMovement(getDeltaMovement().scale(.65));
        }else{
            if(profile().winged()&&tickCount%100==Math.floorMod(getId(),100)&&random.nextBoolean()&&tryTakeOff(w))return;
            if(tickCount%45==Math.floorMod(getId(),45)){
                int radius=profile().winged()?12:18;
                var at=home().offset(random.nextInt(radius*2+1)-radius,0,random.nextInt(radius*2+1)-radius);
                if(w.hasChunkAt(at))getNavigation().moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,.85);
            }
        }
    }
    @Override public void die(DamageSource source){stopAttack();setFlight(false);super.die(source);}
    @Override public void addAdditionalSaveData(CompoundTag tag){
        super.addAdditionalSaveData(tag);tag.putInt("DragonProfile",profile().id);tag.putBoolean("DragonConfigured",configured);
        if(home!=null)tag.putLong("DragonHome",home.asLong());tag.putBoolean("DragonFlying",flying());
    }
    @Override public void readAdditionalSaveData(CompoundTag tag){
        var p=EndDragonProfile.byId(tag.getInt("DragonProfile"));entityData.set(PROFILE,p.id);applyAttributes(p);
        super.readAdditionalSaveData(tag);applyAttributes(p);setHealth(Math.min(getHealth(),p.health));
        configured=tag.contains("DragonConfigured")?tag.getBoolean("DragonConfigured"):tag.contains("DragonProfile");
        home=tag.contains("DragonHome")?BlockPos.of(tag.getLong("DragonHome")):blockPosition();
        cast=0;cooldown=20;entityData.set(ACTION,IDLE);entityData.set(CAST,0);
        setFlight(tag.getBoolean("DragonFlying"));refreshBody();
    }
}
