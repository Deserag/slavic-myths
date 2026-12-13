package org.slavicmyths.entity.boss.end.dragonmother;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Blocks;

/** Destructible temporary attack construct; never writes world blocks or saves permanent obstructions. */
public final class MotherBoneConstruct extends Entity{
    public static final int SPIKE=0,HANDS=1,CAGE=2;
    private static final EntityDataAccessor<Integer> KIND=SynchedEntityData.defineId(MotherBoneConstruct.class,EntityDataSerializers.INT),
        AGE=SynchedEntityData.defineId(MotherBoneConstruct.class,EntityDataSerializers.INT),LIFE=SynchedEntityData.defineId(MotherBoneConstruct.class,EntityDataSerializers.INT);
    private UUID owner;
    private float hp;
    public MotherBoneConstruct(EntityType<? extends MotherBoneConstruct> t,Level w){super(t,w);noPhysics=true;setNoGravity(true);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){b.define(KIND,0);b.define(AGE,0);b.define(LIFE,45);}
    public int kind(){return entityData.get(KIND);}public int age(){return entityData.get(AGE);}public int life(){return entityData.get(LIFE);}
    @Override public EntityDimensions getDimensions(Pose pose){return switch(kind()){case HANDS->EntityDimensions.scalable(3.2F,3);case CAGE->EntityDimensions.scalable(4.5F,3.8F);default->EntityDimensions.scalable(1.4F,3.2F);};}
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(key==KIND)refreshDimensions();}
    @Override public boolean isPickable(){return isAlive()&&kind()!=SPIKE;}
    @Override public boolean hurt(DamageSource source,float amount){
        if(!(level() instanceof ServerLevel w)||!(source.getEntity() instanceof Player p)||p.isSpectator()||!isPickable()||amount<=0||!Float.isFinite(amount))return false;
        hp-=amount;if(hp<=0){if(w.getEntity(owner) instanceof MotherDragon mother)mother.boneBroken(w,getUUID());
            w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.BONE_BLOCK.defaultBlockState()),getX(),getY()+1,getZ(),40,.8,.8,.8,.05);discard();}return true;
    }
    public static MotherBoneConstruct spawn(MotherDragon mother,ServerLevel w,Vec3 at,int kind,int life){
        if(!w.hasChunkAt(BlockPos.containing(at)))return null;
        var entity=MotherDragonContent.BONE.get().create(w);if(entity==null)return null;
        entity.owner=mother.getUUID();entity.entityData.set(KIND,kind);entity.entityData.set(LIFE,life);
        entity.hp=kind==SPIKE?1:18+mother.phase()*8;entity.setPos(at);entity.refreshDimensions();
        if(w.addFreshEntity(entity))return entity;entity.discard();return null;
    }
    @Override public void tick(){
        super.tick();if(!(level() instanceof ServerLevel w))return;
        if(owner==null||!(w.getEntity(owner) instanceof MotherDragon mother)||!mother.fighting()||age()>=life()){discard();return;}
        entityData.set(AGE,age()+1);
    }
    @Override public boolean shouldBeSaved(){return org.slavicmyths.worldgen.GalleryExhibits.contains(this)&&super.shouldBeSaved();}
    @Override protected void readAdditionalSaveData(CompoundTag n){if(!org.slavicmyths.worldgen.GalleryExhibits.contains(this))discard();}
    @Override protected void addAdditionalSaveData(CompoundTag n){}
}
