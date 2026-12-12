package org.slavicmyths.entity.boss.end.academy;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.registry.ModItems;

public final class MorStudent extends Monster {
    private static final EntityDataAccessor<Boolean> FEMALE=SynchedEntityData.defineId(MorStudent.class,EntityDataSerializers.BOOLEAN),SOLID=SynchedEntityData.defineId(MorStudent.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ATTACK=SynchedEntityData.defineId(MorStudent.class,EntityDataSerializers.INT),AGE=SynchedEntityData.defineId(MorStudent.class,EntityDataSerializers.INT);
    private boolean initialized;private UUID site,owner,locked;private BlockPos home;private long expires;private int delay=20,age,attack,scan;
    private final StudentCombat combat=new StudentCombat(this);
    public MorStudent(EntityType<? extends MorStudent> t,Level w){super(t,w);xpReward=8;}
    public boolean spirit(){return getType()==MorStudentContent.SPIRIT.get();}
    public boolean female(){return entityData.get(FEMALE);}
    public boolean tangible(){return !spirit()||entityData.get(SOLID)||org.slavicmyths.content.weapons.academy.AcademyRewardSummons.owned(this);}
    public int attack(){return entityData.get(ATTACK);}
    public int attackAge(){return entityData.get(AGE);}
    public UUID site(){return site;}
    public boolean summoned(){return owner!=null;}
    public static AttributeSupplier.Builder attributes(boolean spirit){return createMobAttributes().add(Attributes.MAX_HEALTH,spirit?50:80).add(Attributes.ARMOR,spirit?0:6).add(Attributes.MOVEMENT_SPEED,spirit?.27:.29).add(Attributes.ATTACK_DAMAGE,spirit?10:12).add(Attributes.FOLLOW_RANGE,24).add(Attributes.KNOCKBACK_RESISTANCE,spirit?.1:.25);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(FEMALE,false);b.define(SOLID,false);b.define(ATTACK,0);b.define(AGE,0);}
    public static Item weaponForRoll(int n){return n<40?Items.AIR:n<60?Items.IRON_SWORD:n<70?Items.DIAMOND_SWORD:n<85?ModItems.PERUNITE_SWORD.get():n<95?ModItems.PERUNITE_AXE.get():ModItems.PERUNITE_MACE.get();}
    public void initialize(){if(initialized)return;initialized=true;entityData.set(FEMALE,getRandom().nextBoolean());setNoGravity(spirit());if(!spirit()){Item item=weaponForRoll(getRandom().nextInt(100));if(!getMainHandItem().isEmpty())return;if(item!=Items.AIR){ItemStack stack=new ItemStack(item);if(stack.isDamageableItem())stack.setDamageValue((int)(stack.getMaxDamage()*.6));setItemSlot(EquipmentSlot.MAINHAND,stack);setDropChance(EquipmentSlot.MAINHAND,.02F);}}}
    public void bind(UUID id,BlockPos pos){site=id;home=pos.immutable();}
    public void bindSummon(LivingEntity source,int life){owner=source.getUUID();expires=level().getGameTime()+life;home=source.blockPosition();initialize();setDropChance(EquipmentSlot.MAINHAND,0);xpReward=0;}
    public boolean eligible(LivingEntity e){return e!=this&&AcademyMorFaction.enemy(e)&&(home==null||e.position().distanceToSqr(Vec3.atCenterOf(home))<48*48);}
    @Override public boolean canBeAffected(MobEffectInstance e){return !e.is(ModEffects.VOID_BLIGHT)&&!e.is(ModEffects.MOROVA_PLAGUE)&&super.canBeAffected(e);}
    @Override public boolean isPickable(){return tangible()&&super.isPickable();}
    @Override public boolean isPushable(){return tangible()&&super.isPushable();}
    @Override public boolean hurt(DamageSource s,float a){
        if(!org.slavicmyths.content.weapons.academy.AcademyRewardSummons.owned(this)&&(AcademyMorFaction.member(s.getEntity())||AcademyMorFaction.member(s.getDirectEntity())))return false;
        if(!tangible()&&s.getEntity() instanceof LivingEntity e&&distanceToSqr(e)<=9)entityData.set(SOLID,true);
        if(!tangible()&&!s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))return false;
        return super.hurt(s,a);
    }
    @Override public boolean causeFallDamage(float d,float m,DamageSource s){return !spirit()&&super.causeFallDamage(d,m,s);}
    private void publish(int s,int a){entityData.set(ATTACK,s);entityData.set(AGE,a);}
    private void face(LivingEntity e){Vec3 d=e.position().subtract(position());float y=Mth.approachDegrees(yBodyRot,(float)Math.toDegrees(Math.atan2(-d.x,d.z)),18);setYRot(y);yBodyRot=y;setYHeadRot(y);}
    private void fly(ServerLevel w,LivingEntity e,double speed){Vec3 d=StudentCombat.center(e).subtract(StudentCombat.center(this));double r=d.length();Vec3 step=r<2?Vec3.ZERO:d.normalize().scale(Math.min(speed,r*.2));if(w.hasChunkAt(BlockPos.containing(position().add(step)))&&w.noCollision(this,getBoundingBox().move(step)))setDeltaMovement(step);else setDeltaMovement(Vec3.ZERO);}
    @Override public void aiStep(){super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive()||isNoAi())return;initialize();
        if(owner!=null&&(w.getGameTime()>=expires||!(w.getEntity(owner) instanceof LivingEntity e)||!e.isAlive())){discard();return;}
        if(w.getDifficulty()==Difficulty.PEACEFUL){discard();return;}
        if(owner==null&&site!=null&&home!=null&&w.getGameTime()%20==0&&org.slavicmyths.worldgen.ManualStructureRecords.get(w).entries().stream().anyMatch(a->a.id().equals(site)&&getY()<a.arrival().getY()-1&&Math.abs(getX()-a.arrival().getX())<=65&&Math.abs(getZ()-(a.arrival().getZ()-55))<=60)){discard();return;}
        if(home!=null&&position().distanceToSqr(Vec3.atCenterOf(home))>48*48){discard();return;}
        setNoGravity(spirit());if(--scan<=0){scan=10;LivingEntity next=w.getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(24,12,24),this::eligible).stream().filter(this::hasLineOfSight).min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null);setTarget(next);}
        LivingEntity p=getTarget();if(!eligible(p)){setTarget(null);p=null;}
        if(spirit()){boolean near=!w.getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(3),e->eligible(e)&&distanceToSqr(e)<=9).isEmpty();entityData.set(SOLID,near||attack!=0);}
        combat.tick(w);if(p==null&&attack==0){getNavigation().stop();if(spirit())setDeltaMovement(Vec3.ZERO);publish(0,0);return;}
        if(attack==0){face(p);double d=distanceTo(p);if(spirit()){getNavigation().stop();if(d>7||!hasLineOfSight(p))fly(w,p,.19);else setDeltaMovement(Vec3.ZERO);}else if(d>2.2)getNavigation().moveTo(p,1.1);else getNavigation().stop();
            if(delay>0){delay--;return;}if(!hasLineOfSight(p))return;
            if(spirit()&&d<=14||!spirit()&&d<=6){attack=spirit()?(d<3?2:getRandom().nextInt(3)==0?3:1):(d>3?2:getRandom().nextInt(4)==0?3:1);age=0;locked=p.getUUID();publish(attack,0);if(spirit())entityData.set(SOLID,true);playSound(spirit()?SoundEvents.AMETHYST_BLOCK_CHIME:SoundEvents.ZOMBIE_AMBIENT,.65F,.75F);}
            return;}
        LivingEntity v=w.getEntity(locked) instanceof LivingEntity e&&eligible(e)?e:null;if(v==null){finish();return;}face(v);publish(attack,++age);getNavigation().stop();
        if(spirit()){if(attack==2&&age>=8&&age<=18)fly(w,v,.42);else setDeltaMovement(Vec3.ZERO);if(age==18){if(attack==1)combat.shoot(v,false);else if(distanceToSqr(v)<=16&&hasLineOfSight(v)){if(combat.hit(v,attack==2?10:8,true)&&attack==3)combat.curse(v);}else if(attack==3)combat.shoot(v,true);}}
        else{if(attack==2&&age>=8&&age<=17)getNavigation().moveTo(v,1.6);if(attack==3&&age>=10&&age<=18&&distanceToSqr(v)<=36&&hasLineOfSight(v)){Vec3 d=position().subtract(v.position()).normalize().scale(.24);v.push(d.x,.06,d.z);v.hurtMarked=true;}if(age==20&&distanceToSqr(v)<=12.25&&hasLineOfSight(v)){float d=getMainHandItem().isEmpty()?12:16;combat.hit(v,d,false);swing(net.minecraft.world.InteractionHand.MAIN_HAND);}}
        if(age>=30)finish();
    }
    private void finish(){attack=0;age=0;locked=null;delay=30+getRandom().nextInt(25);publish(0,0);}
    @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);t.putBoolean("StudentInitialized",initialized);t.putBoolean("Female",female());if(site!=null)t.putUUID("AcademySite",site);if(owner!=null)t.putUUID("Summoner",owner);if(home!=null)t.putLong("StudentHome",home.asLong());t.putLong("SummonExpiry",expires);}
    @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);initialized=t.getBoolean("StudentInitialized");entityData.set(FEMALE,t.getBoolean("Female"));site=t.hasUUID("AcademySite")?t.getUUID("AcademySite"):null;owner=t.hasUUID("Summoner")?t.getUUID("Summoner"):null;home=t.contains("StudentHome")?BlockPos.of(t.getLong("StudentHome")):null;expires=t.getLong("SummonExpiry");if(owner!=null){xpReward=0;setDropChance(EquipmentSlot.MAINHAND,0);}setNoGravity(spirit());}
}
