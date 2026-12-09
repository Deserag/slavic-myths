package org.slavicmyths.entity.creatures.end.dragon;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.neoforged.neoforge.entity.PartEntity;

/** Head, tail and wings share their parent's health; wings are not targetable on the wingless profile. */
public final class EndDragonPart extends PartEntity<EndFamilyDragon> {
    final int index;
    private EntityDimensions dimensions;
    EndDragonPart(EndFamilyDragon owner,int index){
        super(owner);this.index=index;updateSize();
    }
    void updateSize(){
        float s=getParent().profile().scale();
        dimensions=switch(index){
            case 0->{float factor=switch(getParent().profile()){case YOUNG->.79F;case JUVENILE->.72F;case ADULT->.66F;};yield EntityDimensions.scalable(1.05F*s*factor,.85F*s*factor);}
            case 1->EntityDimensions.scalable(.85F*s,.65F*s);
            case 2,3->EntityDimensions.scalable(.65F*s,.5F*s);
            default->EntityDimensions.scalable(1.4F*s,.65F*s);
        };
        refreshDimensions();
    }
    @Override public EntityDimensions getDimensions(Pose p){return dimensions==null?EntityDimensions.scalable(.5F,.5F):dimensions;}
    @Override public boolean isPickable(){return getParent().isAlive()&&(index<4||getParent().profile().winged());}
    @Override public boolean is(Entity other){return other==this||other==getParent();}
    @Override public boolean hurt(DamageSource source,float amount){return isPickable()&&getParent().hurt(source,amount);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){}
    @Override protected void readAdditionalSaveData(CompoundTag n){}
    @Override protected void addAdditionalSaveData(CompoundTag n){}
    @Override public boolean shouldBeSaved(){return false;}
}
