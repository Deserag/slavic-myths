package org.slavicmyths.entity.boss.end.chernorizets;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Stationary, separately targetable member of a single encounter. The owner persists suppression. */
public final class RitualIdol extends Entity {
    public static final int SLEEP=0,READY=1,WARN=2,STRIKE=3,CHANNEL=4,EXHAUSTED=5;
    private static final EntityDataAccessor<Integer> SLOT=SynchedEntityData.defineId(RitualIdol.class,EntityDataSerializers.INT),
        STATE=SynchedEntityData.defineId(RitualIdol.class,EntityDataSerializers.INT),AGE=SynchedEntityData.defineId(RitualIdol.class,EntityDataSerializers.INT);
    private UUID owner;
    private Vec3 aim=Vec3.ZERO;
    private float hp=60;
    private int cooldown=30;
    public RitualIdol(EntityType<? extends RitualIdol> t,Level w){super(t,w);noPhysics=true;setNoGravity(true);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){b.define(SLOT,0);b.define(STATE,SLEEP);b.define(AGE,0);}
    public int slot(){return entityData.get(SLOT);}public int state(){return entityData.get(STATE);}public int age(){return entityData.get(AGE);}
    private void state(int state){if(state()!=state){entityData.set(STATE,state);entityData.set(AGE,0);}}
    public void bind(Chernorizets boss,int slot){owner=boss.getUUID();entityData.set(SLOT,slot);cooldown=30+slot*8;}
    public boolean ownedBy(Chernorizets boss){return owner!=null&&owner.equals(boss.getUUID());}
    @Override public boolean isPickable(){return isAlive()&&state()!=EXHAUSTED&&state()!=SLEEP;}
    @Override public boolean hurt(DamageSource s,float amount){
        if(!(level() instanceof ServerLevel w)||!(s.getEntity() instanceof ServerPlayer p)||p.isSpectator()||!isPickable()||!Float.isFinite(amount)||amount<=0)return false;
        if(!(w.getEntity(owner) instanceof Chernorizets boss)||!boss.canBeHitBy(p))return false;
        hp-=amount;if(hp<=0){boss.suppress(slot(),160);state(EXHAUSTED);hp=60;return true;}return true;
    }
    public boolean request(Chernorizets boss,ServerPlayer target,boolean forced){
        if(state()!=READY||!boss.canIdolAttack(slot())||(cooldown>(forced?25:0)))return false;
        aim=target.position().add(target.getDeltaMovement().scale(3));state(WARN);return true;
    }
    @Override public void tick(){
        super.tick();if(!(level() instanceof ServerLevel w))return;
        if(owner==null||!(w.getEntity(owner) instanceof Chernorizets boss)||!boss.isAlive()){discard();return;}
        entityData.set(AGE,age()+1);if(cooldown>0)cooldown--;
        if(boss.suppressed(slot())){state(EXHAUSTED);return;}
        if(!boss.fighting()||slot()>=ChernorizetsRules.awakened(boss.phase())){state(SLEEP);return;}
        if(boss.skill().channel()){state(CHANNEL);if(age()%5==0)boss.beam(w,position().add(0,2.7,0),boss.position().add(0,2,0));return;}
        if(state()==WARN){if(age()%5==0)boss.ring(w,aim,2.8);if(age()>=26){boss.idolStrike(w,this,aim);state(STRIKE);}return;}
        if(state()==STRIKE&&age()<12)return;
        state(READY);var p=boss.targetPlayer(w);if(p!=null)request(boss,p,false);
        
    }
    @Override public boolean shouldBeSaved(){return org.slavicmyths.worldgen.GalleryExhibits.contains(this)&&super.shouldBeSaved();}
    @Override protected void readAdditionalSaveData(CompoundTag n){if(!org.slavicmyths.worldgen.GalleryExhibits.contains(this))discard();}
    @Override protected void addAdditionalSaveData(CompoundTag n){}
    void afterStrike(){cooldown=110+slot()*7;}
}
