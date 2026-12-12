package org.slavicmyths.entity.boss.end.academy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import org.slavicmyths.registry.ModEffects;

/** Shared academy disease, five stages; independent of the ordinary Mor cadence. */
@EventBusSubscriber(modid="slavicmyths")
public final class VoidBlight extends MobEffect {
    public VoidBlight(){super(MobEffectCategory.HARMFUL,0x76214e);
        addAttributeModifier(Attributes.MOVEMENT_SPEED,ResourceLocation.fromNamespaceAndPath("slavicmyths","void_blight_slow"),AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,a->-.05*Math.min(5,a+1));}
    public static boolean infect(LivingEntity e){
        if(e.level().isClientSide||AcademyMorFaction.member(e))return false;
        var old=e.getEffect(ModEffects.VOID_BLIGHT);
        org.slavicmyths.content.weapons.academy.AcademyMor.clear(e);
        e.removeEffect(ModEffects.MOROVA_PLAGUE);
        return e.addEffect(new MobEffectInstance(ModEffects.VOID_BLIGHT,400,old==null?0:Math.min(4,old.getAmplifier()+1)));
    }
    @Override public boolean shouldApplyEffectTickThisTick(int duration,int amplifier){return true;}
    @Override public boolean applyEffectTick(LivingEntity e,int amplifier){
        if(e.level().isClientSide)return true;
        var data=e.getPersistentData();long now=e.level().getGameTime(),next=data.getLong("VoidBlightPulse");
        if(next==0||next>now+40)data.putLong("VoidBlightPulse",now+40);
        else if(now>=next){data.putLong("VoidBlightPulse",now+40);data.putBoolean("VoidBlightPulsing",true);try{e.hurt(e.damageSources().magic(),Math.min(5,amplifier+1)*org.slavicmyths.content.weapons.academy.AcademyMor.pulseMultiplier(e));}finally{data.remove("VoidBlightPulsing");}}
        if(e.hasEffect(ModEffects.MOROVA_PLAGUE))e.removeEffect(ModEffects.MOROVA_PLAGUE);
        return true;
    }
    @SubscribeEvent public static void heal(LivingHealEvent e){
        var b=e.getEntity().getEffect(ModEffects.VOID_BLIGHT);if(b!=null&&!e.getEntity().level().isClientSide)e.setAmount(e.getAmount()*(1-.1F*Math.min(5,b.getAmplifier()+1)));
    }
    @SubscribeEvent public static void damage(LivingIncomingDamageEvent e){
        var b=e.getEntity().getEffect(ModEffects.VOID_BLIGHT);if(b!=null&&!e.getEntity().level().isClientSide&&!e.getEntity().getPersistentData().getBoolean("VoidBlightPulsing")&&(e.getSource().is(DamageTypes.MAGIC)||e.getSource().is(DamageTypes.INDIRECT_MAGIC)))e.setAmount(e.getAmount()*(1+.05F*Math.min(5,b.getAmplifier()+1)));
    }
    @SubscribeEvent public static void expired(MobEffectEvent.Expired e){if(e.getEffectInstance().is(ModEffects.VOID_BLIGHT)){e.getEntity().getPersistentData().remove("VoidBlightPulse");org.slavicmyths.content.weapons.academy.AcademyMor.clear(e.getEntity());}}
    @SubscribeEvent public static void removed(MobEffectEvent.Remove e){if(ModEffects.VOID_BLIGHT.equals(e.getEffect())){e.getEntity().getPersistentData().remove("VoidBlightPulse");org.slavicmyths.content.weapons.academy.AcademyMor.clear(e.getEntity());}}
    @SubscribeEvent public static void milkTick(LivingEntityUseItemEvent.Tick e){
        if(e.getEntity().level().isClientSide||!e.getItem().is(Items.MILK_BUCKET))return;
        var data=e.getEntity().getPersistentData();var b=e.getEntity().getEffect(ModEffects.VOID_BLIGHT);
        data.putInt("VoidMilkLevel",b==null?0:b.getAmplifier()+1);data.putInt("VoidMilkTime",b==null?0:b.getDuration());
    }
    @SubscribeEvent public static void milkFinish(LivingEntityUseItemEvent.Finish e){
        if(e.getEntity().level().isClientSide||!e.getItem().is(Items.MILK_BUCKET))return;
        var data=e.getEntity().getPersistentData();int a=data.getInt("VoidMilkLevel"),duration=data.getInt("VoidMilkTime");
        data.remove("VoidMilkLevel");data.remove("VoidMilkTime");e.getEntity().removeEffect(ModEffects.VOID_BLIGHT);
        if(a>1&&duration>1)e.getEntity().addEffect(new MobEffectInstance(ModEffects.VOID_BLIGHT,duration-1,a-2));
    }
}
