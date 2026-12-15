package org.slavicmyths.content.runes.end;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.combat.MythDamageSources;
import org.slavicmyths.registry.ModEffects;

/** Fixed cadence, independent of status refresh; no new ticking entity or global scan. */
public final class EndRuneStatus {
    public static void flame(ServerPlayer p,LivingEntity target){
        var d=target.getPersistentData();
        boolean already=target.hasEffect(ModEffects.END_DRAGON_FLAME);
        if(!target.addEffect(new MobEffectInstance(ModEffects.END_DRAGON_FLAME,80,0),p)&&!already)return;
        d.putUUID("EndDragonFlameOwner",p.getUUID());
        if(!already)d.putLong("EndDragonFlameNext",target.level().getGameTime()+20);
    }
    public static final class Flame extends MobEffect {
        public Flame(){super(MobEffectCategory.HARMFUL,0xA96CF2);}
        @Override public boolean shouldApplyEffectTickThisTick(int duration,int amplifier){return true;}
        @Override public boolean applyEffectTick(LivingEntity t,int amplifier){
            if(!(t.level() instanceof ServerLevel w))return true;
            var d=t.getPersistentData();long time=w.getGameTime();
            if(d.getLong("EndDragonFlameNext")>time)return true;d.putLong("EndDragonFlameNext",time+20);
            if(!d.hasUUID("EndDragonFlameOwner"))return true;
            var p=w.getServer().getPlayerList().getPlayer(d.getUUID("EndDragonFlameOwner"));
            if(p!=null&&p.isAlive()&&p.level()==w&&CombatTargeting.canAttack(p,t)&&CombatTargeting.isHostileTo(p,t))t.hurt(MythDamageSources.periodic("end_dragon_flame",p),2.8F);
            return true;
        }
    }
    public static final class Oblivion extends MobEffect {
        public Oblivion(){super(MobEffectCategory.HARMFUL,0x50436D);
            addAttributeModifier(Attributes.ARMOR,ResourceLocation.fromNamespaceAndPath("slavicmyths","end_oblivion_armor"),AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,a->a>=5?-.025*Math.min(5,a-4):-.05*Math.min(5,a+1));}
    }
    private EndRuneStatus(){}
}
