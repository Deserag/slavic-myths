package org.slavicmyths.entity.boss.end.sirin;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.entity.creatures.end.sirin.*;

public final class Sirin extends PathfinderMob {
    public static final float HP=2800F;
    private static final EntityDataAccessor<Integer> PHASE=SynchedEntityData.defineId(Sirin.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SKILL=SynchedEntityData.defineId(Sirin.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AGE=SynchedEntityData.defineId(Sirin.class,EntityDataSerializers.INT);
    private final CreatureBossBar bar=new CreatureBossBar(this,getDisplayName(),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
    private final SirinCombat combat=new SirinCombat(this);
    private BlockPos arena;
    private boolean bound;
    private int rest=30;
    private UUID provoker;
    public Sirin(EntityType<? extends Sirin> type,Level w){super(type,w);setPersistenceRequired();setNoGravity(true);setHealth(getMaxHealth());xpReward=0;}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,HP).add(Attributes.FLYING_SPEED,.36).add(Attributes.MOVEMENT_SPEED,.30)
        .add(Attributes.ATTACK_DAMAGE,18).add(Attributes.FOLLOW_RANGE,64).add(Attributes.ARMOR,8).add(Attributes.ARMOR_TOUGHNESS,4).add(Attributes.KNOCKBACK_RESISTANCE,.95);}
    @Override public float getMaxHealth(){var a=getAttribute(Attributes.MAX_HEALTH);return a==null?HP:(float)CreatureHealthBalance.uncappedMaximum(a);}
    @Override public double getAttributeValue(net.minecraft.core.Holder<Attribute> a){return a.equals(Attributes.MAX_HEALTH)&&getAttribute(a)!=null?CreatureHealthBalance.uncappedMaximum(getAttribute(a)):super.getAttributeValue(a);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(PHASE,1);b.define(SKILL,0);b.define(AGE,0);}
    public int phase(){return entityData.get(PHASE);}
    public SirinSkill skill(){return SirinSkill.byId(entityData.get(SKILL));}
    public int skillTick(){return entityData.get(AGE);}
    void publish(SirinSkill skill,int age){entityData.set(SKILL,skill.ordinal());entityData.set(AGE,age);}
    public BlockPos arena(){return arena==null?blockPosition():arena;}
    public void bind(BlockPos floor){arena=floor.immutable();bound=true;equip();}
    public boolean eligible(Player p){if(p==null||!p.isAlive()||p.isCreative()||p.isSpectator()||p.level()!=level())return false;
        Vec3 d=p.position().subtract(Vec3.atBottomCenterOf(arena()));return d.horizontalDistanceSqr()<=29*29&&d.y>=-2&&d.y<=27;}
    private void equip(){setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(phase()==1?SirinGuardContent.TRIDENT.get():SirinGuardContent.SPEAR.get()));
        setItemSlot(EquipmentSlot.OFFHAND,phase()==1?ItemStack.EMPTY:new ItemStack(SirinGuardContent.SPEAR.get()));for(var slot:EquipmentSlot.values())setDropChance(slot,0);}
    @Override public boolean isAlliedTo(Entity e){return e instanceof Sirin||e instanceof SirinGuard||super.isAlliedTo(e);}
    @Override public boolean hurt(DamageSource s,float amount){
        if(s.getEntity() instanceof Sirin||s.getEntity() instanceof SirinGuard)return false;
        if(level().getDifficulty()==Difficulty.PEACEFUL&&s.getEntity() instanceof Player)return false;
        if(bound&&s.getEntity() instanceof Player p&&!p.isCreative()&&!eligible(p))return false;
        boolean hit=super.hurt(s,amount);if(hit&&s.getEntity() instanceof Player p&&eligible(p))provoker=p.getUUID();return hit;
    }
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean removeWhenFarAway(double d){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource s){return false;}
    @Override protected SoundEvent getAmbientSound(){return SirinContent.sound(SirinContent.Cue.AMBIENT);}
    @Override protected SoundEvent getHurtSound(DamageSource s){return SirinContent.sound(SirinContent.Cue.HURT);}
    @Override protected SoundEvent getDeathSound(){return SirinContent.sound(SirinContent.Cue.DEATH);}
    @Override public int getAmbientSoundInterval(){return 260;}
    private void refreshBar(){bar.setName(getDisplayName().copy().append(" • ").append(Component.translatableWithFallback("entity.slavicmyths.sirin.phase."+phase(),"Phase "+phase())));
        bar.setProgress(Mth.clamp(getHealth()/getMaxHealth(),0,1));bar.setVisible(isAlive());}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);refreshBar();bar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override public void aiStep(){
        super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive()||isNoAi())return;
        if(arena==null){arena=blockPosition().below();equip();}
        setNoGravity(true);getNavigation().stop();
        int next=SirinSkill.phase(getHealth(),getMaxHealth());
        if(next!=phase()){entityData.set(PHASE,next);combat.cancel();equip();rest=34;playSound(SirinContent.sound(SirinContent.Cue.PHASE),1.6F,next==3?.88F:1F);}
        Player target=null;double best=Double.MAX_VALUE;
        if(w.getDifficulty()!=Difficulty.PEACEFUL)for(var p:w.players())if(eligible(p)&&distanceToSqr(p)<best){best=distanceToSqr(p);target=p;}
        setTarget(target);refreshBar();
        Vec3 home=Vec3.atBottomCenterOf(arena());Vec3 goal=home.add(0,2.5,0);
        if(target==null){combat.cancel();rest=30;steer(w,goal,.22);return;}
        Vec3 delta=target.position().subtract(position());Vec3 horizontal=new Vec3(delta.x,0,delta.z);double d=horizontal.length();
        if(d>.1){float yaw=Mth.approachDegrees(yBodyRot,(float)Math.toDegrees(Math.atan2(-delta.x,delta.z)),9F);setYRot(yaw);yBodyRot=yaw;yHeadRot=yaw;}
        if(rest>0)rest--;else combat.tick(w,target);
        // Brief low passes keep melee viable; never touches the floor.
        boolean low=rest>0||combat.recovery()||combat.closeRange();
        double h=low?home.y+.65:Math.clamp(target.getY()+3,home.y+2,home.y+13);
        double distance=low?3.5:8+phase()*1.5;
        Vec3 dir=d<.1?Vec3.ZERO:horizontal.normalize();
        Vec3 side=new Vec3(-dir.z,0,dir.x).scale(low?.10:.20);
        Vec3 motion=dir.scale(Math.clamp((d-distance)*.08,-.24,.42)).add(side);
        if(combat.diving())motion=dir.scale(.75);
        if(combat.casting()&&!combat.diving())motion=motion.scale(.32);
        goal=position().add(motion.scale(8));goal=new Vec3(goal.x,h,goal.z);
        if(goal.subtract(home).horizontalDistanceSqr()>23*23)goal=home.add(0,h-home.y,0);
        steer(w,goal,combat.diving()?.65:phase()==3?.40:.32);
        if(position().subtract(home).horizontalDistanceSqr()>27*27||getY()<home.y-.1||getY()>home.y+19){
            Vec3 safe=home.add(0,2.5,0);if(w.hasChunkAt(BlockPos.containing(safe))&&w.noCollision(this,getBoundingBox().move(safe.subtract(position())))){teleportTo(safe.x,safe.y,safe.z);setDeltaMovement(Vec3.ZERO);}
        }
    }
    private void steer(ServerLevel w,Vec3 goal,double speed){
        Vec3 d=goal.subtract(position());Vec3 step=d.lengthSqr()<.01?Vec3.ZERO:d.normalize().scale(Math.min(speed,d.length()));
        Vec3 next=getDeltaMovement().scale(.45).add(step.scale(.55));
        var b=getBoundingBox().move(next);boolean loaded=true;
        for(int x=Mth.floor(b.minX)>>4;x<=Mth.floor(b.maxX)>>4;x++)for(int z=Mth.floor(b.minZ)>>4;z<=Mth.floor(b.maxZ)>>4;z++)if(!w.hasChunkAt(new BlockPos(x<<4,Mth.floor(b.minY),z<<4)))loaded=false;
        if(!loaded||!w.noCollision(this,b))next=Vec3.ZERO;
        setDeltaMovement(next);
    }
    @Override public void die(DamageSource s){combat.cancel();bar.setVisible(false);bar.removeAllPlayers();super.die(s);}
    @Override protected void tickDeath(){++deathTime;if(deathTime==65&&!level().isClientSide){level().broadcastEntityEvent(this,(byte)60);remove(RemovalReason.KILLED);}}
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);CreatureHealthBalance.mark(n);if(arena!=null)n.putLong("Arena",arena.asLong());n.putBoolean("Bound",bound);if(provoker!=null)n.putUUID("Provoker",provoker);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);arena=n.contains("Arena")?BlockPos.of(n.getLong("Arena")):null;bound=n.getBoolean("Bound");provoker=n.hasUUID("Provoker")?n.getUUID("Provoker"):null;
        entityData.set(PHASE,SirinSkill.phase(getHealth(),getMaxHealth()));setNoGravity(true);equip();rest=30;}
}
