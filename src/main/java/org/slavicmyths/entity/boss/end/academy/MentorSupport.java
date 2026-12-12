package org.slavicmyths.entity.boss.end.academy;
import java.util.UUID;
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

public final class MentorSupport extends PathfinderMob {
    private static final EntityDataAccessor<Integer> KIND=SynchedEntityData.defineId(MentorSupport.class,EntityDataSerializers.INT);
    private UUID owner,target;private int life=600,delay;
    public MentorSupport(EntityType<? extends MentorSupport> t,Level w){super(t,w);xpReward=0;}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,120).add(Attributes.MOVEMENT_SPEED,.28).add(Attributes.ATTACK_DAMAGE,15).add(Attributes.ARMOR,8).add(Attributes.FOLLOW_RANGE,32).add(Attributes.KNOCKBACK_RESISTANCE,.75);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(KIND,0);}
    public int kind(){return entityData.get(KIND);}
    public boolean root(){return getType()==MentorContent.ROOT.get();}
    public boolean core(){return getType()==MentorContent.CORE.get();}
    boolean student(){return !root()&&!core();}
    void bind(Mentor b,int k,Player p){owner=b.getUUID();target=p==null?null:p.getUUID();entityData.set(KIND,k);life=root()?60:core()?300:600;getAttribute(Attributes.MAX_HEALTH).setBaseValue(root()?35:core()?100:120);setHealth(getMaxHealth());setNoGravity(core());}
    @Override public boolean canBeAffected(MobEffectInstance e){return !e.is(org.slavicmyths.registry.ModEffects.VOID_BLIGHT)&&!e.is(org.slavicmyths.registry.ModEffects.MOROVA_PLAGUE)&&super.canBeAffected(e);}
    @Override public boolean hurt(DamageSource s,float damage){if(s.getEntity() instanceof Mentor||s.getEntity() instanceof MentorSupport)return false;return super.hurt(s,damage);}
    @Override public void die(DamageSource s){if(student()&&level() instanceof ServerLevel w&&owner!=null&&w.getEntity(owner) instanceof Mentor b&&b.isAlive())b.addCharge(5);super.die(s);}
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public void aiStep(){
        super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive())return;
        if(--life<=0||owner==null||!(w.getEntity(owner) instanceof Mentor b)||!b.isAlive()||!b.active()){discard();return;}
        if(root()){getNavigation().stop();setDeltaMovement(Vec3.ZERO);if(w.getEntity(target) instanceof Player p&&b.eligible(p)&&distanceToSqr(p)<9){p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,8,9,false,false));if(delay==0){delay=1;if(p.hurt(damageSources().indirectMagic(this,b),15))b.infect(p);}}return;}
        if(core()){getNavigation().stop();setDeltaMovement(Vec3.ZERO);if(tickCount%40==0){w.sendParticles(ParticleTypes.PORTAL,getX(),getY()+.6,getZ(),40,2,.5,2,.15);for(var p:w.players())if(b.eligible(p)&&distanceToSqr(p)<49&&getSensing().hasLineOfSight(p)&&p.hurt(damageSources().indirectMagic(this,b),6))b.infect(p);}return;}
        if(!(b.getTarget() instanceof Player p)||!b.eligible(p)){discard();return;}
        double d=distanceToSqr(p);getLookControl().setLookAt(p,30,30);if(d>(kind()==3?144:kind()==1?16:6))getNavigation().moveTo(p,1.15);else getNavigation().stop();
        if(--delay<=0&&d<(kind()==3?576:kind()==1?25:9)&&getSensing().hasLineOfSight(p)){
            delay=kind()==2?40:kind()==3?32:22;
            if(kind()==3){Vec3 a=position().add(0,1.5,0),z=p.position().add(0,1,0);for(int i=0;i<18;i++){Vec3 v=a.lerp(z,i/18D);w.sendParticles(ParticleTypes.WITCH,v.x,v.y,v.z,1,0,0,0,0);}}
            if(p.hurt(kind()==3?damageSources().indirectMagic(this,b):damageSources().mobAttack(this),kind()==2?22:kind()==1?16:kind()==3?12:14))b.infect(p);
        }
    }
    private static void spawn(ServerLevel w,Mentor b,EntityType<MentorSupport> type,Vec3 at,int k,Player p){if(!w.hasChunkAt(BlockPos.containing(at)))return;var m=type.create(w);if(m==null)return;m.moveTo(at.x,at.y,at.z,0,0);if(!w.noCollision(m,m.getBoundingBox()))return;m.bind(b,k,p);w.addFreshEntity(m);}
    private static void clear(ServerLevel w,Mentor b,EntityType<MentorSupport> type){for(var m:w.getEntitiesOfClass(MentorSupport.class,b.getBoundingBox().inflate(60),m->m.getType()==type&&b.getUUID().equals(m.owner)))m.discard();}
    static void students(ServerLevel w,Mentor b){clear(w,b,MentorContent.STUDENT.get());for(int i=0;i<4;i++){double a=i*Math.PI/2;spawn(w,b,MentorContent.STUDENT.get(),b.position().add(Math.cos(a)*4,0,Math.sin(a)*4),i,null);}}
    static void root(ServerLevel w,Mentor b,Player p){clear(w,b,MentorContent.ROOT.get());Vec3 to=b.position().subtract(p.position());Vec3 flat=new Vec3(to.x,0,to.z).normalize();if(flat.lengthSqr()<.01)flat=new Vec3(1,0,0);Vec3 at=p.position().add(flat.scale(1.05));if(w.hasChunkAt(BlockPos.containing(at))&&w.getBlockState(BlockPos.containing(at).below()).isFaceSturdy(w,BlockPos.containing(at).below(),net.minecraft.core.Direction.UP))spawn(w,b,MentorContent.ROOT.get(),at,0,p);}
    static void core(ServerLevel w,Mentor b){clear(w,b,MentorContent.CORE.get());spawn(w,b,MentorContent.CORE.get(),b.position().add(0,2,3),0,null);}
    @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);if(owner!=null)t.putUUID("Owner",owner);if(target!=null)t.putUUID("Target",target);t.putInt("Kind",kind());t.putInt("Life",life);}
    @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);owner=t.hasUUID("Owner")?t.getUUID("Owner"):null;target=t.hasUUID("Target")?t.getUUID("Target"):null;entityData.set(KIND,Math.clamp(t.getInt("Kind"),0,3));life=Math.clamp(t.getInt("Life"),1,600);}
}
