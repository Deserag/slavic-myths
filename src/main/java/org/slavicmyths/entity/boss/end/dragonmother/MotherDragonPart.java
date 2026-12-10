package org.slavicmyths.entity.boss.end.dragonmother;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.neoforged.neoforge.entity.PartEntity;

/** The visible head, neck, two tails and six wings share the parent's one health pool. */
public final class MotherDragonPart extends PartEntity<MotherDragon>{
    final int index;
    MotherDragonPart(MotherDragon owner,int index){super(owner);this.index=index;refreshDimensions();}
    @Override public EntityDimensions getDimensions(Pose p){return switch(index){
        case 0->EntityDimensions.scalable(2.4F,1.9F);
        case 1->EntityDimensions.scalable(2.6F,3F);
        case 2,4->EntityDimensions.scalable(2.4F,2F);
        case 3,5->EntityDimensions.scalable(1.7F,1.5F);
        default->EntityDimensions.scalable(4.5F,2F);
    };}
    @Override public boolean isPickable(){return getParent().dragon()&&getParent().isAlive()&&!getParent().passed();}
    @Override public boolean is(Entity other){return other==this||other==getParent();}
    @Override public boolean hurt(DamageSource source,float amount){return isPickable()&&getParent().hurtPart(index,source,amount);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){}
    @Override protected void readAdditionalSaveData(CompoundTag n){}
    @Override protected void addAdditionalSaveData(CompoundTag n){}
    @Override public boolean shouldBeSaved(){return false;}
}
