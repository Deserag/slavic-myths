package org.slavicmyths.entity.boss.end.koschei;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.*;
import net.minecraft.core.particles.ParticleTypes;

/** Encounter-owned skeletal servant, no independent drops/XP. */
public final class KoscheiMinion extends Monster {
    private static final EntityDataAccessor<Integer> KIND=SynchedEntityData.defineId(KoscheiMinion.class,EntityDataSerializers.INT);
    private UUID owner;
    private int missing,shotCd,life;
    public KoscheiMinion(EntityType<? extends KoscheiMinion> type,Level w){super(type,w);xpReward=0;}
    public static AttributeSupplier.Builder attributes(){return createMonsterAttributes().add(Attributes.MAX_HEALTH,40).add(Attributes.ARMOR,4).add(Attributes.ATTACK_DAMAGE,8).add(Attributes.MOVEMENT_SPEED,.26).add(Attributes.FOLLOW_RANGE,32).add(Attributes.SCALE,1);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(KIND,0);}
    @Override protected void registerGoals(){goalSelector.addGoal(2,new MeleeAttackGoal(this,1.12,true));goalSelector.addGoal(4,new LookAtPlayerGoal(this,Player.class,20));}
    public int kind(){return entityData.get(KIND);}
    public void configure(UUID id,int k){owner=id;entityData.set(KIND,k);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(new double[]{40,220,65,80,55}[k]);
        getAttribute(Attributes.ARMOR).setBaseValue(new double[]{4,10,8,10,4}[k]);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(new double[]{8,24,14,18,2}[k]);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(new double[]{.26,.20,.32,.25,.24}[k]);
        getAttribute(Attributes.SCALE).setBaseValue(k==1?2.75:k==2?1.05:k>=3?1.1:1);
        setHealth(getMaxHealth());setPersistenceRequired();xpReward=0;
        setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(k==3?Items.IRON_AXE:k==2?Items.IRON_SWORD:k==4?Items.BLAZE_ROD:Items.BONE));
        for(var slot:EquipmentSlot.values())setDropChance(slot,0);
    }
    @Override public boolean isAlliedTo(Entity e){return e instanceof Koschei||e instanceof KoscheiMinion||super.isAlliedTo(e);}
    @Override public void aiStep(){super.aiStep();if(!(level() instanceof ServerLevel w)||!isAlive())return;
        if(++life>20*180){discard();return;}
        if(owner==null){discard();return;}
        if(!(w.getEntity(owner) instanceof Koschei boss)||!boss.isAlive()||boss.phase()==5){if(++missing>40)discard();return;}
        missing=0;boolean allowed=boss.phase()==4||boss.phase()==1&&kind()==0||boss.phase()==2&&kind()==1||boss.phase()==3&&(kind()==2||kind()==3);
        if(!allowed||!boss.ownsSummon(getUUID(),kind())||position().subtract(Vec3.atBottomCenterOf(boss.arena())).horizontalDistanceSqr()>29*29){discard();return;}
        if(w.getDifficulty()==net.minecraft.world.Difficulty.PEACEFUL){discard();return;}
        var p=boss.getTarget();if(!(p instanceof ServerPlayer player)||!boss.eligible(player)){setTarget(null);getNavigation().stop();return;}
        if(kind()!=4){setTarget(player);return;}
        // Mages use a visible slow cadence and remain ranged; no melee target.
        setTarget(null);getLookControl().setLookAt(player,30,30);
        double distance=distanceToSqr(player);
        if(distance>12*12)getNavigation().moveTo(player,1);else getNavigation().stop();
        if(--shotCd<=0&&distance<18*18&&hasLineOfSight(player)){shotCd=80;Vec3 a=getEyePosition(),b=player.getEyePosition();
            for(int i=0;i<=20;i++){Vec3 v=a.lerp(b,i/20D);w.sendParticles(ParticleTypes.WITCH,v.x,v.y,v.z,1,0,0,0,0);}
            if(player.hurt(damageSources().indirectMagic(this,this),10))player.addEffect(new MobEffectInstance(MobEffects.DARKNESS,40,0),this);}
    }
    @Override protected boolean shouldDespawnInPeaceful(){return true;}
    @Override protected void dropAllDeathLoot(ServerLevel w,net.minecraft.world.damagesource.DamageSource s){}
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);if(owner!=null)n.putUUID("KoscheiOwner",owner);n.putInt("Kind",kind());n.putInt("Life",life);n.putInt("ShotCd",shotCd);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);owner=n.hasUUID("KoscheiOwner")?n.getUUID("KoscheiOwner"):null;entityData.set(KIND,Math.clamp(n.getInt("Kind"),0,4));life=n.getInt("Life");shotCd=n.getInt("ShotCd");}
}
