package org.slavicmyths.content.armor.regional;
import org.slavicmyths.content.armor.regional.RegionalArmor;
import org.slavicmyths.content.armor.regional.*;

import java.util.Comparator;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;
import org.slavicmyths.rpg.classes.ClassState;
import static org.slavicmyths.content.armor.regional.RegionalArmor.*;
import static org.slavicmyths.content.armor.regional.RegionalArmor.SetKind.*;

@EventBusSubscriber(modid="slavicmyths")
public final class ClassArmorEvents {
    private static final String ACTIVE="ArmorClassActive",UNTIL="ArmorClassUntil",AURA="ArmorVedunAuraUntil";
    private static long now(Player p){return ClassState.now(p);}
    private static boolean base(Player p,String name){return ClassState.data(p).getString("Base").equals(name);}
    public static boolean active(Player p,SetKind kind){
        return full(p,kind)&&p.getPersistentData().getString(ACTIVE).equals(kind.key)&&p.getPersistentData().getLong(UNTIL)>now(p);
    }
    public static int cooldown(Player p,int ticks){
        return (active(p,ROGUE)&&base(p,"razboinik")||active(p,VEDUN)&&base(p,"vedun"))?(int)Math.ceil(ticks*.75):ticks;
    }
    public static int controlDuration(Player p,String skill,int ticks){
        return base(p,"vedun")&&worn(p,VEDUN,EquipmentSlot.LEGS)&&java.util.Set.of("binding_sign","hex","slumber").contains(skill)?(int)Math.ceil(ticks*1.25):ticks;
    }
    public static double wardPower(Player p,String skill,double value){
        return base(p,"vedun")&&worn(p,VEDUN,EquipmentSlot.CHEST)&&(skill.equals("ward")||skill.equals("last_rite"))?value*1.30:value;
    }
    public static double ambush(ServerPlayer p,LivingEntity target){
        if(!worn(p,ROGUE,EquipmentSlot.LEGS)||!p.isAlive()||p.isSpectator())return 0;
        String key="ArmorAmbush:"+p.getUUID();
        if(target.getPersistentData().getBoolean(key))return 0;
        target.getPersistentData().putBoolean(key,true);return .20;
    }
    private static boolean magic(DamageSource s){
        return s.is(DamageTypes.MAGIC)||s.is(DamageTypes.INDIRECT_MAGIC)||s.is(DamageTypes.DRAGON_BREATH)||s.is(DamageTypes.WITHER)
            ||s.getEntity() instanceof ServerPlayer p&&org.slavicmyths.content.runes.Runes.category(p.getMainHandItem()).equals("staff");
    }
    @SubscribeEvent public static void dodge(LivingIncomingDamageEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||e.getAmount()<=0||!p.isAlive()||p.isSpectator()||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        var source=e.getSource();
        double rogue=worn(p,ROGUE,EquipmentSlot.CHEST)&&source.getEntity() instanceof LivingEntity attacker&&attacker!=p&&!magic(source)&&source.getDirectEntity()!=null?.15:0;
        double steppe=org.slavicmyths.content.armor.savanna.SteppeArmorEvents.dodgeChance(p,source);
        double classChance=org.slavicmyths.rpg.classes.DruzhinnikCombat.dodgeChance(p,source);
        if(rogue+steppe+classChance>0&&p.getRandom().nextDouble()<Math.min(1,rogue+steppe+classChance)){
            e.setCanceled(true);org.slavicmyths.rpg.classes.DruzhinnikCombat.dodged(p,source);p.serverLevel().sendParticles(ParticleTypes.SMOKE,p.getX(),p.getY()+.8,p.getZ(),8,.25,.35,.25,.01);
            if(steppe>0||classChance>0)p.displayClientMessage(Component.translatable("classes.slavicmyths.dodge_success"),true);
        }
    }
    @SubscribeEvent public static void damage(LivingDamageEvent.Pre e){
        if(e.getEntity().level().isClientSide||e.getNewDamage()<=0||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        var source=e.getSource();float amount=e.getNewDamage();
        if(e.getEntity() instanceof ServerPlayer p&&worn(p,ROGUE,EquipmentSlot.FEET)&&source.is(DamageTypes.FALL))amount*=.50F;
        var victim=e.getEntity();
        if(victim.getPersistentData().getLong(AURA)>victim.level().getGameTime())amount*=.80F;
        if(source.getEntity() instanceof ServerPlayer p&&CombatTargeting.canAttack(p,victim)){
            if(source.getDirectEntity() instanceof AbstractArrow&&worn(p,ROGUE,EquipmentSlot.HEAD))amount*=1.15F;
            if(source.getDirectEntity()!=null&&active(p,ROGUE))amount*=1.30F;
            if(magic(source)){
                if(worn(p,VEDUN,EquipmentSlot.HEAD))amount*=1.25F;
                if(active(p,VEDUN))amount*=1.30F;
            }
        }
        e.setNewDamage(amount);
    }
    @SubscribeEvent public static void heal(LivingHealEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&worn(p,VEDUN,EquipmentSlot.FEET)&&e.getAmount()>0)e.setAmount(e.getAmount()*1.25F);
    }
    private static boolean friendly(ServerPlayer p,LivingEntity t){
        return t==p||p.isAlliedTo(t)||t.isAlliedTo(p)||t instanceof TamableAnimal a&&p.getUUID().equals(a.getOwnerUUID());
    }
    private static void aura(ServerPlayer p,boolean heal){
        var world=p.serverLevel();
        var nearby=world.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(6),t->t.isAlive()&&!t.isSpectator()&&p.distanceToSqr(t)<=36&&p.hasLineOfSight(t));
        nearby.sort(Comparator.comparingDouble(p::distanceToSqr));
        int allies=0,enemies=0;
        p.getPersistentData().putLong(AURA,world.getGameTime()+12);
        if(heal)p.heal(2);
        for(var t:nearby){
            if(t==p)continue;
            if(friendly(p,t)&&allies++<8){
                t.getPersistentData().putLong(AURA,world.getGameTime()+12);
                if(heal)t.heal(2);
            }else if(enemies<8&&t instanceof Mob&&!ClassControl.resistant(t)&&CombatTargeting.isEnemy(p,t,CombatTargeting.Context.AREA)){
                enemies++;t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,24,0),p);
                t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,24,0),p);
            }
        }
        for(int i=0;i<16;i++){double a=i*Math.PI/8;world.sendParticles(ParticleTypes.ENCHANT,p.getX()+6*Math.cos(a),p.getY()+.2,p.getZ()+6*Math.sin(a),1,.06,.12,.06,.01);}
    }
    private static void smoke(ServerPlayer p){
        var world=p.serverLevel();
        var mobs=world.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(6),m->m.getTarget()==p&&p.distanceToSqr(m)<=36&&!ClassControl.resistant(m)&&CombatTargeting.isEnemy(p,m,CombatTargeting.Context.AREA));
        mobs.sort(Comparator.comparingDouble(p::distanceToSqr));
        for(var m:mobs.stream().limit(8).toList()){m.setTarget(null);ClassControl.apply(m,40,true);}
        world.sendParticles(ParticleTypes.SMOKE,p.getX(),p.getY()+.7,p.getZ(),40,1.3,.5,1.3,.02);
    }
    private static void speed(ServerPlayer p,boolean on){
        var a=p.getAttribute(Attributes.MOVEMENT_SPEED);if(a==null)return;
        var key=id("rogue_armor_active_speed");
        if(on){if(a.getModifier(key)==null)a.addTransientModifier(new AttributeModifier(key,.20,AttributeModifier.Operation.ADD_MULTIPLIED_BASE));}
        else a.removeModifier(key);
    }
    private static void stop(ServerPlayer p){p.getPersistentData().remove(ACTIVE);p.getPersistentData().remove(UNTIL);p.getPersistentData().remove(AURA);speed(p,false);}
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        if(active(p,ROGUE)){
            speed(p,true);
            if(p.tickCount%10==0&&!p.hasEffect(MobEffects.INVISIBILITY))p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,15,0,false,false,true));
        }else if(active(p,VEDUN)){speed(p,false);if(p.tickCount%10==0)aura(p,p.tickCount%40==0);}
        else if(p.getPersistentData().contains(ACTIVE)){stop(p);}
        else speed(p,false);
    }
    @SubscribeEvent public static void equipment(LivingEquipmentChangeEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&p.getPersistentData().contains(ACTIVE)&&!active(p,ROGUE)&&!active(p,VEDUN))stop(p);
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p&&p.getPersistentData().contains(ACTIVE))stop(p);}
    @SubscribeEvent public static void death(LivingDeathEvent e){if(e.getEntity() instanceof ServerPlayer p&&p.getPersistentData().contains(ACTIVE))stop(p);}
    @SubscribeEvent public static void activate(PlayerInteractEvent.RightClickBlock e){
        if(!(e.getEntity() instanceof ServerPlayer p)||e.getHand()!=InteractionHand.MAIN_HAND||!p.isShiftKeyDown()||!p.getMainHandItem().isEmpty()||!p.getOffhandItem().isEmpty()||p.containerMenu!=p.inventoryMenu)return;
        SetKind kind=full(p,ROGUE)?ROGUE:full(p,VEDUN)?VEDUN:null;if(kind==null)return;
        e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);
        var saved=PathData.data(p);long tick=now(p);String key="CD_class_armor_"+kind.key;
        if(saved.getLong(key)>tick){p.displayClientMessage(Component.translatable("armor.slavicmyths.regional.cooldown",(saved.getLong(key)-tick+19)/20),true);return;}
        saved.putLong(key,tick+(kind==ROGUE?1200:1800));p.getPersistentData().putString(ACTIVE,kind.key);p.getPersistentData().putLong(UNTIL,tick+(kind==ROGUE?300:400));
        p.displayClientMessage(Component.translatable("armor.slavicmyths."+kind.key+".active"),true);
        if(kind==ROGUE){speed(p,true);p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,15,0,false,false,true));smoke(p);}
        else aura(p,false);
    }
    private ClassArmorEvents(){}
}
