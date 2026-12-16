package org.slavicmyths.entity.boss.end.academy;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.registry.ModSounds;
public final class DreamMirror extends PathfinderMob {
    private static final EntityDataAccessor<Integer> MODE=SynchedEntityData.defineId(DreamMirror.class,EntityDataSerializers.INT),FLASH=SynchedEntityData.defineId(DreamMirror.class,EntityDataSerializers.INT);
    private UUID owner,target;private int slot,life=240;private Vec3 shot,velocity;private int shotLife;
    public DreamMirror(EntityType<? extends DreamMirror> t,Level w){super(t,w);setNoGravity(true);xpReward=0;}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,60).add(Attributes.MOVEMENT_SPEED,.1).add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.FOLLOW_RANGE,48);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(MODE,0);b.define(FLASH,0);}
    public int mode(){return entityData.get(MODE);}public int flash(){return entityData.get(FLASH);}
    boolean ownedBy(DreamEater b){return b.getUUID().equals(owner);}
    void bind(DreamEater b,Player p,int n,int mode){owner=b.getUUID();target=p.getUUID();slot=n;entityData.set(MODE,mode);}
    @Override public boolean hurt(DamageSource s,float a){if(s.getEntity() instanceof DreamEater||s.getEntity() instanceof DreamMirror)return false;return super.hurt(s,a);}
    @Override protected boolean shouldDespawnInPeaceful(){return !org.slavicmyths.content.weapons.academy.AcademyRewardSummons.owned(this)&&super.shouldDespawnInPeaceful();}
    @Override public boolean causeFallDamage(float d,float m,DamageSource s){return false;}
    @Override public void aiStep(){super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive()||org.slavicmyths.content.weapons.academy.AcademyRewardSummons.owned(this))return;setNoGravity(true);setDeltaMovement(Vec3.ZERO);
        if(--life<=0||owner==null||!(w.getEntity(owner) instanceof DreamEater b)||!b.isAlive()||!b.active()||!(w.getEntity(target) instanceof Player p)||!b.eligible(p)){discard();return;}
        Vec3 a=position().add(0,.95,0),z=DreamEaterCombat.center(p),d=z.subtract(a);if(mode()==2&&d.length()>3){Vec3 step=d.normalize().scale(.12),next=position().add(step);if(b.inArena(next)&&w.hasChunkAt(BlockPos.containing(next))&&w.noCollision(this,getBoundingBox().move(step)))setDeltaMovement(step);}setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));yBodyRot=getYRot();
        if(flash()>0)entityData.set(FLASH,flash()-1);
        int cycle=Math.floorMod(tickCount+slot*11,mode()==0?60:46);
        if(cycle>=18&&cycle<30&&cycle%3==0){entityData.set(FLASH,8);DreamEaterCombat.line(w,a,a.add(d.normalize().scale(Math.min(3,d.length()))),false);}
        if(cycle==30&&d.length()<36&&DreamEaterCombat.visible(w,this,a,z)){playSound(ModSounds.DREAM_MIRROR.get(),.65F,1.1F);if(mode()==0){DreamEaterCombat.line(w,a,z,false);DreamEaterCombat.hit(b,p,16,true);}else if(shot==null){shot=a;velocity=d.normalize().scale(mode()==2?.52:.85);shotLife=70;}}
        if(shot!=null){Vec3 end=shot.add(velocity);if(--shotLife<=0||!w.hasChunkAt(BlockPos.containing(end))){shot=null;return;}Vec3 stop=w.clip(new ClipContext(shot,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this)).getLocation();Player victim=null;double best=shot.distanceToSqr(stop);
            for(var q:w.players())if(b.eligible(q)){var x=q.getBoundingBox().inflate(.25).clip(shot,stop);if(x.isPresent()&&shot.distanceToSqr(x.get())<=best){best=shot.distanceToSqr(x.get());victim=q;}}
            DreamEaterCombat.line(w,shot,stop,mode()==2);if(victim!=null){if(DreamEaterCombat.hit(b,victim,mode()==2?14:12,true)&&mode()==2)Drowsiness.accumulate(victim);shot=null;}else if(stop.distanceToSqr(end)>.001)shot=null;else shot=end;
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);if(owner!=null)t.putUUID("Owner",owner);if(target!=null)t.putUUID("Target",target);t.putInt("Slot",slot);t.putInt("Mode",mode());t.putInt("Life",life);}
    @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);owner=t.hasUUID("Owner")?t.getUUID("Owner"):null;target=t.hasUUID("Target")?t.getUUID("Target"):null;slot=t.getInt("Slot");entityData.set(MODE,Math.clamp(t.getInt("Mode"),0,2));life=Math.clamp(t.getInt("Life"),1,240);}
    static void summon(ServerLevel w,DreamEater b,Player p,int mode,int n){
        for(var old:w.getEntitiesOfClass(DreamMirror.class,b.getBoundingBox().inflate(64),m->m.ownedBy(b)))old.discard();
        for(int i=0;i<n;i++){for(int k=0;k<8;k++){double a=i*2*Math.PI/n+k*.42;Vec3 at=p.position().add(Math.cos(a)*6,2.4+(i%2)*1.5,Math.sin(a)*6);if(!b.inArena(at)||!w.hasChunkAt(BlockPos.containing(at)))continue;var m=DreamEaterContent.MIRROR.get().create(w);if(m==null)break;m.moveTo(at.x,at.y,at.z,0,0);if(!w.noCollision(m,m.getBoundingBox()))continue;m.bind(b,p,i,mode);if(w.addFreshEntity(m))break;}}
    }
}
