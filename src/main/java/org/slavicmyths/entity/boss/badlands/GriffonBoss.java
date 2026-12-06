package org.slavicmyths.entity.boss.badlands;

import org.slavicmyths.badlands.GriffonBossPose;
import org.slavicmyths.badlands.GriffonBossRules;
import org.slavicmyths.badlands.GriffonVulture;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;


import org.slavicmyths.world.biomes.BiomePolicies;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import org.slavicmyths.combat.*;
import org.slavicmyths.registry.ModEntities;
import static org.slavicmyths.badlands.GriffonBossRules.*;

/** Neutral until directly provoked by a player or by damage to its own flock. */
public final class GriffonBoss extends PathfinderMob {
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(GriffonBoss.class,EntityDataSerializers.INT),
        AGE=SynchedEntityData.defineId(GriffonBoss.class,EntityDataSerializers.INT), PHASE=SynchedEntityData.defineId(GriffonBoss.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> AIR=SynchedEntityData.defineId(GriffonBoss.class,EntityDataSerializers.BOOLEAN);
    private final ServerBossEvent bar=new CreatureBossBar(this,Component.translatableWithFallback("entity.slavicmyths.great_griffon_vulture","Великий белоголовый сип"),BossEvent.BossBarColor.BLUE,BossEvent.BossBarOverlay.PROGRESS);
    private final Section[] sections=new Section[7];
    private final Map<UUID,Long> threats=new HashMap<>();
    private final Set<UUID> hit=new HashSet<>();
    private final long[] ready=new long[12];
    private Vec3 home,aim,actionOrigin;
    private UUID locked,grabbed;
    private int flockSize,reinforcements=REINFORCEMENTS,rest=30,groundWindow,sequence,landingTicks;
    private boolean flockCreated,forceLand,callUsed;
    private float leftDamage,rightDamage,escape;
    private long dustUntil;
    private Vec3 dustAt;
    public GriffonBoss(EntityType<? extends GriffonBoss> type,Level world){
        super(type,world);setPersistenceRequired();xpReward=90;
        sections[0]=new Section(this,0,1.35F,1.5F);
        for(int i=1;i<=4;i++)sections[i]=new Section(this,i,2.4F,1.45F);
        for(int i=5;i<=6;i++)sections[i]=new Section(this,i,.9F,1.15F);
        updateSections(GriffonBossPose.sample(REST,1,0,false,0));
    }
    public static AttributeSupplier.Builder attributes(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,HP).add(Attributes.ARMOR,ARMOR).add(Attributes.ARMOR_TOUGHNESS,TOUGHNESS).add(Attributes.ATTACK_DAMAGE,BASE_DAMAGE).add(Attributes.MOVEMENT_SPEED,.30).add(Attributes.FLYING_SPEED,.65).add(Attributes.FOLLOW_RANGE,80).add(Attributes.KNOCKBACK_RESISTANCE,.85);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(ACTION,REST);b.define(AGE,0);b.define(PHASE,1);b.define(AIR,false);}
    public int action(){return entityData.get(ACTION);}
    public int actionAge(){return entityData.get(AGE);}
    private float phaseHealth(){return org.slavicmyths.dungeon.DungeonGuardians.guardian(this)?getHealth()/getMaxHealth()*HP:getHealth();}
    public int phase(){return entityData.get(PHASE);}
    public boolean airborne(){return entityData.get(AIR);}
    public boolean inCombat(){return !threats.isEmpty()&&getTarget()!=null;}
    private void air(boolean value){entityData.set(AIR,value);setNoGravity(value);}
    @Override public int getMaxSpawnClusterSize(){return 1;}
    @Override public boolean removeWhenFarAway(double d){return false;}
    @Override public boolean causeFallDamage(float a,float b,DamageSource source){return false;}
    @Override public boolean isPushable(){return false;}
    public static void placements(RegisterSpawnPlacementsEvent e){e.register(ModEntities.GREAT_GRIFFON_VULTURE.get(),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,GriffonBoss::canSpawn,RegisterSpawnPlacementsEvent.Operation.REPLACE);}
    private static boolean canSpawn(EntityType<GriffonBoss> type,ServerLevelAccessor w,MobSpawnType reason,BlockPos p,RandomSource random){
        var b=w.getBiome(p);
        return w.getLevel().dimension()==Level.OVERWORLD&&w.getLevel().getDifficulty()!=Difficulty.PEACEFUL&&BiomePolicies.isVanillaBadlands(b)
            &&w.canSeeSky(p)&&w.getFluidState(p).isEmpty()&&w.getBlockState(p.below()).isFaceSturdy(w,p.below(),Direction.UP)
            &&Mob.checkMobSpawnRules(type,w,reason,p,random)&&w.getLevel().getEntitiesOfClass(GriffonBoss.class,new net.minecraft.world.phys.AABB(p).inflate(256),GriffonBoss::isAlive).isEmpty()
            &&w.getLevel().noCollision(new net.minecraft.world.phys.AABB(p.getX()-2,p.getY(),p.getZ()-2,p.getX()+3,p.getY()+5,p.getZ()+3));
    }
    public static final class Section extends PartEntity<GriffonBoss>{
        private final int index;private final float width,height;
        Section(GriffonBoss boss,int index,float width,float height){super(boss);this.index=index;this.width=width;this.height=height;noPhysics=true;refreshDimensions();}
        @Override protected void defineSynchedData(SynchedEntityData.Builder b){}
        @Override protected void addAdditionalSaveData(CompoundTag n){}
        @Override protected void readAdditionalSaveData(CompoundTag n){}
        @Override public EntityDimensions getDimensions(Pose p){return EntityDimensions.scalable(width,height);}
        @Override public boolean isPickable(){return getParent().isAlive();}
        @Override public boolean shouldBeSaved(){return false;}
        @Override public boolean is(Entity e){return e==this||e==getParent();}
        @Override public boolean hurt(DamageSource s,float a){return getParent().hurtPart(index,s,a);}
    }
    @Override public boolean isMultipartEntity(){return true;}
    @Override public PartEntity<?>[] getParts(){return sections;}
    @Override public void setId(int id){super.setId(id);if(sections!=null)for(int i=0;i<sections.length;i++)if(sections[i]!=null)sections[i].setId(id+i+1);}
    /** Same Python joints as model: compose rotation Z,Y,X and convert to world coordinates. */
    private static Vec3 rotation(Vec3 v,double x,double y,double z){
        double a=Math.toRadians(x),b=Math.toRadians(y),c=Math.toRadians(z);
        double xx=v.x,yy=Math.cos(a)*v.y-Math.sin(a)*v.z,zz=Math.sin(a)*v.y+Math.cos(a)*v.z;
        double X=Math.cos(b)*xx+Math.sin(b)*zz,Z=-Math.sin(b)*xx+Math.cos(b)*zz;
        return new Vec3(Math.cos(c)*X-Math.sin(c)*yy,Math.sin(c)*X+Math.cos(c)*yy,Z);
    }
    private void place(int index,Vec3 local,GriffonBossPose p){
        Vec3 v=rotation(local,p.pitch(),p.bank(),0).scale(1.14);
        Vec3 f=forward(),side=new Vec3(-f.z,0,f.x);
        Vec3 c=position().add(side.scale(v.x)).add(f.scale(-v.y)).add(0,v.z,0);
        Section part=sections[index];part.setPos(c.x,c.y-part.getBbHeight()*.5,c.z);
    }
    private void updateSections(GriffonBossPose p){
        if(sections[0]==null)return;
        Vec3 head=rotation(new Vec3(0,-.04,.24),-p.neck()*.30,0,0).add(0,-.33,1.23);
        head=rotation(head,p.neck(),0,0).add(0,-.98,2.37);place(0,head,p);
        for(int s:new int[]{-1,1}){
            int index=s<0?1:3;
            Vec3 wing=rotation(new Vec3(s*1.1,.55,0),0,p.wingY(s),p.wingZ(s)).add(s*.75,-.30,2.46);
            Vec3 tip=rotation(new Vec3(s*1.25,1.0,0),0,p.tipY(s),p.tipZ(s)).add(s*2.18,.13,-.04);
            tip=rotation(tip,0,p.wingY(s),p.wingZ(s)).add(s*.75,-.30,2.46);
            place(index,wing,p);place(index+1,tip,p);
            Vec3 leg=rotation(new Vec3(0,-.18,-.9),p.legs()+s*p.stride(),0,0).add(s*.49,.02,1.36);
            place(s<0?5:6,leg,p);
        }
    }
    private boolean valid(ServerPlayer p){return p!=null&&org.slavicmyths.dungeon.DungeonGuardians.canTarget(this,p)&&p!=null&&p.level()==level()&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&distanceToSqr(p)<80*80&&(home==null||p.position().distanceToSqr(home)<80*80);}
    public void provoke(ServerPlayer p){
        if(!valid(p)||!(level() instanceof ServerLevel w)||!isAlive())return;
        threats.put(p.getUUID(),w.getGameTime()+1200);
        if(getTarget()==null)setTarget(p);
        orderFlock(w,p);
    }
    private boolean hostile(ServerPlayer p){return valid(p)&&(org.slavicmyths.dungeon.DungeonGuardians.guardian(this)||threats.getOrDefault(p.getUUID(),0L)>level().getGameTime());}
    @Override public boolean hurt(DamageSource src,float amount){
        float before=getHealth();boolean h=super.hurt(src,amount);
        if(h&&!level().isClientSide&&grabbed!=null)escape+=Math.max(0,before-getHealth());
        if(h&&!level().isClientSide&&src.getEntity() instanceof ServerPlayer p)provoke(p);
        return h;
    }
    private boolean hurtPart(int index,DamageSource src,float amount){
        float before=getHealth();boolean success=hurt(src,amount*partMultiplier(index));
        if(success&&!level().isClientSide&&phase()==1&&index>=1&&index<=4){
            if(index<=2)leftDamage+=Math.max(0,before-getHealth());else rightDamage+=Math.max(0,before-getHealth());
            if(Math.max(leftDamage,rightDamage)>=WING_THRESHOLD){forceLand=true;leftDamage=rightDamage=0;}
        }
        return success;
    }
    private List<GriffonVulture> flock(ServerLevel w){return w.getEntitiesOfClass(GriffonVulture.class,getBoundingBox().inflate(96),v->v.isAlive()&&v.belongsTo(getUUID()));}
    private void orderFlock(ServerLevel w,ServerPlayer p){for(var v:flock(w))v.bossOrder(p,w.getGameTime()+600);}
    private boolean spawnFlock(ServerLevel w,int count){
        if(count<=0)return true;
        List<GriffonVulture> made=new ArrayList<>();
        Vec3 center=home==null?position():home;
        for(int i=0;i<36&&made.size()<count;i++){
            double a=i*Math.PI/6,rad=4+(i/12)*2;
            Vec3 pos=center.add(Math.cos(a)*rad,4+(i/12)*2,Math.sin(a)*rad);
            BlockPos bp=BlockPos.containing(pos);
            if(!w.hasChunkAt(bp)||pos.y>w.getMaxBuildHeight()-3||!w.getFluidState(bp).isEmpty())continue;
            var v=ModEntities.GRIFFON_VULTURE.get().create(w);if(v==null)continue;
            v.moveTo(pos.x,pos.y,pos.z,getYRot(),0);
            if(!w.noCollision(v,v.getBoundingBox())||made.stream().anyMatch(x->x.getBoundingBox().intersects(v.getBoundingBox())))continue;
            v.bindBoss(this);made.add(v);
        }
        if(made.size()!=count)return false;
        List<GriffonVulture> added=new ArrayList<>();
        for(var v:made){if(!w.addFreshEntity(v)){added.forEach(Entity::discard);return false;}added.add(v);}
        return true;
    }
    private void releaseFlock(ServerLevel w){for(var v:flock(w)){if(org.slavicmyths.dungeon.DungeonGuardians.guardian(this))v.discard();else v.releaseBoss();}}
    private ServerPlayer player(ServerLevel w,UUID id){return id==null?null:w.getServer().getPlayerList().getPlayer(id);}
    private ServerPlayer select(ServerLevel w){
        long now=w.getGameTime();threats.entrySet().removeIf(x->x.getValue()<=now);
        ServerPlayer old=player(w,locked);
        if(hostile(old))return old;
        return w.players().stream().filter(this::hostile).min(Comparator.comparingDouble(p->distanceToSqr(p))).orElse(null);
    }
    private Vec3 forward(){return Vec3.directionFromRotation(0,getYRot()).multiply(1,0,1).normalize();}
    private static Vec3 flat(Vec3 v){return v.multiply(1,0,1);}
    private void face(Vec3 v){Vec3 d=flat(v.subtract(position()));if(d.lengthSqr()<.001)return;float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z));setYRot(yaw);yHeadRot=yBodyRot=yaw;}
    private void fly(Vec3 v,double speed){
        Vec3 d=v.subtract(position());
        if(d.lengthSqr()<.04){setDeltaMovement(getDeltaMovement().scale(.3));return;}
        Vec3 delta=getDeltaMovement().scale(.35).add(d.normalize().scale(Math.min(speed,d.length())*.65));
        if(level().noCollision(this,getBoundingBox().expandTowards(delta)))setDeltaMovement(delta);
        else{Vec3 up=new Vec3(0,.35,0);setDeltaMovement(level().noCollision(this,getBoundingBox().move(up))&&getY()<level().getMaxBuildHeight()-6?up:Vec3.ZERO);}
        face(v);
    }
    private void stop(){getNavigation().stop();setDeltaMovement(0,airborne()?0:getDeltaMovement().y,0);}
    private Vec3 surface(ServerLevel w,Vec3 near){
        for(int i=0;i<17;i++){
            double a=i*Math.PI/4,rad=i==0?0:3+(i/9)*4;
            BlockPos p=BlockPos.containing(near.x+Math.cos(a)*rad,0,near.z+Math.sin(a)*rad);
            if(!w.hasChunkAt(p))continue;
            if(org.slavicmyths.dungeon.DungeonGuardians.guardian(this)){
                // Dungeon arenas are covered: use the spawn floor rather than the surface above the roof.
                if(home==null)continue;
                p=BlockPos.containing(p.getX()+.5,home.y,p.getZ()+.5);
            }else p=w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,p);
            if(!w.getFluidState(p).isEmpty()||!w.getBlockState(p.below()).isFaceSturdy(w,p.below(),Direction.UP))continue;
            Vec3 v=Vec3.atBottomCenterOf(p);
            if(w.noCollision(this,getBoundingBox().move(v.subtract(position()))))return v;
        }
        return null;
    }
    private void start(int a,ServerPlayer p){
        entityData.set(ACTION,a);entityData.set(AGE,0);hit.clear();escape=0;grabbed=null;
        locked=p==null?null:p.getUUID();aim=p==null?position():p.position();actionOrigin=position();landingTicks=0;
        getNavigation().stop();
        if(a>=DIVE&&a<=CHARGE){ready[a]=level().getGameTime()+cooldown(a,phase());playSound(SoundEvents.PHANTOM_AMBIENT,1.4F,.65F);}
        if(a==FLIGHT||a==DIVE||a==GRAB)air(true);
    }
    private void finish(){grabbed=null;locked=null;entityData.set(ACTION,REST);entityData.set(AGE,0);rest=phase()==2?13:24;hit.clear();}
    private boolean available(int a){return allowed(a,phase())&&ready[a]<=level().getGameTime();}
    private boolean hitPlayer(ServerPlayer p,int a,double kb){
        if(!hostile(p)||!hasLineOfSight(p)||!CombatTargeting.canAttack(this,p,CombatTargeting.Context.AREA)||!hit.add(p.getUUID()))return false;
        if(!p.hurt(damageSources().mobAttack(this),damage(a,phase())))return false;
        if(kb>0)p.knockback(kb,getX()-p.getX(),getZ()-p.getZ());
        return true;
    }
    private void area(ServerLevel w,int a,Vec3 center,double radius,double height,double dot,double kb){
        for(var p:w.players())if(hostile(p)&&flat(p.position().subtract(center)).lengthSqr()<=radius*radius&&Math.abs(p.getY()-center.y)<=height&&forward().dot(flat(p.position().subtract(position())).normalize())>=dot)hitPlayer(p,a,kb);
    }
    private void ring(ServerLevel w,Vec3 center,double radius){
        for(int i=0;i<24;i++){double a=i*Math.PI/12;w.sendParticles(ParticleTypes.CLOUD,center.x+Math.cos(a)*radius,center.y+.15,center.z+Math.sin(a)*radius,1,0,0,0,0);}
    }
    private void land(ServerLevel w,ServerPlayer target){
        if(onGround()){air(false);stop();groundWindow=100;finish();return;}
        if(++landingTicks%15==1||aim==null){Vec3 p=surface(w,target==null?(home==null?position():home):target.position());if(p==null&&home!=null)p=surface(w,home);if(p!=null)aim=p;}
        if(phase()==1&&airborne()&&aim!=null&&flat(aim.subtract(position())).lengthSqr()>2&&landingTicks<100)fly(new Vec3(aim.x,Math.max(aim.y+1,getY()-.3),aim.z),.43);
        else{air(false);setDeltaMovement(getDeltaMovement().multiply(.25,1,.25).add(0,-.07,0));}
        if(landingTicks>160){air(false);setDeltaMovement(0,Math.min(getDeltaMovement().y,-.18),0);}
    }
    @Override public void tick(){
        super.tick();
        if(!(level() instanceof ServerLevel w)){updateSections(GriffonBossPose.sample(action(),phase(),actionAge(),airborne(),0));return;}
        if(!isAlive()){bar.removeAllPlayers();return;}
        if(isNoAi())return;
        if(home==null)home=position();
        if(!flockCreated&&tickCount%100==1){
            if(flockSize==0)flockSize=FLOCK_MIN+random.nextInt(FLOCK_MAX-FLOCK_MIN+1);
            if(spawnFlock(w,flockSize))flockCreated=true;
        }
        if(tickCount%20==0){
            for(var p:List.copyOf(bar.getPlayers()))if(p.isSpectator()||distanceToSqr(p)>80*80)bar.removePlayer(p);
            for(var p:w.players())if(!p.isSpectator()&&distanceToSqr(p)<=80*80&&!bar.getPlayers().contains(p))bar.addPlayer(p);
        }
        bar.setProgress(Math.clamp(getHealth()/getMaxHealth(),0,1));
        ServerPlayer target=select(w);if(getTarget()!=target)setTarget(target);
        if(target!=null&&tickCount%40==0)orderFlock(w,target);
        if(groundWindow>0&&onGround())groundWindow--;
        if(dustAt!=null&&w.getGameTime()<dustUntil){
            if(tickCount%5==0)w.sendParticles(ParticleTypes.CLOUD,dustAt.x,dustAt.y+1,dustAt.z,22,4,.9,4,.01);
            if(tickCount%10==0)for(var p:w.players())if(hostile(p)&&p.position().distanceToSqr(dustAt)<64&&hasLineOfSight(p)){p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,30,0));p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,25,0));}
        }else dustAt=null;
        if(phase()==1&&GriffonBossRules.phase(phaseHealth())==2){
            entityData.set(PHASE,2);forceLand=false;start(TRANSITION,target);air(false);playSound(SoundEvents.PHANTOM_HURT,2,.55F);
        }
        if(forceLand&&phase()==1){forceLand=false;if(action()!=LAND)start(LAND,target);}
        if(target==null&&action()!=REST&&action()!=LAND&&action()!=TRANSITION){start(LAND,null);}
        if(action()!=REST){entityData.set(AGE,actionAge()+1);advance(w,target);}
        else if(target==null){
            stop();
            if(!onGround()){start(LAND,null);}else if(position().distanceToSqr(home)>25)getNavigation().moveTo(home.x,home.y,home.z,1);
        }else choose(w,target);
        updateSections(GriffonBossPose.sample(action(),phase(),actionAge(),airborne(),0));
    }
    private void choose(ServerLevel w,ServerPlayer p){
        if(phase()==2&&!onGround()){start(LAND,p);return;}
        if(rest>0){rest--;if(!airborne())stop();return;}
        double d=flat(p.position().subtract(position())).length();
        if(phase()==1&&groundWindow<=0&&!airborne()&&available(DIVE)&&d>5){start(FLIGHT,p);return;}
        if(airborne()){start(available(DIVE)?DIVE:LAND,p);return;}
        int[] options=phase()==1?new int[]{PECK,WING,CALL,GRAB,DIVE}:new int[]{PECK,WING,DUST,CHARGE};
        for(int i=0;i<options.length;i++){
            int a=options[Math.floorMod(sequence+i,options.length)];
            if(!available(a)||a==CALL&&callUsed||groundWindow>0&&(a==DIVE||a==GRAB))continue;
            boolean close=a==PECK?d<=4.2:a==WING?d<=6:a==GRAB?d<=14:a==DUST?d<=8:a==CHARGE?d<=18:a==DIVE?d<=30:d<=26;
            if(close&&Math.abs(p.getY()-getY())<12&&hasLineOfSight(p)){sequence+=i+1;face(p.position());start(a,p);return;}
        }
        if(phase()==1&&groundWindow<=0&&available(DIVE)){start(FLIGHT,p);return;}
        getNavigation().moveTo(p,1.2);
    }
    private void advance(ServerLevel w,ServerPlayer p){
        int a=action(),n=actionAge();
        if(a==LAND){land(w,p);return;}
        if(a==TRANSITION){
            air(false);setDeltaMovement(getDeltaMovement().multiply(.65,1,.65));
            if(n%5==0)w.sendParticles(ParticleTypes.CLOUD,getX(),getY()+2,getZ(),8,1,.6,1,.02);
            if(n>=duration(a)){if(onGround()){groundWindow=100;finish();}else start(LAND,p);}return;
        }
        if(p==null){start(LAND,null);return;}
        switch(a){
            case FLIGHT->{
                double theta=n*.05+getId();Vec3 c=p.position().add(Math.cos(theta)*10,0,Math.sin(theta)*10);
                Vec3 ground=surface(w,c);double y=Math.min(w.getMaxBuildHeight()-7,Math.max(p.getY()+7,ground==null?p.getY()+7:ground.y+7));
                fly(new Vec3(c.x,y,c.z),.62);
                if(n>=70){if(available(DIVE))start(DIVE,p);else start(LAND,p);}
            }
            case DIVE->{
                if(n<22){fly(actionOrigin.add(0,7,0),.57);if(n==15)ring(w,p.position(),3);}
                else if(n==22){aim=p.position();ring(w,aim,3);}
                else if(n<=40){fly(aim.add(0,.3,0),1.2);if(position().distanceToSqr(aim)<5||n==40){if(position().distanceToSqr(aim)<16){area(w,DIVE,position(),4,3,-1,1.2);ring(w,position(),3);}entityData.set(AGE,40);stop();air(false);}}
                else if(n>=duration(a))start(LAND,p);
            }
            case WING->{stop();if(n<9)face(p.position());if(n==contact(a)){area(w,a,position(),7,3,-1,1.9);ring(w,position(),6);}if(n>=duration(a))finish();}
            case PECK->{stop();if(n<7)face(p.position());if(n==contact(a))area(w,a,position().add(forward().scale(1.7)),3,2.8,.45,.6);if(n>=duration(a))finish();}
            case GRAB->{
                if(n<22)fly(p.position().add(0,2.4,0),.8);
                if(n==contact(a)&&distanceToSqr(p)<16&&getY()-p.getY()>=1.8&&CombatTargeting.canControl(this,p)&&hitPlayer(p,a,.1)){grabbed=p.getUUID();actionOrigin=position();}
                if(n>=22&&n<49&&grabbed!=null){
                    ServerPlayer victim=player(w,grabbed);
                    if(!hostile(victim)||escape>=GRAB_ESCAPE){grabbed=null;start(LAND,p);return;}
                    fly(actionOrigin.add(0,Math.min(8,w.getMaxBuildHeight()-6-actionOrigin.y),0),.42);
                    Vec3 at=position().add(forward().scale(.6)).add(0,-1.2,0);
                    Vec3 delta=at.subtract(victim.position());
                    if(delta.lengthSqr()>16||!w.noCollision(victim,victim.getBoundingBox().expandTowards(delta))||!hasLineOfSight(victim)){grabbed=null;start(LAND,p);return;}
                    victim.teleportTo(at.x,at.y,at.z);victim.setDeltaMovement(Vec3.ZERO);victim.fallDistance=0;
                }else if(n>=49){grabbed=null;start(LAND,p);}else if(n>22&&grabbed==null)start(LAND,p);
            }
            case DUST->{stop();if(n==contact(a)){dustAt=position();dustUntil=w.getGameTime()+100;area(w,a,dustAt,8,3,-1,.3);ring(w,dustAt,8);}if(n>=duration(a))finish();}
            case CALL->{stop();if(n==contact(a)){callUsed=true;int count=Math.min(reinforcements,Math.max(0,flockSize-flock(w).size()));if(spawnFlock(w,count))reinforcements-=count;orderFlock(w,p);}if(n>=duration(a))finish();}
            case CHARGE->{
                if(n<10){stop();face(p.position());if(n==9){aim=p.position();ring(w,aim,2);}}
                else if(n<=29){Vec3 d=flat(aim.subtract(position()));if(d.lengthSqr()>1){Vec3 v=d.normalize().scale(.82);if(w.noCollision(this,getBoundingBox().expandTowards(v)))setDeltaMovement(v.x,getDeltaMovement().y,v.z);else stop();face(aim);}area(w,a,position(),3.4,2.5,-.1,1.2);}
                else stop();if(n>=duration(a))finish();
            }
            default->finish();
        }
    }
    @Override public void die(DamageSource s){if(level() instanceof ServerLevel w)releaseFlock(w);grabbed=null;bar.removeAllPlayers();entityData.set(ACTION,DEATH);entityData.set(AGE,0);super.die(s);}
    @Override protected void tickDeath(){entityData.set(AGE,Math.min(duration(DEATH),actionAge()+1));super.tickDeath();}
    @Override public void remove(RemovalReason r){bar.removeAllPlayers();if(level() instanceof ServerLevel w&&r.shouldDestroy())releaseFlock(w);super.remove(r);}
    @Override public void addAdditionalSaveData(CompoundTag n){
        super.addAdditionalSaveData(n);n.putInt("GriffonPhase",phase());n.putInt("FlockSize",flockSize);n.putBoolean("FlockCreated",flockCreated);n.putBoolean("CallUsed",callUsed);n.putInt("Reinforcements",reinforcements);n.putLongArray("Ready",ready);n.putFloat("LeftWing",leftDamage);n.putFloat("RightWing",rightDamage);n.putInt("GroundWindow",groundWindow);
        if(home!=null){n.putDouble("HomeX",home.x);n.putDouble("HomeY",home.y);n.putDouble("HomeZ",home.z);}
        ListTag list=new ListTag();threats.forEach((id,until)->{CompoundTag t=new CompoundTag();t.putUUID("Player",id);t.putLong("Until",until);list.add(t);});n.put("Threats",list);
    }
    @Override public void readAdditionalSaveData(CompoundTag n){
        super.readAdditionalSaveData(n);entityData.set(PHASE,Math.max(GriffonBossRules.phase(phaseHealth()),Math.clamp(n.getInt("GriffonPhase"),1,2)));flockSize=n.getInt("FlockSize");flockCreated=n.getBoolean("FlockCreated");callUsed=n.getBoolean("CallUsed");reinforcements=n.contains("Reinforcements")?Math.clamp(n.getInt("Reinforcements"),0,REINFORCEMENTS):REINFORCEMENTS;long[] cd=n.getLongArray("Ready");System.arraycopy(cd,0,ready,0,Math.min(cd.length,ready.length));leftDamage=n.getFloat("LeftWing");rightDamage=n.getFloat("RightWing");groundWindow=n.getInt("GroundWindow");
        if(n.contains("HomeX"))home=new Vec3(n.getDouble("HomeX"),n.getDouble("HomeY"),n.getDouble("HomeZ"));
        threats.clear();for(var v:n.getList("Threats",10)){CompoundTag t=(CompoundTag)v;if(t.hasUUID("Player"))threats.put(t.getUUID("Player"),t.getLong("Until"));}
        air(false);finish();
    }
}
