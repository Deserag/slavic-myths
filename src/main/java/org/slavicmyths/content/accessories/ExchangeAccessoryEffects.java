package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.content.accessories.EarlyAccessories;
import org.slavicmyths.content.accessories.ExchangeAccessoryMenu;
import org.slavicmyths.content.accessories.*;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;
import static org.slavicmyths.content.accessories.ExchangeAccessories.*;
import static org.slavicmyths.content.accessories.ExchangeAccessoryState.*;
import static org.slavicmyths.content.accessories.ExchangeAccessoryState.now;
import static org.slavicmyths.content.accessories.ExchangeAccessoryState.state;
import static org.slavicmyths.content.accessories.ExchangeAccessoryState.ready;
import static org.slavicmyths.content.accessories.ExchangeAccessoryState.cooldown;

/** Family-internal effect execution; facade retains event wiring. */
final class ExchangeAccessoryEffects {
public static boolean eligible(ServerPlayer p){return p!=null&&p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer);}

static String type(DamageSource s){return s.typeHolder().unwrapKey().map(k->k.location().getPath()).orElse(s.getMsgId());}

static boolean primary(DamageSource s){return s.getEntity()!=null&&s.getDirectEntity()!=null&&!(s.getDirectEntity() instanceof Projectile pr&&reflected(pr))&&!SECONDARY.contains(type(s))&&!s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)&&!s.is(DamageTypes.GENERIC_KILL);}

static boolean physical(DamageSource s,ServerPlayer p){
        return primary(s)&&!EarlyAccessories.magic(s)&&!s.is(DamageTypeTags.IS_FIRE)&&(s.is(DamageTypes.PLAYER_ATTACK)||s.is(DamageTypes.ARROW)||s.is(DamageTypes.TRIDENT)||type(s).equals("mace_smash")||EarlyAccessories.melee(s,p)||s.getDirectEntity() instanceof org.slavicmyths.combat.WeaponProjectile);
    }

static boolean valid(ServerPlayer p,LivingEntity target){return eligible(p)&&p!=target&&target.isAlive()&&p.level()==target.level()&&CombatTargeting.canAttack(p,target)&&!CombatTargeting.sceneProtected(target);}

static void mod(ServerPlayer p,Holder<Attribute> attribute,String id,double amount,AttributeModifier.Operation op){
        var a=p.getAttribute(attribute);if(a==null)return;var k=key(id);var old=a.getModifier(k);
        if(old!=null&&Double.compare(old.amount(),amount)==0&&amount!=0)return;
        if(old!=null)a.removeModifier(k);if(amount!=0)a.addTransientModifier(new AttributeModifier(k,amount,op));
    }

public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        var mul=AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
        mod(p,Attributes.MAX_HEALTH,"exchange_vitality",wears(p,"vitality_belt")?.30:0,mul);
        mod(p,Attributes.ATTACK_SPEED,"exchange_weaponmaster",wears(p,"weapon_master_ring")?.25:0,mul);
        mod(p,Attributes.KNOCKBACK_RESISTANCE,"exchange_heavyweight",wears(p,"heavyweight_belt")?.50:0,AttributeModifier.Operation.ADD_VALUE);
        if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
        if(!eligible(p))return;
        if(wears(p,"vital_regen_ring")&&p.getHealth()<p.getMaxHealth()&&ready(p,"Regen")){
            cooldown(p,"Regen",60);p.heal(1);
        }
        if(wears(p,"pure_blood_headband")&&ready(p,"Cleanse")){
            for(var effect:List.copyOf(p.getActiveEffects()))if(effect.getEffect().value().getCategory()==MobEffectCategory.HARMFUL&&!effect.getEffect().is(ClassControl.PROTECTED)){
                if(p.removeEffect(effect.getEffect())){cooldown(p,"Cleanse",600);break;}
            }
        }
    }

public static void heal(LivingHealEvent e){if(e.getAmount()>0&&wears(e.getEntity(),"longevity_necklace"))e.setAmount(e.getAmount()*1.5F);}

public static void healed(LivingEntity entity,float before){
        if(SHARED.get()||!(entity instanceof ServerPlayer p)||!eligible(p)||!wears(p,"healer_charm"))return;
        float actual=p.getHealth()-before;if(actual<=0)return;
        SHARED.set(true);try{
            for(var ally:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(8),a->a!=p&&a.isAlive()&&a.getHealth()<a.getMaxHealth()&&p.distanceToSqr(a)<=64&&p.hasLineOfSight(a)&&(CombatTargeting.relation(p,a,CombatTargeting.Context.DIRECT)==CombatTargeting.Relation.ALLY||p.getUUID().equals(CombatTargeting.affiliation(a)))))ally.heal(actual*.25F);
        }finally{SHARED.remove();}
    }

public static void incoming(LivingIncomingDamageEvent e){
        if(e.getEntity().level().isClientSide||e.getAmount()<=0||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        var s=e.getSource();float amount=e.getAmount();
        if(s.getEntity() instanceof Mob mob&&asleep(mob)&&s.getDirectEntity()==mob){e.setCanceled(true);return;}
        if(s.getEntity() instanceof LivingEntity a&&now(a)<a.getPersistentData().getLong(P+"Exhaustion"))amount*=.85F;
        if(s.getEntity() instanceof ServerPlayer p&&valid(p,e.getEntity())&&wears(p,"heavyweight_belt")&&physical(s,p))amount*=1.3F;
        if(wears(e.getEntity(),"catstep_belt")&&s.is(DamageTypes.FALL))amount*=.5F;
        e.setAmount(amount);
    }

public static void critical(LivingDamageEvent.Pre e){
        if(e.getNewDamage()>0&&e.getSource().getEntity() instanceof ServerPlayer p&&valid(p,e.getEntity())&&primary(e.getSource())&&wears(p,"lucky_ring")&&p.getRandom().nextFloat()<.2F)e.setNewDamage(e.getNewDamage()*2F);
    }

public static boolean asleep(Mob m){return !m.level().isClientSide&&now(m)<m.getPersistentData().getLong(P+"Sleep");}

public static void hit(LivingDamageEvent.Post e){
        if(e.getEntity().level().isClientSide||e.getNewDamage()<=0)return;
        var target=e.getEntity();boolean waking=target instanceof Mob mob&&asleep(mob);
        if(waking)target.getPersistentData().remove(P+"Sleep");
        if(!(e.getSource().getEntity() instanceof ServerPlayer p)||!valid(p,target)||!primary(e.getSource()))return;
        if(wears(p,"exhaustion_ring")&&EarlyAccessories.magic(e.getSource()))target.getPersistentData().putLong(P+"Exhaustion",now(target)+100);
        if(!waking&&target instanceof Mob m&&wears(p,"dream_necklace")&&CombatTargeting.isHostileTo(p,m)&&CombatTargeting.canControl(p,m)&&!ClassControl.resistant(m)&&!CombatTargeting.bossMode(m)&&now(m)>=m.getPersistentData().getLong(P+"SleepReady")&&p.getRandom().nextFloat()<.25F){
            m.getPersistentData().putLong(P+"Sleep",now(m)+100);m.getPersistentData().putLong(P+"SleepReady",now(m)+100);m.getNavigation().stop();m.setTarget(null);
        }
    }

public static void block(LivingShieldBlockEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!eligible(p)||!wears(p,"guardian_headband")||!ready(p,"Shield")||!e.getBlocked()||!e.getOriginalBlock()||e.getBlockedDamage()<=0||!p.isBlocking()||!(p.getUseItem().getItem() instanceof ShieldItem)||p.invulnerableTime>10||p.isInvulnerableTo(e.getDamageSource())||p.getHealth()>=p.getMaxHealth())return;
        if(!(e.getDamageSource().getEntity() instanceof LivingEntity attacker)||!CombatTargeting.isHostileTo(p,attacker))return;
        cooldown(p,"Shield",200);p.heal(4);
    }

public static void death(LivingDeathEvent e){
        if(e.isCanceled()||e.getEntity().level().isClientSide)return;
        if(e.getEntity() instanceof ServerPlayer p&&!p.isCreative()&&!p.isSpectator()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer)&&equipped(p,"second_wind_charm")&&ready(p,"SecondWind")&&!e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)&&!e.getSource().is(DamageTypes.GENERIC_KILL)){
            cooldown(p,"SecondWind",12000);p.setHealth(Math.max(1,p.getMaxHealth()*.30F));e.setCanceled(true);p.getCooldowns().addCooldown(item("second_wind_charm"),12000);return;
        }
        if(e.getSource().getEntity() instanceof ServerPlayer p&&eligible(p)&&e.getEntity() instanceof org.slavicmyths.entity.creatures.spirits.LandSpiritEntity spirit&&spirit.morState()==2&&!spirit.morClone()&&!spirit.getPersistentData().hasUUID("summonedByPolozUUID")&&!e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)){
            int kind=spirit.mor.kind();if(kind>=1&&kind<=6)state(p).putInt(P+"MorVictories",morVictories(p)|(1<<(kind-1)));
        }
    }

public static int morVictories(ServerPlayer p){return state(p).getInt(P+"MorVictories")&63;}

public static boolean reflected(Projectile projectile){return projectile.getPersistentData().getBoolean(P+"Reflected");}

public static boolean reflectionRoll(ServerPlayer p,LivingEntity caster){return eligible(p)&&wears(p,"reflection_necklace")&&valid(p,caster)&&CombatTargeting.isHostileTo(p,caster)&&p.getRandom().nextFloat()<.25F;}

public static void projectile(ProjectileImpactEvent e){
        if(!(e.getRayTraceResult() instanceof EntityHitResult hit)||!(hit.getEntity() instanceof ServerPlayer p))return;
        Projectile pr=e.getProjectile();if(pr.level().isClientSide||reflected(pr)||!(pr.getOwner() instanceof LivingEntity caster))return;
        if(!(pr instanceof org.slavicmyths.mor.MorBolt||pr instanceof org.slavicmyths.entity.boss.winter.morozko.FrostShard))return;
        if(pr instanceof org.slavicmyths.mor.MorBolt bolt&&bolt.root())return;
        if(!reflectionRoll(p,caster))return;
        Vec3 direction=caster.getEyePosition().subtract(hit.getLocation()).normalize();
        if(direction.lengthSqr()<.01)return;
        double speed=Math.max(.6,pr.getDeltaMovement().length());
        pr.getPersistentData().putBoolean(P+"Reflected",true);
        pr.setOwner(p);pr.setPos(hit.getLocation().add(direction.scale(.45)));pr.setDeltaMovement(direction.scale(speed));pr.hurtMarked=true;
        e.setCanceled(true);
    }

public static int skillCooldown(ServerPlayer p,String skill,boolean magical,int ticks){
        return skillCooldown(p,p.getMainHandItem(),skill,magical,ticks);
    }

public static int skillCooldown(ServerPlayer p,ItemStack weapon,String skill,boolean magical,int ticks){
        if(ticks<=0)return ticks;
        var saved=state(p);String key=P+"Retry_"+skill;long time=now(p);
        boolean second=saved.getLong(key)>time;saved.remove(key);
        int duration=Math.max(1,(int)Math.ceil(ticks*(magical&&wears(p,"spellcaster_headband")?.75:!magical&&wears(p,"weapon_master_ring")?.85:1)));
        duration=org.slavicmyths.content.runes.TrialRunes.cooldown(p,weapon,duration);
        if(!second&&eligible(p)&&wears(p,"timeless_ring")&&p.getRandom().nextFloat()<.20F){
            saved.putLong(key,time+duration);p.displayClientMessage(net.minecraft.network.chat.Component.translatable("exchange_accessories.retry"),true);return 0;
        }
        return duration;
    }
    private ExchangeAccessoryEffects() { }
}
