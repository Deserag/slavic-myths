package org.slavicmyths.entity.boss.badlands.kingdom;
import org.slavicmyths.entity.boss.badlands.persistence.BadlandsMinionPersistence;
import org.slavicmyths.entity.boss.badlands.rules.BadlandsEntityAttributes;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.level.Level;
import net.minecraft.world.damagesource.DamageSource;

/** Temporary combat-only construct; never mines or drops settlement resources. */
public final class CopperTrialGolem extends IronGolem {
    private UUID owner;private long expires;private int attack;
    public CopperTrialGolem(EntityType<? extends IronGolem> type,Level w){super(type,w);setPlayerCreated(true);xpReward=0;}
    public static AttributeSupplier.Builder attributes(){return BadlandsEntityAttributes.copperTrialGolem();}
    @Override protected void registerGoals(){}
    public void bind(UUID id,long end){owner=id;expires=end;setHealth(40);}
    public void bindPlayer(ServerPlayer p){bind(p.getUUID(),p.serverLevel().getGameTime()+600);getPersistentData().putUUID("BadlandsPlayerOwner",owner);}
    @Override public void aiStep(){
        super.aiStep();if(!(level() instanceof ServerLevel w))return;
        if(getPersistentData().hasUUID("BadlandsPlayerOwner")){
            if(owner==null||w.getGameTime()>=expires||!(w.getEntity(owner) instanceof ServerPlayer p)||!p.isAlive()||p.isSpectator()||distanceToSqr(p)>1024){discard();return;}
            var t=org.slavicmyths.badlands.rewards.BadlandsCombat.summonTarget(p,this);setTarget(t);
            if(tickCount%10==0)getNavigation().moveTo(t==null?p:t,1.15);if(attack>0)attack--;
            if(t!=null&&attack==0&&distanceToSqr(t)<4&&hasLineOfSight(t)){attack=20;w.broadcastEntityEvent(this,(byte)4);t.hurt(org.slavicmyths.combat.MythDamageSources.periodic("badlands_weapon_skill",p),8);}return;
        }
        if(owner==null||w.getGameTime()>=expires||!(w.getEntity(owner) instanceof CopperMistress boss)||!boss.fighting()||distanceToSqr(boss)>32*32){discard();return;}
        var p=boss.targets(w).stream().min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if(p==null){getNavigation().stop();return;}
        if(tickCount%10==0)getNavigation().moveTo(p,1.15);
        getLookControl().setLookAt(p);if(attack>0)attack--;
        if(attack==0&&distanceToSqr(p)<3.2&&hasLineOfSight(p)){attack=20;swing(net.minecraft.world.InteractionHand.MAIN_HAND);w.broadcastEntityEvent(this,(byte)4);p.hurt(damageSources().mobAttack(this),6);}
    }
    @Override protected void dropAllDeathLoot(ServerLevel w,DamageSource s){}
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);BadlandsMinionPersistence.saveCopperTrialGolem(n,owner,expires);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);var state=BadlandsMinionPersistence.readCopperTrialGolem(n);owner=state.owner();expires=state.expires();}
}
