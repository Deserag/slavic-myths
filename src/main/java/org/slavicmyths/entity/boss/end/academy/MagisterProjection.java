package org.slavicmyths.entity.boss.end.academy;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
/** Targetable temporary books and reflections. No drops, no forced chunk loads, no permanent summons. */
public final class MagisterProjection extends PathfinderMob {
    private UUID owner;private int slot,life=300;
    public MagisterProjection(EntityType<? extends MagisterProjection> type,Level w){super(type,w);setNoGravity(true);xpReward=0;}
    public boolean echo(){return getType()==MagisterContent.ECHO.get();}
    public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,40).add(Attributes.MOVEMENT_SPEED,.2).add(Attributes.ARMOR,0).add(Attributes.FOLLOW_RANGE,32).add(Attributes.KNOCKBACK_RESISTANCE,.8);}
    void bind(Magister b,int n){owner=b.getUUID();slot=n;getAttribute(Attributes.MAX_HEALTH).setBaseValue(echo()?80:40);setHealth(getMaxHealth());}
    @Override public boolean hurt(DamageSource s,float a){if(s.getEntity() instanceof Magister||s.getEntity() instanceof MagisterProjection)return false;return super.hurt(s,a);}
    @Override protected boolean shouldDespawnInPeaceful(){return false;}
    @Override public boolean causeFallDamage(float d,float m,DamageSource s){return false;}
    @Override public void aiStep(){
        super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive())return;
        if(--life<=0||owner==null||!(w.getEntity(owner) instanceof Magister b)||!b.isAlive()||b.getTarget()==null){discard();return;}
        if(!(b.getTarget() instanceof Player p)||!b.eligible(p)){discard();return;}
        double angle=slot*Math.PI*2/(echo()?3:6)+tickCount*.025;
        Vec3 center=(echo()?b.position():p.position().lerp(b.position(),.45)).add(0,echo()?.1:2.7,0),desired=center.add(Math.cos(angle)*(echo()?4.5:3.1),echo()?0:Math.sin(angle*2)*.7,Math.sin(angle)*(echo()?4.5:3.1));
        Vec3 step=desired.subtract(position()).scale(.12);if(step.length()>.24)step=step.normalize().scale(.24);
        if(w.hasChunkAt(BlockPos.containing(position().add(step)))&&w.noCollision(this,getBoundingBox().move(step)))setDeltaMovement(step);else setDeltaMovement(Vec3.ZERO);
        Vec3 d=p.position().subtract(position());setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));yBodyRot=getYRot();
        if(Math.floorMod(tickCount+slot*7,echo()?38:45)==0&&distanceToSqr(p)<30*30&&getSensing().hasLineOfSight(p)){
            Vec3 a=position().add(0,echo()?1.8:.4,0),z=p.position().add(0,p.getBbHeight()*.5,0);
            for(int i=0;i<18;i++){Vec3 v=a.lerp(z,i/18.0);w.sendParticles(ParticleTypes.WITCH,v.x,v.y,v.z,1,0,0,0,0);}
            if(p.hurt(damageSources().indirectMagic(this,b),echo()?10:8)&&echo())VoidBlight.infect(p);
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag t){super.addAdditionalSaveData(t);if(owner!=null)t.putUUID("Owner",owner);t.putInt("Slot",slot);t.putInt("Life",life);}
    @Override public void readAdditionalSaveData(CompoundTag t){super.readAdditionalSaveData(t);owner=t.hasUUID("Owner")?t.getUUID("Owner"):null;slot=t.getInt("Slot");life=Math.clamp(t.getInt("Life"),1,300);}
    static void summon(ServerLevel w,Magister b,boolean echo){
        var type=echo?MagisterContent.ECHO.get():MagisterContent.BOOK.get();
        int n=echo?3:6;
        for(var existing:w.getEntitiesOfClass(MagisterProjection.class,b.getBoundingBox().inflate(40),p->b.getUUID().equals(p.owner)&&p.echo()==echo))existing.discard();
        for(int i=0;i<n;i++){
            double a=i*Math.PI*2/n;Vec3 at=b.position().add(Math.cos(a)*(echo?4.5:3),echo?0:2.7,Math.sin(a)*(echo?4.5:3));
            if(!w.hasChunkAt(BlockPos.containing(at)))continue;var m=type.create(w);if(m==null)continue;m.moveTo(at.x,at.y,at.z,0,0);if(!w.noCollision(m,m.getBoundingBox()))continue;m.bind(b,i);w.addFreshEntity(m);
        }
    }
}
