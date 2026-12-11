package org.slavicmyths.entity.creatures.water;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.slavicmyths.water.RusalkaActions;

/** Separate permanently hostile water spirit. Morph is persisted and synchronized; vanilla SCALE
 * keeps physical size, eye height, reach and rendering in agreement. */
public final class MorRusalkaEntity extends RusalkaEntity {
    private static final EntityDataAccessor<Integer> MORPH=SynchedEntityData.defineId(MorRusalkaEntity.class,EntityDataSerializers.INT);
    public enum Morph {
        GUARD(1.85F,60,5,7), SINGER(2.35F,90,7,9), ELDER(3F,140,10,12);
        public final float height;public final double hp,armor,damage;
        Morph(float height,double hp,double armor,double damage){this.height=height;this.hp=hp;this.armor=armor;this.damage=damage;}
        public double scale(){return height/1.85D;}
        public static Morph of(int n){return values()[Math.clamp(n,0,values().length-1)];}
    }
    public MorRusalkaEntity(EntityType<? extends MorRusalkaEntity> type,Level world){super(type,world);xpReward=10;}
    public static AttributeSupplier.Builder morAttributes(){return RusalkaEntity.attributes().add(Attributes.MAX_HEALTH,60)
        .add(Attributes.ARMOR,5).add(Attributes.ATTACK_DAMAGE,7).add(Attributes.FOLLOW_RANGE,32).add(Attributes.SCALE,1);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){super.defineSynchedData(builder);builder.define(MORPH,0);}
    public Morph morph(){return Morph.of(entityData.get(MORPH));}
    public void setMorph(Morph morph,boolean heal){
        if(level().isClientSide)return;
        float oldHealth=getHealth();
        entityData.set(MORPH,morph.ordinal());
        getAttribute(Attributes.SCALE).setBaseValue(morph.scale());
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(morph.hp);
        getAttribute(Attributes.ARMOR).setBaseValue(morph.armor);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(morph.damage);
        refreshDimensions();setHealth(heal?getMaxHealth():Math.min(oldHealth,getMaxHealth()));
    }
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor world,DifficultyInstance difficulty,MobSpawnType reason,SpawnGroupData data){
        SpawnGroupData result=super.finalizeSpawn(world,difficulty,reason,data);
        setMorph(Morph.of(getRandom().nextInt(3)),true);
        return result;
    }
    @Override public void addAdditionalSaveData(CompoundTag tag){super.addAdditionalSaveData(tag);tag.putInt("MorMorph",morph().ordinal());}
    @Override public void readAdditionalSaveData(CompoundTag tag){super.readAdditionalSaveData(tag);setMorph(Morph.of(tag.getInt("MorMorph")),false);}
    @Override protected int decreaseAirSupply(int air){return getMaxAirSupply();}
    @Override public boolean singing(){return false;}
    @Override public boolean preview(Player player,boolean enabled){return false;}
    @Override protected SoundEvent sound(String kind){
        return BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","rusalka_"+kind));
    }
    @Override public float getVoicePitch(){return morph()==Morph.ELDER?.72F:morph()==Morph.SINGER?.86F:1F;}
    @Override protected void think(){
        if(home==null)home=blockPosition();
        if(getTarget() instanceof Player p&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()){
            angryUntil=level().getGameTime()+600;state(3);return;
        }
        Player p=nearby(24);
        if(p!=null&&hasLineOfSight(p)){provoke(p);return;}
        state(0);wander();
    }
    @Override protected boolean attackable(LivingEntity target,double range){return super.attackable(target,range*Math.sqrt(morph().scale()));}
    @Override public void travel(Vec3 input){
        // Native dive animation/movement remains authoritative while winding up or striking.
        if(isEffectiveAi()&&isInWater()&&getTarget()!=null&&hasLineOfSight(getTarget())
            &&(visualAction()==RusalkaActions.IDLE||visualAction()==RusalkaActions.OBSERVE)){
            Vec3 delta=getTarget().position().add(0,getTarget().getBbHeight()*.4,0).subtract(position().add(0,getBbHeight()*.4,0));
            if(delta.lengthSqr()>4)setDeltaMovement(getDeltaMovement().add(delta.normalize().scale(.045)));
        }
        super.travel(input);
    }
    @Override public boolean doHurtTarget(Entity target){
        boolean hit=super.doHurtTarget(target);
        if(hit&&target instanceof LivingEntity living){
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,60+20*morph().ordinal(),0),this);
            if(morph()!=Morph.GUARD)living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,0),this);
        }
        return hit;
    }
    @Override public void aiStep(){
        super.aiStep();
        if(isAlive()&&tickCount%12==0&&level() instanceof ServerLevel server)
            server.sendParticles(new DustParticleOptions(new Vector3f(.7F,.08F,.13F),.65F),getX(),getY()+getBbHeight()*.5,getZ(),2,.3,.3,.3,.01);
    }
}
