package org.slavicmyths.rpg.classes;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.Holder;
import org.slavicmyths.registry.ModEffects;

/** Shared hunter effect primitives. Called only by server-authoritative hit handling. */
public final class HunterEffects {
    public static boolean extend(ServerPlayer owner,LivingEntity target,Holder<MobEffect> effect,int initial,int extra,int cap){
        if(!DruzhinnikCombat.legal(owner,target)||initial<=0||extra<0||cap<initial)return false;
        var current=target.getEffect(effect);
        if(current!=null&&current.isInfiniteDuration())return true;
        int ticks=current==null?initial:Math.max(current.getDuration(),Math.min(cap,current.getDuration()+extra));
        int amplifier=current==null?0:current.getAmplifier();
        return target.addEffect(new MobEffectInstance(effect,ticks,amplifier),owner)||target.hasEffect(effect);
    }
    public static boolean bleed(ServerPlayer owner,LivingEntity target,int initial,int extra){return extend(owner,target,ModEffects.RARE_BLEED,initial,extra,400);}
    public static boolean poison(ServerPlayer owner,LivingEntity target,int initial,int extra){return extend(owner,target,MobEffects.POISON,initial,extra,400);}
    public static boolean mor(ServerPlayer owner,LivingEntity target,int initial,int extra){return extend(owner,target,ModEffects.MOROVA_PLAGUE,initial,extra,600);}
    public static boolean trap(ServerPlayer owner,LivingEntity target,int ticks){return DruzhinnikCombat.legal(owner,target)&&ClassControl.apply(target,ticks,false);}
    public static void mark(ServerPlayer owner,LivingEntity target,int ticks,double bonus){
        if(!DruzhinnikCombat.legal(owner,target)||ticks<=0)return;
        var data=target.getPersistentData();
        String key="HunterMark_"+owner.getUUID();
        data.putLong(key,target.level().getGameTime()+ticks);
        data.putDouble(key+"_power",Math.clamp(bonus,0,.4));
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING,ticks,0,false,false),owner);
    }
    public static double markedBonus(ServerPlayer owner,LivingEntity target){
        var data=target.getPersistentData();String key="HunterMark_"+owner.getUUID();
        if(data.getLong(key)<=target.level().getGameTime()){data.remove(key);data.remove(key+"_power");return 0;}
        return Math.clamp(data.getDouble(key+"_power"),0,.4);
    }
    private HunterEffects(){}
}
