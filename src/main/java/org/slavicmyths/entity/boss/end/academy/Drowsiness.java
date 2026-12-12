package org.slavicmyths.entity.boss.end.academy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.slavicmyths.registry.ModEffects;

@EventBusSubscriber(modid="slavicmyths")
public final class Drowsiness extends MobEffect {
    public Drowsiness(){super(MobEffectCategory.HARMFUL,0x9c83d6);
        addAttributeModifier(Attributes.MOVEMENT_SPEED,ResourceLocation.fromNamespaceAndPath("slavicmyths","drowsiness_speed"),AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,a->a>=2?-.95:a==1?-.35:-.15);
        addAttributeModifier(Attributes.ATTACK_SPEED,ResourceLocation.fromNamespaceAndPath("slavicmyths","drowsiness_attack"),AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,a->a>=2?-.95:a==1?-.25:0);}
    public static boolean accumulate(LivingEntity e){if(e.level().isClientSide||e instanceof DreamEater||e instanceof DreamMirror)return false;var old=e.getEffect(ModEffects.DROWSINESS);if(old!=null&&old.getAmplifier()>=2)return false;int a=old==null?0:old.getAmplifier()+1;e.removeEffect(ModEffects.DROWSINESS);return e.addEffect(new MobEffectInstance(ModEffects.DROWSINESS,a==2?50:240,a));}
    @Override public boolean shouldApplyEffectTickThisTick(int d,int a){return true;}
    @Override public boolean applyEffectTick(LivingEntity e,int a){if(!e.level().isClientSide){if(a>=1&&e.tickCount%20==0)e.addEffect(new MobEffectInstance(MobEffects.DARKNESS,a>=2?60:25,0,false,false));if(a>=2&&e instanceof net.minecraft.world.entity.Mob m){m.getNavigation().stop();m.setTarget(null);e.setDeltaMovement(0,Math.min(0,e.getDeltaMovement().y),0);}}return true;}
    private static boolean asleep(LivingEntity e){var v=e.getEffect(ModEffects.DROWSINESS);return v!=null&&v.getAmplifier()>=2;}
    @SubscribeEvent public static void preventAttack(net.neoforged.neoforge.event.entity.player.AttackEntityEvent e){if(asleep(e.getEntity()))e.setCanceled(true);}
    @SubscribeEvent public static void preventUse(net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Start e){if(asleep(e.getEntity()))e.setCanceled(true);}
    @SubscribeEvent public static void wake(LivingDamageEvent.Post e){var entity=e.getEntity();var effect=entity.getEffect(ModEffects.DROWSINESS);if(e.getNewDamage()>0&&effect!=null&&effect.getAmplifier()>=2)entity.removeEffect(ModEffects.DROWSINESS);}
}
