package org.slavicmyths.entity.creatures.spirits;

import org.slavicmyths.entity.ai.AttackTimeline;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.syncher.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
public final class PoludnitsaEntity extends LandSpiritEntity {
    private static final EntityDataAccessor<Integer> FORM=SynchedEntityData.defineId(PoludnitsaEntity.class,EntityDataSerializers.INT);
    private int watch;private long nextSweep;private long nextNoticeSound;
    public enum Behavior { DISTANT_WATCH, APPROACH_THRESHOLD, TRANSFORM, CHASE, SWEEP, HEAT_PRESSURE, RECOVERY, CALM }
    private final PoludnitsaCombat combat=new PoludnitsaCombat(this);private Behavior behavior=Behavior.DISTANT_WATCH;
    public Behavior behavior(){return behavior;}
    void setBehavior(Behavior value){behavior=value;}
    public PoludnitsaEntity(EntityType<? extends PoludnitsaEntity> t,Level w){super(t,w);}
    @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder){super.defineSynchedData(builder);builder.define(FORM,0);}
    public int form(){return entityData.get(FORM);}
    void setForm(int value){entityData.set(FORM,value);}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,100).add(Attributes.MOVEMENT_SPEED,.28).add(Attributes.ATTACK_DAMAGE,7).add(Attributes.ARMOR,4).add(Attributes.FOLLOW_RANGE,32);}
    @Override protected boolean meleeReady(){return false;}
    @Override protected AttackTimeline attackTimeline(){return combat.timeline();}
    @Override protected EntityDimensions getDefaultDimensions(Pose pose){return EntityDimensions.scalable(.6F,1.92F+.035F*form());}
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> p){super.onSyncedDataUpdated(p);if(FORM.equals(p))refreshDimensions();}
    @Override public void provoke(Player p){if(morState()!=0)return;super.provoke(p);if(form()==0){entityData.set(FORM,1);windup=20;getNavigation().stop();voice("transform",.65F);}}
    @Override protected void abilityTick(){combat.tick();}
    @Override protected void think(){
        if(form()>0 && form()<20)return;
        if(getTarget()!=null){
            return;
        }
        Player p=nearby(20);if(p==null){watch=0;wander();return;}
        getLookControl().setLookAt(p,30,30);double d=distanceToSqr(p);
        if(d<144 && hasLineOfSight(p)){if(watch==0 && level().getGameTime()>nextNoticeSound){voice("notice",.3F);nextNoticeSound=level().getGameTime()+400;}getNavigation().stop();watch+=20;if(watch>=20)provoke(p);}
        else{watch=0;behavior=d<256?Behavior.APPROACH_THRESHOLD:Behavior.DISTANT_WATCH;if(d<256)getNavigation().moveTo(p,.35);else getNavigation().stop();}
    }
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("NoonForm",form());n.putLong("NextSweep",nextSweep);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);entityData.set(FORM,morState()!=0?Math.clamp(n.getInt("NoonForm"),0,20):n.getInt("NoonForm")>0?20:0);nextSweep=n.getLong("NextSweep");}
    @Override public int getAmbientSoundInterval(){return 600;}
    @Override public boolean doHurtTarget(net.minecraft.world.entity.Entity target){boolean hit=super.doHurtTarget(target);if(hit && !level().isClientSide)voice("attack",.4F);return hit;}
}
