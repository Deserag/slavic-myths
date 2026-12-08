package org.slavicmyths.entity.boss.badlands.kingdom;
import org.slavicmyths.combat.NativeEncounterCombatIntent;
import org.slavicmyths.combat.CombatTargeting.Intent;
import org.slavicmyths.entity.boss.badlands.ai.BadlandsMinionAI;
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
public final class CopperTrialGolem extends IronGolem implements NativeEncounterCombatIntent {
    @Override public Intent encounterCombatIntent() {
        return Intent.HOSTILE;
    }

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
            BadlandsMinionAI.followPlayer(this,p,1.15,()->{if(attack>0)attack--;return attack;},t->{attack=20;w.broadcastEntityEvent(this,(byte)4);t.hurt(org.slavicmyths.combat.MythDamageSources.periodic("badlands_weapon_skill",p),8);});return;
        }
        if(owner==null||w.getGameTime()>=expires||!(w.getEntity(owner) instanceof CopperMistress boss)||!boss.fighting()||distanceToSqr(boss)>32*32){discard();return;}
        BadlandsMinionAI.followCopperTrial(this,w,boss,()->{if(attack>0)attack--;return attack;},p->{attack=20;swing(net.minecraft.world.InteractionHand.MAIN_HAND);w.broadcastEntityEvent(this,(byte)4);p.hurt(damageSources().mobAttack(this),6);});
    }
    @Override protected void dropAllDeathLoot(ServerLevel w,DamageSource s){}
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);BadlandsMinionPersistence.saveCopperTrialGolem(n,owner,expires);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);var state=BadlandsMinionPersistence.readCopperTrialGolem(n);owner=state.owner();expires=state.expires();}
}
