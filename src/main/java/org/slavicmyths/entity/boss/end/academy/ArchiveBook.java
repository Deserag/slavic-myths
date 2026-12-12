package org.slavicmyths.entity.boss.end.academy;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class ArchiveBook extends PathfinderMob {
    public static final int TURRET=0,SWARM=1,SHELF=2,CAGE=3;
    private static final EntityDataAccessor<Integer> MODE=SynchedEntityData.defineId(ArchiveBook.class,EntityDataSerializers.INT);
    private UUID owner,target;private int slot,life=240,age;private Vec3 home;
    public ArchiveBook(EntityType<? extends ArchiveBook> t,Level w){super(t,w);setNoGravity(true);xpReward=0;}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,40).add(Attributes.MOVEMENT_SPEED,.2).add(Attributes.ARMOR,2).add(Attributes.FOLLOW_RANGE,64).add(Attributes.KNOCKBACK_RESISTANCE,.8);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(MODE,0);}
    public int mode(){return entityData.get(MODE);}
    void bind(Bookworm b,Player p,int mode,int i){owner=b.getUUID();target=p.getUUID();entityData.set(MODE,mode);slot=i;home=position();life=mode==TURRET?240:mode==CAGE?110:120;}
    @Override public boolean canBeAffected(MobEffectInstance e){return !e.is(org.slavicmyths.registry.ModEffects.VOID_BLIGHT)&&!e.is(org.slavicmyths.registry.ModEffects.MOROVA_PLAGUE)&&super.canBeAffected(e);}
    @Override public boolean hurt(DamageSource s,float a){return !(s.getEntity() instanceof Bookworm||s.getEntity() instanceof ArchiveBook)&&super.hurt(s,a);}
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource s){return false;}
    @Override public void aiStep(){
        super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive()||isNoAi())return;
        if(--life<=0||owner==null||!(w.getEntity(owner) instanceof Bookworm b)||!b.isAlive()||!b.active()){discard();return;}
        if(!(w.getEntity(target) instanceof Player p)||!b.eligible(p)){discard();return;}
        age++;Vec3 at=position(),to=BookwormCombat.center(p),desired=home==null?at:home;
        if(mode()==TURRET){desired=desired.add(0,Math.sin(age*.12+slot)*.3,0);if(age>18&&Math.floorMod(age+slot*7,32)==0&&BookwormCombat.visible(w,b,at,p))b.fireBook(at,p);}
        else if(mode()==CAGE){double a=slot*Math.PI/4+age*.065,r=Math.max(1.6,5-age*.035);desired=(home==null?at:home).add(Math.cos(a)*r,Math.sin(slot)*.4,Math.sin(a)*r);if(age%10==0&&to.distanceToSqr(at)<4&&BookwormCombat.visible(w,b,at,p)){p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,15,2));if(age%20==0)b.bookHit(p,9);}}
        else if(age>12+slot*5){
            Vec3 d=to.subtract(at);if(d.length()<1.25&&BookwormCombat.visible(w,b,at,p)){b.bookHit(p,mode()==SHELF?18:16);discard();return;}desired=to;
        }
        Vec3 d=desired.subtract(at);double speed=mode()==SWARM||mode()==SHELF?.58:.26;Vec3 step=d.length()>speed?d.normalize().scale(speed):d;
        if(w.hasChunkAt(BlockPos.containing(at.add(step)))&&w.noCollision(this,getBoundingBox().move(step)))setDeltaMovement(step);else{setDeltaMovement(Vec3.ZERO);if((mode()==SWARM||mode()==SHELF)&&age>45)discard();}
        Vec3 look=to.subtract(at);setYRot((float)Math.toDegrees(Math.atan2(-look.x,look.z)));yBodyRot=getYRot();
        if(age%8==0)w.sendParticles(ParticleTypes.WITCH,getX(),getY()+.25,getZ(),2,.15,.1,.15,0);
    }
    @Override public void die(DamageSource s){
        if(level() instanceof ServerLevel w&&owner!=null&&w.getEntity(owner) instanceof Bookworm b&&b.isAlive()&&b.phase()>=2){
            w.sendParticles(ParticleTypes.PORTAL,getX(),getY()+.3,getZ(),24,.7,.5,.7,.12);
            for(var p:w.players())if(b.eligible(p)&&distanceToSqr(p)<4&&BookwormCombat.visible(w,b,position(),p))b.bookHit(p,8);
        }super.die(s);
    }
    static boolean cageIntact(ServerLevel w,Bookworm b){return w.getEntitiesOfClass(ArchiveBook.class,b.getBoundingBox().inflate(100),x->b.getUUID().equals(x.owner)&&x.mode()==CAGE&&x.isAlive()).size()>=3;}
    static void summon(ServerLevel w,Bookworm b,Player p,int mode,int count){
        var old=w.getEntitiesOfClass(ArchiveBook.class,b.getBoundingBox().inflate(100),x->b.getUUID().equals(x.owner)&&x.isAlive());int available=Math.max(0,8-old.size());count=Math.min(count,available);
        Vec3 anchor=p.position().add(0,mode==CAGE?1.4:3,0);
        for(int i=0;i<count;i++){double a=i*Math.PI*2/count;Vec3 at=mode==SHELF?b.entry().add(b.normal().scale(1.4)).add(0,(i%3)*.65,0).add(Math.cos(a)*1.3,0,Math.sin(a)*1.3):anchor.add(Math.cos(a)*5,Math.sin(a*2)*.4,Math.sin(a)*5);
            if(!w.hasChunkAt(BlockPos.containing(at)))continue;var m=BookwormContent.BOOK.get().create(w);if(m==null)continue;m.moveTo(at.x,at.y,at.z,0,0);if(!w.noCollision(m,m.getBoundingBox()))continue;m.bind(b,p,mode,i);if(mode==CAGE)m.home=anchor;w.addFreshEntity(m);
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);if(owner!=null)t.putUUID("Owner",owner);if(target!=null)t.putUUID("Target",target);t.putInt("Mode",mode());t.putInt("Slot",slot);t.putInt("Life",life);t.putInt("Age",age);if(home!=null){t.putDouble("HomeX",home.x);t.putDouble("HomeY",home.y);t.putDouble("HomeZ",home.z);}}
    @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);owner=t.hasUUID("Owner")?t.getUUID("Owner"):null;target=t.hasUUID("Target")?t.getUUID("Target"):null;entityData.set(MODE,Math.clamp(t.getInt("Mode"),0,3));slot=t.getInt("Slot");life=Math.clamp(t.getInt("Life"),1,240);age=t.getInt("Age");home=t.contains("HomeX")?new Vec3(t.getDouble("HomeX"),t.getDouble("HomeY"),t.getDouble("HomeZ")):position();}
}
