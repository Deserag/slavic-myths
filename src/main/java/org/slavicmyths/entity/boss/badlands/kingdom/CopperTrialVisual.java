package org.slavicmyths.entity.boss.badlands.kingdom;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.registry.ModEntities;

/** Bounded, non-damaging mesh proxy. Combat stays in CopperMistress, never in the render entity. */
public final class CopperTrialVisual extends Entity {
    private static final EntityDataAccessor<Integer> KIND=SynchedEntityData.defineId(CopperTrialVisual.class,EntityDataSerializers.INT),
        AGE=SynchedEntityData.defineId(CopperTrialVisual.class,EntityDataSerializers.INT),
        DELAY=SynchedEntityData.defineId(CopperTrialVisual.class,EntityDataSerializers.INT),
        MATERIAL=SynchedEntityData.defineId(CopperTrialVisual.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> HEIGHT=SynchedEntityData.defineId(CopperTrialVisual.class,EntityDataSerializers.FLOAT);
    private UUID owner;
    public CopperTrialVisual(EntityType<? extends CopperTrialVisual> type,Level w){super(type,w);noPhysics=true;setNoGravity(true);noCulling=true;}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        b.define(KIND,0);b.define(AGE,0);b.define(DELAY,20);b.define(MATERIAL,0);b.define(HEIGHT,0F);
    }
    public int kind(){return entityData.get(KIND);}public int age(){return entityData.get(AGE);}
    public int delay(){return entityData.get(DELAY);}public int material(){return entityData.get(MATERIAL);}
    public float height(){return entityData.get(HEIGHT);}
    public static UUID spawn(CopperMistress boss,Vec3 p,int kind,int delay,float height,int material){
        if(!(boss.level() instanceof ServerLevel w))return null;
        CopperTrialVisual visual=ModEntities.COPPER_TRIAL_VISUAL.get().create(w);if(visual==null)return null;
        visual.owner=boss.getUUID();visual.entityData.set(KIND,kind);visual.entityData.set(DELAY,delay);
        visual.entityData.set(MATERIAL,material);visual.entityData.set(HEIGHT,height);visual.setPos(p);
        return w.addFreshEntity(visual)?visual.getUUID():null;
    }
    @Override public void tick(){
        super.tick();if(!(level() instanceof ServerLevel w))return;
        if(owner==null||!(w.getEntity(owner) instanceof CopperMistress b)||!b.fighting()||age()>delay()+(kind()==0?14:kind()==1?4:2)){discard();return;}
        entityData.set(AGE,age()+1);
    }
    @Override public boolean shouldBeSaved(){return false;}
    @Override protected void readAdditionalSaveData(CompoundTag n){discard();}
    @Override protected void addAdditionalSaveData(CompoundTag n){}
}
