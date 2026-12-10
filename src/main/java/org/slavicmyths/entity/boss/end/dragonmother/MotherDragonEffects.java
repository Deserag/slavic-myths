package org.slavicmyths.entity.boss.end.dragonmother;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import org.slavicmyths.registry.ModEffects;
@EventBusSubscriber(modid="slavicmyths")
public final class MotherDragonEffects {
    public static final class Resonance extends MobEffect {public Resonance(){super(MobEffectCategory.HARMFUL,0xc3a3ec);}}
    public static final class Ossification extends MobEffect {public Ossification(){super(MobEffectCategory.HARMFUL,0xd9c8a9);}}
    @SubscribeEvent public static void heal(LivingHealEvent event){
        if(event.getEntity() instanceof MotherDragon mother&&mother.passed()){event.setCanceled(true);return;}
        var effect=event.getEntity().getEffect(ModEffects.OSSIFICATION);
        if(effect!=null)event.setAmount(event.getAmount()*(1-.15F*Math.min(3,effect.getAmplifier()+1)));
    }
    public static float boneDamage(LivingEntity victim,float base,boolean crush){
        var old=victim.getEffect(ModEffects.BONE_RESONANCE);
        if(old==null)return base;
        int level=Math.min(3,old.getAmplifier()+1);
        return crush&&level==3?base+12:base*(1+.1F*Math.min(2,level));
    }
    public static void onBoneHit(LivingEntity victim,boolean crush){
        var old=victim.getEffect(ModEffects.BONE_RESONANCE);
        if(old!=null&&old.getAmplifier()>=2&&crush){victim.removeEffect(ModEffects.BONE_RESONANCE);return;}
        victim.addEffect(new MobEffectInstance(ModEffects.BONE_RESONANCE,360,old==null?0:Math.min(2,old.getAmplifier()+1)));
    }
    public static void ossify(LivingEntity victim){
        var old=victim.getEffect(ModEffects.OSSIFICATION);
        victim.addEffect(new MobEffectInstance(ModEffects.OSSIFICATION,240,old==null?0:Math.min(2,old.getAmplifier()+1)));
    }
    private MotherDragonEffects(){}
}
