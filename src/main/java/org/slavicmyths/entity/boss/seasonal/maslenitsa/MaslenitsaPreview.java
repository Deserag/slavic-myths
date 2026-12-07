package org.slavicmyths.entity.boss.seasonal.maslenitsa;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;

/** Operator-only visual fixture. No combat, rewards, natural spawn, or ritual yet. */
public final class MaslenitsaPreview extends Entity {
 private static final EntityDataAccessor<Integer> FORM=SynchedEntityData.defineId(MaslenitsaPreview.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> MOTION=SynchedEntityData.defineId(MaslenitsaPreview.class,EntityDataSerializers.INT);
 public MaslenitsaPreview(EntityType<?> type,Level level){super(type,level);setNoGravity(true);noPhysics=true;}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){b.define(FORM,1);b.define(MOTION,0);}
 public int form(){return entityData.get(FORM);}
 public int motion(){return entityData.get(MOTION);}
 public double animationTime(float partial){return (level().getGameTime()%96000L)+partial;}
 @Override protected void readAdditionalSaveData(CompoundTag n){entityData.set(FORM,n.contains("Form")?Math.clamp(n.getInt("Form"),1,3):1);entityData.set(MOTION,Math.clamp(n.getInt("Motion"),0,2));}
 @Override protected void addAdditionalSaveData(CompoundTag n){n.putInt("Form",form());n.putInt("Motion",motion());}
 @Override public void tick(){super.tick();setDeltaMovement(0,0,0);}
}
