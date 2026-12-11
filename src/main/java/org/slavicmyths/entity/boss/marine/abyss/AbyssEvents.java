package org.slavicmyths.entity.boss.marine.abyss;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid="slavicmyths")
public final class AbyssEvents {
    @SubscribeEvent public static void projectile(LivingIncomingDamageEvent event){
        if(!(event.getSource().getDirectEntity() instanceof ThrownTrident shot)||!(shot.getOwner() instanceof AbyssLord boss))return;
        if(!(event.getEntity() instanceof Player p)||!boss.eligible(p)){event.setAmount(0);return;}
        int n=shot.getPersistentData().getInt("AbyssSkill");if(n<=0||n>=AbyssSkill.values().length)return;
        var s=AbyssSkill.values()[n];event.setAmount(s.damage*boss.pressure.damageMultiplier(p));
    }
    @SubscribeEvent public static void projectileHit(LivingDamageEvent.Post event){
        if(event.getNewDamage()<=0||!(event.getEntity() instanceof Player p)||!(event.getSource().getDirectEntity() instanceof ThrownTrident shot)||!(shot.getOwner() instanceof AbyssLord boss))return;
        int n=shot.getPersistentData().getInt("AbyssSkill");if(n>0&&n<AbyssSkill.values().length)boss.pressure.add(p,AbyssSkill.values()[n].pressure);
    }
    @SubscribeEvent public static void minion(EntityTickEvent.Post event){
        if(!(event.getEntity() instanceof Mob mob)||!(mob.level() instanceof ServerLevel w)||mob.tickCount%40!=0)return;
        var n=mob.getPersistentData();if(!n.hasUUID("AbyssSummoner"))return;
        var owner=w.getEntity(n.getUUID("AbyssSummoner"));if(!(owner instanceof AbyssLord boss)||!boss.isAlive()||boss.distanceToSqr(mob)>64*64)mob.discard();
    }
}
