package org.slavicmyths.entity.boss.end.chernorizets;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Short-lived owned spirit; no vanilla drops, independent target acquisition. */
public final class RitualSpirit extends Monster {
    private static final EntityDataAccessor<Boolean> MIRROR=SynchedEntityData.defineId(RitualSpirit.class,EntityDataSerializers.BOOLEAN);
    private UUID owner;private int life=220,attack;
    public RitualSpirit(EntityType<? extends RitualSpirit> t,Level w){super(t,w);setNoGravity(true);xpReward=0;}
    public static AttributeSupplier.Builder attributes(){return createMonsterAttributes().add(Attributes.MAX_HEALTH,28).add(Attributes.ATTACK_DAMAGE,6).add(Attributes.MOVEMENT_SPEED,.25).add(Attributes.FOLLOW_RANGE,32);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(MIRROR,false);}
    public boolean mirror(){return entityData.get(MIRROR);}
    public void bind(Chernorizets boss,boolean mirror){owner=boss.getUUID();entityData.set(MIRROR,mirror);}
    public boolean ownedBy(Chernorizets boss){return boss.getUUID().equals(owner);}
    @Override public boolean shouldBeSaved(){return org.slavicmyths.worldgen.GalleryExhibits.contains(this)&&super.shouldBeSaved();}
    @Override public void aiStep(){super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive())return;
        if(--life<=0||owner==null||!(w.getEntity(owner) instanceof Chernorizets boss)||!boss.fighting()){discard();return;}
        var p=boss.targetPlayer(w);if(p==null){setDeltaMovement(Vec3.ZERO);return;}
        var d=p.position().add(0,.8,0).subtract(position());
        double desired=mirror()?5:1.6;var step=d.normalize().scale(Math.clamp((d.length()-desired)*.20,-.16,.27));
        setDeltaMovement(w.noCollision(this,getBoundingBox().move(step))?step:Vec3.ZERO);
        if(d.lengthSqr()>0.01){setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));yBodyRot=yHeadRot=getYRot();}
        if(attack>0)attack--;
        if(d.lengthSqr()<(mirror()?64:5)&&attack==0&&hasLineOfSight(p)){
            if(mirror())boss.beam(w,getEyePosition(),p.getEyePosition());boss.spiritHit(p,mirror());attack=mirror()?60:35;}
    }
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);life=0;}
    @Override protected void dropAllDeathLoot(ServerLevel w,net.minecraft.world.damagesource.DamageSource s){}
}
