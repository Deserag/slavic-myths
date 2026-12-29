package org.slavicmyths.content.runes.rewards;
import org.slavicmyths.content.runes.rewards.RewardRunes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import static org.slavicmyths.rewards.RewardEvents.allies;
import static org.slavicmyths.rewards.RewardEvents.applied;
import static org.slavicmyths.rewards.RewardEvents.cooldown;
import static org.slavicmyths.rewards.RewardEvents.enemy;
import static org.slavicmyths.rewards.RewardEvents.expireSuppression;
import static org.slavicmyths.rewards.RewardEvents.fall;
import static org.slavicmyths.rewards.RewardEvents.fx;
import static org.slavicmyths.rewards.RewardEvents.hostile;
import static org.slavicmyths.rewards.RewardEvents.knockback;
import static org.slavicmyths.rewards.RewardEvents.magic;
import static org.slavicmyths.rewards.RewardEvents.melee;
import static org.slavicmyths.rewards.RewardEvents.now;
import static org.slavicmyths.rewards.RewardEvents.ordinary;
import static org.slavicmyths.rewards.RewardEvents.ready;
import static org.slavicmyths.rewards.RewardEvents.state;
import static org.slavicmyths.rewards.RewardEvents.tick;

/** Rune procs in their original shared reward context; source event, clocks, state and modifier order are retained. */
public final class RewardRuneEffects {
public static float battleLineEstimate(ServerPlayer p,float amount){if(RewardRunes.active(p,"battle_line")&&ready(p,"LineReady")&&allies(p)>=2)amount*=.85F; return amount;}

public static void suppressedDamage(LivingDamageEvent.Pre e,DamageSource source,LivingEntity target){if(source.getEntity() instanceof LivingEntity from&&from.getPersistentData().contains("RewardSuppressed")){var n=from.getPersistentData();long clock=((ServerLevel)target.level()).getServer().overworld().getGameTime();if(clock>=n.getLong("RewardSuppressed"))n.remove("RewardSuppressed");else if(AdvancedDirect(source,from)){e.setNewDamage(e.getNewDamage()*.85F);}}}

public static float pursuit(ServerPlayer p,LivingEntity target,CompoundTag n,float multiplier){
    if(!RewardRunes.active(p,"pursuit")){
        n.remove("PursuitTarget");
        n.remove("PursuitCount");
        n.remove("PursuitAt");
        n.remove("PursuitFirst");
        return multiplier;
    }
    long time=now(p),last=n.getLong("PursuitAt");
    boolean same=n.hasUUID("PursuitTarget")&&n.getUUID("PursuitTarget").equals(target.getUUID())
            &&time>=last&&time-last<=80;
    int hits=same?n.getInt("PursuitCount"):0;
    n.putUUID("PursuitTarget",target.getUUID());
    n.putLong("PursuitAt",time);
    // All three hits must fit in four seconds. Keep the last pair if only the oldest expired.
    if(hits==2&&n.contains("PursuitFirst")&&time-n.getLong("PursuitFirst")<=80){
        n.putInt("PursuitCount",0);
        n.remove("PursuitFirst");
        fx(p,"rune_pursuit_proc");
        return multiplier*1.15F;
    }
    n.putLong("PursuitFirst",hits>0?last:time);
    n.putInt("PursuitCount",hits>0?2:1);
    return multiplier;
}

public static void battleLineDamage(ServerPlayer p,LivingDamageEvent.Pre e){if(RewardRunes.active(p,"battle_line")&&ready(p,"LineReady")&&allies(p)>=2){e.setNewDamage(e.getNewDamage()*.85F);cooldown(p,"LineReady",600);fx(p,"rune_battle_line_proc");}}

public static void suppression(LivingDamageEvent.Post e){if(e.getSource().getEntity() instanceof ServerPlayer p&&melee(e.getSource(),p)&&e.getNewDamage()>0&&hostile(e.getEntity(),p)&&RewardRunes.active(p,"suppression")){var n=e.getEntity().getPersistentData();if(now(p)>=n.getLong("RewardSuppressionReady")){n.putLong("RewardSuppressionReady",now(p)+500);n.putLong("RewardSuppressed",now(p)+80);if(e.getEntity() instanceof org.slavicmyths.entity.boss.bogatyr.finist.KartausEntity a&&a.getType().is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,ResourceLocation.fromNamespaceAndPath("slavicmyths","reward_interruptible")))&&a.action()==org.slavicmyths.finist.FalconAction.EYE&&a.age()<24)a.begin(org.slavicmyths.finist.FalconAction.STAGGER,8);fx(p,"rune_suppression_proc");}}}

public static void dispellingTick(ServerPlayer p){if(p.tickCount%20==0&&RewardRunes.active(p,"dispelling")&&ready(p,"DispelReady"))for(var effect:p.getActiveEffects())if(magic(effect)){p.removeEffect(effect.getEffect());cooldown(p,"DispelReady",900);fx(p,"rune_dispelling_proc");break;}}

public static void fall(LivingFallEvent e){if(e.getEntity() instanceof ServerPlayer p&&e.getDistance()>=2&&p.onGround()&&!p.isFallFlying()&&!p.hasEffect(MobEffects.LEVITATION)&&RewardRunes.active(p,"stomp")&&ready(p,"StompReady")){cooldown(p,"StompReady",400);for(var enemy:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(3.5),t->hostile(t,p)&&ordinary(t)&&t.distanceToSqr(p)<=12.25))enemy.knockback(.65,p.getX()-enemy.getX(),p.getZ()-enemy.getZ());fx(p,"rune_stomp_proc");}}

public static void applied(MobEffectEvent.Applicable e){if(!(e.getEntity() instanceof ServerPlayer p)||e.getResult()==MobEffectEvent.Applicable.Result.DO_NOT_APPLY||!RewardRunes.active(p,"dispelling")||!magic(e.getEffectInstance())||state(p).getBoolean("DispelGuard"))return;var original=e.getEffectInstance();if(original.isInfiniteDuration()||original.getDuration()<1)return;e.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);state(p).putBoolean("DispelGuard",true);try{p.addEffect(new MobEffectInstance(original.getEffect(),Math.max(1,(int)Math.ceil(original.getDuration()*.75)),original.getAmplifier(),original.isAmbient(),original.isVisible(),original.showIcon()),e.getEffectSource());}finally{state(p).remove("DispelGuard");}}

public static void expireSuppression(net.neoforged.neoforge.event.tick.EntityTickEvent.Post e){var entity=e.getEntity();if(entity.level() instanceof ServerLevel w&&entity.tickCount%20==0){var n=entity.getPersistentData();long clock=w.getServer().overworld().getGameTime();if(n.contains("RewardSuppressed")&&clock>=n.getLong("RewardSuppressed"))n.remove("RewardSuppressed");if(n.contains("RewardSuppressionReady")&&clock>=n.getLong("RewardSuppressionReady"))n.remove("RewardSuppressionReady");}}

private static boolean AdvancedDirect(DamageSource s,LivingEntity from){return s.getDirectEntity()==from&&(s.is(DamageTypes.PLAYER_ATTACK)||s.is(DamageTypes.MOB_ATTACK))||s.is(DamageTypeTags.IS_PROJECTILE)&&s.getDirectEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow;}
 private RewardRuneEffects() {}
}
