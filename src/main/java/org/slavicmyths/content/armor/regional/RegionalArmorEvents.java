package org.slavicmyths.content.armor.regional;
import org.slavicmyths.content.armor.regional.RegionalArmor;
import org.slavicmyths.content.armor.regional.*;
import java.util.Comparator;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.equipment.mixin.GorynychEffectDuration;
import org.slavicmyths.rpg.PathData;
import static org.slavicmyths.content.armor.regional.RegionalArmor.*;
import static org.slavicmyths.content.armor.regional.RegionalArmor.SetKind.*;

@EventBusSubscriber(modid="slavicmyths")
public final class RegionalArmorEvents {
    private static final int DURATION=300, COOLDOWN=1200;
    private static final ThreadLocal<Boolean> BURST=ThreadLocal.withInitial(()->false);
    private static final String ACTIVE="RegionalArmorActive",UNTIL="RegionalArmorUntil";
    private static long now(ServerPlayer p){return p.server.overworld().getGameTime();}
    private static boolean active(ServerPlayer p,SetKind kind){
        return full(p,kind)&&p.getPersistentData().getString(ACTIVE).equals(kind.key)&&p.getPersistentData().getLong(UNTIL)>now(p);
    }
    private static boolean sand(BlockState b){return b.is(BlockTags.SAND);}
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        var a=p.getAttribute(Attributes.MOVEMENT_SPEED);var key=id("desert_sand_speed");
        boolean bonus=p.isAlive()&&!p.isSpectator()&&worn(p,DESERT,EquipmentSlot.FEET)&&p.onGround()&&
            (sand(p.level().getBlockState(p.blockPosition()))||sand(p.level().getBlockState(p.blockPosition().below())));
        if(a!=null){
            if(bonus&&a.getModifier(key)==null)a.addTransientModifier(new AttributeModifier(key,.25,AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            if(!bonus)a.removeModifier(key);
        }
        clearInactive(p);
    }
    private static void clearInactive(ServerPlayer p){
        if(!active(p,DESERT)&&!active(p,MALACHITE)){p.getPersistentData().remove(ACTIVE);p.getPersistentData().remove(UNTIL);}
    }
    @SubscribeEvent public static void equipment(LivingEquipmentChangeEvent e){
        if(e.getEntity() instanceof ServerPlayer p){
            var a=p.getAttribute(Attributes.MOVEMENT_SPEED);if(a!=null&&!worn(p,DESERT,EquipmentSlot.FEET))a.removeModifier(id("desert_sand_speed"));
            clearInactive(p);
            if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
        }
    }
    @SubscribeEvent public static void effect(MobEffectEvent.Added e){
        var effect=e.getEffectInstance();
        if(e.getEntity() instanceof ServerPlayer p&&worn(p,DESERT,EquipmentSlot.HEAD)&&effect!=null&&!effect.isInfiniteDuration()&&(effect.is(MobEffects.POISON)||effect.is(MobEffects.WITHER)))
            ((GorynychEffectDuration)effect).slavicmyths$gorynychDuration(Math.max(1,(effect.getDuration()+1)/2));
    }
    @SubscribeEvent public static void mine(PlayerEvent.BreakSpeed e){
        if(worn(e.getEntity(),MALACHITE,EquipmentSlot.LEGS)&&e.getEntity().getMainHandItem().isCorrectToolForDrops(e.getState()))
            e.setNewSpeed(e.getNewSpeed()*1.30F);
    }
    @SubscribeEvent public static void damage(LivingDamageEvent.Pre e){
        if(e.getNewDamage()<=0||e.getEntity().level().isClientSide||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        var source=e.getSource();float amount=e.getNewDamage();
        boolean magic=source.is(DamageTypes.MAGIC)||source.is(DamageTypes.INDIRECT_MAGIC)||source.is(DamageTypes.WITHER)||source.is(DamageTypes.DRAGON_BREATH);
        boolean physical=!magic&&!source.is(DamageTypeTags.IS_FIRE)&&!source.is(DamageTypes.FALL)&&!source.is(DamageTypeTags.IS_FREEZING)&&(source.getDirectEntity()!=null||source.is(DamageTypeTags.IS_EXPLOSION));
        if(e.getEntity() instanceof ServerPlayer p){
            if(worn(p,DESERT,EquipmentSlot.CHEST)&&source.is(DamageTypeTags.IS_FIRE))amount*=.50F;
            if(worn(p,MALACHITE,EquipmentSlot.HEAD)&&magic)amount*=.85F;
            if(worn(p,MALACHITE,EquipmentSlot.CHEST)&&physical)amount*=.85F;
            if(worn(p,MALACHITE,EquipmentSlot.FEET)&&source.is(DamageTypes.FALL))amount*=.40F;
            if(active(p,MALACHITE))amount*=.75F;
        }
        if(!BURST.get()&&source.getEntity() instanceof ServerPlayer attacker&&source.getDirectEntity()!=null&&CombatTargeting.canAttack(attacker,e.getEntity())){
            if(worn(attacker,DESERT,EquipmentSlot.LEGS))amount*=1.15F;
            if(active(attacker,DESERT))amount*=1.30F;
        }
        e.setNewDamage(amount);
    }
    @SubscribeEvent public static void ignite(LivingDamageEvent.Post e){
        if(!BURST.get()&&e.getNewDamage()>0&&e.getSource().getEntity() instanceof ServerPlayer p&&e.getSource().getDirectEntity()!=null&&active(p,DESERT)&&CombatTargeting.canAttack(p,e.getEntity()))
            e.getEntity().setRemainingFireTicks(Math.max(e.getEntity().getRemainingFireTicks(),80));
    }
    @SubscribeEvent public static void activate(PlayerInteractEvent.RightClickBlock e){
        if(!(e.getEntity() instanceof ServerPlayer p)||e.getHand()!=InteractionHand.MAIN_HAND||!p.isShiftKeyDown()||!p.getMainHandItem().isEmpty()||!p.getOffhandItem().isEmpty()||p.containerMenu!=p.inventoryMenu)return;
        SetKind kind=full(p,DESERT)?DESERT:full(p,MALACHITE)?MALACHITE:null;
        if(kind==null)return;
        e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);
        var saved=PathData.data(p);long tick=now(p);String key="CD_regional_"+kind.key;
        if(saved.getLong(key)>tick){
            p.displayClientMessage(Component.translatable("armor.slavicmyths.regional.cooldown",(saved.getLong(key)-tick+19)/20),true);return;
        }
        saved.putLong(key,tick+COOLDOWN);
        p.getPersistentData().putString(ACTIVE,kind.key);p.getPersistentData().putLong(UNTIL,tick+DURATION);
        if(kind==MALACHITE)p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,DURATION,4));
        p.displayClientMessage(Component.translatable("armor.slavicmyths."+kind.key+".active"),true);
        var world=p.serverLevel();
        var targets=world.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(5),t->t!=p&&t.distanceToSqr(p)<=25&&p.hasLineOfSight(t)&&CombatTargeting.isEnemy(p,t,CombatTargeting.Context.AREA));
        targets.sort(Comparator.comparingDouble(t->t.distanceToSqr(p)));
        BURST.set(true);
        try{
            for(var target:targets.stream().limit(8).toList()){
                target.hurt(p.damageSources().indirectMagic(p,p),kind==DESERT?20F:25F);
                if(kind==DESERT)target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(),80));
                world.sendParticles(kind==DESERT?ParticleTypes.FLAME:ParticleTypes.HAPPY_VILLAGER,target.getX(),target.getY()+.5,target.getZ(),16,.3,.5,.3,.06);
            }
        }finally{BURST.remove();}
        for(int i=0;i<32;i++){
            double angle=i*Math.PI/16;
            world.sendParticles(kind==DESERT?ParticleTypes.FLAME:ParticleTypes.HAPPY_VILLAGER,p.getX()+Math.cos(angle)*4.5,p.getY()+.15,p.getZ()+Math.sin(angle)*4.5,2,.08,.2,.08,.01);
        }
    }
    private RegionalArmorEvents(){}
}
